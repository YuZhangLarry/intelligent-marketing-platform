<template>
  <div class="chat-image" :class="{ loading: isLoading, error: hasError }">
    <!-- 加载中 -->
    <div v-if="isLoading" class="image-loading">
      <div class="loading-spinner"></div>
      <p class="loading-text">{{ loadingText }}</p>
      <div class="loading-progress">
        <div class="progress-bar" :style="{ width: progress + '%' }"></div>
      </div>
    </div>

    <!-- 图片展示 -->
    <div v-else-if="!hasError && imageUrl" class="image-container">
      <img
        :src="imageUrl"
        :alt="imageAlt"
        class="generated-image"
        :class="{ loaded: isLoaded }"
        @load="onImageLoad"
        @error="onImageError"
      />

      <!-- 图片操作栏 -->
      <div class="image-actions">
        <button class="action-btn" @click="downloadImage" title="下载">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
            <polyline points="7 10 12 15 17 10"/>
            <line x1="12" y1="15" x2="12" y2="3"/>
          </svg>
          下载
        </button>
        <button class="action-btn" @click="copyPrompt" title="复制提示词" v-if="prompt">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <rect x="9" y="9" width="13" height="13" rx="2" ry="2"/>
            <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>
          </svg>
          复制提示词
        </button>
        <button class="action-btn" @click="regenerate" title="重新生成">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="23 4 23 10 17 10"/>
            <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/>
          </svg>
          重新生成
        </button>
      </div>

      <!-- 图片信息 -->
      <div v-if="showInfo && (width || height || model)" class="image-info">
        <span v-if="width && height" class="info-item">{{ width }}×{{ height }}</span>
        <span v-if="model" class="info-item">{{ model }}</span>
        <span v-if="seed" class="info-item">Seed: {{ seed }}</span>
      </div>
    </div>

    <!-- 错误状态 -->
    <div v-else class="image-error">
      <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <circle cx="12" cy="12" r="10"/>
        <line x1="12" y1="8" x2="12" y2="12"/>
        <line x1="12" y1="16" x2="12.01" y2="16"/>
      </svg>
      <p class="error-text">{{ errorMessage }}</p>
      <button class="retry-btn" @click="onRetry" v-if="onRetry">重试</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'

export interface ImageData {
  url?: string
  b64Image?: string
  index?: number
  prompt?: string
  negativePrompt?: string
  width?: number
  height?: number
  seed?: number
  model?: string
  status?: 'generating' | 'completed' | 'failed'
  error?: string
}

const props = defineProps<{
  image: ImageData
  showInfo?: boolean
}>()

const emit = defineEmits<{
  regenerate: []
  download: [data: ImageData]
}>()

const isLoading = ref(true)
const isLoaded = ref(false)
const hasError = ref(false)
const errorMessage = ref('生成失败')
const progress = ref(0)
const loadingText = ref('正在生成图片...')

const imageUrl = computed(() => {
  if (props.image.b64Image) {
    return props.image.b64Image
  }
  return props.image.url
})

const imageAlt = computed(() => {
  return props.image.prompt || 'AI 生成的图片'
})

const width = computed(() => props.image.width)
const height = computed(() => props.image.height)
const model = computed(() => props.image.model)
const seed = computed(() => props.image.seed)
const prompt = computed(() => props.image.prompt)

// 监听图片状态变化
watch(() => props.image.status, (status) => {
  if (status === 'generating') {
    isLoading.value = true
    hasError.value = false
    simulateProgress()
  } else if (status === 'completed') {
    isLoading.value = false
    hasError.value = false
  } else if (status === 'failed') {
    isLoading.value = false
    hasError.value = true
    errorMessage.value = props.image.error || '生成失败，请重试'
  }
}, { immediate: true })

// 模拟进度条动画
const simulateProgress = () => {
  progress.value = 0
  const interval = setInterval(() => {
    if (progress.value < 90) {
      progress.value += Math.random() * 15
      if (progress.value > 90) progress.value = 90

      // 更新加载文本
      if (progress.value < 30) {
        loadingText.value = '正在理解您的需求...'
      } else if (progress.value < 60) {
        loadingText.value = '正在生成图片...'
      } else {
        loadingText.value = '正在优化细节...'
      }
    } else {
      clearInterval(interval)
    }
  }, 500)
}

const onImageLoad = () => {
  isLoaded.value = true
  isLoading.value = false
  progress.value = 100
}

const onImageError = () => {
  hasError.value = true
  isLoading.value = false
  errorMessage.value = '图片加载失败'
}

const downloadImage = () => {
  emit('download', props.image)
}

const copyPrompt = () => {
  if (prompt.value) {
    navigator.clipboard.writeText(prompt.value)
  }
}

const regenerate = () => {
  emit('regenerate')
}

// 暴露方法
defineExpose({
  setLoading: (loading: boolean) => { isLoading.value = loading },
  setError: (error: string) => { hasError.value = true; errorMessage.value = error }
})
</script>

<script lang="ts">
export default {
  name: 'ChatImage'
}
</script>

<style scoped>
.chat-image {
  margin: 8px 0;
  border-radius: 12px;
  overflow: hidden;
  background: rgba(0, 0, 0, 0.2);
}

/* 加载状态 */
.image-loading {
  padding: 24px;
  text-align: center;
}

.loading-spinner {
  width: 32px;
  height: 32px;
  margin: 0 auto 16px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #8B5CF6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.loading-text {
  font-size: 13px;
  color: #999;
  margin: 0 0 12px;
}

.loading-progress {
  width: 200px;
  height: 4px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 2px;
  margin: 0 auto;
  overflow: hidden;
}

.progress-bar {
  height: 100%;
  background: linear-gradient(90deg, #8B5CF6, #EC4899);
  border-radius: 2px;
  transition: width 0.3s ease;
}

/* 图片容器 */
.image-container {
  position: relative;
}

.generated-image {
  width: 100%;
  max-width: 400px;
  border-radius: 12px;
  display: block;
  opacity: 0;
  transition: opacity 0.3s ease;
  cursor: pointer;
}

.generated-image.loaded {
  opacity: 1;
}

.generated-image:hover {
  transform: scale(1.02);
  transition: transform 0.3s ease;
}

/* 图片操作栏 */
.image-actions {
  display: flex;
  gap: 8px;
  padding: 12px;
  background: rgba(0, 0, 0, 0.3);
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #999;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
  border-color: rgba(139, 92, 246, 0.3);
}

/* 图片信息 */
.image-info {
  display: flex;
  gap: 12px;
  padding: 8px 12px;
  background: rgba(0, 0, 0, 0.2);
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

.info-item {
  font-size: 11px;
  color: #666;
}

/* 错误状态 */
.image-error {
  padding: 32px 24px;
  text-align: center;
  color: #ef4444;
}

.image-error svg {
  margin: 0 auto 12px;
  opacity: 0.5;
}

.error-text {
  font-size: 13px;
  margin: 0 0 16px;
  color: #999;
}

.retry-btn {
  padding: 8px 16px;
  background: rgba(239, 68, 68, 0.1);
  border: 1px solid rgba(239, 68, 68, 0.3);
  border-radius: 8px;
  color: #ef4444;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.retry-btn:hover {
  background: rgba(239, 68, 68, 0.2);
}
</style>
