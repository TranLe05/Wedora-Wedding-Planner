<script setup>
import { useWeddingStore } from '@/stores/weddingStore'
import {
  LayoutDashboard,
  ListTodo,
  CircleDollarSign,
  Users,
  Handshake,
  Settings,
  FileHeart,
  BotMessageSquare,
} from 'lucide-vue-next'
import { computed } from 'vue'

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

const isViewer = computed(() => weddingStore.isViewer)
</script>

<template>
  <div v-if="!isCollapsed && isMobile" class="sidebar-overlay" @click="$emit('toggle')"></div>

  <aside class="app-sidebar" :class="{ 'is-collapsed': isCollapsed, 'is-mobile': isMobile }">
    <div class="sidebar-header">
      <RouterLink
        :to="
          weddingStore.selectedWedding
            ? `/weddings/${weddingStore.selectedWedding.id}/dashboard`
            : '/welcome'
        "
        class="brand-wrap"
        v-if="!isCollapsed"
        style="text-decoration: none; cursor: pointer"
      >
        <img
          src="/src/assets/images/logo/ring-1.png"
          alt="Wedora Logo"
          class="brand-logo-img pixel-art"
        />
        <span class="brand-name">Wedora</span>
      </RouterLink>

      <RouterLink
        :to="
          weddingStore.selectedWedding
            ? `/weddings/${weddingStore.selectedWedding.id}/dashboard`
            : '/welcome'
        "
        class="brand-wrap justify-center"
        v-else
        style="text-decoration: none; cursor: pointer"
      >
        <img
          src="/src/assets/images/logo/ring-1.png"
          alt="Wedora Logo"
          class="brand-logo-img pixel-art"
        />
      </RouterLink>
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
              <LayoutDashboard class="menu-icon" />
              <span class="menu-text">Trang tổng quan</span>
            </RouterLink>
          </li>

          <li class="sidebar-menu-item">
            <RouterLink
              :to="
                weddingStore.selectedWedding
                  ? `/weddings/${weddingStore.selectedWedding.id}/checklist`
                  : '/welcome'
              "
              class="sidebar-menu-button"
              active-class="active"
              title="Checklist"
            >
              <ListTodo class="menu-icon" />
              <span class="menu-text">Checklist công việc</span>
            </RouterLink>
          </li>

          <li class="sidebar-menu-item">
            <RouterLink
              :to="
                weddingStore.selectedWedding
                  ? `/weddings/${weddingStore.selectedWedding.id}/budget`
                  : '/welcome'
              "
              class="sidebar-menu-button"
              active-class="active"
              title="Ngân sách"
            >
              <CircleDollarSign class="menu-icon" />
              <span class="menu-text">Quản lý ngân sách</span>
            </RouterLink>
          </li>

          <li class="sidebar-menu-item">
            <RouterLink
              :to="
                weddingStore.selectedWedding
                  ? `/weddings/${weddingStore.selectedWedding.id}/guests`
                  : '/welcome'
              "
              class="sidebar-menu-button"
              active-class="active"
              title="Khách mời"
            >
              <Users class="menu-icon" />
              <span class="menu-text">Danh sách khách mời</span>
            </RouterLink>
          </li>

          <li class="sidebar-menu-item">
            <RouterLink
              :to="
                weddingStore.selectedWedding
                  ? `/weddings/${weddingStore.selectedWedding.id}/invitation`
                  : '/welcome'
              "
              class="sidebar-menu-button"
              active-class="active"
              title="Thiệp cưới"
            >
              <FileHeart class="menu-icon" />
              <span class="menu-text">Chỉnh sửa thiệp mời</span>
            </RouterLink>
          </li>

          <li class="sidebar-menu-item" v-if="weddingStore.selectedWedding && !isViewer">
            <RouterLink
              :to="`/weddings/${weddingStore.selectedWedding.id}/assistant`"
              class="sidebar-menu-button"
              active-class="active"
              title="Chatbot AI"
            >
              <BotMessageSquare class="menu-icon" />
              <span class="menu-text">Trợ lý thông minh</span>
            </RouterLink>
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
                  ? `/weddings/${weddingStore.selectedWedding.id}/members`
                  : '/welcome'
              "
              class="sidebar-menu-button"
              active-class="active"
              title="Thành viên"
            >
              <Handshake class="menu-icon" />
              <span class="menu-text">Thành viên tham gia</span>
            </RouterLink>
          </li>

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
              <Settings class="menu-icon" />
              <span class="menu-text">Tùy chỉnh kế hoạch</span>
            </RouterLink>
          </li>
        </ul>
      </div>
    </div>
  </aside>
</template>

<style scoped src="../styles/AppSidebar.css"></style>
