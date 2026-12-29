import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'
import { fileURLToPath, URL } from 'node:url'

// 员工端 H5 开发服务器配置
export default defineConfig({
  plugins: [vue()],
  resolve: {
    alias: {
      // @ 指向 src，避免层层写 ../
      '@': fileURLToPath(new URL('./src', import.meta.url))
    }
  },
  server: {
    // 0.0.0.0 才能让同一局域网的手机访问到
    host: '0.0.0.0',
    port: 5174,
    proxy: {
      // 注意：后端接口本身就以 /api 开头，这里不能写 rewrite，否则会 404
      '/api': {
        target: 'http://localhost:8090',
        changeOrigin: true
      }
    }
  }
})
