<template>
  <div id="app">
    <section v-if="!isAuthenticated" class="login-shell">
      <form class="login-panel" @submit.prevent="login">
        <div class="login-mark">TTS</div>
        <h1>TTS Gateway</h1>
        <p>Enter the access password to open the control panel.</p>

        <label for="password">Access password</label>
        <input
          id="password"
          v-model="password"
          type="password"
          autocomplete="current-password"
          placeholder="Password"
          :disabled="isChecking"
          required
        >

        <button type="submit" :disabled="isChecking || !password.trim()">
          {{ isChecking ? 'Checking...' : 'Unlock' }}
        </button>

        <div v-if="loginError" class="login-error">{{ loginError }}</div>
      </form>
    </section>

    <template v-else>
      <header>
        <div>
          <h1>TTS Gateway</h1>
          <p>Text-to-speech control panel</p>
        </div>
        <button type="button" class="logout-btn" @click="logout">Logout</button>
      </header>
      <main>
        <div class="container">
          <TtsGenerator />
          <VoiceManager />
        </div>
      </main>
    </template>
  </div>
</template>

<script>
import { onMounted, ref } from 'vue'
import TtsGenerator from './components/TtsGenerator.vue'
import VoiceManager from './components/VoiceManager.vue'
import { api } from './utils/apiClient'
import { clearAuthToken, hasAuthToken, setAuthToken } from './utils/auth'

export default {
  name: 'App',
  components: {
    TtsGenerator,
    VoiceManager
  },
  setup() {
    const isAuthenticated = ref(hasAuthToken())
    const password = ref('')
    const isChecking = ref(false)
    const loginError = ref('')

    const login = async () => {
      const token = password.value.trim()
      if (!token) {
        return
      }

      isChecking.value = true
      loginError.value = ''
      setAuthToken(token)

      try {
        await api.getModels()
        isAuthenticated.value = true
        password.value = ''
      } catch (error) {
        clearAuthToken()
        loginError.value = error.type === 'auth'
          ? 'Password is incorrect.'
          : 'Unable to verify the password. Check that the backend is running.'
      } finally {
        isChecking.value = false
      }
    }

    const logout = () => {
      clearAuthToken()
      isAuthenticated.value = false
    }

    onMounted(async () => {
      if (!hasAuthToken()) {
        return
      }

      try {
        await api.getModels()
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
      login,
      logout
    }
  }
}
</script>

<style>
* {
  box-sizing: border-box;
}

body {
  margin: 0;
  background: #eef2f5;
}

#app {
  min-height: 100vh;
  color: #26343d;
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
}

.login-shell {
  min-height: 100vh;
  display: grid;
  place-items: center;
  padding: 24px;
  background:
    linear-gradient(135deg, rgba(20, 112, 91, 0.18), transparent 38%),
    linear-gradient(315deg, rgba(42, 91, 130, 0.16), transparent 42%),
    #eef2f5;
}

.login-panel {
  width: min(420px, 100%);
  padding: 32px;
  border: 1px solid rgba(38, 52, 61, 0.12);
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.94);
  box-shadow: 0 18px 50px rgba(38, 52, 61, 0.16);
  text-align: left;
}

.login-mark {
  width: 48px;
  height: 48px;
  display: grid;
  place-items: center;
  border-radius: 8px;
  background: #1f8f73;
  color: #fff;
  font-weight: 800;
  letter-spacing: 0;
}

.login-panel h1 {
  margin: 18px 0 8px;
  font-size: 30px;
  line-height: 1.1;
}

.login-panel p {
  margin: 0 0 24px;
  color: #667681;
  line-height: 1.5;
}

.login-panel label {
  display: block;
  margin-bottom: 8px;
  font-weight: 700;
}

.login-panel input {
  width: 100%;
  height: 46px;
  padding: 0 12px;
  border: 1px solid #b7c4cc;
  border-radius: 6px;
  font-size: 16px;
}

.login-panel input:focus {
  outline: none;
  border-color: #1f8f73;
  box-shadow: 0 0 0 3px rgba(31, 143, 115, 0.18);
}

.login-panel button,
.logout-btn {
  border: 0;
  border-radius: 6px;
  cursor: pointer;
  font-weight: 700;
}

.login-panel button {
  width: 100%;
  height: 46px;
  margin-top: 16px;
  background: #1f8f73;
  color: #fff;
  font-size: 16px;
}

.login-panel button:disabled {
  background: #98aaa4;
  cursor: not-allowed;
}

.login-error {
  margin-top: 14px;
  padding: 10px 12px;
  border-radius: 6px;
  background: #fff0f0;
  color: #c23737;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

header {
  max-width: 1200px;
  margin: 0 auto 30px;
  padding: 22px 20px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  background-color: #42b983;
  color: white;
  border-radius: 0 0 8px 8px;
}

header h1 {
  margin: 0;
}

header p {
  margin: 4px 0 0;
  opacity: 0.88;
}

.logout-btn {
  min-width: 86px;
  height: 38px;
  padding: 0 14px;
  background: rgba(255, 255, 255, 0.18);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.36);
}

.logout-btn:hover {
  background: rgba(255, 255, 255, 0.28);
}

@media (max-width: 640px) {
  header {
    align-items: flex-start;
    flex-direction: column;
    border-radius: 0;
  }

  .logout-btn {
    width: 100%;
  }
}
</style>
