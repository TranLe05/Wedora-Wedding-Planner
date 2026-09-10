<script setup>
import { formatDate } from '@/utils/formatters'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseProgressBar from '@/components/ui/BaseProgressBar.vue'
import BasePagination from '@/components/ui/BasePagination.vue'

defineProps({
  cat: { type: Object, required: true },
  isViewer: { type: Boolean, default: false },
  loading: { type: Boolean, default: false },
  statuses: { type: Object, required: true },
  priorities: { type: Object, required: true },
  currentPage: { type: Number, required: true },
})

defineEmits(['status-change', 'edit', 'update:page'])

const getPriorityVariant = (priority) =>
  priority === 'HIGH' ? 'danger' : priority === 'MEDIUM' ? 'warning' : 'secondary'

const getStatusColor = (status) => {
  if (status === 'DONE') return 'var(--brand-mint)'
  if (status === 'IN_PROGRESS') return 'var(--primary)'
  if (status === 'CANCELED') return 'var(--muted-foreground)'
  return 'var(--foreground)'
}
</script>

<template>
  <div class="category-card">
    <div class="cat-header">
      <div class="cat-title-wrap">
        <span class="cat-icon">{{ cat.icon }}</span>
        <span class="cat-name">{{ cat.label }}</span>
      </div>
      <span class="cat-stats">{{ cat.completed }}/{{ cat.total }} xong</span>
    </div>
    <BaseProgressBar :percentage="cat.percent" color="primary" />

    <div class="task-list">
      <div v-for="task in cat.tasks" :key="task.id" class="task-item group">
        <div class="task-info">
          <select
            v-if="!isViewer && !loading"
            class="status-select"
            :style="{
              color: getStatusColor(task.status),
              borderColor: getStatusColor(task.status),
            }"
            :value="task.status"
            @change="$emit('status-change', task, $event)"
          >
            <option v-for="(label, val) in statuses" :key="val" :value="val">{{ label }}</option>
          </select>
          <div
            v-else
            class="status-select"
            :style="{
              color: getStatusColor(task.status),
              borderColor: getStatusColor(task.status),
              cursor: 'default',
            }"
          >
            {{ statuses[task.status] }}
          </div>

          <div class="task-meta">
            <span
              class="task-title"
              :class="{
                'is-done': task.status === 'DONE',
                'is-canceled': task.status === 'CANCELED',
              }"
            >
              {{ task.title }}
            </span>
            <div class="task-tags">
              <BaseBadge :variant="getPriorityVariant(task.priority)">{{
                priorities[task.priority]
              }}</BaseBadge>
              <span v-if="task.deadline" class="task-date">⏳ {{ formatDate(task.deadline) }}</span>
              <span v-if="task.assignedMemberName" class="task-assignee">👤 {{ task.assignedMemberName }}</span>
            </div>
          </div>
        </div>
        <button
          v-if="!isViewer && !loading"
          class="btn-edit-task"
          @click="$emit('edit', task)"
          title="Sửa"
        >
          ✏️
        </button>
      </div>
    </div>
    <BasePagination
      :currentPage="currentPage"
      :totalPages="cat.totalPages"
      @update:currentPage="$emit('update:page', $event)"
    />
  </div>
</template>

<style scoped src="../styles/ChecklistView.css"></style>
