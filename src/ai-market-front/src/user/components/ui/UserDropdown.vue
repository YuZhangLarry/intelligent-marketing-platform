<template>
  <div class="user-header">
    <!-- 通知中心 -->
    <NotificationCenter />

    <!-- 用户下拉 -->
    <div class="user-dropdown" @mouseenter="showDropdown = true" @mouseleave="showDropdown = false">
    <!-- 头像 -->
    <div class="user-avatar" :class="{ active: showDropdown }" @click="handleAvatarClick">
      <img :src="userInfo.avatar" :alt="userInfo.name">
      <div v-if="userInfo.online" class="online-indicator"></div>
    </div>

    <!-- 下拉菜单 -->
    <Transition name="dropdown">
      <div v-if="showDropdown" class="dropdown-menu">
        <!-- 用户信息卡片 -->
        <div class="user-card">
          <div class="user-avatar-large">
            <img :src="userInfo.avatar" :alt="userInfo.name">
          </div>
          <div class="user-basic">
            <h4 class="user-name">{{ userInfo.name }}</h4>
            <p class="user-company" v-if="userInfo.company">{{ userInfo.company }}</p>
            <p class="user-id" v-else>@{{ userInfo.username }}</p>
          </div>
          <div class="user-stats">
            <div class="stat-item">
              <span class="stat-value">{{ userInfo.points }}</span>
              <span class="stat-label">积分</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-value">{{ userInfo.projects }}</span>
              <span class="stat-label">项目</span>
            </div>
            <div class="stat-divider"></div>
            <div class="stat-item">
              <span class="stat-value">{{ formatDate(userInfo.joinDate) }}</span>
              <span class="stat-label">加入时间</span>
            </div>
          </div>
        </div>

        <!-- 菜单列表 -->
        <div class="dropdown-list">
          <div class="menu-item" @click="handleMenuClick('profile')">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
              <circle cx="12" cy="7" r="4"/>
            </svg>
            <span>工作台</span>
          </div>
          <div class="menu-item" @click="handleMenuClick('settings')">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="3"/>
              <path d="M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 .33-1.82 1.65 1.65 0 0 0-1.51-1H3a2 2 0 0 1-2-2 2 2 0 0 1 2-2h.09A1.65 1.65 0 0 0 4.6 9a1.65 1.65 0 0 0-.33-1.82l-.06-.06a2 2 0 0 1 0-2.83 2 2 0 0 1 2.83 0l.06.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z"/>
            </svg>
            <span>账号设置</span>
          </div>
          <div class="menu-divider"></div>
          <div class="menu-item" @click="handleMenuClick('orders')">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="9" cy="21" r="1"/>
              <circle cx="20" cy="21" r="1"/>
              <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/>
            </svg>
            <span>订单记录</span>
          </div>
          <div class="menu-item" @click="handleMenuClick('wallet')">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 12V7H5a2 2 0 0 1 0-4h14v4"/>
              <path d="M3 5v14a2 2 0 0 0 2 2h16v-5"/>
              <path d="M18 12a2 2 0 0 0 0 4h4a2 2 0 0 0 0-4h-4z"/>
            </svg>
            <span>我的钱包</span>
          </div>
          <div class="menu-item" @click="handleMenuClick('team')">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
              <circle cx="9" cy="7" r="4"/>
              <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
              <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
            </svg>
            <span>团队管理</span>
          </div>
          <div class="menu-item" @click="handleMenuClick('help')">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <path d="M9.09 9a3 3 0 0 1 5.83 1c0 2-3 3-3 3"/>
              <line x1="12" y1="17" x2="12.01" y2="17"/>
            </svg>
            <span>帮助中心</span>
          </div>
          <div class="menu-divider"></div>
          <div class="menu-item danger" @click="handleMenuClick('logout')">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 21H5a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h4"/>
              <polyline points="16 17 21 12 16 7"/>
              <line x1="21" y1="12" x2="9" y2="12"/>
            </svg>
            <span>退出登录</span>
          </div>
        </div>
      </div>
    </Transition>
  </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores'
import NotificationCenter from './NotificationCenter.vue'

const router = useRouter()
const userStore = useUserStore()

interface UserInfo {
  name: string
  username: string
  company?: string
  avatar: string
  points: number
  projects: number
  joinDate: string
  online: boolean
  vipLevel: string
}

const props = defineProps<{
  userInfo?: UserInfo
}>()

const emit = defineEmits<{
  'menu-click': [action: string]
}>()

const showDropdown = ref(false)

// 从userStore获取真实数据，如果没有props传入
const userInfo = computed(() => {
  if (props.userInfo) {
    return props.userInfo
  }
  // 使用userStore的数据
  const storeUserInfo = userStore.userInfo
  const storePoints = userStore.pointsInfo

  return {
    name: userStore.displayName || '用户',
    username: storeUserInfo?.username || 'user',
    avatar: userStore.userAvatar,
    points: storePoints?.balance || 0,
    projects: 0, // 暂无项目API
    joinDate: storeUserInfo?.lastLoginAt ? new Date(storeUserInfo.lastLoginAt).toISOString().slice(0, 7) : new Date().toISOString().slice(0, 7),
    online: true,
    vipLevel: '普通会员'
  }
})

const formatDate = (dateStr: string) => {
  if (!dateStr) return '今年'
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now.getFullYear() - date.getFullYear()
  if (diff === 0) return '今年'
  if (diff === 1) return '去年'
  return `${date.getFullYear()}年`
}

// 组件挂载时获取积分信息
onMounted(async () => {
  if (userStore.isLoggedIn) {
    await userStore.getPointsInfo()
  }
})

const handleAvatarClick = () => {
  router.push('/profile')
}

const handleMenuClick = async (action: string) => {
  showDropdown.value = false
  emit('menu-click', action)

  switch (action) {
    case 'profile':
      router.push('/profile')
      break
    case 'settings':
      router.push('/profile?tab=settings')
      break
    case 'orders':
      // TODO: 导航到订单页
      break
    case 'wallet':
      router.push('/recharge')
      break
    case 'team':
      // TODO: 导航到团队管理
      break
    case 'logout':
      await userStore.logout()
      break
  }
}
</script>

<script lang="ts">
export default {
  emits: ['menu-click']
}
</script>

<style scoped>
.user-dropdown {
  position: relative;
}

.user-avatar {
  position: relative;
  width: 48px;
  height: 48px;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid rgba(255, 255, 255, 0.1);
  cursor: pointer;
  transition: all 0.3s;
}

.user-avatar:hover,
.user-avatar.active {
  border-color: #3B82F6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.2);
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.online-indicator {
  position: absolute;
  bottom: 2px;
  right: 2px;
  width: 10px;
  height: 10px;
  background: #10B981;
  border: 2px solid #111;
  border-radius: 50%;
}

/* 下拉菜单 */
.dropdown-menu {
  position: absolute;
  top: calc(100% + 12px);
  right: 0;
  width: 280px;
  background: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  overflow: hidden;
  box-shadow: 0 10px 40px rgba(0, 0, 0, 0.5);
  z-index: 1000;
}

/* 用户信息卡片 */
.user-card {
  padding: 20px;
  background: rgba(59, 130, 246, 0.05);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.user-avatar-large {
  width: 60px;
  height: 60px;
  margin: 0 auto 12px;
  border-radius: 50%;
  overflow: hidden;
  border: 3px solid rgba(59, 130, 246, 0.3);
}

.user-avatar-large img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.user-basic {
  text-align: center;
  margin-bottom: 16px;
}

.user-name {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.user-company {
  font-size: 13px;
  color: #3B82F6;
}

.user-id {
  font-size: 13px;
  color: #999;
}

.user-stats {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 18px;
  font-weight: 700;
  color: #fff;
}

.stat-label {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.stat-divider {
  width: 1px;
  height: 24px;
  background: rgba(255, 255, 255, 0.1);
}

/* 菜单列表 */
.dropdown-list {
  padding: 8px 0;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 20px;
  color: #ccc;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
}

.menu-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
}

.menu-item svg {
  flex-shrink: 0;
  color: #999;
}

.menu-item:hover svg {
  color: #fff;
}

.menu-item.danger {
  color: #EF4444;
}

.menu-item.danger:hover {
  background: rgba(239, 68, 68, 0.1);
  color: #EF4444;
}

.menu-item.danger svg {
  color: #EF4444;
}

.menu-divider {
  height: 1px;
  background: rgba(255, 255, 255, 0.05);
  margin: 8px 0;
}

/* 过渡动画 */
.dropdown-enter-active,
.dropdown-leave-active {
  transition: all 0.2s ease;
}

.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

.dropdown-enter-to,
.dropdown-leave-from {
  opacity: 1;
  transform: translateY(0);
}

/* 用户头部容器 */
.user-header {
  display: flex;
  align-items: center;
  gap: 12px;
}
</style>

