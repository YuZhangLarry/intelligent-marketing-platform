<template>
  <div class="admin-login">
    <!-- 六边形网格背景 -->
    <div class="hex-bg"></div>

    <!-- 扫描线效果 -->
    <div class="scanline"></div>

    <!-- 登录卡片 -->
    <div class="login-panel">
      <!-- 头部 -->
      <div class="panel-header">
        <div class="shield-icon">
          <svg viewBox="0 0 48 48" fill="none">
            <path d="M24 4L6 12V26C6 36 14 44 24 46C34 44 42 36 42 26V12L24 4Z" stroke="url(#shieldGrad)" stroke-width="2" fill="none"/>
            <path d="M20 26L23 29L29 21" stroke="url(#shieldGrad)" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
            <defs>
              <linearGradient id="shieldGrad" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="#F59E0B"/>
                <stop offset="100%" stop-color="#EF4444"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h1>管理后台</h1>
        <p>SYSTEM ADMINISTRATOR ACCESS</p>
      </div>

      <!-- 表单 -->
      <form @submit.prevent="handleLogin">
        <div v-if="errorMessage" class="alert-error">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <line x1="15" y1="9" x2="9" y2="15"/>
            <line x1="9" y1="9" x2="15" y2="15"/>
          </svg>
          {{ errorMessage }}
        </div>

        <div class="field">
          <label class="field-label">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 00-4-4H8a4 4 0 00-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
            管理员账号
          </label>
          <input
            v-model="form.username"
            type="text"
            class="field-input"
            :class="{ 'input-error': fieldErrors.username }"
            placeholder="请输入管理员账号"
            @blur="validateUsername"
          >
          <p v-if="fieldErrors.username" class="field-error">{{ fieldErrors.username }}</p>
        </div>

        <div class="field">
          <label class="field-label">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
              <path d="M7 11V7a5 5 0 0110 0v4"/>
            </svg>
            管理员密码
          </label>
          <div class="pwd-wrap">
            <input
              v-model="form.password"
              :type="showPwd ? 'text' : 'password'"
              class="field-input"
              :class="{ 'input-error': fieldErrors.password }"
              placeholder="请输入密码"
              @blur="validatePassword"
            >
            <button type="button" class="pwd-toggle" @click="showPwd = !showPwd">
              <svg v-if="!showPwd" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                <circle cx="12" cy="12" r="3"/>
              </svg>
              <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M17.94 17.94A10.07 10.07 0 0112 20c-7 0-11-8-11-8a18.45 18.45 0 015.06-5.94"/>
                <line x1="1" y1="1" x2="23" y2="23"/>
              </svg>
            </button>
          </div>
          <p v-if="fieldErrors.password" class="field-error">{{ fieldErrors.password }}</p>
        </div>

        <button type="submit" class="login-btn" :disabled="loading">
          <span class="btn-text">{{ loading ? '验证中...' : '登 录 后 台' }}</span>
          <span v-if="!loading" class="btn-decoration"></span>
        </button>
      </form>

      <!-- 底部 -->
      <div class="panel-footer">
        <span class="footer-dot"></span>
        SECURE CONNECTION · TLS 1.3
        <span class="footer-dot"></span>
      </div>
    </div>

    <!-- 角落装饰 -->
    <div class="corner-tl"></div>
    <div class="corner-tr"></div>
    <div class="corner-bl"></div>
    <div class="corner-br"></div>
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

const showPwd = ref(false)
const loading = ref(false)
const errorMessage = ref('')

const form = reactive({
  username: '',
  password: ''
})

const fieldErrors = reactive({
  username: '',
  password: ''
})

const validateUsername = () => {
  if (!form.username.trim()) {
    fieldErrors.username = '请输入管理员账号'
  } else if (form.username.length < 3) {
    fieldErrors.username = '账号至少3个字符'
  } else {
    fieldErrors.username = ''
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
}

const handleLogin = async () => {
  errorMessage.value = ''

  validateUsername()
  validatePassword()

  if (fieldErrors.username || fieldErrors.password) {
    errorMessage.value = '请修正表单中的错误'
    return
  }

  loading.value = true
  try {
    const response = await authApi.adminLogin({
      username: form.username,
      password: form.password
    }) as any

    if (response.code !== 200 || !response.data) {
      errorMessage.value = response.message || '登录失败'
      return
    }

    const { token, userId, username, nickname, avatar, roles } = response.data
    userStore.setToken(token)
    userStore.setUserInfo({ id: userId, username, nickname, avatar, roles: roles || [] })

    // 获取完整用户信息
    await userStore.getUserInfo()

    const redirect = (route.query.redirect as string) || '/admin/dashboard'
    router.push(redirect)
  } catch (error: any) {
    errorMessage.value = error.response?.data?.message || error.message || '登录失败，账号或密码错误'
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.admin-login {
  position: relative;
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #0a0e14;
  overflow: hidden;
}

/* ---- 六边形网格背景 ---- */
.hex-bg {
  position: absolute;
  inset: 0;
  opacity: 0.06;
  background-image:
    url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='56' height='96'%3E%3Cpath d='M28 0L56 16V48L28 64L0 48V16Z' fill='none' stroke='%23F59E0B' stroke-width='1'/%3E%3C/svg%3E");
  background-size: 56px 96px;
  animation: hexDrift 20s linear infinite;
}

@keyframes hexDrift {
  0% { transform: translateY(0); }
  100% { transform: translateY(-96px); }
}

/* ---- 扫描线 ---- */
.scanline {
  position: absolute;
  inset: 0;
  background: repeating-linear-gradient(
    0deg,
    transparent,
    transparent 2px,
    rgba(0, 0, 0, 0.04) 2px,
    rgba(0, 0, 0, 0.04) 4px
  );
  pointer-events: none;
  z-index: 2;
}

/* ---- 登录面板 ---- */
.login-panel {
  position: relative;
  z-index: 10;
  width: 420px;
  padding: 48px 44px 36px;
  background: rgba(15, 18, 25, 0.9);
  border: 1px solid rgba(245, 158, 11, 0.15);
}

.login-panel::before {
  content: '';
  position: absolute;
  inset: -1px;
  border: 1px solid rgba(245, 158, 11, 0.08);
  pointer-events: none;
}

/* ---- 面板头部 ---- */
.panel-header {
  text-align: center;
  margin-bottom: 40px;
}

.shield-icon {
  width: 56px;
  height: 56px;
  margin: 0 auto 20px;
}

.shield-icon svg {
  width: 100%;
  height: 100%;
}

.panel-header h1 {
  font-size: 22px;
  font-weight: 600;
  color: #e6e8ec;
  letter-spacing: 4px;
  margin-bottom: 10px;
}

.panel-header p {
  font-size: 11px;
  color: rgba(245, 158, 11, 0.5);
  letter-spacing: 5px;
}

/* ---- 消息 ---- */
.alert-error {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  margin-bottom: 24px;
  background: rgba(239, 68, 68, 0.08);
  border: 1px solid rgba(239, 68, 68, 0.25);
  color: #f87171;
  font-size: 13px;
}

/* ---- 字段 ---- */
.field {
  margin-bottom: 22px;
}

.field-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: rgba(245, 158, 11, 0.7);
  letter-spacing: 2px;
  text-transform: uppercase;
  margin-bottom: 10px;
}

.field-input {
  width: 100%;
  height: 46px;
  padding: 0 14px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  color: #e6e8ec;
  font-size: 14px;
  font-family: inherit;
  transition: border-color 0.25s, box-shadow 0.25s;
}

.field-input::placeholder {
  color: rgba(255, 255, 255, 0.2);
}

.field-input:focus {
  outline: none;
  border-color: rgba(245, 158, 11, 0.35);
  box-shadow: 0 0 0 1px rgba(245, 158, 11, 0.1);
}

.field-input.input-error {
  border-color: rgba(239, 68, 68, 0.4);
}

.field-error {
  margin-top: 8px;
  font-size: 12px;
  color: #f87171;
}

.pwd-wrap {
  position: relative;
}

.pwd-wrap .field-input {
  padding-right: 44px;
}

.pwd-toggle {
  position: absolute;
  right: 10px;
  top: 50%;
  transform: translateY(-50%);
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.3);
  cursor: pointer;
}

.pwd-toggle:hover {
  color: rgba(245, 158, 11, 0.6);
}

/* ---- 登录按钮 ---- */
.login-btn {
  position: relative;
  width: 100%;
  height: 48px;
  margin-top: 8px;
  background: transparent;
  border: 1px solid rgba(245, 158, 11, 0.3);
  color: rgba(245, 158, 11, 0.85);
  font-size: 14px;
  font-weight: 500;
  letter-spacing: 6px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s;
}

.login-btn:hover:not(:disabled) {
  background: rgba(245, 158, 11, 0.08);
  border-color: rgba(245, 158, 11, 0.5);
  color: #f59e0b;
  box-shadow: 0 0 40px rgba(245, 158, 11, 0.1);
}

.login-btn:active:not(:disabled) {
  transform: scale(0.98);
}

.login-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.btn-text {
  position: relative;
  z-index: 1;
}

.btn-decoration {
  position: absolute;
  inset: 0;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(245, 158, 11, 0.05) 25%,
    rgba(245, 158, 11, 0.1) 50%,
    rgba(245, 158, 11, 0.05) 75%,
    transparent 100%
  );
  animation: btnShine 3s ease-in-out infinite;
}

@keyframes btnShine {
  0% { transform: translateX(-100%); }
  100% { transform: translateX(100%); }
}

/* ---- 面板底部 ---- */
.panel-footer {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  margin-top: 36px;
  font-size: 10px;
  color: rgba(255, 255, 255, 0.15);
  letter-spacing: 3px;
}

.footer-dot {
  width: 3px;
  height: 3px;
  background: rgba(245, 158, 11, 0.3);
  border-radius: 50%;
}

/* ---- 四角装饰 ---- */
.corner-tl,
.corner-tr,
.corner-bl,
.corner-br {
  position: fixed;
  width: 80px;
  height: 80px;
  z-index: 5;
  pointer-events: none;
  opacity: 0.3;
}

.corner-tl {
  top: 20px;
  left: 20px;
  border-top: 1px solid rgba(245, 158, 11, 0.3);
  border-left: 1px solid rgba(245, 158, 11, 0.3);
}

.corner-tr {
  top: 20px;
  right: 20px;
  border-top: 1px solid rgba(245, 158, 11, 0.3);
  border-right: 1px solid rgba(245, 158, 11, 0.3);
}

.corner-bl {
  bottom: 20px;
  left: 20px;
  border-bottom: 1px solid rgba(245, 158, 11, 0.3);
  border-left: 1px solid rgba(245, 158, 11, 0.3);
}

.corner-br {
  bottom: 20px;
  right: 20px;
  border-bottom: 1px solid rgba(245, 158, 11, 0.3);
  border-right: 1px solid rgba(245, 158, 11, 0.3);
}
</style>
