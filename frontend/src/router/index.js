import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import MainLayout from '@/components/layouts/MainLayout.vue'
import AdminLayout from '@/components/layouts/AdminLayout.vue'
import PublicInvitationView from '@/features/invitation/views/PublicInvitationView.vue'

const routes = [
  {
    path: '/',
    name: 'introduction',
    component: () => import('@/features/weddings/views/IntroductionView.vue'),
    meta: { requiresAuth: false },
  },

  {
    path: '/register',
    name: 'register',
    component: () => import('@/features/auth/views/RegisterView.vue'),
    meta: { guestOnly: true },
  },

  {
    path: '/login',
    name: 'login',
    component: () => import('@/features/auth/views/LoginView.vue'),
    meta: { guestOnly: true },
  },

  {
    path: '/weddings/create',
    name: 'create-wedding',
    component: () => import('@/features/weddings/views/CreateWeddingView.vue'),
    meta: { requiresAuth: true },
  },

  {
    path: '/invite/:slug',
    name: 'PublicInvitation',
    component: PublicInvitationView,
    meta: { requiresAuth: false },
  },

  {
    path: '/',
    component: MainLayout,
    meta: { requiresAuth: true },
    children: [
      {
        path: 'welcome',
        name: 'welcome',
        component: () => import('@/features/weddings/views/WelcomeView.vue'),
      },

      {
        path: 'weddings/:id/dashboard',
        name: 'wedding-dashboard',
        component: () => import('@/features/weddings/views/WeddingDashboardView.vue'),
      },

      {
        path: 'weddings/:id/edit',
        name: 'wedding-edit',
        component: () => import('@/features/weddings/views/UpdateWeddingView.vue'),
      },

      {
        path: 'weddings/:id/checklist',
        name: 'checklist',
        component: () => import('@/features/checklist/views/ChecklistView.vue'),
      },

      {
        path: 'weddings/:id/budget',
        name: 'budget',
        component: () => import('@/features/budget/views/BudgetView.vue'),
      },

      {
        path: 'weddings/:id/invitation',
        name: 'invitation-editor',
        component: () => import('@/features/invitation/views/InvitationEditorView.vue'),
      },

      {
        path: 'weddings/:id/guests',
        name: 'guest-management',
        component: () => import('@/features/guest/views/GuestView.vue'),
      },

      {
        path: 'weddings/:id/assistant',
        name: 'assistant',
        component: () => import('@/features/assistant/views/AssistantView.vue'),
      },

      {
        path: 'weddings/:id/members',
        name: 'member-management',
        component: () => import('@/features/membership/views/MemberManagementView.vue'),
      },
    ],
  },

  {
    path: '/admin',
    component: AdminLayout,
    meta: { requiresAuth: true, requiresAdmin: true },
    children: [
      {
        path: '',
        name: 'admin-dashboard',
        component: () => import('@/features/admin/views/AdminDashboardView.vue'),
      },

      {
        path: 'users',
        name: 'admin-users',
        component: () => import('@/features/admin/views/AdminUsersView.vue'),
      },

      {
        path: 'weddings',
        name: 'admin-weddings',
        component: () => import('@/features/admin/views/AdminWeddingsView.vue'),
      },
    ],
  },
]

const router = createRouter({
  history: createWebHistory(),
  routes,
})

router.beforeEach(async (to) => {
  const authStore = useAuthStore()

  await authStore.initialize()

  if (to.meta.requiresAuth && !authStore.isAuthenticated) {
    return {
      name: 'login',
      query: { redirect: to.fullPath },
    }
  }

  if (to.meta.requiresAdmin && authStore.currentUser?.systemRole !== 'ADMIN') {
    return { name: 'welcome' }
  }

  if (to.meta.guestOnly && authStore.isAuthenticated) {
    return authStore.currentUser?.systemRole === 'ADMIN'
      ? { name: 'admin-dashboard' }
      : { name: 'welcome' }
  }
})

export default router
