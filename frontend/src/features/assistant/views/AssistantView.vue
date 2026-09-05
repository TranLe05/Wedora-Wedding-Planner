<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useWeddingStore } from '@/stores/weddingStore'
import { useAuthStore } from '@/stores/authStore'
import { assistantApi } from '@/features/assistant/api/assistantApi'
import { getApiError } from '@/utils/apiError'
import { BotMessageSquare } from 'lucide-vue-next'
import BaseAlert from '@/components/ui/BaseAlert.vue'

import AssistantMessageList from '../components/AssistantMessageList.vue'
import AssistantChatInput from '../components/AssistantChatInput.vue'

const route = useRoute()
const router = useRouter()
const weddingStore = useWeddingStore()
const authStore = useAuthStore()

const messages = ref([])
const newMessage = ref('')
const isLoading = ref(true)
const isTyping = ref(false)
const errorMessage = ref('')

const messageListRef = ref(null)

const userAvatar = computed(() => authStore.currentUser?.avatarUrl)

const fetchHistory = async () => {
  const weddingId = route.params.id
  if (!weddingId) return

  isLoading.value = true
  errorMessage.value = ''

  try {
    if (!weddingStore.selectedWedding) {
      const wedding = await weddingStore.fetchWedding(weddingId)
      weddingStore.setActiveWedding(wedding, wedding.myRole)
    }

    if (weddingStore.isViewer) {
      alert('Bạn không có quyền truy cập tính năng Trợ lý AI.')
      router.replace(`/weddings/${weddingId}/dashboard`)
      return
    }

    const response = await assistantApi.getHistory(weddingId)
    messages.value = response.data || []
    messageListRef.value?.scrollToBottom()
  } catch (error) {
    errorMessage.value = getApiError(error).message
    if (error.response?.status === 403 || error.response?.status === 404) {
      router.push('/welcome')
    }
  } finally {
    isLoading.value = false
  }
}

onMounted(fetchHistory)

const sendMessage = async () => {
  const text = newMessage.value.trim()
  if (!text || isTyping.value) return

  const weddingId = weddingStore.selectedWedding?.id

  messages.value.push({
    id: Date.now(),
    role: 'user',
    content: text,
    createdAt: new Date().toISOString(),
  })

  newMessage.value = ''
  isTyping.value = true
  messageListRef.value?.scrollToBottom()

  try {
    const response = await assistantApi.chat(weddingId, text)
    messages.value.push({
      id: Date.now() + 1,
      role: 'assistant',
      content: response.data.reply,
      createdAt: new Date().toISOString(),
    })
  } catch (error) {
    errorMessage.value = getApiError(error).message
    messages.value.push({
      id: Date.now() + 1,
      role: 'assistant',
      content: 'Xin lỗi, tôi đang gặp chút trục trặc mạng. Bạn thử lại nhé!',
      isError: true,
    })
  } finally {
    isTyping.value = false
    messageListRef.value?.scrollToBottom()
  }
}
</script>

<template>
  <div class="assistant-page slide-in">
    <div class="header-section">
      <div class="title-wrap">
        <div>
          <h2 class="page-title">Trợ lý Wedora AI 🤖</h2>
          <p class="subtitle">Chuyên gia lên kế hoạch luôn hỗ trợ 24/7</p>
        </div>
      </div>
    </div>

    <BaseAlert v-if="errorMessage" type="error" class="mb-4">{{ errorMessage }}</BaseAlert>

    <div class="chat-card">
      <AssistantMessageList
        ref="messageListRef"
        :messages="messages"
        :is-loading="isLoading"
        :is-typing="isTyping"
        :user-avatar="userAvatar"
      />

      <AssistantChatInput
        v-model:message="newMessage"
        :disabled="isTyping || isLoading"
        @send="sendMessage"
      />
    </div>
  </div>
</template>

<style scoped src="../styles/AssistantView.css"></style>
