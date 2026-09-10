import httpClient from '@/services/api/httpClient'

export const adminApi = {
  getStats() {
    return httpClient.get('/admin/stats')
  },

  getUsers({ search = '', page = 1, size = 10 } = {}) {
    return httpClient.get('/admin/users', { params: { search, page, size } })
  },

  updateUserStatus(userId, status) {
    return httpClient.patch(`/admin/users/${userId}/status`, { status })
  },

  getWeddings({ search = '', page = 1, size = 10 } = {}) {
    return httpClient.get('/admin/weddings', { params: { search, page, size } })
  },
}
