<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useWeddingStore } from '@/stores/weddingStore'
import { checklistApi } from '@/features/checklist/api/checklistApi'
import { getApiError } from '@/utils/apiError'
import BaseProgressBar from '@/components/ui/BaseProgressBar.vue'
import BaseAlert from '@/components/ui/BaseAlert.vue'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'
import { useRoute, useRouter } from 'vue-router'
import ChecklistCategoryCard from '../components/ChecklistCategoryCard.vue'
import ChecklistTaskModal from '../components/ChecklistTaskModal.vue'
import { membershipApi } from '@/features/membership/api/membershipApi'

const route = useRoute()
const router = useRouter()
const weddingStore = useWeddingStore()

const isViewer = computed(() => weddingStore.selectedWedding?.myRole === 'VIEWER')

const CATEGORY_META = {
  venue: { id: 'venue', icon: '🏰', label: 'Địa điểm' },
  dress: { id: 'dress', icon: '👗', label: 'Trang phục' },
  photo: { id: 'photo', icon: '📸', label: 'Ảnh cưới' },
  decor: { id: 'decor', icon: '💐', label: 'Hoa & Decor' },
  food: { id: 'food', icon: '🍽️', label: 'Ẩm thực' },
  other: { id: 'other', icon: '📝', label: 'Khác' },
}

const PRIORITIES = { LOW: 'Thấp', MEDIUM: 'Trung bình', HIGH: 'Cao' }
const STATUSES = { TODO: 'Cần làm', IN_PROGRESS: 'Đang làm', DONE: 'Đã xong', CANCELED: 'Hủy' }

const categoryPages = ref({})
const activeTab = ref('all')
const tasks = ref([])
const summary = ref({ total: 0, done: 0, progressPercent: 0 })
const loading = ref(true)
const members = ref([])
const errorMessage = ref('')
const showModal = ref(false)
const isSubmitting = ref(false)
const isEditing = ref(false)

const taskForm = ref({
  id: null,
  title: '',
  category: 'venue',
  priority: 'MEDIUM',
  deadline: '',
  note: '',
  status: 'TODO',
  version: null,
  assignedMemberId: null,
})

const fetchChecklistData = async () => {
  const weddingId = route.params.id
  if (!weddingId) return
  loading.value = true
  errorMessage.value = ''
  try {
    if (!weddingStore.selectedWedding) {
      const wedding = await weddingStore.fetchWedding(weddingId)
      weddingStore.setActiveWedding(wedding, wedding.myRole)
    }
    const [tasksRes, summaryRes, membersRes] = await Promise.all([
      checklistApi.getAll(weddingId),
      checklistApi.getSummary(weddingId),
      membershipApi.getMembers(weddingId),
    ])
    tasks.value = tasksRes.data
    summary.value = summaryRes.data
    members.value = membersRes.data
  } catch (error) {
    errorMessage.value = getApiError(error).message
    if (error.response?.status === 403 || error.response?.status === 404) {
      router.push('/welcome')
    }
  } finally {
    loading.value = false
  }
}

onMounted(fetchChecklistData)
watch(() => weddingStore.selectedWedding?.id, fetchChecklistData)

const tabs = computed(() => {
  const baseTabs = [{ id: 'all', label: 'Tất cả' }]
  categoriesProgress.value.forEach((c) => baseTabs.push({ id: c.id, label: c.label }))
  return baseTabs
})

const categoriesProgress = computed(() => {
  const result = []
  const statusWeight = { IN_PROGRESS: 1, TODO: 2, DONE: 3, CANCELED: 4 }
  const priorityWeight = { HIGH: 1, MEDIUM: 2, LOW: 3 }
  for (const key in CATEGORY_META) {
    let catTasks = tasks.value.filter((t) => t.category === key)
    if (catTasks.length === 0) continue
    const completed = catTasks.filter((t) => t.status === 'DONE').length
    const total = catTasks.length
    catTasks.sort((a, b) => {
      if (statusWeight[a.status] !== statusWeight[b.status])
        return statusWeight[a.status] - statusWeight[b.status]
      if (priorityWeight[a.priority] !== priorityWeight[b.priority])
        return priorityWeight[a.priority] - priorityWeight[b.priority]
      const dateA = a.deadline ? new Date(a.deadline).getTime() : Infinity
      const dateB = b.deadline ? new Date(b.deadline).getTime() : Infinity
      return dateA - dateB
    })
    if (!categoryPages.value[key]) categoryPages.value[key] = 1
    const currentPage = categoryPages.value[key]
    const totalPages = Math.ceil(total / 5)
    if (currentPage > totalPages) categoryPages.value[key] = Math.max(1, totalPages)
    const paginatedTasks = catTasks.slice(
      (categoryPages.value[key] - 1) * 5,
      categoryPages.value[key] * 5,
    )
    result.push({
      id: key,
      ...CATEGORY_META[key],
      completed,
      total,
      percent: Math.round((completed / total) * 100),
      tasks: paginatedTasks,
      totalPages,
      currentPage: categoryPages.value[key],
    })
  }
  return result
})

const filteredCategories = computed(() => {
  if (activeTab.value === 'all') return categoriesProgress.value
  return categoriesProgress.value.filter((c) => c.id === activeTab.value)
})

const handleStatusChange = async (task, event) => {
  const weddingId = weddingStore.selectedWedding?.id
  const newStatus = event.target.value
  const oldStatus = task.status
  task.status = newStatus
  try {
    await checklistApi.updateStatus(weddingId, task.id, {
      status: newStatus,
      version: task.version,
    })
    await fetchChecklistData()
  } catch (error) {
    task.status = oldStatus
    alert(getApiError(error).message)
  }
}

const openAddModal = () => {
  isEditing.value = false
  taskForm.value = {
    id: null,
    title: '',
    category: 'venue',
    priority: 'MEDIUM',
    deadline: '',
    note: '',
    status: 'TODO',
    version: null,
    assignedMemberId: null,
  }
  showModal.value = true
}

const openEditModal = (task) => {
  isEditing.value = true
  taskForm.value = { ...task }
  showModal.value = true
}

const closeModal = () => {
  showModal.value = false
  errorMessage.value = ''
}

const submitTask = async () => {
  const weddingId = weddingStore.selectedWedding?.id
  if (!weddingId || !taskForm.value.title.trim()) return
  isSubmitting.value = true
  errorMessage.value = ''
  try {
    const payload = { ...taskForm.value }
    if (!payload.deadline) payload.deadline = null
    if (isEditing.value) await checklistApi.update(weddingId, payload.id, payload)
    else await checklistApi.create(weddingId, payload)
    closeModal()
    await fetchChecklistData()
  } catch (error) {
    errorMessage.value = getApiError(error).message || 'Có lỗi xảy ra'
  } finally {
    isSubmitting.value = false
  }
}

const deleteTask = async () => {
  if (!confirm('Bạn có chắc chắn muốn xóa công việc này?')) return
  const weddingId = weddingStore.selectedWedding?.id
  isSubmitting.value = true
  errorMessage.value = ''
  try {
    await checklistApi.remove(weddingId, taskForm.value.id, taskForm.value.version)
    closeModal()
    await fetchChecklistData()
  } catch (error) {
    errorMessage.value = getApiError(error).message
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <div class="checklist-page slide-in">
    <div v-if="loading" style="text-align: center; padding: 40px; color: var(--brand-plum-soft)">
      <BaseSpinner size="md" color="var(--primary)" style="margin-bottom: 12px" />
      <p>Đang tải dữ liệu...</p>
    </div>

    <BaseAlert v-else-if="errorMessage && !showModal" type="error">{{ errorMessage }}</BaseAlert>

    <template v-else>
      <div class="header-section">
        <div class="header-text-row">
          <div>
            <h2 class="page-title">Checklist công việc</h2>
            <p class="progress-text">{{ summary.done }} / {{ summary.total }} việc đã hoàn thành</p>
          </div>
          <BaseButton @click="openAddModal" v-if="!isViewer && !loading" variant="primary">
            + Thêm công việc
          </BaseButton>
        </div>
        <BaseProgressBar
          :percentage="summary.progressPercent"
          color="primary"
          class="main-progress"
        />
      </div>

      <div class="tabs-container" v-if="categoriesProgress.length > 0">
        <button
          v-for="tab in tabs"
          :key="tab.id"
          @click="activeTab = tab.id"
          class="tab-btn"
          :class="{ active: activeTab === tab.id }"
        >
          {{ tab.label }}
        </button>
      </div>

      <div v-if="categoriesProgress.length === 0" class="empty-tasks">
        <span class="emoji">📝</span>
        <h3>Chưa có công việc nào</h3>
        <p>Hãy thêm công việc đầu tiên để lên lịch cho ngày trọng đại nhé!</p>
        <BaseButton @click="openAddModal" variant="outline" style="margin-top: 16px"
          >+ Thêm ngay</BaseButton
        >
      </div>

      <div class="category-grid" :class="{ 'single-column': activeTab !== 'all' }">
        <ChecklistCategoryCard
          v-for="cat in filteredCategories"
          :key="cat.id"
          :cat="cat"
          :isViewer="isViewer"
          :loading="loading"
          :statuses="STATUSES"
          :priorities="PRIORITIES"
          :currentPage="categoryPages[cat.id]"
          @status-change="handleStatusChange"
          @edit="openEditModal"
          @update:page="categoryPages[cat.id] = $event"
        />
      </div>
    </template>

    <ChecklistTaskModal
      :show="showModal"
      :isEditing="isEditing"
      v-model:form="taskForm"
      :errorMessage="errorMessage"
      :isSubmitting="isSubmitting"
      :categories="CATEGORY_META"
      :priorities="PRIORITIES"
      :statuses="STATUSES"
      :members="members"
      @close="closeModal"
      @submit="submitTask"
      @delete="deleteTask"
    />
  </div>
</template>

<style scoped src="../styles/ChecklistView.css"></style>
