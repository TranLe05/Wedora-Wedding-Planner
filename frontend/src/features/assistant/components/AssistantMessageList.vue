<script setup>
import { ref, nextTick } from 'vue'
import { Sparkles } from 'lucide-vue-next'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'

defineProps({
  messages: { type: Array, required: true },
  isLoading: { type: Boolean, default: false },
  isTyping: { type: Boolean, default: false },
  userAvatar: { type: String, default: '' },
})

const chatContainer = ref(null)

const formatMarkdown = (text) => {
  if (!text) return ''
  let html = text.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
  html = html.replace(/\n/g, '<br/>')
  return html
}

const scrollToBottom = async () => {
  await nextTick()
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight
  }
}

defineExpose({ scrollToBottom })
</script>

<template>
  <div class="chat-messages" ref="chatContainer">
    <div v-if="isLoading" class="flex-center h-full text-muted">
      <BaseSpinner size="md" color="var(--primary)" />
    </div>

    <template v-else>
      <div v-if="messages.length === 0" class="empty-chat">
        <Sparkles size="48" class="text-primary mb-4" />
        <h3>Bắt đầu cuộc trò chuyện</h3>
        <p>Hỏi về kế hoạch, checklist, gợi ý nhà hàng và mọi thứ!</p>
      </div>

      <div
        v-for="msg in messages"
        :key="msg.id"
        class="message-row"
        :class="msg.role === 'user' ? 'row-user' : 'row-ai'"
      >
        <div v-if="msg.role === 'assistant'" class="avatar ai-avatar">
          <img src="/src/assets/images/logo/ring-1.png" alt="Wedora" />
        </div>

        <div
          class="message-bubble"
          :class="[
            msg.role === 'user' ? 'bubble-user' : 'bubble-ai',
            { 'bubble-error': msg.isError },
          ]"
        >
          <div class="message-content" v-html="formatMarkdown(msg.content)"></div>
        </div>

        <div v-if="msg.role === 'user'" class="avatar user-avatar">
          <img v-if="userAvatar" :src="userAvatar" alt="User" />
          <div v-else class="avatar-placeholder">U</div>
        </div>
      </div>

      <div v-if="isTyping" class="message-row row-ai">
        <div class="avatar ai-avatar">
          <img src="/src/assets/images/logo/ring-1.png" alt="Wedora" />
        </div>
        <div class="message-bubble bubble-ai typing-indicator">
          <span></span><span></span><span></span>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped src="../styles/AssistantView.css"></style>
