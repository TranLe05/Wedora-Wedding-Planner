<script setup>
import { useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { LayoutDashboard, Users, FileHeart } from 'lucide-vue-next'

const router = useRouter()
const authStore = useAuthStore()

const handleLogout = () => {
  authStore.logout()
  router.push('/login')
}

const backToApp = () => {
  router.push('/welcome')
}
</script>

<template>
  <div class="admin-wrapper">
    <aside class="admin-sidebar">
      <div class="admin-brand">
        <span class="admin-brand-badge">🛡️</span>
        <span class="admin-brand-text">Wedora Admin</span>
      </div>

      <nav class="admin-nav">
        <RouterLink
          to="/admin"
          class="admin-nav-item"
          active-class="active"
          exact-active-class="active"
        >
          <LayoutDashboard class="admin-nav-icon" />
          <span>Tổng quan</span>
        </RouterLink>

        <RouterLink to="/admin/users" class="admin-nav-item" active-class="active">
          <Users class="admin-nav-icon" />
          <span>Người dùng</span>
        </RouterLink>

        <RouterLink to="/admin/weddings" class="admin-nav-item" active-class="active">
          <FileHeart class="admin-nav-icon" />
          <span>Kế hoạch cưới</span>
        </RouterLink>
      </nav>

      <div class="admin-sidebar-footer">
        <button class="admin-footer-btn" @click="backToApp">↩️ Quay lại ứng dụng</button>
        <button class="admin-footer-btn admin-footer-btn--danger" @click="handleLogout">
          🚪 Đăng xuất
        </button>
      </div>
    </aside>

    <main class="admin-content">
      <router-view></router-view>
    </main>
  </div>
</template>

<style scoped>
.admin-wrapper {
  display: flex;
  min-height: 100vh;
  width: 100vw;
  background: var(--background);
}

.admin-sidebar {
  width: 240px;
  flex-shrink: 0;
  background: var(--sidebar);
  border-right: 1px solid var(--sidebar-border);
  display: flex;
  flex-direction: column;
  padding: 20px 16px;
}

.admin-brand {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 8px 4px 20px;
  border-bottom: 1px solid var(--sidebar-border);
  margin-bottom: 16px;
}

.admin-brand-badge {
  font-size: 20px;
}

.admin-brand-text {
  font-weight: 700;
  font-size: 15px;
  color: var(--foreground);
}

.admin-nav {
  display: flex;
  flex-direction: column;
  gap: 4px;
  flex-grow: 1;
}

.admin-nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 12px;
  border-radius: 10px;
  font-size: 14px;
  font-weight: 500;
  color: var(--muted-foreground);
  text-decoration: none;
  transition: 0.2s;
}

.admin-nav-item:hover {
  background: var(--sidebar-accent);
  color: var(--sidebar-accent-foreground);
}

.admin-nav-item.active {
  background: var(--primary);
  color: var(--primary-foreground);
}

.admin-nav-icon {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
}

.admin-sidebar-footer {
  display: flex;
  flex-direction: column;
  gap: 6px;
  padding-top: 16px;
  border-top: 1px solid var(--sidebar-border);
}

.admin-footer-btn {
  text-align: left;
  background: none;
  border: none;
  padding: 8px 12px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  color: var(--muted-foreground);
  cursor: pointer;
  transition: 0.2s;
}

.admin-footer-btn:hover {
  background: var(--sidebar-accent);
  color: var(--sidebar-accent-foreground);
}

.admin-footer-btn--danger:hover {
  color: var(--destructive);
}

.admin-content {
  flex-grow: 1;
  padding: 32px;
  overflow-y: auto;
}

@media (max-width: 768px) {
  .admin-sidebar {
    width: 72px;
    padding: 16px 8px;
  }

  .admin-brand-text,
  .admin-nav-item span {
    display: none;
  }

  .admin-nav-item {
    justify-content: center;
  }

  .admin-content {
    padding: 20px;
  }
}
</style>
