import httpClient from '@/services/api/httpClient'

export const assistantApi = {
  getHistory(weddingId) {
    return httpClient.get(`/weddings/${weddingId}/assistant/history`)
  },

  chat(weddingId, message) {
    return httpClient.post(`/weddings/${weddingId}/assistant/chat`, { message })
  },
}
