<script setup>
import { formatCurrency } from '@/utils/formatters'
import BaseProgressBar from '@/components/ui/BaseProgressBar.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BasePagination from '@/components/ui/BasePagination.vue'

defineProps({
  items: { type: Array, required: true },
  categoryMeta: { type: Object, required: true },
  statuses: { type: Object, required: true },
  isViewer: { type: Boolean, default: false },
  currentPage: { type: Number, required: true },
  totalPages: { type: Number, required: true },
})

defineEmits(['edit-item', 'status-change', 'update:currentPage'])

const getItemProgress = (actual, estimated) => {
  if (!estimated || estimated === 0) return actual > 0 ? 100 : 0
  return Math.min(100, Math.round((actual / estimated) * 100))
}

const isOverBudget = (actual, estimated) => actual > estimated && estimated > 0
</script>

<template>
  <div class="breakdown-card">
    <div v-if="items.length === 0" class="empty-state">
      <span class="emoji">📝</span>
      <p>Chưa có khoản chi nào.</p>
    </div>

    <div v-for="item in items" :key="item.id" class="budget-item">
      <div class="item-name-wrap">
        <span class="item-icon">{{ categoryMeta[item.category]?.icon || '📝' }}</span>
        <div class="item-titles">
          <span class="item-name">{{ item.itemName }}</span>
          <span class="item-cat">{{ categoryMeta[item.category]?.label || 'Khác' }}</span>
        </div>
      </div>
      <div class="item-progress-wrap">
        <div class="progress-bar-container">
          <BaseProgressBar
            :percentage="getItemProgress(item.actualCost, item.estimatedCost)"
            :color="isOverBudget(item.actualCost, item.estimatedCost) ? 'warning' : 'primary'"
          />
        </div>
        <div class="item-costs">
          {{ formatCurrency(item.actualCost) }} <span class="divider">/</span>
          {{ formatCurrency(item.estimatedCost) }}
        </div>
      </div>
      <div class="item-actions">
        <select
          v-if="!isViewer"
          class="status-select"
          :class="item.paymentStatus.toLowerCase()"
          :value="item.paymentStatus"
          @change="$emit('status-change', item, $event.target.value)"
        >
          <option v-for="(label, key) in statuses" :key="key" :value="key">{{ label }}</option>
        </select>

        <BaseBadge
          v-else
          :variant="
            item.paymentStatus === 'PAID'
              ? 'success'
              : item.paymentStatus === 'DEPOSITED' ? 'warning' : 'secondary'
          "
        >
          {{ statuses[item.paymentStatus] }}
        </BaseBadge>

        <button v-if="!isViewer" class="btn-edit" @click="$emit('edit-item', item)">✏️</button>
      </div>
    </div>

    <BasePagination
      :currentPage="currentPage"
      :totalPages="totalPages"
      @update:currentPage="$emit('update:currentPage', $event)"
    />
  </div>
</template>

<style scoped src="../styles/BudgetView.css"></style>
