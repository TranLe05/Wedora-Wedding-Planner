<script setup>
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseButton from '@/components/ui/BaseButton.vue'

const total = defineModel('total', { type: Number, required: true })

defineProps({
  show: { type: Boolean, required: true },
  isSubmitting: { type: Boolean, default: false },
})

defineEmits(['close', 'submit'])
</script>

<template>
  <Teleport to="body">
    <div v-if="show" class="modal-overlay" @click.self="$emit('close')">
      <div class="custom-modal zoom-in" style="max-width: 400px">
        <div class="modal-header">
          <h3>Cập nhật Tổng Ngân Sách</h3>
          <button class="btn-close" @click="$emit('close')">✕</button>
        </div>
        <div class="modal-body">
          <BaseInput id="totalBudget" type="number" label="Tổng ngân sách (VNĐ)" v-model="total" />
          <div class="modal-footer">
            <BaseButton variant="outline" @click="$emit('close')">Hủy</BaseButton>
            <BaseButton variant="primary" @click="$emit('submit')" :loading="isSubmitting"
              >Lưu thay đổi
            </BaseButton>
          </div>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped src="../styles/BudgetView.css"></style>
