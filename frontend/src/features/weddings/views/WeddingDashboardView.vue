<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import httpClient from '@/services/api/httpClient'
import { getApiError } from '@/utils/apiError'
import { useWeddingStore } from '@/stores/weddingStore'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'
import { checklistApi } from '@/features/checklist/api/checklistApi.js'

import DashboardHero from '../components/dashboard/DashboardHero.vue'
import DashboardStats from '../components/dashboard/DashboardStats.vue'
import DashboardUpcomingTasks from '../components/dashboard/DashboardUpcomingTasks.vue'
import DashboardAiCard from '../components/dashboard/DashboardAiCard.vue'

const route = useRoute()
const router = useRouter()
const weddingStore = useWeddingStore()

const isViewer = computed(() => weddingStore.selectedWedding?.myRole === 'VIEWER')

const loading = ref(true)
const error = ref('')
const dashboardData = ref(null)
const upcomingTasks = ref([])

const PRIORITIES = { LOW: 'Thấp', MEDIUM: 'Trung bình', HIGH: 'Cao' }
const getPriorityVariant = (p) =>
  p === 'HIGH' ? 'danger' : p === 'MEDIUM' ? 'warning' : 'secondary'

const fetchDashboard = async () => {
  const weddingId = route.params.id
  if (!weddingId) return
  loading.value = true
  error.value = ''
  try {
    const [dashboardRes, tasksRes] = await Promise.all([
      httpClient.get(`/weddings/${weddingId}/dashboard`),
      checklistApi.getAll(weddingId),
    ])
    dashboardData.value = dashboardRes.data
    if (!weddingStore.selectedWedding || weddingStore.selectedWedding.id !== Number(weddingId)) {
      weddingStore.setActiveWedding(
        {
          id: dashboardRes.data.weddingId,
          weddingName: dashboardRes.data.weddingName,
          myRole: dashboardRes.data.myRole,
        },
        dashboardRes.data.myRole,
      )
    }
    const activeTasks = tasksRes.data.filter((t) => t.status !== 'DONE' && t.status !== 'CANCELED')
    const priorityWeight = { HIGH: 1, MEDIUM: 2, LOW: 3 }
    activeTasks.sort((a, b) => {
      const dateA = a.deadline ? new Date(a.deadline).getTime() : Infinity
      const dateB = b.deadline ? new Date(b.deadline).getTime() : Infinity
      if (dateA !== dateB) return dateA - dateB
      return priorityWeight[a.priority] - priorityWeight[b.priority]
    })
    upcomingTasks.value = activeTasks.slice(0, 3)
  } catch (err) {
    error.value = getApiError(err).message
  } finally {
    loading.value = false
  }
}

onMounted(fetchDashboard)

const goToAssistant = () => {
  const weddingId = weddingStore.selectedWedding?.id || route.params.id
  if (weddingId) router.push(`/weddings/${weddingId}/assistant`)
}

watch(
  () => route.params.id,
  (newId) => {
    if (newId) fetchDashboard()
  },
)
</script>

<template>
  <div v-if="loading" class="loading-state">
    <BaseSpinner size="md" color="var(--primary)" style="margin-bottom: 12px" />
    <p>Đang tải...</p>
  </div>
  <div v-else-if="error" class="error-state">
    <p class="text-danger">{{ error }}</p>
    <button class="btn-outline-primary mt-4" @click="fetchDashboard">Thử lại</button>
  </div>
  <div v-else class="dashboard-container">
    <DashboardHero :dashboardData="dashboardData" />
    <DashboardStats :dashboardData="dashboardData" />
    <div class="bottom-grid" :class="{ 'single-column': isViewer }">
      <DashboardUpcomingTasks
        :tasks="upcomingTasks"
        :priorities="PRIORITIES"
        :getPriorityVariant="getPriorityVariant"
      />
      <DashboardAiCard v-if="!isViewer && !loading" @open-assistant="goToAssistant" />
    </div>
  </div>
</template>

<style scoped src="../styles/WeddingDashboardView.css"></style>
