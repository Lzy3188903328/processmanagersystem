import request from '@/utils/request'

export function createShare(data) {
  return request.post('/api/share', data)
}

export function getShareInfo(token) {
  return request.get(`/api/share/${token}`)
}
