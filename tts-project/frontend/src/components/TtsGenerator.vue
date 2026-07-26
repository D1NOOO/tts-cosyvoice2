<template>
  <div class="mod synth-mod">
    <div class="mod-head">
      <span>合成轨道</span>
      <span class="status" :class="{ running: isGenerating }">
        ● {{ isGenerating ? 'RUNNING' : 'READY' }}
      </span>
    </div>

    <form class="mod-body" @submit.prevent="generateSpeech">
      <textarea
        id="text"
        v-model="ttsInput"
        class="well text-well"
        placeholder="输入要转换为语音的文本……"
        rows="4"
        required
      ></textarea>

      <div class="wave" :class="{ live: isGenerating }" aria-hidden="true">
        <i v-for="(h, i) in waveBars" :key="i" :style="{ height: h + '%' }"></i>
      </div>

      <div class="field-grid">
        <div class="field field-wide">
          <label class="micro" for="voice">音色</label>
          <div class="voice-line">
            <select id="voice" v-model="selectedVoice" class="well">
              <option value="">请选择音色</option>
              <option v-for="voice in voices" :key="voice.uri" :value="voice.uri">
                {{ voice.customName }} ({{ voice.model }})
              </option>
            </select>
            <button type="button" class="io-chip refresh-chip" title="刷新音色列表" @click="refreshVoices">↻</button>
          </div>
        </div>

        <div class="field">
          <label class="micro" for="format">音频格式</label>
          <select id="format" v-model="responseFormat" class="well">
            <option value="mp3">MP3</option>
            <option value="wav">WAV</option>
            <option value="opus">OPUS</option>
            <option value="pcm">PCM</option>
          </select>
        </div>

        <div class="field">
          <label class="micro" for="sampleRate">采样率</label>
          <select id="sampleRate" v-model="sampleRate" class="well">
            <option v-for="rate in availableSampleRates" :key="rate.value" :value="rate.value">
              {{ rate.label }}
            </option>
          </select>
        </div>

        <div class="knob">
          <div class="knob-head">
            <span class="micro">语速</span>
            <b>{{ Number(speed).toFixed(2) }}x</b>
          </div>
          <input id="speed" v-model="speed" type="range" min="0.25" max="4" step="0.05" :style="{ background: speedTrack }">
        </div>

        <div class="knob">
          <div class="knob-head">
            <span class="micro">音量</span>
            <b>{{ gain > 0 ? '+' : '' }}{{ gain }}dB</b>
          </div>
          <input id="gain" v-model="gain" type="range" min="-20" max="20" step="1" :style="{ background: gainTrack }">
        </div>
      </div>

      <div class="transport">
        <button type="submit" class="rec-btn" :disabled="isGenerating">
          <span class="rec-square" :class="{ blink: isGenerating }"></span>
          {{ isGenerating ? '生成中…' : '生成语音' }}
        </button>
      </div>
    </form>

    <div v-if="audioUrl" class="result">
      <div class="result-head">
        <span class="micro">输出</span>
        <a class="io-chip dl-chip" :href="downloadUrl" :download="`speech.${outputFormat}`">下载 · {{ outputFormat.toUpperCase() }}</a>
      </div>
      <audio :src="audioUrl" controls></audio>
      <p v-if="outputFormat === 'pcm'" class="pcm-note mono dim">试听为 16-BIT MONO WAV 封装 · 下载文件为原始 PCM</p>
    </div>

    <div v-if="error" class="console-error">
      <span class="led led-red"></span>{{ error }}
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed, watch } from 'vue'
import { api } from '../utils/apiClient'

export default {
  name: 'TtsGenerator',
  setup() {
    const ttsInput = ref('')
    const selectedVoice = ref('')
    const responseFormat = ref('mp3')
    const sampleRate = ref(44100)
    const speed = ref(1.0) // 默认语速为1.0
    const gain = ref(0)
    const isGenerating = ref(false)
    const audioUrl = ref('')
    const downloadUrl = ref('')
    const outputFormat = ref('mp3')
    const error = ref('')
    const voices = ref([])

    // 浏览器可直接播放的 MIME 类型
    const MIME_TYPES = {
      mp3: 'audio/mpeg',
      wav: 'audio/wav',
      opus: 'audio/ogg'
    }

    // 裸 PCM 无法被 <audio> 播放：包一个 44 字节 WAV 头（16-bit 单声道）用于试听
    const buildWavFromPcm = (pcmBuffer, sr) => {
      const dataLen = pcmBuffer.byteLength
      const header = new ArrayBuffer(44)
      const v = new DataView(header)
      const writeStr = (off, s) => {
        for (let i = 0; i < s.length; i++) v.setUint8(off + i, s.charCodeAt(i))
      }
      writeStr(0, 'RIFF')
      v.setUint32(4, 36 + dataLen, true)
      writeStr(8, 'WAVE')
      writeStr(12, 'fmt ')
      v.setUint32(16, 16, true)   // fmt chunk size
      v.setUint16(20, 1, true)    // PCM
      v.setUint16(22, 1, true)    // mono
      v.setUint32(24, sr, true)
      v.setUint32(28, sr * 2, true) // byte rate
      v.setUint16(32, 2, true)    // block align
      v.setUint16(34, 16, true)   // bits per sample
      writeStr(36, 'data')
      v.setUint32(40, dataLen, true)
      return new Blob([header, pcmBuffer], { type: 'audio/wav' })
    }

    // 装饰性波形条高度（静态图案，生成中通过 CSS 动画脉动）
    const waveBars = [30, 55, 80, 45, 95, 60, 35, 75, 100, 50, 70, 40, 85, 55, 30, 65, 90, 45, 60, 35, 78, 52, 28, 66, 88, 42, 58, 72]

    // 滑轨琥珀色进度填充
    const trackFill = (value, min, max) => {
      const pct = ((value - min) / (max - min)) * 100
      return `linear-gradient(to right, var(--amber) 0%, var(--amber) ${pct}%, #303036 ${pct}%)`
    }
    const speedTrack = computed(() => trackFill(parseFloat(speed.value), 0.25, 4))
    const gainTrack = computed(() => trackFill(parseFloat(gain.value), -20, 20))

    // 获取音色列表
    const fetchVoices = async () => {
      try {
        const response = await api.getVoices()
        voices.value = response.data.result || []
      } catch (err) {
        console.error('获取音色列表失败:', err)
        // 如果是网络错误或服务不可达，显示更具体的错误信息
        if (err.code === 'ERR_NETWORK' || err.message.includes('Network Error')) {
          error.value = '无法连接到后端服务，请确保后端服务正在运行'
        } else {
          error.value = '获取音色列表失败，请稍后重试'
        }
      }
    }

    // 刷新音色列表
    const refreshVoices = () => {
      fetchVoices()
    }

    // 根据音频格式计算可用的采样率选项
    const availableSampleRates = computed(() => {
      switch (responseFormat.value) {
        case 'opus':
          return [
            { value: 48000, label: '48000 Hz (默认)' }
          ]
        case 'wav':
        case 'pcm':
          return [
            { value: 44100, label: '44100 Hz (默认)' },
            { value: 32000, label: '32000 Hz' },
            { value: 24000, label: '24000 Hz' },
            { value: 16000, label: '16000 Hz' },
            { value: 8000, label: '8000 Hz' }
          ]
        case 'mp3':
          return [
            { value: 44100, label: '44100 Hz (默认)' },
            { value: 32000, label: '32000 Hz' },
            { value: 16000, label: '16000 Hz' }
          ]
        default:
          return [
            { value: 44100, label: '44100 Hz (默认)' },
            { value: 32000, label: '32000 Hz' },
            { value: 24000, label: '24000 Hz' },
            { value: 16000, label: '16000 Hz' },
            { value: 8000, label: '8000 Hz' }
          ]
      }
    })

    // 根据音频格式和可用采样率设置默认采样率
    const setDefaultSampleRate = () => {
      const rates = availableSampleRates.value
      if (rates.length > 0) {
        // 如果当前采样率不在可用选项中，则设置为默认值（第一个选项）
        const currentRateValid = rates.some(rate => rate.value === parseInt(sampleRate.value))
        if (!currentRateValid) {
          sampleRate.value = rates[0].value
        }
      }
    }

    // 监听音频格式变化，设置对应的默认采样率
    watch(responseFormat, () => {
      setDefaultSampleRate()
    })

    // 生成语音
    const generateSpeech = async () => {
      if (!ttsInput.value.trim()) {
        error.value = '请输入文本'
        return
      }

      isGenerating.value = true
      error.value = ''
      if (downloadUrl.value && downloadUrl.value !== audioUrl.value) {
        URL.revokeObjectURL(downloadUrl.value)
      }
      if (audioUrl.value) {
        URL.revokeObjectURL(audioUrl.value)
      }
      audioUrl.value = ''
      downloadUrl.value = ''

      try {
        const payload = {
          input: ttsInput.value,
          voice: selectedVoice.value,
          responseFormat: responseFormat.value,
          sampleRate: parseInt(sampleRate.value),
          speed: parseFloat(speed.value),
          gain: parseFloat(gain.value)
        }

        const response = await api.generateSpeech(payload)
        const raw = response.data instanceof Blob
          ? await response.data.arrayBuffer()
          : response.data
        const fmt = responseFormat.value
        outputFormat.value = fmt

        if (fmt === 'pcm') {
          // 试听走 WAV 封装，下载保留原始 PCM 数据
          audioUrl.value = URL.createObjectURL(buildWavFromPcm(raw, parseInt(sampleRate.value)))
          downloadUrl.value = URL.createObjectURL(new Blob([raw], { type: 'application/octet-stream' }))
        } else {
          const url = URL.createObjectURL(new Blob([raw], { type: MIME_TYPES[fmt] || 'application/octet-stream' }))
          audioUrl.value = url
          downloadUrl.value = url
        }
      } catch (err) {
        console.error('生成语音失败:', err)
        error.value = '生成语音失败，请重试'
      } finally {
        isGenerating.value = false
      }
    }

    onMounted(() => {
      fetchVoices()
      // 确保在组件初始化时根据当前格式设置正确的默认采样率
      setDefaultSampleRate()
    })

    return {
      ttsInput,
      selectedVoice,
      responseFormat,
      sampleRate,
      speed,
      gain,
      isGenerating,
      audioUrl,
      downloadUrl,
      outputFormat,
      error,
      voices,
      generateSpeech,
      refreshVoices,
      availableSampleRates,
      waveBars,
      speedTrack,
      gainTrack
    }
  }
}
</script>

<style scoped>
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
  color: var(--green);
}

.status.running {
  color: var(--amber);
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
  font-size: 0.94rem;
  font-family: inherit;
  transition: border-color 140ms ease, box-shadow 140ms ease;
}

.well:focus {
  outline: none;
  border-color: var(--amber);
  box-shadow: 0 0 0 3px var(--amber-soft);
}

.text-well {
  height: 110px;
  resize: vertical;
  min-height: 80px;
  max-height: 320px;
  line-height: 1.6;
}

select.well {
  height: 42px;
  cursor: pointer;
}

/* ============ 波形 ============ */
.wave {
  display: flex;
  align-items: flex-end;
  gap: 2.5px;
  height: 46px;
  margin: 14px 2px 2px;
}

.wave i {
  flex: 1;
  background: linear-gradient(to top, var(--amber), #ffcc66);
  border-radius: 2px;
  opacity: 0.35;
  transform-origin: bottom;
  transition: opacity 300ms ease;
}

.wave.live i {
  opacity: 0.95;
  animation: pulse 1.4s ease-in-out infinite;
}

.wave.live i:nth-child(odd) {
  animation-delay: 0.35s;
}

.wave.live i:nth-child(3n) {
  animation-delay: 0.7s;
}

@keyframes pulse {
  0%, 100% { transform: scaleY(1); }
  50% { transform: scaleY(0.45); }
}

/* ============ 字段 ============ */
.field-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 14px;
  margin-top: 16px;
}

.field-wide {
  grid-column: 1 / -1;
}

.field .micro,
.knob .micro {
  margin-bottom: 8px;
}

.voice-line {
  display: flex;
  gap: 10px;
}

.refresh-chip {
  width: 42px;
  height: 42px;
  padding: 0;
  font-size: 1.05rem;
  flex-shrink: 0;
  transition: background 140ms ease, transform 200ms ease-out;
}

.refresh-chip:hover {
  transform: rotate(90deg);
}

.refresh-chip:active {
  transform: rotate(90deg) scale(0.94);
}

/* ============ 旋钮滑杆 ============ */
.knob {
  background: var(--well);
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  padding: 12px 14px 14px;
}

.knob-head {
  display: flex;
  justify-content: space-between;
  align-items: baseline;
  margin-bottom: 12px;
}

.knob-head .micro {
  margin-bottom: 0;
}

.knob-head b {
  font-family: var(--mono);
  font-size: 0.78rem;
  font-weight: 600;
  color: var(--amber);
  font-variant-numeric: tabular-nums;
}

.knob input[type="range"] {
  width: 100%;
  appearance: none;
  -webkit-appearance: none;
  height: 3px;
  border-radius: 2px;
  background: #303036;
  cursor: pointer;
}

.knob input[type="range"]::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 14px;
  height: 22px;
  border-radius: 4px;
  background: linear-gradient(180deg, #45454c, #232327);
  border: 1px solid #55555e;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.5);
  cursor: grab;
  transition: transform 100ms ease-out;
}

.knob input[type="range"]::-webkit-slider-thumb:active {
  transform: scaleY(1.1);
  cursor: grabbing;
}

.knob input[type="range"]::-moz-range-thumb {
  width: 14px;
  height: 22px;
  border-radius: 4px;
  background: linear-gradient(180deg, #45454c, #232327);
  border: 1px solid #55555e;
  box-shadow: 0 2px 6px rgba(0, 0, 0, 0.5);
  cursor: grab;
}

/* ============ 走带控制 ============ */
.transport {
  margin-top: 18px;
}

.rec-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 14px;
  border: 0;
  border-radius: var(--radius-sm);
  background: var(--amber);
  color: #131315;
  font-weight: 800;
  font-size: 0.9rem;
  font-family: inherit;
  letter-spacing: 0.12em;
  cursor: pointer;
  transition: filter 140ms ease, transform 100ms ease-out;
}

.rec-btn:hover:not(:disabled) {
  filter: brightness(1.08);
}

.rec-btn:active:not(:disabled) {
  transform: scale(0.985);
}

.rec-btn:disabled {
  background: #3a3a40;
  color: var(--ink-3);
  cursor: wait;
}

.rec-square {
  width: 9px;
  height: 9px;
  background: currentColor;
  border-radius: 2px;
}

.rec-square.blink {
  animation: blink 1s ease-in-out infinite;
}

@keyframes blink {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.25; }
}

/* ============ 输出 ============ */
.result {
  margin: 0 18px 18px;
  background: var(--well);
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  padding: 14px;
}

.result-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.result-head .micro {
  margin-bottom: 0;
}

.dl-chip {
  text-decoration: none;
  color: var(--amber);
  border-color: rgba(255, 159, 10, 0.4);
}

.dl-chip:hover {
  background: var(--amber-soft);
}

.result audio {
  width: 100%;
  height: 40px;
}

.pcm-note {
  margin: 10px 2px 0;
}

/* ============ 错误 ============ */
.console-error {
  display: flex;
  align-items: center;
  gap: 10px;
  margin: 0 18px 18px;
  padding: 12px 14px;
  border-radius: var(--radius-sm);
  background: var(--red-soft);
  color: #ff6b61;
  font-size: 0.88rem;
}

@media (max-width: 560px) {
  .field-grid {
    grid-template-columns: 1fr;
  }
}
</style>
