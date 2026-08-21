import httpClient from '@/services/api/httpClient'

export const weddingApi = {
  getAll() {
    return httpClient.get('/weddings')
  },

  getById(id) {
    return httpClient.get(`/weddings/${id}`)
  },

  create(payload, coupleAvatar = null) {
    const image = coupleAvatar ?? payload.coupleAvatar ?? null
    const weddingPayload = { ...payload }

    delete weddingPayload.coupleAvatar

    if (!image) {
      return httpClient.post('/weddings', weddingPayload)
    }

    const formData = new FormData()

    formData.append(
      'request',
      new Blob([JSON.stringify(weddingPayload)], { type: 'application/json' }),
    )
    formData.append('coupleAvatar', image)

    return httpClient.post('/weddings', formData)
  },

  update(id, payload) {
    return httpClient.put(`/weddings/${id}`, payload)
  },

  updateCoupleAvatar(id, avatarFile) {
    const formData = new FormData()
    formData.append('coupleAvatar', avatarFile)
    return httpClient.put(`/weddings/${id}/couple-avatar`, formData)
  },

  deleteCoupleAvatar(id) {
    return httpClient.delete(`/weddings/${id}/couple-avatar`)
  }
}
