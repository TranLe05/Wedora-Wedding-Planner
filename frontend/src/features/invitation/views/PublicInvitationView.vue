<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRoute } from 'vue-router'
import { invitationApi } from '@/features/invitation/api/invitationApi'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'
import InvitationCard from '../components/InvitationCard.vue'

const route = useRoute()
const isLoading = ref(true)
const error = ref('')
const invitation = reactive({})
const customData = reactive({})

onMounted(async () => {
  try {
    const slug = route.params.slug
    const response = await invitationApi.getPublicInvitation(slug)
    Object.assign(invitation, response.data)
    if (invitation.customData && invitation.customData !== '{}') {
      Object.assign(customData, JSON.parse(invitation.customData))
    }
  } catch (err) {
    error.value = 'Thiệp cưới chưa được xuất bản hoặc đường dẫn không hợp lệ.'
  } finally {
    isLoading.value = false
  }
})
</script>

<template>
  <div v-if="isLoading" class="public-page center-content">
    <BaseSpinner size="lg" color="var(--primary)" />
  </div>

  <div v-else-if="error" class="public-page center-content">
    <div class="error-box">
      <h2>Không tìm thấy thiệp</h2>
      <p>{{ error }}</p>
    </div>
  </div>

  <div v-else class="public-page center-content">
    <div class="zoom-in">
      <InvitationCard :invitation="invitation" :customData="customData" />
    </div>
  </div>
</template>

<style scoped src="../styles/PublicInvitationView.css"></style>
