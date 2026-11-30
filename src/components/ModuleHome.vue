<template>
  <el-card shadow="never">
    <h2>{{ title }}</h2>
    <p>这是菜单与路由示例。业务数据需另外接入。</p>
  </el-card>
</template>

<script>
export default { name: 'ModuleHome', props: { title: { type: String, required: true } } }
</script>
