<script setup>
import { formatCurrency } from '@/utils/formatters'

defineProps({
  summary: { type: Object, required: true },
  isViewer: { type: Boolean, default: false },
})

defineEmits(['open-total-modal'])
</script>

<template>
  <div class="summary-grid">
    <div
      class="summary-card"
      :class="{ editable: !isViewer }"
      @click="!isViewer && $emit('open-total-modal')"
      title="Chỉnh sửa ngân sách"
    >
      <div class="card-header">
        <p class="card-label">Tổng ngân sách</p>
        <span v-if="!isViewer" class="edit-icon">✏️</span>
      </div>
      <h3 class="card-value">{{ formatCurrency(summary.totalBudget) }}</h3>
    </div>
    <div class="summary-card flex-row">
      <div>
        <p class="card-label">Đã chi</p>
        <h3 class="card-value text-primary">{{ formatCurrency(summary.totalActualCost) }}</h3>
      </div>
      <div class="circular-progress">
        <svg viewBox="0 0 100 100">
          <circle cx="50" cy="50" r="40" class="circle-bg" />
          <circle
            cx="50"
            cy="50"
            r="40"
            class="circle-fill"
            :stroke-dashoffset="251.2 * (1 - summary.actualUsagePercent / 100)"
          />
        </svg>
        <span class="circle-text">{{ summary.actualUsagePercent }}%</span>
      </div>
    </div>
    <div class="summary-card">
      <p class="card-label">Còn lại (Thực tế)</p>
      <h3 class="card-value text-mint">{{ formatCurrency(summary.remainingBudget) }}</h3>
    </div>
  </div>
</template>

<style scoped src="../styles/BudgetView.css"></style>
