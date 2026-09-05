<script setup>
import { ref, onMounted, watch, computed } from 'vue'
import { useWeddingStore } from '@/stores/weddingStore'
import { budgetApi } from '@/features/budget/api/budgetApi'
import { getApiError } from '@/utils/apiError'
import { useRoute, useRouter } from 'vue-router'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseAlert from '@/components/ui/BaseAlert.vue'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'

import BudgetSummaryCards from '../components/BudgetSummaryCards.vue'
import BudgetItemList from '../components/BudgetItemList.vue'
import BudgetTotalModal from '../components/BudgetTotalModal.vue'
import BudgetItemModal from '../components/BudgetItemModal.vue'

const route = useRoute()
const router = useRouter()
const weddingStore = useWeddingStore()

const isViewer = computed(() => weddingStore.isViewer)

const CATEGORY_META = {
  venue: { icon: '🏰', label: 'Địa điểm' },
  dress: { icon: '👗', label: 'Trang phục' },
  photo: { icon: '📸', label: 'Ảnh & Quay phim' },
  decor: { icon: '🌸', label: 'Hoa & Decor' },
  food: { icon: '🍽️', label: 'Ẩm thực' },
  mc_music: { icon: '🎤', label: 'MC & Âm nhạc' },
  vehicle: { icon: '🚗', label: 'Xe hoa' },
  other: { icon: '📝', label: 'Khác' },
}

const STATUSES = { UNPAID: 'Chưa thanh toán', DEPOSITED: 'Đã cọc', PAID: 'Đã thanh toán' }

const loading = ref(true)
const errorMessage = ref('')
const summary = ref(null)
const items = ref([])
const currentPage = ref(1)

const showTotalModal = ref(false)
const showItemModal = ref(false)
const isSubmitting = ref(false)
const isEditing = ref(false)
const newTotalBudget = ref(0)
const itemForm = ref({
  id: null,
  category: 'venue',
  itemName: '',
  estimatedCost: 0,
  actualCost: 0,
  paymentStatus: 'UNPAID',
  paidAt: '',
  version: null,
})

const paginatedItems = computed(() => {
  const start = (currentPage.value - 1) * 10
  return items.value.slice(start, start + 10)
})

const totalPages = computed(() => Math.ceil(items.value.length / 10))

const fetchBudgetData = async () => {
  const weddingId = route.params.id
  if (!weddingId) return
  loading.value = true
  errorMessage.value = ''
  try {
    if (!weddingStore.selectedWedding) {
      const wedding = await weddingStore.fetchWedding(weddingId)
      weddingStore.setActiveWedding(wedding, wedding.myRole)
    }
    const response = await budgetApi.getOverview(weddingId)
    summary.value = response.data.summary
    items.value = response.data.items
  } catch (error) {
    errorMessage.value = getApiError(error).message
    if (error.response?.status === 403 || error.response?.status === 404) router.push('/welcome')
  } finally {
    loading.value = false
  }
}

onMounted(fetchBudgetData)
watch(() => weddingStore.selectedWedding?.id, fetchBudgetData)
watch(totalPages, (newVal) => {
  if (currentPage.value > newVal && newVal > 0) currentPage.value = newVal
})

const openTotalModal = () => {
  newTotalBudget.value = summary.value?.totalBudget || 0
  showTotalModal.value = true
}

const submitTotalBudget = async () => {
  isSubmitting.value = true
  try {
    await budgetApi.updateTotalBudget(weddingStore.selectedWedding?.id, {
      totalBudget: newTotalBudget.value,
      version: summary.value.weddingVersion,
    })
    showTotalModal.value = false
    await fetchBudgetData()
  } catch (error) {
    alert(getApiError(error).message)
  } finally {
    isSubmitting.value = false
  }
}

const openAddItemModal = () => {
  isEditing.value = false
  itemForm.value = {
    id: null,
    category: 'venue',
    itemName: '',
    estimatedCost: 0,
    actualCost: 0,
    paymentStatus: 'UNPAID',
    paidAt: '',
    version: null,
  }
  showItemModal.value = true
}

const openEditItemModal = (item) => {
  isEditing.value = true
  itemForm.value = { ...item }
  showItemModal.value = true
}

const submitItem = async () => {
  isSubmitting.value = true
  try {
    const payload = { ...itemForm.value }
    if (payload.paymentStatus !== 'PAID') payload.paidAt = null
    if (isEditing.value)
      await budgetApi.updateItem(weddingStore.selectedWedding?.id, payload.id, payload)
    else await budgetApi.createItem(weddingStore.selectedWedding?.id, payload)
    showItemModal.value = false
    await fetchBudgetData()
  } catch (error) {
    alert(getApiError(error).message)
  } finally {
    isSubmitting.value = false
  }
}

const handleStatusChange = async (item, newStatus) => {
  const oldStatus = item.paymentStatus
  item.paymentStatus = newStatus

  let paidDate = item.paidAt
  if (newStatus === 'PAID' && !paidDate) {
    paidDate = new Date().toISOString().split('T')[0]
  } else if (newStatus !== 'PAID') {
    paidDate = null
  }

  try {
    await budgetApi.updatePaymentStatus(weddingStore.selectedWedding?.id, item.id, {
      paymentStatus: newStatus,
      paidAt: paidDate,
      version: item.version,
    })
    await fetchBudgetData()
  } catch (error) {
    item.paymentStatus = oldStatus
    alert(getApiError(error).message)
  }
}

const deleteItem = async () => {
  if (!confirm('Xóa khoản chi này?')) return
  isSubmitting.value = true
  try {
    await budgetApi.removeItem(
      weddingStore.selectedWedding?.id,
      itemForm.value.id,
      itemForm.value.version,
    )
    showItemModal.value = false
    await fetchBudgetData()
  } catch (error) {
    alert(getApiError(error).message)
  } finally {
    isSubmitting.value = false
  }
}

const goToAssistant = () => {
  const weddingId = weddingStore.selectedWedding?.id || route.params.id
  if (weddingId) router.push(`/weddings/${weddingId}/assistant`)
}
</script>

<template>
  <div class="budget-page slide-in">
    <div
      v-if="loading"
      class="loading-state"
      style="text-align: center; padding: 40px; color: var(--brand-plum-soft)"
    >
      <BaseSpinner size="md" color="var(--primary)" style="margin-bottom: 12px" />
      <p>Đang tải...</p>
    </div>

    <BaseAlert v-else-if="errorMessage" type="error">{{ errorMessage }}</BaseAlert>

    <template v-else>
      <div class="header-section">
        <h2 class="page-title">Ngân sách cưới 💰</h2>
        <BaseButton v-if="!isViewer" @click="openAddItemModal" variant="primary"
          >+ Thêm khoản chi</BaseButton
        >
      </div>

      <BudgetSummaryCards
        :summary="summary"
        :is-viewer="isViewer"
        @open-total-modal="openTotalModal"
      />

      <div class="ai-banner" v-if="!isViewer" @click="goToAssistant">
        <div class="ai-content">
          <span>✨</span> AI gợi ý phân bổ ngân sách phù hợp với đám cưới của bạn
        </div>
        <span>→</span>
      </div>

      <BudgetItemList
        :items="paginatedItems"
        :category-meta="CATEGORY_META"
        :statuses="STATUSES"
        :is-viewer="isViewer"
        :current-page="currentPage"
        :total-pages="totalPages"
        @edit-item="openEditItemModal"
        @status-change="handleStatusChange"
        @update:currentPage="currentPage = $event"
      />
    </template>

    <BudgetTotalModal
      :show="showTotalModal"
      v-model:total="newTotalBudget"
      :is-submitting="isSubmitting"
      @close="showTotalModal = false"
      @submit="submitTotalBudget"
    />

    <BudgetItemModal
      :show="showItemModal"
      :is-editing="isEditing"
      v-model:form="itemForm"
      :is-submitting="isSubmitting"
      :category-meta="CATEGORY_META"
      :statuses="STATUSES"
      @close="showItemModal = false"
      @submit="submitItem"
      @delete="deleteItem"
    />
  </div>
</template>

<style scoped src="../styles/BudgetView.css"></style>
