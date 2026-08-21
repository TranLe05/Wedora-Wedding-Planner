import httpClient from '@/services/api/httpClient'

export const authApi = {
  register(payload) {
    const formData = new FormData()

    formData.append(
      'request',
      new Blob([JSON.stringify(payload.account)], { type: 'application/json' }),
    )

    if (payload.avatar) {
      formData.append('avatar', payload.avatar)
    }

    return httpClient.post('/auth/register', formData)
  },

  login(payload) {
    return httpClient.post('/auth/login', payload)
  },

  refresh(refreshToken) {
    return httpClient.post('/auth/refresh', { refreshToken }, { skipAuthRefresh: true })
  },

  getMe() {
    return httpClient.get('/users/me')
  },
}
