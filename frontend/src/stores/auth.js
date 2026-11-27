import { defineStore } from 'pinia'
import { loginRequest, registerRequest, getMe } from '@/api/auth'
import {
  clearStoredAuth,
  getStoredToken,
  getStoredUser,
  saveAuth,
  updateStoredUser
} from '@/utils/authStorage'

export const useAuthStore = defineStore('auth', {
  state: () => ({
    token: getStoredToken(),
    user: getStoredUser(),
    initialized: false
  }),

  getters: {
    isLoggedIn: (state) => Boolean(state.token),
    isAdmin: (state) => state.user?.role === 'ADMIN',
    displayName: (state) => state.user?.nickname || state.user?.username || '校园用户'
  },

  actions: {
    async login(credentials, remember = true) {
      const data = await loginRequest(credentials)
      this.token = data.token
      this.user = data.user
      this.initialized = true
      saveAuth(data.token, data.user, remember)
      return data
    },

    async register(payload) {
      return registerRequest(payload)
    },

    async ensureSession() {
      if (this.initialized) return
      if (!this.token) {
        this.initialized = true
        return
      }
      if (this.user) {
        this.initialized = true
        return
      }
      try {
        const user = await getMe({ silentError: true })
        this.user = user
        updateStoredUser(user)
      } catch (error) {
        if (error.status === 401) {
          this.clearSession()
        }
      } finally {
        this.initialized = true
      }
    },

    async refreshProfile() {
      if (!this.token) return null
      const user = await getMe({ silentError: true })
      this.user = user
      updateStoredUser(user)
      return user
    },

    setUser(user) {
      this.user = user
      updateStoredUser(user)
    },

    clearSession() {
      this.token = ''
      this.user = null
      this.initialized = true
      clearStoredAuth()
    },

    logout() {
      this.clearSession()
    }
  }
})
