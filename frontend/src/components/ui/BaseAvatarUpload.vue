<script setup>
import { ref, watch, onBeforeUnmount } from 'vue'

const props = defineProps({
  initialUrl: { type: String, default: '' },
  placeholderIcon: { type: String, default: '📷' },
  placeholderText: { type: String, default: 'Chọn ảnh' },
  error: { type: String, default: '' },
  size: { type: String, default: '100px' },
})

const emit = defineEmits(['file-selected', 'cleared'])

const fileInput = ref(null)
const previewUrl = ref(props.initialUrl)

watch(
  () => props.initialUrl,
  (newUrl) => {
    if (!previewUrl.value || previewUrl.value.startsWith('http')) {
      previewUrl.value = newUrl
    }
  },
)

const openPicker = () => fileInput.value?.click()

const handleFileChange = (event) => {
  const file = event.target.files[0]
  if (!file) return

  if (previewUrl.value && previewUrl.value.startsWith('blob:')) {
    URL.revokeObjectURL(previewUrl.value)
  }

  previewUrl.value = URL.createObjectURL(file)
  emit('file-selected', file)
}

const clearAvatar = () => {
  if (previewUrl.value && previewUrl.value.startsWith('blob:')) {
    URL.revokeObjectURL(previewUrl.value)
  }
  previewUrl.value = ''
  if (fileInput.value) fileInput.value.value = ''
  emit('cleared')
}

onBeforeUnmount(() => {
  if (previewUrl.value && previewUrl.value.startsWith('blob:')) {
    URL.revokeObjectURL(previewUrl.value)
  }
})
</script>

<template>
  <div class="base-avatar-upload">
    <input
      type="file"
      ref="fileInput"
      @change="handleFileChange"
      accept="image/jpeg,image/png,image/jpg,image/gif"
      hidden
    />

    <div class="avatar-wrapper" :style="{ width: size, height: size }">
      <div class="avatar-preview-circle" :class="{ 'has-error': error }" @click="openPicker">
        <img v-if="previewUrl" :src="previewUrl" alt="Avatar" />
        <div v-else class="avatar-placeholder">
          <span>{{ placeholderIcon }}</span>
          <small>{{ placeholderText }}</small>
        </div>
      </div>

      <button
        v-if="previewUrl"
        type="button"
        class="btn-remove-avatar"
        @click.stop="clearAvatar"
        title="Xóa ảnh"
      >
        ✕
      </button>
    </div>

    <p v-if="error" class="error-text">{{ error }}</p>
  </div>
</template>

<style scoped src="../styles/BaseAvatarUpload.css"></style>
