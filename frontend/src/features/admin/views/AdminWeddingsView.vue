<script setup>
import { ref, onMounted, watch } from 'vue'
import { adminApi } from '@/features/admin/api/adminApi'
import { getApiError } from '@/utils/apiError'
import { formatDate, formatCurrency } from '@/utils/formatters'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseAlert from '@/components/ui/BaseAlert.vue'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'
import BasePagination from '@/components/ui/BasePagination.vue'

const weddings = ref([])
const loading = ref(true)
const errorMessage = ref('')

const search = ref('')
const currentPage = ref(1)
const totalPages = ref(1)

let searchDebounce = null

const fetchWeddings = async () => {
  loading.value = true
  errorMessage.value = ''

  try {
    const res = await adminApi.getWeddings({
      search: search.value,
      page: currentPage.value,
      size: 10,
    })
    weddings.value = res.data.content
    totalPages.value = res.data.totalPages
  } catch (error) {
    errorMessage.value = getApiError(error).message
  } finally {
    loading.value = false
  }
}

onMounted(fetchWeddings)

watch(currentPage, fetchWeddings)

watch(search, () => {
  clearTimeout(searchDebounce)
  searchDebounce = setTimeout(() => {
    currentPage.value = 1
    fetchWeddings()
  }, 400)
})
</script>

<template>
  <div class="admin-page">
    <h1 class="admin-page-title">Kế hoạch cưới</h1>
    <p class="admin-page-subtitle">
      Chỉ xem tổng quan — không chỉnh sửa dữ liệu riêng tư của người dùng
    </p>

    <BaseAlert v-if="errorMessage" type="error">{{ errorMessage }}</BaseAlert>

    <BaseCard padding="md">
      <BaseInput
        id="admin-wedding-search"
        v-model="search"
        label="Tìm kiếm"
        placeholder="Tìm theo tên kế hoạch cưới..."
      />

      <div v-if="loading" class="admin-loading">
        <BaseSpinner size="md" color="var(--primary)" />
      </div>

      <div v-else class="admin-table-wrap">
        <table class="admin-table">
          <thead>
            <tr>
              <th>Tên kế hoạch</th>
              <th>Chủ sở hữu</th>
              <th>Ngày cưới</th>
              <th>Ngân sách</th>
              <th>Số khách dự kiến</th>
              <th>Thành viên</th>
              <th>Ngày tạo</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="wedding in weddings" :key="wedding.id">
              <td class="wedding-name">{{ wedding.weddingName }}</td>
              <td>
                <div>{{ wedding.ownerFullName }}</div>
                <div class="owner-email">{{ wedding.ownerEmail }}</div>
              </td>
              <td>{{ formatDate(wedding.weddingDate) }}</td>
              <td>{{ formatCurrency(wedding.totalBudget) }}</td>
              <td>{{ wedding.guestCountEst }}</td>
              <td>{{ wedding.memberCount }} người</td>
              <td>{{ formatDate(wedding.createdAt) }}</td>
            </tr>

            <tr v-if="weddings.length === 0">
              <td colspan="7" class="admin-table-empty">Không tìm thấy kế hoạch cưới nào.</td>
            </tr>
          </tbody>
        </table>
      </div>

      <BasePagination v-model:current-page="currentPage" :total-pages="totalPages" />
    </BaseCard>
  </div>
</template>

<style scoped src="../styles/AdminWeddingsView.css"></style>
