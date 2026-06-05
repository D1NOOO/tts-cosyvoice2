/**
 * API Configuration
 * Supports environment variables for different deployment scenarios
 */

// API base URL - empty means same-origin paths such as /api/tts and /v1.
const API_BASE_URL = import.meta.env.VITE_API_BASE_URL || ''

// API timeout in milliseconds
const API_TIMEOUT = parseInt(import.meta.env.VITE_API_TIMEOUT) || 60000

// API endpoints
export const API_ENDPOINTS = {
  // Legacy endpoints
  HEALTH: `${API_BASE_URL}/api/tts/health`,
  SPEECH: `${API_BASE_URL}/api/tts/speech`,
  VOICE_LIST: `${API_BASE_URL}/api/tts/voice/list`,
  VOICE_UPLOAD: `${API_BASE_URL}/api/tts/voice/upload`,
  VOICE_DELETE: `${API_BASE_URL}/api/tts/voice/delete`,

  // Standard v1 endpoints (OpenAI TTS API compatible)
  V1_HEALTH: `${API_BASE_URL}/v1/health`,
  V1_SPEECH: `${API_BASE_URL}/v1/audio/s`,
  V1_VOICES: `${API_BASE_URL}/v1/audio/voices`,
  V1_MODELS: `${API_BASE_URL}/v1/models`
}

// Axios configuration
export const API_CONFIG = {
  baseURL: API_BASE_URL,
  timeout: API_TIMEOUT,
  headers: {
    'Content-Type': 'application/json'
  }
}

// Logging
if (import.meta.env.DEV) {
  console.log('API Configuration:', {
    baseURL: API_BASE_URL,
    timeout: API_TIMEOUT,
    endpoints: API_ENDPOINTS
  })
}

export default {
  API_BASE_URL,
  API_TIMEOUT,
  API_ENDPOINTS,
  API_CONFIG
}
