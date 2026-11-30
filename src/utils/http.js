import axios from 'axios'
import { Message } from 'element-ui'
import router from '../router'
import { clearToken, demoMode, getToken } from './session'

const messages = { 400: '请求参数有误', 401: '未授权，请重新登录', 403: '拒绝访问', 404: '请求地址不存在', 500: '服务器内部错误', 502: '网关错误', 503: '服务不可用' }
const xhr = axios.create({ baseURL: process.env.VUE_APP_API_BASE_URL, timeout: 5000 })

xhr.interceptors.request.use(config => {
  const token = getToken()
  if (token && !demoMode) config.headers.Authorization = `Bearer ${token}`
  return config
})

xhr.interceptors.response.use(response => response, error => {
  const status = error.response && error.response.status
  const message = error.response && error.response.data && error.response.data.msg
  Message.error(message || messages[status] || (status ? `请求失败（${status}）` : '无法连接服务，请检查接口地址'))
  if (status === 401) {
    clearToken()
    if (router.currentRoute.name !== 'Login') router.replace({ name: 'Login' })
  }
  return Promise.reject(error)
})

export default xhr
