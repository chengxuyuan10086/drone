import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { resolve } from 'path'

// https://vitejs.dev/config/
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      '@': resolve(__dirname, 'src')
    }
  },
  server: {
    host: '0.0.0.0',
    port: 33336,
    strictPort: true,
    hmr: {
      overlay: true
    },
    cors: true, // 启用CORS
    proxy: {
      '/api': {
        target: 'http://localhost:9999',
        changeOrigin: true
      },
      // 保持对媒体文件的代理支持
      '/images': {
        target: 'http://localhost:9999',
        changeOrigin: true
      },
      '/videos': {
        target: 'http://localhost:9999',
        changeOrigin: true
      }
    }
  }
})