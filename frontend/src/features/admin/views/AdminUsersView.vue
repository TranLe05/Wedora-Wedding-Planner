<script setup>
import { ref, onMounted, watch } from 'vue'
import { adminApi } from '@/features/admin/api/adminApi'
import { getApiError } from '@/utils/apiError'
import { formatDate } from '@/utils/formatters'
import BaseCard from '@/components/ui/BaseCard.vue'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseButton from '@/components/ui/BaseButton.vue'
import BaseBadge from '@/components/ui/BaseBadge.vue'
import BaseAlert from '@/components/ui/BaseAlert.vue'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'
import BasePagination from '@/components/ui/BasePagination.vue'

const users = ref([])
const loading = ref(true)
const errorMessage = ref('')
const successMessage = ref('')

const search = ref('')
const currentPage = ref(1)
const totalPages = ref(1)

const updatingUserId = ref(null)

let searchDebounce = null

const fetchUsers = async () => {
  loading.value = true
  errorMessage.value = ''

  try {
    const res = await adminApi.getUsers({
      search: search.value,
      page: currentPage.value,
      size: 10,
    })
    users.value = res.data.content
    totalPages.value = res.data.totalPages
  } catch (error) {
    errorMessage.value = getApiError(error).message
  } finally {
    loading.value = false
  }
}

onMounted(fetchUsers)

watch(currentPage, fetchUsers)

watch(search, () => {
  clearTimeout(searchDebounce)
  searchDebounce = setTimeout(() => {
    currentPage.value = 1
    fetchUsers()
  }, 400)
})

const toggleUserStatus = async (user) => {
  const newStatus = user.status === 'ACTIVE' ? 'INACTIVE' : 'ACTIVE'
  const confirmText =
    newStatus === 'INACTIVE'
      ? `Khóa tài khoản "${user.fullName}"? Người này sẽ không thể đăng nhập nữa.`
      : `Mở khóa tài khoản "${user.fullName}"?`

  if (!confirm(confirmText)) return

  updatingUserId.value = user.id
  errorMessage.value = ''
  successMessage.value = ''

  try {
    const res = await adminApi.updateUserStatus(user.id, newStatus)
    const index = users.value.findIndex((u) => u.id === user.id)
    if (index !== -1) users.value[index] = res.data

    successMessage.value = newStatus === 'INACTIVE' ? 'Đã khóa tài khoản.' : 'Đã mở khóa tài khoản.'
    setTimeout(() => (successMessage.value = ''), 3000)
  } catch (error) {
    errorMessage.value = getApiError(error).message
  } finally {
    updatingUserId.value = null
  }
}
</script>

<template>
  <div class="admin-page">
    <h1 class="admin-page-title">Quản lý người dùng</h1>
    <p class="admin-page-subtitle">Xem danh sách và khóa/mở khóa tài khoản khi cần</p>

    <BaseAlert v-if="errorMessage" type="error">{{ errorMessage }}</BaseAlert>
    <BaseAlert v-if="successMessage" type="success">{{ successMessage }}</BaseAlert>

    <BaseCard padding="md">
      <BaseInput
        id="admin-user-search"
        v-model="search"
        label="Tìm kiếm"
        placeholder="Tìm theo tên hoặc email..."
      />

      <div v-if="loading" class="admin-loading">
        <BaseSpinner size="md" color="var(--primary)" />
      </div>

      <div v-else class="admin-table-wrap">
        <table class="admin-table">
          <thead>
            <tr>
              <th>Người dùng</th>
              <th>Email</th>
              <th>Vai trò hệ thống</th>
              <th>Trạng thái</th>
              <th>Ngày tạo</th>
              <th></th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="user in users" :key="user.id">
              <td>
                <div class="user-cell">
                  <img v-if="user.avatarUrl" :src="user.avatarUrl" alt="" class="user-avatar" />
                  <div v-else class="user-avatar user-avatar--placeholder">
                    {{ user.fullName?.charAt(0)?.toUpperCase() || 'U' }}
                  </div>
                  <span>{{ user.fullName }}</span>
                </div>
              </td>
              <td>{{ user.email }}</td>
              <td>
                <BaseBadge :variant="user.systemRole === 'ADMIN' ? 'warning' : 'secondary'">
                  {{ user.systemRole }}
                </BaseBadge>
              </td>
              <td>
                <BaseBadge :variant="user.status === 'ACTIVE' ? 'success' : 'danger'">
                  {{ user.status === 'ACTIVE' ? 'Hoạt động' : 'Đã khóa' }}
                </BaseBadge>
              </td>
              <td>{{ formatDate(user.createdAt) }}</td>
              <td class="admin-table-action">
                <BaseButton
                  :variant="user.status === 'ACTIVE' ? 'danger' : 'outline'"
                  size="sm"
                  :loading="updatingUserId === user.id"
                  :disabled="user.systemRole === 'ADMIN'"
                  @click="toggleUserStatus(user)"
                >
                  {{ user.status === 'ACTIVE' ? 'Khóa' : 'Mở khóa' }}
                </BaseButton>
              </td>
            </tr>

            <tr v-if="users.length === 0">
              <td colspan="6" class="admin-table-empty">Không tìm thấy người dùng nào.</td>
            </tr>
          </tbody>
        </table>
      </div>

      <BasePagination v-model:current-page="currentPage" :total-pages="totalPages" />
    </BaseCard>
  </div>
</template>

<style scoped src="../styles/AdminUsersView.css"></style>
