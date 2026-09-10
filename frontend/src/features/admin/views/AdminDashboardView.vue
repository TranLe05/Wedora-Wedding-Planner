<script setup>
import { ref, computed, onMounted } from 'vue'
import { adminApi } from '@/features/admin/api/adminApi'
import { getApiError } from '@/utils/apiError'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseAlert from '@/components/ui/BaseAlert.vue'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'

const stats = ref(null)
const loading = ref(true)
const errorMessage = ref('')

const fetchStats = async () => {
  loading.value = true
  errorMessage.value = ''

  try {
    const res = await adminApi.getStats()
    stats.value = res.data
  } catch (error) {
    errorMessage.value = getApiError(error).message
  } finally {
    loading.value = false
  }
}

const activePercent = computed(() => {
  if (!stats.value?.totalUsers) return 0
  return Math.round((stats.value.activeUsers / stats.value.totalUsers) * 100)
})

const inactivePercent = computed(() => Math.max(0, 100 - activePercent.value))

const maxMetric = computed(() => {
  if (!stats.value) return 1
  return Math.max(
    stats.value.totalUsers,
    stats.value.newUsersLast7Days,
    stats.value.totalWeddings,
    1,
  )
})

const metricBars = computed(() => {
  if (!stats.value) return []
  return [
    { label: 'Người dùng', value: stats.value.totalUsers, icon: '👥' },
    { label: 'Người dùng mới / 7 ngày', value: stats.value.newUsersLast7Days, icon: '🆕' },
    { label: 'Kế hoạch cưới', value: stats.value.totalWeddings, icon: '💍' },
  ].map((item) => ({
    ...item,
    width: Math.max(4, Math.round((item.value / maxMetric.value) * 100)),
  }))
})

const statusChartStyle = computed(() => ({
  background: `conic-gradient(var(--brand-mint) 0 ${activePercent.value}%, var(--brand-petal) ${activePercent.value}% 100%)`,
}))

onMounted(fetchStats)
</script>

<template>
  <div class="admin-page">
    <div class="dashboard-heading">
      <div>
        <h1 class="admin-page-title">Tổng quan hệ thống</h1>
        <p class="admin-page-subtitle">Số liệu tổng hợp toàn bộ Wedora</p>
      </div>
      <div v-if="stats" class="dashboard-status">
        <span class="status-dot"></span> Hệ thống đang hoạt động
      </div>
    </div>

    <BaseAlert v-if="errorMessage" type="error">{{ errorMessage }}</BaseAlert>

    <div v-if="loading" class="admin-loading">
      <BaseSpinner size="md" color="var(--primary)" />
    </div>

    <template v-else-if="stats">
      <div class="stats-grid">
        <BaseCard class="stat-card">
          <div class="stat-icon">👥</div>
          <div class="stat-value">{{ stats.totalUsers }}</div>
          <div class="stat-label">Tổng số người dùng</div>
        </BaseCard>

        <BaseCard class="stat-card">
          <div class="stat-icon">✅</div>
          <div class="stat-value">{{ stats.activeUsers }}</div>
          <div class="stat-label">Tài khoản đang hoạt động</div>
        </BaseCard>

        <BaseCard class="stat-card">
          <div class="stat-icon">🚫</div>
          <div class="stat-value">{{ stats.inactiveUsers }}</div>
          <div class="stat-label">Tài khoản không hoạt động</div>
        </BaseCard>

        <BaseCard class="stat-card">
          <div class="stat-icon">🆕</div>
          <div class="stat-value">{{ stats.newUsersLast7Days }}</div>
          <div class="stat-label">Người dùng mới (7 ngày)</div>
        </BaseCard>

        <BaseCard class="stat-card">
          <div class="stat-icon">💍</div>
          <div class="stat-value">{{ stats.totalWeddings }}</div>
          <div class="stat-label">Tổng số kế hoạch cưới</div>
        </BaseCard>
      </div>

      <div class="dashboard-grid">
        <BaseCard class="chart-card status-card">
          <div class="chart-header">
            <div>
              <h2>Trạng thái tài khoản</h2>
              <p>Phân bố người dùng hiện tại</p>
            </div>
            <span class="chart-badge">{{ stats.totalUsers }} tài khoản</span>
          </div>

          <div class="status-chart-layout">
            <div class="donut-chart" :style="statusChartStyle">
              <div class="donut-hole">
                <strong>{{ activePercent }}%</strong>
                <span>đang hoạt động</span>
              </div>
            </div>

            <div class="legend-list">
              <div class="legend-item">
                <span class="legend-dot legend-dot--active"></span>
                <div>
                  <strong>{{ stats.activeUsers }}</strong>
                  <span>Đang hoạt động · {{ activePercent }}%</span>
                </div>
              </div>
              <div class="legend-item">
                <span class="legend-dot legend-dot--inactive"></span>
                <div>
                  <strong>{{ stats.inactiveUsers }}</strong>
                  <span>Không hoạt động · {{ inactivePercent }}%</span>
                </div>
              </div>
            </div>
          </div>
        </BaseCard>

        <BaseCard class="chart-card metrics-card">
          <div class="chart-header">
            <div>
              <h2>Quy mô hệ thống</h2>
              <p>So sánh các chỉ số chính</p>
            </div>
            <span class="chart-badge">Tổng quan</span>
          </div>

          <div class="bar-chart">
            <div v-for="item in metricBars" :key="item.label" class="bar-row">
              <div class="bar-label">
                <span>{{ item.icon }}</span>
                <span>{{ item.label }}</span>
                <strong>{{ item.value }}</strong>
              </div>
              <div class="bar-track">
                <div class="bar-fill" :style="{ width: `${item.width}%` }"></div>
              </div>
            </div>
          </div>

          <div class="insight-box">
            <span class="insight-icon">✨</span>
            <div>
              <strong>Hoạt động mới</strong>
              <p>{{ stats.newUsersLast7Days }} người dùng mới đã đăng ký trong 7 ngày gần đây.</p>
            </div>
          </div>
        </BaseCard>
      </div>
    </template>
  </div>
</template>

<style scoped src="../styles/AdminDashboardView.css"></style>
