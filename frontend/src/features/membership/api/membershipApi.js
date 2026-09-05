import httpClient from '@/services/api/httpClient'

export const membershipApi = {
  getMembers(weddingId) {
    return httpClient.get(`/weddings/${weddingId}/members`)
  },
  getInvitations(weddingId) {
    return httpClient.get(`/weddings/${weddingId}/invitations`)
  },
  getMyInvitations() {
    return httpClient.get('/member-invitations')
  },
  invite(weddingId, payload) {
    return httpClient.post(`/weddings/${weddingId}/invitations`, payload)
  },
  accept(invitationId) {
    return httpClient.post(`/member-invitations/${invitationId}/accept`)
  },
  reject(invitationId) {
    return httpClient.post(`/member-invitations/${invitationId}/reject`)
  },
  acceptByToken(token) {
    return httpClient.post(`/member-invitations/by-token/${encodeURIComponent(token)}/accept`)
  },
  rejectByToken(token) {
    return httpClient.post(`/member-invitations/by-token/${encodeURIComponent(token)}/reject`)
  },
  updateRole(weddingId, memberId, role) {
    return httpClient.patch(`/weddings/${weddingId}/members/${memberId}/role`, { role })
  },
  remove(weddingId, memberId) {
    return httpClient.delete(`/weddings/${weddingId}/members/${memberId}`)
  },
  revokeInvitation(weddingId, invitationId) {
    return httpClient.delete(`/weddings/${weddingId}/invitations/${invitationId}`)
  },
}
