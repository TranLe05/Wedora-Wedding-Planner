import httpClient from '@/services/api/httpClient'

export const checklistApi = {
  getAll(weddingId, params = {}) {
    return httpClient.get(`/weddings/${weddingId}/tasks`, { params })
  },

  getSummary(weddingId) {
    return httpClient.get(`/weddings/${weddingId}/tasks/summary`)
  },

  getById(weddingId, taskId) {
    return httpClient.get(`/weddings/${weddingId}/tasks/${taskId}`)
  },

  create(weddingId, payload) {
    return httpClient.post(`/weddings/${weddingId}/tasks`, payload)
  },

  update(weddingId, taskId, payload) {
    return httpClient.put(`/weddings/${weddingId}/tasks/${taskId}`, payload)
  },

  updateStatus(weddingId, taskId, payload) {
    return httpClient.patch(`/weddings/${weddingId}/tasks/${taskId}/status`, payload)
  },

  remove(weddingId, taskId, version) {
    return httpClient.delete(`/weddings/${weddingId}/tasks/${taskId}`, { params: { version} })
  },
}
