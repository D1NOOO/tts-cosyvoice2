<template>
  <div class="tts-generator">
    <h2>文本转语音</h2>
    <form @submit.prevent="generateSpeech">
      <div class="form-group">
        <label for="text">输入文本:</label>
        <textarea 
          id="text" 
          v-model="ttsInput" 
          placeholder="请输入要转换为语音的文本..."
          rows="4"
          required
        ></textarea>
      </div>
      
      <div class="form-group">
        <label for="voice">选择音色:</label>
        <div class="voice-select-container">
          <select id="voice" v-model="selectedVoice">
            <option value="">请选择音色</option>
            <option v-for="voice in voices" :key="voice.uri" :value="voice.uri">
              {{ voice.customName }} ({{ voice.model }})
            </option>
          </select>
          <button type="button" @click="refreshVoices" class="refresh-voices-btn" title="刷新音色列表">↻</button>
        </div>
      </div>
      
      <div class="form-group">
        <label for="format">音频格式:</label>
        <select id="format" v-model="responseFormat">
          <option value="mp3">MP3</option>
          <option value="wav">WAV</option>
          <option value="opus">OPUS</option>
          <option value="pcm">PCM</option>
        </select>
      </div>
      
      <div class="form-group">
        <label for="sampleRate">采样率:</label>
        <select id="sampleRate" v-model="sampleRate">
          <option v-for="rate in availableSampleRates" :key="rate.value" :value="rate.value">
            {{ rate.label }}
          </option>
        </select>
      </div>
      
      <div class="form-group">
        <label for="speed">语速:</label>
        <input type="range" id="speed" v-model="speed" min="0.25" max="4" step="0.05">
        <span>{{ speed }}x</span>
      </div>
      
      <div class="form-group">
        <label for="gain">音量:</label>
        <input type="range" id="gain" v-model="gain" min="-20" max="20" step="1">
        <span>{{ gain }}dB</span>
      </div>
      
      <button type="submit" :disabled="isGenerating">
        {{ isGenerating ? '生成中...' : '生成语音' }}
      </button>
    </form>
    
    <div v-if="audioUrl" class="audio-player">
      <audio :src="audioUrl" controls></audio>
      <a :href="audioUrl" :download="`speech.${responseFormat}`">下载音频</a>
    </div>
    
    <div v-if="error" class="error">
      {{ error }}
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed, watch } from 'vue'
import axios from 'axios'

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
    const error = ref('')
    const voices = ref([])

    // 获取音色列表
    const fetchVoices = async () => {
      try {
        const response = await axios.get('/api/tts/voice/list')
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
      audioUrl.value = ''
      
      try {
        const payload = {
          input: ttsInput.value,
          voice: selectedVoice.value,
          responseFormat: responseFormat.value,
          sampleRate: parseInt(sampleRate.value),
          speed: parseFloat(speed.value),
          gain: parseFloat(gain.value)
        }
        
        const response = await axios.post('/api/tts/speech', payload, {
          responseType: 'blob'
        })
        
        const blob = new Blob([response.data], { type: `audio/${responseFormat.value}` })
        audioUrl.value = URL.createObjectURL(blob)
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
      error,
      voices,
      generateSpeech,
      refreshVoices,
      availableSampleRates
    }
  }
}
</script>

<style scoped>
.tts-generator {
  background-color: #f8f9fa;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 30px;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}

.form-group {
  margin-bottom: 15px;
  text-align: left;
}

label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
}

textarea, select, input[type="range"] {
  width: 100%;
  padding: 8px;
  border: 1px solid #ddd;
  border-radius: 4px;
  box-sizing: border-box;
}

input[type="range"] {
  width: 80%;
}

button {
  background-color: #42b983;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
}

button:disabled {
  background-color: #cccccc;
  cursor: not-allowed;
}

.audio-player {
  margin-top: 20px;
  padding: 15px;
  background-color: white;
  border-radius: 4px;
  box-shadow: 0 1px 3px rgba(0,0,0,0.1);
}

.error {
  color: #e74c3c;
  margin-top: 10px;
  padding: 10px;
  background-color: #ffeaea;
  border-radius: 4px;
}

.voice-select-container {
  display: flex;
  gap: 10px;
  align-items: center;
}

.refresh-voices-btn {
  width: 40px;
  height: 40px;
  padding: 0;
  border-radius: 50%;
  background: linear-gradient(135deg, #4CAF50, #2E7D32);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  cursor: pointer;
  transition: all 0.3s ease;
  border: none;
  color: white;
  flex-shrink: 0;
}

.refresh-voices-btn:hover {
  transform: rotate(90deg);
  background: linear-gradient(135deg, #45a049, #1B5E20);
}

.refresh-voices-btn:active {
  transform: rotate(0deg);
}
</style>