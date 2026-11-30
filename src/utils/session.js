export const demoMode = process.env.NODE_ENV === 'development' && process.env.VUE_APP_DEMO === 'true'
const sessionKey = demoMode ? 'vue-cli-course-demo-token' : 'vue-cli-course-token'

export const getToken = () => sessionStorage.getItem(sessionKey)
export const setToken = token => sessionStorage.setItem(sessionKey, token)
export const clearToken = () => sessionStorage.removeItem(sessionKey)
