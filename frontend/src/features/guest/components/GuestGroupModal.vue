<script setup>
import { ref } from 'vue'
import { X } from 'lucide-vue-next'
import { guestApi } from '@/features/guest/api/guestApi'
import { getApiError } from '@/utils/apiError'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseAlert from '@/components/ui/BaseAlert.vue'

const props = defineProps({
  show: { type: Boolean, required: true },
  groups: { type: Array, default: () => [] },
  isSubmitting: { type: Boolean, default: false },
  weddingId: { type: [String, Number], required: true },
})

const emit = defineEmits(['close', 'created'])
const name = ref('')
const description = ref('')
const errorMessage = ref('')
const submitting = ref(false)

const reset = () => {
  name.value = ''
  description.value = ''
  errorMessage.value = ''
}

const close = () => {
  reset()
  emit('close')
}

const createGroup = async () => {
  if (!name.value.trim() || submitting.value) return
  submitting.value = true
  errorMessage.value = ''
  try {
    await guestApi.createGroup(props.weddingId, {
      name: name.value.trim(),
      description: description.value.trim() || null,
    })
  } catch (e) {
    errorMessage.value = getApiError(e).message
    submitting.value = false
    return
  }
  submitting.value = false
  reset()
  emit('created')
}
</script>

<template>
  <Teleport to="body">
    <div v-if="show" class="modal-overlay" @click.self="close">
      <div class="custom-modal zoom-in group-modal">
        <div class="modal-header">
          <div>
            <h3>Quản lý nhóm khách mời</h3>
            <p class="group-modal-subtitle">Tạo nhóm trước, sau đó chọn nhóm khi thêm khách.</p>
          </div>
          <button class="btn-close" @click="close"><X size="20" /></button>
        </div>

        <div class="modal-body">
          <BaseAlert v-if="errorMessage" type="error">{{ errorMessage }}</BaseAlert>

          <div class="group-list">
            <div v-if="groups.length === 0" class="group-empty">Chưa có nhóm nào.</div>
            <div v-for="group in groups" :key="group.id" class="group-row">
              <span class="group-row-icon">👥</span>
              <div>
                <strong>{{ group.name }}</strong>
                <p class="group-description">
                  {{ group.description || '' }}
                </p>
              </div>
            </div>
          </div>

          <form class="group-create-form" @submit.prevent="createGroup">
            <h4>Tạo nhóm mới</h4>
            <BaseInput
              id="groupName"
              label="Tên nhóm *"
              v-model="name"
              placeholder="Ví dụ: Bạn đại học"
              required
            />
            <div class="form-group">
              <label>Mô tả</label>
              <textarea
                v-model="description"
                class="base-textarea"
                rows="2"
                placeholder="Ví dụ: Bạn thân thời đại học"
              ></textarea>
            </div>
            <div class="modal-footer">
              <div style="flex-grow: 1"></div>
              <BaseButton type="button" variant="outline" @click="close" :disabled="submitting"
                >Hủy</BaseButton
              >
              <BaseButton type="submit" variant="primary" :loading="submitting"
                >+ Tạo nhóm</BaseButton
              >
            </div>
          </form>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped src="../styles/GuestView.css"></style>
