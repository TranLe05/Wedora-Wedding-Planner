import httpClient from '@/services/api/httpClient'

export const budgetApi = {
  getOverview(weddingId, params = {}) {
    return httpClient.get(`/weddings/${weddingId}/budget`, { params })
  },

  updateTotalBudget(weddingId, payload) {
    return httpClient.patch(`/weddings/${weddingId}/budget/total`, payload)
  },

  createItem(weddingId, payload) {
    return httpClient.post(`/weddings/${weddingId}/budget/items`, payload)
  },

  updateItem(weddingId, itemId, payload) {
    return httpClient.put(`/weddings/${weddingId}/budget/items/${itemId}`, payload)
  },

  updatePaymentStatus(weddingId, itemId, payload) {
    return httpClient.patch(`/weddings/${weddingId}/budget/items/${itemId}/payment-status`, payload)
  },

  removeItem(weddingId, itemId, version) {
    return httpClient.delete(`/weddings/${weddingId}/budget/items/${itemId}`, {
      params: { version },
    })
  },
}
