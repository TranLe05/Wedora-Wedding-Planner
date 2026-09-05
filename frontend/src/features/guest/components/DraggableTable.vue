<script setup>
import { ref, watch } from 'vue'

const props = defineProps({
  table: { type: Object, required: true },
  isViewer: { type: Boolean, default: false },
})
const emit = defineEmits(['update-position'])

const x = ref(props.table.positionX || 0)
const y = ref(props.table.positionY || 0)
const isDragging = ref(false)

watch(
  () => props.table.positionX,
  (v) => {
    if (v != null) x.value = v
  },
)

watch(
  () => props.table.positionY,
  (v) => {
    if (v != null) y.value = v
  },
)

let startX = 0,
  startY = 0,
  initialX = 0,
  initialY = 0

const startDrag = (clientX, clientY) => {
  if (props.isViewer) return
  isDragging.value = true
  startX = clientX
  startY = clientY
  initialX = x.value
  initialY = y.value

  document.addEventListener('mousemove', onMouseMove)
  document.addEventListener('mouseup', onMouseUp)
  document.addEventListener('touchmove', onTouchMove, { passive: false })
  document.addEventListener('touchend', onMouseUp)
}

const onMouseDown = (e) => startDrag(e.clientX, e.clientY)
const onTouchStart = (e) => startDrag(e.touches[0].clientX, e.touches[0].clientY)

const move = (clientX, clientY) => {
  if (!isDragging.value) return
  const dx = clientX - startX
  const dy = clientY - startY
  x.value = Math.max(0, initialX + dx)
  y.value = Math.max(0, initialY + dy)
}

const onMouseMove = (e) => move(e.clientX, e.clientY)
const onTouchMove = (e) => move(e.touches[0].clientX, e.touches[0].clientY)

const onMouseUp = () => {
  if (isDragging.value) {
    isDragging.value = false
    emit('update-position', props.table.id, x.value, y.value)
  }
  document.removeEventListener('mousemove', onMouseMove)
  document.removeEventListener('mouseup', onMouseUp)
  document.removeEventListener('touchmove', onTouchMove)
  document.removeEventListener('touchend', onMouseUp)
}
</script>

<template>
  <div
    class="draggable-table"
    :class="{ 'is-dragging': isDragging, 'viewer-mode': isViewer }"
    :style="{ transform: `translate(${x}px, ${y}px)` }"
    @mousedown.stop="onMouseDown"
    @touchstart.prevent.stop="onTouchStart"
  >
    <div class="table-circle" :title="table.name">
      <span>{{ table.name }}</span>
    </div>
  </div>
</template>

<style scoped>
.draggable-table {
  position: absolute;
  top: 0;
  left: 0;
  cursor: grab;
  z-index: 20;
  user-select: none;
  touch-action: none;
}
.draggable-table.is-dragging {
  cursor: grabbing;
  z-index: 30;
}
.draggable-table.viewer-mode {
  cursor: default;
}
.table-circle {
  width: 76px;
  height: 76px;
  background: white;
  border-radius: 50%;
  border: 3px solid var(--primary);
  display: flex;
  align-items: center;
  justify-content: center;
  box-shadow: var(--shadow-sm);
  font-weight: 700;
  color: var(--brand-plum-soft);
  font-size: 13px;
  text-align: center;
  overflow: hidden;
  padding: 4px;
  word-break: break-word;
  transition: transform 0.1s;
}
.is-dragging .table-circle {
  transform: scale(1.08);
  box-shadow: var(--shadow-card);
  border-color: var(--brand-rose-dark);
}
</style>
