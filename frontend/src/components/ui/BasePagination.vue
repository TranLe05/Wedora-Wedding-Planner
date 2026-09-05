<script setup>
defineProps({
  currentPage: {
    type: Number,
    required: true,
  },
  totalPages: {
    type: Number,
    required: true,
  },
})

defineEmits(['update:currentPage'])
</script>

<template>
  <div class="base-pagination" v-if="totalPages > 1">
    <button
      class="page-btn"
      :disabled="currentPage <= 1"
      @click="$emit('update:currentPage', currentPage - 1)"
    >
      Trước
    </button>

    <span class="page-info">Trang {{ currentPage }} / {{ totalPages }}</span>

    <button
      class="page-btn"
      :disabled="currentPage >= totalPages"
      @click="$emit('update:currentPage', currentPage + 1)"
    >
      Sau
    </button>
  </div>
</template>

<style scoped>
.base-pagination {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-top: 16px;
  padding-top: 16px;
  border-top: 1px dashed var(--brand-snow);
}

.page-btn {
  background: var(--secondary);
  color: var(--primary);
  border: none;
  padding: 6px 16px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: var(--primary);
  color: white;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  background: var(--muted);
  color: var(--muted-foreground);
}

.page-info {
  font-size: 13px;
  font-weight: 600;
  color: var(--muted-foreground);
}
</style>
