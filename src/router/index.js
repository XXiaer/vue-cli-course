import Vue from 'vue'
import Router from 'vue-router'
import Login from '../views/Login.vue'
import Register from '../views/Register.vue'
import Welcome from '../views/Welcome.vue'
import ModuleHome from '../components/ModuleHome.vue'
import Activity from '../views/Activity.vue'
import { demoMode, getToken } from '../utils/session'

Vue.use(Router)

const router = new Router({
  routes: [
    { path: '/', redirect: '/login' },
    { path: '/login', name: 'Login', component: Login },
    { path: '/register', name: 'Register', component: Register },
    {
      path: '/welcome',
      component: Welcome,
      meta: { requiresAuth: true },
      children: [
        { path: '', name: 'Welcome', component: ModuleHome, props: { title: '欢迎使用管理系统' } },
        { path: '/courseManager', component: ModuleHome, props: { title: '课程管理' } },
        { path: '/userManager', component: () => import('../views/users/UserManager.vue') },
        { path: '/orderManager', component: () => import('../views/orders/OrderManager.vue') },
        { path: '/activity', component: Activity }
      ]
    },
    { path: '*', redirect: '/' }
  ]
})

router.beforeEach((to, from, next) => {
  const token = getToken()
  if (to.matched.some(record => record.meta.requiresAuth) && !token) return next({ name: 'Login' })
  if ((to.name === 'Login' || to.name === 'Register') && token) return next({ name: 'Welcome' })
  if (to.name === 'Register' && demoMode) return next({ name: 'Login' })
  next()
})

export default router
