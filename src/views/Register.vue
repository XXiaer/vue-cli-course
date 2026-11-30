<template>
  <main class="login-page">
    <el-card class="login-panel">
      <h1>注册账号</h1>
      <el-form label-position="top" @submit.native.prevent="register">
        <el-form-item label="用户名" for="register-name" :error="errors.name">
          <el-input id="register-name" v-model.trim="name" placeholder="请输入用户名" autocomplete="username"
            maxlength="80" @input="errors.name = ''" />
        </el-form-item>
        <el-form-item label="密码" for="register-password" :error="errors.password">
          <el-input id="register-password" v-model="password" type="password" placeholder="至少 8 个字符"
            autocomplete="new-password" @input="errors.password = ''; errors.confirmation = ''" />
        </el-form-item>
        <el-form-item label="确认密码" for="register-confirmation" :error="errors.confirmation">
          <el-input id="register-confirmation" v-model="confirmation" type="password" placeholder="请再次输入密码"
            autocomplete="new-password" @input="errors.confirmation = ''" />
        </el-form-item>
        <el-button native-type="submit" type="primary" :loading="loading" class="login-button">注册</el-button>
      </el-form>
      <p class="auth-navigation">已有账号？<router-link :to="{ name: 'Login' }">返回登录</router-link></p>
    </el-card>
  </main>
</template>

<script>
export default {
  name: 'UserRegister',
  data: () => ({
    name: '',
    password: '',
    confirmation: '',
    loading: false,
    errors: { name: '', password: '', confirmation: '' }
  }),
  methods: {
    validate() {
      const { name, password, confirmation } = this
      if (!name) this.errors.name = '请输入用户名'
      if (!password.trim() || [...password].length < 8) {
        this.errors.password = '密码至少需要 8 个字符'
      } else if (new TextEncoder().encode(password).length > 72) {
        this.errors.password = '密码过长，请缩短后重试'
      }
      if (!confirmation) {
        this.errors.confirmation = '请确认密码'
      } else if (confirmation !== password) {
        this.errors.confirmation = '两次输入的密码不一致'
      }
      return Object.values(this.errors).every(error => !error)
    },
    async register() {
      if (this.loading || !this.validate()) return

      this.loading = true
      try {
        const { name, password } = this
        const response = await this.$xhr.post('/user/register', { name, password }).catch(() => null)
        if (!response) return
        const { data } = response
        if (!data || Number(data.code) !== 200) {
          this.$message.error((data && data.msg) || '注册失败')
          return
        }
        this.$message.success('注册成功，请登录')
        if (this.$route.name === 'Register') await this.$router.replace({ name: 'Login' })
      } finally {
        this.loading = false
      }
    }
  }
}
</script>
