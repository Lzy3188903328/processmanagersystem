export function getToken() {
  return localStorage.getItem('token')
}

export function setToken(token) {
  localStorage.setItem('token', token)
}

export function removeToken() {
  localStorage.removeItem('token')
  localStorage.removeItem('userInfo')
}

export function getUserInfo() {
  const info = localStorage.getItem('userInfo')
  return info ? JSON.parse(info) : null
}

export function setUserInfo(info) {
  localStorage.setItem('userInfo', JSON.stringify(info))
}

export function isAuthenticated() {
  return !!getToken()
}

export function isBoss() {
  const user = getUserInfo()
  return user && user.role === 'BOSS'
}

export function isManager() {
  const user = getUserInfo()
  return user && user.role === 'MANAGER'
}

export function isEmployee() {
  const user = getUserInfo()
  return user && user.role === 'EMPLOYEE'
}
