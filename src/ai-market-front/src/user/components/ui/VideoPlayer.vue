<template>
  <div class="video-player" :class="{ loading: isLoading, error: hasError }">
    <!-- 加载状态 -->
    <div v-if="isLoading" class="loading-overlay">
      <div class="spinner"></div>
      <p>正在加载视频...</p>
    </div>

    <!-- 错误状态 -->
    <div v-if="hasError" class="error-overlay">
      <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <circle cx="12" cy="12" r="10"/>
        <line x1="12" y1="8" x2="12" y2="12"/>
        <line x1="12" y1="16" x2="12.01" y2="16"/>
      </svg>
      <p>{{ errorMessage }}</p>
      <button class="retry-btn" @click="loadVideo">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="23 4 23 10 17 10"/>
          <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/>
        </svg>
        重试
      </button>
    </div>

    <!-- 视频容器 -->
    <div ref="videoContainer" class="video-container">
      <video
        ref="videoRef"
        class="video-element"
        :poster="poster"
        :autoplay="autoplay"
        :controls="showControls"
        :loop="loop"
        :muted="muted"
        @loadstart="onLoadStart"
        @loadedmetadata="onLoadedMetadata"
        @canplay="onCanPlay"
        @play="onPlay"
        @pause="onPause"
        @ended="onEnded"
        @error="onError"
        @timeupdate="onTimeUpdate"
        @progress="onProgress"
      ></video>

      <!-- 自定义控制栏 -->
      <div v-if="!showControls" class="custom-controls" :class="{ visible: showCustomControls }">
        <!-- 播放/暂停按钮 -->
        <button class="control-btn" @click="togglePlay">
          <svg v-if="!isPlaying" width="24" height="24" viewBox="0 0 24 24" fill="currentColor">
            <polygon points="5 3 19 12 5 21"/>
          </svg>
          <svg v-else width="24" height="24" viewBox="0 0 24 24" fill="currentColor">
            <rect x="6" y="4" width="4" height="16"/>
            <rect x="14" y="4" width="4" height="16"/>
          </svg>
        </button>

        <!-- 进度条 -->
        <div class="progress-container" @click="seek" ref="progressContainer">
          <div class="progress-bar">
            <div class="progress-buffered" :style="{ width: bufferedPercent + '%' }"></div>
            <div class="progress-played" :style="{ width: playedPercent + '%' }"></div>
            <div class="progress-handle" :style="{ left: playedPercent + '%' }"></div>
          </div>
        </div>

        <!-- 时间显示 -->
        <span class="time-display">{{ formatTime(currentTime) }} / {{ formatTime(duration) }}</span>

        <!-- 音量控制 -->
        <button class="control-btn" @click="toggleMute">
          <svg v-if="!isMuted" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5"/>
            <path d="M19.07 4.93a10 10 0 0 1 0 14.14M15.54 8.46a5 5 0 0 1 0 7.07"/>
          </svg>
          <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polygon points="11 5 6 9 2 9 2 15 6 15 11 19 11 5"/>
            <line x1="23" y1="9" x2="17" y2="15"/>
            <line x1="17" y1="9" x2="23" y2="15"/>
          </svg>
        </button>

        <!-- 全屏按钮 -->
        <button class="control-btn" @click="toggleFullscreen">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="15 3 21 3 21 9"/>
            <polyline points="9 21 3 21 3 15"/>
            <line x1="21" y1="3" x2="14" y2="10"/>
            <line x1="3" y1="21" x2="10" y2="14"/>
          </svg>
        </button>
      </div>

      <!-- 中心播放按钮（未播放时显示） -->
      <div v-if="!isPlaying && !isLoading && !hasError" class="center-play-btn" @click="togglePlay">
        <svg width="48" height="48" viewBox="0 0 24 24" fill="currentColor">
          <polygon points="5 3 19 12 5 21"/>
        </svg>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'
import { useUserStore } from '@/user/stores/user'

const props = defineProps<{
  src: string          // 视频 URL
  poster?: string      // 封面图 URL
  autoplay?: boolean   // 是否自动播放
  loop?: boolean       // 是否循环
  muted?: boolean      // 是否静音
  showControls?: boolean // 是否显示原生控制栏
}>()

const emit = defineEmits<{
  play: []
  pause: []
  ended: []
  error: [error: Error]
}>()

const userStore = useUserStore()
const videoRef = ref<HTMLVideoElement>()
const videoContainer = ref<HTMLDivElement>()
const progressContainer = ref<HTMLDivElement>()

// 状态
const isLoading = ref(true)
const hasError = ref(false)
const errorMessage = ref('')
const isPlaying = ref(false)
const isMuted = ref(false)
const currentTime = ref(0)
const duration = ref(0)
const bufferedPercent = ref(0)
const playedPercent = ref(0)
const showCustomControls = ref(false)

let controlsTimeout: ReturnType<typeof setTimeout> | null = null

// 加载视频（带 token）
async function loadVideo() {
  if (!props.src || !videoRef.value) return

  isLoading.value = true
  hasError.value = false

  try {
    const token = userStore.token || JSON.parse(localStorage.getItem('ai-market-user') || '{}').token || ''

    const response = await fetch(props.src, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })

    if (!response.ok) {
      throw new Error(`加载失败: ${response.status}`)
    }

    const blob = await response.blob()
    const blobUrl = URL.createObjectURL(blob)

    // 释放旧的 URL
    if (videoRef.value.src) {
      URL.revokeObjectURL(videoRef.value.src)
    }

    videoRef.value.src = blobUrl

  } catch (e: any) {
    hasError.value = true
    errorMessage.value = e.message || '视频加载失败'
    emit('error', e)
  } finally {
    isLoading.value = false
  }
}

// 事件处理
function onLoadStart() {
  isLoading.value = true
  hasError.value = false
}

function onLoadedMetadata() {
  if (videoRef.value) {
    duration.value = videoRef.value.duration
  }
  isLoading.value = false
}

function onCanPlay() {
  isLoading.value = false
}

function onPlay() {
  isPlaying.value = true
  emit('play')
}

function onPause() {
  isPlaying.value = false
  emit('pause')
}

function onEnded() {
  isPlaying.value = false
  emit('ended')
}

function onError(e: Event) {
  hasError.value = true
  errorMessage.value = '视频播放出错'
  emit('error', new Error('Video play error'))
}

function onTimeUpdate() {
  if (videoRef.value) {
    currentTime.value = videoRef.value.currentTime
    playedPercent.value = (currentTime.value / duration.value) * 100
  }
}

function onProgress() {
  if (videoRef.value && videoRef.value.buffered.length > 0) {
    const bufferedEnd = videoRef.value.buffered.end(videoRef.value.buffered.length - 1)
    bufferedPercent.value = (bufferedEnd / duration.value) * 100
  }
}

// 控制方法
function togglePlay() {
  if (!videoRef.value) return
  if (videoRef.value.paused) {
    videoRef.value.play()
  } else {
    videoRef.value.pause()
  }
}

function toggleMute() {
  if (!videoRef.value) return
  isMuted.value = !isMuted.value
  videoRef.value.muted = isMuted.value
}

function seek(e: MouseEvent) {
  if (!videoRef.value || !progressContainer.value) return
  const rect = progressContainer.value.getBoundingClientRect()
  const percent = (e.clientX - rect.left) / rect.width
  videoRef.value.currentTime = percent * duration.value
}

function toggleFullscreen() {
  if (!videoContainer.value) return
  if (document.fullscreenElement) {
    document.exitFullscreen()
  } else {
    videoContainer.value.requestFullscreen()
  }
}

function formatTime(seconds: number): string {
  if (isNaN(seconds)) return '0:00'
  const mins = Math.floor(seconds / 60)
  const secs = Math.floor(seconds % 60)
  return `${mins}:${secs.toString().padStart(2, '0')}`
}

// 显示/隐藏控制栏
function handleMouseMove() {
  showCustomControls.value = true
  if (controlsTimeout) clearTimeout(controlsTimeout)
  if (isPlaying.value) {
    controlsTimeout = setTimeout(() => {
      showCustomControls.value = false
    }, 3000)
  }
}

// 监听 src 变化
watch(() => props.src, () => {
  loadVideo()
})

// 生命周期
onMounted(() => {
  loadVideo()
  if (videoContainer.value) {
    videoContainer.value.addEventListener('mousemove', handleMouseMove)
    videoContainer.value.addEventListener('click', () => {
      if (isPlaying.value) {
        handleMouseMove()
      }
    })
  }
})

onBeforeUnmount(() => {
  if (videoRef.value?.src) {
    URL.revokeObjectURL(videoRef.value.src)
  }
  if (controlsTimeout) clearTimeout(controlsTimeout)
})
</script>

<script lang="ts">
export default {
  name: 'VideoPlayer'
}
</script>

<style scoped>
.video-player {
  position: relative;
  width: 100%;
  height: 100%;
  background: #000;
  border-radius: 12px;
  overflow: hidden;
}

.video-container {
  position: relative;
  width: 100%;
  height: 100%;
}

.video-element {
  width: 100%;
  height: 100%;
  object-fit: contain;
  display: block;
}

/* 加载状态 */
.loading-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.8);
  z-index: 10;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(255, 255, 255, 0.2);
  border-top-color: #667eea;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-overlay p {
  margin-top: 16px;
  color: #fff;
  font-size: 14px;
}

/* 错误状态 */
.error-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.9);
  z-index: 10;
}

.error-overlay svg {
  color: #f43f5e;
  margin-bottom: 12px;
}

.error-overlay p {
  color: #fff;
  font-size: 14px;
  margin-bottom: 16px;
}

.retry-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: rgba(102, 126, 234, 0.2);
  border: 1px solid rgba(102, 126, 234, 0.5);
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.retry-btn:hover {
  background: rgba(102, 126, 234, 0.3);
}

/* 自定义控制栏 */
.custom-controls {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  opacity: 0;
  transition: opacity 0.3s;
}

.custom-controls.visible {
  opacity: 1;
}

.video-container:hover .custom-controls {
  opacity: 1;
}

.control-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: transparent;
  border: none;
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  transition: background 0.2s;
}

.control-btn:hover {
  background: rgba(255, 255, 255, 0.1);
}

/* 进度条 */
.progress-container {
  flex: 1;
  height: 20px;
  cursor: pointer;
  display: flex;
  align-items: center;
}

.progress-bar {
  position: relative;
  width: 100%;
  height: 4px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
  overflow: hidden;
}

.progress-buffered {
  position: absolute;
  height: 100%;
  background: rgba(255, 255, 255, 0.4);
  transition: width 0.1s;
}

.progress-played {
  position: absolute;
  height: 100%;
  background: linear-gradient(90deg, #667eea, #764ba2);
  transition: width 0.1s;
}

.progress-handle {
  position: absolute;
  width: 12px;
  height: 12px;
  background: #fff;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  top: 50%;
  transition: left 0.1s;
}

.progress-container:hover .progress-handle {
  transform: translate(-50%, -50%) scale(1.2);
}

/* 时间显示 */
.time-display {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.8);
  font-variant-numeric: tabular-nums;
}

/* 中心播放按钮 */
.center-play-btn {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 64px;
  height: 64px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(102, 126, 234, 0.9);
  border-radius: 50%;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.center-play-btn:hover {
  transform: translate(-50%, -50%) scale(1.1);
  background: rgba(102, 126, 234, 1);
}

/* 全屏时 */
.video-container:fullscreen {
  background: #000;
}

.video-container:fullscreen .video-element {
  max-height: 100vh;
}
</style>
