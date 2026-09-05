<script setup>
import BaseBadge from '@/components/ui/BaseBadge.vue'
import { ref, computed, watch } from 'vue'
import BasePagination from '@/components/ui/BasePagination.vue'

const props = defineProps({
  members: { type: Array, required: true },
  isOwner: { type: Boolean, required: true },
})

defineEmits(['remove'])

const getRoleBadgeVariant = (role) => {
  if (role === 'OWNER') return 'primary'
  if (role === 'PARTNER') return 'warning'
  return 'secondary'
}

const currentPage = ref(1)
const ITEMS_PER_PAGE = 10

const totalPages = computed(() => Math.ceil(props.members.length / ITEMS_PER_PAGE))

const paginatedMembers = computed(() => {
  const start = (currentPage.value - 1) * ITEMS_PER_PAGE
  return props.members.slice(start, start + ITEMS_PER_PAGE)
})

watch(
  () => props.members.length,
  () => {
    if (currentPage.value > totalPages.value) {
      currentPage.value = Math.max(1, totalPages.value)
    }
  },
)
</script>

<template>
  <div class="list-card">
    <h3>Thành viên hiện tại ({{ members.length }})</h3>
    <div class="member-list">
      <div v-for="member in paginatedMembers" :key="member.id" class="member-item">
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

    <BasePagination
      v-if="totalPages > 1"
      v-model:currentPage="currentPage"
      :totalPages="totalPages"
    />
  </div>
</template>

<style scoped src="../styles/MemberManagementView.css"></style>
