<template>
  <div class="assets-page">
    <AppSidebar
      v-model="activeNav"
      :nav-items="navItems"
      :member-info="memberInfo"
      @nav-click="handleNavClick"
      @recharge="router.push('/recharge')"
    />

    <main class="main-content">
      <header class="header">
        <UserDropdown />
      </header>

      <div class="content-wrapper">
        <!-- 页面标题和统计 -->
        <div class="page-header">
          <h1 class="page-title">我的资产</h1>
          <div v-if="!statsLoading" class="page-stats">
            <div class="stat-item">
              <span class="stat-value">{{ stats[0] || 0 }}</span>
              <span class="stat-label">文案</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ stats[1] || 0 }}</span>
              <span class="stat-label">图片</span>
            </div>
            <div class="stat-item">
              <span class="stat-value">{{ stats[2] || 0 }}</span>
              <span class="stat-label">视频</span>
            </div>
          </div>
          <div v-else class="page-stats">
            <div class="stat-item"><span class="stat-value">-</span><span class="stat-label">文案</span></div>
            <div class="stat-item"><span class="stat-value">-</span><span class="stat-label">图片</span></div>
            <div class="stat-item"><span class="stat-value">-</span><span class="stat-label">视频</span></div>
          </div>
        </div>

        <!-- 标签页 -->
        <AssetTabs
          v-model="activeTab"
          :tabs="tabs"
          :counts="{ text: stats[0] || 0, image: stats[1] || 0, video: stats[2] || 0 }"
        />

        <!-- 批量操作栏 -->
        <div v-if="selectedItems.length > 0" class="bulk-actions">
          <span class="selected-count">已选择 {{ selectedItems.length }} 项</span>
          <div class="bulk-buttons">
            <button class="btn-bulk btn-download" @click="bulkDownload">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                <polyline points="7 10 12 15 17 10"/>
                <line x1="12" y1="15" x2="12" y2="3"/>
              </svg>
              下载选中
            </button>
            <button class="btn-bulk btn-delete" @click="bulkDelete">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="3 6 5 6 21 6"/>
                <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
              </svg>
              删除选中
            </button>
          </div>
          <button class="btn-cancel" @click="clearSelection">取消选择</button>
        </div>

        <!-- 加载状态 -->
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <p>加载中...</p>
        </div>

        <!-- 资产网格 -->
        <div v-else class="assets-grid">
          <!-- 文案资产 -->
          <template v-if="activeTab === 'text'">
            <AssetCard
              v-for="asset in textAssets"
              :key="asset.id"
              type="text"
              :asset="asset"
              :selected="selectedItems.includes(asset.id)"
              @toggle-select="toggleSelect"
              @download="downloadText"
              @delete="deleteAsset"
            />
          </template>

          <!-- 图片资产 -->
          <template v-if="activeTab === 'image'">
            <AssetCard
              v-for="asset in imageAssets"
              :key="asset.id"
              type="image"
              :asset="asset"
              :selected="selectedItems.includes(asset.id)"
              @toggle-select="toggleSelect"
              @download="downloadImage"
              @delete="deleteAsset"
              @preview="openPreview"
            />
          </template>

          <!-- 视频资产 -->
          <template v-if="activeTab === 'video'">
            <AssetCard
              v-for="asset in videoAssets"
              :key="asset.id"
              type="video"
              :asset="asset"
              :selected="selectedItems.includes(asset.id)"
              @toggle-select="toggleSelect"
              @download="downloadVideo"
              @delete="deleteAsset"
            />
          </template>

          <!-- 空状态 -->
          <AssetEmpty
            v-if="currentAssets.length === 0"
            :type="activeTab"
            @action="router.push('/market')"
          />
        </div>

        <!-- 加载更多 -->
        <div v-if="!loading && hasMore && currentAssets.length > 0" class="load-more">
          <button class="btn-load-more" @click="loadMore" :disabled="loadingMore">
            {{ loadingMore ? '加载中...' : '加载更多' }}
          </button>
        </div>
      </div>
    </main>

    <!-- 图片预览弹窗 -->
    <div v-if="previewImage" class="image-preview-modal" @click="closePreview">
      <button class="btn-close-preview" @click="closePreview">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="18" y1="6" x2="6" y2="18"/>
          <line x1="6" y1="6" x2="18" y2="18"/>
        </svg>
      </button>
      <img :src="previewImage" alt="预览" @click.stop />
    </div>

    <!-- 消息提示 -->
    <div v-if="toast.show" :class="['toast', `toast--${toast.type}`]">
      {{ toast.message }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, h, onMounted, watch, type Component } from 'vue'
import { useRouter } from 'vue-router'
import { AppSidebar, UserDropdown, AssetTabs, AssetCard, AssetEmpty, type NavItem } from '@/components'
import { assetApi, type AssetData as ApiAssetData } from '@/shared/api'

const router = useRouter()

// 图标组件
const HomeLandingIcon: Component = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z' })
])

const HomeIcon: Component = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: '3', y: '11', width: '18', height: '10', rx: '2' }),
  h('circle', { cx: '12', cy: '5', r: '2' }),
  h('path', { d: 'M12 7v4' }),
  h('line', { x1: '8', y1: '16', x2: '8', y2: '16' }),
  h('line', { x1: '16', y1: '16', x2: '16', y2: '16' })
])

const SparkleIcon: Component = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z' })
])

const FolderIcon: Component = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z' })
])

const TextIcon: Component = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z' }),
  h('polyline', { points: '14 2 14 8 20 8' }),
  h('line', { x1: '16', y1: '13', x2: '8', y2: '13' }),
  h('line', { x1: '16', y1: '17', x2: '8', y2: '17' })
])

const ImageIcon: Component = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: '3', y: '3', width: '18', height: '18', rx: '2', ry: '2' }),
  h('circle', { cx: '8.5', cy: '8.5', r: '1.5' }),
  h('polyline', { points: '21 15 16 10 5 21' })
])

const VideoIcon: Component = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('polygon', { points: '23 7 16 12 23 17 23 7' }),
  h('rect', { x: '1', y: '5', width: '15', height: '14', rx: '2', ry: '2' })
])

// 导航菜单
const navItems: NavItem[] = [
  { id: 'landing', label: '首页', icon: HomeLandingIcon },
  { id: 'home', label: '灵感', icon: HomeIcon },
  { id: 'generate', label: '生成', icon: SparkleIcon },
  { id: 'assets', label: '资产', icon: FolderIcon }
]

// 标签页
const tabs = [
  { id: 'text', label: '文案', icon: TextIcon },
  { id: 'image', label: '图片', icon: ImageIcon },
  { id: 'video', label: '视频', icon: VideoIcon }
]

// 会员信息（从API获取）
const memberInfo = ref({
  points: 0,
  badge: '免费会员'
})

// 状态
const activeNav = ref('assets')
const activeTab = ref('text')
const selectedItems = ref<(number | string)[]>([])
const loading = ref(false)
const loadingMore = ref(false)
const statsLoading = ref(false)

// 数据
const allAssets = ref<ApiAssetData[]>([])
const stats = ref<number[]>([0, 0, 0])
const currentPage = ref(0)
const pageSize = 20
const total = ref(0)

// 图片预览
const previewImage = ref<string | null>(null)

// Toast提示
const toast = ref({ show: false, message: '', type: 'success' })

// 显示Toast
const showToast = (message: string, type: 'success' | 'error' = 'success') => {
  toast.value = { show: true, message, type }
  setTimeout(() => {
    toast.value.show = false
  }, 3000)
}

// 格式化资产数据给组件使用
const formatAsset = (asset: ApiAssetData) => {
  const formatDate = (dateStr: string) => {
    const date = new Date(dateStr)
    return `${date.getFullYear()}-${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')}`
  }

  const formatSize = (bytes?: number) => {
    if (!bytes) return undefined
    if (bytes < 1024) return bytes + ' B'
    if (bytes < 1024 * 1024) return (bytes / 1024).toFixed(1) + ' KB'
    return (bytes / (1024 * 1024)).toFixed(1) + ' MB'
  }

  const formatDuration = (seconds?: number) => {
    if (!seconds) return undefined
    const mins = Math.floor(seconds / 60)
    const secs = seconds % 60
    return `${mins}:${String(secs).padStart(2, '0')}`
  }

  return {
    id: asset.id,
    title: asset.title,
    content: asset.content,
    size: formatSize(asset.fileSize),
    duration: formatDuration(asset.duration),
    date: formatDate(asset.createdAt),
    preview: asset.thumbnailUrl || asset.url || undefined,
    url: asset.url
  }
}

// 计算属性
const textAssets = computed(() => {
  return allAssets.value
    .filter(a => a.type === 1)
    .map(formatAsset)
})

const imageAssets = computed(() => {
  return allAssets.value
    .filter(a => a.type === 2)
    .map(formatAsset)
})

const videoAssets = computed(() => {
  return allAssets.value
    .filter(a => a.type === 3)
    .map(formatAsset)
})

const currentAssets = computed(() => {
  switch (activeTab.value) {
    case 'text': return textAssets.value
    case 'image': return imageAssets.value
    case 'video': return videoAssets.value
    default: return []
  }
})

const hasMore = computed(() => {
  return allAssets.value.length < total.value
})

// 获取资产类型对应的type值
const getAssetType = (tab: string): number | undefined => {
  switch (tab) {
    case 'text': return 1
    case 'image': return 2
    case 'video': return 3
    default: return undefined
  }
}

// 加载资产列表
const loadAssets = async (reset = true) => {
  try {
    if (reset) {
      loading.value = true
      currentPage.value = 0
      allAssets.value = []
    } else {
      loadingMore.value = true
    }

    const type = getAssetType(activeTab.value)
    const response = await assetApi.getMyAssets({
      type,
      page: currentPage.value,
      size: pageSize
    })

    if (response.data?.code === 200) {
      const data = response.data.data
      if (reset) {
        allAssets.value = data.records || []
      } else {
        allAssets.value.push(...(data.records || []))
      }
      total.value = data.total || 0
    }
  } catch (error) {
    console.error('加载资产失败:', error)
    showToast('加载资产失败', 'error')
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

// 加载更多
const loadMore = () => {
  currentPage.value++
  loadAssets(false)
}

// 加载统计数据
const loadStats = async () => {
  try {
    statsLoading.value = true
    const response = await assetApi.getStats()
    if (response.data?.code === 200) {
      stats.value = response.data.data || [0, 0, 0, 0]
    }
  } catch (error) {
    console.error('加载统计失败:', error)
  } finally {
    statsLoading.value = false
  }
}

// 切换标签页时重新加载
watch(activeTab, () => {
  selectedItems.value = []
  loadAssets(true)
})

// 导航处理
const handleNavClick = (item: NavItem) => {
  if (item.id === 'landing') {
    router.push('/')
  } else if (item.id === 'home' || item.id === 'generate') {
    router.push('/market')
  }
}

// 选择管理
const toggleSelect = (id: number | string) => {
  const index = selectedItems.value.indexOf(id)
  if (index > -1) {
    selectedItems.value.splice(index, 1)
  } else {
    selectedItems.value.push(id)
  }
}

const clearSelection = () => {
  selectedItems.value = []
}

// 删除资产
const deleteAsset = async (id: number | string) => {
  if (!confirm('确定要删除这个资产吗？')) return

  try {
    await assetApi.delete(id)
    allAssets.value = allAssets.value.filter(a => a.id !== id)
    selectedItems.value = selectedItems.value.filter(i => i !== id)
    showToast('删除成功')
    await loadStats() // 重新加载统计
  } catch (error) {
    console.error('删除失败:', error)
    showToast('删除失败', 'error')
  }
}

// 批量删除
const bulkDelete = async () => {
  if (!confirm(`确定要删除选中的 ${selectedItems.value.length} 个资产吗？`)) return

  try {
    await assetApi.batchDelete(selectedItems.value as number[])
    allAssets.value = allAssets.value.filter(a => !selectedItems.value.includes(a.id))
    selectedItems.value = []
    showToast(`成功删除 ${selectedItems.value.length} 个资产`)
    await loadStats()
  } catch (error) {
    console.error('批量删除失败:', error)
    showToast('删除失败', 'error')
  }
}

// 下载功能
const downloadText = (asset: any) => {
  const content = asset.content || ''
  const blob = new Blob([content], { type: 'text/plain;charset=utf-8' })
  const url = URL.createObjectURL(blob)
  const link = document.createElement('a')
  link.href = url
  link.download = `${asset.title}.txt`
  document.body.appendChild(link)
  link.click()
  document.body.removeChild(link)
  URL.revokeObjectURL(url)
  showToast('下载成功')
}

const downloadImage = (asset: any) => {
  if (asset.url) {
    // 如果有URL，直接打开或下载
    const link = document.createElement('a')
    link.href = asset.url
    link.download = asset.title || 'image'
    link.target = '_blank'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    showToast('开始下载')
  } else {
    showToast('暂无下载链接', 'error')
  }
}

const downloadVideo = (asset: any) => {
  if (asset.url) {
    const link = document.createElement('a')
    link.href = asset.url
    link.download = asset.title || 'video'
    link.target = '_blank'
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    showToast('开始下载')
  } else {
    showToast('暂无下载链接', 'error')
  }
}

const bulkDownload = () => {
  showToast('批量下载功能开发中')
}

// 图片预览
const openPreview = (url: string) => {
  previewImage.value = url
}

const closePreview = () => {
  previewImage.value = null
}

// 初始化
onMounted(async () => {
  await Promise.all([loadAssets(), loadStats()])
})
</script>

<style scoped>
.assets-page {
  display: flex;
  height: 100vh;
  background: #0a0a0a;
  color: #fff;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.header {
  display: flex;
  justify-content: flex-end;
  padding: 20px 40px;
  flex-shrink: 0;
}

.content-wrapper {
  flex: 1;
  padding: 0 40px 40px;
  overflow-y: auto;
}

/* 页面标题 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 24px;
}

.page-title {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
}

.page-stats {
  display: flex;
  gap: 24px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #3B82F6;
}

.stat-label {
  font-size: 12px;
  color: #999;
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #999;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #3B82F6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 批量操作栏 */
.bulk-actions {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(59, 130, 246, 0.1);
  border: 1px solid rgba(59, 130, 246, 0.3);
  border-radius: 12px;
  margin-bottom: 24px;
}

.selected-count {
  font-size: 14px;
  color: #3B82F6;
}

.bulk-buttons {
  display: flex;
  gap: 12px;
}

.btn-bulk {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  border-radius: 10px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
  border: none;
}

.btn-download {
  background: #3B82F6;
  color: #fff;
}

.btn-download:hover {
  background: #2563EB;
}

.btn-delete {
  background: rgba(239, 68, 68, 0.2);
  color: #EF4444;
}

.btn-delete:hover {
  background: rgba(239, 68, 68, 0.3);
}

.btn-cancel {
  margin-left: auto;
  padding: 10px 16px;
  background: transparent;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 10px;
  color: #999;
  cursor: pointer;
  font-size: 14px;
  transition: all 0.3s;
}

.btn-cancel:hover {
  border-color: rgba(255, 255, 255, 0.3);
  color: #fff;
}

/* 资产网格 */
.assets-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

/* 加载更多 */
.load-more {
  display: flex;
  justify-content: center;
  margin-top: 32px;
}

.btn-load-more {
  padding: 12px 32px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-load-more:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.1);
}

.btn-load-more:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 图片预览弹窗 */
.image-preview-modal {
  position: fixed;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.9);
  z-index: 1000;
}

.image-preview-modal img {
  max-width: 90%;
  max-height: 90%;
  object-fit: contain;
  border-radius: 8px;
}

.btn-close-preview {
  position: absolute;
  top: 20px;
  right: 20px;
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.1);
  border: none;
  border-radius: 50%;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-close-preview:hover {
  background: rgba(255, 255, 255, 0.2);
}

/* Toast提示 */
.toast {
  position: fixed;
  bottom: 30px;
  left: 50%;
  transform: translateX(-50%);
  padding: 12px 24px;
  border-radius: 10px;
  font-size: 14px;
  z-index: 1000;
  animation: slideUp 0.3s ease;
}

.toast--success {
  background: #10B981;
  color: #fff;
}

.toast--error {
  background: #EF4444;
  color: #fff;
}

@keyframes slideUp {
  from {
    transform: translateX(-50%) translateY(20px);
    opacity: 0;
  }
  to {
    transform: translateX(-50%) translateY(0);
    opacity: 1;
  }
}

/* 滚动条 */
.main-content::-webkit-scrollbar,
.content-wrapper::-webkit-scrollbar {
  width: 8px;
}

.main-content::-webkit-scrollbar-track,
.content-wrapper::-webkit-scrollbar-track {
  background: transparent;
}

.main-content::-webkit-scrollbar-thumb,
.content-wrapper::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 4px;
}

.main-content::-webkit-scrollbar-thumb:hover,
.content-wrapper::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 响应式 */
@media (max-width: 1024px) {
  .assets-grid {
    grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  }
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 0 20px 20px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .assets-grid {
    grid-template-columns: 1fr;
  }

  .bulk-actions {
    flex-wrap: wrap;
  }
}
</style>
