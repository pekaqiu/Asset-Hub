import { defineStore } from 'pinia'
import { authApi } from '../api'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: localStorage.getItem('asset-hub-token') || '',
    user: null
  }),
  getters: {
    isLoggedIn: (state) => !!state.token,
    isAdmin: (state) => state.user?.role === 'ADMIN',
    isArtist: (state) => state.user?.role === 'ARTIST' || state.user?.role === 'ADMIN'
  },
  actions: {
    async login(payload) {
      const data = await authApi.login(payload)
      this.token = data.token
      localStorage.setItem('asset-hub-token', data.token)
      await this.fetchMe()
    },
    async register(payload) {
      const data = await authApi.register(payload)
      this.token = data.token
      localStorage.setItem('asset-hub-token', data.token)
      await this.fetchMe()
    },
    async fetchMe() {
      if (!this.token) return null
      try {
        this.user = await authApi.me()
        return this.user
      } catch {
        this.logout()
        return null
      }
    },
    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem('asset-hub-token')
    }
  }
})

