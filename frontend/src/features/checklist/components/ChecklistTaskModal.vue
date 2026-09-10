<script setup>
import BaseAlert from '@/components/ui/BaseAlert.vue'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseButton from '@/components/ui/BaseButton.vue'

const form = defineModel('form', { type: Object, required: true })

defineProps({
  show: { type: Boolean, required: true },
  isEditing: { type: Boolean, required: true },
  errorMessage: { type: String, default: '' },
  isSubmitting: { type: Boolean, default: false },
  categories: { type: Object, required: true },
  priorities: { type: Object, required: true },
  statuses: { type: Object, required: true },
  members: { type: Array, default: () => [] },
})

defineEmits(['close', 'submit', 'delete'])
</script>

<template>
  <Teleport to="body">
    <div v-if="show" class="modal-overlay" @click.self="$emit('close')">
      <div class="task-modal zoom-in">
        <div class="modal-header">
          <h3>{{ isEditing ? 'Sửa công việc' : 'Thêm công việc mới' }}</h3>
          <button class="btn-close" @click="$emit('close')">✖</button>
        </div>

        <div class="modal-body">
          <BaseAlert v-if="errorMessage" type="error">{{ errorMessage }}</BaseAlert>
          <form @submit.prevent="$emit('submit')" class="modal-form">
            <BaseInput id="taskTitle" label="Tên công việc *" v-model="form.title" required />
            <div class="form-grid-2">
              <div class="form-group">
                <label>Danh mục</label>
                <select v-model="form.category" class="base-select" required>
                  <option v-for="(meta, key) in categories" :key="key" :value="key">
                    {{ meta.icon }} {{ meta.label }}
                  </option>
                </select>
              </div>

              <div class="form-group">
                <label>Ưu tiên</label>
                <select v-model="form.priority" class="base-select">
                  <option v-for="(label, val) in priorities" :key="val" :value="val">
                    {{ label }}
                  </option>
                </select>
              </div>
            </div>

            <div class="form-grid-2">
              <BaseInput id="taskDeadline" type="date" label="Hạn chót" v-model="form.deadline" />
              <div class="form-group" v-if="isEditing">
                <label>Trạng thái</label>
                <select v-model="form.status" class="base-select">
                  <option v-for="(label, val) in statuses" :key="val" :value="val">
                    {{ label }}
                  </option>
                </select>
              </div>
            </div>

            <div class="form-group">
              <label>Giao cho thành viên</label>
              <select v-model="form.assignedMemberId" class="base-select">
                <option :value="null">Chưa phân công</option>
                <option v-for="member in members" :key="member.id" :value="member.id">
                  {{ member.fullName }} · {{ member.role }}
                </option>
              </select>
              <p class="form-hint">Chỉ các thành viên thuộc kế hoạch cưới này mới xuất hiện.</p>
            </div>

            <div class="form-group">
              <label>Ghi chú</label>
              <textarea
                v-model="form.note"
                class="base-textarea"
                rows="3"
                placeholder="Nhập ghi chú..."
              ></textarea>
            </div>

            <div class="modal-footer">
              <BaseButton
                v-if="isEditing"
                type="button"
                variant="danger"
                @click="$emit('delete')"
                :disabled="isSubmitting"
                >Xóa</BaseButton
              >
              <div style="flex-grow: 1"></div>
              <BaseButton
                type="button"
                variant="outline"
                @click="$emit('close')"
                :disabled="isSubmitting"
                >Hủy</BaseButton
              >
              <BaseButton type="submit" variant="primary" :loading="isSubmitting">Lưu</BaseButton>
            </div>
          </form>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped src="../styles/ChecklistView.css"></style>
