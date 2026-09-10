<script setup>
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute } from 'vue-router'
import { useWeddingStore } from '@/stores/weddingStore'
import { guestApi } from '@/features/guest/api/guestApi'
import { getApiError } from '@/utils/apiError'
import { Download, Upload } from 'lucide-vue-next'

import BaseSpinner from '@/components/ui/BaseSpinner.vue'
import BaseAlert from '@/components/ui/BaseAlert.vue'

import GuestListTab from '../components/GuestListTab.vue'
import GuestMapTab from '../components/GuestMapTab.vue'
import GuestFormModal from '../components/GuestFormModal.vue'
import TableSetupModal from '../components/TableSetupModal.vue'
import GuestImportModal from '../components/GuestImportModal.vue'
import GuestGroupModal from '../components/GuestGroupModal.vue'

const route = useRoute()
const weddingStore = useWeddingStore()

const isViewer = computed(() => {
  const role = weddingStore.selectedWedding?.myRole
  return !role || role === 'VIEWER'
})

const activeTab = ref('list')
const guests = ref([])
const groups = ref([])
const tables = ref([])
const loading = ref(true)
const errorMessage = ref('')
const isSubmitting = ref(false)
const isSavingTable = ref(false)

const showGuestModal = ref(false)
const showTableSetupModal = ref(false)
const showImportModal = ref(false)
const showGroupModal = ref(false)

const searchQuery = ref('')
const filterSide = ref('ALL')
const filterTable = ref('ALL')
const currentPage = ref(1)
const ITEMS_PER_PAGE = 10

const isEditingGuest = ref(false)
const guestForm = ref({
  id: null,
  fullName: '',
  phone: '',
  side: 'COMMON',
  groupId: null,
  tableId: null,
  note: '',
  isInvitationSent: false,
  version: null,
})

const tableGenCount = ref(10)
const isSidebarOpen = ref(true)
const isLayoutChanged = ref(false)
const updatingGuestId = ref(null)
const selectedTable = ref(null)
const tableEditName = ref('')

const fetchData = async () => {
  const weddingId = route.params.id
  if (!weddingId) return
  loading.value = true
  errorMessage.value = ''
  try {
    if (!weddingStore.selectedWedding) {
      const wedding = await weddingStore.fetchWedding(weddingId)
      weddingStore.setActiveWedding(wedding, wedding.myRole)
    }
    const [guestRes, tableRes, groupRes] = await Promise.all([
      guestApi.getGuests(weddingId),
      guestApi.getTables(weddingId),
      guestApi.getGroups(weddingId),
    ])
    guests.value = guestRes.data
    groups.value = groupRes.data
    tables.value = tableRes.data.map((t, idx) => ({
      ...t,
      positionX: t.positionX > 0 ? t.positionX : (idx % 6) * 150 + 50,
      positionY: t.positionY > 0 ? t.positionY : Math.floor(idx / 6) * 150 + 150,
    }))
  } catch (error) {
    errorMessage.value = getApiError(error).message
  } finally {
    loading.value = false
  }
}

onMounted(fetchData)
watch(() => weddingStore.selectedWedding?.id, fetchData)
watch([searchQuery, filterSide, filterTable], () => {
  currentPage.value = 1
})

const filteredGuests = computed(() => {
  return guests.value.filter((g) => {
    const query = searchQuery.value.toLowerCase()
    const matchSearch =
      g.fullName.toLowerCase().includes(query) ||
      (g.groupName && g.groupName.toLowerCase().includes(query))
    const matchSide = filterSide.value === 'ALL' || g.side === filterSide.value
    const matchTable =
      filterTable.value === 'ALL'
        ? true
        : filterTable.value === 'UNASSIGNED'
          ? !g.tableId
          : g.tableId === filterTable.value
    return matchSearch && matchSide && matchTable
  })
})

const totalPages = computed(() => Math.ceil(filteredGuests.value.length / ITEMS_PER_PAGE))
const paginatedGuests = computed(() => {
  const start = (currentPage.value - 1) * ITEMS_PER_PAGE
  return filteredGuests.value.slice(start, start + ITEMS_PER_PAGE)
})

const stats = computed(() => ({
  total: guests.value.length,
  bride: guests.value.filter((g) => g.side === 'BRIDE').length,
  groom: guests.value.filter((g) => g.side === 'GROOM').length,
  common: guests.value.filter((g) => g.side === 'COMMON').length,
}))

const openAddGuest = () => {
  isEditingGuest.value = false
  guestForm.value = {
    id: null,
    fullName: '',
    phone: '',
    side: 'COMMON',
    groupId: null,
    tableId: null,
    note: '',
    isInvitationSent: false,
    version: null,
  }
  showGuestModal.value = true
}

const openEditGuest = (g) => {
  if (isViewer.value) return
  isEditingGuest.value = true
  guestForm.value = { ...g, groupId: g.groupId || null }
  showGuestModal.value = true
}

const handleGroupCreated = async () => {
  try {
    const res = await guestApi.getGroups(weddingStore.selectedWedding.id)
    groups.value = res.data
  } catch (e) {
    alert(getApiError(e).message)
  }
}

const submitGuest = async () => {
  if (!guestForm.value.fullName) return
  isSubmitting.value = true
  try {
    const wId = weddingStore.selectedWedding.id
    if (isEditingGuest.value) await guestApi.updateGuest(wId, guestForm.value.id, guestForm.value)
    else await guestApi.createGuest(wId, guestForm.value)
    showGuestModal.value = false
    await fetchData()
  } catch (e) {
    alert(getApiError(e).message)
  } finally {
    isSubmitting.value = false
  }
}

const deleteGuest = async () => {
  if (!confirm('Xóa khách mời này?')) return
  isSubmitting.value = true
  try {
    await guestApi.deleteGuest(
      weddingStore.selectedWedding.id,
      guestForm.value.id,
      guestForm.value.version,
    )
    showGuestModal.value = false
    await fetchData()
  } catch (e) {
    alert(getApiError(e).message)
  } finally {
    isSubmitting.value = false
  }
}

const toggleInvitation = async (g, event) => {
  if (isViewer.value || updatingGuestId.value === g.id) {
    if (event) event.target.checked = g.isInvitationSent
    return
  }
  updatingGuestId.value = g.id
  const originalStatus = g.isInvitationSent
  g.isInvitationSent = !originalStatus

  try {
    const payload = { ...g, isInvitationSent: g.isInvitationSent }
    const res = await guestApi.updateGuest(weddingStore.selectedWedding.id, g.id, payload)
    const index = guests.value.findIndex((item) => item.id === g.id)
    if (index !== -1) guests.value[index] = res.data
  } catch (e) {
    g.isInvitationSent = originalStatus
    if (event) event.target.checked = originalStatus
    alert(getApiError(e).message)
    await fetchData()
  } finally {
    updatingGuestId.value = null
  }
}

const removeGuestFromTable = async (g) => {
  if (!confirm(`Gỡ ${g.fullName} ra khỏi bàn này?`)) return
  try {
    const payload = { ...g, tableId: null }
    await guestApi.updateGuest(weddingStore.selectedWedding.id, g.id, payload)
    await fetchData()
  } catch (e) {
    alert(getApiError(e).message)
  }
}

const openTableSetup = () => {
  tableGenCount.value = tables.value.length || 10
  showTableSetupModal.value = true
}

const submitGenerateTables = async () => {
  if (tableGenCount.value <= 0) return alert('Số bàn phải lớn hơn 0')
  isSubmitting.value = true
  try {
    await guestApi.generateTables(weddingStore.selectedWedding.id, tableGenCount.value)
    showTableSetupModal.value = false
    await fetchData()
  } catch (e) {
    alert(getApiError(e).message)
  } finally {
    isSubmitting.value = false
  }
}

const selectTable = (table) => {
  selectedTable.value = table
  tableEditName.value = table.name
}

const saveTableName = async () => {
  if (
    tableEditName.value === selectedTable.value.name ||
    !tableEditName.value ||
    isSavingTable.value
  )
    return
  isSavingTable.value = true
  try {
    const payload = { ...selectedTable.value, name: tableEditName.value }
    const res = await guestApi.updateTable(
      weddingStore.selectedWedding.id,
      selectedTable.value.id,
      payload,
    )
    const index = tables.value.findIndex((t) => t.id === selectedTable.value.id)
    if (index !== -1) tables.value[index] = res.data
    selectedTable.value = res.data
  } catch (e) {
    tableEditName.value = selectedTable.value.name
    alert(getApiError(e).message)
  } finally {
    isSavingTable.value = false
  }
}

const handleUpdateTablePosition = (tableId, x, y) => {
  const t = tables.value.find((tbl) => tbl.id === tableId)
  if (t) {
    t.positionX = x
    t.positionY = y
    isLayoutChanged.value = true
  }
}

const saveLayout = async () => {
  isSubmitting.value = true
  try {
    const layouts = tables.value.map((t) => ({
      id: t.id,
      positionX: t.positionX,
      positionY: t.positionY,
      version: t.version,
    }))
    await guestApi.updateTableLayout(weddingStore.selectedWedding.id, layouts)
    isLayoutChanged.value = false
    alert('Đã lưu vị trí sơ đồ!')
    await fetchData()
  } catch (e) {
    alert(getApiError(e).message)
  } finally {
    isSubmitting.value = false
  }
}

const handleDownloadTemplate = async () => {
  try {
    const res = await guestApi.downloadTemplate(weddingStore.selectedWedding.id)
    downloadBlob(res.data, 'template_khach_moi.xlsx')
  } catch (e) {
    alert('Lỗi tải template')
  }
}

const handleExport = async () => {
  try {
    const res = await guestApi.exportGuests(weddingStore.selectedWedding.id)
    downloadBlob(res.data, 'danh_sach_khach.xlsx')
  } catch (e) {
    alert('Lỗi xuất file')
  }
}

const handleImport = async (e) => {
  const file = e.target.files[0]
  if (!file) return
  isSubmitting.value = true
  try {
    await guestApi.importGuests(weddingStore.selectedWedding.id, file)
    alert('Import thành công!')
    showImportModal.value = false
    await fetchData()
  } catch (err) {
    alert(getApiError(err).message)
  } finally {
    isSubmitting.value = false
    e.target.value = ''
  }
}

const downloadBlob = (blob, filename) => {
  const url = window.URL.createObjectURL(new Blob([blob]))
  const link = document.createElement('a')
  link.href = url
  link.setAttribute('download', filename)
  document.body.appendChild(link)
  link.click()
  link.remove()
}
</script>

<template>
  <div class="guest-page slide-in">
    <BaseAlert v-if="errorMessage" type="error" style="margin: 32px 32px 0">{{
        errorMessage
      }}</BaseAlert>

    <template v-else>
      <div class="header-wrap" :class="{ 'border-b': activeTab === 'list' }">
        <div>
          <h2 class="page-title">Khách mời 💌</h2>
          <div class="tabs">
            <button @click="activeTab = 'list'" :class="{ active: activeTab === 'list' }">
              Danh sách
            </button>
            <button @click="activeTab = 'map'" :class="{ active: activeTab === 'map' }">
              Sơ đồ bàn tiệc
            </button>
          </div>
        </div>

        <div class="header-actions">
          <template v-if="activeTab === 'list'">
            <button
              v-if="!isViewer && !loading"
              @click="showGroupModal = true"
              class="btn-action outline"
            >
              👥 Quản lý nhóm
            </button>
            <button
              v-if="!isViewer && !loading"
              @click="showImportModal = true"
              class="btn-action outline"
            >
              <Upload size="16" /> Import Excel
            </button>
            <button v-if="!isViewer && !loading" @click="handleExport" class="btn-action outline">
              <Download size="16" /> Xuất danh sách
            </button>
          </template>
          <template v-else>
            <button v-if="!isViewer && !loading" @click="openTableSetup" class="btn-action outline">
              🍽️ Quản lý bàn
            </button>
            <button
              v-if="!isViewer && !loading && isLayoutChanged"
              @click="saveLayout"
              :disabled="isSubmitting"
              class="btn-action solid"
            >
              Lưu vị trí bàn
            </button>
          </template>
        </div>
      </div>

      <div v-if="loading" class="loading-state text-center" style="padding: 40px">
        <BaseSpinner size="md" color="var(--primary)" style="margin-bottom: 12px" />
        <p>Đang tải dữ liệu...</p>
      </div>

      <div v-else class="content-wrapper">
        <GuestListTab
          v-if="activeTab === 'list'"
          v-model:searchQuery="searchQuery"
          v-model:filterSide="filterSide"
          v-model:filterTable="filterTable"
          v-model:currentPage="currentPage"
          :stats="stats"
          :tables="tables"
          :guests="guests"
          :filteredGuests="filteredGuests"
          :paginatedGuests="paginatedGuests"
          :totalPages="totalPages"
          :isViewer="isViewer"
          :loading="loading"
          :updatingGuestId="updatingGuestId"
          @open-edit-guest="openEditGuest"
          @open-add-guest="openAddGuest"
          @toggle-invitation="toggleInvitation"
        />

        <GuestMapTab
          v-else
          :tables="tables"
          :guests="guests"
          :isViewer="isViewer"
          :loading="loading"
          v-model:isSidebarOpen="isSidebarOpen"
          v-model:selectedTable="selectedTable"
          v-model:tableEditName="tableEditName"
          @select-table="selectTable"
          @save-table-name="saveTableName"
          @remove-guest-from-table="removeGuestFromTable"
          @update-table-position="handleUpdateTablePosition"
        />
      </div>
    </template>

    <GuestFormModal
      :show="showGuestModal"
      :isEditing="isEditingGuest"
      :isSubmitting="isSubmitting"
      :tables="tables"
      :groups="groups"
      v-model:form="guestForm"
      @close="showGuestModal = false"
      @submit="submitGuest"
      @delete="deleteGuest"
    />
    <TableSetupModal
      :show="showTableSetupModal"
      :isSubmitting="isSubmitting"
      v-model:count="tableGenCount"
      @close="showTableSetupModal = false"
      @submit="submitGenerateTables"
    />
    <GuestGroupModal
      :show="showGroupModal"
      :groups="groups"
      :weddingId="weddingStore.selectedWedding?.id || route.params.id"
      :isSubmitting="isSubmitting"
      @close="showGroupModal = false"
      @created="handleGroupCreated"
    />
    <GuestImportModal
      :show="showImportModal"
      :isSubmitting="isSubmitting"
      @close="showImportModal = false"
      @import="handleImport"
      @download-template="handleDownloadTemplate"
    />
  </div>
</template>

<style scoped src="../styles/GuestView.css"></style>
