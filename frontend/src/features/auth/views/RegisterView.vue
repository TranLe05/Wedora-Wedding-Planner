<script setup>
import { computed, onBeforeUnmount, reactive, ref } from 'vue'
import { RouterLink, useRouter } from 'vue-router'
import BaseButton from '@/components/ui/BaseButton.vue'
import { useAuthStore } from '@/stores/authStore'
import { getApiError } from '@/utils/apiError'

const router = useRouter()
const authStore = useAuthStore()

const showPassword = ref(false)
const showConfirmPassword = ref(false)
const submitting = ref(false)
const generalError = ref('')
const avatarInput = ref(null)
const avatarFile = ref(null)
const avatarPreviewUrl = ref('')

const MAXIMUM_AVATAR_SIZE = 5 * 1024 * 1024
const ALLOWED_AVATAR_TYPES = ['image/jpeg', 'image/jpg', 'image/png', 'image/gif']

const form = reactive({
  fullName: '',
  email: '',
  password: '',
  confirmPassword: '',
  agreed: false,
})

const fieldErrors = reactive({
  fullName: '',
  email: '',
  password: '',
  confirmPassword: '',
  avatar: '',
  agreed: '',
})

const avatarInitials = computed(() => {
  const words = form.fullName.trim().split(/\s+/).filter(Boolean)

  if (!words.length) return 'BW'

  return words
    .slice(-2)
    .map((word) => word.charAt(0).toUpperCase())
    .join('')
})

const passwordStrength = computed(() => {
  const password = form.password

  if (!password) return 0

  let score = 0
  if (password.length >= 8) score += 1
  if (password.length >= 12) score += 1
  if (/[a-zA-Z]/.test(password) && /\d/.test(password)) score += 1
  if (/[^a-zA-Z0-9]/.test(password)) score += 1

  return Math.max(1, score)
})

const passwordsMatch = computed(() => {
  return Boolean(form.confirmPassword) && form.password === form.confirmPassword
})

function clearFieldError(field) {
  fieldErrors[field] = ''
  generalError.value = ''
}

function clearErrors() {
  fieldErrors.fullName = ''
  fieldErrors.email = ''
  fieldErrors.password = ''
  fieldErrors.confirmPassword = ''
  fieldErrors.avatar = ''
  fieldErrors.agreed = ''
  generalError.value = ''
}

function openAvatarPicker() {
  avatarInput.value?.click()
}

function revokeAvatarPreview() {
  if (avatarPreviewUrl.value) {
    URL.revokeObjectURL(avatarPreviewUrl.value)
    avatarPreviewUrl.value = ''
  }
}

function removeAvatar() {
  revokeAvatarPreview()
  avatarFile.value = null
  fieldErrors.avatar = ''

  if (avatarInput.value) {
    avatarInput.value.value = ''
  }
}

function selectAvatar(event) {
  const [file] = event.target.files || []

  fieldErrors.avatar = ''

  if (!file) return

  if (!ALLOWED_AVATAR_TYPES.includes(file.type)) {
    fieldErrors.avatar = 'Chỉ hỗ trợ ảnh JPG, PNG hoặc GIF'
    event.target.value = ''
    return
  }

  if (file.size > MAXIMUM_AVATAR_SIZE) {
    fieldErrors.avatar = 'Dung lượng ảnh không được vượt quá 5MB nhé'
    event.target.value = ''
    return
  }

  revokeAvatarPreview()
  avatarFile.value = file
  avatarPreviewUrl.value = URL.createObjectURL(file)
}

onBeforeUnmount(revokeAvatarPreview)

function validateForm() {
  clearErrors()

  const fullName = form.fullName.trim()
  const email = form.email.trim()

  if (!fullName) {
    fieldErrors.fullName = 'Họ và tên không được để trống nhé'
  } else if (fullName.length < 2 || fullName.length > 100) {
    fieldErrors.fullName = 'Họ và tên phải có từ 2 đến 100 ký tự'
  }

  if (!email) {
    fieldErrors.email = 'Email không được để trống nhé'
  } else if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email)) {
    fieldErrors.email = 'Email chưa đúng định dạng'
  } else if (email.length > 100) {
    fieldErrors.email = 'Email không được vượt quá 100 ký tự'
  }

  if (!form.password) {
    fieldErrors.password = 'Mật khẩu không được để trống nhé'
  } else if (form.password.length < 8 || form.password.length > 100) {
    fieldErrors.password = 'Mật khẩu phải có từ 8 đến 100 ký tự'
  }

  if (!form.confirmPassword) {
    fieldErrors.confirmPassword = 'Hãy xác nhận lại mật khẩu nhé'
  } else if (form.password !== form.confirmPassword) {
    fieldErrors.confirmPassword = 'Mật khẩu xác nhận không khớp'
  }

  if (!form.agreed) {
    fieldErrors.agreed = 'Cần đồng ý với điều khoản để tiếp tục'
  }

  return ![
    fieldErrors.fullName,
    fieldErrors.email,
    fieldErrors.password,
    fieldErrors.confirmPassword,
    fieldErrors.agreed,
  ].some(Boolean)
}

async function submitRegister() {
  if (!validateForm()) return

  submitting.value = true
  generalError.value = ''

  try {
    await authStore.register({
      account: {
        fullName: form.fullName.trim(),
        email: form.email.trim(),
        password: form.password,
        confirmPassword: form.confirmPassword,
      },
      avatar: avatarFile.value,
    })

    await router.push({
      name: 'login',
      query: { registered: 'true' },
    })
  } catch (error) {
    const apiError = getApiError(error)

    Object.entries(apiError.fieldErrors || {}).forEach(([field, message]) => {
      if (field in fieldErrors) {
        fieldErrors[field] = message
      }
    })

    generalError.value = apiError.message
  } finally {
    submitting.value = false
  }
}
</script>

<template>
  <main class="register-page">
    <section class="register-form-panel">
      <div class="register-form-scroll">
        <div class="register-form-content">
          <h1>Bắt đầu hành trình 💍</h1>
          <p class="register-subtitle">Tạo tài khoản miễn phí và lên plan cưới ngay hôm nay</p>

          <div class="avatar-field">
            <input
              ref="avatarInput"
              class="avatar-file-input"
              type="file"
              accept="image/jpeg,image/jpg,image/png,image/gif"
              aria-describedby="avatar-help avatar-error"
              @change="selectAvatar"
            />

            <button
              class="avatar-preview"
              :class="{ invalid: fieldErrors.avatar }"
              type="button"
              aria-label="Chọn ảnh đại diện"
              @click="openAvatarPicker"
            >
              <img v-if="avatarPreviewUrl" :src="avatarPreviewUrl" alt="Ảnh đại diện đã chọn" />
              <span v-else class="avatar-initials" aria-hidden="true">{{ avatarInitials }}</span>
            </button>

            <div class="avatar-copy">
              <strong>Ảnh đại diện <span>(không bắt buộc)</span></strong>
              <p id="avatar-help">JPG, PNG hoặc GIF · tối đa 5MB</p>
              <div class="avatar-actions">
                <button type="button" @click="openAvatarPicker">
                  {{ avatarFile ? 'Đổi ảnh' : 'Chọn ảnh' }}
                </button>
                <button v-if="avatarFile" class="avatar-remove" type="button" @click="removeAvatar">
                  Xóa
                </button>
              </div>
            </div>
          </div>
          <p
            v-if="fieldErrors.avatar"
            id="avatar-error"
            class="field-error avatar-error"
            role="alert"
          >
            {{ fieldErrors.avatar }}
          </p>

          <p v-if="generalError" class="error-banner" role="alert">
            {{ generalError }}
          </p>

          <form class="register-form" novalidate @submit.prevent="submitRegister">
            <div class="form-group">
              <label for="full-name">Họ và tên</label>
              <div class="input-wrap" :class="{ invalid: fieldErrors.fullName }">
                <span class="input-icon" aria-hidden="true">👤</span>
                <input
                  id="full-name"
                  v-model="form.fullName"
                  type="text"
                  name="fullName"
                  autocomplete="name"
                  maxlength="100"
                  placeholder="Nguyễn Văn A"
                  :aria-invalid="Boolean(fieldErrors.fullName)"
                  :aria-describedby="fieldErrors.fullName ? 'full-name-error' : undefined"
                  @input="clearFieldError('fullName')"
                />
              </div>
              <p v-if="fieldErrors.fullName" id="full-name-error" class="field-error">
                {{ fieldErrors.fullName }}
              </p>
            </div>

            <div class="form-group">
              <label for="register-email">Email</label>
              <div class="input-wrap" :class="{ invalid: fieldErrors.email }">
                <span class="input-icon" aria-hidden="true">✉️</span>
                <input
                  id="register-email"
                  v-model="form.email"
                  type="email"
                  name="email"
                  autocomplete="email"
                  maxlength="100"
                  placeholder="your@email.com"
                  :aria-invalid="Boolean(fieldErrors.email)"
                  :aria-describedby="fieldErrors.email ? 'register-email-error' : undefined"
                  @input="clearFieldError('email')"
                />
              </div>
              <p v-if="fieldErrors.email" id="register-email-error" class="field-error">
                {{ fieldErrors.email }}
              </p>
            </div>

            <div class="password-grid">
              <div class="form-group">
                <label for="register-password">Mật khẩu</label>
                <div class="input-wrap compact" :class="{ invalid: fieldErrors.password }">
                  <span class="input-icon" aria-hidden="true">🔒</span>
                  <input
                    id="register-password"
                    v-model="form.password"
                    :type="showPassword ? 'text' : 'password'"
                    name="password"
                    autocomplete="new-password"
                    maxlength="100"
                    placeholder="••••••••"
                    :aria-invalid="Boolean(fieldErrors.password)"
                    :aria-describedby="fieldErrors.password ? 'register-password-error' : undefined"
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
                <p v-if="fieldErrors.password" id="register-password-error" class="field-error">
                  {{ fieldErrors.password }}
                </p>
              </div>

              <div class="form-group">
                <label for="confirm-password">Nhập lại mật khẩu</label>
                <div
                  class="input-wrap compact"
                  :class="{
                    invalid: fieldErrors.confirmPassword,
                    matched: passwordsMatch && !fieldErrors.confirmPassword,
                  }"
                >
                  <span class="input-icon" aria-hidden="true">🔒</span>
                  <input
                    id="confirm-password"
                    v-model="form.confirmPassword"
                    :type="showConfirmPassword ? 'text' : 'password'"
                    name="confirmPassword"
                    autocomplete="new-password"
                    placeholder="••••••••"
                    :aria-invalid="Boolean(fieldErrors.confirmPassword)"
                    :aria-describedby="
                      fieldErrors.confirmPassword ? 'confirm-password-error' : undefined
                    "
                    @input="clearFieldError('confirmPassword')"
                  />
                  <span
                    v-if="passwordsMatch && !fieldErrors.confirmPassword"
                    class="match-icon"
                    aria-label="Mật khẩu khớp"
                  >
                    ✓
                  </span>
                  <button
                    v-else
                    class="password-toggle"
                    type="button"
                    :aria-label="showConfirmPassword ? 'Ẩn mật khẩu' : 'Hiện mật khẩu'"
                    @click="showConfirmPassword = !showConfirmPassword"
                  >
                    <svg v-if="showConfirmPassword" viewBox="0 0 24 24" aria-hidden="true">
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
                <p
                  v-if="fieldErrors.confirmPassword"
                  id="confirm-password-error"
                  class="field-error"
                >
                  {{ fieldErrors.confirmPassword }}
                </p>
              </div>
            </div>

            <div class="password-strength">
              <span>Độ mạnh mật khẩu</span>
              <div class="strength-bars" :data-strength="passwordStrength" aria-hidden="true">
                <i
                  v-for="index in 4"
                  :key="index"
                  :class="{ filled: passwordStrength >= index }"
                ></i>
              </div>
            </div>

            <div class="terms-area">
              <label class="terms-label">
                <input v-model="form.agreed" type="checkbox" @change="clearFieldError('agreed')" />
                <span class="custom-checkbox" aria-hidden="true">✓</span>
                <span>
                  Tôi đồng ý với
                  <a href="#" @click.prevent>Điều khoản sử dụng</a>
                  của Wedora
                </span>
              </label>
              <p v-if="fieldErrors.agreed" class="field-error">{{ fieldErrors.agreed }}</p>
            </div>

            <BaseButton type="submit" size="lg" full-width :loading="submitting">
              Tạo tài khoản miễn phí 🌸
            </BaseButton>

            <div class="divider">
              <span></span>
              <p>hoặc đăng ký với</p>
              <span></span>
            </div>

            <button
              class="google-button"
              type="button"
              disabled
              title="Đăng ký Google sẽ được kết nối ở luồng sau"
            >
              <svg viewBox="0 0 24 24" aria-hidden="true">
                <path
                  fill="#4285F4"
                  d="M21.6 12.2c0-.7-.1-1.4-.2-2H12v3.9h5.4a4.6 4.6 0 0 1-2 3v2.5h3.2c1.9-1.8 3-4.4 3-7.4Z"
                />
                <path
                  fill="#34A853"
                  d="M12 22c2.7 0 5-.9 6.6-2.4l-3.2-2.5c-.9.6-2 1-3.4 1a5.8 5.8 0 0 1-5.4-4H3.3v2.6A10 10 0 0 0 12 22Z"
                />
                <path
                  fill="#FBBC05"
                  d="M6.6 14.1a6 6 0 0 1 0-4.2V7.3H3.3a10 10 0 0 0 0 9.4l3.3-2.6Z"
                />
                <path
                  fill="#EA4335"
                  d="M12 5.9c1.5 0 2.8.5 3.8 1.5l2.9-2.8A9.7 9.7 0 0 0 3.3 7.3l3.3 2.6A5.8 5.8 0 0 1 12 5.9Z"
                />
              </svg>
              <span>Tiếp tục với Google</span>
              <small>Sắp có</small>
            </button>
          </form>

          <p class="login-link">
            <span>Đã có tài khoản?</span>
            <RouterLink :to="{ name: 'login' }">Đăng nhập →</RouterLink>
          </p>
        </div>
      </div>
    </section>

    <section class="register-visual-panel" aria-label="Minh họa hành trình cưới">
      <div class="pixel-frame" aria-hidden="true"></div>
      <span class="corner-leaf corner-top-left" aria-hidden="true">🌿</span>
      <span class="corner-leaf corner-top-right" aria-hidden="true">🌿</span>
      <span class="corner-leaf corner-bottom-left" aria-hidden="true">🌿</span>
      <span class="corner-leaf corner-bottom-right" aria-hidden="true">🌿</span>

      <div class="floating-decorations" aria-hidden="true">
        <span class="visual-confetti visual-confetti-one"></span>
        <span class="visual-confetti visual-confetti-two"></span>
        <span class="visual-confetti visual-confetti-three"></span>
        <span class="visual-confetti visual-confetti-four"></span>
        <span class="visual-confetti visual-confetti-five"></span>
        <span class="visual-sparkle visual-sparkle-one">✨</span>
        <span class="visual-sparkle visual-sparkle-two">✨</span>
        <span class="visual-sparkle visual-sparkle-three">✨</span>
        <span class="visual-heart visual-heart-one">🤍</span>
        <span class="visual-heart visual-heart-two">🤍</span>
      </div>

      <img
        src="/src/assets/images/backgrounds/decoration.png"
        alt="Login image"
        class="illustration-image"
      />

      <blockquote>
        <span aria-hidden="true">“</span>
        Mỗi chi tiết nhỏ đều là một phần của ngày trọng đại
      </blockquote>
    </section>
  </main>
</template>

<style scoped src="../styles/RegisterView.css"></style>
