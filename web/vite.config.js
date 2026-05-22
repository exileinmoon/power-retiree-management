import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  server: {
    proxy: {
      '/system': 'http://localhost:8080',
      '/archive': 'http://localhost:8080',
      '/salary': 'http://localhost:8080',
      '/activity': 'http://localhost:8080',
      '/ai': 'http://localhost:8080'
    }
  }
})

