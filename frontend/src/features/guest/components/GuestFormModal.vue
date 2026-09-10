<script setup>
import { X } from 'lucide-vue-next'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseButton from '@/components/ui/BaseButton.vue'

const form = defineModel('form', { type: Object, required: true })

defineProps({
  show: { type: Boolean, required: true },
  isEditing: { type: Boolean, required: true },
  isSubmitting: { type: Boolean, default: false },
  tables: { type: Array, required: true },
  groups: { type: Array, default: () => [] },
})

defineEmits(['close', 'submit', 'delete'])
</script>

<template>
  <Teleport to="body">
    <div v-if="show" class="modal-overlay" @click.self="$emit('close')">
      <div class="custom-modal zoom-in">
        <div class="modal-header">
          <h3>{{ isEditing ? 'Sửa thông tin khách' : 'Thêm khách mời' }}</h3>
          <button class="btn-close" @click="$emit('close')"><X size="20" /></button>
        </div>
        <div class="modal-body">
          <form @submit.prevent="$emit('submit')" class="modal-form">
            <BaseInput id="fullName" label="Họ và tên *" v-model="form.fullName" required />
            <div class="form-grid-2">
              <BaseInput id="phone" label="Số điện thoại" v-model="form.phone" />
              <div class="form-group flex items-center" style="margin-top: 26px">
                <label class="custom-checkbox-wrap">
                  <input type="checkbox" v-model="form.isInvitationSent" />
                  <span class="checkmark"></span> Đã gửi thiệp mời
                </label>
              </div>
            </div>
            <div class="form-group">
              <label>Bên (Phía) *</label>
              <div class="side-selector">
                <button
                  type="button"
                  :class="{ active: form.side === 'BRIDE' }"
                  @click="form.side = 'BRIDE'"
                >
                  Nhà gái 👰
                </button>
                <button
                  type="button"
                  :class="{ active: form.side === 'COMMON' }"
                  @click="form.side = 'COMMON'"
                >
                  Chung 🤝
                </button>
                <button
                  type="button"
                  :class="{ active: form.side === 'GROOM' }"
                  @click="form.side = 'GROOM'"
                >
                  Nhà trai 🤵
                </button>
              </div>
            </div>
            <div class="form-grid-2">
              <div class="form-group">
                <label>Nhóm khách mời</label>
                <select v-model="form.groupId" class="base-select">
                  <option :value="null">Chưa chọn nhóm</option>
                  <option v-for="group in groups" :key="group.id" :value="group.id">
                    {{ group.name }}
                  </option>
                </select>
              </div>
              <div class="form-group">
                <label>Bàn ngồi</label>
                <select v-model="form.tableId" class="base-select">
                  <option :value="null">Chưa xếp bàn</option>
                  <option v-for="t in tables" :key="t.id" :value="t.id">{{ t.name }}</option>
                </select>
              </div>
            </div>
            <div class="form-group">
              <label>Ghi chú</label>
              <textarea
                v-model="form.note"
                class="base-textarea"
                rows="2"
                placeholder="Ví dụ: Ăn chay..."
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
              <BaseButton type="submit" variant="primary" :loading="isSubmitting"
                >Lưu khách mời</BaseButton
              >
            </div>
          </form>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped src="../styles/GuestView.css"></style>
