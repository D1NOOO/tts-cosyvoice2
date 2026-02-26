import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  // Define env variables for client access
  define: {
    // API base URL - will be loaded from .env file automatically
    'import.meta.env.VITE_API_BASE_URL': JSON.stringify(process.env.VITE_API_BASE_URL || '')
  },
  server: {
    host: '0.0.0.0',
    port: 3000,
    proxy: {
      // Legacy API endpoints
      '/api': {
        target: process.env.VITE_API_BASE_URL || 'http://localhost:7790',
        changeOrigin: true,
        secure: false
      },
      // Standard v1 API endpoints
      '/v1': {
        target: process.env.VITE_API_BASE_URL || 'http://localhost:7790',
        changeOrigin: true,
        secure: false
      }
    }
  },
  // Build optimizations
  build: {
    // Generate source maps for production (optional)
    sourcemap: false,
    // Minify CSS
    minify: 'terser',
    // Chunk size warning limit (in kB)
    chunkSizeWarningLimit: 1000
  }
})
