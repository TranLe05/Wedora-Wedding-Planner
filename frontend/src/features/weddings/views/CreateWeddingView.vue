<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useWeddingStore } from '@/stores/weddingStore'
import { getApiError } from '@/utils/apiError'
import { formatDate, formatCurrency } from '@/utils/formatters'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseAvatarUpload from '@/components/ui/BaseAvatarUpload.vue'

const router = useRouter()
const weddingStore = useWeddingStore()
const createStep = ref(1)
const createdWedding = ref(null)
const isSubmitting = ref(false)
const generalError = ref('')
const avatarFile = ref(null)

const handleAvatarSelected = (file) => {
  avatarFile.value = file
}
const handleAvatarCleared = () => {
  avatarFile.value = null
}

const createForm = ref({
  weddingName: '',
  weddingDate: '',
  weddingTime: '',
  location: '',
  style: '',
  totalBudget: null,
  guestCountEst: null,
})

const fieldErrors = reactive({
  weddingName: '',
  weddingDate: '',
  weddingTime: '',
  location: '',
  style: '',
  totalBudget: '',
  guestCountEst: '',
})

const clearFieldError = (field) => {
  fieldErrors[field] = ''
  generalError.value = ''
}

const handleCancel = () => {
  router.back()
}

const submitCreateWedding = async () => {
  isSubmitting.value = true
  generalError.value = ''
  Object.keys(fieldErrors).forEach((key) => (fieldErrors[key] = ''))

  try {
    const payload = { ...createForm.value }
    if (!payload.weddingTime) payload.weddingTime = null
    if (!payload.style) payload.style = null

    const response = await weddingStore.createWedding(payload, avatarFile.value)
    createdWedding.value = response
    createStep.value = 2

    weddingStore.fetchWeddings()
  } catch (error) {
    console.error('Lỗi khi tạo:', error)
    const apiError = getApiError(error)

    if (apiError.fieldErrors) {
      Object.entries(apiError.fieldErrors).forEach(([field, message]) => {
        if (field in fieldErrors) {
          fieldErrors[field] = message
        } else if (field === 'validWeddingDateTime') {
          fieldErrors.weddingTime = message
        }
      })
    }

    generalError.value = apiError.message || 'Có lỗi xảy ra'
  } finally {
    isSubmitting.value = false
  }
}

const goToDashboard = () => {
  if (createdWedding.value) {
    weddingStore.setActiveWedding(createdWedding.value, 'OWNER')
    router.push(`/weddings/${createdWedding.value.id}/dashboard`)
  }
}
</script>

<template>
  <div class="page-wrapper">
    <div v-if="createStep === 1" class="form-container slide-in">
      <div class="stepper-wrap">
        <div class="step-line"></div>
        <div class="step active"><span>1</span><strong>Thông tin cưới</strong></div>
        <div class="step"><span>2</span><strong>Hoàn tất</strong></div>
      </div>

      <h2 class="form-title">Khởi tạo kế hoạch 💍</h2>
      <p class="form-subtitle">Điền thông tin cơ bản cho ngày trọng đại của bạn nhé</p>

      <p v-if="generalError" class="error-banner" role="alert">{{ generalError }}</p>

      <form
        @submit.prevent="submitCreateWedding"
        style="display: flex; flex-direction: column; gap: 16px"
      >
        <BaseAvatarUpload
          placeholder-icon="💑"
          placeholder-text="Ảnh cặp đôi"
          @file-selected="handleAvatarSelected"
          @cleared="handleAvatarCleared"
        />

        <BaseInput
          id="name"
          label="Tên đám cưới *"
          v-model="createForm.weddingName"
          :error="fieldErrors.weddingName"
          placeholder="VD: Minh & Lan"
          @input="clearFieldError('weddingName')"
        >
          <template #icon>💑</template>
        </BaseInput>

        <div class="form-grid-2">
          <BaseInput
            id="date"
            type="date"
            label="Ngày cưới *"
            v-model="createForm.weddingDate"
            :error="fieldErrors.weddingDate"
            @input="clearFieldError('weddingDate')"
          >
            <template #icon>📅</template>
          </BaseInput>
          <BaseInput
            id="time"
            type="time"
            label="Giờ cưới"
            v-model="createForm.weddingTime"
            :error="fieldErrors.weddingTime"
            @input="clearFieldError('weddingTime')"
          >
            <template #icon>⏰</template>
          </BaseInput>
        </div>

        <BaseInput
          id="loc"
          label="Địa điểm tổ chức"
          v-model="createForm.location"
          :error="fieldErrors.location"
          placeholder="Nhà hàng, TP..."
          @input="clearFieldError('location')"
        >
          <template #icon>📍</template>
        </BaseInput>

        <div class="form-grid-2">
          <BaseInput
            id="budget"
            type="number"
            min="0"
            label="Ngân sách (VNĐ)"
            v-model="createForm.totalBudget"
            :error="fieldErrors.totalBudget"
            placeholder="150,000,000"
            @input="clearFieldError('totalBudget')"
          >
            <template #icon>💰</template>
          </BaseInput>
          <BaseInput
            id="guest"
            type="number"
            min="0"
            label="Số khách mời"
            v-model="createForm.guestCountEst"
            :error="fieldErrors.guestCountEst"
            placeholder="Số lượng"
            @input="clearFieldError('guestCountEst')"
          >
            <template #icon>👥</template>
          </BaseInput>
        </div>

        <div>
          <label
            style="
              font-size: 12px;
              font-weight: 600;
              color: var(--foreground);
              margin-bottom: 6px;
              display: block;
            "
            >Phong cách tiệc</label
          >
          <div style="position: relative">
            <span style="position: absolute; left: 16px; top: 50%; transform: translateY(-50%)"
              >✨</span
            >
            <select
              v-model="createForm.style"
              @change="clearFieldError('style')"
              style="
                width: 100%;
                height: 48px;
                border-radius: 12px;
                border: 1.5px solid #e8c8d5;
                padding: 0 16px 0 44px;
                outline: none;
                background: var(--input-background);
              "
            >
              <option value="" disabled hidden>-- Chọn phong cách --</option>
              <option value="Classic">Cổ điển (Classic)</option>
              <option value="Modern">Hiện đại (Modern)</option>
              <option value="Rustic">Mộc mạc (Rustic)</option>
            </select>
          </div>
        </div>

        <div style="display: flex; gap: 12px; margin-top: 16px">
          <BaseButton type="button" variant="outline" @click="handleCancel">←Hủy</BaseButton>
          <BaseButton type="submit" variant="primary" :loading="isSubmitting" full-width
            >Tạo kế hoạch cưới →</BaseButton
          >
        </div>
      </form>
    </div>

    <div v-else-if="createStep === 2" class="success-container zoom-in">
      <div class="celebration-particles">
        <div class="confetti c-1"></div>
        <div class="confetti c-2"></div>
        <div class="confetti c-3"></div>
        <div class="confetti c-4"></div>
      </div>

      <div class="success-box">
        <span class="big-emoji">🎉</span>
        <h1>Tuyệt vời! Hành trình đã bắt đầu</h1>
        <p>
          Chào mừng <strong>{{ createdWedding?.weddingName }}</strong> đến với Wedora 💗
        </p>

        <div class="summary-card">
          <div class="summary-header">
            <span>💑</span>
            <strong>{{ createdWedding?.weddingName }}</strong>
          </div>
          <div class="summary-body">
            <p><span>📅</span> Ngày cưới: {{ formatDate(createdWedding?.weddingDate) }}</p>
            <p><span>👥</span> Khách mời: {{ createdWedding?.guestCountEst || 0 }} khách</p>
            <p><span>💰</span> Ngân sách: {{ formatCurrency(createdWedding?.totalBudget) }}</p>
          </div>
        </div>

        <div class="flower-divider">🌸 🌸 🌸 🌸 🌸 🌸 🌸</div>

        <button class="primary-btn" @click="goToDashboard">Bắt đầu lên plan cưới 💍 →</button>
        <p class="final-note">Chúng mình sẽ đồng hành cùng bạn đến ngày trọng đại 🌸</p>
      </div>
    </div>
  </div>
</template>

<style scoped src="../styles/CreateWeddingView.css"></style>
