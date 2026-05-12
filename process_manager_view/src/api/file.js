import request from '@/utils/request'

export function uploadFile(formData, config = {}) {
  return request.post('/api/files/upload', formData, {
    headers: { 'Content-Type': 'multipart/form-data' },
    ...config,
  })
}

export function getFiles(params) {
  return request.get('/api/files', { params })
}

export function moveFile(id, directoryId) {
  return request.put(`/api/files/${id}/move`, null, { params: { directoryId } })
}

export function getFile(id) {
  return request.get(`/api/files/${id}`)
}

export function getDownloadUrl(id) {
  return `/api/files/${id}/download`
}

export function getPreviewUrl(id) {
  return `/api/files/${id}/preview`
}

export function archiveFile(id, data) {
  return request.put(`/api/files/${id}/archive`, data)
}

export function unarchiveFile(id) {
  return request.put(`/api/files/${id}/unarchive`)
}

export function deleteFile(id) {
  return request.delete(`/api/files/${id}`)
}

export function renameFile(id, originalName) {
  return request.put(`/api/files/${id}/rename`, { originalName })
}

export function batchDeleteFiles(ids) {
  return request.post('/api/files/batch-delete', ids)
}

export function batchArchiveFiles(ids) {
  return request.put('/api/files/batch-archive', ids)
}
