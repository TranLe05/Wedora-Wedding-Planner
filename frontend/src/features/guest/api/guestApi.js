import httpClient from '@/services/api/httpClient'

export const guestApi = {
  getGuests(weddingId) {
    return httpClient.get(`/weddings/${weddingId}/guests`)
  },

  createGuest(weddingId, payload) {
    return httpClient.post(`/weddings/${weddingId}/guests`, payload)
  },

  updateGuest(weddingId, guestId, payload) {
    return httpClient.put(`/weddings/${weddingId}/guests/${guestId}`, payload)
  },

  deleteGuest(weddingId, guestId, version) {
    return httpClient.delete(`/weddings/${weddingId}/guests/${guestId}`, { params: { version } })
  },

  getTables(weddingId) {
    return httpClient.get(`/weddings/${weddingId}/tables`)
  },

  createTable(weddingId, name) {
    return httpClient.post(`/weddings/${weddingId}/tables`, { name })
  },

  updateTable(weddingId, tableId, payload) {
    return httpClient.put(`/weddings/${weddingId}/tables/${tableId}`, payload)
  },

  deleteTable(weddingId, tableId, version) {
    return httpClient.delete(`/weddings/${weddingId}/tables/${tableId}`, { params: { version } })
  },

  generateTables(weddingId, count) {
    return httpClient.post(`/weddings/${weddingId}/tables/generate`, null, { params: { count } })
  },

  updateTableLayout(weddingId, layouts) {
    return httpClient.put(`/weddings/${weddingId}/tables/layout`, layouts)
  },

  downloadTemplate(weddingId) {
    return httpClient.get(`/weddings/${weddingId}/guests/template`, { responseType: 'blob' })
  },

  exportGuests(weddingId) {
    return httpClient.get(`/weddings/${weddingId}/guests/export`, { responseType: 'blob' })
  },

  getGroups(weddingId) {
    return httpClient.get(`/weddings/${weddingId}/guest-groups`)
  },

  createGroup(weddingId, payload) {
    return httpClient.post(`/weddings/${weddingId}/guest-groups`, payload)
  },

  importGuests(weddingId, file) {
    const formData = new FormData()
    formData.append('file', file)
    return httpClient.post(`/weddings/${weddingId}/guests/import`, formData)
  },
}
