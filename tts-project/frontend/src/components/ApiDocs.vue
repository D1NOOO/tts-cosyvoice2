<template>
  <div class="docs-overlay" @click.self="$emit('close')">
    <div class="docs-panel mod" role="dialog" aria-modal="true" aria-label="接口文档">
      <div class="mod-head docs-head">
        <span>接口文档 · API REFERENCE</span>
        <button class="close-btn" aria-label="关闭" @click="$emit('close')">✕</button>
      </div>

      <div class="docs-tabs">
        <button
          v-for="s in sections"
          :key="s.id"
          class="tab"
          :class="{ on: activeTab === s.id }"
          @click="activeTab = s.id"
        >
          {{ s.label }}
        </button>
      </div>

      <div class="docs-body">
        <p class="base-note mono dim">BASE = 部署地址（本地默认 http://localhost:8080）· 所有协议共用同一网关密钥</p>

        <!-- 鉴权 -->
        <template v-if="activeTab === 'auth'">
          <div class="auth-card">
            <p>
              设置环境变量 <code>TTS_WEB_SECRET</code> 后，所有接口均需携带密钥；未设置时鉴权关闭（仅建议本地使用）。
              以下四种提交方式任选其一：
            </p>
            <div class="auth-item" v-for="a in authMethods" :key="a.name">
              <span class="tag">{{ a.name }}</span>
              <code>{{ a.example }}</code>
            </div>
            <p class="auth-tip">
              Azure 短期令牌：先调用 <code>POST /sts/v1.0/issueToken</code> 换取令牌（10 分钟有效），
              再以 <code>Authorization: Bearer &lt;token&gt;</code> 调用合成接口——与微软 Azure Speech REST 流程一致。
            </p>
          </div>
        </template>

        <!-- 端点列表 -->
        <template v-else>
          <div
            v-for="ep in currentEndpoints"
            :key="ep.method + ep.path"
            class="endpoint"
            :class="{ open: expanded === ep.method + ep.path }"
          >
            <button class="ep-row" @click="toggle(ep)">
              <span class="method" :class="ep.method.toLowerCase()">{{ ep.method }}</span>
              <code class="ep-path">{{ ep.path }}</code>
              <span class="ep-desc">{{ ep.desc }}</span>
              <span class="chevron">{{ expanded === ep.method + ep.path ? '−' : '+' }}</span>
            </button>

            <div v-if="expanded === ep.method + ep.path" class="ep-detail">
              <table v-if="ep.params && ep.params.length" class="param-table">
                <thead>
                  <tr><th>参数</th><th>位置</th><th>必填</th><th>说明</th></tr>
                </thead>
                <tbody>
                  <tr v-for="p in ep.params" :key="p.name">
                    <td><code>{{ p.name }}</code></td>
                    <td class="mono-cell">{{ p.loc }}</td>
                    <td>{{ p.req ? '是' : '否' }}</td>
                    <td>{{ p.desc }}</td>
                  </tr>
                </tbody>
              </table>

              <div v-if="ep.note" class="ep-note">{{ ep.note }}</div>

              <div class="example-block">
                <div class="example-head">
                  <span class="micro">示例</span>
                  <button class="copy-btn" @click="copy(ep.example, ep)">
                    {{ copied === ep.method + ep.path ? '已复制 ✓' : '复制' }}
                  </button>
                </div>
                <pre>{{ ep.example }}</pre>
              </div>
            </div>
          </div>

          <div v-if="activeTab === 'openai'" class="preset-card">
            <div class="micro preset-title">音频预设（preset 参数）</div>
            <table class="param-table">
              <thead><tr><th>预设</th><th>格式</th><th>采样率</th><th>流式</th><th>场景</th></tr></thead>
              <tbody>
                <tr><td><code>web-mp3</code></td><td>mp3</td><td>44100</td><td>否</td><td>网页播放</td></tr>
                <tr><td><code>browser-opus</code></td><td>opus</td><td>48000</td><td>是</td><td>现代浏览器低延迟</td></tr>
                <tr><td><code>xiaozhi-esp32</code></td><td>pcm</td><td>16000</td><td>是</td><td>小智 / ESP32 嵌入式</td></tr>
                <tr><td><code>telephony</code></td><td>pcm</td><td>8000</td><td>是</td><td>电话语音</td></tr>
                <tr><td><code>high-quality-wav</code></td><td>wav</td><td>44100</td><td>否</td><td>高保真存档</td></tr>
              </tbody>
            </table>
          </div>
        </template>
      </div>
    </div>
  </div>
</template>

<script>
import { ref, computed, onMounted, onUnmounted } from 'vue'

export default {
  name: 'ApiDocs',
  emits: ['close'],
  setup(props, { emit }) {
    const activeTab = ref('native')
    const expanded = ref('')
    const copied = ref('')

    const authMethods = [
      { name: 'Bearer', example: 'Authorization: Bearer <TTS_WEB_SECRET>' },
      { name: 'API Key', example: 'X-API-Key: <TTS_WEB_SECRET>' },
      { name: 'Azure Key', example: 'Ocp-Apim-Subscription-Key: <TTS_WEB_SECRET>' },
      { name: 'Azure Token', example: 'Authorization: Bearer <issueToken 返回的令牌>' }
    ]

    const sections = [
      { id: 'native', label: '自有 API' },
      { id: 'openai', label: 'OpenAI 兼容' },
      { id: 'azure', label: 'Azure 兼容' },
      { id: 'auth', label: '鉴权' }
    ]

    const endpoints = {
      native: [
        {
          method: 'GET', path: '/api/tts/health', desc: '健康检查',
          params: [],
          example: 'curl $BASE/api/tts/health'
        },
        {
          method: 'POST', path: '/api/tts/speech', desc: '合成语音（JSON）',
          params: [
            { name: 'input', loc: 'body', req: true, desc: '要合成的文本' },
            { name: 'voice', loc: 'body', req: false, desc: '音色 URI（voice/list 返回值），留空用默认' },
            { name: 'responseFormat', loc: 'body', req: false, desc: 'mp3 / wav / opus / pcm，默认 mp3' },
            { name: 'sampleRate', loc: 'body', req: false, desc: '采样率 Hz，默认 44100' },
            { name: 'speed', loc: 'body', req: false, desc: '语速 0.25–4.0，默认 1.0' },
            { name: 'gain', loc: 'body', req: false, desc: '增益 dB，-20–20，默认 0' },
            { name: 'stream', loc: 'body', req: false, desc: '是否流式请求上游，默认 true' }
          ],
          example: `curl -X POST $BASE/api/tts/speech \\
  -H "Authorization: Bearer $KEY" \\
  -H "Content-Type: application/json" \\
  -d '{"input": "你好，世界", "responseFormat": "mp3"}' \\
  -o speech.mp3`
        },
        {
          method: 'GET', path: '/api/tts/speech', desc: '合成语音（URL 参数）',
          params: [
            { name: 'text', loc: 'query', req: true, desc: '要合成的文本' },
            { name: 'uri', loc: 'query', req: true, desc: '音色 URI' },
            { name: 'model', loc: 'query', req: false, desc: '默认 FunAudioLLM/CosyVoice2-0.5B' },
            { name: 'responseFormat', loc: 'query', req: false, desc: '默认 mp3' },
            { name: 'sampleRate', loc: 'query', req: false, desc: '默认 44100' },
            { name: 'speed', loc: 'query', req: false, desc: '默认 1.0' },
            { name: 'gain', loc: 'query', req: false, desc: '默认 0.0' }
          ],
          example: `curl "$BASE/api/tts/speech?text=你好&uri=speech:xxx" \\
  -H "X-API-Key: $KEY" -o speech.mp3`
        },
        {
          method: 'POST', path: '/api/tts/voice/upload', desc: '上传参考音频，克隆自定义音色',
          params: [
            { name: 'file', loc: 'form', req: true, desc: '音频文件（wav / mp3 / opus）' },
            { name: 'model', loc: 'form', req: true, desc: 'FunAudioLLM/CosyVoice2-0.5B' },
            { name: 'customName', loc: 'form', req: true, desc: '音色名称' },
            { name: 'text', loc: 'form', req: true, desc: '音频中对应的文本' }
          ],
          example: `curl -X POST $BASE/api/tts/voice/upload \\
  -H "Authorization: Bearer $KEY" \\
  -F "file=@sample.wav" \\
  -F "model=FunAudioLLM/CosyVoice2-0.5B" \\
  -F "customName=my_voice" \\
  -F "text=样本音频里说的话"`
        },
        {
          method: 'GET', path: '/api/tts/voice/list', desc: '列出自定义音色',
          params: [],
          example: `curl $BASE/api/tts/voice/list -H "X-API-Key: $KEY"`
        },
        {
          method: 'POST', path: '/api/tts/voice/delete', desc: '删除自定义音色',
          params: [
            { name: 'uri', loc: 'body', req: true, desc: '要删除的音色 URI' }
          ],
          example: `curl -X POST $BASE/api/tts/voice/delete \\
  -H "Authorization: Bearer $KEY" \\
  -H "Content-Type: application/json" \\
  -d '{"uri": "speech:xxx"}'`
        }
      ],
      openai: [
        {
          method: 'POST', path: '/v1/audio/speech', desc: '合成语音（OpenAI 风格）',
          params: [
            { name: 'model', loc: 'body', req: false, desc: '默认 FunAudioLLM/CosyVoice2-0.5B' },
            { name: 'input', loc: 'body', req: true, desc: '要合成的文本' },
            { name: 'voice', loc: 'body', req: false, desc: '音色名称或 URI' },
            { name: 'response_format', loc: 'body', req: false, desc: 'mp3 / wav / opus / pcm' },
            { name: 'sample_rate', loc: 'body', req: false, desc: '采样率 Hz' },
            { name: 'speed', loc: 'body', req: false, desc: '语速，默认 1.0' },
            { name: 'preset', loc: 'body', req: false, desc: '音频预设，见下表；与手动参数互斥' }
          ],
          note: '兼容 OpenAI SDK：把 base_url 指向本服务即可。',
          example: `curl -X POST $BASE/v1/audio/speech \\
  -H "Authorization: Bearer $KEY" \\
  -H "Content-Type: application/json" \\
  -d '{"input": "你好", "voice": "alex", "preset": "web-mp3"}' \\
  -o speech.mp3`
        },
        {
          method: 'GET', path: '/v1/audio/voices', desc: '列出可用音色（内置 + 自定义）',
          params: [],
          example: `curl $BASE/v1/audio/voices -H "Authorization: Bearer $KEY"`
        },
        {
          method: 'GET', path: '/v1/models', desc: '列出模型（OpenAI 格式）',
          params: [],
          example: `curl $BASE/v1/models -H "Authorization: Bearer $KEY"`
        },
        {
          method: 'GET', path: '/v1/health', desc: '健康检查',
          params: [],
          example: 'curl $BASE/v1/health'
        }
      ],
      azure: [
        {
          method: 'POST', path: '/sts/v1.0/issueToken', desc: '用订阅密钥换取短期访问令牌',
          params: [
            { name: 'Ocp-Apim-Subscription-Key', loc: 'header', req: true, desc: '网关密钥 TTS_WEB_SECRET' }
          ],
          note: '返回纯文本令牌，10 分钟有效——与 Azure Speech 服务行为一致。',
          example: `curl -X POST $BASE/sts/v1.0/issueToken \\
  -H "Ocp-Apim-Subscription-Key: $KEY"`
        },
        {
          method: 'POST', path: '/cognitiveservices/v1', desc: '合成语音（SSML 请求体）',
          params: [
            { name: 'Content-Type', loc: 'header', req: true, desc: 'application/ssml+xml' },
            { name: 'X-Microsoft-OutputFormat', loc: 'header', req: false, desc: 'Azure 输出格式名，如 audio-24khz-48kbitrate-mono-mp3' },
            { name: 'SSML', loc: 'body', req: true, desc: '<speak><voice name="音色">文本</voice></speak>' }
          ],
          note: '支持 20 余种 Azure 输出格式名，自动映射到 mp3 / wav / opus / pcm；<prosody rate> 映射为语速。',
          example: `TOKEN=$(curl -s -X POST $BASE/sts/v1.0/issueToken \\
  -H "Ocp-Apim-Subscription-Key: $KEY")

curl -X POST $BASE/cognitiveservices/v1 \\
  -H "Authorization: Bearer $TOKEN" \\
  -H "Content-Type: application/ssml+xml" \\
  -H "X-Microsoft-OutputFormat: audio-24khz-48kbitrate-mono-mp3" \\
  -d '<speak version="1.0" xml:lang="zh-CN"><voice name="alex">你好，世界</voice></speak>' \\
  -o speech.mp3`
        },
        {
          method: 'GET', path: '/cognitiveservices/voices/list', desc: '列出音色（Azure 格式）',
          params: [],
          note: '返回 Azure 风格的 PascalCase 字段（ShortName / Gender / VoiceType 等），自定义音色标记为 CustomNeural。',
          example: `curl $BASE/cognitiveservices/voices/list \\
  -H "Ocp-Apim-Subscription-Key: $KEY"`
        }
      ]
    }

    const currentEndpoints = computed(() => endpoints[activeTab.value] || [])

    const toggle = (ep) => {
      const key = ep.method + ep.path
      expanded.value = expanded.value === key ? '' : key
    }

    const copy = async (text, ep) => {
      try {
        await navigator.clipboard.writeText(text)
        copied.value = ep.method + ep.path
        setTimeout(() => { copied.value = '' }, 1600)
      } catch (e) {
        console.error('复制失败:', e)
      }
    }

    const onKey = (e) => {
      if (e.key === 'Escape') emit('close')
    }

    onMounted(() => {
      document.addEventListener('keydown', onKey)
      document.body.style.overflow = 'hidden'
    })

    onUnmounted(() => {
      document.removeEventListener('keydown', onKey)
      document.body.style.overflow = ''
    })

    return {
      activeTab,
      expanded,
      copied,
      sections,
      authMethods,
      currentEndpoints,
      toggle,
      copy
    }
  }
}
</script>

<style scoped>
.docs-overlay {
  position: fixed;
  inset: 0;
  z-index: 60;
  display: grid;
  place-items: center;
  padding: 24px;
  background: rgba(0, 0, 0, 0.6);
  backdrop-filter: blur(6px);
  -webkit-backdrop-filter: blur(6px);
}

.docs-panel {
  width: min(860px, 100%);
  max-height: 88vh;
  display: flex;
  flex-direction: column;
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  overflow: hidden;
  box-shadow: 0 30px 80px rgba(0, 0, 0, 0.6);
}

.docs-head {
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

.close-btn {
  width: 28px;
  height: 28px;
  border: 1px solid var(--line-strong);
  border-radius: 6px;
  background: transparent;
  color: var(--ink-3);
  font-size: 0.8rem;
  cursor: pointer;
  transition: all 140ms ease;
}

.close-btn:hover {
  border-color: var(--amber);
  color: var(--amber);
}

.close-btn:active {
  transform: scale(0.92);
}

.docs-tabs {
  display: flex;
  gap: 6px;
  padding: 12px 16px;
  border-bottom: 1px solid var(--line);
  flex-wrap: wrap;
}

.tab {
  padding: 7px 16px;
  border: 1px solid var(--line-strong);
  border-radius: 999px;
  background: transparent;
  color: var(--ink-2);
  font-size: 0.82rem;
  font-weight: 600;
  font-family: inherit;
  cursor: pointer;
  transition: all 140ms ease;
}

.tab:hover {
  color: var(--ink);
  background: rgba(255, 255, 255, 0.04);
}

.tab.on {
  background: var(--amber-soft);
  border-color: rgba(255, 159, 10, 0.45);
  color: var(--amber);
}

.tab:active {
  transform: scale(0.96);
}

.docs-body {
  overflow-y: auto;
  padding: 14px 16px 20px;
}

.base-note {
  margin: 0 2px 14px;
}

/* ============ 端点卡 ============ */
.endpoint {
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  margin-bottom: 10px;
  background: var(--well);
  overflow: hidden;
}

.endpoint.open {
  border-color: var(--line-strong);
}

.ep-row {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 100%;
  padding: 12px 14px;
  border: 0;
  background: transparent;
  color: var(--ink);
  font-family: inherit;
  font-size: 0.9rem;
  cursor: pointer;
  text-align: left;
  transition: background 120ms ease;
}

.ep-row:hover {
  background: rgba(255, 255, 255, 0.025);
}

.method {
  flex-shrink: 0;
  min-width: 46px;
  text-align: center;
  font-family: var(--mono);
  font-size: 0.66rem;
  font-weight: 700;
  letter-spacing: 0.08em;
  padding: 4px 8px;
  border-radius: 4px;
}

.method.get {
  background: var(--green-soft);
  color: var(--green);
}

.method.post {
  background: var(--amber-soft);
  color: var(--amber);
}

.ep-path {
  font-family: var(--mono);
  font-size: 0.8rem;
  color: var(--ink);
  white-space: nowrap;
}

.ep-desc {
  flex: 1;
  min-width: 0;
  font-size: 0.82rem;
  color: var(--ink-3);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.chevron {
  flex-shrink: 0;
  font-family: var(--mono);
  color: var(--ink-4);
}

.ep-detail {
  padding: 0 14px 14px;
  border-top: 1px solid var(--line);
}

/* ============ 参数表 ============ */
.param-table {
  width: 100%;
  border-collapse: collapse;
  margin-top: 12px;
  font-size: 0.8rem;
}

.param-table th {
  text-align: left;
  padding: 6px 10px;
  font-size: 0.64rem;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
  color: var(--ink-4);
  border-bottom: 1px solid var(--line);
}

.param-table td {
  padding: 7px 10px;
  border-bottom: 1px solid #242428;
  color: var(--ink-2);
  vertical-align: top;
}

.param-table tr:last-child td {
  border-bottom: 0;
}

.param-table code,
.auth-item code,
.auth-card code {
  font-family: var(--mono);
  font-size: 0.76rem;
  color: var(--amber);
  background: rgba(255, 159, 10, 0.08);
  padding: 1px 6px;
  border-radius: 4px;
}

.mono-cell {
  font-family: var(--mono);
  font-size: 0.72rem;
}

.ep-note {
  margin-top: 12px;
  padding: 10px 12px;
  border-left: 2px solid var(--amber);
  background: rgba(255, 159, 10, 0.06);
  font-size: 0.8rem;
  color: var(--ink-2);
  border-radius: 0 6px 6px 0;
}

/* ============ 示例块 ============ */
.example-block {
  margin-top: 12px;
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  overflow: hidden;
}

.example-head {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 7px 12px;
  background: var(--panel-head);
  border-bottom: 1px solid var(--line);
}

.example-head .micro {
  margin: 0;
}

.copy-btn {
  border: 0;
  background: transparent;
  color: var(--ink-3);
  font-size: 0.7rem;
  font-weight: 700;
  font-family: inherit;
  letter-spacing: 0.08em;
  cursor: pointer;
  padding: 3px 8px;
  border-radius: 4px;
  transition: all 140ms ease;
}

.copy-btn:hover {
  color: var(--amber);
  background: var(--amber-soft);
}

.example-block pre {
  margin: 0;
  padding: 12px 14px;
  overflow-x: auto;
  font-family: var(--mono);
  font-size: 0.74rem;
  line-height: 1.7;
  color: var(--ink-2);
  background: #101012;
}

/* ============ 鉴权 / 预设 ============ */
.auth-card,
.preset-card {
  border: 1px solid var(--line);
  border-radius: var(--radius-sm);
  background: var(--well);
  padding: 16px;
  font-size: 0.88rem;
  color: var(--ink-2);
  line-height: 1.7;
}

.preset-card {
  margin-top: 14px;
}

.preset-title {
  margin-bottom: 4px;
}

.auth-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 9px 0;
  border-bottom: 1px solid #242428;
}

.auth-item:last-of-type {
  border-bottom: 0;
}

.auth-item .tag {
  flex-shrink: 0;
  min-width: 92px;
  text-align: center;
  font-size: 0.62rem;
  font-weight: 700;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  padding: 4px 8px;
  border-radius: 4px;
  background: var(--amber-soft);
  color: var(--amber);
}

.auth-tip {
  margin: 12px 0 0;
  padding: 10px 12px;
  border-left: 2px solid var(--amber);
  background: rgba(255, 159, 10, 0.06);
  border-radius: 0 6px 6px 0;
  font-size: 0.8rem;
}

@media (max-width: 640px) {
  .docs-overlay {
    padding: 10px;
  }

  .ep-desc {
    display: none;
  }
}
</style>
