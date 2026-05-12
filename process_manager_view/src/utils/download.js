import { getToken } from '@/utils/auth'
import { ElMessage } from 'element-plus'

export function downloadFile(fileId, fileName) {
  const token = getToken()
  fetch(`/api/files/${fileId}/download`, {
    headers: { 'Authorization': `Bearer ${token}` }
  })
    .then(res => { if (res.ok) return res.blob(); throw new Error('下载失败') })
    .then(blob => {
      const url = window.URL.createObjectURL(blob)
      const link = document.createElement('a')
      link.href = url
      link.download = fileName
      link.click()
      window.URL.revokeObjectURL(url)
    })
    .catch(() => ElMessage.error('下载失败'))
}
