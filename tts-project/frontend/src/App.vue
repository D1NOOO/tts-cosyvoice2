<template>
  <div id="app">
    <header>
      <h1>TTS 文本转语音系统</h1>
    </header>
    <main>
      <div class="container">
        <TtsGenerator />
        <VoiceManager />
      </div>
    </main>
  </div>
</template>

<script>
import TtsGenerator from './components/TtsGenerator.vue'
import VoiceManager from './components/VoiceManager.vue'

export default {
  name: 'App',
  components: {
    TtsGenerator,
    VoiceManager
  }
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  text-align: center;
  color: #2c3e50;
  margin-top: 60px;
}

.container {
  max-width: 1200px;
  margin: 0 auto;
  padding: 20px;
}

header {
  background-color: #42b983;
  color: white;
  padding: 20px;
  margin-bottom: 30px;
  border-radius: 5px;
}

h1 {
  margin: 0;
}
</style>