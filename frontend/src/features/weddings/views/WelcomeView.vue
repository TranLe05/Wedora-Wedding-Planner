<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useWeddingStore } from '@/stores/weddingStore'
import { formatDate } from '@/utils/formatters'
import { membershipApi } from '@/features/membership/api/membershipApi'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'

const router = useRouter()
const weddingStore = useWeddingStore()

const isRedirecting = ref(true)
const invitations = ref([])
const isProcessing = ref(false)

const hasData = computed(() => invitations.value.length > 0 || weddingStore.weddings.length > 0)

onMounted(async () => {
  try {
    await weddingStore.fetchWeddings()
    const response = await membershipApi.getMyInvitations()
    invitations.value = response.data || []
    isRedirecting.value = false
  } catch (error) {
    console.error('Lỗi khi khởi tạo Gateway:', error)
    isRedirecting.value = false
  }
})

const handleAccept = async (inviteId) => {
  isProcessing.value = true
  try {
    await membershipApi.accept(inviteId)
    await weddingStore.fetchWeddings()
    const response = await membershipApi.getMyInvitations()
    invitations.value = response.data || []
  } catch (error) {
    console.error('Lỗi khi chấp nhận:', error)
  } finally {
    isProcessing.value = false
  }
}

const handleDecline = async (inviteId) => {
  if (!confirm('Bạn có chắc muốn từ chối lời mời này?')) return
  isProcessing.value = true
  try {
    await membershipApi.reject(inviteId)
    invitations.value = invitations.value.filter((inv) => inv.id !== inviteId)
  } catch (error) {
    console.error('Lỗi khi từ chối:', error)
  } finally {
    isProcessing.value = false
  }
}

const startCreateFlow = () => {
  router.push('/weddings/create')
}

const goToDashboard = (wedding) => {
  weddingStore.setActiveWedding(wedding, wedding.myRole || 'OWNER')
  router.push(`/weddings/${wedding.id}/dashboard`)
}
</script>

<template>
  <div v-if="isRedirecting" class="loading-screen">
    <BaseSpinner size="lg" color="var(--primary)" style="margin-bottom: 12px" />
    <p>Đang tải...</p>
  </div>

  <main v-else class="welcome-page">
    <div class="main-content">
      <div class="hub-container fade-in">
        <div v-if="hasData" class="dashboard-hub">
          <h1>Chào mừng bạn quay lại! 💗</h1>
          <p class="subtitle">Hãy chọn một kế hoạch để tiếp tục nhé.</p>

          <div v-if="invitations.length > 0" class="section-block">
            <h3 class="section-title">💌 Lời mời đang chờ ({{ invitations.length }})</h3>
            <div class="invitations-list">
              <div v-for="inv in invitations" :key="inv.id" class="invite-card">
                <div class="card-body">
                  <div class="illust-box">🎨</div>
                  <div class="info">
                    <h2>{{ inv.weddingName }}</h2>
                    <BaseBadge variant="secondary">Vai trò được mời: {{ inv.role }}</BaseBadge>
                    <small>Gửi lúc: {{ formatDate(inv.createdAt) }}</small>
                  </div>
                </div>
                <div class="card-footer">
                  <button
                    class="btn-outline"
                    :disabled="isProcessing"
                    @click="handleDecline(inv.id)"
                  >
                    Từ chối
                  </button>
                  <button class="btn-fill" :disabled="isProcessing" @click="handleAccept(inv.id)">
                    <span v-if="isProcessing" class="spinner-small"></span> Chấp nhận
                  </button>
                </div>
              </div>
            </div>
          </div>

          <div v-if="weddingStore.weddings.length > 0" class="section-block">
            <h3 class="section-title">💍 Kế hoạch của bạn ({{ weddingStore.weddings.length }})</h3>
            <div class="plans-list">
              <div
                v-for="wedding in weddingStore.weddings"
                :key="wedding.id"
                class="plan-card"
                @click="goToDashboard(wedding)"
              >
                <div class="card-body">
                  <div class="illust-box bg-pink">💒</div>
                  <div class="info">
                    <h2>{{ wedding.weddingName }}</h2>
                    <span class="role-badge">Vai trò: {{ wedding.myRole || 'OWNER' }}</span>
                    <p v-if="wedding.weddingDate">
                      📅 Ngày cưới: {{ formatDate(wedding.weddingDate) }}
                    </p>
                  </div>
                </div>
                <div class="card-footer">
                  <span class="go-text">Xem chi tiết →</span>
                </div>
              </div>
            </div>
          </div>

          <div class="create-own-wrap mt-8">
            <button class="btn-outline-primary w-100" @click="startCreateFlow">
              🌸 Tạo thêm kế hoạch mới
            </button>
          </div>
        </div>

        <div v-else class="empty-state">
          <h1>Chào mừng bạn đến với Wedora! 💗</h1>
          <p class="subtitle">
            Bạn chưa có kế hoạch cưới nào. Hãy bắt đầu hành trình của riêng bạn nhé!
          </p>
          <div class="hero-illustration">
            <div class="decor top-right">✨</div>
            <div class="decor bottom-left">🌸</div>
            <img
              src="/src/assets/images/logo/ring-1.png"
              alt="Ring"
              class="hero-logo-img pixel-art"
            />
            <p>Hành trình tuyệt vời bắt đầu từ những kế hoạch đầu tiên. Hãy tạo dấu ấn riêng cho ngày trọng đại của bạn!</p>
          </div>
          <button class="primary-btn pulse-shadow mt-8" @click="startCreateFlow">
            ✨ Tạo kế hoạch cưới của bạn
          </button>
          <p class="hint-text">Hoặc đang chờ ai đó mời bạn tham gia kế hoạch của họ?</p>
        </div>
      </div>
    </div>
  </main>
</template>

<style scoped src="../styles/WelcomeView.css"></style>
