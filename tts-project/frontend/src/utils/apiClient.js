/**
 * Axios API Client with error handling and retry logic
 */

import axios from 'axios'
import { API_CONFIG } from '../config/api'
import { getAuthToken } from './auth'

// Create axios instance with default config
const apiClient = axios.create({
  baseURL: API_CONFIG.baseURL,
  timeout: API_CONFIG.timeout,
  headers: API_CONFIG.headers
})

// Request interceptor
apiClient.interceptors.request.use(
  (config) => {
    // Add timestamp for debugging
    config.metadata = { startTime: Date.now() }

    const token = getAuthToken()
    if (token) {
      config.headers.Authorization = `Bearer ${token}`
    }

    if (import.meta.env.DEV) {
      console.log(`[API Request] ${config.method?.toUpperCase()} ${config.url}`)
    }

    return config
  },
  (error) => {
    console.error('[API Request Error]', error)
    return Promise.reject(error)
  }
)

// Response interceptor
apiClient.interceptors.response.use(
  (response) => {
    const duration = Date.now() - response.config.metadata?.startTime

    if (import.meta.env.DEV) {
      console.log(`[API Response] ${response.config.url} - ${response.status} (${duration}ms)`)
    }

    // Add rate limit headers to response
    if (response.headers['x-ratelimit-remaining']) {
      response.rateLimit = {
        remaining: parseInt(response.headers['x-ratelimit-remaining']),
        limit: parseInt(response.headers['x-ratelimit-limit']),
        reset: parseInt(response.headers['x-ratelimit-reset'])
      }
    }

    return response
  },
  (error) => {
    const duration = Date.now() - error.config?.metadata?.startTime

    console.error(`[API Error] ${error.config?.url} - ${error.response?.status || 'Network Error'} (${duration}ms)`)

    // Handle specific error cases
    if (error.response) {
      const { status, data } = error.response

      // Keep the backend error code so callers can distinguish, e.g.,
      // "wrong password" from "server has no access password configured".
      error.apiCode = data?.error?.code
      error.apiType = data?.error?.type

      // Rate limit exceeded
      if (status === 429) {
        error.message = data?.error?.message || 'Rate limit exceeded. Please try again later.'
        error.type = 'rate_limit'
        error.retryAfter = parseInt(error.response.headers['retry-after']) || 60
      }
      // Unauthorized
      else if (status === 401) {
        error.message = 'Unauthorized. Please check your API credentials.'
        error.type = 'auth'
      }
      // Server error
      else if (status >= 500) {
        error.message = data?.error?.message || 'Server error. Please try again later.'
        error.type = 'server'
      }
      // Client error
      else if (status >= 400) {
        error.message = data?.error?.message || 'Invalid request. Please check your parameters.'
        error.type = 'client'
      }
    }
    // Network error
    else if (error.code === 'ECONNABORTED') {
      error.message = 'Request timeout. Please try again.'
      error.type = 'timeout'
    }
    else if (error.code === 'ERR_NETWORK') {
      error.message = 'Network error. Please check your connection.'
      error.type = 'network'
    }

    return Promise.reject(error)
  }
)

// Helper functions for common API operations
export const api = {
  // Access control
  verifyAccessPassword: (password) => apiClient.post('/api/auth/verify', null, {
    headers: { Authorization: `Bearer ${password}` }
  }),

  // Speech generation
  generateSpeech: (data) => apiClient.post('/api/tts/speech', data, {
    responseType: 'blob'
  }),

  generateSpeechStandard: (data) => apiClient.post('/v1/audio/s', data, {
    responseType: 'blob'
  }),

  // Voice management
  getVoices: () => apiClient.get('/api/tts/voice/list'),
  getVoicesStandard: () => apiClient.get('/v1/audio/voices'),
  uploadVoice: (formData) => apiClient.post('/api/tts/voice/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  }),
  deleteVoice: (data) => apiClient.post('/api/tts/voice/delete', data),

  // Health check
  healthCheck: () => apiClient.get('/api/tts/health'),
  healthCheckV1: () => apiClient.get('/v1/health'),

  // Models
  getModels: () => apiClient.get('/v1/models'),

  // Generic request
  get: (url, config) => apiClient.get(url, config),
  post: (url, data, config) => apiClient.post(url, data, config),
  put: (url, data, config) => apiClient.put(url, data, config),
  delete: (url, config) => apiClient.delete(url, config)
}

export default apiClient
