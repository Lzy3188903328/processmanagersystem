<template>
  <div class="not-found">
    <div class="not-found-content">
      <el-icon :size="120" color="#d1d5db"><Warning /></el-icon>
      <h1>404</h1>
      <p>抱歉，您访问的页面不存在</p>
      <el-button type="primary" size="large" @click="$router.push('/')">
        <el-icon><HomeFilled /></el-icon>
        返回首页
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { Warning, HomeFilled } from '@element-plus/icons-vue'
</script>

<style scoped>
.not-found {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--bg-body);
}
.not-found-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  text-align: center;
  padding: 40px;
}
.not-found h1 {
  font-size: 80px;
  color: var(--text-muted);
  margin: 0;
  line-height: 1;
  font-weight: 800;
  letter-spacing: -2px;
}
.not-found p {
  font-size: 16px;
  color: var(--text-secondary);
  margin: 0;
}
</style>
