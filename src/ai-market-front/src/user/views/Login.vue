<template>
  <div class="login-container">
    <!-- Background Image -->
    <div class="background-layer"></div>
    <div class="background-overlay"></div>

    <!-- Particle Effects -->
    <div class="particles">
      <div v-for="i in 20" :key="i" class="particle" :style="particleStyle(i)"></div>
    </div>

    <!-- Login Card -->
    <div class="login-card">
      <!-- Logo & Title -->
      <div class="login-header">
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
        <h1 class="login-title">AI Market</h1>
        <p class="login-subtitle">探索无界智能未来</p>
      </div>

      <!-- Login Mode Tabs -->
      <div class="login-tabs">
        <button
          :class="['tab-btn', { active: loginType === 'PASSWORD' }]"
          @click="switchLoginType('PASSWORD')"
        >
          密码登录
        </button>
        <button
          :class="['tab-btn', { active: loginType === 'SMS' }]"
          @click="switchLoginType('SMS')"
        >
          短信验证码登录
        </button>
      </div>

      <!-- Login Form -->
      <form class="login-form" @submit.prevent="handleLogin">
        <!-- Error Message -->
        <div v-if="errorMessage" class="error-message">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <line x1="12" y1="8" x2="12" y2="12"/>
            <line x1="12" y1="16" x2="12.01" y2="16"/>
          </svg>
          {{ errorMessage }}
        </div>

        <!-- Phone Input -->
        <div class="form-group">
          <label class="form-label">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="5" y="2" width="14" height="20" rx="2" ry="2"/>
              <line x1="12" y1="18" x2="12.01" y2="18"/>
            </svg>
            <span>手机号</span>
            <span class="label-required">（必填）</span>
          </label>
          <input
            v-model="form.phone"
            type="tel"
            class="form-input"
            placeholder="请输入11位手机号"
            maxlength="11"
            required
          >
          <p class="field-hint">仅支持中国大陆手机号，用于登录与找回密码</p>
        </div>

        <!-- Password Input (PASSWORD mode) -->
        <div v-if="loginType === 'PASSWORD'" class="form-group">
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
              placeholder="请输入密码"
              required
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
        </div>

        <!-- SMS Code Input (SMS mode) -->
        <div v-if="loginType === 'SMS'" class="form-group">
          <label class="form-label">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
              <path d="M7 11V7a5 5 0 0110 0v4"/>
            </svg>
            <span>验证码</span>
          </label>
          <div class="sms-code-row">
            <input
              v-model="form.code"
              type="text"
              class="form-input sms-input"
              placeholder="请输入6位验证码"
              maxlength="6"
              required
            >
            <button
              type="button"
              class="send-code-btn"
              :disabled="codeCountdown > 0"
              @click="handleSendCode"
            >
              {{ codeCountdown > 0 ? `${codeCountdown}s后重发` : '发送验证码' }}
            </button>
          </div>
        </div>

        <div class="form-options">
          <label class="checkbox-label">
            <input v-model="form.remember" type="checkbox" class="checkbox">
            <span>记住我</span>
          </label>
          <a href="#" class="forgot-link">忘记密码？</a>
        </div>

        <button type="submit" class="submit-btn" :disabled="loading">
          <span class="btn-text">{{ loading ? '登录中...' : '登 录' }}</span>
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

      <!-- Register Link -->
      <p class="register-link">
        还没有账号？
        <router-link to="/register" class="link">立即注册</router-link>
      </p>
    </div>

    <!-- Bottom Info -->
    <div class="bottom-info">
      <p>登录即表示同意 <a href="#" class="link">用户协议</a> 和 <a href="#" class="link">隐私政策</a></p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '@/stores'
import { authApi } from '@/shared/api'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const loginType = ref<'PASSWORD' | 'SMS'>('PASSWORD')
const showPassword = ref(false)
const loading = ref(false)
const errorMessage = ref('')
const codeCountdown = ref(0)
let countdownTimer: number | null = null

const form = reactive({
  phone: '',
  password: '',
  code: '',
  remember: false
})

const switchLoginType = (type: 'PASSWORD' | 'SMS') => {
  loginType.value = type
  errorMessage.value = ''
}

const handleSendCode = async () => {
  if (!form.phone.trim()) {
    errorMessage.value = '请输入手机号'
    return
  }
  if (!/^1\d{10}$/.test(form.phone.trim())) {
    errorMessage.value = '请输入正确的手机号'
    return
  }

  try {
    await authApi.sendCode(form.phone.trim())
    codeCountdown.value = 60
    // 清除之前的计时器
    if (countdownTimer) clearInterval(countdownTimer)
    countdownTimer = window.setInterval(() => {
      codeCountdown.value--
      if (codeCountdown.value <= 0) {
        if (countdownTimer) {
          clearInterval(countdownTimer)
          countdownTimer = null
        }
      }
    }, 1000)
  } catch (error: any) {
    errorMessage.value = error.response?.data?.message || error.message || '发送验证码失败'
  }
}

const handleLogin = async () => {
  errorMessage.value = ''

  // 表单验证
  if (!form.phone.trim()) {
    errorMessage.value = '请输入手机号'
    return
  }
  if (!/^1\d{10}$/.test(form.phone.trim())) {
    errorMessage.value = '请输入正确的手机号'
    return
  }

  if (loginType.value === 'PASSWORD') {
    if (!form.password) {
      errorMessage.value = '请输入密码'
      return
    }
  } else {
    if (!form.code) {
      errorMessage.value = '请输入验证码'
      return
    }
    if (form.code.length !== 6) {
      errorMessage.value = '请输入6位验证码'
      return
    }
  }

  loading.value = true
  try {
    await userStore.login({
      phone: form.phone.trim(),
      ...(loginType.value === 'PASSWORD'
        ? { password: form.password, loginType: 'PASSWORD' }
        : { code: form.code, loginType: 'SMS' }
      )
    })
  } catch (error: any) {
    errorMessage.value = error.response?.data?.message || error.message || '登录失败，请检查手机号和密码'
  } finally {
    loading.value = false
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
.login-container {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

/* Background */
.background-layer {
  position: absolute;
  inset: 0;
  background: url('/background.png') center/cover no-repeat;
  z-index: 0;
}

.background-overlay {
  position: absolute;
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
  position: absolute;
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

/* Login Card */
.login-card {
  position: relative;
  z-index: 10;
  width: 100%;
  max-width: 420px;
  padding: 48px 40px;
  margin: 20px;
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

.login-card::before {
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
.login-header {
  text-align: center;
  margin-bottom: 28px;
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

.login-title {
  font-size: 28px;
  font-weight: 700;
  background: linear-gradient(135deg, #fff 0%, rgba(255, 255, 255, 0.8) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin-bottom: 8px;
}

.login-subtitle {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

/* Login Mode Tabs */
.login-tabs {
  display: flex;
  margin-bottom: 28px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 10px;
  padding: 4px;
}

.tab-btn {
  flex: 1;
  height: 38px;
  border: none;
  border-radius: 8px;
  background: transparent;
  color: rgba(255, 255, 255, 0.5);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.tab-btn.active {
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.5), rgba(59, 130, 246, 0.4));
  color: #fff;
  font-weight: 500;
  box-shadow: 0 2px 12px rgba(139, 92, 246, 0.3);
}

.tab-btn:hover:not(.active) {
  color: rgba(255, 255, 255, 0.7);
}

/* Form */
.login-form {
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

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 8px;
}

.label-required {
  font-size: 12px;
  color: #F59E0B;
}

.field-hint {
  margin-top: 6px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.35);
  line-height: 1.4;
}

.form-input {
  width: 100%;
  height: 48px;
  padding: 0 16px;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: #fff;
  font-size: 15px;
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

/* SMS Code Row */
.sms-code-row {
  display: flex;
  gap: 12px;
}

.sms-input {
  flex: 1;
}

.send-code-btn {
  height: 48px;
  padding: 0 16px;
  white-space: nowrap;
  min-width: 110px;
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.3), rgba(59, 130, 246, 0.2));
  border: 1px solid rgba(139, 92, 246, 0.3);
  border-radius: 12px;
  color: #8B5CF6;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s ease;
}

.send-code-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.5), rgba(59, 130, 246, 0.3));
  color: #A78BFA;
}

.send-code-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* Form Options */
.form-options {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
}

.checkbox {
  width: 18px;
  height: 18px;
  accent-color: #8B5CF6;
  cursor: pointer;
}

.forgot-link {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  text-decoration: none;
  transition: color 0.3s;
}

.forgot-link:hover {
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

.submit-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(139, 92, 246, 0.4);
}

.submit-btn:active {
  transform: translateY(0);
}

.submit-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
  transform: none;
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

/* Register Link */
.register-link {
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
  position: absolute;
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
