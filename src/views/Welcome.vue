<template>
  <el-container class="admin-shell">
    <el-header class="admin-header">
      <div>
        <el-button size="small" @click="collapsed = !collapsed" :aria-expanded="String(!collapsed)">
          {{ collapsed ? '展开菜单' : '折叠菜单' }}
        </el-button>
        <strong>软约管理系统</strong>
      </div>
      <el-button size="small" @click="logout">退出</el-button>
    </el-header>
    <el-container>
      <el-menu router :collapse="collapsed" :default-active="$route.path">
        <el-menu-item v-for="item in items" :key="item.path" :index="item.path" :aria-label="item.title">
          <i :class="item.icon"></i><span slot="title">{{ item.title }}</span>
        </el-menu-item>
      </el-menu>
      <el-main><router-view /></el-main>
    </el-container>
  </el-container>
</template>

<script>
import { clearToken } from '../utils/session'

export default {
  name: 'AdminWelcome',
  data: () => ({
    collapsed: false,
    items: [
      { path: '/welcome', title: '首页', icon: 'el-icon-house' },
      { path: '/courseManager', title: '课程管理', icon: 'el-icon-reading' },
      { path: '/userManager', title: '用户管理', icon: 'el-icon-user' },
      { path: '/orderManager', title: '订单管理', icon: 'el-icon-tickets' },
      { path: '/activity', title: '活动管理', icon: 'el-icon-picture-outline' }
    ]
  }),
  methods: {
    logout() {
      clearToken()
      return this.$router.replace({ name: 'Login' })
    }
  }
}
</script>

