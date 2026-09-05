<script setup>
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseAlert from '@/components/ui/BaseAlert.vue'

const form = defineModel('form', { type: Object, required: true })

defineProps({
  errorMessage: { type: String, default: '' },
  successMessage: { type: String, default: '' },
  isSubmitting: { type: Boolean, default: false },
  availableRoles: { type: Array, required: true },
  hasPartner: { type: Boolean, required: true },
})

defineEmits(['submit'])
</script>

<template>
  <div class="invite-box">
    <h3>Gửi lời mời tham gia</h3>
    <BaseAlert v-if="errorMessage" type="error">{{ errorMessage }}</BaseAlert>
    <BaseAlert v-if="successMessage" type="success">{{ successMessage }}</BaseAlert>

    <form @submit.prevent="$emit('submit')" class="invite-form">
      <div class="input-group">
        <BaseInput
          id="inviteEmail"
          type="email"
          label="Email người nhận"
          v-model="form.email"
          placeholder="Nhập email..."
          required
        />
      </div>
      <div class="input-group select-group">
        <label class="select-label">Vai trò</label>
        <select v-model="form.role" class="base-select">
          <option v-for="role in availableRoles" :key="role.value" :value="role.value">
            {{ role.label }}
          </option>
        </select>
      </div>
      <BaseButton type="submit" variant="primary" :loading="isSubmitting" class="btn-send"
        >Gửi lời mời</BaseButton
      >
    </form>

    <p class="limit-note" v-if="hasPartner">
      * Đã đạt giới hạn 1 Partner. Bạn chỉ có thể mời thêm Viewer.
    </p>
  </div>
</template>

<style scoped src="../styles/MemberManagementView.css"></style>
