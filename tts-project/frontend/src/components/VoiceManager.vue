<template>
  <div class="voice-stack">
    <!-- 音色列表 -->
    <div class="mod">
      <div class="mod-head">
        <span>音色库 · {{ voices.length }}</span>
        <button class="head-refresh" title="刷新列表" @click="refreshVoices">↻ 刷新</button>
      </div>

      <div class="search-row">
        <input
          v-model="voiceSearchQuery"
          type="text"
          placeholder="搜索音色…"
          class="well search-well"
        />
      </div>

      <div v-if="loading" class="state-block">
        <div class="spinner"></div>
        <span class="mono dim">LOADING…</span>
      </div>

      <div v-else-if="filteredVoices.length === 0" class="state-block">
        <span class="mono dim">{{ voiceSearchQuery ? 'NO MATCH' : 'NO VOICES — 请上传新音色' }}</span>
      </div>

      <div v-else class="track-list">
        <div
          v-for="(voice, index) in filteredVoices"
          :key="voice.uri"
          class="track"
        >
          <span class="track-no">{{ String(index + 1).padStart(2, '0') }}</span>
          <div class="track-meta">
            <div class="track-line">
              <b class="track-name">{{ voice.customName }}</b>
              <span class="tag">Custom</span>
            </div>
            <p class="track-text" :title="voice.text">{{ voice.text }}</p>
            <p class="track-uri" :title="voice.uri">{{ voice.uri }}</p>
          </div>
          <button class="del-btn" title="删除音色" @click="deleteVoice(voice.uri)">✕</button>
        </div>
      </div>
    </div>

    <!-- 上传音色 -->
    <div class="mod">
      <div class="mod-head">
        <span>上传新音色</span>
        <span class="status" :class="{ running: isUploading }">
          ● {{ isUploading ? 'UPLOADING' : 'IDLE' }}
        </span>
      </div>

      <form class="mod-body" @submit.prevent="uploadVoice">
        <div class="field">
          <label class="micro" for="voiceFile">音频文件</label>
          <div class="file-wrapper">
            <input
              id="voiceFile"
              type="file"
              class="file-input"
              accept=".wav,.mp3,.opus"
              required
              @change="handleFileUpload"
            >
            <label for="voiceFile" class="file-drop" :class="{ picked: uploadData.file }">
              <span class="file-icon">{{ uploadData.file ? '♪' : '＋' }}</span>
              <span class="file-text">{{ uploadData.file ? uploadData.file.name : '选择音频文件（WAV / MP3 / OPUS）' }}</span>
            </label>
          </div>
        </div>

        <div class="field">
          <label class="micro" for="customName">音色名称</label>
          <input
            id="customName"
            v-model="uploadData.customName"
            type="text"
            class="well"
            placeholder="请输入音色名称"
            required
          >
        </div>

        <div class="field">
          <label class="micro" for="text">对应文本</label>
          <textarea
            id="text"
            v-model="uploadData.text"
            class="well upload-text"
            placeholder="请输入音频中对应的文本内容"
            rows="3"
            required
          ></textarea>
        </div>

        <button type="submit" class="upload-btn" :disabled="isUploading">
          {{ isUploading ? '上传中…' : '上传音色' }}
        </button>
      </form>
    </div>

    <div v-if="error" class="console-error">
      <span class="led led-red"></span>{{ error }}
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { api } from '../utils/apiClient'

export default {
  name: 'VoiceManager',
  setup() {
    const voices = ref([])
    const loading = ref(false)
    const isUploading = ref(false)
    const error = ref('')
    const voiceSearchQuery = ref('')

    const uploadData = ref({
      customName: '',
      text: '',
      file: null
    })

    // 获取音色列表
    const fetchVoices = async () => {
      loading.value = true
      error.value = ''

      try {
        const response = await api.getVoices()
        // 清理每个音色 URI 中的不可见字符
        voices.value = (response.data.result || []).map(voice => ({
          ...voice,
          uri: voice.uri ? voice.uri.trim() : ''
        }))
      } catch (err) {
        console.error('获取音色列表失败:', err)
        // 如果是网络错误或服务不可达，显示更具体的错误信息
        if (err.code === 'ERR_NETWORK' || err.message.includes('Network Error')) {
          error.value = '无法连接到后端服务，请确保后端服务正在运行'
        } else {
          error.value = '获取音色列表失败，请稍后重试'
        }
      } finally {
        loading.value = false
      }
    }

    // 过滤音色列表
    const filteredVoices = computed(() => {
      if (!voiceSearchQuery.value) {
        return voices.value
      }
      const query = voiceSearchQuery.value.toLowerCase()
      return voices.value.filter(voice =>
        voice.customName.toLowerCase().includes(query) ||
        voice.model.toLowerCase().includes(query) ||
        voice.text.toLowerCase().includes(query)
      )
    })

    // 刷新音色列表
    const refreshVoices = () => {
      fetchVoices()
    }

    // 处理文件上传
    const handleFileUpload = (event) => {
      const file = event.target.files[0]
      if (file) {
        uploadData.value.file = file
      }
    }

    // 上传音色
    const uploadVoice = async () => {
      if (!uploadData.value.file) {
        error.value = '请选择音频文件'
        return
      }

      if (!uploadData.value.customName.trim()) {
        error.value = '请输入音色名称'
        return
      }

      if (!uploadData.value.text.trim()) {
        error.value = '请输入对应文本'
        return
      }

      // 清理输入中的不可见字符
      const cleanCustomName = uploadData.value.customName.trim()
      const cleanText = uploadData.value.text.trim()

      isUploading.value = true
      error.value = ''

      try {
        const formData = new FormData()
        formData.append('file', uploadData.value.file)
        formData.append('model', 'FunAudioLLM/CosyVoice2-0.5B')
        formData.append('customName', cleanCustomName)
        formData.append('text', cleanText)

        await api.uploadVoice(formData)

        // 上传成功后清空表单
        uploadData.value.customName = ''
        uploadData.value.text = ''
        uploadData.value.file = null
        document.getElementById('voiceFile').value = ''

        // 刷新音色列表
        await fetchVoices()
      } catch (err) {
        console.error('上传音色失败:', err)
        error.value = '上传音色失败，请重试'
      } finally {
        isUploading.value = false
      }
    }

    // 删除音色
    const deleteVoice = async (uri) => {
      if (!confirm('确定要删除这个音色吗？')) {
        return
      }

      // 清理 URI 中的不可见字符
      const cleanedUri = uri ? uri.trim() : ''

      try {
        await api.deleteVoice({ uri: cleanedUri })
        // 删除成功后刷新列表
        await fetchVoices()
      } catch (err) {
        console.error('删除音色失败:', err)
        error.value = '删除音色失败，请重试'
      }
    }

    onMounted(() => {
      fetchVoices()
    })

    return {
      voices,
      loading,
      isUploading,
      error,
      uploadData,
      voiceSearchQuery,
      filteredVoices,
      handleFileUpload,
      uploadVoice,
      deleteVoice,
      refreshVoices
    }
  }
}
</script>

<style scoped>
.voice-stack {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.mod {
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  overflow: hidden;
}

.mod-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 11px 16px;
  background: var(--panel-head);
  border-bottom: 1px solid var(--line);
  font-size: 0.7rem;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: var(--ink-2);
}

.status {
  font-family: var(--mono);
  letter-spacing: 0.08em;
  color: var(--ink-4);
}

.status.running {
  color: var(--amber);
}

.head-refresh {
  border: 0;
  background: transparent;
  color: var(--ink-3);
  font-size: 0.7rem;
  font-weight: 700;
  font-family: inherit;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  cursor: pointer;
  padding: 4px 6px;
  border-radius: 5px;
  transition: color 140ms ease, background 140ms ease;
}

.head-refresh:hover {
  color: var(--amber);
  background: var(--amber-soft);
}

.mod-body {
  padding: 18px;
}

.well {
  width: 100%;
  background: var(--well);
  border: 1px solid var(--line-strong);
  border-radius: var(--radius-sm);
  color: var(--ink);
  padding: 11px 13px;
  font-size: 0.92rem;
  font-family: inherit;
  transition: border-color 140ms ease, box-shadow 140ms ease;
}

.well:focus {
  outline: none;
  border-color: var(--amber);
  box-shadow: 0 0 0 3px var(--amber-soft);
}

.search-row {
  padding: 12px 14px;
  border-bottom: 1px solid var(--line);
}

.search-well {
  height: 38px;
  font-size: 0.88rem;
}

/* ============ 状态块 ============ */
.state-block {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 14px;
  padding: 36px 16px;
}

.spinner {
  width: 26px;
  height: 26px;
  border: 3px solid var(--amber-soft);
  border-top-color: var(--amber);
  border-radius: 50%;
  animation: spin 0.9s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* ============ 轨道列表 ============ */
.track-list {
  max-height: 420px;
  overflow-y: auto;
}

.track {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 12px 16px;
  border-bottom: 1px solid #242428;
  transition: background 120ms ease;
}

.track:last-child {
  border-bottom: 0;
}

.track:hover {
  background: rgba(255, 255, 255, 0.025);
}

.track-no {
  font-family: var(--mono);
  font-size: 0.7rem;
  color: var(--ink-4);
  padding-top: 3px;
  min-width: 20px;
}

.track-meta {
  flex: 1;
  min-width: 0;
}

.track-line {
  display: flex;
  align-items: center;
  gap: 10px;
}

.track-name {
  font-size: 0.92rem;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.tag {
  flex-shrink: 0;
  font-size: 0.6rem;
  font-weight: 700;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  padding: 3px 8px;
  border-radius: 4px;
  background: var(--amber-soft);
  color: var(--amber);
}

.track-text {
  margin: 5px 0 0;
  font-size: 0.8rem;
  color: var(--ink-3);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.track-uri {
  margin: 3px 0 0;
  font-family: var(--mono);
  font-size: 0.66rem;
  color: var(--ink-4);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.del-btn {
  flex-shrink: 0;
  width: 30px;
  height: 30px;
  border: 1px solid var(--line-strong);
  border-radius: 6px;
  background: transparent;
  color: var(--ink-3);
  font-size: 0.8rem;
  cursor: pointer;
  transition: all 140ms ease;
}

.del-btn:hover {
  border-color: rgba(255, 69, 58, 0.5);
  background: var(--red-soft);
  color: var(--red);
}

.del-btn:active {
  transform: scale(0.92);
}

/* ============ 上传表单 ============ */
.field {
  margin-bottom: 16px;
}

.field .micro {
  margin-bottom: 8px;
}

.file-wrapper {
  position: relative;
}

.file-input {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  opacity: 0;
  cursor: pointer;
}

.file-drop {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  border: 1.5px dashed var(--line-strong);
  border-radius: var(--radius-sm);
  cursor: pointer;
  background: var(--well);
  transition: border-color 140ms ease, background 140ms ease;
}

.file-drop:hover {
  border-color: var(--amber);
  background: rgba(255, 159, 10, 0.05);
}

.file-drop.picked {
  border-style: solid;
  border-color: rgba(255, 159, 10, 0.5);
}

.file-icon {
  display: grid;
  place-items: center;
  width: 28px;
  height: 28px;
  border-radius: 6px;
  background: var(--amber-soft);
  color: var(--amber);
  font-size: 0.95rem;
  flex-shrink: 0;
}

.file-text {
  font-size: 0.86rem;
  color: var(--ink-2);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.upload-text {
  resize: vertical;
  min-height: 76px;
  max-height: 240px;
  line-height: 1.55;
}

.upload-btn {
  width: 100%;
  padding: 12px;
  border: 1px solid rgba(255, 159, 10, 0.45);
  border-radius: var(--radius-sm);
  background: var(--amber-soft);
  color: var(--amber);
  font-size: 0.85rem;
  font-weight: 800;
  font-family: inherit;
  letter-spacing: 0.12em;
  cursor: pointer;
  transition: background 140ms ease, transform 100ms ease-out;
}

.upload-btn:hover:not(:disabled) {
  background: rgba(255, 159, 10, 0.26);
}

.upload-btn:active:not(:disabled) {
  transform: scale(0.985);
}

.upload-btn:disabled {
  border-color: var(--line-strong);
  background: transparent;
  color: var(--ink-4);
  cursor: wait;
}

/* ============ 错误 ============ */
.console-error {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 14px;
  border-radius: var(--radius-sm);
  background: var(--red-soft);
  color: #ff6b61;
  font-size: 0.88rem;
}
</style>
