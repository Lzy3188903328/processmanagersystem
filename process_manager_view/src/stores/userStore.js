import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi } from '@/api/auth'
import { setToken, removeToken, setUserInfo, getUserInfo, getToken } from '@/utils/auth'

export const useUserStore = defineStore('user', () => {
  const token = ref(getToken() || '')
  const userInfo = ref(getUserInfo() || {})

  const isLoggedIn = computed(() => !!token.value)
  const role = computed(() => userInfo.value.role || '')
  const isBoss = computed(() => role.value === 'BOSS')
  const isManager = computed(() => role.value === 'MANAGER')
  const departmentId = computed(() => userInfo.value.departmentId)

  async function login(loginForm) {
    const res = await loginApi(loginForm)
    const data = res.data
    token.value = data.token
    userInfo.value = data
    setToken(data.token)
    setUserInfo(data)
    return data
  }

  async function register(registerForm) {
    await registerApi(registerForm)
  }

  function logout() {
    token.value = ''
    userInfo.value = {}
    removeToken()
  }

  function updateUserInfo(partial) {
    userInfo.value = { ...userInfo.value, ...partial }
    setUserInfo(userInfo.value)
  }

  return { token, userInfo, isLoggedIn, role, isBoss, isManager, departmentId, login, register, logout, updateUserInfo }
})
