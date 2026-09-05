<script setup>
import { formatCurrency } from '@/utils/formatters.js'
import BaseProgressBar from '@/components/ui/BaseProgressBar.vue'

defineProps({
  dashboardData: { type: Object, required: true },
})
</script>

<template>
  <div class="stats-grid">
    <div class="stat-card">
      <div class="stat-label">Checklist công việc</div>
      <div class="stat-value">
        {{ dashboardData.completedTasks }}/{{ dashboardData.totalTasks }} hoàn thành
      </div>
      <BaseProgressBar :percentage="dashboardData.checklistProgressPercent" color="primary" />
    </div>
    <div class="stat-card">
      <div class="stat-label">Tổng ngân sách</div>
      <div class="stat-value">{{ formatCurrency(dashboardData.totalBudget) }}</div>
      <BaseProgressBar :percentage="0" color="warning" />
    </div>
    <div class="stat-card">
      <div class="stat-label">Khách mời</div>
      <div class="stat-value">Dự kiến: {{ dashboardData.guestCountEst }}</div>
      <BaseProgressBar :percentage="0" color="success" />
    </div>
    <div class="stat-card">
      <div class="stat-label">Nhóm thành viên</div>
      <div class="stat-value">{{ dashboardData.memberCount }} người</div>
      <BaseProgressBar :percentage="100" color="warning" />
    </div>
  </div>
</template>

<style scoped src="../../styles/WeddingDashboardView.css"></style>
