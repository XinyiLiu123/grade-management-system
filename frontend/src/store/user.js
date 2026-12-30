import { defineStore } from 'pinia'
import { authApi } from '@/api'

const TOKEN_KEY = 'gms_token'
const USER_KEY = 'gms_user'

export const useUserStore = defineStore('user', {
  state: () => ({
    token: localStorage.getItem(TOKEN_KEY) || '',
    user: JSON.parse(localStorage.getItem(USER_KEY) || 'null')
  }),

  getters: {
    role: (state) => state.user?.role || '',
    realName: (state) => state.user?.realName || '',
    isAdmin: (state) => state.user?.role === 'ADMIN',
    isTeacher: (state) => state.user?.role === 'TEACHER',
    isStudent: (state) => state.user?.role === 'STUDENT'
  },

  actions: {
    async login(form) {
      const res = await authApi.login(form)
      const data = res.data
      this.token = data.token
      this.user = data
      localStorage.setItem(TOKEN_KEY, data.token)
      localStorage.setItem(USER_KEY, JSON.stringify(data))
      return data
    },

    async loadMe() {
      const res = await authApi.me()
      this.user = res.data
      localStorage.setItem(USER_KEY, JSON.stringify(res.data))
      return res.data
    },

    logout() {
      this.token = ''
      this.user = null
      localStorage.removeItem(TOKEN_KEY)
      localStorage.removeItem(USER_KEY)
    }
  }
})
