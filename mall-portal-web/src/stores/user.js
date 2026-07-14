import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as apiLogin, register as apiRegister } from '@/api/member'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('mall_token') || '')
  const userInfo = ref(JSON.parse(localStorage.getItem('mall_user') || 'null'))

  const isLoggedIn = computed(() => !!token.value)
  const nickname = computed(() => userInfo.value?.nickname || userInfo.value?.username || '')

  async function login(loginData) {
    const res = await apiLogin(loginData)
    token.value = res.data.token
    userInfo.value = res.data.member
    localStorage.setItem('mall_token', res.data.token)
    localStorage.setItem('mall_user', JSON.stringify(res.data.member))
    return res
  }

  async function register(registerData) {
    const res = await apiRegister(registerData)
    return res
  }

  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('mall_token')
    localStorage.removeItem('mall_user')
  }

  function setUserInfo(info) {
    userInfo.value = info
    localStorage.setItem('mall_user', JSON.stringify(info))
  }

  return { token, userInfo, isLoggedIn, nickname, login, register, logout, setUserInfo }
})
