<script setup>
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseButton from '@/components/ui/BaseButton.vue'

const form = defineModel('form', { type: Object, required: true })

defineProps({
  show: { type: Boolean, required: true },
  isEditing: { type: Boolean, required: true },
  isSubmitting: { type: Boolean, default: false },
  categoryMeta: { type: Object, required: true },
  statuses: { type: Object, required: true },
})

defineEmits(['close', 'submit', 'delete'])
</script>

<template>
  <Teleport to="body">
    <div v-if="show" class="modal-overlay" @click.self="$emit('close')">
      <div class="custom-modal zoom-in">
        <div class="modal-header">
          <h3>{{ isEditing ? 'Sửa khoản chi' : 'Thêm khoản chi mới' }}</h3>
          <button class="btn-close" @click="$emit('close')">✕</button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="$emit('submit')" class="modal-form">
            <BaseInput id="itemName" label="Tên khoản chi *" v-model="form.itemName" required />
            <div class="form-group">
              <label>Danh mục</label>
              <select v-model="form.category" class="base-select">
                <option v-for="(meta, key) in categoryMeta" :key="key" :value="key">
                  {{ meta.icon }} {{ meta.label }}
                </option>
              </select>
            </div>
            <div class="form-grid-2">
              <BaseInput
                id="estCost"
                type="number"
                label="Dự kiến (VNĐ) *"
                v-model="form.estimatedCost"
                required
              />
              <BaseInput
                id="actCost"
                type="number"
                label="Thực tế đã chi (VNĐ)"
                v-model="form.actualCost"
              />
            </div>
            <div class="form-grid-2">
              <div class="form-group">
                <label>Trạng thái thanh toán</label>
                <select v-model="form.paymentStatus" class="base-select">
                  <option v-for="(label, key) in statuses" :key="key" :value="key">
                    {{ label }}
                  </option>
                </select>
              </div>
              <BaseInput
                v-if="form.paymentStatus === 'PAID'"
                id="paidAt"
                type="date"
                label="Ngày thanh toán *"
                v-model="form.paidAt"
                required
              />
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

<style scoped src="../styles/BudgetView.css"></style>
