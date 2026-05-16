<template>
  <div class="admin-layout">
    <!-- Sidebar -->
    <aside class="admin-sidebar">
      <div class="sidebar-header">
        <div class="admin-logo">
          <svg viewBox="0 0 48 48" fill="none">
            <circle cx="24" cy="24" r="20" :stroke="gradientId" stroke-width="2"/>
            <path :fill="gradientId" d="M24 14 L28 22 L36 23 L30 29 L31 37 L24 33 L17 37 L18 29 L12 23 L20 22 Z"/>
            <defs>
              <linearGradient :id="gradientId" x1="0%" y1="0%" x2="100%" y2="100%">
                <stop offset="0%" stop-color="#F59E0B"/>
                <stop offset="100%" stop-color="#EF4444"/>
              </linearGradient>
            </defs>
          </svg>
        </div>
        <h1 class="sidebar-title">管理后台</h1>
      </div>

      <nav class="sidebar-nav">
        <router-link
          v-for="item in menuItems"
          :key="item.name"
          :to="`/admin/${item.path}`"
          class="nav-item"
          :class="{ active: isActive(item.path) }"
        >
          <component :is="item.icon" class="nav-icon" />
          <span class="nav-label">{{ item.label }}</span>
        </router-link>
      </nav>

    </aside>

    <!-- Main Content -->
    <div class="admin-main">
      <!-- Header -->
      <header class="admin-header">
        <div class="header-left">
          <h2 class="page-title">{{ currentPageTitle }}</h2>
        </div>
        <div class="header-right">
          <button class="header-btn notification-bell-btn" title="通知" @click="goToNotifications">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M18 8A6 6 0 006 8c0 7-3 9-3 9h18s-3-2-3-9"/>
              <path d="M13.73 21a2 2 0 01-3.46 0"/>
            </svg>
            <span v-if="unreadCount > 0" class="notification-badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
          </button>
          <div class="header-divider"></div>
          <div class="user-info">
            <div class="user-avatar">{{ userAvatarInitial }}</div>
            <span class="user-name">{{ userStore.displayName || '管理员' }}</span>
          </div>
          <button class="logout-btn" @click="handleLogout" title="退出登录">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M9 21H5a2 2 0 01-2-2V5a2 2 0 012-2h4"/>
              <polyline points="16 17 21 12 16 7"/>
              <line x1="21" y1="12" x2="9" y2="12"/>
            </svg>
          </button>
        </div>
      </header>

      <!-- Content -->
      <main class="admin-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed, defineComponent, h, ref, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/user/stores/user'
import { useConfirm } from '@/shared/composables/useConfirm'
import { notificationApi } from '@/shared/api'

const { confirm } = useConfirm()
const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

// 未读通知数量
const unreadCount = ref(0)
let unreadTimer: ReturnType<typeof setInterval> | null = null

const fetchUnreadCount = async () => {
  try {
    const res = await notificationApi.getUnreadCount()
    unreadCount.value = (res as any).data ?? 0
  } catch {
    // 静默失败
  }
}

const goToNotifications = () => {
  router.push('/admin/notifications')
}

onMounted(() => {
  fetchUnreadCount()
  unreadTimer = setInterval(fetchUnreadCount, 30000)
})

onUnmounted(() => {
  if (unreadTimer) {
    clearInterval(unreadTimer)
    unreadTimer = null
  }
})

// 生成唯一的 gradient ID
const gradientId = computed(() => `admin-logo-gradient-${Math.random().toString(36).substring(2, 9)}`)

// 用户头像首字母
const userAvatarInitial = computed(() => {
  const name = userStore.displayName || 'A'
  return name.charAt(0).toUpperCase()
})

// 登出
const handleLogout = async () => {
  if (await confirm({ message: '确定要退出登录吗？', type: 'warning' })) {
    await userStore.logout()
  }
}

// Icon components using h function
const DashboardIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('rect', { x: 3, y: 3, width: 7, height: 7 }),
    h('rect', { x: 14, y: 3, width: 7, height: 7 }),
    h('rect', { x: 14, y: 14, width: 7, height: 7 }),
    h('rect', { x: 3, y: 14, width: 7, height: 7 })
  ])
})

const UsersIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('path', { d: 'M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2' }),
    h('circle', { cx: 9, cy: 7, r: 4 }),
    h('path', { d: 'M23 21v-2a4 4 0 00-3-3.87M16 3.13a4 4 0 010 7.75' })
  ])
})

const OrdersIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('path', { d: 'M9 5H7a2 2 0 00-2 2v12a2 2 0 002 2h10a2 2 0 002-2V7a2 2 0 00-2-2h-2' }),
    h('rect', { x: 9, y: 3, width: 6, height: 4, rx: 1 })
  ])
})

const ProductsIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('path', { d: 'M6 2L3 6v14a2 2 0 002 2h14a2 2 0 002-2V6l-3-4z' }),
    h('line', { x1: 3, y1: 6, x2: 21, y2: 6 }),
    h('path', { d: 'M16 10a4 4 0 01-8 0' })
  ])
})

const ContentIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('path', { d: 'M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z' }),
    h('polyline', { points: '14 2 14 8 20 8' }),
    h('line', { x1: 16, y1: 13, x2: 8, y2: 13 }),
    h('line', { x1: 16, y1: 17, x2: 8, y2: 17 }),
    h('line', { x1: 10, y1: 9, x2: 8, y2: 9 })
  ])
})

const SettingsIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('circle', { cx: 12, cy: 12, r: 3 }),
    h('path', { d: 'M12 1v6m0 6v6' }),
    h('path', { d: 'm1 12h6m6 0h6' }),
    h('path', { d: 'm4.93 4.93 4.24 4.24' }),
    h('path', { d: 'm14.83 14.83 4.24 4.24' }),
    h('path', { d: 'm4.93 19.07 4.24-4.24' }),
    h('path', { d: 'm14.83 9.17 4.24-4.24' })
  ])
})

const BotsIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('path', { d: 'M12 8V4H8' }),
    h('path', { d: 'M8 12h8' }),
    h('path', { d: 'M16 12h2' }),
    h('path', { d: 'M12 16H8' }),
    h('path', { d: 'M8 16H6' }),
    h('rect', { x: 4, y: 4, width: 16, height: 16, rx: 2 }),
    h('circle', { cx: 9, cy: 9, r: 1 }),
    h('circle', { cx: 15, cy: 15, r: 1 })
  ])
})

const ConfigIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('circle', { cx: 12, cy: 12, r: 3 }),
    h('path', { d: 'M12 1v6m0 6v6' }),
    h('path', { d: 'm1 12h6m6 0h6' }),
    h('path', { d: 'm4.93 4.93 4.24 4.24' }),
    h('path', { d: 'm14.83 14.83 4.24 4.24' }),
    h('path', { d: 'm4.93 19.07 4.24-4.24' }),
    h('path', { d: 'm14.83 9.17 4.24-4.24' })
  ])
})

const LogIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('path', { d: 'M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z' }),
    h('polyline', { points: '14 2 14 8 20 8' }),
    h('line', { x1: 16, y1: 13, x2: 8, y2: 13 }),
    h('line', { x1: 16, y1: 17, x2: 8, y2: 17 }),
    h('line', { x1: 10, y1: 9, x2: 8, y2: 9 })
  ])
})

const ChatIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('path', { d: 'M21 15a2 2 0 01-2 2H7l-4 4V5a2 2 0 012-2h14a2 2 0 012 2z' })
  ])
})

const AssetIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('rect', { x: 3, y: 3, width: 7, height: 7 }),
    h('rect', { x: 14, y: 3, width: 7, height: 7 }),
    h('rect', { x: 14, y: 14, width: 7, height: 7 }),
    h('rect', { x: 3, y: 14, width: 7, height: 7 })
  ])
})

const RoleIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('path', { d: 'M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2' }),
    h('circle', { cx: 9, cy: 7, r: 4 }),
    h('path', { d: 'M23 21v-2a4 4 0 00-3-3.87M16 3.13a4 4 0 010 7.75' })
  ])
})

const PermissionIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('rect', { x: 3, y: 11, width: 18, height: 11, rx: 2, ry: 2 }),
    h('path', { d: 'M7 11V7a5 5 0 0110 0v4' })
  ])
})

const NotificationIcon = defineComponent({
  render: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
    h('path', { d: 'M18 8A6 6 0 006 8c0 7-3 9-3 9h18s-3-2-3-9' }),
    h('path', { d: 'M13.73 21a2 2 0 01-3.46 0' })
  ])
})

const menuItems = [
  { name: 'dashboard', path: 'dashboard', label: '数据中心', icon: DashboardIcon },
  { name: 'bots', path: 'bots', label: '机器人管理', icon: BotsIcon },
  { name: 'users', path: 'users', label: '用户管理', icon: UsersIcon },
  { name: 'chats', path: 'chats', label: '对话管理', icon: ChatIcon },
  { name: 'assets', path: 'assets', label: '资产管理', icon: AssetIcon },
  { name: 'points', path: 'points', label: '积分记录', icon: OrdersIcon },
  { name: 'roles', path: 'roles', label: '角色管理', icon: RoleIcon },
  { name: 'permissions', path: 'permissions', label: '权限管理', icon: PermissionIcon },
  { name: 'notifications', path: 'notifications', label: '通知管理', icon: NotificationIcon },
  { name: 'logs', path: 'logs', label: '日志管理', icon: LogIcon },
  { name: 'config', path: 'config', label: '配置管理', icon: ConfigIcon }
]

const currentPageTitle = computed(() => {
  const found = menuItems.find(item => route.path.includes(item.path))
  return found?.label || '控制台'
})

const isActive = (path: string) => {
  return route.path.includes(path)
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  min-height: 100vh;
  background: #0a0a0a;
}

/* Sidebar */
.admin-sidebar {
  position: fixed;
  left: 0;
  top: 0;
  bottom: 0;
  width: 240px;
  background: linear-gradient(180deg, #1a1a2e 0%, #16162a 100%);
  border-right: 1px solid rgba(255, 255, 255, 0.05);
  display: flex;
  flex-direction: column;
}

.sidebar-header {
  padding: 24px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.admin-logo {
  width: 40px;
  height: 40px;
  margin: 0 auto 12px;
}

.admin-logo svg {
  width: 100%;
  height: 100%;
}

.sidebar-title {
  font-size: 16px;
  font-weight: 600;
  text-align: center;
  color: #fff;
}

.sidebar-nav {
  flex: 1;
  padding: 16px 12px;
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 14px;
  color: rgba(255, 255, 255, 0.6);
  border-radius: 10px;
  text-decoration: none;
  transition: all 0.2s;
  margin-bottom: 4px;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.9);
}

.nav-item.active {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.2), rgba(239, 68, 68, 0.2));
  color: #F59E0B;
}

.nav-icon {
  flex-shrink: 0;
}

.nav-label {
  font-size: 14px;
}

/* Main Content */
.admin-main {
  flex: 1;
  margin-left: 240px;
  display: flex;
  flex-direction: column;
}

/* Header */
.admin-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  background: rgba(26, 26, 46, 0.8);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.header-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  transition: all 0.2s;
}

.header-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.notification-bell-btn {
  position: relative;
}

.notification-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #EF4444;
  border-radius: 9px;
  font-size: 11px;
  font-weight: 600;
  color: #fff;
  line-height: 1;
  pointer-events: none;
}

.header-divider {
  width: 1px;
  height: 24px;
  background: rgba(255, 255, 255, 0.1);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border-radius: 8px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.user-name {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.logout-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(239, 68, 68, 0.1);
  border: none;
  border-radius: 8px;
  color: #EF4444;
  cursor: pointer;
  transition: all 0.2s;
}

.logout-btn:hover {
  background: rgba(239, 68, 68, 0.2);
}

/* Content */
.admin-content {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
}
</style>
