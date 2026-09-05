<script setup>
import { computed } from 'vue'
import { ChevronLeft, ChevronRight, X } from 'lucide-vue-next'
import DraggableTable from './DraggableTable.vue'

const isSidebarOpen = defineModel('isSidebarOpen', { type: Boolean })
const selectedTable = defineModel('selectedTable', { type: Object, default: null })
const tableEditName = defineModel('tableEditName', { type: String })

const props = defineProps({
  tables: { type: Array, required: true },
  guests: { type: Array, required: true },
  isViewer: { type: Boolean, default: false },
  loading: { type: Boolean, default: false },
})

defineEmits([
  'select-table',
  'save-table-name',
  'remove-guest-from-table',
  'update-table-position',
])

const selectedTableGuests = computed(() => {
  if (!selectedTable.value) return []
  return props.guests.filter((g) => g.tableId === selectedTable.value.id)
})

const canvasWidth = computed(() => {
  let max = 1200
  props.tables.forEach((t) => {
    if (t.positionX > max) max = t.positionX
  })
  return max + 300
})

const canvasHeight = computed(() => {
  let max = 800
  props.tables.forEach((t) => {
    if (t.positionY > max) max = t.positionY
  })
  return max + 300
})
</script>

<template>
  <div class="map-container">
    <div class="tables-sidebar" :class="{ 'is-closed': !isSidebarOpen }">
      <div class="sidebar-header-row">
        <h3 v-show="isSidebarOpen">Danh sách bàn ({{ tables.length }})</h3>
        <button
          class="toggle-sidebar-btn"
          @click="isSidebarOpen = !isSidebarOpen"
          title="Ẩn/Hiện sidebar"
        >
          <ChevronLeft v-if="isSidebarOpen" size="18" />
          <ChevronRight v-else size="18" />
        </button>
      </div>
      <div v-show="isSidebarOpen" class="tables-grid">
        <div
          v-for="t in tables"
          :key="t.id"
          class="mini-table-card"
          :class="{ active: selectedTable?.id === t.id }"
          @click="$emit('select-table', t)"
        >
          <strong>{{ t.name }}</strong>
          <small>{{ guests.filter((g) => g.tableId === t.id).length }}/{{ t.capacity }}</small>
        </div>
      </div>
    </div>

    <div class="canvas-wrapper">
      <div class="canvas-scroll-area">
        <div
          class="canvas-inner"
          :style="{ width: canvasWidth + 'px', height: canvasHeight + 'px' }"
        >
          <div class="stage-element">
            <div class="stage-box">🎤 SÂN KHẤU</div>
            <div class="red-carpet"></div>
          </div>
          <DraggableTable
            v-for="table in tables"
            :key="table.id"
            :table="table"
            :isViewer="isViewer && !loading"
            @update-position="(id, x, y) => $emit('update-table-position', id, x, y)"
          />
        </div>
      </div>
    </div>

    <div v-if="selectedTable && isSidebarOpen" class="selected-table-panel slide-in-right">
      <button @click="selectedTable = null" class="btn-close-panel"><X size="16" /></button>
      <div class="panel-header">
        <div class="flex-col w-full">
          <div class="flex items-center gap-2">
            <input
              v-if="!isViewer && !loading"
              type="text"
              v-model="tableEditName"
              @blur="$emit('save-table-name')"
              @keyup.enter="$emit('save-table-name')"
              class="table-name-input"
            />
            <h3 v-else class="text-lg font-bold">{{ selectedTable.name }}</h3>
          </div>
          <span class="text-xs text-muted mt-1 block"
            >Sức chứa: {{ selectedTable.capacity }} khách</span
          >
        </div>
      </div>
      <h4 class="text-xs font-bold uppercase text-muted mb-3 mt-4">
        Khách mời ({{ selectedTableGuests.length }}/{{ selectedTable.capacity }})
      </h4>
      <div class="panel-guest-list">
        <div v-for="g in selectedTableGuests" :key="g.id" class="panel-guest-item group">
          <div class="flex items-center gap-2">
            <span class="text-sm font-bold">{{ g.fullName }}</span>
          </div>
          <button
            v-if="!isViewer && !loading"
            @click="$emit('remove-guest-from-table', g)"
            class="btn-remove-guest"
          >
            <X size="14" />
          </button>
        </div>
        <p
          v-if="selectedTableGuests.length === 0"
          class="text-xs text-muted italic text-center mt-4"
        >
          Bàn trống
        </p>
      </div>
    </div>
  </div>
</template>

<style scoped src="../styles/GuestView.css"></style>
