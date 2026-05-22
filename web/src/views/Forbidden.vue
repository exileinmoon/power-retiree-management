<template>
  <el-result icon="warning" title="无权限访问" sub-title="当前账号未被授予访问该功能的权限">
    <template #extra>
      <el-button type="primary" @click="$router.push('/')">返回首页</el-button>
    </template>
  </el-result>
</template>

<script setup>
</script>

