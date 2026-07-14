import { defineStore } from 'pinia'
import { login as loginApi, getUserInfo, logout as logoutApi } from '@/api/auth'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    name: '',
    avatar: '',
    roles: [],
    menus: []
  }),
  actions: {
    async login(username, password) {
      const res = await loginApi(username, password)
      this.token = res.data.tokenHead + res.data.token
      localStorage.setItem('token', this.token)
    },
    async getInfo() {
      const res = await getUserInfo()
      const { username, menus, icon } = res.data
      this.name = username
      this.avatar = icon
      this.menus = menus
    },
    async logout() {
      await logoutApi()
      this.token = ''
      this.name = ''
      this.avatar = ''
      this.menus = []
      this.roles = []
      localStorage.removeItem('token')
    }
  }
})
