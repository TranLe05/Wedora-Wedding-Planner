import httpClient from '@/services/api/httpClient'

export const invitationApi = {
  getInvitation(weddingId) {
    return httpClient.get(`/weddings/${weddingId}/invitation`)
  },

  updateInvitation(weddingId, payload) {
    return httpClient.put(`/weddings/${weddingId}/invitation`, payload)
  },

  publishInvitation(weddingId) {
    return httpClient.post(`/weddings/${weddingId}/invitation/publish`)
  },

  unpublishInvitation(weddingId) {
    return httpClient.post(`/weddings/${weddingId}/invitation/unpublish`)
  },

  getPublicInvitation(slug) {
    return httpClient.get(`/public/invitation/${slug}`)
  },

  updateCoverImage(weddingId, file) {
    const formData = new FormData()
    formData.append('coverImage', file)
    return httpClient.put(`/weddings/${weddingId}/invitation/cover-image`, formData)
  },

  deleteCoverImage(weddingId) {
    return httpClient.delete(`/weddings/${weddingId}/invitation/cover-image`)
  }
}
