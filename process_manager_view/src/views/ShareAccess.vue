<template>
  <div class="share-page">
    <div class="share-card" v-if="!loading">
      <template v-if="fileInfo">
        <el-icon :size="48" color="#409EFF"><Document /></el-icon>
        <h2>{{ fileInfo.originalName }}</h2>
        <p class="file-meta">{{ formatSize(fileInfo.fileSize) }} · {{ fileInfo.fileType?.toUpperCase() }}</p>

        <div v-if="needPassword" class="password-section">
          <el-input v-model="password" placeholder="请输入分享密码" type="password" show-password @keyup.enter="doDownload" />
          <el-button type="primary" :loading="downloading" @click="doDownload">下载文件</el-button>
        </div>
        <div v-else>
          <el-button type="primary" size="large" :loading="downloading" @click="doDownload">下载文件</el-button>
        </div>
      </template>
      <div v-else class="error-section">
        <el-icon :size="48" color="#F56C6C"><CircleClose /></el-icon>
        <p>{{ errorMsg }}</p>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { Document, CircleClose } from '@element-plus/icons-vue'
import { getShareInfo } from '@/api/share'
import { formatSize } from '@/utils/format'

const route = useRoute()
const token = route.params.token

const fileInfo = ref(null)
const loading = ref(true)
const needPassword = ref(false)
const password = ref('')
const downloading = ref(false)
const errorMsg = ref('')

onMounted(async () => {
  try {
    const res = await getShareInfo(token)
    fileInfo.value = res.data
    needPassword.value = !!fileInfo.value?.hasPassword
  } catch (e) {
    errorMsg.value = e?.response?.data?.message || '分享链接无效或已过期'
  } finally {
    loading.value = false
  }
})

function doDownload() {
  downloading.value = true
  let url = `/api/share/${token}/download`
  if (password.value) {
    url += `?password=${encodeURIComponent(password.value)}`
  }
  fetch(url)
    .then(res => {
      if (res.ok) return res.blob()
      return res.json().then(data => { throw new Error(data.message || '下载失败') })
    })
    .then(blob => {
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = fileInfo.value.originalName
      link.click()
      window.URL.revokeObjectURL(url)
    })
    .catch(e => {
      errorMsg.value = e.message
      needPassword.value = true
    })
    .finally(() => {
      downloading.value = false
    })
}
</script>

<style scoped>
.share-page {
  height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}
.share-card {
  background: #fff;
  border-radius: 16px;
  padding: 48px;
  text-align: center;
  min-width: 360px;
  box-shadow: 0 20px 60px rgba(0,0,0,0.2);
}
.share-card h2 {
  margin: 16px 0 8px;
  font-size: 20px;
  color: #303133;
  word-break: break-all;
}
.file-meta {
  color: #909399;
  font-size: 14px;
  margin-bottom: 24px;
}
.password-section {
  display: flex;
  flex-direction: column;
  gap: 12px;
  max-width: 280px;
  margin: 0 auto;
}
.error-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
}
.error-section p {
  color: #F56C6C;
  font-size: 16px;
}
</style>
