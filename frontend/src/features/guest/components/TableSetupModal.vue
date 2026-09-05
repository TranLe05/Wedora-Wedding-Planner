<script setup>
import { X } from 'lucide-vue-next'
import BaseButton from '@/components/ui/BaseButton.vue'

const count = defineModel('count', { type: Number, required: true })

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
          <h3>Thiết lập số lượng bàn 🍽️</h3>
          <button class="btn-close" @click="$emit('close')"><X size="20" /></button>
        </div>
        <div class="modal-body text-center">
          <p class="text-sm text-muted mb-4">
            Nhập tổng số bàn thực tế. Hệ thống sẽ thêm hoặc xóa bớt bàn để đồng bộ.
          </p>
          <div class="count-control-wrap">
            <button type="button" @click="count = Math.max(1, count - 1)" class="count-btn">
              -
            </button>
            <input type="number" v-model.number="count" min="1" max="150" class="count-input" />
            <button type="button" @click="count++" class="count-btn">+</button>
          </div>
          <div class="modal-footer" style="justify-content: center">
            <BaseButton type="button" variant="outline" @click="$emit('close')">Hủy</BaseButton>
            <BaseButton
              type="button"
              variant="primary"
              @click="$emit('submit')"
              :loading="isSubmitting"
              >Đồng bộ {{ count }} bàn</BaseButton
            >
          </div>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped src="../styles/GuestView.css"></style>
