<script setup>
import BasePagination from '@/components/ui/BasePagination.vue'

const searchQuery = defineModel('searchQuery', { type: String })
const filterSide = defineModel('filterSide', { type: String })
const filterTable = defineModel('filterTable', { type: [String, Number] })
const currentPage = defineModel('currentPage', { type: Number })

defineProps({
  stats: { type: Object, required: true },
  tables: { type: Array, required: true },
  guests: { type: Array, required: true },
  filteredGuests: { type: Array, required: true },
  paginatedGuests: { type: Array, required: true },
  totalPages: { type: Number, required: true },
  isViewer: { type: Boolean, default: false },
  loading: { type: Boolean, default: false },
  updatingGuestId: { type: [Number, null], default: null },
})

defineEmits(['open-edit-guest', 'open-add-guest', 'toggle-invitation'])
</script>

<template>
  <div class="stats-row">
    <div class="stat-badge bg-gray">Tổng: {{ stats.total }}</div>
    <div class="stat-badge bg-rose">Nhà gái: {{ stats.bride }} 👰</div>
    <div class="stat-badge bg-blue">Nhà trai: {{ stats.groom }} 🤵</div>
    <div class="stat-badge bg-mint">Chung: {{ stats.common }} 🤝</div>
  </div>

  <div class="filter-bar">
    <div class="search-input-wrap">
      <span class="search-icon">🔍</span>
      <input
        type="text"
        v-model="searchQuery"
        placeholder="Tìm tên hoặc tên nhóm..."
        class="search-input"
      />
    </div>
    <select v-model="filterSide" class="filter-select">
      <option value="ALL">Tất cả các bên</option>
      <option value="BRIDE">👰 Nhà gái</option>
      <option value="GROOM">🤵 Nhà trai</option>
      <option value="COMMON">🤝 Chung</option>
    </select>
    <select v-model="filterTable" class="filter-select">
      <option value="ALL">Tất cả bàn</option>
      <option value="UNASSIGNED">Chưa xếp bàn</option>
      <option v-for="t in tables" :key="t.id" :value="t.id">{{ t.name }}</option>
    </select>
  </div>

  <div class="table-card">
    <div class="table-responsive">
      <table class="guest-table">
        <thead>
          <tr>
            <th style="width: 100px; text-align: center">Đã gửi thiệp</th>
            <th>Họ tên</th>
            <th>Số điện thoại</th>
            <th>Bên</th>
            <th>Nhóm</th>
            <th>Bàn</th>
            <th class="col-note">Ghi chú</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="filteredGuests.length === 0">
            <td colspan="7" class="text-center py-8 text-muted">
              {{
                guests.length === 0 ? 'Chưa có khách mời nào.' : 'Không tìm thấy khách mời phù hợp.'
              }}
            </td>
          </tr>
          <tr
            v-for="g in paginatedGuests"
            :key="g.id"
            @click="$emit('open-edit-guest', g)"
            :class="{ 'cursor-pointer hover-bg': !isViewer && !loading }"
          >
            <td class="text-center" @click.stop>
              <label class="custom-checkbox-wrap" style="justify-content: center; margin: 0">
                <input
                  type="checkbox"
                  :checked="g.isInvitationSent"
                  @change="$emit('toggle-invitation', g, $event)"
                  :disabled="(isViewer && !loading) || updatingGuestId === g.id"
                />
                <span class="checkmark"></span>
              </label>
            </td>
            <td class="font-bold text-foreground">{{ g.fullName }}</td>
            <td>{{ g.phone || '-' }}</td>
            <td>
              <span v-if="g.side === 'BRIDE'">Nhà gái</span>
              <span v-else-if="g.side === 'GROOM'">Nhà trai</span>
              <span v-else>Chung</span>
            </td>
            <td>
              <span class="group-badge" v-if="g.groupName">{{ g.groupName }}</span>
            </td>
            <td class="font-bold">{{ g.tableName || 'Chưa xếp' }}</td>
            <td class="col-note text-muted" :title="g.note">{{ g.note || '-' }}</td>
          </tr>
        </tbody>
      </table>
    </div>
    <BasePagination v-model:currentPage="currentPage" :totalPages="totalPages" style="margin-bottom: 20px" />
  </div>
  <button v-if="!isViewer && !loading" class="btn-floating-add" @click="$emit('open-add-guest')">
    +
  </button>
</template>

<style scoped src="../styles/GuestView.css"></style>
