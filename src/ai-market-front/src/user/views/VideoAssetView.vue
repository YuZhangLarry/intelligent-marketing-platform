<template>
  <div class="video-asset-view">
    <!-- 背景装饰 -->
    <div class="page-bg">
      <div class="gradient-orb orb-1"></div>
      <div class="gradient-orb orb-2"></div>
    </div>

    <!-- 头部导航 -->
    <header class="header">
      <button class="back-btn" @click="goBack">
        <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M19 12H5M12 19l-7-7 7-7"/>
        </svg>
        返回资产
      </button>
      <div class="header-actions">
        <button class="action-btn" @click="downloadVideo" title="下载">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
            <polyline points="7 10 12 15 17 10"/>
            <line x1="12" y1="15" x2="12" y2="3"/>
          </svg>
          下载
        </button>
        <button class="action-btn danger" @click="deleteVideo" title="删除">
          <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="3 6 5 6 21 6"/>
            <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
          </svg>
          删除
        </button>
      </div>
    </header>

    <!-- 加载状态 -->
    <div v-if="loading" class="loading-container">
      <div class="spinner"></div>
      <p>加载中...</p>
    </div>

    <!-- 错误状态 -->
    <div v-else-if="error" class="error-container">
      <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <circle cx="12" cy="12" r="10"/>
        <line x1="12" y1="8" x2="12" y2="12"/>
        <line x1="12" y1="16" x2="12.01" y2="16"/>
      </svg>
      <p>{{ error }}</p>
      <button class="btn-primary" @click="goBack">返回资产列表</button>
    </div>

    <!-- 视频内容 -->
    <main v-else class="main-content">
      <div class="video-wrapper">
        <VideoPlayer
          :src="videoAsset.url"
          :poster="videoAsset.thumbnailUrl"
          class="video-player"
        />
      </div>

      <!-- 视频信息 -->
      <div class="video-info">
        <h1 class="video-title">{{ videoAsset.title }}</h1>
        <div class="video-meta">
          <span v-if="videoAsset.duration" class="meta-item">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <polyline points="12 6 12 12 16 14"/>
            </svg>
            {{ videoAsset.duration }}
          </span>
          <span v-if="videoAsset.size" class="meta-item">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
              <polyline points="7 10 12 15 17 10"/>
              <line x1="12" y1="15" x2="12" y2="3"/>
            </svg>
            {{ videoAsset.size }}
          </span>
          <span v-if="videoAsset.date" class="meta-item">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="4" width="18" height="18" rx="2" ry="2"/>
              <line x1="16" y1="2" x2="16" y2="6"/>
              <line x1="8" y1="2" x2="8" y2="6"/>
              <line x1="3" y1="10" x2="21" y2="10"/>
            </svg>
            {{ videoAsset.date }}
          </span>
        </div>
      </div>
    </main>

    <!-- Toast 提示 -->
    <div v-if="toast.show" :class="['toast', `toast--${toast.type}`]">
      {{ toast.message }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { assetApi } from '@/shared/api'
import { VideoPlayer } from '@/user/components'
import { useUserStore } from '@/user/stores/user'
import { useConfirm } from '@/shared/composables/useConfirm'

const { confirm } = useConfirm()
const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

// 状态
const loading = ref(true)
const error = ref('')
const videoAsset = ref<any>(null)

// Toast
const toast = ref({ show: false, message: '', type: 'success' })

const showToast = (message: string, type: 'success' | 'error' = 'success') => {
  toast.value = { show: true, message, type }
  setTimeout(() => {
    toast.value.show = false
  }, 3000)
}

// 格式化数据
const formatAsset = (asset: any) => {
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
    url: asset.url,
    thumbnailUrl: asset.thumbnailUrl || undefined,
    size: formatSize(asset.fileSize),
    duration: formatDuration(asset.duration),
    date: formatDate(asset.createdAt)
  }
}

// 加载视频资产
const loadVideoAsset = async () => {
  try {
    loading.value = true
    error.value = ''

    const id = route.params.id as string
    const response = await assetApi.getById(id)

    if (response.code === 200 && response.data) {
      if (response.data.type === 3) {
        videoAsset.value = formatAsset(response.data)
      } else {
        error.value = '该资产不是视频类型'
      }
    } else {
      error.value = '视频不存在或已被删除'
    }
  } catch (err) {
    console.error('加载视频失败:', err)
    error.value = '加载视频失败，请稍后重试'
  } finally {
    loading.value = false
  }
}

// 操作
const goBack = () => {
  router.push('/assets?tab=video')
}

const downloadVideo = async () => {
  if (!videoAsset.value?.url) return

  try {
    const token = userStore.token || JSON.parse(localStorage.getItem('ai-market-user') || '{}').token || ''
    const response = await fetch(videoAsset.value.url, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })

    if (!response.ok) {
      throw new Error(`下载失败: ${response.status}`)
    }

    const blob = await response.blob()
    const url = URL.createObjectURL(blob)

    const link = document.createElement('a')
    link.href = url
    link.download = `${videoAsset.value.title || 'video'}.mp4`
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)

    URL.revokeObjectURL(url)
    showToast('下载成功')
  } catch (err) {
    console.error('下载失败:', err)
    showToast('下载失败', 'error')
  }
}

const deleteVideo = async () => {
  if (!videoAsset.value?.id) return
  if (!await confirm({ message: '确定要删除这个视频吗？', type: 'danger' })) return

  try {
    await assetApi.delete(videoAsset.value.id)
    showToast('删除成功')
    setTimeout(() => goBack(), 500)
  } catch (err) {
    console.error('删除失败:', err)
    showToast('删除失败', 'error')
  }
}

onMounted(() => {
  loadVideoAsset()
})
</script>

<style scoped>
.video-asset-view {
  min-height: 100vh;
  background: #0a0a0a;
  position: relative;
  overflow-y: auto;
}

/* 背景装饰 */
.page-bg {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 0;
}

.gradient-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.3;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #3B82F6 0%, #8B5CF6 100%);
  top: -100px;
  right: -100px;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #8B5CF6 0%, #EC4899 100%);
  bottom: -50px;
  left: -50px;
}

/* 头部 */
.header {
  position: relative;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 40px;
  background: rgba(10, 10, 10, 0.8);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.back-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: #999;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: rgba(59, 130, 246, 0.1);
  border: 1px solid rgba(59, 130, 246, 0.3);
  border-radius: 10px;
  color: #3B82F6;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn:hover {
  background: rgba(59, 130, 246, 0.2);
}

.action-btn.danger {
  background: rgba(239, 68, 68, 0.1);
  border-color: rgba(239, 68, 68, 0.3);
  color: #EF4444;
}

.action-btn.danger:hover {
  background: rgba(239, 68, 68, 0.2);
}

/* 主内容 */
.main-content {
  position: relative;
  z-index: 1;
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px;
}

/* 视频容器 */
.video-wrapper {
  position: relative;
  width: 100%;
  background: #000;
  border-radius: 16px;
  overflow: hidden;
  aspect-ratio: 16 / 9;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

/* 缓冲提示 */
.buffering-hint {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  z-index: 10;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 20px 30px;
  background: rgba(0, 0, 0, 0.8);
  backdrop-filter: blur(10px);
  border-radius: 12px;
  color: #fff;
  font-size: 14px;
}

.buffering-spinner {
  width: 32px;
  height: 32px;
  border: 3px solid rgba(255, 255, 255, 0.2);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

.video-player {
  width: 100%;
  height: 100%;
  object-fit: contain;
}

.play-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.3);
  cursor: pointer;
  transition: background 0.3s;
}

.play-overlay:hover {
  background: rgba(0, 0, 0, 0.2);
}

.play-button {
  width: 80px;
  height: 80px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(59, 130, 246, 0.9);
  border-radius: 50%;
  color: #fff;
  transition: transform 0.3s, background 0.3s;
}

.play-overlay:hover .play-button {
  transform: scale(1.1);
  background: #3B82F6;
}

/* 视频信息 */
.video-info {
  margin-top: 24px;
}

.video-title {
  font-size: 24px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 16px;
}

.video-meta {
  display: flex;
  gap: 24px;
}

.meta-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: #666;
}

/* 加载状态 */
.loading-container,
.error-container {
  position: relative;
  z-index: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  color: #999;
}

.spinner {
  width: 48px;
  height: 48px;
  border: 4px solid rgba(255, 255, 255, 0.1);
  border-top-color: #3B82F6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.error-container svg {
  margin-bottom: 16px;
  color: #EF4444;
}

.btn-primary {
  margin-top: 24px;
  padding: 12px 32px;
  background: #3B82F6;
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  transition: background 0.3s;
}

.btn-primary:hover {
  background: #2563EB;
}

/* Toast */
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

/* 响应式 */
@media (max-width: 768px) {
  .header {
    padding: 16px 20px;
  }

  .main-content {
    padding: 20px;
  }

  .video-title {
    font-size: 18px;
  }

  .video-meta {
    flex-direction: column;
    gap: 8px;
  }

  .back-btn span {
    display: none;
  }
}
</style>
