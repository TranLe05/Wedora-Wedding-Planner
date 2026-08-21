<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useWeddingStore } from '@/stores/weddingStore.js'
import { membershipApi } from '@/features/membership/api/membershipApi.js'

const router = useRouter()
const weddingStore = useWeddingStore()
const invitations = ref([])
const isOpen = ref(false)
const isProcessing = ref(false)

const toggleDropdown = () => (isOpen.value = !isOpen.value)
const closeDropdown = () => (isOpen.value = false)

onMounted(async () => {
  fetchInvitations()
})

const fetchInvitations = async () => {
  try {
    const res = await membershipApi.getMyInvitations()
    invitations.value = res.data || []
  } catch (e) {
    console.error('Lỗi fetch lời mời', e)
  }
}

const handleAccept = async (inviteId) => {
  isProcessing.value = true
  try {
    await membershipApi.accept(inviteId)
    closeDropdown()

    await weddingStore.fetchWeddings()
    await fetchInvitations()

    if (weddingStore.weddings.length > 0) {
      const newActive = weddingStore.weddings[0]
      weddingStore.setActiveWedding(newActive, newActive.myRole)
      router.push(`/weddings/${newActive.id}/dashboard`)
    }
  } catch (error) {
    console.error('Lỗi chấp nhận', error)
  } finally {
    isProcessing.value = false
  }
}

const handleDecline = async (inviteId) => {
  if (!confirm('Xác nhận từ chối lời mời này?')) return
  isProcessing.value = true
  try {
    await membershipApi.reject(inviteId)
    await fetchInvitations()
  } catch (error) {
    console.error('Lỗi từ chối', error)
  } finally {
    isProcessing.value = false
  }
}
</script>

<template>
  <div class="invitation-container" v-click-outside="closeDropdown">
    <button class="bell-btn" @click="toggleDropdown">
      <svg
        viewBox="0 0 24 24"
        fill="none"
        stroke="currentColor"
        stroke-width="2"
        stroke-linecap="round"
        stroke-linejoin="round"
      >
        <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"></path>
        <path d="M13.73 21a2 2 0 0 1-3.46 0"></path>
      </svg>
      <span v-if="invitations.length > 0" class="badge-count">{{ invitations.length }}</span>
    </button>

    <div v-if="isOpen" class="invitation-dropdown slide-down">
      <div class="dropdown-header">Lời mời đang chờ ({{ invitations.length }})</div>

      <div v-if="invitations.length === 0" class="empty-invites">
        <span class="emoji">📭</span>
        <p>Bạn không có lời mời nào</p>
      </div>

      <div v-else class="invites-list">
        <div v-for="inv in invitations" :key="inv.id" class="invite-item">
          <div class="inv-info">
            <strong>{{ inv.weddingName }}</strong>
            <p>Mời bạn làm: <span class="text-primary">{{ inv.role }}</span></p>
          </div>
          <div class="inv-actions">
            <button class="btn-decline" @click="handleDecline(inv.id)" :disabled="isProcessing">
              Từ chối
            </button>
            <button class="btn-accept" @click="handleAccept(inv.id)" :disabled="isProcessing">
              Chấp nhận
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped src="../styles/InvitationDropdown.css"></style>
