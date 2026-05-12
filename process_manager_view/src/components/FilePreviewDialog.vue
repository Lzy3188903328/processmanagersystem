<template>
  <el-dialog
    v-model="visible"
    :title="fileName"
    width="80%"
    top="5vh"
    destroy-on-close
    @close="handleClose"
  >
    <div class="preview-container" v-loading="loading">
      <!-- 图片预览 -->
      <div v-if="previewType === 'image'" class="preview-image-wrapper">
        <img :src="blobUrl" :alt="fileName" class="preview-image" @error="onImageError" />
      </div>

      <!-- PDF预览 -->
      <div v-else-if="previewType === 'pdf'" class="preview-pdf-wrapper">
        <iframe :src="blobUrl" class="preview-iframe" frameborder="0" />
      </div>

      <!-- Office文档预览 (Word/Excel/PPT) -->
      <div v-else-if="previewType === 'office'" class="preview-pdf-wrapper">
        <iframe :src="blobUrl" class="preview-iframe" frameborder="0" />
      </div>

      <!-- 文本预览 -->
      <div v-else-if="previewType === 'text'" class="preview-text-wrapper">
        <pre class="preview-text">{{ textContent }}</pre>
      </div>

      <!-- 不支持预览 -->
      <div v-else class="preview-unsupported">
        <el-icon :size="64" color="#c0c4cc"><Document /></el-icon>
        <p>该文件类型不支持在线预览</p>
        <p class="unsupported-tip">文件类型：{{ fileType }}</p>
        <el-button type="primary" @click="handleDownload">下载文件</el-button>
      </div>
    </div>
  </el-dialog>
</template>

<script setup>
import { ref, computed, watch } from 'vue'
import { Document } from '@element-plus/icons-vue'
import { getToken } from '@/utils/auth'

const props = defineProps({
  modelValue: Boolean,
  fileId: [Number, String],
  fileName: String,
  fileType: String
})

const emit = defineEmits(['update:modelValue', 'download'])

const visible = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const loading = ref(false)
const textContent = ref('')
const blobUrl = ref('')

const imageTypes = ['jpg', 'jpeg', 'png', 'gif', 'bmp', 'webp', 'svg']
const pdfTypes = ['pdf']
const officeTypes = ['doc', 'docx', 'xls', 'xlsx', 'ppt', 'pptx']
const textTypes = ['txt', 'csv', 'json', 'xml', 'html', 'css', 'js', 'ts', 'md', 'log', 'yml', 'yaml', 'ini', 'properties', 'sql', 'sh', 'bat']

const previewType = computed(() => {
  const ext = (props.fileType || '').toLowerCase()
  if (imageTypes.includes(ext)) return 'image'
  if (pdfTypes.includes(ext)) return 'pdf'
  if (officeTypes.includes(ext)) return 'office'
  if (textTypes.includes(ext)) return 'text'
  return 'unsupported'
})

const imageFailed = ref(false)

function onImageError() {
  imageFailed.value = true
}

function revokeBlobUrl() {
  if (blobUrl.value) {
    URL.revokeObjectURL(blobUrl.value)
    blobUrl.value = ''
  }
}

watch(() => props.modelValue, (val) => {
  if (!val) {
    textContent.value = ''
    imageFailed.value = false
    revokeBlobUrl()
    return
  }
  if (!props.fileId) return

  if (previewType.value === 'text') {
    loadTextContent()
  } else if (['image', 'pdf', 'office'].includes(previewType.value)) {
    loadBlobContent()
  }
})

async function loadBlobContent() {
  loading.value = true
  try {
    const token = getToken()
    const res = await fetch(`/api/files/${props.fileId}/preview`, {
      headers: { 'Authorization': `Bearer ${token}` }
    })
    if (res.ok) {
      revokeBlobUrl()
      const blob = await res.blob()
      blobUrl.value = URL.createObjectURL(blob)
    }
  } catch {
    // blobUrl stays empty, preview will show blank
  } finally {
    loading.value = false
  }
}

async function loadTextContent() {
  loading.value = true
  try {
    const token = getToken()
    const res = await fetch(`/api/files/${props.fileId}/preview`, {
      headers: { 'Authorization': `Bearer ${token}` }
    })
    if (res.ok) {
      textContent.value = await res.text()
    } else {
      textContent.value = '加载失败'
    }
  } catch {
    textContent.value = '加载失败'
  } finally {
    loading.value = false
  }
}

function handleClose() {
  textContent.value = ''
  revokeBlobUrl()
}

function handleDownload() {
  emit('download')
}
</script>

<style scoped>
.preview-container {
  min-height: 400px;
  max-height: 75vh;
  overflow: auto;
}
.preview-image-wrapper {
  display: flex;
  justify-content: center;
  align-items: center;
  min-height: 400px;
}
.preview-image {
  max-width: 100%;
  max-height: 70vh;
  object-fit: contain;
}
.preview-pdf-wrapper {
  width: 100%;
  height: 75vh;
}
.preview-iframe {
  width: 100%;
  height: 100%;
}
.preview-text-wrapper {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  max-height: 75vh;
  overflow: auto;
}
.preview-text {
  font-family: 'Consolas', 'Monaco', 'Courier New', monospace;
  font-size: 13px;
  line-height: 1.6;
  white-space: pre-wrap;
  word-wrap: break-word;
  margin: 0;
  color: #303133;
}
.preview-unsupported {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 300px;
  gap: 12px;
  color: #909399;
}
.preview-unsupported p {
  margin: 0;
  font-size: 16px;
}
.unsupported-tip {
  font-size: 13px !important;
  color: #c0c4cc;
}
</style>
