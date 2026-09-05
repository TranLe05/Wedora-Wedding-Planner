<script setup>
import { Send } from 'lucide-vue-next'

const message = defineModel('message', { type: String, required: true })

defineProps({
  disabled: { type: Boolean, default: false },
})

defineEmits(['send'])
</script>

<template>
  <div class="chat-input-area">
    <input
      v-model="message"
      type="text"
      placeholder="Nhập câu hỏi (VD: Ngân sách tiệc cưới hiện tại thế nào?)..."
      @keyup.enter="$emit('send')"
      :disabled="disabled"
    />
    <button class="btn-send" @click="$emit('send')" :disabled="!message.trim() || disabled">
      <Send size="18" />
    </button>
  </div>
</template>

<style scoped src="../styles/AssistantView.css"></style>
