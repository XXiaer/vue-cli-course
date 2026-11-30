import Vue from 'vue'
import ElementUI from 'element-ui'
import 'element-ui/lib/theme-chalk/index.css'
import './assets/course.css'
import App from './App.vue'
import router from './router'
import xhr from './utils/http'

Vue.use(ElementUI)
Vue.prototype.$xhr = xhr
Vue.config.productionTip = false

new Vue({
  router,
  render: h => h(App),
}).$mount('#app')
