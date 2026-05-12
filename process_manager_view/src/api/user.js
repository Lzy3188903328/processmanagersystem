import request from '@/utils/request'

export function getUsers(params) {
  return request.get('/api/users', { params })
}

export function getCurrentUser() {
  return request.get('/api/users/me')
}

export function getUser(id) {
  return request.get(`/api/users/${id}`)
}

export function getUsersByDepartment(departmentId) {
  return request.get(`/api/users/by-department/${departmentId}`)
}

export function getReceivers(params) {
  return request.get('/api/users/receivers', { params })
}

export function createUser(data) {
  return request.post('/api/users', data)
}

export function updateUser(id, data) {
  return request.put(`/api/users/${id}`, data)
}

export function disableUser(id) {
  return request.put(`/api/users/${id}/disable`)
}

export function enableUser(id) {
  return request.put(`/api/users/${id}/enable`)
}

export function resetPassword(id) {
  return request.put(`/api/users/${id}/reset-password`)
}

export function changePassword(data) {
  return request.put('/api/users/change-password', data)
}

export function uploadAvatar(file) {
  const formData = new FormData()
  formData.append('file', file)
  return request.post('/api/users/avatar', formData, {
    headers: { 'Content-Type': 'multipart/form-data' }
  })
}
