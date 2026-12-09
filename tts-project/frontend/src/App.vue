<template>
  <div id="app">
    <section v-if="!isAuthenticated" class="login-shell">
      <form class="login-mod" @submit.prevent="login">
        <div class="login-head">
          <span class="led led-amber"></span>
          <span class="login-title">TTS Gateway</span>
          <span class="mono dim">ACCESS CONTROL</span>
        </div>
        <div class="login-body">
          <label class="micro" for="password">Access password</label>
          <input
            id="password"
            v-model="password"
            type="password"
            autocomplete="current-password"
            placeholder="••••••••"
            :disabled="isChecking"
            required
          >
          <button type="submit" :disabled="isChecking || !password.trim()">
            {{ isChecking ? 'CHECKING…' : 'UNLOCK' }}
          </button>
          <div v-if="loginError" class="login-error">
            <span class="led led-red"></span>{{ loginError }}
          </div>
          <button type="button" class="docs-link" @click="showDocs = true">接口文档 →</button>
        </div>
      </form>
    </section>

    <template v-else>
      <header class="console-head">
        <div class="head-l">
          <span class="led led-amber"></span>
          <h1>TTS Gateway</h1>
        </div>
        <div class="head-r">
          <span class="mono dim hide-sm">ENGINE: COSYVOICE2-0.5B · ONLINE</span>
          <button type="button" class="io-chip docs-chip" @click="showDocs = true">API 文档</button>
          <button type="button" class="io-chip" @click="logout">退出登录</button>
        </div>
      </header>
      <main>
        <div class="console-grid">
          <TtsGenerator />
          <VoiceManager />
        </div>
      </main>
    </template>

    <ApiDocs v-if="showDocs" @close="showDocs = false" />
  </div>
</template>

<script>
import { onMounted, ref } from 'vue'
import TtsGenerator from './components/TtsGenerator.vue'
import VoiceManager from './components/VoiceManager.vue'
import ApiDocs from './components/ApiDocs.vue'
import { api } from './utils/apiClient'
import { clearAuthToken, getAuthToken, hasAuthToken, setAuthToken } from './utils/auth'

export default {
  name: 'App',
  components: {
    TtsGenerator,
    VoiceManager,
    ApiDocs
  },
  setup() {
    const isAuthenticated = ref(hasAuthToken())
    const password = ref('')
    const isChecking = ref(false)
    const loginError = ref('')
    const showDocs = ref(false)

    const login = async () => {
      const token = password.value.trim()
      if (!token) {
        return
      }

      isChecking.value = true
      loginError.value = ''
      clearAuthToken()

      try {
        await api.verifyAccessPassword(token)
        setAuthToken(token)
        isAuthenticated.value = true
        password.value = ''
      } catch (error) {
        clearAuthToken()
        if (error.apiCode === 'auth_not_configured') {
          loginError.value = 'Access control is disabled on the server (TTS_WEB_SECRET is empty). Set it and restart the backend.'
        } else if (error.type === 'auth') {
          loginError.value = 'Password is incorrect.'
        } else {
          loginError.value = 'Unable to verify the password. Check that the backend is running.'
        }
      } finally {
        isChecking.value = false
      }
    }

    const logout = () => {
      clearAuthToken()
      isAuthenticated.value = false
    }

    onMounted(async () => {
      const token = getAuthToken()
      if (!token) {
        return
      }

      try {
        await api.verifyAccessPassword(token)
      } catch (error) {
        clearAuthToken()
        isAuthenticated.value = false
      }
    })

    return {
      isAuthenticated,
      password,
      isChecking,
      loginError,
      showDocs,
      login,
      logout
    }
  }
}
</script>

<style>
/* ============ Studio Console theme ============ */
* {
  box-sizing: border-box;
}

:root {
  color-scheme: dark;
  --bg: #131315;
  --panel: #1b1b1e;
  --panel-head: #202024;
  --well: #121214;
  --line: #2a2a2e;
  --line-strong: #333338;
  --ink: #e8e8ea;
  --ink-2: #98989f;
  --ink-3: #7c7c85;
  --ink-4: #55555e;
  --amber: #ff9f0a;
  --amber-soft: rgba(255, 159, 10, 0.16);
  --green: #30d158;
  --green-soft: rgba(48, 209, 88, 0.14);
  --red: #ff453a;
  --red-soft: rgba(255, 69, 58, 0.14);
  --yellow: #ffd60a;
  --mono: "SF Mono", ui-monospace, "Cascadia Mono", Consolas, "Courier New", monospace;
  --radius: 10px;
  --radius-sm: 8px;
}

body {
  margin: 0;
  background: var(--bg);
}

#app {
  min-height: 100vh;
  color: var(--ink);
  font-family: -apple-system, BlinkMacSystemFont, "SF Pro Text", "Segoe UI Variable",
    "Segoe UI", "PingFang SC", "Microsoft YaHei UI", sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.mono {
  font-family: var(--mono);
  font-size: 0.72rem;
  letter-spacing: 0.06em;
}

.dim {
  color: var(--ink-3);
}

.micro {
  display: block;
  font-size: 0.68rem;
  font-weight: 700;
  letter-spacing: 0.16em;
  text-transform: uppercase;
  color: var(--ink-3);
}

.led {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  flex-shrink: 0;
}

.led-amber {
  background: var(--amber);
  box-shadow: 0 0 10px rgba(255, 159, 10, 0.8);
}

.led-red {
  background: var(--red);
  box-shadow: 0 0 8px rgba(255, 69, 58, 0.7);
}

/* ============ Shared controls ============ */
.io-chip {
  padding: 9px 16px;
  background: #232327;
  color: var(--ink);
  border: 1px solid var(--line-strong);
  border-radius: var(--radius-sm);
  font-size: 0.8rem;
  font-weight: 600;
  font-family: inherit;
  cursor: pointer;
  transition: background 140ms ease, transform 100ms ease-out;
}

.io-chip:hover {
  background: #2b2b30;
}

.io-chip:active {
  transform: scale(0.97);
}

:focus-visible {
  outline: 2px solid var(--amber);
  outline-offset: 2px;
}

/* ============ Login ============ */
.login-shell {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background:
    radial-gradient(ellipse 60% 45% at 50% 0%, rgba(255, 159, 10, 0.07), transparent 70%),
    var(--bg);
}

.login-mod {
  width: min(400px, 100%);
  background: var(--panel);
  border: 1px solid var(--line);
  border-radius: var(--radius);
  overflow: hidden;
  box-shadow: 0 24px 60px rgba(0, 0, 0, 0.5);
}

.login-head {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 13px 18px;
  background: var(--panel-head);
  border-bottom: 1px solid var(--line);
}

.login-title {
  flex: 1;
  font-size: 0.85rem;
  font-weight: 700;
  letter-spacing: 0.12em;
  text-transform: uppercase;
}

.login-body {
  padding: 24px 20px;
}

.login-body .micro {
  margin-bottom: 10px;
}

.login-body input {
  width: 100%;
  height: 46px;
  padding: 0 14px;
  background: var(--well);
  border: 1px solid var(--line-strong);
  border-radius: var(--radius-sm);
  color: var(--ink);
  font-size: 1rem;
  font-family: var(--mono);
  letter-spacing: 0.1em;
  transition: border-color 140ms ease, box-shadow 140ms ease;
}

.login-body input:focus {
  outline: none;
  border-color: var(--amber);
  box-shadow: 0 0 0 3px var(--amber-soft);
}

.login-body button {
  width: 100%;
  height: 46px;
  margin-top: 16px;
  border: 0;
  border-radius: var(--radius-sm);
  background: var(--amber);
  color: #131315;
  font-size: 0.85rem;
  font-weight: 800;
  font-family: inherit;
  letter-spacing: 0.14em;
  cursor: pointer;
  transition: filter 140ms ease, transform 100ms ease-out;
}

.login-body button:hover:not(:disabled) {
  filter: brightness(1.08);
}

.login-body button:active:not(:disabled) {
  transform: scale(0.98);
}

.login-body button:disabled {
  background: #3a3a40;
  color: var(--ink-3);
  cursor: not-allowed;
}

.login-error {
  display: flex;
  align-items: center;
  gap: 9px;
  margin-top: 14px;
  padding: 11px 13px;
  border-radius: var(--radius-sm);
  background: var(--red-soft);
  color: #ff6b61;
  font-size: 0.85rem;
}

.docs-link {
  display: block;
  width: 100%;
  margin-top: 16px;
  padding: 6px 0;
  border: 0;
  background: transparent;
  color: var(--ink-3);
  font-size: 0.8rem;
  font-weight: 600;
  font-family: inherit;
  cursor: pointer;
  text-align: center;
  transition: color 140ms ease;
}

.docs-link:hover {
  color: var(--amber);
}

.docs-chip {
  color: var(--amber);
  border-color: rgba(255, 159, 10, 0.4);
}

.docs-chip:hover {
  background: var(--amber-soft);
}

/* ============ Console header ============ */
.console-head {
  max-width: 1200px;
  margin: 0 auto;
  padding: 22px 24px 18px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  border-bottom: 1px solid var(--line);
}

.head-l {
  display: flex;
  align-items: center;
  gap: 12px;
}

.console-head h1 {
  margin: 0;
  font-size: 0.95rem;
  font-weight: 700;
  letter-spacing: 0.14em;
  text-transform: uppercase;
}

.head-r {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* ============ Layout ============ */
.console-grid {
  max-width: 1200px;
  margin: 0 auto;
  padding: 22px 24px 48px;
  display: grid;
  grid-template-columns: 1.5fr 1fr;
  gap: 18px;
  align-items: start;
}

/* Allow columns to shrink below content min-width so long
   unbreakable strings (voice URIs) ellipsize instead of
   inflating their grid track. */
.console-grid > * {
  min-width: 0;
}

@media (max-width: 960px) {
  .console-grid {
    grid-template-columns: 1fr;
  }

  .hide-sm {
    display: none;
  }
}

@media (prefers-reduced-motion: reduce) {
  *,
  *::before,
  *::after {
    animation: none !important;
    transition: none !important;
  }
}
</style>
