<template>
  <el-card shadow="never" class="user-manager">
    <div class="user-manager__head">
      <div>
        <h2>用户管理</h2>
        <p class="user-manager__tip">
          {{ demoMode ? '演示模式：数据仅保存在当前页面内存中，刷新后恢复初始列表。' : canManage ? '数据来自后端接口，账号创建后不可修改。' : '登录账号可以查看自己的资料。' }}
        </p>
      </div>
      <el-button v-if="canManage" type="primary" icon="el-icon-plus" @click="openDialog('create')">新增用户</el-button>
    </div>

    <el-form :inline="true" class="user-manager__filter" @submit.native.prevent="handleSearch">
      <el-form-item label="关键字" for="user-manager-keyword">
        <el-input id="user-manager-keyword" v-model.trim="query.keyword" class="user-manager__keyword"
          placeholder="账号 / 姓名 / 手机号" maxlength="80" clearable />
      </el-form-item>
      <el-form-item label="角色" for="user-manager-role">
        <el-select id="user-manager-role" v-model="query.role" class="user-manager__role" placeholder="全部角色" clearable>
          <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value" />
        </el-select>
      </el-form-item>
      <el-form-item>
        <el-button type="primary" native-type="submit" icon="el-icon-search">查询</el-button>
        <el-button icon="el-icon-refresh-left" @click="resetQuery">重置</el-button>
      </el-form-item>
    </el-form>

    <el-table v-loading="loading" :data="rows" border stripe
      :empty-text="loadFailed ? '列表加载失败，请点击查询重试' : '暂无符合条件的用户'">
      <el-table-column prop="username" label="账号" min-width="110" show-overflow-tooltip />
      <el-table-column label="姓名" min-width="90" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ row.name || '—' }}</template>
      </el-table-column>
      <el-table-column label="手机号" min-width="130">
        <template slot-scope="{ row }">{{ row.phone || '—' }}</template>
      </el-table-column>
      <el-table-column label="角色" min-width="90">
        <template slot-scope="{ row }">
          <el-tag size="small" :type="roleTagType(row.role)">{{ roleLabel(row.role) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="状态" min-width="90">
        <template slot-scope="{ row }">
          <el-switch v-if="canManage" v-model="row.status" :active-value="1" :inactive-value="0"
            :disabled="pendingStatuses[row.id]" @change="toggleStatus(row)" />
          <span v-else>{{ row.status === 1 ? '启用' : '禁用' }}</span>
        </template>
      </el-table-column>
      <el-table-column label="创建时间" min-width="160" show-overflow-tooltip>
        <template slot-scope="{ row }">{{ row.createdAt || '—' }}</template>
      </el-table-column>
      <el-table-column v-if="canManage" label="操作" width="130" align="center">
        <template slot-scope="{ row }">
          <el-button type="text" @click="openDialog('edit', row)">编辑</el-button>
          <el-button type="text" class="user-manager__danger" @click="removeUser(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-pagination class="user-manager__pager" background layout="total, sizes, prev, pager, next"
      :total="pagination.total" :current-page="pagination.page" :page-size="pagination.size"
      :page-sizes="[5, 10, 20]" @current-change="handlePageChange" @size-change="handleSizeChange" />

    <el-dialog :title="dialogMode === 'create' ? '新增用户' : '编辑用户'" :visible.sync="dialogVisible"
      width="480px" :close-on-click-modal="false" @closed="resetForm">
      <el-form ref="form" :model="form" :rules="rules" label-width="90px">
        <el-form-item label="账号" prop="username" for="managed-username">
          <el-input id="managed-username" v-model.trim="form.username" :disabled="dialogMode === 'edit'" maxlength="16"
            placeholder="字母开头，3-16 位字母、数字或下划线" />
        </el-form-item>
        <el-form-item label="姓名" prop="name" for="managed-name">
          <el-input id="managed-name" v-model.trim="form.name" maxlength="12" placeholder="请输入姓名" />
        </el-form-item>
        <el-form-item label="手机号" prop="phone" for="managed-phone">
          <el-input id="managed-phone" v-model.trim="form.phone" maxlength="11" placeholder="选填，11 位手机号" />
        </el-form-item>
        <el-form-item v-if="dialogMode === 'create'" label="初始密码" prop="password" for="managed-password">
          <el-input id="managed-password" v-model="form.password" type="password" show-password maxlength="20"
            placeholder="至少 6 位" autocomplete="new-password" />
        </el-form-item>
        <el-form-item label="角色" prop="role" for="managed-role">
          <el-select id="managed-role" v-model="form.role" placeholder="请选择角色">
            <el-option v-for="item in roleOptions" :key="item.value" :label="item.label" :value="item.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
          <el-switch v-model="form.status" :active-value="1" :inactive-value="0" active-text="启用" inactive-text="禁用" />
        </el-form-item>
      </el-form>
      <span slot="footer">
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" :loading="saving" @click="submit">保存</el-button>
      </span>
    </el-dialog>
  </el-card>
</template>

<script>
import { demoMode } from '../../utils/session'

const roleOptions = [
  { value: 'admin', label: '管理员', tag: 'danger' },
  { value: 'teacher', label: '教师', tag: 'warning' },
  { value: 'student', label: '学生', tag: 'success' }
]

const emptyForm = () => ({ id: null, username: '', name: '', phone: '', password: '', role: 'student', status: 1 })

const pad = value => String(value).padStart(2, '0')
const nowText = () => {
  const date = new Date()
  return `${date.getFullYear()}-${pad(date.getMonth() + 1)}-${pad(date.getDate())} ${pad(date.getHours())}:${pad(date.getMinutes())}:${pad(date.getSeconds())}`
}

const createDemoUsers = () => [
  { id: 1, username: 'admin', name: '张明', phone: '13800000001', role: 'admin', status: 1, createdAt: '2026-03-02 09:12:00' },
  { id: 2, username: 'liyan', name: '李艳', phone: '13800000002', role: 'teacher', status: 1, createdAt: '2026-03-05 14:30:12' },
  { id: 3, username: 'wangqiang', name: '王强', phone: '13800000003', role: 'teacher', status: 0, createdAt: '2026-03-11 10:02:45' },
  { id: 4, username: 'chenlin', name: '陈琳', phone: '13800000004', role: 'student', status: 1, createdAt: '2026-04-01 08:55:20' },
  { id: 5, username: 'zhaolei', name: '赵磊', phone: '13800000005', role: 'student', status: 1, createdAt: '2026-04-08 19:20:03' },
  { id: 6, username: 'sunyue', name: '孙玥', phone: '', role: 'student', status: 0, createdAt: '2026-04-15 11:40:58' },
  { id: 7, username: 'zhouyi', name: '周毅', phone: '13800000007', role: 'teacher', status: 1, createdAt: '2026-05-06 16:08:33' },
  { id: 8, username: 'wuxin', name: '吴欣', phone: '13800000008', role: 'student', status: 1, createdAt: '2026-05-21 09:27:11' }
]

export default {
  name: 'UserManager',
  data: () => ({
    demoMode,
    canManage: demoMode,
    loading: false,
    loadFailed: false,
    loadSequence: 0,
    saving: false,
    pendingStatuses: {},
    rows: [],
    users: createDemoUsers(),
    roleOptions,
    query: { keyword: '', role: '' },
    pagination: { page: 1, size: 10, total: 0 },
    dialogVisible: false,
    dialogMode: 'create',
    form: emptyForm()
  }),
  computed: {
    rules() {
      return {
        username: [
          { required: true, message: '请输入账号', trigger: 'blur' },
          { pattern: /^[a-zA-Z][a-zA-Z0-9_]{2,15}$/, message: '字母开头，3-16 位字母、数字或下划线', trigger: 'blur' }
        ],
        name: [{ required: true, message: '请输入姓名', trigger: 'blur' }],
        phone: [{ pattern: /^1[3-9]\d{9}$/, message: '请输入正确的 11 位手机号', trigger: 'blur' }],
        password: this.dialogMode === 'create'
          ? [
            { required: true, message: '请输入初始密码', trigger: 'blur' },
            { min: 6, message: '密码至少 6 位', trigger: 'blur' }
          ]
          : [],
        role: [{ required: true, message: '请选择角色', trigger: 'change' }]
      }
    }
  },
  created() {
    this.load()
  },
  methods: {
    roleLabel(value) {
      const item = this.roleOptions.find(role => role.value === value)
      return item ? item.label : '未知'
    },
    roleTagType(value) {
      const item = this.roleOptions.find(role => role.value === value)
      return item ? item.tag : 'info'
    },
    async load() {
      const sequence = ++this.loadSequence
      this.loading = true
      this.loadFailed = false
      try {
        if (demoMode) {
          const { keyword, role } = this.query
          const text = keyword.toLowerCase()
          const matched = this.users.filter(user => {
            const hitKeyword = !text || [user.username, user.name, user.phone]
              .some(value => String(value).toLowerCase().includes(text))
            return hitKeyword && (!role || user.role === role)
          })
          const start = (this.pagination.page - 1) * this.pagination.size
          this.pagination.total = matched.length
          this.rows = matched.slice(start, start + this.pagination.size)
          return
        }

        const response = await this.$xhr.get('/user/list', {
          params: { page: this.pagination.page, pageSize: this.pagination.size, keyword: this.query.keyword, role: this.query.role }
        }).catch(() => null)
        if (sequence !== this.loadSequence) return
        if (!response) {
          this.rows = []
          this.pagination.total = 0
          this.loadFailed = true
          return
        }
        const { data } = response
        if (!data || Number(data.code) !== 200 || !data.data) {
          this.rows = []
          this.pagination.total = 0
          this.loadFailed = true
          this.$message.error((data && data.msg) || '获取用户列表失败')
          return
        }
        const payload = data.data
        const list = Array.isArray(payload) ? payload : payload.records || payload.list || []
        this.rows = list
        this.pagination.total = Number(payload.total) || list.length
        this.canManage = payload.canManage === true
      } finally {
        if (sequence === this.loadSequence) this.loading = false
      }
    },
    handleSearch() {
      this.pagination.page = 1
      this.load()
    },
    resetQuery() {
      this.query.keyword = ''
      this.query.role = ''
      this.handleSearch()
    },
    handlePageChange(page) {
      if (page < 1 || page === this.pagination.page) return
      this.pagination.page = page
      this.load()
    },
    handleSizeChange(size) {
      if (size === this.pagination.size) return
      this.pagination.size = size
      this.pagination.page = 1
      this.load()
    },
    openDialog(mode, row) {
      this.dialogMode = mode
      this.form = mode === 'edit' && row ? { ...emptyForm(), ...row, password: '' } : emptyForm()
      this.dialogVisible = true
      this.$nextTick(() => this.$refs.form && this.$refs.form.clearValidate())
    },
    resetForm() {
      this.form = emptyForm()
      if (this.$refs.form) this.$refs.form.clearValidate()
    },
    submit() {
      this.$refs.form.validate(async valid => {
        if (!valid || this.saving) return
        this.saving = true
        try {
          await this.saveUser()
        } finally {
          this.saving = false
        }
      })
    },
    async saveUser() {
      const form = this.form
      if (demoMode) {
        if (this.dialogMode === 'create') {
          if (this.users.some(user => user.username === form.username)) {
            this.$message.warning('该账号已存在，请更换')
            return
          }
          const nextId = this.users.reduce((max, user) => Math.max(max, user.id), 0) + 1
          this.users = [{ ...form, id: nextId, createdAt: nowText() }, ...this.users]
          this.pagination.page = 1
        } else {
          this.users = this.users.map(user => (user.id === form.id ? { ...user, ...form } : user))
        }
        this.dialogVisible = false
        this.$message.success(this.dialogMode === 'create' ? '新增成功' : '保存成功')
        this.load()
        return
      }

      const payload = { ...form }
      if (!payload.password) delete payload.password
      const response = await this.$xhr.post(this.dialogMode === 'create' ? '/user/add' : '/user/update', payload)
        .catch(() => null)
      if (!response) return
      const { data } = response
      if (!data || Number(data.code) !== 200) {
        this.$message.error((data && data.msg) || '保存失败')
        return
      }
      this.dialogVisible = false
      this.$message.success(this.dialogMode === 'create' ? '新增成功' : '保存成功')
      if (this.dialogMode === 'create') this.pagination.page = 1
      this.load()
    },
    async toggleStatus(row) {
      const next = row.status
      if (demoMode) {
        this.$message.success(next === 1 ? '已启用该用户' : '已禁用该用户')
        return
      }
      this.$set(this.pendingStatuses, row.id, true)
      const response = await this.$xhr.post('/user/status', { id: row.id, status: next }).catch(() => null)
      this.$delete(this.pendingStatuses, row.id)
      const { data } = response || {}
      if (!response || !data || Number(data.code) !== 200) {
        row.status = next === 1 ? 0 : 1
        if (response) this.$message.error((data && data.msg) || '状态更新失败')
        return
      }
      this.$message.success('状态已更新')
    },
    async removeUser(row) {
      const confirmed = await this.$confirm(`确定删除用户「${row.name}」吗？删除后不可恢复。`, '删除确认', {
        type: 'warning', confirmButtonText: '删除', cancelButtonText: '取消'
      }).then(() => true).catch(() => false)
      if (!confirmed) return

      if (demoMode) {
        this.users = this.users.filter(user => user.id !== row.id)
        this.$message.success('删除成功')
      } else {
        const response = await this.$xhr.post('/user/delete', { id: row.id }).catch(() => null)
        if (!response) return
        const { data } = response
        if (!data || Number(data.code) !== 200) {
          this.$message.error((data && data.msg) || '删除失败')
          return
        }
        this.$message.success((data && data.msg) || '删除成功')
      }
      if (this.rows.length === 1 && this.pagination.page > 1) this.pagination.page -= 1
      this.load()
    }
  }
}
</script>

<style scoped>
.user-manager__head { display: flex; flex-wrap: wrap; gap: 12px; align-items: flex-start; justify-content: space-between; }
.user-manager__head h2 { margin: 0 0 4px; font-size: 18px; }
.user-manager__tip { margin: 0; color: #8492a6; font-size: 13px; }
.user-manager__filter { margin-top: 16px; }
.user-manager__keyword { width: 220px; }
.user-manager__role { width: 140px; }
.user-manager__danger { color: #f56c6c; }
.user-manager__pager { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>
