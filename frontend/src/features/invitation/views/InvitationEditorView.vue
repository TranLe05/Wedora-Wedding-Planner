<script setup>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { invitationApi } from '@/features/invitation/api/invitationApi'
import { Eye, X, Copy } from 'lucide-vue-next'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'
import { useWeddingStore } from '@/stores/weddingStore.js'
import InvitationCard from '../components/InvitationCard.vue'
import { getApiError } from '@/utils/apiError.js'

import InvitationEditorSidebar from '../components/InvitationEditorSidebar.vue'
import InvitationCustomizationPanel from '../components/InvitationCustomizationPanel.vue'
import InvitationPublishModal from '../components/InvitationPublishModal.vue'

const route = useRoute()
const router = useRouter()
const weddingStore = useWeddingStore()
const weddingId = route.params.id

const isViewer = computed(() => {
  const role = weddingStore.selectedWedding?.myRole
  return !role || role === 'VIEWER'
})

const showPublishModal = ref(false)
const showPreviewModal = ref(false)
const isSaving = ref(false)
const isLoading = ref(true)

const invitation = reactive({
  title: '',
  message: '',
  displayDate: '',
  displayTime: '',
  displayLocation: '',
  templateKey: 'TEMPLATE_01',
  customData: '{}',
  status: 'DRAFT',
  version: 0,
  coverImageUrl: '',
})

const customDataObj = reactive({
  color: '#D4537E',
  font: 'elegant',
  musicEnabled: false,
  musicId: 'song1',
})

onMounted(async () => {
  try {
    const wedding = await weddingStore.fetchWedding(weddingId)
    weddingStore.setActiveWedding(wedding, wedding.myRole)

    const response = await invitationApi.getInvitation(weddingId)
    Object.assign(invitation, response.data || {})

    if (invitation.customData && invitation.customData !== '{}') {
      try {
        Object.assign(customDataObj, JSON.parse(invitation.customData))
      } catch (error) {
        console.warn('customData không hợp lệ:', error)
      }
    }

    invitation.title = invitation.title || wedding?.weddingName || ''
    invitation.displayDate = invitation.displayDate || wedding?.weddingDate || ''
    invitation.displayTime = invitation.displayTime || wedding?.weddingTime || ''
    invitation.displayLocation = invitation.displayLocation || wedding?.location || ''
    invitation.coverImageUrl = invitation.coverImageUrl || wedding?.coupleAvatarUrl || ''
  } catch (error) {
    console.error('Lỗi tải thiệp:', error)
    if (error.response?.status === 403 || error.response?.status === 404) {
      router.push('/welcome')
    }
  } finally {
    isLoading.value = false
  }
})

const saveDraft = async () => {
  if (!invitation.title || !invitation.message) {
    alert('Vui lòng nhập đầy đủ Tiêu đề và Lời nhắn!')
    return
  }
  isSaving.value = true
  invitation.customData = JSON.stringify(customDataObj)

  try {
    const response = await invitationApi.updateInvitation(weddingId, invitation)
    Object.assign(invitation, response.data)
  } catch (error) {
    alert('Có lỗi xảy ra khi lưu.')
  } finally {
    isSaving.value = false
  }
}

const publish = async () => {
  await saveDraft()
  try {
    const response = await invitationApi.publishInvitation(weddingId)
    Object.assign(invitation, response.data)
    showPublishModal.value = true
  } catch (error) {
    alert('Không thể xuất bản thiệp lúc này.')
  }
}

const unpublish = async () => {
  if (!confirm('Bạn có chắc muốn thu hồi thiệp? Khách mời sẽ không truy cập được link nữa.')) return
  try {
    const response = await invitationApi.unpublishInvitation(weddingId)
    Object.assign(invitation, response.data)
    alert('Đã thu hồi thiệp!')
  } catch (error) {
    alert('Có lỗi khi thu hồi thiệp.')
  }
}

const getInvitationUrl = (publicSlug) => {
  if (!publicSlug) return ''
  return `${window.location.origin}/invite/${publicSlug}`
}

const copyLink = async () => {
  const invitationUrl = getInvitationUrl(invitation.publicSlug)

  if (!invitationUrl) return

  try {
    await navigator.clipboard.writeText(invitationUrl)
    alert('Đã sao chép link!')
  } catch (error) {
    console.error('Không thể sao chép link thiệp:', error)
    alert('Không thể sao chép link. Vui lòng thử lại.')
  }
}

const handleCoverSelected = async (file) => {
  try {
    const response = await invitationApi.updateCoverImage(weddingId, file)
    Object.assign(invitation, response.data)
  } catch (error) {
    alert(getApiError(error).message)
  }
}

const handleCoverCleared = async () => {
  try {
    const response = await invitationApi.deleteCoverImage(weddingId)
    Object.assign(invitation, response.data)
  } catch (error) {
    alert(getApiError(error).message)
  }
}
</script>

<template>
  <div class="invitation-page slide-in">
    <div v-if="isLoading" class="loading-state text-center" style="padding: 40px">
      <BaseSpinner size="md" color="var(--primary)" style="margin-bottom: 12px" />
      <p>Đang tải...</p>
    </div>

    <div v-else class="editor-layout">
      <InvitationEditorSidebar
        v-if="!isViewer && !isLoading"
        v-model:templateKey="invitation.templateKey"
      />

      <div class="editor-main">
        <div class="bg-pixel-pattern"></div>
        <div class="toolbar">
          <span v-if="invitation.status === 'PUBLISHED'" class="status-badge success"
            >● Đang phát hành</span
          >
          <span v-else class="status-badge draft">● Bản nháp</span>

          <div style="display: flex; gap: 12px">
            <button v-if="invitation.publicSlug" class="btn-preview" @click="copyLink">
              <Copy size="16" /> Copy link
            </button>
            <button
              v-if="!isViewer && !isLoading"
              class="btn-preview"
              @click="showPreviewModal = true"
            >
              <Eye size="16" /> Xem trước
            </button>
          </div>
        </div>

        <div class="canvas-area">
          <InvitationCard :invitation="invitation" :customData="customDataObj" />
        </div>

        <div v-if="!isViewer && !isLoading" class="bottom-actions">
          <button @click="saveDraft" :disabled="isSaving" class="btn-draft">
            {{ isSaving ? 'Đang lưu...' : 'Lưu bản nháp' }}
          </button>
          <div class="action-right">
            <button
              v-if="invitation.status === 'PUBLISHED'"
              @click="unpublish"
              class="btn-unpublish"
            >
              Thu hồi thiệp
            </button>
            <BaseButton @click="publish" variant="primary" size="lg" class="btn-publish">
              {{
                invitation.status === 'PUBLISHED' ? '🔄 Cập nhật thiệp' : '🎉 Xuất bản thiệp cưới'
              }}
            </BaseButton>
          </div>
        </div>
      </div>

      <InvitationCustomizationPanel
        v-if="!isViewer && !isLoading"
        v-model:invitation="invitation"
        v-model:customData="customDataObj"
        @cover-selected="handleCoverSelected"
        @cover-cleared="handleCoverCleared"
      />
    </div>

    <InvitationPublishModal
      :show="showPublishModal"
      :public-slug="invitation.publicSlug"
      :public-url="getInvitationUrl(invitation.publicSlug)"
      @close="showPublishModal = false"
      @copy="copyLink"
    />

    <Teleport to="body">
      <div v-if="showPreviewModal" class="modal-overlay" @click.self="showPreviewModal = false">
        <div class="preview-modal zoom-in">
          <button @click="showPreviewModal = false" class="btn-close-preview">
            <X size="24" />
          </button>
          <InvitationCard :invitation="invitation" :customData="customDataObj" />
        </div>
      </div>
    </Teleport>
  </div>
</template>

<style scoped src="../styles/InvitationEditorView.css"></style>
