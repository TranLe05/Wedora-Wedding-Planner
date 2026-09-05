<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useWeddingStore } from '@/stores/weddingStore'
import { membershipApi } from '@/features/membership/api/membershipApi'
import { getApiError } from '@/utils/apiError'
import { formatDate } from '@/utils/formatters'

import BaseInput from '@/components/ui/BaseInput.vue'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseAlert from '@/components/ui/BaseAlert.vue'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore.js'

const route = useRoute()
const router = useRouter()
const weddingStore = useWeddingStore()

const members = ref([])
const invitations = ref([])
const loading = ref(true)
const isSubmitting = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const form = ref({
  email: '',
  role: 'VIEWER',
})

const authStore = useAuthStore() // Khởi tạo authStore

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
  if (isOwner.value && !hasPartner.value) {
    roles.push({ value: 'PARTNER', label: 'Partner (Người đồng hành)' })
  }
  roles.push({ value: 'VIEWER', label: 'Viewer (Người xem)' })
  return roles
})

const getRoleBadgeVariant = (role) => {
  if (role === 'OWNER') return 'primary'
  if (role === 'PARTNER') return 'warning'
  return 'secondary'
}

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
    if (error.response?.status === 403 || error.response?.status === 404) {
      router.push('/welcome')
    }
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
    const res = await membershipApi.invite(weddingId, {
      email: form.value.email.trim(),
      role: form.value.role,
    })

    form.value.email = ''
    form.value.role = 'VIEWER'
    successMessage.value = 'Đã gửi lời mời thành công!'

    console.log('Mã mời (Token):', res.data.invitationToken)

    await fetchMembershipData()
  } catch (error) {
    errorMessage.value = getApiError(error).message
  } finally {
    isSubmitting.value = false
  }
}

const handleRemoveMember = async (memberId) => {
  if (!confirm('Bạn có chắc chắn muốn xóa thành viên này khỏi kế hoạch?')) return
  const weddingId = weddingStore.selectedWedding?.id
  try {
    await membershipApi.remove(weddingId, memberId)
    await fetchMembershipData()
  } catch (error) {
    alert(getApiError(error).message)
  }
}

const handleRevokeInvite = async (inviteId) => {
  if (!confirm('Hủy lời mời này?')) return
  const weddingId = weddingStore.selectedWedding?.id
  try {
    await membershipApi.revokeInvitation(weddingId, inviteId)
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

      <div class="invite-box" v-if="isOwner">
        <h3>Gửi lời mời tham gia</h3>

        <BaseAlert v-if="errorMessage" type="error">{{ errorMessage }}</BaseAlert>
        <BaseAlert v-if="successMessage" type="success">{{ successMessage }}</BaseAlert>

        <form @submit.prevent="handleInvite" class="invite-form">
          <div class="input-group">
            <BaseInput
              id="inviteEmail"
              type="email"
              label="Email người nhận"
              v-model="form.email"
              placeholder="Nhập email..."
              required
            />
          </div>
          <div class="input-group select-group">
            <label class="select-label">Vai trò</label>
            <select v-model="form.role" class="base-select">
              <option v-for="role in availableRoles" :key="role.value" :value="role.value">
                {{ role.label }}
              </option>
            </select>
          </div>
          <BaseButton type="submit" variant="primary" :loading="isSubmitting" class="btn-send">
            Gửi lời mời
          </BaseButton>
        </form>
        <p class="limit-note" v-if="isOwner && hasPartner">
          * Đã đạt giới hạn 1 Partner. Bạn chỉ có thể mời thêm Viewer.
        </p>
      </div>

      <div class="grid-container">
        <div class="list-card">
          <h3>Thành viên hiện tại ({{ members.length }})</h3>
          <div class="member-list">
            <div v-for="member in members" :key="member.id" class="member-item">
              <div class="member-info">
                <img
                  v-if="member.avatarUrl"
                  :src="member.avatarUrl"
                  alt="avatar"
                  class="avatar-img"
                />
                <div v-else class="avatar-placeholder">
                  {{ member.fullName.charAt(0).toUpperCase() }}
                </div>

                <div class="details">
                  <div class="name-row">
                    <span class="name">{{ member.fullName }}</span>
                  </div>
                  <span class="email">{{ member.email }}</span>
                </div>
              </div>

              <div class="member-actions">
                <BaseBadge :variant="getRoleBadgeVariant(member.role)">{{ member.role }}</BaseBadge>
                <button
                  v-if="isOwner && member.role !== 'OWNER'"
                  @click="handleRemoveMember(member.id)"
                  class="btn-icon danger"
                  title="Xóa thành viên"
                >
                  ✕
                </button>
              </div>
            </div>
          </div>
        </div>

        <div class="list-card" v-if="isOwner && invitations.length > 0">
          <h3>Lời mời đã gửi</h3>
          <div class="member-list">
            <div v-for="inv in invitations" :key="inv.id" class="member-item">
              <div class="details" style="margin-left: 0">
                <span class="name">{{ inv.inviteeEmail }}</span>
                <span class="email">Gửi ngày: {{ formatDate(inv.createdAt) }}</span>
              </div>

              <div class="member-actions">
                <BaseBadge :variant="getRoleBadgeVariant(inv.role)">{{ inv.role }}</BaseBadge>
                <BaseBadge v-if="inv.status === 'PENDING'" variant="warning">Đang chờ</BaseBadge>
                <BaseBadge v-else-if="inv.status === 'ACCEPTED'" variant="success"
                  >Đã tham gia</BaseBadge
                >
                <BaseBadge v-else-if="inv.status === 'REJECTED'" variant="danger"
                  >Đã từ chối</BaseBadge
                >
                <BaseBadge v-else-if="inv.status === 'EXPIRED'" variant="danger"
                  >Đã hết hạn</BaseBadge
                >
                <BaseBadge v-else variant="danger">Đã thu hồi</BaseBadge>

                <button
                  v-if="inv.status === 'PENDING'"
                  @click="handleRevokeInvite(inv.id)"
                  class="btn-icon danger"
                  title="Hủy lời mời"
                >
                  ✕
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped src="../styles/MemberManagementView.css"></style>
