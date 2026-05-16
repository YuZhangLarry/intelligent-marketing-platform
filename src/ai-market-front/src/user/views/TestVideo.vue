<template>
  <div class="test-video-page">
    <div class="container">
      <h1>视频播放器测试</h1>

      <div class="player-section">
        <div class="player-wrapper">
          <VideoPlayer :src="videoUrl" :poster="coverUrl" class="player" />
        </div>
      </div>

      <div class="action-bar">
        <button class="download-btn" @click="testDownload">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
            <polyline points="7 10 12 15 17 10"/>
            <line x1="12" y1="15" x2="12" y2="3"/>
          </svg>
          下载视频
        </button>
        <p v-if="downloadStatus" :class="['status', downloadStatus.type]">
          {{ downloadStatus.message }}
        </p>
      </div>

      <div class="info-section">
        <h2>当前用户信息</h2>
        <div class="info-grid">
          <div class="info-item">
            <span class="label">用户ID:</span>
            <span class="value">{{ userId || '未登录' }}</span>
          </div>
          <div class="info-item">
            <span class="label">Token:</span>
            <span class="value">{{ token ? '已获取' : '未获取' }}</span>
          </div>
        </div>
      </div>

      <div class="url-info">
        <h2>文件路径</h2>
        <div class="url-item">
          <span class="label">视频:</span>
          <span class="value">{{ videoUrl }}</span>
        </div>
        <div class="url-item">
          <span class="label">封面:</span>
          <span class="value">{{ coverUrl }}</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
import { useUserStore } from '@/user/stores/user'
import { VideoPlayer } from '@/user/components'

const userStore = useUserStore()

// 写死的视频和封面URL
const videoUrl = ref('/api/file/videos/1/202603/c856813c89b646ed945ebe119c8fad22.mp4')
const coverUrl = ref('/api/file/thumbnails/1/202603/211a88b82a1d4917bab4400f77eaf6ca.jpg')

const downloadStatus = ref<{ type: string; message: string } | null>(null)

const userId = computed(() => userStore.userId)
const token = computed(() => userStore.token || JSON.parse(localStorage.getItem('ai-market-user') || '{}').token || '')

async function testDownload() {
  downloadStatus.value = { type: 'info', message: '开始下载...' }

  try {
    const response = await fetch(videoUrl.value, {
      headers: {
        'Authorization': `Bearer ${token.value}`
      }
    })

    if (!response.ok) {
      throw new Error(`HTTP ${response.status}: ${response.statusText}`)
    }

    const blob = await response.blob()
    const url = URL.createObjectURL(blob)

    const link = document.createElement('a')
    link.href = url
    link.download = `test-video-${Date.now()}.mp4`
    link.click()

    URL.revokeObjectURL(url)

    downloadStatus.value = { type: 'success', message: '下载成功！' }

  } catch (e: any) {
    downloadStatus.value = { type: 'error', message: `下载失败: ${e.message}` }
  }
}
</script>

<style scoped>
.test-video-page {
  min-height: 100vh;
  padding: 40px 20px;
  background: linear-gradient(135deg, #1a1a2e 0%, #16213e 100%);
}

.container {
  max-width: 900px;
  margin: 0 auto;
}

h1 {
  color: #fff;
  text-align: center;
  margin-bottom: 40px;
  font-size: 28px;
}

h2 {
  color: #a0aec0;
  font-size: 18px;
  margin-bottom: 16px;
}

.player-section {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
}

.action-bar {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
  display: flex;
  align-items: center;
  gap: 16px;
}

.player-wrapper {
  background: #000;
  border-radius: 12px;
  overflow: hidden;
}

.player {
  width: 100%;
  height: 450px;
}

.download-btn {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: linear-gradient(135deg, #10b981 0%, #059669 100%);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
}

.download-btn:hover {
  opacity: 0.9;
}

.status {
  margin-top: 12px;
  padding: 10px 16px;
  border-radius: 8px;
  font-size: 14px;
}

.status.info {
  background: rgba(102, 126, 234, 0.2);
  color: #667eea;
}

.status.success {
  background: rgba(16, 185, 129, 0.2);
  color: #10b981;
}

.status.error {
  background: rgba(244, 63, 94, 0.2);
  color: #f43f5e;
}

.info-grid {
  display: grid;
  gap: 12px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  padding: 8px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.info-item .label {
  color: #a0aec0;
}

.info-item .value {
  color: #fff;
}

.url-info {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  padding: 24px;
  margin-bottom: 24px;
}

.url-item {
  display: flex;
  flex-direction: column;
  gap: 4px;
  margin-bottom: 12px;
}

.url-item:last-child {
  margin-bottom: 0;
}

.url-item .label {
  color: #a0aec0;
  font-size: 12px;
}

.url-item .value {
  color: #667eea;
  font-size: 13px;
  word-break: break-all;
}

.video-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.video-item {
  padding: 10px 16px;
  background: rgba(102, 126, 234, 0.2);
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.video-item:hover {
  background: rgba(102, 126, 234, 0.3);
  border-color: rgba(102, 126, 234, 0.5);
}
</style>
