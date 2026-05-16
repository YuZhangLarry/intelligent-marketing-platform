<template>
  <div class="admin-page">
    <div class="page-header">
      <div class="page-search">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/>
          <path d="m21 21-4.35-4.35"/>
        </svg>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索日志内容/用户..."
          @input="handleSearch"
        >
      </div>
      <div class="filter-tabs">
        <button
          v-for="tab in logTypeTabs"
          :key="tab.key"
          class="filter-tab"
          :class="{ active: logType === tab.key }"
          @click="logType = tab.key; loadData()"
        >
          {{ tab.label }}
        </button>
      </div>
      <div class="date-filter">
        <input v-model="startTime" type="datetime-local" class="date-input">
        <span class="date-separator">至</span>
        <input v-model="endTime" type="datetime-local" class="date-input">
        <button class="search-btn" @click="loadData()">查询</button>
      </div>
    </div>

    <!-- 统计卡片 -->
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #8B5CF6, #3B82F6);">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 16V8a2 2 0 00-1-1.73l-7-4a2 2 0 00-2 0l-7 4A2 2 0 003 8v8a2 2 0 001 1.73l7 4a2 2 0 002 0l7-4A2 2 0 0021 16z"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ total }}</span>
          <span class="stat-label">总日志数</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #10B981, #059669);">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M9 12l2 2 4-4m6 2a9 9 0 11-18 0 9 9 0 0118 0z"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ successCount }}</span>
          <span class="stat-label">成功操作</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #F59E0B, #EF4444);">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 9v2m0 4h.01m-6.938 4h13.856c1.54 0 2.502-1.667 1.732-3L13.732 4c-.77-1.333-2.694-1.333-3.464 0L3.34 16c-.77 1.333.192 3 1.732 3z"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ errorCount }}</span>
          <span class="stat-label">错误日志</span>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #06B6D4, #3B82F6);">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 4.354a4 4 0 110 5.292M15 21H3v-1a6 6 0 0112 0v1zm0 0h6v-1a6 6 0 00-9-5.197M13 7a4 4 0 11-8 0 4 4 0 018 0z"/>
          </svg>
        </div>
        <div class="stat-info">
          <span class="stat-value">{{ uniqueUsers }}</span>
          <span class="stat-label">活跃用户</span>
        </div>
      </div>
    </div>

    <div class="table-card">
      <div v-if="loading" class="loading-state">
        <div class="spinner"></div>
        <span>加载中...</span>
      </div>
      <table v-else class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>用户</th>
            <th>{{ logType === 'login' ? '登录类型' : '操作类型' }}</th>
            <th>{{ logType === 'login' ? '位置' : '操作描述' }}</th>
            <th>IP地址</th>
            <th>状态</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="logs.length === 0">
            <td colspan="8" class="empty-state">
              <div class="empty-content">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                </svg>
                <p>暂无日志记录</p>
              </div>
            </td>
          </tr>
          <tr v-for="log in logs" :key="log.id">
            <td class="log-id">{{ log.id }}</td>
            <td>
              <div class="user-info">
                <div class="user-avatar" :style="{ background: getAvatarColor(log.username) }">
                  {{ log.username?.charAt(0) || '?' }}
                </div>
                <span>{{ log.username || '-' }}</span>
              </div>
            </td>
            <td>
              <span v-if="logType === 'login'" class="type-badge login">{{ getLoginTypeLabel(log.loginType) }}</span>
              <span v-else class="type-badge operation">{{ log.operationType || '-' }}</span>
            </td>
            <td class="description">
              <span v-if="logType === 'login'">{{ log.location || '-' }}</span>
              <span v-else>{{ log.description || '-' }}</span>
            </td>
            <td class="ip">{{ log.ipAddress }}</td>
            <td>
              <span class="status-badge" :class="log.status === 1 ? 'success' : 'error'">
                {{ log.status === 1 ? '成功' : '失败' }}
              </span>
            </td>
            <td class="time">{{ formatTime(log.createdAt) }}</td>
            <td>
              <button class="action-btn" @click="handleViewDetail(log)">详情</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination" v-if="totalPages > 1">
      <button class="page-btn" :disabled="currentPage === 1" @click="changePage(currentPage - 1)">
        上一页
      </button>
      <span class="page-info">第 {{ currentPage }} 页，共 {{ totalPages }} 页 ({{ total }} 条)</span>
      <button class="page-btn" :disabled="currentPage === totalPages" @click="changePage(currentPage + 1)">
        下一页
      </button>
    </div>

    <!-- 详情对话框 -->
    <div v-if="showDetailDialog" class="dialog-overlay" @click.self="showDetailDialog = false">
      <div class="dialog-card">
        <div class="dialog-header">
          <h3>{{ logType === 'login' ? '登录日志详情' : '操作日志详情' }}</h3>
          <button class="close-btn" @click="showDetailDialog = false">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18"/>
              <line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
          </button>
        </div>
        <div class="dialog-body" v-if="selectedLog">
          <div class="detail-row">
            <span class="label">日志ID</span>
            <span class="value">{{ selectedLog.id }}</span>
          </div>
          <div class="detail-row">
            <span class="label">用户</span>
            <span class="value">{{ selectedLog.username || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">用户ID</span>
            <span class="value">{{ selectedLog.userId || '-' }}</span>
          </div>
          <div v-if="logType === 'login'" class="detail-row">
            <span class="label">登录类型</span>
            <span class="value type-badge login">{{ getLoginTypeLabel(selectedLog.loginType) }}</span>
          </div>
          <div v-else>
            <div class="detail-row">
              <span class="label">操作类型</span>
              <span class="value">{{ selectedLog.operationType || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="label">模块</span>
              <span class="value">{{ selectedLog.module || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="label">请求方法</span>
              <span class="value small">{{ selectedLog.requestMethod || '-' }}</span>
            </div>
            <div class="detail-row">
              <span class="label">请求URL</span>
              <span class="value small">{{ selectedLog.requestUrl || '-' }}</span>
            </div>
          </div>
          <div class="detail-row">
            <span class="label">IP地址</span>
            <span class="value">{{ selectedLog.ipAddress }}</span>
          </div>
          <div v-if="logType === 'login'" class="detail-row">
            <span class="label">位置</span>
            <span class="value">{{ selectedLog.location || '-' }}</span>
          </div>
          <div class="detail-row">
            <span class="label">User Agent</span>
            <span class="value small">{{ selectedLog.userAgent || '-' }}</span>
          </div>
          <div v-if="logType === 'login' && selectedLog.browser" class="detail-row">
            <span class="label">浏览器</span>
            <span class="value">{{ selectedLog.browser }}</span>
          </div>
          <div v-if="logType === 'login' && selectedLog.os" class="detail-row">
            <span class="label">操作系统</span>
            <span class="value">{{ selectedLog.os }}</span>
          </div>
          <div v-if="logType === 'operation' && selectedLog.executeTime" class="detail-row">
            <span class="label">执行时间</span>
            <span class="value">{{ selectedLog.executeTime }}ms</span>
          </div>
          <div class="detail-row">
            <span class="label">状态</span>
            <span class="value status-badge" :class="selectedLog.status === 1 ? 'success' : 'error'">
              {{ selectedLog.status === 1 ? '成功' : '失败' }}
            </span>
          </div>
          <div v-if="selectedLog.errorMsg" class="detail-row">
            <span class="label">错误信息</span>
            <span class="value error">{{ selectedLog.errorMsg }}</span>
          </div>
          <div class="detail-row">
            <span class="label">创建时间</span>
            <span class="value">{{ formatTime(selectedLog.createdAt) }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { adminOperationLogApi, adminLoginLogApi, type OperationLogData, type LoginLogData } from '@/shared/api'

interface LogItem {
  id: number
  userId?: number
  username: string
  loginType?: string
  operationType?: string
  module?: string
  description?: string
  requestMethod?: string
  requestUrl?: string
  requestParams?: string
  responseData?: string
  ipAddress: string
  location?: string
  browser?: string
  os?: string
  userAgent?: string
  status: number
  errorMsg?: string
  executeTime?: number
  createdAt: string
}

const searchKeyword = ref('')
const logType = ref<'operation' | 'login'>('operation')
const startTime = ref('')
const endTime = ref('')
const currentPage = ref(1)
const pageSize = 10
const showDetailDialog = ref(false)
const selectedLog = ref<LogItem | null>(null)
const loading = ref(false)

const logs = ref<LogItem[]>([])
const total = ref(0)

const logTypeTabs = [
  { key: 'operation', label: '操作日志' },
  { key: 'login', label: '登录日志' }
]

// 统计数据
const successCount = computed(() => logs.value.filter(l => l.status === 1).length)
const errorCount = computed(() => logs.value.filter(l => l.status !== 1).length)
const uniqueUsers = computed(() => new Set(logs.value.map(l => l.userId).filter(Boolean)).size)
const totalPages = computed(() => Math.ceil(total.value / pageSize))

// 头像颜色
const avatarColors = [
  'linear-gradient(135deg, #8B5CF6, #3B82F6)',
  'linear-gradient(135deg, #F59E0B, #EF4444)',
  'linear-gradient(135deg, #10B981, #059669)',
  'linear-gradient(135deg, #EC4899, #8B5CF6)',
  'linear-gradient(135deg, #06B6D4, #3B82F6)',
  'linear-gradient(135deg, #F59E0B, #EC4899)',
  'linear-gradient(135deg, #8B5CF6, #EC4899)',
  'linear-gradient(135deg, #3B82F6, #10B981)',
  'linear-gradient(135deg, #EF4444, #F59E0B)',
  'linear-gradient(135deg, #10B981, #06B6D4)'
]

const getAvatarColor = (username: string) => {
  let hash = 0
  for (let i = 0; i < username.length; i++) {
    hash = username.charCodeAt(i) + ((hash << 5) - hash)
  }
  return avatarColors[Math.abs(hash) % avatarColors.length]
}

const getLoginTypeLabel = (type?: string) => {
  const labels: Record<string, string> = {
    PASSWORD: '密码登录',
    SMS: '短信登录',
    EMAIL: '邮箱登录',
    WECHAT: '微信登录',
    SOCIAL: '社交登录'
  }
  return labels[type || ''] || type || '-'
}

const formatTime = (time: string) => {
  if (!time) return '-'
  // 如果已经是格式化的时间，直接返回
  if (time.includes('-') && time.includes(':')) {
    return time
  }
  return time
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const params: any = {
      pageNum: currentPage.value,
      pageSize: pageSize
    }

    if (searchKeyword.value) {
      params.username = searchKeyword.value
    }

    if (startTime.value) {
      params.startTime = startTime.value.replace('T', ' ') + ':00'
    }
    if (endTime.value) {
      params.endTime = endTime.value.replace('T', ' ') + ':00'
    }

    if (logType.value === 'operation') {
      const res = await adminOperationLogApi.page(params) as any
      if (res.code === 200 && res.data) {
        logs.value = (res.data.records || []).map((item: OperationLogData) => ({
          id: item.id,
          userId: item.userId,
          username: item.username,
          operationType: item.operationType,
          module: item.module,
          description: item.description,
          requestMethod: item.requestMethod,
          requestUrl: item.requestUrl,
          requestParams: item.requestParams,
          responseData: item.responseData,
          ipAddress: item.ipAddress,
          userAgent: item.userAgent,
          status: item.status,
          errorMsg: item.errorMsg,
          executeTime: item.executeTime,
          createdAt: item.createdAt
        }))
        total.value = res.data.total || 0
      }
    } else {
      const res = await adminLoginLogApi.page(params) as any
      if (res.code === 200 && res.data) {
        logs.value = (res.data.records || []).map((item: LoginLogData) => ({
          id: item.id,
          userId: item.userId,
          username: item.username,
          loginType: item.loginType,
          ipAddress: item.ipAddress,
          location: item.location,
          browser: item.browser,
          os: item.os,
          userAgent: '', // 登录日志没有userAgent字段
          status: item.status,
          errorMsg: item.errorMsg,
          createdAt: item.createdAt
        }))
        total.value = res.data.total || 0
      }
    }
  } catch (error) {
    console.error('加载日志失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索处理
let searchTimer: number | null = null
const handleSearch = () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    loadData()
  }, 500)
}

// 分页
const changePage = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    loadData()
  }
}

// 查看详情
const handleViewDetail = (log: LogItem) => {
  selectedLog.value = log
  showDetailDialog.value = true
}

// 监听日志类型变化
watch(logType, () => {
  currentPage.value = 1
  loadData()
})

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 16px;
  flex-wrap: wrap;
}

.page-search {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 320px;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.5);
}

.page-search input {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 14px;
}

.page-search input::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.filter-tabs {
  display: flex;
  gap: 8px;
}

.filter-tab {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.filter-tab:hover {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
}

.filter-tab.active {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border-color: transparent;
  color: #fff;
}

.date-filter {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
}

.date-input {
  padding: 6px 10px;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 6px;
  color: #fff;
  font-size: 13px;
  outline: none;
}

.date-input::-webkit-calendar-picker-indicator {
  filter: invert(0.5);
  cursor: pointer;
}

.date-separator {
  color: rgba(255, 255, 255, 0.4);
  font-size: 13px;
}

.search-btn {
  padding: 6px 12px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border: none;
  border-radius: 6px;
  color: #fff;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.search-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
}

/* 统计卡片 */
.stats-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  color: #fff;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
}

.stat-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

.table-card {
  padding: 24px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  min-height: 300px;
}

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

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th {
  padding: 12px 16px;
  text-align: left;
  font-size: 12px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.5);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.data-table td {
  padding: 16px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  border-bottom: 1px solid rgba(255, 255, 255, 0.03);
}

.data-table tr:last-child td {
  border-bottom: none;
}

.empty-state {
  padding: 40px;
  text-align: center;
}

.empty-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  color: rgba(255, 255, 255, 0.3);
}

.log-id {
  font-family: monospace;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
}

.user-avatar {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 6px;
  font-size: 12px;
  font-weight: 600;
  color: #fff;
}

.type-badge {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.type-badge.login {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.type-badge.operation {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.description {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: rgba(255, 255, 255, 0.7);
}

.ip {
  font-family: monospace;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.status-badge {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.success {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.status-badge.error {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
}

.time {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.action-btn {
  padding: 6px 12px;
  background: rgba(59, 130, 246, 0.15);
  border: none;
  border-radius: 6px;
  color: #3B82F6;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: rgba(59, 130, 246, 0.25);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  padding: 16px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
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
  color: rgba(255, 255, 255, 0.5);
}

/* 对话框样式 */
.dialog-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.dialog-card {
  background: linear-gradient(135deg, rgba(30, 25, 50, 0.95), rgba(20, 20, 40, 0.95));
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  width: 100%;
  max-width: 520px;
  max-height: 80vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  backdrop-filter: blur(20px);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.dialog-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.close-btn {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  padding: 4px;
  display: flex;
}

.close-btn:hover {
  color: rgba(255, 255, 255, 0.8);
}

.dialog-body {
  padding: 24px;
  overflow-y: auto;
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 12px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-row .label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  flex-shrink: 0;
  width: 100px;
}

.detail-row .value {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 500;
  text-align: right;
  word-break: break-all;
}

.detail-row .value.small {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.6);
  font-family: monospace;
}

.detail-row .value.error {
  color: #EF4444;
}
</style>
