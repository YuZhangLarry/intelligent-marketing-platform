<template>
  <div class="chats-page">
    <div class="page-header">
      <h2 class="page-title">对话管理</h2>
      <div class="stats-cards">
        <div class="stat-card">
          <div class="stat-value">{{ stats.totalMessages }}</div>
          <div class="stat-label">总消息数</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ stats.todayMessages }}</div>
          <div class="stat-label">今日消息</div>
        </div>
        <div class="stat-card">
          <div class="stat-value">{{ stats.todayActiveUsers }}</div>
          <div class="stat-label">今日活跃</div>
        </div>
      </div>
    </div>

    <!-- 筛选条件 -->
    <div class="filter-bar">
      <div class="filter-group">
        <input
          v-model="filters.keyword"
          type="text"
          class="filter-input"
          placeholder="搜索内容..."
          @input="handleSearch"
        >
      </div>
      <div class="filter-group">
        <input
          v-model="filters.username"
          type="text"
          class="filter-input"
          placeholder="用户名/手机号"
          @input="handleSearch"
        >
      </div>
      <div class="filter-group">
        <select v-model="filters.role" class="filter-select" @change="loadData">
          <option value="">全部角色</option>
          <option value="USER">用户</option>
          <option value="ASSISTANT">AI助手</option>
          <option value="SYSTEM">系统</option>
        </select>
      </div>
      <div class="filter-group">
        <input
          v-model="filters.startDate"
          type="date"
          class="filter-input"
          placeholder="开始日期"
          min="2020-01-01"
          @change="loadData"
        >
      </div>
      <span class="filter-separator">至</span>
      <div class="filter-group">
        <input
          v-model="filters.endDate"
          type="date"
          class="filter-input"
          placeholder="结束日期"
          min="2020-01-01"
          @change="loadData"
        >
      </div>
      <button class="filter-btn" @click="resetFilters">重置</button>
    </div>

    <!-- 消息列表 -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <span>加载中...</span>
    </div>

    <div v-else class="chat-list">
      <div
        v-for="chat in chatList"
        :key="chat.id"
        class="chat-item"
        :class="{ 'user-message': chat.role === 'USER', 'ai-message': chat.role === 'ASSISTANT' }"
      >
        <div class="chat-header">
          <div class="chat-meta">
            <span class="chat-role" :class="chat.role.toLowerCase()">
              {{ chat.role === 'USER' ? '用户' : chat.role === 'ASSISTANT' ? 'AI助手' : '系统' }}
            </span>
            <span v-if="chat.username" class="chat-user">{{ chat.username }}</span>
            <span v-else class="chat-user">用户 #{{ chat.userId }}</span>
            <span class="chat-time">{{ chat.createdAt }}</span>
          </div>
          <div v-if="chat.tokens" class="chat-tokens">{{ chat.tokens }} tokens</div>
        </div>
        <div class="chat-content">{{ chat.content }}</div>
      </div>

      <div v-if="chatList.length === 0" class="empty-state">
        <div class="empty-icon">💬</div>
        <p class="empty-text">暂无对话记录</p>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="total > 0" class="pagination">
      <button
        class="page-btn"
        :disabled="page === 0"
        @click="goToPage(page - 1)"
      >
        上一页
      </button>
      <span class="page-info">第 {{ page + 1 }} 页，共 {{ totalPages }} 页</span>
      <button
        class="page-btn"
        :disabled="page >= totalPages - 1"
        @click="goToPage(page + 1)"
      >
        下一页
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { adminChatApi } from '@/shared/api'

interface ChatMessage {
  id: number
  userId: number
  username?: string
  nickname?: string
  botId?: string
  content: string
  role: 'USER' | 'ASSISTANT' | 'SYSTEM'
  tokens?: number
  createdAt: string
}

interface ChatStats {
  totalMessages: number
  todayMessages: number
  totalUsers: number
  todayActiveUsers: number
}

// State
const loading = ref(false)
const chatList = ref<ChatMessage[]>([])
const total = ref(0)
const page = ref(0)
const size = ref(20)

const stats = ref<ChatStats>({
  totalMessages: 0,
  todayMessages: 0,
  totalUsers: 0,
  todayActiveUsers: 0
})

const filters = reactive({
  keyword: '',
  username: '',
  role: '',
  startDate: '',
  endDate: ''
})

// 计算总页数
const totalPages = computed(() => Math.ceil(total.value / size.value))

// 加载统计数据
const loadStats = async () => {
  try {
    const res = await adminChatApi.getStats() as any
    if (res.code === 200) {
      stats.value = res.data
    }
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

// 加载对话列表
const loadData = async () => {
  loading.value = true
  try {
    const params: Record<string, any> = {
      page: page.value,
      size: size.value
    }

    if (filters.username) params.username = filters.username
    if (filters.role) params.role = filters.role
    if (filters.keyword) params.keyword = filters.keyword
    if (filters.startDate) params.startDate = filters.startDate
    if (filters.endDate) params.endDate = filters.endDate

    const res = await adminChatApi.getPage(params) as any

    if (res.code === 200) {
      chatList.value = res.data.records
      total.value = res.data.total
    }
  } catch (error) {
    console.error('加载数据失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索防抖
let searchTimer: ReturnType<typeof setTimeout> | null = null
const handleSearch = () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    page.value = 0
    loadData()
  }, 500)
}

// 重置筛选
const resetFilters = () => {
  filters.keyword = ''
  filters.username = ''
  filters.role = ''
  filters.startDate = ''
  filters.endDate = ''
  page.value = 0
  loadData()
}

// 翻页
const goToPage = (newPage: number) => {
  page.value = newPage
  loadData()
}

onMounted(() => {
  loadStats()
  loadData()
})
</script>

<style scoped>
.chats-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
}

.stats-cards {
  display: flex;
  gap: 16px;
}

.stat-card {
  padding: 16px 20px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  text-align: center;
  min-width: 100px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #F59E0B;
}

.stat-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  margin-top: 4px;
}

/* Filter Bar */
.filter-bar {
  display: flex;
  gap: 12px;
  flex-wrap: wrap;
  padding: 16px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
}

.filter-group {
  display: flex;
  align-items: center;
}

.filter-separator {
  color: rgba(255, 255, 255, 0.3);
  font-size: 13px;
}

.filter-input,
.filter-select {
  padding: 8px 12px;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
  min-width: 140px;
}

.filter-input:focus,
.filter-select:focus {
  outline: none;
  border-color: rgba(245, 158, 11, 0.5);
}

.filter-select {
  cursor: pointer;
}

.filter-btn {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.filter-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

/* Loading */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: rgba(255, 255, 255, 0.5);
  gap: 16px;
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #F59E0B;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* Chat List */
.chat-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.chat-item {
  padding: 16px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  transition: all 0.2s;
}

.chat-item:hover {
  border-color: rgba(255, 255, 255, 0.1);
}

.chat-item.user-message {
  border-left: 3px solid #3B82F6;
}

.chat-item.ai-message {
  border-left: 3px solid #F59E0B;
}

.chat-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.chat-meta {
  display: flex;
  align-items: center;
  gap: 10px;
}

.chat-role {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  font-weight: 600;
  text-transform: uppercase;
}

.chat-role.user {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.chat-role.assistant {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.chat-role.system {
  background: rgba(107, 114, 128, 0.15);
  color: #6B7280;
}

.chat-user {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
}

.chat-time {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.chat-tokens {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  background: rgba(0, 0, 0, 0.2);
  padding: 2px 8px;
  border-radius: 4px;
}

.chat-content {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  line-height: 1.6;
  white-space: pre-wrap;
  word-break: break-word;
}

/* Empty */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-text {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
}

/* Pagination */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
  padding: 16px;
}

.page-btn {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}
</style>
