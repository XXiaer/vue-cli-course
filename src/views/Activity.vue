<template>
  <el-card shadow="never">
    <h2>活动管理</h2>
    <p>{{ demoMode ? '演示模式：图片仅在本页预览，不发送到服务器。' : '支持上传 JPG 图片，最大 10 MB。' }}</p>
    <el-upload action="/activity/upload" accept="image/jpeg,.jpg,.jpeg" list-type="picture-card"
      :before-upload="validateImage" :http-request="uploadImage" :on-preview="previewImage"
      :on-success="uploadSuccess" :file-list="fileList">
      <i class="el-icon-plus"></i>
    </el-upload>
    <el-dialog title="图片预览" :visible.sync="previewVisible">
      <img v-if="previewUrl" class="activity-preview" :src="previewUrl" alt="活动图片" />
    </el-dialog>
  </el-card>
</template>

<script>
import { demoMode } from '../utils/session'

export default {
  name: 'ActivityManager',
  data: () => ({ demoMode, previewVisible: false, previewUrl: '', fileList: [] }),
  methods: {
    validateImage(file) {
      if (file.type !== 'image/jpeg' || file.size > 10 * 1024 * 1024) {
        this.$message.error('请选择不超过 10 MB 的 JPG 图片')
        return false
      }
      return true
    },
    async uploadImage({ file, action, onProgress }) {
      if (demoMode) return {}
      const form = new FormData()
      form.append('file', file)
      const { data } = await this.$xhr.post(action, form, {
        onUploadProgress: event => onProgress({ percent: (event.progress || 0) * 100 })
      })
      if (data && data.code != null && Number(data.code) !== 200) {
        const message = data.msg || '上传失败'
        this.$message.error(message)
        throw new Error(message)
      }
      return data
    },
    uploadSuccess() {
      this.$message.success(demoMode ? '图片已添加到本地预览' : '上传成功')
    },
    previewImage(file) {
      this.previewUrl = file.url
      this.previewVisible = true
    }
  }
}
</script>

