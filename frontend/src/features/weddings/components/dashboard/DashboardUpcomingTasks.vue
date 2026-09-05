<script setup>
import { formatDate } from '@/utils/formatters.js'
import BaseBadge from '@/components/ui/BaseBadge.vue'

defineProps({
  tasks: { type: Array, required: true },
  priorities: { type: Object, required: true },
  getPriorityVariant: { type: Function, required: true },
})
</script>

<template>
  <div class="tasks-section">
    <h3><span>📋</span> Việc sắp tới</h3>
    <div v-if="tasks.length === 0" class="empty-upcoming">
      <p style="color: var(--muted-foreground); font-size: 14px">
        Bạn đã hoàn thành mọi công việc. Tuyệt vời! 🎉
      </p>
    </div>
    <div v-else class="tasks-list">
      <div v-for="task in tasks" :key="task.id" class="task-item">
        <span class="task-title" style="flex-grow: 1; font-weight: 500; font-size: 14px">{{
          task.title
        }}</span>
        <div style="display: flex; gap: 8px; align-items: center">
          <BaseBadge :variant="getPriorityVariant(task.priority)">{{
            priorities[task.priority]
          }}</BaseBadge>
          <span v-if="task.deadline" style="font-size: 12px; color: var(--muted-foreground)">{{
            formatDate(task.deadline)
          }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped src="../../styles/WeddingDashboardView.css"></style>
