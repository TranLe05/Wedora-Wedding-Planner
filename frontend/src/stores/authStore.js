import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { authApi } from '@/features/auth/api/authApi'
import { useWeddingStore } from '@/stores/weddingStore'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('accessToken'))
  const refreshToken = ref(localStorage.getItem('refreshToken'))
  const currentUser = ref(null)
  const loading = ref(false)
  const initialized = ref(false)

  const isAuthenticated = computed(() => {
    return Boolean(token.value && currentUser.value)
  })

  async function register(payload) {
    const response = await authApi.register(payload)
    return response.data
  }

  async function login(payload) {
    const response = await authApi.login(payload)
    const data = response.data

    saveTokens(data)

    await fetchCurrentUser()

    return data
  }

  function saveTokens(data) {
    token.value = data.accessToken
    refreshToken.value = data.refreshToken
    localStorage.setItem('accessToken', data.accessToken)
    localStorage.setItem('refreshToken', data.refreshToken)
  }

  async function fetchCurrentUser() {
    if (!token.value && !refreshToken.value) {
      currentUser.value = null
      return null
    }

    const response = await authApi.getMe()
    token.value = localStorage.getItem('accessToken')
    refreshToken.value = localStorage.getItem('refreshToken')
    currentUser.value = response.data

    return currentUser.value
  }

  async function initialize() {
    if (initialized.value) return

    loading.value = true

    try {
      if (token.value || refreshToken.value) {
        await fetchCurrentUser()
      }
    } catch {
      logout()
    } finally {
      loading.value = false
      initialized.value = true
    }
  }

  function logout() {
    token.value = null
    refreshToken.value = null
    currentUser.value = null
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('selectedWeddingId')
    useWeddingStore().clearWeddings()
  }

  return {
    token,
    refreshToken,
    currentUser,
    loading,
    initialized,
    isAuthenticated,
    register,
    login,
    fetchCurrentUser,
    initialize,
    saveTokens,
    logout,
  }
})
