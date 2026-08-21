<script setup>
import { useWeddingStore } from '@/stores/weddingStore'

defineProps({
  isCollapsed: {
    type: Boolean,
    default: false,
  },
  isMobile: {
    type: Boolean,
    default: false,
  },
})

defineEmits(['toggle'])

const weddingStore = useWeddingStore()

const comingSoon = () => {
  alert('Tính năng đang phát triển!')
}
</script>

<template>
  <div v-if="!isCollapsed && isMobile" class="sidebar-overlay" @click="$emit('toggle')"></div>

  <aside class="app-sidebar" :class="{ 'is-collapsed': isCollapsed, 'is-mobile': isMobile }">
    <div class="sidebar-header">
      <div class="brand-wrap" v-if="!isCollapsed">
        <img src="/src/assets/images/logo/ring-1.png" alt="Wedora Logo" class="brand-logo-img pixel-art" />
        <span class="brand-name">Wedora</span>
      </div>
      <div class="brand-wrap justify-center" v-else>
        <img src="/src/assets/images/logo/ring-1.png" alt="Wedora Logo" class="brand-logo-img pixel-art" />
      </div>
    </div>

    <div class="sidebar-content">
      <div class="sidebar-group">
        <div class="sidebar-group-label" v-if="!isCollapsed">Tổng quan</div>
        <ul class="sidebar-menu">
          <li class="sidebar-menu-item">
            <RouterLink
              :to="
                weddingStore.selectedWedding
                  ? `/weddings/${weddingStore.selectedWedding.id}/dashboard`
                  : '/welcome'
              "
              class="sidebar-menu-button"
              active-class="active"
              title="Trang tổng quan"
            >
              <svg
                class="menu-icon"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
              >
                <rect x="3" y="3" width="7" height="9"></rect>
                <rect x="14" y="3" width="7" height="5"></rect>
                <rect x="14" y="12" width="7" height="9"></rect>
                <rect x="3" y="16" width="7" height="5"></rect>
              </svg>
              <span class="menu-text">Trang tổng quan</span>
            </RouterLink>
          </li>

          <li class="sidebar-menu-item">
            <button class="sidebar-menu-button" title="Checklist" @click="comingSoon">
              <svg
                class="menu-icon"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
              >
                <path d="M9 11l3 3L22 4"></path>
                <path d="M21 12v7a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h11"></path>
              </svg>
              <span class="menu-text">Checklist Công việc</span>
            </button>
          </li>

          <li class="sidebar-menu-item">
            <button class="sidebar-menu-button" title="Ngân sách" @click="comingSoon">
              <svg
                class="menu-icon"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
              >
                <line x1="12" y1="1" x2="12" y2="23"></line>
                <path d="M17 5H9.5a3.5 3.5 0 0 0 0 7h5a3.5 3.5 0 0 1 0 7H6"></path>
              </svg>
              <span class="menu-text">Quản lý ngân sách</span>
            </button>
          </li>

          <li class="sidebar-menu-item">
            <button class="sidebar-menu-button" title="Khách mời" @click="comingSoon">
              <svg
                class="menu-icon"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
              >
                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"></path>
                <circle cx="9" cy="7" r="4"></circle>
                <path d="M23 21v-2a4 4 0 0 0-3-3.87"></path>
                <path d="M16 3.13a4 4 0 0 1 0 7.75"></path>
              </svg>
              <span class="menu-text">Danh sách khách mời</span>
            </button>
          </li>
        </ul>
      </div>

      <div class="sidebar-group mt-4">
        <div class="sidebar-group-label" v-if="!isCollapsed">Cài đặt</div>
        <ul class="sidebar-menu">
          <li class="sidebar-menu-item">
            <RouterLink
              :to="
                weddingStore.selectedWedding
                  ? `/weddings/${weddingStore.selectedWedding.id}/edit`
                  : '/welcome'
              "
              class="sidebar-menu-button"
              active-class="active"
              title="Tùy chỉnh kế hoạch"
            >
              <svg
                class="menu-icon"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
              >
                <circle cx="12" cy="12" r="3"></circle>
                <path
                  d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1 1.51 1.65 1.65 0 0 0 1.82-.33l.06-.06a2 2 0 0 1 2.83 0 2 2 0 0 1 0 2.83l-.06.06a1.65 1.65 0 0 0-.33 1.82V9a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"
                ></path>
              </svg>
              <span class="menu-text">Tùy chỉnh kế hoạch</span>
            </RouterLink>
          </li>
        </ul>
      </div>
    </div>
  </aside>
</template>

<style scoped src="../styles/AppSidebar.css"></style>
