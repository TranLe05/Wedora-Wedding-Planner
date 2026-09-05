<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useWeddingStore } from '@/stores/weddingStore'
import { membershipApi } from '@/features/membership/api/membershipApi'
import { getApiError } from '@/utils/apiError'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore.js'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'

import MemberInviteForm from '../components/MemberInviteForm.vue'
import MemberList from '../components/MemberList.vue'
import MemberInvitationList from '../components/MemberInvitationList.vue'

const route = useRoute()
const router = useRouter()
const weddingStore = useWeddingStore()
const authStore = useAuthStore()

const members = ref([])
const invitations = ref([])
const loading = ref(true)
const isSubmitting = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const form = ref({ email: '', role: 'VIEWER' })

const isOwner = computed(() => {
  const currentUserId = authStore.currentUser?.id
  const currentUserMember = members.value.find((m) => m.userId === currentUserId)
  return currentUserMember?.role === 'OWNER'
})

const hasPartner = computed(() => {
  const partnerInMembers = members.value.some((m) => m.role === 'PARTNER')
  const partnerInInvites = invitations.value.some(
    (i) => i.role === 'PARTNER' && i.status === 'PENDING',
  )
  return partnerInMembers || partnerInInvites
})

const availableRoles = computed(() => {
  const roles = []
  if (isOwner.value && !hasPartner.value)
    roles.push({ value: 'PARTNER', label: 'Partner (Người đồng hành)' })
  roles.push({ value: 'VIEWER', label: 'Viewer (Người xem)' })
  return roles
})

const fetchMembershipData = async () => {
  const weddingId = route.params.id
  if (!weddingId) return
  loading.value = true
  errorMessage.value = ''
  try {
    if (!weddingStore.selectedWedding) {
      const wedding = await weddingStore.fetchWedding(weddingId)
      weddingStore.setActiveWedding(wedding, wedding.myRole)
    }
    const membersRes = await membershipApi.getMembers(weddingId)
    members.value = membersRes.data
    if (isOwner.value) {
      const invitesRes = await membershipApi.getInvitations(weddingId)
      invitations.value = invitesRes.data
    } else {
      invitations.value = []
    }
  } catch (error) {
    errorMessage.value = getApiError(error).message
    if (error.response?.status === 403 || error.response?.status === 404) router.push('/welcome')
  } finally {
    loading.value = false
  }
}

onMounted(fetchMembershipData)
watch(() => weddingStore.selectedWedding?.id, fetchMembershipData)

const handleInvite = async () => {
  const weddingId = weddingStore.selectedWedding?.id
  if (!weddingId || !form.value.email.trim()) return
  isSubmitting.value = true
  errorMessage.value = ''
  successMessage.value = ''
  try {
    await membershipApi.invite(weddingId, { email: form.value.email.trim(), role: form.value.role })
    form.value.email = ''
    form.value.role = 'VIEWER'
    successMessage.value = 'Đã gửi lời mời thành công!'
    await fetchMembershipData()
  } catch (error) {
    errorMessage.value = getApiError(error).message
  } finally {
    isSubmitting.value = false
  }
}

const handleRemoveMember = async (memberId) => {
  if (!confirm('Bạn có chắc chắn muốn xóa thành viên này khỏi kế hoạch?')) return
  try {
    await membershipApi.remove(weddingStore.selectedWedding?.id, memberId)
    await fetchMembershipData()
  } catch (error) {
    alert(getApiError(error).message)
  }
}

const handleRevokeInvite = async (inviteId) => {
  if (!confirm('Hủy lời mời này?')) return
  try {
    await membershipApi.revokeInvitation(weddingStore.selectedWedding?.id, inviteId)
    await fetchMembershipData()
  } catch (error) {
    alert(getApiError(error).message)
  }
}
</script>

<template>
  <div class="members-page slide-in">
    <div
      v-if="loading"
      class="loading-state"
      style="text-align: center; padding: 40px; color: var(--brand-plum-soft)"
    >
      <BaseSpinner size="md" color="var(--primary)" style="margin-bottom: 12px" />
      <p>Đang tải...</p>
    </div>

    <template v-else>
      <div class="header-section">
        <h2 class="page-title">Quản lý thành viên 🤝</h2>
        <p class="subtitle">Mời người thân và bạn bè cùng tham gia lên kế hoạch</p>
      </div>

      <MemberInviteForm
        v-if="isOwner"
        v-model:form="form"
        :error-message="errorMessage"
        :success-message="successMessage"
        :is-submitting="isSubmitting"
        :available-roles="availableRoles"
        :has-partner="hasPartner"
        @submit="handleInvite"
      />

      <div class="grid-container">
        <MemberList :members="members" :is-owner="isOwner" @remove="handleRemoveMember" />
        <MemberInvitationList
          v-if="isOwner && invitations.length > 0"
          :invitations="invitations"
          @revoke="handleRevokeInvite"
        />
      </div>
    </template>
  </div>
</template>

<style scoped src="../styles/MemberManagementView.css"></style>
