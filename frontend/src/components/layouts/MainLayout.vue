<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { useWeddingStore } from '@/stores/weddingStore'
import InvitationDropdown from '@/components/ui/InvitationDropdown.vue'
import PlanSwitcher from '@/components/ui/PlanSwitcher.vue'
import AppSidebar from '@/components/ui/AppSidebar.vue'

const router = useRouter()
const authStore = useAuthStore()
const weddingStore = useWeddingStore()

const isSidebarCollapsed = ref(false)
const isMobile = ref(false)

const checkScreenSize = () => {
  isMobile.value = window.innerWidth <= 768
  if (isMobile.value) {
    isSidebarCollapsed.value = true
  }
}

const toggleSidebar = () => {
  isSidebarCollapsed.value = !isSidebarCollapsed.value
}

onMounted(() => {
  checkScreenSize()
  window.addEventListener('resize', checkScreenSize)
  weddingStore.fetchWeddings()
})

onBeforeUnmount(() => {
  window.removeEventListener('resize', checkScreenSize)
})

const avatarMenuOpen = ref(false)
const avatarInitials = computed(() => {
  const name = authStore.currentUser?.fullName || 'User'
  const words = name.trim().split(/\s+/).filter(Boolean)
  if (!words.length) return 'U'
  return words
    .slice(-2)
    .map((w) => w.charAt(0).toUpperCase())
    .join('')
})

const toggleAvatarMenu = () => {
  avatarMenuOpen.value = !avatarMenuOpen.value
}
const closeAvatarMenu = () => {
  avatarMenuOpen.value = false
}
const handleLogout = () => {
  authStore.logout()
  router.push('/login')
}

const isPlanSwitcherOpen = ref(false)

const openPlanSwitcher = () => {
  closeAvatarMenu()
  isPlanSwitcherOpen.value = true
}
</script>

<template>
  <div class="app-wrapper">
    <AppSidebar :is-collapsed="isSidebarCollapsed" :is-mobile="isMobile" @toggle="toggleSidebar" />

    <div class="main-container">
      <header class="top-bar">
        <div class="topbar-left">
          <button class="sidebar-trigger" @click="toggleSidebar">
            <svg
              viewBox="0 0 24 24"
              fill="none"
              stroke="currentColor"
              stroke-width="2"
              stroke-linecap="round"
              stroke-linejoin="round"
            >
              <line x1="3" y1="12" x2="21" y2="12"></line>
              <line x1="3" y1="6" x2="21" y2="6"></line>
              <line x1="3" y1="18" x2="21" y2="18"></line>
            </svg>
          </button>

          <span class="brand-name">
            {{ weddingStore.selectedWedding ? weddingStore.selectedWedding.weddingName : 'Wedora' }}
          </span>
        </div>

        <div class="topbar-right">
          <InvitationDropdown />

          <div class="user-menu">
            <div class="avatar-wrap" @click="toggleAvatarMenu" v-click-outside="closeAvatarMenu">
              <img
                v-if="authStore.currentUser?.avatarUrl"
                :src="authStore.currentUser.avatarUrl"
                alt="Avatar"
                style="width: 36px; height: 36px; border-radius: 50%; object-fit: cover"
              />
              <div v-else class="avatar-circle">{{ avatarInitials }}</div>

              <svg
                class="chevron-icon"
                :class="{ rotate: avatarMenuOpen }"
                viewBox="0 0 24 24"
                fill="none"
                stroke="currentColor"
                stroke-width="2"
                stroke-linecap="round"
                stroke-linejoin="round"
              >
                <polyline points="6 9 12 15 18 9"></polyline>
              </svg>
            </div>

            <div v-if="avatarMenuOpen" class="dropdown-menu">
              <template v-if="authStore.currentUser?.systemRole === 'ADMIN'">
                <RouterLink to="/admin" class="dropdown-item" @click="closeAvatarMenu">
                  <span class="mr-2">🛡️</span> Trang quản trị
                </RouterLink>
                <div class="dropdown-divider"></div>
              </template>
              <template v-if="weddingStore.weddings.length > 0">
                <button class="dropdown-item" @click="openPlanSwitcher">
                  <span class="mr-2">🔁</span> Đổi kế hoạch
                </button>
                <div class="dropdown-divider"></div>
              </template>
              <button class="dropdown-item text-danger" @click="handleLogout">
                <span class="mr-2">🚪</span> Đăng xuất
              </button>
            </div>
          </div>
        </div>
      </header>

      <main class="layout-content">
        <router-view></router-view>
      </main>

      <footer class="bottom-garland">
        <span>🌿</span><span>🌸</span><span>🌿</span><span>🌸</span><span>🌿</span><span>🌸</span>
        <span>🌿</span><span>🌸</span><span>🌿</span><span>🌸</span><span>🌿</span><span>🌸</span>
      </footer>
    </div>

    <PlanSwitcher v-if="isPlanSwitcherOpen" @close="isPlanSwitcherOpen = false" />
  </div>
</template>

<style scoped>
.app-wrapper {
  display: flex;
  min-height: 100vh;
  width: 100vw;
  overflow: hidden;
  background: linear-gradient(180deg, var(--brand-snow) 0%, var(--brand-petal) 100%);
}

.main-container {
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  position: relative;
}

.top-bar {
  position: relative;
  z-index: 50;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 32px;
  background: rgba(255, 255, 255, 0.5);
  backdrop-filter: blur(12px);
  border-bottom: 1px solid #f0d0dc;
}

.topbar-left,
.topbar-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.sidebar-trigger {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  border: none;
  background: transparent;
  border-radius: 8px;
  cursor: pointer;
  color: var(--foreground);
  transition: 0.2s;
}

.sidebar-trigger:hover {
  background: var(--secondary);
  color: var(--primary);
}

.sidebar-trigger svg {
  width: 20px;
  height: 20px;
}

.brand-name {
  font-weight: 700;
  color: var(--foreground);
  font-size: 16px;
}

.user-menu {
  position: relative;
}

.avatar-wrap {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  padding: 4px;
  border-radius: 99px;
  transition: 0.2s;
}

.avatar-wrap:hover {
  background: var(--secondary);
}

.avatar-circle {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  background: var(--primary);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: bold;
}

.chevron-icon {
  width: 16px;
  height: 16px;
  color: var(--brand-plum-soft);
  transition: transform 0.2s;
}

.chevron-icon.rotate {
  transform: rotate(180deg);
}

.dropdown-menu {
  position: absolute;
  top: 100%;
  right: 0;
  margin-top: 8px;
  background: white;
  border: 1px solid #f0d0dc;
  border-radius: 12px;
  box-shadow: var(--shadow-card);
  overflow: hidden;
  min-width: 180px;
}

.dropdown-divider {
  height: 1px;
  background: #f0d0dc;
  margin: 4px 0;
}

.dropdown-item {
  width: 100%;
  text-align: left;
  padding: 12px 16px;
  font-size: 14px;
  font-weight: 500;
  background: none;
  border: none;
  cursor: pointer;
  transition: 0.2s;
  color: var(--foreground);
  display: flex;
  align-items: center;
}

.dropdown-item:hover {
  background: var(--secondary);
}

.text-danger {
  color: var(--destructive);
}

.mr-2 {
  margin-right: 8px;
}

.layout-content {
  position: relative;
  z-index: 10;
  flex-grow: 1;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.bottom-garland {
  height: 48px;
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
  opacity: 0.4;
  margin-top: auto;
  padding-bottom: 8px;
  font-size: 14px;
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .top-bar {
    padding: 0 16px;
  }
}
</style>
