import { fileURLToPath, URL } from 'node:url'

import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import vueDevTools from 'vite-plugin-vue-devtools'

// https://vite.dev/config/
// https://vite.dev/config/
export default defineConfig({
  plugins: [vue(), vueDevTools()],
  resolve: {
    alias: {
      '@': fileURLToPath(new URL('./src', import.meta.url)),
    },
  },
  server: {
    proxy: {
      '/api': {
        // 可通过 VITE_PROXY_TARGET 环境变量覆盖后端地址（例如后端端口冲突时）
        target: process.env.VITE_PROXY_TARGET || 'http://localhost:8123',
        changeOrigin: true,
        secure: false,
      },
    },
  },
})

