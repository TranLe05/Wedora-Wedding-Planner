import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import MainLayout from '@/components/layouts/MainLayout.vue'

const routes = [
  {
    path: '/',
    redirect: '/welcome'
  },

  {
    path: '/register',
    name: 'register',
    component: () => import('@/features/auth/views/RegisterView.vue'),
    meta: { guestOnly: true }
  },

  {
    path: '/login',
    name: 'login',
    component: () => import('@/features/auth/views/LoginView.vue'),
    meta: { guestOnly: true }
  },

  {
    path: '/weddings/create',
    name: 'create-wedding',
    component: () => import('@/features/weddings/views/CreateWeddingView.vue'),
    meta: { requiresAuth: true }
  },

  {
    path: '/',
    component: MainLayout,
    meta: { requiresAuth: true },
    children: [
      {
        path: 'welcome',
        name: 'welcome',
        component: () => import('@/features/weddings/views/WelcomeView.vue')
      },

      {
        path: 'weddings/:id/dashboard',
        name: 'wedding-dashboard',
        component: () => import('@/features/weddings/views/WeddingDashboardView.vue')
      },

      {
        path: 'weddings/:id/edit',
        name: 'wedding-edit',
        component: () => import('@/features/weddings/views/UpdateWeddingView.vue')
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

  if (to.meta.guestOnly && authStore.isAuthenticated) {
    return { name: 'welcome' }
  }
})

export default router
