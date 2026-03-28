import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  const accessToken = ref<string | null>(localStorage.getItem('accessToken'))
  const isAuthenticated = computed(() => !!accessToken.value)

  async function register(email: string, password: string) {
    const { data } = await authApi.register(email, password)
    saveTokens(data.accessToken, data.refreshToken)
  }

  async function login(email: string, password: string) {
    const { data } = await authApi.login(email, password)
    saveTokens(data.accessToken, data.refreshToken)
  }

  async function logout() {
    try {
      await authApi.logout()
    } finally {
      clearTokens()
    }
  }

  function saveTokens(access: string, refresh: string) {
    accessToken.value = access
    localStorage.setItem('accessToken', access)
    localStorage.setItem('refreshToken', refresh)
  }

  function clearTokens() {
    accessToken.value = null
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
  }

  return { isAuthenticated, register, login, logout }
})
