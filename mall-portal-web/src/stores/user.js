import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as apiLogin, register as apiRegister } from '@/api/member'
import { getMemberInfo } from '@/api/member'

const safeParse = (val) => {
  try { return JSON.parse(val) } catch { return null }
}

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('mall_token') || '')
  const userInfo = ref(safeParse(localStorage.getItem('mall_user')))

  const isLoggedIn = computed(() => !!token.value)
  const nickname = computed(() => userInfo.value?.nickname || userInfo.value?.username || '')

  async function login(loginData) {
    // 1. 登录获取 token
    const res = await apiLogin(loginData)
    token.value = res.data.token
    localStorage.setItem('mall_token', res.data.token)
    // 2. 获取用户信息
    await fetchUserInfo()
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

  async function fetchUserInfo() {
    try {
      const res = await getMemberInfo()
      if (res.data) {
        userInfo.value = res.data
        localStorage.setItem('mall_user', JSON.stringify(res.data))
      }
    } catch { /* ignore */ }
  }

  return { token, userInfo, isLoggedIn, nickname, login, register, logout, fetchUserInfo }
})
