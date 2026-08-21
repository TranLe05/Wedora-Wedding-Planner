<script setup>
import { useRouter } from 'vue-router'
import { useWeddingStore } from '@/stores/weddingStore.js'

const router = useRouter()
const weddingStore = useWeddingStore()
const emit = defineEmits(['close'])

const handleSwitch = (wedding) => {
  emit('close')
  if (wedding.id === weddingStore.selectedWedding?.id) return
  weddingStore.setActiveWedding(wedding, wedding.myRole || 'OWNER')
  router.push(`/weddings/${wedding.id}/dashboard`)
}

const handleCreateNew = () => {
  emit('close')
  router.push('/weddings/create')
}
</script>

<template>
  <div class="modal-overlay" @click.self="$emit('close')">
    <div class="switcher-modal zoom-in">
      <div class="modal-header">
        <h3>Kế hoạch của bạn ({{ weddingStore.weddings.length }})</h3>
        <button class="close-btn" @click="$emit('close')">✕</button>
      </div>

      <div class="plans-list">
        <button
          v-for="wedding in weddingStore.weddings"
          :key="wedding.id"
          class="plan-item"
          :class="{ active: wedding.id === weddingStore.selectedWedding?.id }"
          @click="handleSwitch(wedding)"
        >
          <div class="plan-item-info">
            <span class="p-name">{{ wedding.weddingName }}</span>
            <span class="p-role">Vai trò: {{ wedding.myRole || 'OWNER' }}</span>
          </div>
          <span v-if="wedding.id === weddingStore.selectedWedding?.id" class="active-icon">
            Đang chọn
          </span>
        </button>
      </div>

      <div class="modal-footer">
        <button class="btn-create-new" @click="handleCreateNew">
          <svg
            viewBox="0 0 24 24"
            fill="none"
            stroke="currentColor"
            stroke-width="2"
            stroke-linecap="round"
            stroke-linejoin="round"
          >
            <line x1="12" y1="5" x2="12" y2="19"></line>
            <line x1="5" y1="12" x2="19" y2="12"></line>
          </svg>
          Tạo kế hoạch mới
        </button>
      </div>
    </div>
  </div>
</template>

<style scoped src="../styles/PlanSwitcher.css"></style>
