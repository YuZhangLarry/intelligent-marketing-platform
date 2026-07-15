<template>
  <div class="admin-page">
    <!-- Error Banner -->
    <div v-if="errorMsg" class="error-banner">
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/>
      </svg>
      <span>{{ errorMsg }}</span>
      <button class="error-close" @click="errorMsg = ''">×</button>
    </div>

    <div class="page-header">
      <div class="page-filters">
        <div class="filter-group">
          <label>类型筛选:</label>
          <select v-model="selectedType" @change="filterNotifications">
            <option :value="undefined">全部类型</option>
            <option v-for="(label, key) in TYPE_LABEL" :key="key" :value="Number(key)">{{ label }}</option>
          </select>
        </div>
      </div>
      <button class="add-btn" @click="showSendDialog = true">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M18 8A6 6 0 006 8c0 7-3 9-3 9h18s-3-2-3-9"/>
          <path d="M13.73 21a2 2 0 01-3.46 0"/>
        </svg>
        发送通知
      </button>
    </div>

    <div class="table-card">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>标题</th>
            <th>类型</th>
            <th>用户ID</th>
            <th>是否已读</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="7" class="loading-row">
              <div class="spinner"></div>
              <span>加载中...</span>
            </td>
          </tr>
          <tr v-else-if="notifications.length === 0">
            <td colspan="7" class="empty-row">暂无通知数据</td>
          </tr>
          <tr v-else v-for="notification in notifications" :key="notification.id">
            <td>{{ notification.id }}</td>
            <td>
              <div class="notification-title">{{ notification.title }}</div>
            </td>
            <td>
              <span class="type-badge" :class="getTypeBadge(notification.type)">
                {{ getTypeLabel(notification.type) }}
              </span>
            </td>
            <td>
              <span class="text-muted">user_{{ notification.userId }}</span>
            </td>
            <td>
              <span class="read-badge" :class="{ read: notification.isRead }">
                {{ notification.isRead ? '已读' : '未读' }}
              </span>
            </td>
            <td>
              <span class="text-muted">{{ formatDateTime(notification.createdAt) }}</span>
            </td>
            <td>
              <div class="action-buttons">
                <button class="action-btn view" @click="viewDetail(notification)" title="查看详情">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                    <circle cx="12" cy="12" r="3"/>
                  </svg>
                </button>
                <button class="action-btn delete" @click="deleteNotification(notification)" title="删除">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="3 6 5 6 21 6"/>
                    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                  </svg>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination" v-if="totalPages > 1">
      <button class="page-btn" :disabled="currentPage === 1" @click="changePage(currentPage - 1)">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="15 18 9 12 15 6"/>
        </svg>
      </button>
      <span class="page-info">第 {{ currentPage }} 页，共 {{ totalPages }} 页（{{ total }} 条）</span>
      <button class="page-btn" :disabled="currentPage >= totalPages" @click="changePage(currentPage + 1)">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="9 18 15 12 9 6"/>
        </svg>
      </button>
    </div>

    <!-- 发送通知弹窗 -->
    <div v-if="showSendDialog" class="dialog-overlay" @click.self="closeSendDialog">
      <div class="dialog">
        <div class="dialog-header">
          <h3>广播通知</h3>
          <button class="close-btn" @click="closeSendDialog">×</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="sendNotification">
            <div class="form-row">
              <div class="form-group">
                <label>通知标题 <span class="required">*</span></label>
                <input v-model="sendForm.title" type="text" placeholder="请输入通知标题" required maxlength="100">
              </div>
              <div class="form-group">
                <label>通知类型 <span class="required">*</span></label>
                <select v-model="sendForm.type" required>
                  <option v-for="(label, key) in TYPE_LABEL" :key="key" :value="Number(key)">{{ label }}</option>
                </select>
              </div>
            </div>
            <div class="form-group">
              <label>通知内容 <span class="required">*</span></label>
              <textarea v-model="sendForm.content" placeholder="请输入通知内容..." rows="6" required maxlength="1000"></textarea>
              <div class="char-count">{{ sendForm.content.length }}/1000</div>
            </div>
            <p class="text-muted" style="font-size:13px; margin-bottom:0">此操作将向所有用户发送通知。</p>
            <div class="dialog-footer">
              <button type="button" class="btn-secondary" @click="closeSendDialog">取消</button>
              <button type="submit" class="btn-primary" :disabled="sending">
                {{ sending ? '发送中...' : '广播发送' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 查看详情弹窗 -->
    <div v-if="showDetailDialog" class="dialog-overlay" @click.self="showDetailDialog = false">
      <div class="dialog">
        <div class="dialog-header">
          <h3>通知详情</h3>
          <button class="close-btn" @click="showDetailDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <div class="detail-content" v-if="currentNotification">
            <div class="detail-item">
              <span class="detail-label">标题:</span>
              <span class="detail-value">{{ currentNotification.title }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">类型:</span>
              <span class="type-badge" :class="getTypeBadge(currentNotification.type)">
                {{ getTypeLabel(currentNotification.type) }}
              </span>
            </div>
            <div class="detail-item">
              <span class="detail-label">用户ID:</span>
              <span class="detail-value">user_{{ currentNotification.userId }}</span>
            </div>
            <div class="detail-item">
              <span class="detail-label">是否已读:</span>
              <span class="read-badge" :class="{ read: currentNotification.isRead }">
                {{ currentNotification.isRead ? '已读' : '未读' }}
              </span>
            </div>
            <div class="detail-item" v-if="currentNotification.createdAt">
              <span class="detail-label">创建时间:</span>
              <span class="detail-value">{{ formatDateTime(currentNotification.createdAt) }}</span>
            </div>
            <div class="detail-item full-width">
              <span class="detail-label">内容:</span>
              <div class="detail-content-text">{{ currentNotification.content }}</div>
            </div>
          </div>
          <div class="dialog-footer">
            <button type="button" class="btn-secondary" @click="showDetailDialog = false">关闭</button>
          </div>
        </div>
      </div>
    </div>

    <!-- 确认删除弹窗 -->
    <div v-if="showDeleteDialog" class="dialog-overlay" @click.self="showDeleteDialog = false">
      <div class="dialog dialog-sm">
        <div class="dialog-header">
          <h3>确认删除</h3>
          <button class="close-btn" @click="showDeleteDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <p>确定要删除通知 <strong>{{ currentNotification?.title }}</strong> 吗？</p>
          <p class="text-warning">此操作不可恢复！</p>
          <div class="dialog-footer">
            <button type="button" class="btn-secondary" @click="showDeleteDialog = false">取消</button>
            <button type="button" class="btn-danger" :disabled="deleting" @click="confirmDelete">
              {{ deleting ? '删除中...' : '确定删除' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { adminNotificationApi, type NotificationData, type NotificationPageResult } from '@/shared/api'

// 通知类型映射
const TYPE_LABEL: Record<number, string> = {
  1: '系统通知', 2: '活动通知', 3: '订单通知',
  4: '积分通知', 5: '互动通知', 6: 'AI资产通知', 7: '营销策略通知'
}

const TYPE_BADGE: Record<number, string> = {
  1: 'system', 2: 'activity', 3: 'order',
  4: 'points', 5: 'interaction', 6: 'asset', 7: 'marketing'
}

// 状态管理
const loading = ref(false)
const sending = ref(false)
const deleting = ref(false)
const errorMsg = ref('')
const total = ref(0)

// 分页状态
const currentPage = ref(1)
const pageSize = ref(8)

// 筛选
const selectedType = ref<number | undefined>(undefined)

// 通知列表
const notifications = ref<NotificationData[]>([])

// 弹窗状态
const showSendDialog = ref(false)
const showDetailDialog = ref(false)
const showDeleteDialog = ref(false)
const currentNotification = ref<NotificationData | null>(null)

// 发送表单
const sendForm = reactive({
  title: '',
  content: '',
  type: 1 as number
})

// 计算属性 - 总页数
const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

// 加载通知列表
const loadNotifications = async () => {
  loading.value = true
  errorMsg.value = ''
  try {
    const params: { page: number; size: number; type?: number } = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (selectedType.value) params.type = selectedType.value
    const res = await adminNotificationApi.getPage(params)
    const data = res.data as NotificationPageResult
    notifications.value = data.records || []
    total.value = data.total || 0
  } catch {
    errorMsg.value = '加载通知列表失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

// 筛选
const filterNotifications = () => {
  currentPage.value = 1
  loadNotifications()
}

// 分页
const changePage = (page: number) => {
  if (page < 1 || page > totalPages.value) return
  currentPage.value = page
  loadNotifications()
}

// 类型标签
const getTypeLabel = (type: number) => TYPE_LABEL[type] || '未知类型'
const getTypeBadge = (type: number) => TYPE_BADGE[type] || 'system'

// 格式化时间
const formatDateTime = (dateStr?: string) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  return date.toLocaleString('zh-CN', { year: 'numeric', month: '2-digit', day: '2-digit', hour: '2-digit', minute: '2-digit' })
}

// 重置表单
const resetSendForm = () => {
  sendForm.title = ''
  sendForm.content = ''
  sendForm.type = 1
}

// 关闭弹窗
const closeSendDialog = () => {
  showSendDialog.value = false
  resetSendForm()
}

// 发送通知（向所有用户广播）
const sendNotification = async () => {
  if (!sendForm.title || !sendForm.content) return
  sending.value = true
  try {
    await adminNotificationApi.send({
      type: sendForm.type,
      title: sendForm.title,
      content: sendForm.content
    })
    closeSendDialog()
    await loadNotifications()
  } catch {
    errorMsg.value = '发送通知失败，请稍后重试'
  } finally {
    sending.value = false
  }
}

// 查看详情
const viewDetail = (notification: NotificationData) => {
  currentNotification.value = notification
  showDetailDialog.value = true
}

// 删除通知
const deleteNotification = (notification: NotificationData) => {
  currentNotification.value = notification
  showDeleteDialog.value = true
}

// 确认删除
const confirmDelete = async () => {
  if (!currentNotification.value) return
  deleting.value = true
  try {
    await adminNotificationApi.delete(currentNotification.value.id)
    showDeleteDialog.value = false
    currentNotification.value = null
    await loadNotifications()
  } catch {
    errorMsg.value = '删除通知失败，请稍后重试'
  } finally {
    deleting.value = false
  }
}

onMounted(() => {
  loadNotifications()
})
</script>

<style scoped>
.error-banner {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px 16px;
  background: rgba(239, 68, 68, 0.15);
  border: 1px solid rgba(239, 68, 68, 0.3);
  border-radius: 10px;
  color: #EF4444;
  font-size: 14px;
}

.error-banner span { flex: 1; }

.error-close {
  background: none;
  border: none;
  color: #EF4444;
  font-size: 18px;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.admin-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 16px;
}

.page-filters {
  display: flex;
  gap: 16px;
  align-items: center;
  flex-wrap: wrap;
}

.filter-group {
  display: flex;
  align-items: center;
  gap: 8px;
}

.filter-group label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
}

.filter-group select {
  padding: 8px 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.filter-group select:hover,
.filter-group select:focus {
  border-color: rgba(245, 158, 11, 0.5);
  outline: none;
}

.filter-group select option {
  background: #1a1a2e;
  color: #fff;
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.add-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 20px rgba(245, 158, 11, 0.3);
}

.table-card {
  padding: 24px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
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

.loading-row,
.empty-row {
  text-align: center;
  padding: 40px !important;
  color: rgba(255, 255, 255, 0.4);
}

.loading-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.spinner {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.1);
  border-top-color: #F59E0B;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.notification-title {
  max-width: 250px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.type-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.type-badge.system {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.type-badge.activity {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.type-badge.order {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.type-badge.points {
  background: rgba(139, 92, 246, 0.15);
  color: #8B5CF6;
}

.type-badge.interaction {
  background: rgba(236, 72, 153, 0.15);
  color: #EC4899;
}

.type-badge.asset {
  background: rgba(14, 165, 233, 0.15);
  color: #0EA5E9;
}

.type-badge.marketing {
  background: rgba(168, 85, 247, 0.15);
  color: #A855F7;
}

.read-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.4);
}

.read-badge.read {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.text-muted {
  color: rgba(255, 255, 255, 0.4);
}

.text-warning {
  color: #F59E0B;
}

.action-buttons {
  display: flex;
  gap: 6px;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  transform: scale(1.1);
}

.action-btn.view {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.action-btn.send {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.action-btn.delete {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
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
  display: flex;
  align-items: center;
  padding: 8px 12px;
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
  opacity: 0.4;
  cursor: not-allowed;
}

.page-info {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

/* 弹窗样式 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog {
  width: 480px;
  max-width: 90vw;
  max-height: 90vh;
  background: rgba(30, 30, 50, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  overflow: hidden;
}

.dialog-lg {
  width: 600px;
}

.dialog-sm {
  width: 380px;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.dialog-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  color: #fff;
}

.dialog-body {
  padding: 24px;
  max-height: calc(90vh - 140px);
  overflow-y: auto;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.required {
  color: #EF4444;
}

.form-group input[type="text"],
.form-group input[type="email"],
.form-group input[type="tel"],
.form-group input[type="password"],
.form-group input[type="datetime-local"],
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  box-sizing: border-box;
  transition: all 0.2s;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: rgba(245, 158, 11, 0.5);
}

.form-group input:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.form-group select option {
  background: #1a1a2e;
}

.form-group select[multiple] {
  min-height: 100px;
}

.form-group textarea {
  resize: vertical;
  font-family: inherit;
}

.char-count {
  text-align: right;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
  margin-top: 4px;
}

.radio-group {
  display: flex;
  gap: 16px;
}

.radio-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
}

.radio-label input[type="radio"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
  accent-color: #F59E0B;
}

.checkbox-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
}

.checkbox-label input[type="checkbox"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
  accent-color: #F59E0B;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}

.btn-secondary,
.btn-primary,
.btn-danger {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.7);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.15);
}

.btn-primary {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  color: #fff;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(245, 158, 11, 0.3);
}

.btn-primary:disabled,
.btn-danger:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-danger {
  background: #EF4444;
  color: #fff;
}

.btn-danger:hover:not(:disabled) {
  background: #DC2626;
}

/* 详情样式 */
.detail-content {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.detail-item {
  display: flex;
  align-items: center;
  gap: 12px;
}

.detail-item.full-width {
  flex-direction: column;
  align-items: flex-start;
}

.detail-label {
  min-width: 80px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
}

.detail-value {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.detail-content-text {
  padding: 16px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  line-height: 1.6;
  white-space: pre-wrap;
}

/* 响应式 */
@media (max-width: 768px) {
  .form-row {
    grid-template-columns: 1fr;
  }

  .page-filters {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-group {
    flex-direction: column;
    align-items: stretch;
  }

  .data-table {
    font-size: 12px;
  }

  .data-table th,
  .data-table td {
    padding: 8px;
  }
}
</style>
