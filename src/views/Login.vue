<template>
  <main class="login-page">
    <el-card class="login-panel">
      <h1>软约管理系统登录</h1>
      <p v-if="demoMode">本地演示：输入任意非空用户名和密码，请勿使用真实密码。</p>
      <el-form label-position="top" @submit.native.prevent="login">
        <el-form-item label="用户名">
          <el-input v-model.trim="student.name" placeholder="请输入用户名" autocomplete="username" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="student.password" type="password" placeholder="请输入密码" autocomplete="current-password" />
        </el-form-item>
        <el-button native-type="submit" type="primary" :loading="loading" class="login-button">登录</el-button>
      </el-form>
      <p v-if="!demoMode" class="auth-navigation">还没有账号？<router-link :to="{ name: 'Register' }">注册账号</router-link></p>
    </el-card>
  </main>
</template>

<script>
import { demoMode, setToken } from '../utils/session'

export default {
  name: 'UserLogin',
  data: () => ({ demoMode, student: { name: '', password: '' }, loading: false }),
  methods: {
    async login() {
      if (this.loading) return
      if (!this.student.name || !this.student.password) {
        this.$message.warning('请输入用户名和密码')
        return
      }
      this.loading = true
      try {
        if (demoMode) {
          setToken('local-demo')
        } else {
          const response = await this.$xhr.post(process.env.VUE_APP_LOGIN_PATH || '/user/login', this.student).catch(() => null)
          if (!response) return
          const { data } = response
          if (!data || Number(data.code) !== 200 || typeof data.data !== 'string' || !data.data) {
            this.$message.error((data && data.msg) || '登录失败')
            return
          }
          setToken(data.data)
        }
        await this.$router.replace({ name: 'Welcome' })
      } finally {
        this.loading = false
      }
    }
  }
}
</script>

