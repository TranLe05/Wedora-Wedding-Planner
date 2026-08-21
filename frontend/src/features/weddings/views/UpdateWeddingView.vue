<script setup>
import { reactive, ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useWeddingStore } from '@/stores/weddingStore'
import { weddingApi } from '@/features/weddings/api/weddingApi'
import { getApiError } from '@/utils/apiError'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseAvatarUpload from '@/components/ui/BaseAvatarUpload.vue'

const router = useRouter()
const route = useRoute()
const weddingStore = useWeddingStore()

const isSubmitting = ref(false)
const generalError = ref('')
const loading = ref(true)

const avatarFile = ref(null)
const isAvatarDeleted = ref(false)

const updateForm = ref({
  weddingName: '',
  weddingDate: '',
  weddingTime: '',
  location: '',
  style: '',
  totalBudget: null,
  guestCountEst: null,
  version: null,
  coupleAvatarUrl: '',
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

const handleAvatarSelected = (file) => {
  avatarFile.value = file
  isAvatarDeleted.value = false
}

const handleAvatarCleared = () => {
  avatarFile.value = null
  isAvatarDeleted.value = true
  updateForm.value.coupleAvatarUrl = ''
}

onMounted(async () => {
  const weddingId = route.params.id
  if (!weddingId) return

  try {
    const wedding = await weddingStore.fetchWedding(weddingId)
    updateForm.value = {
      weddingName: wedding.weddingName,
      weddingDate: wedding.weddingDate,
      weddingTime: wedding.weddingTime,
      location: wedding.location,
      style: wedding.style,
      totalBudget: wedding.totalBudget,
      guestCountEst: wedding.guestCountEst,
      version: wedding.version,
      coupleAvatarUrl: wedding.coupleAvatarUrl || '',
    }
  } catch (error) {
    generalError.value = getApiError(error).message
  } finally {
    loading.value = false
  }
})

const submitUpdateWedding = async () => {
  isSubmitting.value = true
  generalError.value = ''
  Object.keys(fieldErrors).forEach((key) => (fieldErrors[key] = ''))
  const weddingId = route.params.id

  try {
    const payload = { ...updateForm.value }
    delete payload.coupleAvatarUrl
    if (!payload.weddingTime) payload.weddingTime = null
    if (!payload.style) payload.style = null

    let updatedData = await weddingStore.updateWedding(weddingId, payload)

    if (avatarFile.value) {
      const res = await weddingApi.updateCoupleAvatar(weddingId, avatarFile.value)
      updatedData = res.data
    } else if (isAvatarDeleted.value) {
      const res = await weddingApi.deleteCoupleAvatar(weddingId)
      updatedData = res.data
    }

    weddingStore.setActiveWedding(updatedData, updatedData.myRole)
    router.push(`/weddings/${weddingId}/dashboard`)
  } catch (error) {
    const apiError = getApiError(error)
    if (apiError.fieldErrors) {
      Object.entries(apiError.fieldErrors).forEach(([field, message]) => {
        if (field in fieldErrors) fieldErrors[field] = message
      })
    }
    generalError.value = apiError.message || 'Lưu thất bại, vui lòng kiểm tra lại.'
  } finally {
    isSubmitting.value = false
  }
}
</script>

<template>
  <div class="update-page-wrapper">
    <div v-if="loading" class="loading-state"><span class="spinner-small"></span> Đang tải...</div>

    <div v-else class="form-container slide-in">
      <h2 class="form-title">Cài đặt Kế hoạch 💍</h2>
      <p class="form-subtitle">Cập nhật thông tin cho ngày trọng đại của bạn</p>

      <p v-if="generalError" class="error-banner" role="alert">{{ generalError }}</p>

      <form @submit.prevent="submitUpdateWedding">
        <BaseAvatarUpload
          :initial-url="updateForm.coupleAvatarUrl"
          placeholder-icon="💑"
          placeholder-text="Ảnh cặp đôi"
          @file-selected="handleAvatarSelected"
          @cleared="handleAvatarCleared"
        />

        <BaseInput
          id="name"
          label="Tên kế hoạch *"
          v-model="updateForm.weddingName"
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
            v-model="updateForm.weddingDate"
            :error="fieldErrors.weddingDate"
            @input="clearFieldError('weddingDate')"
          >
            <template #icon>📅</template>
          </BaseInput>
          <BaseInput
            id="time"
            type="time"
            label="Giờ cưới"
            v-model="updateForm.weddingTime"
            :error="fieldErrors.weddingTime"
            @input="clearFieldError('weddingTime')"
          >
            <template #icon>⏰</template>
          </BaseInput>
        </div>

        <BaseInput
          id="location"
          label="Địa điểm"
          v-model="updateForm.location"
          :error="fieldErrors.location"
          placeholder="Nhà hàng..."
          @input="clearFieldError('location')"
        >
          <template #icon>📍</template>
        </BaseInput>

        <div class="form-grid-2">
          <BaseInput
            id="budget"
            type="number"
            label="Ngân sách (VNĐ)"
            v-model="updateForm.totalBudget"
            :error="fieldErrors.totalBudget"
            placeholder="150000000"
            @input="clearFieldError('totalBudget')"
          >
            <template #icon>💰</template>
          </BaseInput>
          <BaseInput
            id="guests"
            type="number"
            label="Số khách mời"
            v-model="updateForm.guestCountEst"
            :error="fieldErrors.guestCountEst"
            placeholder="Số lượng"
            @input="clearFieldError('guestCountEst')"
          >
            <template #icon>👥</template>
          </BaseInput>
        </div>

        <div class="form-group" style="margin-bottom: 16px">
          <label style="display: block; font-size: 12px; font-weight: 600; margin-bottom: 6px"
            >Phong cách tiệc</label
          >
          <select
            v-model="updateForm.style"
            @change="clearFieldError('style')"
            style="
              width: 100%;
              height: 48px;
              border-radius: 12px;
              border: 1.5px solid #e8c8d5;
              background: var(--input-background);
              padding: 0 16px;
              outline: none;
            "
          >
            <option value="" disabled hidden>-- Chọn phong cách --</option>
            <option value="Classic">Cổ điển (Classic)</option>
            <option value="Modern">Hiện đại (Modern)</option>
            <option value="Rustic">Mộc mạc (Rustic)</option>
          </select>
        </div>

        <BaseButton
          type="submit"
          variant="primary"
          size="lg"
          full-width
          :loading="isSubmitting"
          style="margin-top: 16px"
        >
          Lưu thay đổi 🌸
        </BaseButton>
      </form>
    </div>
  </div>
</template>

<style scoped src="../styles/UpdateWeddingView.css"></style>
