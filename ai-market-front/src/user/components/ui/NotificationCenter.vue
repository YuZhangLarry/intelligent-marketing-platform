<template>
  <div class="notification-center" ref="containerRef">
    <!-- 通知铃铛 -->
    <div class="notification-bell" @click="togglePanel">
      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
        <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
      </svg>
      <span v-if="unreadCount > 0" class="badge">{{ unreadCount > 99 ? '99+' : unreadCount }}</span>
    </div>

    <!-- 通知面板 -->
    <Transition name="fade">
      <div v-if="isOpen" class="notification-panel">
        <div class="panel-header">
          <h3 class="panel-title">消息通知</h3>
          <button class="mark-all-btn" @click="markAllAsRead" v-if="hasNotifications">
            全部已读
          </button>
        </div>

        <div class="panel-content">
          <div v-if="!hasNotifications" class="empty-state">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M18 8A6 6 0 0 0 6 8c0 7-3 9-3 9h18s-3-2-3-9"/>
              <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
            </svg>
            <p>暂无通知</p>
          </div>

          <div v-else class="notification-list">
            <div
              v-for="item in notifications"
              :key="item.id"
              class="notification-item"
              :class="{ unread: !item.isRead }"
              @click="handleClick(item)"
            >
              <div class="item-icon" :class="`type-${item.type}`">
                <svg v-if="item.type === 1" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <line x1="12" y1="16" x2="12" y2="12"/>
                  <line x1="12" y1="8" x2="12.01" y2="8"/>
                </svg>
                <svg v-else-if="item.type === 4" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="12" cy="12" r="10"/>
                  <polyline points="12 6 12 12 16 14"/>
                </svg>
                <svg v-else-if="item.type === 3" width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="9" cy="21" r="1"/>
                  <circle cx="20" cy="21" r="1"/>
                  <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/>
                </svg>
                <svg v-else width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                </svg>
              </div>
              <div class="item-content">
                <div class="item-header">
                  <span class="item-title">{{ item.title }}</span>
                  <span class="item-type">{{ item.typeName }}</span>
                </div>
                <p class="item-text">{{ item.content }}</p>
                <span class="item-time">{{ formatTime(item.createdAt) }}</span>
              </div>
              <div class="item-actions">
                <button
                  v-if="!item.isRead"
                  class="action-btn"
                  @click.stop="markAsRead(item.id)"
                  title="标记已读"
                >
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="20 6 9 17 4 12"/>
                  </svg>
                </button>
                <button
                  class="action-btn delete"
                  @click.stop="deleteNotification(item.id)"
                  title="删除"
                >
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="3 6 5 6 21 6"/>
                    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                  </svg>
                </button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { notificationApi } from '@/shared/api'

// 简单的 Toast 提示
const showToast = (message: string, type: 'success' | 'error' = 'success') => {
  const toast = document.createElement('div')
  toast.textContent = message
  toast.style.cssText = `
    position: fixed;
    top: 20px;
    left: 50%;
    transform: translateX(-50%);
    padding: 12px 24px;
    background: ${type === 'success' ? 'rgba(16, 185, 129, 0.9)' : 'rgba(239, 68, 68, 0.9)'};
    color: white;
    border-radius: 8px;
    font-size: 14px;
    z-index: 10000;
    box-shadow: 0 4px 12px rgba(0,0,0,0.15);
    animation: slideIn 0.3s ease;
  `
  document.body.appendChild(toast)
  setTimeout(() => {
    toast.style.animation = 'slideOut 0.3s ease'
    setTimeout(() => toast.remove(), 300)
  }, 2000)
}

// 添加动画样式
if (!document.getElementById('toast-animations')) {
  const style = document.createElement('style')
  style.id = 'toast-animations'
  style.textContent = `
    @keyframes slideIn {
      from { opacity: 0; transform: translateX(-50%) translateY(-20px); }
      to { opacity: 1; transform: translateX(-50%) translateY(0); }
    }
    @keyframes slideOut {
      from { opacity: 1; transform: translateX(-50%) translateY(0); }
      to { opacity: 0; transform: translateX(-50%) translateY(-20px); }
    }
  `
  document.head.appendChild(style)
}

interface Notification {
  id: number
  type: number
  typeName: string
  title: string
  content: string
  linkUrl?: string
  linkType?: string
  isRead: boolean
  createdAt: string
}

const isOpen = ref(false)
const loading = ref(false)
const notifications = ref<Notification[]>([])
const unreadCount = ref(0)
const containerRef = ref<HTMLElement>()

const hasNotifications = computed(() => notifications.value.length > 0)

// 获取通知列表
const fetchNotifications = async () => {
  loading.value = true
  try {
    const result = await notificationApi.getList({ page: 1, size: 10 }) as any
    if (result.code === 200) {
      notifications.value = result.data.records || []
    }
  } catch (error) {
    console.error('获取通知失败:', error)
  } finally {
    loading.value = false
  }
}

// 获取未读数量
const fetchUnreadCount = async () => {
  try {
    const result = await notificationApi.getUnreadCount() as any
    if (result.code === 200) {
      unreadCount.value = result.data || 0
    }
  } catch (error) {
    console.error('获取未读数量失败:', error)
  }
}

// 标记已读
const markAsRead = async (id?: number) => {
  try {
    let result
    if (id) {
      result = await notificationApi.markAsRead(id) as any
    } else {
      result = await notificationApi.markAllAsRead() as any
    }

    if (result.code === 200) {
      if (id) {
        const item = notifications.value.find(n => n.id === id)
        if (item) item.isRead = true
        unreadCount.value = Math.max(0, unreadCount.value - 1)
      } else {
        notifications.value.forEach(n => n.isRead = true)
        unreadCount.value = 0
      }
    }
  } catch (error) {
    console.error('标记已读失败:', error)
  }
}

// 标记全部已读
const markAllAsRead = async () => {
  await markAsRead()
  showToast('已全部标记为已读')
}

// 删除通知
const deleteNotification = async (id: number) => {
  try {
    const result = await notificationApi.delete(id) as any
    if (result.code === 200) {
      notifications.value = notifications.value.filter(n => n.id !== id)
      const item = notifications.value.find(n => n.id === id)
      if (item && !item.isRead) {
        unreadCount.value = Math.max(0, unreadCount.value - 1)
      }
      showToast('已删除')
    }
  } catch (error) {
    console.error('删除失败:', error)
  }
}

// 点击通知
const handleClick = (item: Notification) => {
  if (!item.isRead) {
    markAsRead(item.id)
  }
  if (item.linkUrl) {
    if (item.linkType === 'route') {
      // 路由跳转
      window.location.href = item.linkUrl
    } else if (item.linkType === 'url') {
      window.open(item.linkUrl, '_blank')
    }
  }
}

// 切换面板
const togglePanel = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    fetchNotifications()
  }
}

// 格式化时间
const formatTime = (timeStr: string) => {
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const minutes = Math.floor(diff / 60000)
  const hours = Math.floor(diff / 3600000)
  const days = Math.floor(diff / 86400000)

  if (minutes < 1) return '刚刚'
  if (minutes < 60) return `${minutes}分钟前`
  if (hours < 24) return `${hours}小时前`
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString()
}

// 点击外部关闭
const handleClickOutside = (e: MouseEvent) => {
  if (containerRef.value && !containerRef.value.contains(e.target as Node)) {
    isOpen.value = false
  }
}

onMounted(() => {
  fetchUnreadCount()
  document.addEventListener('click', handleClickOutside)
  // 定时刷新未读数量
  const timer = setInterval(fetchUnreadCount, 30000)
  onBeforeUnmount(() => {
    clearInterval(timer)
    document.removeEventListener('click', handleClickOutside)
  })
})
</script>

<style scoped>
.notification-center {
  position: relative;
}

.notification-bell {
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  border-radius: 10px;
  cursor: pointer;
  color: rgba(255, 255, 255, 0.7);
  transition: all 0.2s;
}

.notification-bell:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.badge {
  position: absolute;
  top: 4px;
  right: 4px;
  min-width: 16px;
  height: 16px;
  padding: 0 4px;
  background: linear-gradient(135deg, #EF4444, #F59E0B);
  border-radius: 8px;
  font-size: 10px;
  font-weight: 600;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  line-height: 1;
}

.notification-panel {
  position: absolute;
  top: 50px;
  right: 0;
  width: 380px;
  background: rgba(30, 30, 50, 0.95);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.3);
  overflow: hidden;
  z-index: 1000;
}

.panel-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.panel-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.mark-all-btn {
  padding: 6px 12px;
  background: rgba(245, 158, 11, 0.2);
  border: none;
  border-radius: 6px;
  color: #F59E0B;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.mark-all-btn:hover {
  background: rgba(245, 158, 11, 0.3);
}

.panel-content {
  max-height: 400px;
  overflow-y: auto;
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: rgba(255, 255, 255, 0.4);
}

.empty-state svg {
  margin-bottom: 16px;
  opacity: 0.5;
}

.notification-list {
  padding: 8px 0;
}

.notification-item {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  padding: 14px 20px;
  cursor: pointer;
  transition: background 0.2s;
}

.notification-item:hover {
  background: rgba(255, 255, 255, 0.03);
}

.notification-item.unread {
  background: rgba(245, 158, 11, 0.05);
}

.item-icon {
  flex-shrink: 0;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  color: #fff;
}

.item-icon.type-1 { background: linear-gradient(135deg, #3B82F6, #6366F1); }
.item-icon.type-2 { background: linear-gradient(135deg, #F59E0B, #EF4444); }
.item-icon.type-3 { background: linear-gradient(135deg, #10B981, #34D399); }
.item-icon.type-4 { background: linear-gradient(135deg, #8B5CF6, #A78BFA); }
.item-icon.type-5 { background: linear-gradient(135deg, #EC4899, #F43F5E); }

.item-content {
  flex: 1;
  min-width: 0;
}

.item-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 4px;
}

.item-title {
  font-size: 14px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.9);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.item-type {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
  flex-shrink: 0;
  margin-left: 8px;
}

.item-text {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin: 0 0 4px;
}

.item-time {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
}

.item-actions {
  display: flex;
  gap: 4px;
  opacity: 0;
  transition: opacity 0.2s;
}

.notification-item:hover .item-actions {
  opacity: 1;
}

.action-btn {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 6px;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.action-btn.delete:hover {
  background: rgba(239, 68, 68, 0.2);
  color: #EF4444;
}

.panel-footer {
  padding: 12px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

.view-all-btn {
  width: 100%;
  padding: 10px;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.view-all-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

/* 滚动条样式 */
.panel-content::-webkit-scrollbar {
  width: 4px;
}

.panel-content::-webkit-scrollbar-track {
  background: transparent;
}

.panel-content::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
}

.panel-content::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* 动画 */
.fade-enter-active,
.fade-leave-active {
  transition: all 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
