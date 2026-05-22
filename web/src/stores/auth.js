import { defineStore } from 'pinia'
import { login as apiLogin, me as apiMe } from '../api/system'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('token') || '',
    userId: null,
    username: '',
    realName: '',
    retireeId: null,
    roles: [],
    perms: [],
    loaded: false
  }),
  actions: {
    async login(username, password) {
      const data = await apiLogin({ username, password })
      this.token = data?.token || ''
      localStorage.setItem('token', this.token)
      this.loaded = false
      await this.fetchMe()
    },
    async fetchMe() {
      const data = await apiMe()
      this.userId = data?.userId ?? null
      this.username = data?.username || ''
      this.realName = data?.realName || ''
      this.retireeId = data?.retireeId ?? null
      this.roles = Array.isArray(data?.roles) ? data.roles : []
      this.perms = Array.isArray(data?.perms) ? data.perms : []
      this.loaded = true
    },
    logout() {
      this.token = ''
      this.userId = null
      this.username = ''
      this.realName = ''
      this.retireeId = null
      this.roles = []
      this.perms = []
      this.loaded = false
      localStorage.removeItem('token')
    },
    hasPerm(perm) {
      if (!perm) return true
      return this.perms.includes(perm)
    }
  }
})
