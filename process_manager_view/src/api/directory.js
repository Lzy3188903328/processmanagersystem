import request from '@/utils/request'

export function getDirectories(params) {
  return request.get('/api/directories', { params })
}

export function createDirectory(data) {
  return request.post('/api/directories', data)
}

export function updateDirectory(id, directoryName) {
  return request.put(`/api/directories/${id}`, directoryName, {
    headers: { 'Content-Type': 'application/json' }
  })
}

export function deleteDirectory(id) {
  return request.delete(`/api/directories/${id}`)
}
