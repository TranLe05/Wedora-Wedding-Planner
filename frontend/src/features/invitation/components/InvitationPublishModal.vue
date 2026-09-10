<script setup>
import { computed } from 'vue'
import { X, Copy } from 'lucide-vue-next'

const props = defineProps({
  show: { type: Boolean, required: true },
  publicSlug: { type: String, default: '' },
  publicUrl: { type: String, default: '' },
})

const invitationUrl = computed(() => {
  if (props.publicUrl) return props.publicUrl
  if (!props.publicSlug) return ''
  return `${window.location.origin}/invite/${props.publicSlug}`
})

defineEmits(['close', 'copy'])
</script>

<template>
  <Teleport to="body">
    <div v-if="show" class="modal-overlay" @click.self="$emit('close')">
      <div class="custom-modal zoom-in text-center p-8">
        <button @click="$emit('close')" class="btn-close"><X size="20" /></button>
        <div class="emoji-circle pixel-art">🎉</div>
        <h2 class="modal-title mb-2">Thiệp cưới đã sẵn sàng!</h2>
        <p class="text-muted mb-6">Giờ bạn có thể chia sẻ thiệp mời với mọi người rồi!</p>

        <div class="link-box">
          <span class="link-text">{{ invitationUrl }}</span>
          <button @click="$emit('copy')" class="btn-copy"><Copy size="14" /> Sao chép</button>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped src="../styles/InvitationEditorView.css"></style>
