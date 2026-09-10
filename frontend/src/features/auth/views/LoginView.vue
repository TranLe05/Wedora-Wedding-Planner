<script setup>
import { computed, reactive, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '@/stores/authStore'
import { getApiError } from '@/utils/apiError'
import BaseSpinner from '@/components/ui/BaseSpinner.vue'

const route = useRoute()
const router = useRouter()
const authStore = useAuthStore()

const form = reactive({
  email: '',
  password: '',
})

const fieldErrors = reactive({
  email: '',
  password: '',
})

const showPassword = ref(false)
const generalError = ref('')
const submitting = ref(false)

const registrationSucceeded = computed(() => route.query.registered === 'true')

function clearFieldError(field) {
  fieldErrors[field] = ''
  generalError.value = ''
}

function validateForm() {
  clearFieldError('email')
  clearFieldError('password')

  const email = form.email.trim()
  const password = form.password

  if (!email) {
    fieldErrors.email = 'Email không được để trống nhé'
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    fieldErrors.email = 'Email chưa đúng định dạng'
  }

  if (!password) {
    fieldErrors.password = 'Mật khẩu không được để trống nhé'
  }

  return !(fieldErrors.email || fieldErrors.password)
}

async function submitLogin() {
  generalError.value = ''

  if (!validateForm()) return

  submitting.value = true

  try {
    await authStore.login({
      email: form.email.trim(),
      password: form.password,
    })

    const redirectPath =
      authStore.currentUser?.systemRole === 'ADMIN'
        ? '/admin'
        : typeof route.query.redirect === 'string'
          ? route.query.redirect
          : '/welcome'

    await router.push(redirectPath)
  } catch (error) {
    const apiError = getApiError(error)

    if (apiError.fieldErrors?.email) {
      fieldErrors.email = apiError.fieldErrors.email
    }

    if (apiError.fieldErrors?.password) {
      fieldErrors.password = apiError.fieldErrors.password
    }

    generalError.value = apiError.message
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <main class="login-page">
    <section class="visual-panel" aria-label="Giới thiệu Wedora">
      <div class="cloud cloud-left"></div>
      <div class="cloud cloud-right"></div>

      <div class="illustration-wrap">
        <span class="decoration heart-one">🤍</span>
        <span class="decoration heart-two">💛</span>
        <span class="decoration sparkle-one">✨</span>
        <span class="decoration sparkle-two">✨</span>
        <span class="decoration flower-one">🌸</span>
        <span class="decoration flower-two">🌸</span>

        <img
          src="/src/assets/images/characters/bride-groom (4).png"
          alt="Login image"
          class="illustration-image"
        />
      </div>

      <div class="branding">
        <div class="brand-name">
          <img
            src="/src/assets/images/logo/ring-1.png"
            alt="Wedora Logo"
            class="brand-logo-img pixel-art"
          />
          <h1>Wedora</h1>
        </div>
        <p>Lên kế hoạch cưới cùng nhau 💗</p>
        <div class="feature-tags" aria-label="Các tính năng nổi bật">
          <span>📋 Checklist thông minh</span>
          <span>💰 Quản lý ngân sách</span>
          <span>✨ Trợ lý AI</span>
        </div>
      </div>
    </section>

    <section class="form-panel">
      <div class="top-logo">Wedora 💍</div>

      <div class="form-area">
        <div class="form-card">
          <h2>Chào mừng trở lại! 💗</h2>
          <p class="subtitle">Đăng nhập để tiếp tục lên kế hoạch cưới của bạn</p>

          <p v-if="registrationSucceeded" class="success-banner" role="status">
            Đăng ký thành công! Đăng nhập để bắt đầu nhé.
          </p>

          <p v-if="generalError" class="error-banner" role="alert">
            {{ generalError }}
          </p>

          <form novalidate @submit.prevent="submitLogin">
            <div class="form-group">
              <label for="email">Email</label>
              <div class="input-wrap" :class="{ invalid: fieldErrors.email }">
                <span class="input-icon" aria-hidden="true">✉️</span>
                <input
                  id="email"
                  v-model="form.email"
                  type="email"
                  name="email"
                  autocomplete="email"
                  placeholder="your@email.com"
                  :aria-invalid="Boolean(fieldErrors.email)"
                  :aria-describedby="fieldErrors.email ? 'email-error' : undefined"
                  @input="clearFieldError('email')"
                />
              </div>
              <p v-if="fieldErrors.email" id="email-error" class="field-error">
                {{ fieldErrors.email }}
              </p>
            </div>

            <div class="form-group">
              <label for="password">Mật khẩu</label>
              <div class="input-wrap" :class="{ invalid: fieldErrors.password }">
                <span class="input-icon" aria-hidden="true">🔒</span>
                <input
                  id="password"
                  v-model="form.password"
                  :type="showPassword ? 'text' : 'password'"
                  name="password"
                  autocomplete="current-password"
                  placeholder="••••••••"
                  :aria-invalid="Boolean(fieldErrors.password)"
                  :aria-describedby="fieldErrors.password ? 'password-error' : undefined"
                  @input="clearFieldError('password')"
                />
                <button
                  class="password-toggle"
                  type="button"
                  :aria-label="showPassword ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'"
                  @click="showPassword = !showPassword"
                >
                  <svg v-if="showPassword" viewBox="0 0 24 24" aria-hidden="true">
                    <path
                      d="m3 3 18 18M10.6 10.7a2 2 0 0 0 2.7 2.7M9.9 4.2A10.8 10.8 0 0 1 12 4c5.5 0 9 5 9 5a17 17 0 0 1-3 3.5M6.2 6.2C4.1 7.5 3 9 3 9s3.5 5 9 5c.8 0 1.6-.1 2.3-.3"
                    />
                  </svg>
                  <svg v-else viewBox="0 0 24 24" aria-hidden="true">
                    <path d="M3 12s3.5-5 9-5 9 5 9 5-3.5 5-9 5-9-5-9-5Z" />
                    <circle cx="12" cy="12" r="2.5" />
                  </svg>
                </button>
              </div>
              <p v-if="fieldErrors.password" id="password-error" class="field-error password-error">
                {{ fieldErrors.password }}
              </p>
            </div>

            <button class="submit-button" type="submit" :disabled="submitting">
              <BaseSpinner v-if="submitting" size="lg" />
              {{ submitting ? 'Đang đăng nhập...' : 'Đăng nhập 💍' }}
            </button>
          </form>

          <p class="register-link">
            <span>Chưa có tài khoản?</span>
            <RouterLink :to="{ name: 'register' }">Đăng ký ngay →</RouterLink>
          </p>
        </div>
      </div>

      <div class="bottom-flowers" aria-hidden="true">
        <span v-for="index in 6" :key="index">🌸</span>
      </div>
    </section>
  </main>
</template>

<style scoped src="../styles/LoginView.css"></style>
