const { defineConfig } = require('@vue/cli-service')
module.exports = defineConfig({
  transpileDependencies: true,
  publicPath: './',
  devServer: {
    host: '127.0.0.1',
    port: 3000,
    open: true,
    proxy: {
      '/api': {
        target: process.env.COURSE_BACKEND_URL || 'http://127.0.0.1:8888'
      }
    },
    client: { overlay: false }
  }
})
