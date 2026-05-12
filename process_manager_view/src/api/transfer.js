import request from '@/utils/request'

export function sendFile(data) {
  return request.post('/api/transfers/send', data)
}

export function getSentFiles(params) {
  return request.get('/api/transfers/sent', { params })
}

export function getReceivedFiles(params) {
  return request.get('/api/transfers/received', { params })
}

export function receiveFile(id, directoryId) {
  const params = directoryId ? { directoryId } : {}
  return request.put(`/api/transfers/${id}/receive`, null, { params })
}

export function rejectFile(id, data) {
  return request.put(`/api/transfers/${id}/reject`, data)
}

export function markAsRead(id) {
  return request.put(`/api/transfers/${id}/read`)
}

export function getAllTransfers(params) {
  return request.get('/api/transfers/admin', { params })
}

export function getUnreadCount() {
  return request.get('/api/transfers/unread-count')
}

export function recallFile(id) {
  return request.put(`/api/transfers/${id}/recall`)
}
