<script setup>
import { ref, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import httpClient from '@/services/api/httpClient'
import { getApiError } from '@/utils/apiError'
import { formatCurrency } from '@/utils/formatters'
import { useWeddingStore } from '@/stores/weddingStore'
import BaseProgressBar from '@/components/ui/BaseProgressBar.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'

const route = useRoute()
const weddingStore = useWeddingStore()

const loading = ref(true)
const error = ref('')
const dashboardData = ref(null)

const fetchDashboard = async () => {
  const weddingId = route.params.id
  if (!weddingId) return

  loading.value = true
  error.value = ''

  try {
    const response = await httpClient.get(`/weddings/${weddingId}/dashboard`)
    dashboardData.value = response.data

    if (!weddingStore.selectedWedding || weddingStore.selectedWedding.id !== Number(weddingId)) {
      weddingStore.setActiveWedding(
        { id: response.data.weddingId, weddingName: response.data.weddingName },
        response.data.myRole,
      )
    }
  } catch (err) {
    console.error('Lỗi fetch dashboard:', err)
    error.value = getApiError(err).message
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchDashboard()
})

watch(
  () => route.params.id,
  (newId) => {
    if (newId) {
      fetchDashboard()
    }
  },
)
</script>

<template>
  <div v-if="loading" class="loading-state">
    <span class="spinner"></span>
    <p>Đang tải...</p>
  </div>

  <div v-else-if="error" class="error-state">
    <p class="text-danger">{{ error }}</p>
    <button class="btn-outline-primary mt-4" @click="fetchDashboard">Thử lại</button>
  </div>

  <div v-else class="dashboard-container">
    <div class="hero-banner">
      <div class="hero-content">
        <div class="hero-couple-avatar">
          <img
            v-if="dashboardData.coupleAvatarUrl"
            :src="dashboardData.coupleAvatarUrl"
            alt="Couple Avatar"
          />
          <div v-else class="hero-avatar-placeholder">💑</div>
        </div>

        <div class="hero-text-wrap">
          <div class="days-count">{{ dashboardData.daysUntilWedding }}</div>
          <div class="days-text">ngày nữa đến ngày cưới của bạn 💗</div>
        </div>
      </div>

      <div class="hero-visual">
        <div class="progress-ring-wrap">
          <svg class="progress-ring" viewBox="0 0 100 100">
            <circle cx="50" cy="50" r="40" class="ring-bg" />
            <circle
              cx="50"
              cy="50"
              r="40"
              class="ring-fill"
              :stroke-dasharray="251.2"
              :stroke-dashoffset="251.2 * (1 - dashboardData.checklistProgressPercent / 100)"
            />
          </svg>
          <div class="progress-text">
            <span>{{ dashboardData.checklistProgressPercent }}%</span>
          </div>
        </div>

        <div class="couple-illustration">
          <span class="floating-heart">❤️</span>
          <div class="avatars-group">
            <div class="ava-placeholder">👩</div>
            <div class="ava-placeholder">👨</div>
          </div>
        </div>
      </div>

      <div class="decor d-1">🌸</div>
      <div class="decor d-2">✨</div>
    </div>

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

    <div class="bottom-grid">
      <div class="tasks-section">
        <h3><span>📋</span> Việc sắp tới</h3>
        <div class="tasks-list">
          <div class="task-item">
            <button class="task-checkbox"></button>
            <span class="task-title">Chốt danh sách khách mời nhà gái</span>
            <BaseBadge variant="danger">Hôm nay</BaseBadge>
          </div>
          <div class="task-item">
            <button class="task-checkbox"></button>
            <span class="task-title">Đặt cọc studio chụp ảnh cưới</span>
            <BaseBadge variant="warning">Trong tuần</BaseBadge>
          </div>
          <div class="task-item">
            <button class="task-checkbox"></button>
            <span class="task-title">Chọn mẫu thiệp mời</span>
            <BaseBadge variant="success">Tuần sau</BaseBadge>
          </div>
        </div>
      </div>

      <div class="ai-section">
        <h3><span>✨</span> AI Gợi ý</h3>
        <div class="ai-card">
          <div class="ai-text">
            Bạn nên đặt cọc photographer trong tuần này để giữ lịch đẹp nhé!
          </div>
          <button class="btn-ai">Xem studio gợi ý</button>
          <div class="ai-bg-emoji">🤖</div>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped src="../styles/WeddingDashboardView.css"></style>
