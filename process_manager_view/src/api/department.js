import request from '@/utils/request'

export function getDepartments() {
  return request.get('/api/departments')
}

export function getDepartmentPage(params) {
  return request.get('/api/departments/page', { params })
}

export function getDepartment(id) {
  return request.get(`/api/departments/${id}`)
}

export function addDepartment(data) {
  return request.post('/api/departments', data)
}

export function updateDepartment(id, data) {
  return request.put(`/api/departments/${id}`, data)
}

export function deleteDepartment(id) {
  return request.delete(`/api/departments/${id}`)
}

export function getDepartmentUsers(id) {
  return request.get(`/api/departments/${id}/users`)
}
