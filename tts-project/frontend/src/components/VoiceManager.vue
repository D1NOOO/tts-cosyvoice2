<template>
  <div class="voice-manager">
    <div class="header">
      <h2>音色管理</h2>
      <div class="header-actions">
        <span class="voice-count">共 {{ voices.length }} 个音色</span>
      </div>
    </div>
    
    <!-- 上传音色 -->
    <div class="upload-section card">
      <h3>上传新音色</h3>
      <form @submit.prevent="uploadVoice" class="upload-form">
        <div class="form-group">
          <label for="voiceFile">音频文件:</label>
          <div class="file-upload-wrapper">
            <input 
              type="file" 
              id="voiceFile" 
              @change="handleFileUpload" 
              accept=".wav,.mp3,.opus"
              required
              class="file-input"
            >
            <label for="voiceFile" class="file-label">
              <span class="file-icon">📁</span>
              <span class="file-text">{{ uploadData.file ? uploadData.file.name : '选择音频文件' }}</span>
            </label>
          </div>
        </div>
        
        <div class="form-group">
          <label for="customName">音色名称:</label>
          <input 
            type="text" 
            id="customName" 
            v-model="uploadData.customName" 
            placeholder="请输入音色名称"
            required
            class="input-field"
          >
        </div>
        
        <div class="form-group">
          <label for="text">对应文本:</label>
          <textarea 
            id="text" 
            v-model="uploadData.text" 
            placeholder="请输入音频中对应的文本内容"
            rows="3"
            required
            class="textarea-field"
          ></textarea>
        </div>
        
        <button type="submit" :disabled="isUploading" class="upload-btn">
          {{ isUploading ? '上传中...' : '上传音色' }}
        </button>
      </form>
    </div>
    
    <!-- 音色列表 -->
    <div class="voices-list card">
      <div class="list-header">
        <h3>音色列表</h3>
        <div class="list-actions">
          <div class="search-wrapper">
            <span class="search-icon">🔍</span>
            <input 
              type="text" 
              v-model="voiceSearchQuery" 
              placeholder="搜索音色..." 
              class="search-input"
            />
          </div>
          <button @click="refreshVoices" class="refresh-btn" title="刷新列表">
            🔄
          </button>
        </div>
      </div>
      
      <div v-if="loading" class="loading">
        <div class="spinner"></div>
        <span>加载中...</span>
      </div>
      
      <div v-else-if="filteredVoices.length === 0" class="no-voices">
        <div class="no-voices-icon">🎵</div>
        <p>{{ voiceSearchQuery ? '未找到匹配的音色' : '暂无音色，请上传新音色' }}</p>
      </div>
      
      <div v-else class="voices-list-container">
        <div 
          v-for="voice in filteredVoices" 
          :key="voice.uri" 
          class="voice-item"
        >
          <div class="voice-card">
            <div class="voice-content">
              <div class="voice-header">
                <h4 class="voice-name">{{ voice.customName }}</h4>
                <span class="voice-model-tag">{{ voice.model }}</span>
              </div>
              <div class="voice-info">
                <p class="voice-text"><span class="label">文本:</span> {{ voice.text }}</p>
                <p class="voice-uri"><span class="label">URI:</span> {{ voice.uri }}</p>
              </div>
            </div>
            <div class="voice-actions">
              <button @click="deleteVoice(voice.uri)" class="delete-btn" title="删除音色">
                🗑️
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <div v-if="error" class="error-message">
      {{ error }}
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import axios from 'axios'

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
        const response = await axios.get('/api/tts/voice/list')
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
        
        await axios.post('/api/tts/voice/upload', formData, {
          headers: {
            'Content-Type': 'multipart/form-data'
          }
        })
        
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
      
      // 调试：打印 URI 的详细信息
      console.log('删除音色 - 原始 URI:', JSON.stringify(uri))
      console.log('删除音色 - 清理后 URI:', JSON.stringify(cleanedUri))
      console.log('删除音色 - URI 长度:', cleanedUri ? cleanedUri.length : 0)
      
      try {
        await axios.post('/api/tts/voice/delete', { uri: cleanedUri })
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
.voice-manager {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
  background-color: #f5f7fa;
  min-height: 100vh;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding: 0 8px;
}

.header h2 {
  color: #2c3e50;
  font-size: 28px;
  font-weight: 600;
  margin: 0;
}

.header-actions .voice-count {
  background-color: #3498db;
  color: white;
  padding: 6px 12px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 500;
}

.card {
  background: white;
  border-radius: 12px;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.08);
  padding: 24px;
  margin-bottom: 24px;
  transition: box-shadow 0.3s ease;
}

.card:hover {
  box-shadow: 0 6px 16px rgba(0, 0, 0, 0.12);
}

.upload-section h3, .voices-list h3 {
  color: #2c3e50;
  margin-top: 0;
  margin-bottom: 20px;
  font-size: 20px;
  font-weight: 600;
}

.upload-form .form-group {
  margin-bottom: 20px;
}

.upload-form label {
  display: block;
  margin-bottom: 8px;
  font-weight: 500;
  color: #34495e;
}

.input-field, .textarea-field {
  width: 100%;
  padding: 12px 16px;
  border: 2px solid #e1e8ed;
  border-radius: 8px;
  font-size: 15px;
  transition: border-color 0.3s ease;
  box-sizing: border-box;
}

.input-field:focus, .textarea-field:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.2);
}

.textarea-field {
  resize: vertical;
  min-height: 100px;
}

.file-upload-wrapper {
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

.file-label {
  display: flex;
  align-items: center;
  padding: 12px 16px;
  border: 2px dashed #3498db;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.3s ease;
  background-color: #f8f9fa;
}

.file-label:hover {
  background-color: #e3f2fd;
  border-color: #2980b9;
}

.file-icon {
  font-size: 20px;
  margin-right: 12px;
}

.file-text {
  color: #34495e;
  font-size: 15px;
}

.upload-btn {
  background: linear-gradient(135deg, #3498db, #2980b9);
  color: white;
  border: none;
  padding: 14px 24px;
  border-radius: 8px;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s ease;
  width: 100%;
  box-shadow: 0 4px 6px rgba(52, 152, 219, 0.2);
}

.upload-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #2980b9, #2573a7);
  transform: translateY(-2px);
  box-shadow: 0 6px 8px rgba(52, 152, 219, 0.3);
}

.upload-btn:disabled {
  background: #bdc3c7;
  cursor: not-allowed;
  transform: none;
  box-shadow: none;
}

.list-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.list-actions {
  display: flex;
  gap: 12px;
  align-items: center;
}

.search-wrapper {
  position: relative;
  display: flex;
  align-items: center;
}

.search-icon {
  position: absolute;
  left: 12px;
  color: #7f8c8d;
  z-index: 1;
}

.search-input {
  padding: 10px 16px 10px 40px;
  border: 2px solid #e1e8ed;
  border-radius: 8px;
  font-size: 15px;
  width: 250px;
  transition: border-color 0.3s ease;
  box-sizing: border-box;
}

.search-input:focus {
  outline: none;
  border-color: #3498db;
  box-shadow: 0 0 0 3px rgba(52, 152, 219, 0.2);
}

.refresh-btn {
  background-color: #2ecc71;
  color: white;
  border: none;
  width: 40px;
  height: 40px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  box-shadow: 0 2px 4px rgba(46, 204, 113, 0.2);
}

.refresh-btn:hover {
  background-color: #27ae60;
  transform: rotate(90deg);
}

.loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px 20px;
  color: #7f8c8d;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 4px solid rgba(52, 152, 219, 0.3);
  border-top: 4px solid #3498db;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  0% { transform: rotate(0deg); }
  100% { transform: rotate(360deg); }
}

.no-voices {
  text-align: center;
  padding: 40px 20px;
  color: #7f8c8d;
}

.no-voices-icon {
  font-size: 48px;
  margin-bottom: 16px;
}

.no-voices p {
  margin: 0;
  font-size: 16px;
}

.voices-list-container {
  margin-top: 20px;
}

.voice-item {
  margin-bottom: 20px;
}

.voice-card {
  background: linear-gradient(135deg, #ffffff, #f8f9fa);
  border-radius: 12px;
  padding: 20px;
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.08);
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  transition: all 0.3s ease;
  border: 1px solid #e1e8ed;
  gap: 16px;
}

.voice-card:hover {
  transform: translateY(-4px);
  box-shadow: 0 8px 16px rgba(0, 0, 0, 12);
}

.voice-content {
  flex: 1;
  min-width: 0;
}

.voice-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
  gap: 12px;
}

.voice-name {
  margin: 0;
  color: #2c3e50;
  font-size: 18px;
  font-weight: 600;
  flex: 1;
}

.voice-model-tag {
  background-color: #3498db;
  color: white;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  white-space: nowrap;
}

.voice-info p {
  margin: 10px 0;
  font-size: 14px;
  line-height: 1.5;
  color: #34495e;
}

.voice-info .label {
  font-weight: 600;
  color: #7f8c8d;
}

.voice-text {
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.voice-uri {
  font-family: 'Courier New', monospace;
  font-size: 12px;
  background-color: #f8f9fa;
  padding: 6px 10px;
  border-radius: 6px;
  color: #7f8c8d;
  word-break: break-all;
  overflow-wrap: break-word;
}

.voice-actions {
  margin-left: 16px;
}

.delete-btn {
  background-color: #e74c3c;
  color: white;
  border: none;
  width: 40px;
  height: 40px;
  border-radius: 8px;
  cursor: pointer;
  font-size: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s ease;
  box-shadow: 0 2px 4px rgba(231, 76, 60, 0.2);
}

.delete-btn:hover {
  background-color: #c0392b;
  transform: scale(1.1);
}

.error-message {
  background-color: #ffeaea;
  color: #e74c3c;
  padding: 16px 20px;
  border-radius: 8px;
  margin-top: 20px;
  border-left: 4px solid #e74c3c;
  box-shadow: 0 2px 4px rgba(231, 76, 60, 0.1);
}

@media (max-width: 768px) {
  .voice-manager {
    padding: 16px;
  }
  
  .header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }
  
  .list-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }
  
  .list-actions {
    width: 100%;
  }
  
  .search-input {
    width: 100%;
  }
  
  .voices-grid {
    grid-template-columns: 1fr;
  }
  
  .voice-header {
    flex-direction: column;
    gap: 8px;
  }
  
  .voice-model-tag {
    align-self: flex-start;
  }
}
</style>