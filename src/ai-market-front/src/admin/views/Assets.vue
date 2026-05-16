<template>
  <div class="assets-page">
    <!-- Page Header -->
    <div class="page-header">
      <h2 class="page-title">资产管理</h2>
    </div>

    <!-- Stats Cards -->
    <div class="stats-cards">
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #F59E0B, #EF4444);">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="3" width="7" height="7"/>
            <rect x="14" y="3" width="7" height="7"/>
            <rect x="14" y="14" width="7" height="7"/>
            <rect x="3" y="14" width="7" height="7"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-label">总资产数</div>
          <div class="stat-value">{{ stats.total }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #3B82F6, #6366F1);">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
            <circle cx="8.5" cy="8.5" r="1.5"/>
            <polyline points="21 15 16 10 5 21"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-label">图片</div>
          <div class="stat-value">{{ stats.image }}</div>
        </div>
      </div>
      <div class="stat-card">
        <div class="stat-icon" style="background: linear-gradient(135deg, #8B5CF6, #A78BFA);">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polygon points="23 7 16 12 23 17 23 7"/>
            <rect x="1" y="5" width="15" height="14" rx="2" ry="2"/>
          </svg>
        </div>
        <div class="stat-info">
          <div class="stat-label">视频</div>
          <div class="stat-value">{{ stats.video }}</div>
        </div>
      </div>
    </div>

    <!-- Filter Bar -->
    <div class="filter-bar">
      <div class="filter-group">
        <input
          v-model="filters.keyword"
          type="text"
          class="filter-input"
          placeholder="搜索资产标题..."
          @input="handleSearch"
        >
      </div>
      <div class="filter-group">
        <select v-model="filters.type" class="filter-select" @change="applyFilters">
          <option value="">全部类型</option>
          <option value="IMAGE">图片</option>
          <option value="VIDEO">视频</option>
        </select>
      </div>
      <div class="filter-group">
        <select v-model="filters.userId" class="filter-select" @change="applyFilters">
          <option value="">全部用户</option>
          <option v-for="user in uniqueUsers" :key="user.id" :value="user.id">
            {{ user.nickname || user.username || `用户${user.id}` }}
          </option>
        </select>
      </div>
      <div class="filter-spacer"></div>
      <div class="selected-info" v-if="selectedIds.length > 0">
        <span>已选择 {{ selectedIds.length }} 项</span>
        <button class="batch-delete-btn" @click="batchDelete">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="3 6 5 6 21 6"/>
            <path d="M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2"/>
          </svg>
          批量删除
        </button>
        <button class="cancel-btn" @click="clearSelection">取消选择</button>
      </div>
    </div>

    <!-- Loading State -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <span>加载中...</span>
    </div>

    <!-- Assets Grid -->
    <div v-else class="assets-grid">
      <!-- Select All Checkbox -->
      <div class="select-all-row" v-if="filteredAssets.length > 0">
        <label class="checkbox-wrapper">
          <input
            type="checkbox"
            :checked="isAllSelected"
            @change="toggleSelectAll"
          >
          <span class="checkbox-custom"></span>
          <span class="checkbox-label">全选当前页</span>
        </label>
      </div>

      <!-- Asset Cards -->
      <div
        v-for="asset in paginatedAssets"
        :key="asset.id"
        class="asset-card"
        :class="{ 'selected': selectedIds.includes(asset.id) }"
      >
        <div class="asset-checkbox">
          <input
            type="checkbox"
            :id="`asset-${asset.id}`"
            :value="asset.id"
            v-model="selectedIds"
          >
          <label :for="`asset-${asset.id}`"></label>
        </div>

        <div class="asset-preview" @click="previewAsset(asset)">
          <!-- Image Preview -->
          <div v-if="asset.type === 'IMAGE'" class="preview-image">
            <img :src="asset.thumbnail" :alt="asset.title" loading="lazy">
            <div class="preview-overlay">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="11" cy="11" r="8"/>
                <line x1="21" y1="21" x2="16.65" y2="16.65"/>
                <line x1="11" y1="8" x2="11" y2="14"/>
                <line x1="8" y1="11" x2="14" y2="11"/>
              </svg>
              <span>预览</span>
            </div>
          </div>

          <!-- Video Preview -->
          <div v-else-if="asset.type === 'VIDEO'" class="preview-video">
            <div class="video-placeholder">
              <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polygon points="5 3 19 12 5 21 5 3"/>
              </svg>
            </div>
            <div class="preview-overlay">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polygon points="5 3 19 12 5 21 5 3"/>
              </svg>
              <span>播放</span>
            </div>
          </div>

          <!-- Type Badge -->
          <div class="type-badge" :class="asset.type.toLowerCase()">
            {{ getTypeLabel(asset.type) }}
          </div>
        </div>

        <div class="asset-info">
          <h3 class="asset-title" :title="asset.title">{{ asset.title }}</h3>
          <div class="asset-meta">
            <span class="asset-user">{{ asset.nickname || asset.username || `用户${asset.userId}` }}</span>
            <span class="asset-time">{{ formatTime(asset.createdAt) }}</span>
          </div>
          <div class="asset-actions">
            <button class="action-btn view-btn" @click="previewAsset(asset)" title="预览">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                <circle cx="12" cy="12" r="3"/>
              </svg>
            </button>
            <button class="action-btn delete-btn" @click="deleteAsset(asset.id)" title="删除">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="3 6 5 6 21 6"/>
                <path d="M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2"/>
              </svg>
            </button>
          </div>
        </div>
      </div>

      <!-- Empty State -->
      <div v-if="filteredAssets.length === 0" class="empty-state">
        <div class="empty-icon">
          <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
            <rect x="3" y="3" width="7" height="7"/>
            <rect x="14" y="3" width="7" height="7"/>
            <rect x="14" y="14" width="7" height="7"/>
            <rect x="3" y="14" width="7" height="7"/>
          </svg>
        </div>
        <p class="empty-text">暂无资产数据</p>
        <p class="empty-hint">当用户生成内容时，资产将在此处显示</p>
      </div>
    </div>

    <!-- Pagination -->
    <div v-if="totalPages > 1" class="pagination">
      <button
        class="page-btn"
        :disabled="currentPage === 1"
        @click="goToPage(currentPage - 1)"
      >
        上一页
      </button>
      <div class="page-numbers">
        <button
          v-for="page in visiblePages"
          :key="page"
          class="page-number"
          :class="{ active: page === currentPage }"
          @click="goToPage(page)"
        >
          {{ page }}
        </button>
      </div>
      <button
        class="page-btn"
        :disabled="currentPage === totalPages"
        @click="goToPage(currentPage + 1)"
      >
        下一页
      </button>
    </div>

    <!-- Preview Modal -->
    <div v-if="previewModal.show" class="preview-modal" @click.self="closePreview">
      <div class="modal-content">
        <button class="modal-close" @click="closePreview">
          <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <line x1="18" y1="6" x2="6" y2="18"/>
            <line x1="6" y1="6" x2="18" y2="18"/>
          </svg>
        </button>

        <!-- Image Preview -->
        <div v-if="previewModal.asset?.type === 'IMAGE'" class="modal-image">
          <img :src="previewModal.asset.url" :alt="previewModal.asset.title">
        </div>

        <!-- Video Preview -->
        <div v-else-if="previewModal.asset?.type === 'VIDEO'" class="modal-video">
          <video :src="previewModal.asset.url" controls autoplay></video>
        </div>

        <!-- Asset Info -->
        <div class="modal-info">
          <h3>{{ previewModal.asset?.title }}</h3>
          <div class="modal-meta">
            <span class="modal-type">{{ getTypeLabel(previewModal.asset?.type || '') }}</span>
            <span class="modal-user">{{ previewModal.asset?.nickname || previewModal.asset?.username }}</span>
            <span class="modal-time">{{ previewModal.asset?.createdAt }}</span>
          </div>
        </div>
      </div>
    </div>

    <!-- Delete Confirm Modal -->
    <div v-if="deleteModal.show" class="confirm-modal">
      <div class="confirm-content">
        <div class="confirm-icon">
          <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="#EF4444" stroke-width="2">
            <path d="M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"/>
            <line x1="12" y1="9" x2="12" y2="13"/>
            <line x1="12" y1="17" x2="12.01" y2="17"/>
          </svg>
        </div>
        <h3>确认删除</h3>
        <p>{{ deleteModal.message }}</p>
        <div class="confirm-actions">
          <button class="confirm-btn cancel" @click="deleteModal.show = false">取消</button>
          <button class="confirm-btn danger" @click="confirmDelete">确认删除</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { adminAssetApi } from '@/shared/api'

interface Asset {
  id: number
  userId: number
  username?: string
  nickname?: string
  title: string
  type: 'IMAGE' | 'VIDEO'
  url?: string
  thumbnail?: string
  thumbnailUrl?: string
  content?: string
  createdAt: string
}

interface User {
  id: number
  username?: string
  nickname?: string
}

// Type mapping: backend integer type to frontend string
const typeMap: Record<number, 'IMAGE' | 'VIDEO'> = { 2: 'IMAGE', 3: 'VIDEO' }
const typeFilterMap: Record<string, number> = { IMAGE: 2, VIDEO: 3 }

// State
const loading = ref(false)
const assets = ref<Asset[]>([])
const selectedIds = ref<number[]>([])
const currentPage = ref(1)
const pageSize = ref(12)
const totalRecords = ref(0)

const stats = ref({ total: 0, image: 0, video: 0 })

const filters = reactive({
  keyword: '',
  type: '',
  userId: ''
})

const previewModal = reactive({
  show: false,
  asset: null as Asset | null
})

const deleteModal = reactive({
  show: false,
  assetId: null as number | null,
  isBatch: false,
  message: ''
})

// 从后端加载资产
const fetchAssets = async () => {
  loading.value = true
  try {
    const params: Record<string, any> = {
      page: currentPage.value,
      size: pageSize.value
    }
    if (filters.keyword) params.keyword = filters.keyword
    if (filters.type) params.type = typeFilterMap[filters.type]
    if (filters.userId) params.userId = Number(filters.userId)

    const res = await adminAssetApi.getPage(params) as any
    if (res.code === 200) {
      assets.value = (res.data.records || []).map((r: any) => ({
        ...r,
        type: typeMap[r.type] || 'IMAGE',
        thumbnail: r.thumbnailUrl || r.url
      }))
      totalRecords.value = res.data.total || 0
    }
  } catch (error) {
    console.error('加载资产失败:', error)
  } finally {
    loading.value = false
  }
}

const fetchStats = async () => {
  try {
    const res = await adminAssetApi.getStats() as any
    if (res.code === 200) {
      stats.value = res.data
    }
  } catch (error) {
    console.error('加载统计失败:', error)
  }
}

const uniqueUsers = computed(() => {
  const usersMap = new Map<number, User>()
  assets.value.forEach(asset => {
    if (!usersMap.has(asset.userId)) {
      usersMap.set(asset.userId, {
        id: asset.userId,
        username: asset.username,
        nickname: asset.nickname
      })
    }
  })
  return Array.from(usersMap.values())
})

// 服务端分页，filteredAssets 即为 assets
const filteredAssets = computed(() => assets.value)

const totalPages = computed(() => Math.ceil(totalRecords.value / pageSize.value))

const paginatedAssets = computed(() => assets.value)

const isAllSelected = computed(() => {
  return paginatedAssets.value.length > 0 &&
    paginatedAssets.value.every(a => selectedIds.value.includes(a.id))
})

const visiblePages = computed(() => {
  const pages: number[] = []
  const maxVisible = 5
  let start = Math.max(1, currentPage.value - Math.floor(maxVisible / 2))
  let end = Math.min(totalPages.value, start + maxVisible - 1)

  if (end - start < maxVisible - 1) {
    start = Math.max(1, end - maxVisible + 1)
  }

  for (let i = start; i <= end; i++) {
    pages.push(i)
  }

  return pages
})

// Methods
const getTypeLabel = (type: string) => {
  const labels: Record<string, string> = {
    IMAGE: '图片',
    VIDEO: '视频'
  }
  return labels[type] || type
}

const formatTime = (time: string) => {
  const date = new Date(time)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const hours = Math.floor(diff / (1000 * 60 * 60))

  if (hours < 1) return '刚刚'
  if (hours < 24) return `${hours}小时前`
  if (hours < 48) return '昨天'
  return date.toLocaleDateString('zh-CN', { month: 'short', day: 'numeric' })
}

let searchTimer: ReturnType<typeof setTimeout> | null = null
const handleSearch = () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    fetchAssets()
  }, 300)
}

const applyFilters = () => {
  currentPage.value = 1
  fetchAssets()
}

const toggleSelectAll = () => {
  if (isAllSelected.value) {
    paginatedAssets.value.forEach(a => {
      const index = selectedIds.value.indexOf(a.id)
      if (index > -1) selectedIds.value.splice(index, 1)
    })
  } else {
    paginatedAssets.value.forEach(a => {
      if (!selectedIds.value.includes(a.id)) {
        selectedIds.value.push(a.id)
      }
    })
  }
}

const clearSelection = () => {
  selectedIds.value = []
}

const previewAsset = (asset: Asset) => {
  previewModal.asset = asset
  previewModal.show = true
}

const closePreview = () => {
  previewModal.show = false
  previewModal.asset = null
}

const deleteAsset = (id: number) => {
  const asset = assets.value.find(a => a.id === id)
  deleteModal.assetId = id
  deleteModal.isBatch = false
  deleteModal.message = `确定要删除资产"${asset?.title}"吗？此操作不可恢复。`
  deleteModal.show = true
}

const batchDelete = () => {
  deleteModal.isBatch = true
  deleteModal.message = `确定要删除选中的 ${selectedIds.value.length} 个资产吗？此操作不可恢复。`
  deleteModal.show = true
}

const confirmDelete = async () => {
  try {
    if (deleteModal.isBatch) {
      await adminAssetApi.batchDelete(selectedIds.value)
      selectedIds.value = []
    } else if (deleteModal.assetId) {
      await adminAssetApi.delete(deleteModal.assetId)
    }
    deleteModal.show = false
    deleteModal.assetId = null
    fetchAssets()
    fetchStats()
  } catch (error) {
    console.error('删除失败:', error)
  }
}

const goToPage = (page: number) => {
  currentPage.value = page
  clearSelection()
  fetchAssets()
}

onMounted(() => {
  fetchAssets()
  fetchStats()
})
</script>

<style scoped>
.assets-page {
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

/* Stats Cards */
.stats-cards {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  min-width: 140px;
  flex: 1;
}

.stat-icon {
  width: 44px;
  height: 44px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 4px;
}

.stat-value {
  font-size: 22px;
  font-weight: 700;
  color: #fff;
}

/* Filter Bar */
.filter-bar {
  display: flex;
  gap: 12px;
  align-items: center;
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

.filter-select option {
  background: #1a1a2e;
  color: #fff;
}

.filter-spacer {
  flex: 1;
}

.selected-info {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 6px 12px;
  background: rgba(245, 158, 11, 0.1);
  border: 1px solid rgba(245, 158, 11, 0.3);
  border-radius: 8px;
  color: #F59E0B;
  font-size: 13px;
}

.batch-delete-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: rgba(239, 68, 68, 0.15);
  border: 1px solid rgba(239, 68, 68, 0.3);
  border-radius: 6px;
  color: #EF4444;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.batch-delete-btn:hover {
  background: rgba(239, 68, 68, 0.25);
}

.cancel-btn {
  padding: 6px 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 6px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.cancel-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

/* Loading */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: rgba(255, 255, 255, 0.5);
  gap: 16px;
}

.spinner {
  width: 36px;
  height: 36px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #F59E0B;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* Assets Grid */
.assets-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.select-all-row {
  grid-column: 1 / -1;
  padding: 0 4px;
}

.checkbox-wrapper {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  user-select: none;
}

.checkbox-wrapper input[type="checkbox"] {
  position: absolute;
  opacity: 0;
  pointer-events: none;
}

.checkbox-custom {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.2);
  border-radius: 4px;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;
  position: relative;
}

.checkbox-wrapper input:checked + .checkbox-custom {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border-color: transparent;
}

.checkbox-wrapper input:checked + .checkbox-custom::after {
  content: '';
  width: 5px;
  height: 9px;
  border: solid white;
  border-width: 0 2px 2px 0;
  transform: rotate(45deg);
  position: absolute;
  top: 2px;
}

.checkbox-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
}

/* Asset Card */
.asset-card {
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  overflow: hidden;
  transition: all 0.2s;
  position: relative;
}

.asset-card:hover {
  border-color: rgba(255, 255, 255, 0.1);
  transform: translateY(-2px);
}

.asset-card.selected {
  border-color: rgba(245, 158, 11, 0.5);
  box-shadow: 0 0 0 1px rgba(245, 158, 11, 0.3);
}

.asset-checkbox {
  position: absolute;
  top: 12px;
  left: 12px;
  z-index: 10;
}

.asset-checkbox input {
  position: absolute;
  opacity: 0;
  pointer-events: none;
}

.asset-checkbox input + label {
  display: flex;
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.2);
  border-radius: 6px;
  background: rgba(0, 0, 0, 0.5);
  cursor: pointer;
  transition: all 0.2s;
}

.asset-checkbox input:checked + label {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border-color: transparent;
}

.asset-checkbox input:checked + label::after {
  content: '';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-40%, -50%) rotate(45deg);
  width: 5px;
  height: 9px;
  border: solid white;
  border-width: 0 2px 2px 0;
}

/* Asset Preview */
.asset-preview {
  position: relative;
  aspect-ratio: 4/3;
  background: rgba(0, 0, 0, 0.3);
  cursor: pointer;
  overflow: hidden;
}

.preview-image img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.preview-video {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.4);
}

.video-placeholder svg {
  width: 48px;
  height: 48px;
  color: rgba(255, 255, 255, 0.3);
}

.preview-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 8px;
  color: #fff;
  opacity: 0;
  transition: opacity 0.2s;
}

.asset-preview:hover .preview-overlay {
  opacity: 1;
}

.preview-overlay svg {
  width: 32px;
  height: 32px;
}

.preview-overlay span {
  font-size: 13px;
}

.type-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 11px;
  font-weight: 600;
  text-transform: uppercase;
  backdrop-filter: blur(4px);
}

.type-badge.image {
  background: rgba(59, 130, 246, 0.8);
  color: #fff;
}

.type-badge.video {
  background: rgba(139, 92, 246, 0.8);
  color: #fff;
}

/* Asset Info */
.asset-info {
  padding: 14px;
}

.asset-title {
  font-size: 14px;
  font-weight: 500;
  color: #fff;
  margin-bottom: 8px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.asset-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 10px;
}

.asset-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  padding: 8px;
  border-radius: 6px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.view-btn {
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.7);
}

.view-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.delete-btn {
  background: rgba(239, 68, 68, 0.1);
  color: #EF4444;
}

.delete-btn:hover {
  background: rgba(239, 68, 68, 0.2);
}

/* Empty State */
.empty-state {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
}

.empty-icon {
  color: rgba(255, 255, 255, 0.2);
  margin-bottom: 16px;
}

.empty-text {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 8px;
}

.empty-hint {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.3);
}

/* Pagination */
.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 8px;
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

.page-numbers {
  display: flex;
  gap: 4px;
}

.page-number {
  min-width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 6px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.page-number:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.page-number.active {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border-color: transparent;
  color: #fff;
}

/* Preview Modal */
.preview-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.85);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.modal-content {
  position: relative;
  max-width: 900px;
  max-height: 90vh;
  background: rgba(26, 26, 46, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.modal-close {
  position: absolute;
  top: 16px;
  right: 16px;
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.5);
  border: none;
  border-radius: 50%;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
  z-index: 10;
  transition: all 0.2s;
}

.modal-close:hover {
  background: rgba(0, 0, 0, 0.7);
  color: #fff;
}

.modal-image {
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.5);
  max-height: 70vh;
}

.modal-image img {
  max-width: 100%;
  max-height: 70vh;
  object-fit: contain;
}

.modal-video {
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.5);
  max-height: 70vh;
}

.modal-video video {
  max-width: 100%;
  max-height: 70vh;
}

.modal-info {
  padding: 16px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
  background: rgba(0, 0, 0, 0.2);
}

.modal-info h3 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.modal-meta {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.modal-type {
  padding: 4px 10px;
  background: rgba(245, 158, 11, 0.15);
  border-radius: 6px;
  font-size: 11px;
  font-weight: 600;
  color: #F59E0B;
}

.modal-user,
.modal-time {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

/* Confirm Modal */
.confirm-modal {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1100;
  padding: 20px;
}

.confirm-content {
  background: rgba(26, 26, 46, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 32px;
  max-width: 400px;
  text-align: center;
}

.confirm-icon {
  margin-bottom: 16px;
}

.confirm-content h3 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.confirm-content p {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 24px;
  line-height: 1.6;
}

.confirm-actions {
  display: flex;
  gap: 12px;
}

.confirm-btn {
  flex: 1;
  padding: 12px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.confirm-btn.cancel {
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.7);
}

.confirm-btn.cancel:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.confirm-btn.danger {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
}

.confirm-btn.danger:hover {
  background: rgba(239, 68, 68, 0.25);
}

@media (max-width: 768px) {
  .assets-grid {
    grid-template-columns: 1fr;
  }

  .stats-cards {
    flex-direction: column;
  }

  .stat-card {
    min-width: auto;
  }

  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .filter-input,
  .filter-select {
    min-width: 100%;
  }
}
</style>
