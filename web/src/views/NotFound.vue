<template>
  <el-result icon="error" title="页面不存在" sub-title="请检查访问路径是否正确">
    <template #extra>
      <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
    </template>
  </el-result>
</template>

<script setup>
</script>

