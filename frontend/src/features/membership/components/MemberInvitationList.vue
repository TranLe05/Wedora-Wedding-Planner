<script setup>
import { formatDate } from '@/utils/formatters'
import BaseBadge from '@/components/ui/BaseBadge.vue'

defineProps({
  invitations: { type: Array, required: true },
})

defineEmits(['revoke'])

const getRoleBadgeVariant = (role) => {
  if (role === 'OWNER') return 'primary'
  if (role === 'PARTNER') return 'warning'
  return 'secondary'
}
</script>

<template>
  <div class="list-card">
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
          <BaseBadge v-else-if="inv.status === 'ACCEPTED'" variant="success">Đã tham gia</BaseBadge>
          <BaseBadge v-else-if="inv.status === 'REJECTED'" variant="danger">Đã từ chối</BaseBadge>
          <BaseBadge v-else-if="inv.status === 'EXPIRED'" variant="danger">Đã hết hạn</BaseBadge>
          <BaseBadge v-else variant="danger">Đã thu hồi</BaseBadge>

          <button
            v-if="inv.status === 'PENDING'"
            @click="$emit('revoke', inv.id)"
            class="btn-icon danger"
            title="Hủy lời mời"
          >
            ✕
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped src="../styles/MemberManagementView.css"></style>
