const { defineConfig } = require('@vue/cli-service')

module.exports = defineConfig({
  transpileDependencies: true,
  lintOnSave: false,   // 关闭 ESLint 检查
  devServer: {
    port: 8082,          // 前端端口，按需修改
    open: true,          // 启动自动打开浏览器
    proxy: {
      '/api': {
        target: 'http://localhost:8090',   // 后端地址，端口按实际修改
        changeOrigin: true,                // 开启跨域
        pathRewrite: { '^/api': '' },   // 如果后端接口本身没有 /api 前缀，取消注释这行
      },
    },
  },
})