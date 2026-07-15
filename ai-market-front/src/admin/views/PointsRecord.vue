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
          placeholder="搜索用户/记录ID..."
          @input="handleSearch"
        >
      </div>
      <div class="filter-tabs">
        <button
          v-for="tab in filterTabs"
          :key="tab.key"
          class="filter-tab"
          :class="{ active: activeFilter === tab.key }"
          @click="activeFilter = tab.key"
        >
          {{ tab.label }}
        </button>
      </div>
    </div>

    <div class="table-card">
      <table class="data-table">
        <thead>
          <tr>
            <th>记录ID</th>
            <th>用户</th>
            <th>类型</th>
            <th>积分变化</th>
            <th>余额</th>
            <th>说明</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="records.length === 0">
            <td colspan="8" class="empty-state">
              <div class="empty-content">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                </svg>
                <p>暂无积分记录</p>
              </div>
            </td>
          </tr>
          <tr v-for="record in records" :key="record.id">
            <td class="record-id">{{ record.id }}</td>
            <td>
              <div class="user-info">
                <div class="user-avatar" :style="{ background: getAvatarBg(record.userId) }">
                  {{ (record.username || String(record.userId)).charAt(0) }}
                </div>
                <span>{{ record.username || '用户' + record.userId }}</span>
              </div>
            </td>
            <td>
              <span class="type-badge" :class="getTypeClass(record.type)">{{ record.sourceDesc }}</span>
            </td>
            <td>
              <span class="points-change" :class="{ positive: record.type === 1, negative: record.type === 2 }">
                {{ formatAmount(record.amount, record.type) }}
              </span>
            </td>
            <td>{{ record.afterBalance }}</td>
            <td class="description">{{ record.remark || record.typeDesc }}</td>
            <td class="time">{{ record.createdAt }}</td>
            <td>
              <button class="action-btn" @click="handleViewDetail(record)">详情</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination" v-if="totalPages > 1">
      <button class="page-btn" :disabled="currentPage === 1" @click="handlePageChange(currentPage - 1)">
        上一页
      </button>
      <span class="page-info">第 {{ currentPage }} 页，共 {{ totalPages }} 页 ({{ total }} 条)</span>
      <button class="page-btn" :disabled="currentPage === totalPages" @click="handlePageChange(currentPage + 1)">
        下一页
      </button>
    </div>

    <!-- 详情对话框 -->
    <div v-if="showDetailDialog" class="dialog-overlay" @click.self="showDetailDialog = false">
      <div class="dialog-card">
        <div class="dialog-header">
          <h3>积分记录详情</h3>
          <button class="close-btn" @click="showDetailDialog = false">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18"/>
              <line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
          </button>
        </div>
        <div class="dialog-body" v-if="selectedRecord">
          <div class="detail-row">
            <span class="label">记录ID</span>
            <span class="value">{{ selectedRecord.id }}</span>
          </div>
          <div class="detail-row">
            <span class="label">用户名</span>
            <span class="value">{{ selectedRecord.username || '用户' + selectedRecord.userId }}</span>
          </div>
          <div class="detail-row">
            <span class="label">类型</span>
            <span class="value type-badge" :class="getTypeClass(selectedRecord.type)">{{ selectedRecord.sourceDesc }}</span>
          </div>
          <div class="detail-row">
            <span class="label">积分变化</span>
            <span class="value points-change" :class="{ positive: selectedRecord.type === 1, negative: selectedRecord.type === 2 }">
              {{ formatAmount(selectedRecord.amount, selectedRecord.type) }}
            </span>
          </div>
          <div class="detail-row">
            <span class="label">变化前余额</span>
            <span class="value">{{ selectedRecord.beforeBalance }}</span>
          </div>
          <div class="detail-row">
            <span class="label">变化后余额</span>
            <span class="value">{{ selectedRecord.afterBalance }}</span>
          </div>
          <div class="detail-row">
            <span class="label">说明</span>
            <span class="value">{{ selectedRecord.remark || selectedRecord.typeDesc }}</span>
          </div>
          <div class="detail-row">
            <span class="label">创建时间</span>
            <span class="value">{{ selectedRecord.createdAt }}</span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { adminPointsHistoryApi } from '@/shared/api'
import type { AdminPointsHistoryData } from '@/shared/api'

const searchKeyword = ref('')
const activeFilter = ref('all')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)
const loading = ref(false)
const records = ref<AdminPointsHistoryData[]>([])
const showDetailDialog = ref(false)
const selectedRecord = ref<AdminPointsHistoryData | null>(null)

const filterTabs = [
  { key: 'all', label: '全部' },
  { key: 'earn', label: '收入' },
  { key: 'spend', label: '支出' }
]

const totalPages = computed(() => Math.max(1, Math.ceil(total.value / pageSize.value)))

// 加载数据（真实API）
const loadRecords = async () => {
  loading.value = true
  try {
    let typeParam: number | undefined
    if (activeFilter.value === 'earn') typeParam = 1
    else if (activeFilter.value === 'spend') typeParam = 2

    const res = await adminPointsHistoryApi.getPage({
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined,
      type: typeParam
    })
    const data = res.data
    if (data) {
      records.value = data.records || []
      total.value = data.total || 0
    }
  } catch (error) {
    console.error('加载积分记录失败:', error)
    records.value = []
    total.value = 0
  } finally {
    loading.value = false
  }
}

// 监听筛选变更
watch(activeFilter, () => {
  currentPage.value = 1
  loadRecords()
})

// 搜索处理
let searchTimer: ReturnType<typeof setTimeout> | null = null
const handleSearch = () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    loadRecords()
  }, 300)
}

// 查看详情
const handleViewDetail = (record: AdminPointsHistoryData) => {
  selectedRecord.value = record
  showDetailDialog.value = true
}

// 分页
const handlePageChange = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    loadRecords()
  }
}

// 格式化
function formatAmount(amount: number, type: number): string {
  const sign = type === 1 ? '+' : ''
  return sign + amount
}

function getTypeClass(type: number): string {
  return type === 1 ? 'success' : 'spend'
}

function getAvatarBg(userId: number): string {
  const colors = [
    'linear-gradient(135deg, #8B5CF6, #3B82F6)',
    'linear-gradient(135deg, #F59E0B, #EF4444)',
    'linear-gradient(135deg, #10B981, #059669)',
    'linear-gradient(135deg, #EC4899, #8B5CF6)',
    'linear-gradient(135deg, #06B6D4, #3B82F6)'
  ]
  return colors[userId % colors.length]
}

onMounted(() => {
  loadRecords()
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

.record-id {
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

.type-badge.success {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.type-badge.spend {
  background: rgba(139, 92, 246, 0.15);
  color: #8B5CF6;
}

.type-badge.system {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.points-change {
  font-weight: 600;
  font-size: 14px;
}

.points-change.positive {
  color: #10B981;
}

.points-change.negative {
  color: #EF4444;
}

.description {
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  color: rgba(255, 255, 255, 0.5);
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
  max-width: 480px;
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
}

.detail-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.detail-row:last-child {
  border-bottom: none;
}

.detail-row .label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
}

.detail-row .value {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
  font-weight: 500;
}
</style>
