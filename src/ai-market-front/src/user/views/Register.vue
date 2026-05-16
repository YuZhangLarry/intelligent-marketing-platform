<template>
  <div class="register-container">
    <!-- Background Image -->
    <div class="background-layer"></div>
    <div class="background-overlay"></div>

    <!-- Particle Effects -->
    <div class="particles">
      <div v-for="i in 20" :key="i" class="particle" :style="particleStyle(i)"></div>
    </div>

    <!-- Register Card -->
    <div class="register-card">
      <!-- Logo & Title -->
      <div class="register-header">
        <div class="logo-container">
          <svg class="logo-icon" viewBox="0 0 48 48" fill="none">
            <circle cx="24" cy="24" r="20" stroke="url(#logoGradient)" stroke-width="2"/>
            <path d="M24 14 L28 22 L36 23 L30 29 L31 37 L24 33 L17 37 L18 29 L12 23 L20 22 Z" fill="url(#logoGradient)"/>
            <defs>
              <linearGradient id="logoGradient" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="#8B5CF6"/>
                <stop offset="100%" stop-color="#3B82F6"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h1 class="register-title">创建账号</h1>
        <p class="register-subtitle">开启您的 AI 探索之旅</p>
      </div>

      <!-- Register Form -->
      <form class="register-form" @submit.prevent="handleRegister">
        <!-- Error Message -->
        <div v-if="errorMessage" class="error-message">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <line x1="12" y1="8" x2="12" y2="12"/>
            <line x1="12" y1="16" x2="12.01" y2="16"/>
          </svg>
          {{ errorMessage }}
        </div>

        <!-- Success Message -->
        <div v-if="successMessage" class="success-message">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M22 11.08V12a10 10 0 11-5.93-9.14"/>
            <polyline points="22 4 12 14.01 9 11.01"/>
          </svg>
          {{ successMessage }}
        </div>
        <div class="form-group">
          <label class="form-label">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
            <span>昵称</span>
          </label>
          <input
            v-model="form.username"
            type="text"
            class="form-input"
            :class="{ 'error': fieldErrors.username }"
            placeholder="请输入昵称"
            @blur="validateUsername"
          >
          <p v-if="fieldErrors.username" class="error-text">{{ fieldErrors.username }}</p>
        </div>

        <div class="form-group">
          <label class="form-label">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M22 16.92v3a2 2 0 01-2.18 2 19.79 19.79 0 01-8.63-3.07 19.5 19.5 0 01-6-6 19.79 19.79 0 01-3.07-8.67A2 2 0 014.11 2h3a2 2 0 012 1.72 12.84 12.84 0 00.7 2.81 2 2 0 01-.45 2.11L8.09 9.91a16 16 0 006 6l1.27-1.27a2 2 0 012.11-.45 12.84 12.84 0 002.81.7A2 2 0 0122 16.92z"/>
            </svg>
            <span>手机号</span>
          </label>
          <input
            v-model="form.phone"
            type="tel"
            class="form-input"
            :class="{ 'error': fieldErrors.phone }"
            placeholder="请输入手机号"
            maxlength="11"
            @blur="validatePhone"
          >
          <p v-if="fieldErrors.phone" class="error-text">{{ fieldErrors.phone }}</p>
        </div>

        <div class="form-group">
          <label class="form-label">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
              <path d="M7 11V7a5 5 0 0110 0v4"/>
            </svg>
            <span>密码</span>
          </label>
          <div class="password-input">
            <input
              v-model="form.password"
              :type="showPassword ? 'text' : 'password'"
              class="form-input"
              :class="{ 'error': fieldErrors.password }"
              placeholder="至少8位字符"
              @blur="validatePassword"
            >
            <button
              type="button"
              class="toggle-password"
              @click="showPassword = !showPassword"
            >
              <svg v-if="!showPassword" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                <circle cx="12" cy="12" r="3"/>
              </svg>
              <svg v-else width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/>
                <line x1="1" y1="1" x2="23" y2="23"/>
              </svg>
            </button>
          </div>
          <!-- Password Strength -->
          <div class="password-strength">
            <div class="strength-bar">
              <div
                class="strength-fill"
                :class="strengthClass"
                :style="{ width: strengthWidth }"
              ></div>
            </div>
            <span class="strength-text">{{ strengthText }}</span>
          </div>
          <p v-if="fieldErrors.password" class="error-text">{{ fieldErrors.password }}</p>
        </div>

        <div class="form-group">
          <label class="form-label">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
              <path d="M7 11V7a5 5 0 0110 0v4"/>
            </svg>
            <span>确认密码</span>
          </label>
          <div class="password-input">
            <input
              v-model="form.confirmPassword"
              :type="showConfirmPassword ? 'text' : 'password'"
              class="form-input"
              :class="{ 'error': fieldErrors.confirmPassword }"
              placeholder="请再次输入密码"
              @blur="validateConfirmPassword"
            >
            <button
              type="button"
              class="toggle-password"
              @click="showConfirmPassword = !showConfirmPassword"
            >
              <svg v-if="!showConfirmPassword" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                <circle cx="12" cy="12" r="3"/>
              </svg>
              <svg v-else width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94M9.9 4.24A9.12 9.12 0 0112 4c7 0 11 8 11 8a18.5 18.5 0 01-2.16 3.19m-6.72-1.07a3 3 0 11-4.24-4.24"/>
                <line x1="1" y1="1" x2="23" y2="23"/>
              </svg>
            </button>
          </div>
          <p v-if="fieldErrors.confirmPassword" class="error-text">{{ fieldErrors.confirmPassword }}</p>
        </div>

        <div class="form-group">
          <label class="form-label">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="5" y="6" width="14" height="10" rx="2"/>
              <path d="M12 12h.01"/>
            </svg>
            <span>验证码</span>
          </label>
          <div class="code-input-group">
            <input
              v-model="form.code"
              type="text"
              class="form-input code-input"
              :class="{ 'error': fieldErrors.code }"
              placeholder="请输入验证码"
              @blur="validateCode"
            >
            <button
              type="button"
              class="send-code-btn"
              :disabled="countdown > 0 || sendingCode"
              @click="sendCode"
            >
              {{ sendingCode ? '发送中...' : countdown > 0 ? `${countdown}s` : '发送验证码' }}
            </button>
          </div>
          <p v-if="fieldErrors.code" class="error-text">{{ fieldErrors.code }}</p>
        </div>

        <label class="agreement-label">
          <input v-model="form.agreeTerms" type="checkbox" class="checkbox">
          <span>我已阅读并同意 <a href="#" class="link">用户协议</a> 和 <a href="#" class="link">隐私政策</a></span>
        </label>

        <button
          type="submit"
          class="submit-btn"
          :disabled="loading || !form.agreeTerms || !passwordsMatch"
        >
          <span class="btn-text">{{ loading ? '注册中...' : '注 册' }}</span>
          <svg v-if="loading" class="btn-spinner" width="20" height="20" viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" stroke-dasharray="32" stroke-linecap="round">
              <animateTransform attributeName="transform" type="rotate" from="0 12 12" to="360 12 12" dur="1s" repeatCount="indefinite"/>
            </circle>
          </svg>
          <svg v-else class="btn-glow" width="100" height="100" viewBox="0 0 100 100">
            <defs>
              <radialGradient id="btnGlow" cx="50%" cy="50%" r="50%">
                <stop offset="0%" stop-color="#8B5CF6" stop-opacity="0.4"/>
                <stop offset="100%" stop-color="#8B5CF6" stop-opacity="0"/>
              </radialGradient>
            </defs>
            <circle cx="50" cy="50" r="50" fill="url(#btnGlow)"/>
          </svg>
        </button>
      </form>

      <!-- Divider -->
      <div class="divider">
        <span>或</span>
      </div>

      <!-- Social Register -->
      <div class="social-login">
        <button class="social-btn">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
            <path d="M22.56 12.25c0-.78-.07-1.53-.2-2.25H12v4.26h5.92c-.26 1.37-1.04 2.53-2.21 3.31v2.77h3.57c2.08-1.92 3.28-4.74 3.28-8.09z"/>
            <path d="M12 23c2.97 0 5.46-.98 7.28-2.66l-3.57-2.77c-.98.66-2.23 1.06-3.71 1.06-2.86 0-5.29-1.93-6.16-4.53H2.18v2.84C3.99 20.53 7.7 23 12 23z"/>
            <path d="M5.84 14.09c-.22-.66-.35-1.36-.35-2.09s.13-1.43.35-2.09V7.07H2.18C1.43 8.55 1 10.22 1 12s.43 3.45 1.18 4.93l2.85-2.22.81-.62z"/>
            <path d="M12 5.38c1.62 0 3.06.56 4.21 1.64l3.15-3.15C17.45 2.09 14.97 1 12 1 7.7 1 3.99 3.47 2.18 7.07l3.66 2.84c.87-2.6 3.3-4.53 6.16-4.53z"/>
          </svg>
        </button>
        <button class="social-btn">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
            <path d="M12 0c-6.626 0-12 5.373-12 12 0 5.302 3.438 9.8 8.207 11.387.599.111.793-.261.793-.577v-2.234c-3.338.726-4.033-1.416-4.033-1.416-.546-1.387-1.333-1.756-1.333-1.756-1.089-.745.083-.729.083-.729 1.205.084 1.839 1.237 1.839 1.237 1.07 1.834 2.807 1.304 3.492.997.107-.775.418-1.305.762-1.604-2.665-.305-5.467-1.334-5.467-5.931 0-1.311.469-2.381 1.236-3.221-.124-.303-.535-1.524.117-3.176 0 0 1.008-.322 3.301 1.23.957-.266 1.983-.399 3.003-.404 1.02.005 2.047.138 3.006.404 2.291-1.552 3.297-1.23 3.297-1.23.653 1.653.242 2.874.118 3.176.77.84 1.235 1.911 1.235 3.221 0 4.609-2.807 5.624-5.479 5.921.43.372.823 1.102.823 2.222v3.293c0 .319.192.694.801.576 4.765-1.589 8.199-6.086 8.199-11.386 0-6.627-5.373-12-12-12z"/>
          </svg>
        </button>
        <button class="social-btn">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="currentColor">
            <path d="M18.244 2.25h3.308l-7.227 8.26 8.502 11.24H16.17l-5.214-6.817L4.99 21.75H1.68l7.73-8.835L1.254 2.25H8.08l4.713 6.231zm-1.161 17.52h1.833L7.084 4.126H5.117z"/>
          </svg>
        </button>
      </div>

      <!-- Login Link -->
      <p class="login-link">
        已有账号？
        <router-link to="/login" class="link">立即登录</router-link>
      </p>
    </div>

    <!-- Bottom Info -->
    <div class="bottom-info">
      <p>注册即表示同意 <a href="#" class="link">用户协议</a> 和 <a href="#" class="link">隐私政策</a></p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores'
import { authApi } from '@/shared/api'

const router = useRouter()
const userStore = useUserStore()

const showPassword = ref(false)
const showConfirmPassword = ref(false)
const countdown = ref(0)
const loading = ref(false)
const sendingCode = ref(false)
const errorMessage = ref('')
const successMessage = ref('')

const form = reactive({
  username: '',
  phone: '',
  password: '',
  confirmPassword: '',
  code: '',
  agreeTerms: false
})

const fieldErrors = reactive({
  username: '',
  phone: '',
  password: '',
  confirmPassword: '',
  code: ''
})

const passwordsMatch = computed(() => {
  if (!form.confirmPassword) return true
  return form.password === form.confirmPassword
})

const validateUsername = () => {
  if (!form.username.trim()) {
    fieldErrors.username = '请输入昵称'
  } else if (form.username.length < 3) {
    fieldErrors.username = '昵称至少3个字符'
  } else {
    fieldErrors.username = ''
  }
}

const validatePhone = () => {
  if (!form.phone) {
    fieldErrors.phone = '请输入手机号'
  } else if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    fieldErrors.phone = '请输入正确的手机号'
  } else {
    fieldErrors.phone = ''
  }
}

const validatePassword = () => {
  if (!form.password) {
    fieldErrors.password = '请输入密码'
  } else if (form.password.length < 6) {
    fieldErrors.password = '密码至少6个字符'
  } else {
    fieldErrors.password = ''
  }
  // 密码变化时重新校验确认密码
  if (form.confirmPassword) {
    validateConfirmPassword()
  }
}

const validateConfirmPassword = () => {
  if (!form.confirmPassword) {
    fieldErrors.confirmPassword = '请再次输入密码'
  } else if (form.password !== form.confirmPassword) {
    fieldErrors.confirmPassword = '两次输入的密码不一致'
  } else {
    fieldErrors.confirmPassword = ''
  }
}

const validateCode = () => {
  if (!form.code) {
    fieldErrors.code = '请输入验证码'
  } else {
    fieldErrors.code = ''
  }
}

// Password strength calculation
const passwordStrength = computed(() => {
  const password = form.password
  if (!password) return 0

  let strength = 0
  if (password.length >= 8) strength += 1
  if (password.length >= 12) strength += 1
  if (/[a-z]/.test(password) && /[A-Z]/.test(password)) strength += 1
  if (/[0-9]/.test(password)) strength += 1
  if (/[^a-zA-Z0-9]/.test(password)) strength += 1

  return strength
})

const strengthClass = computed(() => {
  const level = passwordStrength.value
  if (level <= 1) return 'weak'
  if (level <= 3) return 'medium'
  return 'strong'
})

const strengthWidth = computed(() => {
  const percentage = (passwordStrength.value / 5) * 100
  return `${percentage}%`
})

const strengthText = computed(() => {
  const level = passwordStrength.value
  if (!form.password) return ''
  if (level <= 1) return '弱'
  if (level <= 3) return '中'
  return '强'
})

const handleRegister = async () => {
  errorMessage.value = ''
  successMessage.value = ''

  // 触发所有字段的失焦校验
  validateUsername()
  validatePhone()
  validatePassword()
  validateConfirmPassword()
  validateCode()

  if (!form.agreeTerms) {
    errorMessage.value = '请阅读并同意用户协议和隐私政策'
    return
  }

  const hasError = fieldErrors.username || fieldErrors.phone || fieldErrors.password || fieldErrors.confirmPassword || fieldErrors.code
  if (hasError) {
    errorMessage.value = '请修正表单中的错误'
    return
  }

  loading.value = true
  try {
    await userStore.register({
      username: form.username,
      password: form.password,
      confirmPassword: form.confirmPassword,
      phone: form.phone,
      code: form.code
    })

    successMessage.value = '注册成功！正在跳转到登录页面...'

    // 注册成功后跳转到登录页
    setTimeout(() => {
      router.push('/login')
    }, 1500)
  } catch (error: any) {
    errorMessage.value = error.response?.data?.message || error.message || '注册失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

const sendCode = async () => {
  errorMessage.value = ''

  if (!form.phone) {
    errorMessage.value = '请输入手机号'
    return
  }
  if (!/^1[3-9]\d{9}$/.test(form.phone)) {
    errorMessage.value = '请输入正确的手机号'
    return
  }

  sendingCode.value = true
  try {
    await authApi.sendCode(form.phone)

    // 开始倒计时
    countdown.value = 60
    const timer = setInterval(() => {
      countdown.value--
      if (countdown.value <= 0) {
        clearInterval(timer)
      }
    }, 1000)

    successMessage.value = '验证码已发送，请查看控制台'
  } catch (error: any) {
    errorMessage.value = error.response?.data?.message || error.message || '发送验证码失败，请稍后重试'
  } finally {
    sendingCode.value = false
  }
}

const particleStyle = (index: number) => {
  const size = Math.random() * 4 + 2
  const x = Math.random() * 100
  const y = Math.random() * 100
  const delay = Math.random() * 5
  const duration = Math.random() * 10 + 10

  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${x}%`,
    top: `${y}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`
  }
}
</script>

<style scoped>
.register-container {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow-y: auto;
  padding: 40px 20px;
}

/* Background */
.background-layer {
  position: fixed;
  inset: 0;
  background: url('/background.png') center/cover no-repeat;
  z-index: 0;
}

.background-overlay {
  position: fixed;
  inset: 0;
  background: linear-gradient(
    135deg,
    rgba(15, 15, 35, 0.85) 0%,
    rgba(30, 20, 50, 0.75) 50%,
    rgba(15, 15, 35, 0.85) 100%
  );
  z-index: 1;
}

/* Particles */
.particles {
  position: fixed;
  inset: 0;
  z-index: 2;
  pointer-events: none;
  overflow: hidden;
}

.particle {
  position: absolute;
  background: radial-gradient(circle, rgba(139, 92, 246, 0.6), transparent);
  border-radius: 50%;
  animation: float linear infinite;
}

@keyframes float {
  0% {
    transform: translateY(100vh) scale(0);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  90% {
    opacity: 1;
  }
  100% {
    transform: translateY(-100vh) scale(1);
    opacity: 0;
  }
}

/* Register Card */
.register-card {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 440px;
  padding: 40px;
  background: linear-gradient(
    135deg,
    rgba(30, 25, 50, 0.6) 0%,
    rgba(20, 20, 40, 0.7) 100%
  );
  backdrop-filter: blur(20px);
  border: 1px solid rgba(139, 92, 246, 0.2);
  border-radius: 24px;
  box-shadow:
    0 8px 32px rgba(0, 0, 0, 0.4),
    0 0 0 1px rgba(255, 255, 255, 0.05),
    0 0 80px rgba(139, 92, 246, 0.15);
  animation: cardEnter 0.6s ease-out;
}

@keyframes cardEnter {
  from {
    opacity: 0;
    transform: translateY(20px) scale(0.95);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

.register-card::before {
  content: '';
  position: absolute;
  inset: -1px;
  background: linear-gradient(
    135deg,
    rgba(139, 92, 246, 0.5),
    rgba(59, 130, 246, 0.3),
    rgba(139, 92, 246, 0.5)
  );
  border-radius: 25px;
  z-index: -1;
  opacity: 0.5;
}

/* Header */
.register-header {
  text-align: center;
  margin-bottom: 32px;
}

.logo-container {
  display: inline-flex;
  justify-content: center;
  align-items: center;
  width: 64px;
  height: 64px;
  margin-bottom: 20px;
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.2), rgba(59, 130, 246, 0.2));
  border-radius: 20px;
  box-shadow: 0 0 30px rgba(139, 92, 246, 0.3);
}

.logo-icon {
  width: 36px;
  height: 36px;
}

.register-title {
  font-size: 26px;
  font-weight: 700;
  background: linear-gradient(135deg, #fff 0%, rgba(255, 255, 255, 0.8) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
}

.register-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

/* Form */
.register-form {
  margin-bottom: 24px;
}

/* Error Message */
.error-message {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  margin-bottom: 20px;
  background: rgba(239, 68, 68, 0.1);
  border: 1px solid rgba(239, 68, 68, 0.3);
  border-radius: 12px;
  color: #EF4444;
  font-size: 14px;
}

/* Success Message */
.success-message {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  margin-bottom: 20px;
  background: rgba(16, 185, 129, 0.1);
  border: 1px solid rgba(16, 185, 129, 0.3);
  border-radius: 12px;
  color: #10B981;
  font-size: 14px;
}

.form-group {
  margin-bottom: 18px;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 8px;
}

.form-input {
  width: 100%;
  height: 46px;
  padding: 0 16px;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: #fff;
  font-size: 14px;
  transition: all 0.3s ease;
}

.form-input::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.form-input:focus {
  outline: none;
  border-color: rgba(139, 92, 246, 0.5);
  box-shadow: 0 0 20px rgba(139, 92, 246, 0.2);
}

.form-input.error {
  border-color: rgba(239, 68, 68, 0.5);
}

.password-input {
  position: relative;
}

.password-input .form-input {
  padding-right: 48px;
}

.toggle-password {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: color 0.3s;
}

.toggle-password:hover {
  color: rgba(255, 255, 255, 0.8);
}

/* Password Strength */
.password-strength {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-top: 8px;
}

.strength-bar {
  flex: 1;
  height: 4px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  overflow: hidden;
}

.strength-fill {
  height: 100%;
  border-radius: 2px;
  transition: all 0.3s ease;
}

.strength-fill.weak {
  background: linear-gradient(90deg, #EF4444, #F87171);
}

.strength-fill.medium {
  background: linear-gradient(90deg, #F59E0B, #FBBF24);
}

.strength-fill.strong {
  background: linear-gradient(90deg, #10B981, #34D399);
}

.strength-text {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  min-width: 24px;
}

.error-text {
  margin-top: 6px;
  font-size: 12px;
  color: #EF4444;
}

/* Code Input */
.code-input-group {
  display: flex;
  gap: 12px;
}

.code-input {
  flex: 1;
}

.send-code-btn {
  height: 46px;
  padding: 0 16px;
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.2), rgba(59, 130, 246, 0.2));
  border: 1px solid rgba(139, 92, 246, 0.3);
  border-radius: 12px;
  color: #8B5CF6;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  white-space: nowrap;
  transition: all 0.3s ease;
}

.send-code-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.3), rgba(59, 130, 246, 0.3));
}

.send-code-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Agreement */
.agreement-label {
  display: flex;
  align-items: flex-start;
  gap: 8px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 24px;
  cursor: pointer;
}

.agreement-label .checkbox {
  width: 16px;
  height: 16px;
  accent-color: #8B5CF6;
  cursor: pointer;
  margin-top: 2px;
}

.agreement-label .link {
  color: #8B5CF6;
}

/* Submit Button */
.submit-btn {
  position: relative;
  width: 100%;
  height: 50px;
  background: linear-gradient(135deg, #8B5CF6 0%, #7C3AED 50%, #6366F1 100%);
  border: none;
  border-radius: 12px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s ease;
}

.submit-btn:hover:not(:disabled) {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(139, 92, 246, 0.4);
}

.submit-btn:active {
  transform: translateY(0);
}

.submit-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-text {
  position: relative;
  z-index: 1;
}

.btn-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  opacity: 0;
  transition: opacity 0.3s;
}

.submit-btn:hover .btn-glow {
  opacity: 1;
}

/* Divider */
.divider {
  position: relative;
  display: flex;
  align-items: center;
  margin: 24px 0;
}

.divider::before,
.divider::after {
  content: '';
  flex: 1;
  height: 1px;
  background: rgba(255, 255, 255, 0.1);
}

.divider span {
  padding: 0 16px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

/* Social Login */
.social-login {
  display: flex;
  gap: 12px;
  justify-content: center;
  margin-bottom: 24px;
}

.social-btn {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  transition: all 0.3s ease;
}

.social-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(139, 92, 246, 0.3);
  color: #fff;
  transform: translateY(-2px);
}

/* Login Link */
.login-link {
  text-align: center;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

.link {
  color: #8B5CF6;
  text-decoration: none;
  font-weight: 500;
  transition: color 0.3s;
}

.link:hover {
  color: #A78BFA;
}

/* Bottom Info */
.bottom-info {
  position: fixed;
  bottom: 20px;
  left: 0;
  right: 0;
  text-align: center;
  z-index: 10;
}

.bottom-info p {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.bottom-info .link {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.bottom-info .link:hover {
  color: rgba(139, 92, 246, 0.8);
}
</style>
