<script setup>
import BaseBadge from '@/components/ui/BaseBadge.vue'

defineProps({
  members: { type: Array, required: true },
  isOwner: { type: Boolean, required: true },
})

defineEmits(['remove'])

const getRoleBadgeVariant = (role) => {
  if (role === 'OWNER') return 'primary'
  if (role === 'PARTNER') return 'warning'
  return 'secondary'
}
</script>

<template>
  <div class="list-card">
    <h3>Thành viên hiện tại ({{ members.length }})</h3>
    <div class="member-list">
      <div v-for="member in members" :key="member.id" class="member-item">
        <div class="member-info">
          <img v-if="member.avatarUrl" :src="member.avatarUrl" alt="avatar" class="avatar-img" />
          <div v-else class="avatar-placeholder">{{ member.fullName.charAt(0).toUpperCase() }}</div>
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
            @click="$emit('remove', member.id)"
            class="btn-icon danger"
            title="Xóa thành viên"
          >
            ✕
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped src="../styles/MemberManagementView.css"></style>
