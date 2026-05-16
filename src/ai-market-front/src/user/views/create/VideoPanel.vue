<template>
  <div class="video-panel">
    <!-- 左侧：输入区域 -->
    <aside class="sidebar">
      <div class="input-section">
        <!-- 生成模式 -->
        <div class="form-group">
          <label class="form-label">生成模式</label>
          <div class="mode-tabs">
            <button
              :class="['mode-tab', { active: mode === 'text' }]"
              @click="mode = 'text'"
            >
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-5"/>
                <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-5 9.5-9.5z"/>
              </svg>
              文生视频
            </button>
            <button
              :class="['mode-tab', { active: mode === 'image' }]"
              @click="mode = 'image'"
            >
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="3" width="18" height="18" rx="2"/>
                <circle cx="8.5" cy="8.5" r="1.5"/>
                <path d="M21 15l-5-5L5 21"/>
              </svg>
              图生视频
            </button>
          </div>
        </div>

        <!-- 参考图上传（图生视频） -->
        <div v-if="mode === 'image'" class="form-group">
          <label class="form-label">参考图片</label>
          <div
            :class="['upload-area', { 'has-image': referenceImage }]"
            @click="triggerFileUpload"
            @dragover.prevent
            @drop.prevent="handleDrop"
          >
            <input
              ref="fileInput"
              type="file"
              accept="image/*"
              @change="handleFileChange"
              style="display: none"
            >
            <img v-if="referenceImage" :src="referenceImage" class="preview-image" alt="参考图">
            <div v-else class="upload-placeholder">
              <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                <polyline points="17 8 12 3 7 8"/>
                <line x1="12" y1="3" x2="12" y2="15"/>
              </svg>
              <span>点击或拖拽上传首帧图</span>
            </div>
          </div>
          <button v-if="referenceImage" class="clear-image-btn" @click.stop="clearReferenceImage">清除</button>
        </div>

        <!-- 提示词输入 -->
        <div class="form-group">
          <label class="form-label">
            <span>视频描述</span>
            <div class="label-actions">
              <span class="char-count">{{ prompt.length }}/2000</span>
              <button
                class="enhance-btn"
                :disabled="!prompt.trim() || enhancing"
                @click="enhancePrompt"
              >
                <svg v-if="!enhancing" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
                </svg>
                <div v-else class="enhance-spinner"></div>
                {{ enhancing ? '增强中...' : '✨ 增强' }}
              </button>
            </div>
          </label>
          <textarea
            v-model="prompt"
            class="prompt-input"
            :placeholder="mode === 'image' ? '描述视频的运动和变化' : '详细描述你想要生成的视频内容'"
            :disabled="isGenerating || enhancing"
            rows="8"
            maxlength="2000"
          ></textarea>
        </div>

        <!-- 营销风格 -->
        <div class="form-group">
          <label class="form-label">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
            </svg>
            营销风格（可选）
          </label>
          <select v-model="marketingStyle" class="style-select">
            <option value="">不使用营销风格</option>
            <option v-for="(desc, name) in marketingStyles" :key="name" :value="name">
              {{ name }}
            </option>
          </select>
        </div>

        <!-- 时长选择 -->
        <div class="form-group">
          <label class="form-label">视频时长</label>
          <div class="duration-options">
            <button
              v-for="duration in durations"
              :key="duration.value"
              :class="['duration-btn', { active: selectedDuration === duration.value }]"
              @click="selectedDuration = duration.value"
            >
              {{ duration.label }}
            </button>
          </div>
        </div>

        <!-- 分辨率选择 -->
        <div class="form-group">
          <label class="form-label">画面比例</label>
          <div class="ratio-options">
            <button
              v-for="ratio in ratios"
              :key="ratio.value"
              :class="['ratio-btn', { active: selectedRatio === ratio.value }]"
              @click="selectedRatio = ratio.value"
            >
              <div :class="['ratio-preview', ratio.previewClass]"></div>
              <span>{{ ratio.label }}</span>
            </button>
          </div>
        </div>

        <!-- 摄像机运动 -->
        <div class="form-group">
          <label class="form-label">摄像机运动</label>
          <select v-model="cameraMovement" class="style-select">
            <option value="">自动</option>
            <option value="static">静止</option>
            <option value="pan_left">左移</option>
            <option value="pan_right">右移</option>
            <option value="tilt_up">上移</option>
            <option value="tilt_down">下移</option>
            <option value="zoom_in">放大</option>
            <option value="zoom_out">缩小</option>
            <option value="dolly_in">推进</option>
            <option value="dolly_out">拉远</option>
          </select>
        </div>

        <!-- 生成按钮 -->
        <button
          class="generate-btn"
          :class="{ loading: isGenerating }"
          :disabled="!canGenerate || isGenerating || enhancing"
          @click="handleGenerate"
        >
          <div class="btn-icon">
            <svg v-if="!isGenerating" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polygon points="23 7 16 12 23 17 23 7"/>
              <rect x="1" y="5" width="15" height="14" rx="2"/>
            </svg>
            <div v-else class="btn-spinner"></div>
          </div>
          {{ isGenerating ? '生成中...' : '生成视频' }}
        </button>
      </div>
    </aside>

    <!-- 右侧：结果展示 -->
    <main class="result-area">
        <!-- 空状态 -->
        <div v-if="!generatedVideo && !isGenerating" class="empty-state">
          <div class="icon-wrapper">
            <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="rgba(255,255,255,0.15)" stroke-width="1.5">
              <polygon points="23 7 16 12 23 17 23 7"/>
              <rect x="1" y="5" width="15" height="14" rx="2"/>
            </svg>
          </div>
          <h3>AI 视频创作</h3>
          <p>{{ mode === 'image' ? '上传首帧图片，描述视频运动效果' : '描述你想要生成的视频内容' }}</p>
          <div class="features">
            <div class="feature-item">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="20 6 9 17 4 12"/>
              </svg>
              <span>文生视频</span>
            </div>
            <div class="feature-item">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="3" y="3" width="18" height="18" rx="2"/>
                <circle cx="8.5" cy="8.5" r="1.5"/>
              </svg>
              <span>图生视频</span>
            </div>
            <div class="feature-item">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
              </svg>
              <span>营销风格</span>
            </div>
          </div>
        </div>

        <!-- 生成中状态 -->
        <div v-if="isGenerating" class="generating-state">
          <div class="stage-indicator">
            <div :class="['stage', { active: currentStage >= 0 }, { done: currentStage > 0 }]">
              <div class="stage-icon">
                <svg v-if="currentStage > 0" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="20 6 9 17 4 12"/>
                </svg>
                <span v-else>1</span>
              </div>
              <span>提交任务</span>
            </div>
            <div class="stage-line" :class="{ active: currentStage >= 1 }"></div>
            <div :class="['stage', { active: currentStage >= 1 }, { done: currentStage > 1 }]">
              <div class="stage-icon">
                <svg v-if="currentStage > 1" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="20 6 9 17 4 12"/>
                </svg>
                <span v-else>2</span>
              </div>
              <span>排队中</span>
            </div>
            <div class="stage-line" :class="{ active: currentStage >= 2 }"></div>
            <div :class="['stage', { active: currentStage >= 2 }, { done: currentStage > 2 }]">
              <div class="stage-icon">
                <svg v-if="currentStage > 2" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="20 6 9 17 4 12"/>
                </svg>
                <span v-else>3</span>
              </div>
              <span>AI渲染中</span>
            </div>
            <div class="stage-line" :class="{ active: currentStage >= 3 }"></div>
            <div :class="['stage', { active: currentStage >= 3 }, { done: currentStage > 3 }]">
              <div class="stage-icon">
                <svg v-if="currentStage > 3" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="20 6 9 17 4 12"/>
                </svg>
                <span v-else>4</span>
              </div>
              <span>下载中</span>
            </div>
          </div>
          <p class="status-text">{{ statusText }}</p>
          <p v-if="taskId" class="task-id">任务ID: {{ taskId }}</p>
        </div>

        <!-- 视频展示 -->
        <div v-if="generatedVideo" class="video-display">
          <div class="video-wrapper">
            <VideoPlayer :src="generatedVideo.url" :poster="generatedVideo.cover" class="main-video" />
          </div>
          <div class="action-bar">
            <div class="info-section">
              <span class="info-tag">{{ selectedDuration }}秒</span>
              <span class="info-tag">{{ selectedRatio }}</span>
              <span v-if="marketingStyle" class="info-tag marketing">🎯 {{ marketingStyle }}</span>
            </div>
            <div class="action-buttons">
              <button class="action-btn primary" @click="downloadVideo">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                  <polyline points="7 10 12 15 17 10"/>
                  <line x1="12" y1="15" x2="12" y2="3"/>
                </svg>
                下载
              </button>
            </div>
          </div>
        </div>
      </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useUserStore } from '@/user/stores/user'
import { VideoPlayer } from '@/user/components'
import { videoApi } from '@/shared/api'
import { useToast } from '@/shared/composables/useToast'

const toast = useToast()
const userStore = useUserStore()

// ---- localStorage 持久化 key ----
const TASK_STORAGE_KEY = 'video_generation_task'

interface PersistedTask {
  taskId: string
  prompt: string
  mode: 'text' | 'image'
  selectedDuration: number
  selectedRatio: string
  marketingStyle: string
  cameraMovement: string
  videoUrl?: string
  coverUrl?: string
  inProgress: boolean
}

function saveTaskState() {
  const state: PersistedTask = {
    taskId: taskId.value,
    prompt: prompt.value,
    mode: mode.value,
    selectedDuration: selectedDuration.value,
    selectedRatio: selectedRatio.value,
    marketingStyle: marketingStyle.value,
    cameraMovement: cameraMovement.value,
    videoUrl: generatedVideo.value?.url,
    coverUrl: generatedVideo.value?.cover,
    inProgress: isGenerating.value && !!taskId.value
  }
  localStorage.setItem(TASK_STORAGE_KEY, JSON.stringify(state))
}

function clearTaskState() {
  localStorage.removeItem(TASK_STORAGE_KEY)
}

function loadTaskState(): PersistedTask | null {
  try {
    const raw = localStorage.getItem(TASK_STORAGE_KEY)
    if (!raw) return null
    return JSON.parse(raw) as PersistedTask
  } catch {
    return null
  }
}

// ---- 轮询定时器 ----
let pollTimer: ReturnType<typeof setInterval> | null = null

function startPolling() {
  stopPolling()
  pollTimer = setInterval(async () => {
    try {
      const { data } = await videoApi.getTaskStatus(taskId.value)
      const status = data?.status
      // 火山引擎API返回 "succeeded"，后端REST接口也可能返回 "completed"
      if (status === 'succeeded' || status === 'completed' || status === 'success') {
        stopPolling()
        isGenerating.value = false
        currentStage.value = 4
        statusText.value = '视频生成完成！'
        generatedVideo.value = {
          url: data?.videoUrl || '',
          cover: data?.coverUrl
        }
        saveTaskState()
      } else if (status === 'failed' || status === 'error' || status === 'cancelled') {
        stopPolling()
        isGenerating.value = false
        statusText.value = data?.message || '生成失败'
        clearTaskState()
      } else if (status === 'generating' || status === 'processing' || status === 'running') {
        currentStage.value = 2
        statusText.value = data?.message || 'AI正在渲染视频...'
      } else if (status === 'queued' || status === 'pending' || status === 'in_queue') {
        currentStage.value = 1
        statusText.value = data?.message || '任务排队中...'
      }
    } catch {
      // 轮询失败不提示，静默重试
    }
  }, 1000)
}

function stopPolling() {
  if (pollTimer) {
    clearInterval(pollTimer)
    pollTimer = null
  }
}

const mode = ref<'text' | 'image'>('text')
const prompt = ref('')
const marketingStyle = ref('')
const selectedDuration = ref(5)
const selectedRatio = ref('16:9')
const cameraMovement = ref('')
const isGenerating = ref(false)
const enhancing = ref(false)
const currentStage = ref(0) // 0:提交中, 1:排队中, 2:渲染中, 3:下载中
const statusText = ref('')
const taskId = ref('')
const referenceImage = ref('')
const referenceImageBase64 = ref('')

const generatedVideo = ref<{ url: string; cover?: string } | null>(null)

const marketingStyles = ref<Record<string, string>>({})

const durations = [
  { value: 5, label: '5秒' },
  { value: 10, label: '10秒' },
  { value: 15, label: '15秒' },
  { value: 30, label: '30秒' }
]

const ratios = [
  { value: '16:9', label: '16:9', previewClass: 'landscape' },
  { value: '9:16', label: '9:16', previewClass: 'portrait' },
  { value: '1:1', label: '1:1', previewClass: 'square' }
]

const canGenerate = computed(() => {
  if (mode.value === 'image') {
    return referenceImageBase64.value && prompt.value.trim()
  }
  return prompt.value.trim()
})

// 增强提示词
async function enhancePrompt() {
  if (!prompt.value.trim() || enhancing.value) return

  const originalPrompt = prompt.value
  enhancing.value = true

  try {
    const { data } = await videoApi.enhancePrompt(originalPrompt)
    if (data?.enhancedPrompt) {
      prompt.value = data.enhancedPrompt
    } else {
      throw new Error('增强失败：未返回有效的增强结果')
    }
  } catch (error: any) {
    console.error('增强提示词失败:', error)
    toast.error('增强失败：' + (error?.response?.data?.message || error?.message || '请稍后重试'))
  } finally {
    enhancing.value = false
  }
}

onMounted(async () => {
  try {
    const token = userStore.token || JSON.parse(localStorage.getItem('ai-market-user') || '{}').token || ''
    const response = await fetch('/api/video/marketing-styles', {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })
    const data = await response.json()
    if (data.code === 200) {
      marketingStyles.value = data.data || {}
    }
  } catch (e) {
    console.error('获取营销风格失败', e)
  }

  // 恢复之前的生成任务
  const saved = loadTaskState()
  if (saved) {
    prompt.value = saved.prompt
    mode.value = saved.mode
    selectedDuration.value = saved.selectedDuration
    selectedRatio.value = saved.selectedRatio
    marketingStyle.value = saved.marketingStyle
    cameraMovement.value = saved.cameraMovement
    taskId.value = saved.taskId

    if (saved.videoUrl) {
      // 已完成的任务，直接恢复结果
      generatedVideo.value = {
        url: saved.videoUrl,
        cover: saved.coverUrl
      }
    } else if (saved.inProgress && saved.taskId) {
      // 还在生成中的任务，恢复生成状态并开始轮询
      isGenerating.value = true
      currentStage.value = 1
      statusText.value = '正在恢复任务状态...'
      startPolling()
    } else {
      // 异常状态，清理
      clearTaskState()
    }
  }
})

onUnmounted(() => {
  stopPolling()
})

function triggerFileUpload() {
  const input = document.querySelector('input[type="file"]') as HTMLInputElement
  input?.click()
}

function handleFileChange(event: Event) {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]
  if (file) {
    processFile(file)
  }
}

function handleDrop(event: DragEvent) {
  const file = event.dataTransfer?.files[0]
  if (file && file.type.startsWith('image/')) {
    processFile(file)
  }
}

function processFile(file: File) {
  const reader = new FileReader()
  reader.onload = (e) => {
    referenceImage.value = e.target?.result as string
    referenceImageBase64.value = (e.target?.result as string).split(',')[1]
  }
  reader.readAsDataURL(file)
}

function clearReferenceImage() {
  referenceImage.value = ''
  referenceImageBase64.value = ''
  const input = document.querySelector('input[type="file"]') as HTMLInputElement
  if (input) input.value = ''
}

async function handleGenerate() {
  if (isGenerating.value) {
    toast.warning('当前有任务正在生成中，请等待完成后再提交新任务')
    return
  }
  if (!canGenerate.value) return

  stopPolling()
  clearTaskState()
  generatedVideo.value = null
  isGenerating.value = true
  currentStage.value = 0
  statusText.value = '正在提交任务...'

  try {
    // 构建包含所有参数的消息
    let fullMessage = prompt.value

    // 添加时长参数
    if (selectedDuration.value !== 5) {
      fullMessage += ` ${selectedDuration.value}秒`
    }

    // 添加比例参数
    if (selectedRatio.value === '9:16') {
      fullMessage += ' 竖版'
    } else if (selectedRatio.value === '1:1') {
      fullMessage += ' 方形'
    }

    // 添加营销风格（直接拼接风格名称）
    if (marketingStyle.value) {
      fullMessage += ' ' + marketingStyle.value
    }

    // 获取token（优先从store，兜底从localStorage）
    const token = userStore.token || JSON.parse(localStorage.getItem('ai-market-user') || '{}').token || ''

    // 构建请求数据
    const requestData: any = { message: fullMessage }

    // 如果有参考图（图生视频），添加图片数据
    if (mode.value === 'image' && referenceImageBase64.value) {
      requestData.frameBinary = referenceImageBase64.value
    }

    const response = await fetch('/api/video/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify(requestData)
    })

    const reader = response.body?.getReader()
    const decoder = new TextDecoder()

    if (!reader) throw new Error('无法读取响应流')

    let buffer = ''
    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        if (line.startsWith('data:')) {
          const data = line.slice(5).trim()
          if (!data || data === '[DONE]') continue

          try {
            const parsed = JSON.parse(data)
            console.log('SSE事件:', parsed)
            if (parsed.type === 'video') {
              if (parsed.status === 'start' || parsed.status === 'submitting') {
                currentStage.value = 0
                statusText.value = parsed.message || '正在提交任务...'
              } else if (parsed.status === 'submitted') {
                taskId.value = parsed.data?.taskId || ''
                currentStage.value = 1
                statusText.value = '任务已提交'
                saveTaskState()
              } else if (parsed.status === 'queued') {
                currentStage.value = 1
                statusText.value = parsed.message || '任务排队中...'
              } else if (parsed.status === 'generating') {
                currentStage.value = 2
                statusText.value = parsed.message || 'AI正在渲染视频...'
              } else if (parsed.status === 'processing') {
                statusText.value = parsed.message || '处理中...'
              } else if (parsed.status === 'downloading') {
                currentStage.value = 3
                statusText.value = parsed.message || '正在下载视频到本地...'
              } else if (parsed.status === 'completed') {
                isGenerating.value = false
                currentStage.value = 4
                statusText.value = '视频生成完成！'
                generatedVideo.value = {
                  url: parsed.data?.videoUrl || '',
                  cover: parsed.data?.thumbnailUrl
                }
                saveTaskState()
                console.log('视频生成完成，generatedVideo:', generatedVideo.value)
              } else if (parsed.status === 'error') {
                clearTaskState()
                throw new Error(parsed.message || '生成失败')
              } else if (parsed.status === 'timeout') {
                clearTaskState()
                throw new Error(parsed.message || '生成超时')
              }
            }
          } catch (e) {
            console.warn('SSE数据解析失败:', data, e)
          }
        }
      }
    }
  } catch (error: any) {
    toast.error('生成失败：' + (error.message || '未知错误'))
    statusText.value = '生成失败'
    clearTaskState()
  } finally {
    // SSE流结束后，如果还没收到completed事件但有taskId，降级到轮询检查最终状态
    if (isGenerating.value && taskId.value) {
      try {
        const { data } = await videoApi.getTaskStatus(taskId.value)
        if (data?.status === 'succeeded' || data?.status === 'completed' || data?.status === 'success') {
          generatedVideo.value = {
            url: data?.videoUrl || '',
            cover: data?.coverUrl
          }
          currentStage.value = 4
          statusText.value = '视频生成完成！'
          saveTaskState()
        } else if (!data?.status || data?.status === 'failed' || data?.status === 'error') {
          clearTaskState()
        } else {
          // 任务仍在进行中，启动轮询继续等待
          startPolling()
          return  // 不设置 isGenerating = false，让轮询继续
        }
      } catch {
        // 最终状态检查失败，清理
        clearTaskState()
      }
    }
    isGenerating.value = false
  }
}

async function downloadVideo() {
  if (!generatedVideo.value) return

  try {
    const token = userStore.token || JSON.parse(localStorage.getItem('ai-market-user') || '{}').token || ''
    const response = await fetch(generatedVideo.value.url, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    })

    if (!response.ok) throw new Error('下载失败')

    const blob = await response.blob()
    const url = URL.createObjectURL(blob)

    const link = document.createElement('a')
    link.href = url
    link.download = `ai-video-${Date.now()}.mp4`
    link.click()

    URL.revokeObjectURL(url)
  } catch (e) {
    console.error('下载失败', e)
    toast.error('下载失败，请重试')
  }
}

</script>

<script lang="ts">
export default {
  name: 'VideoPanel'
}
</script>

<style scoped>
.video-panel {
  display: flex;
  height: 100%;
}

/* 左侧边栏 */
.sidebar {
  width: 420px;
  display: flex;
  flex-direction: column;
  gap: 24px;
  padding: 24px;
  border-right: 1px solid rgba(255, 255, 255, 0.06);
  overflow-y: auto;
  flex-shrink: 0;
}

@media (max-width: 1024px) {
  .video-panel {
    flex-direction: column;
  }
  .sidebar {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  }
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.form-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #999;
  font-weight: 500;
}

/* 模式选择 */
.mode-tabs {
  display: flex;
  gap: 8px;
}

.mode-tab {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 10px;
  color: #999;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.mode-tab:hover {
  background: rgba(255, 255, 255, 0.05);
}

.mode-tab.active {
  background: rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.3);
  color: #fff;
}

/* 上传区域 */
.upload-area {
  width: 100%;
  height: 140px;
  border: 2px dashed rgba(255, 255, 255, 0.15);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.2s;
  overflow: hidden;
  position: relative;
  z-index: 1;
}

.upload-area:hover {
  border-color: rgba(102, 126, 234, 0.5);
  background: rgba(102, 126, 234, 0.05);
}

.upload-area.has-image {
  border: none;
  padding: 0;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-placeholder {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #666;
}

.clear-image-btn {
  align-self: flex-end;
  font-size: 11px;
  color: #f43f5e;
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px 8px;
}

/* 输入框 */
.prompt-input {
  width: 100%;
  padding: 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  color: #fff;
  font-size: 15px;
  line-height: 1.6;
  resize: vertical;
  font-family: inherit;
  min-height: 160px;
}

.prompt-input:focus {
  outline: none;
  border-color: #667eea;
}

.prompt-input::placeholder {
  color: #666;
}

.char-count {
  text-align: right;
  font-size: 11px;
  color: #666;
}

.label-actions {
  display: flex;
  align-items: center;
  gap: 12px;
}

.enhance-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 4px 10px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 12px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.enhance-btn:hover:not(:disabled) {
  opacity: 0.9;
  transform: translateY(-1px);
}

.enhance-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.enhance-spinner {
  width: 12px;
  height: 12px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

/* 下拉选择 */
.style-select {
  width: 100%;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
}

.style-select:focus {
  outline: none;
  border-color: #667eea;
}

.style-select option {
  background: #1a1a1a;
}

/* 时长选择 */
.duration-options {
  display: flex;
  gap: 8px;
}

.duration-btn {
  flex: 1;
  padding: 12px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  color: #999;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.duration-btn:hover {
  background: rgba(255, 255, 255, 0.05);
}

.duration-btn.active {
  background: rgba(102, 126, 234, 0.2);
  border-color: #667eea;
  color: #fff;
}

/* 比例选择 */
.ratio-options {
  display: flex;
  gap: 8px;
}

.ratio-btn {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  color: #999;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.ratio-btn:hover {
  background: rgba(255, 255, 255, 0.05);
}

.ratio-btn.active {
  background: rgba(102, 126, 234, 0.2);
  border-color: #667eea;
  color: #fff;
}

.ratio-preview {
  border: 2px solid #666;
}

.ratio-preview.landscape { width: 32px; height: 18px; }
.ratio-preview.portrait { width: 18px; height: 32px; }
.ratio-preview.square { width: 24px; height: 24px; }

.ratio-btn.active .ratio-preview {
  border-color: #667eea;
}

/* 生成按钮 */
.generate-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  color: #fff;
  font-size: 16px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.generate-btn:hover:not(:disabled) {
  opacity: 0.9;
  transform: translateY(-1px);
}

.generate-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-spinner {
  width: 18px;
  height: 18px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 右侧结果区 */
.result-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  padding: 24px;
  overflow: hidden;
}

/* 空状态 */
.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  text-align: center;
  min-height: 400px;
}

.icon-wrapper {
  margin-bottom: 20px;
}

.empty-state h3 {
  font-size: 20px;
  font-weight: 500;
  color: #fff;
  margin: 0 0 12px;
}

.empty-state p {
  font-size: 14px;
  color: #666;
  margin: 0 0 24px;
}

.features {
  display: flex;
  gap: 24px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #667eea;
  font-size: 12px;
}

/* 生成中状态 */
.generating-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 400px;
}

/* 阶段指示器 */
.stage-indicator {
  display: flex;
  align-items: center;
  gap: 8px;
  margin-bottom: 32px;
}

.stage {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
  color: #666;
  font-size: 12px;
}

.stage-icon {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.05);
  border: 2px solid rgba(255, 255, 255, 0.1);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 500;
  color: #666;
  transition: all 0.3s;
}

.stage.active .stage-icon {
  background: rgba(102, 126, 234, 0.2);
  border-color: #667eea;
  color: #667eea;
}

.stage.done .stage-icon {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-color: transparent;
  color: #fff;
}

.stage-line {
  width: 48px;
  height: 2px;
  background: rgba(255, 255, 255, 0.1);
  transition: all 0.3s;
}

.stage-line.active {
  background: linear-gradient(90deg, #667eea 0%, #764ba2 100%);
}

.status-text {
  font-size: 16px;
  color: #999;
  margin-bottom: 8px;
}

.task-id {
  font-size: 12px;
  color: #666;
}

/* 视频展示 */
.video-display {
  flex: 1;
  display: flex;
  flex-direction: column;
  height: 100%;
  min-height: 0;
}

.video-wrapper {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.4);
  border-radius: 12px;
  overflow: hidden;
  min-height: 0;
}

.main-video {
  width: 100%;
  height: 100%;
  border-radius: 8px;
  min-height: 0;
}

/* 操作栏 */
.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 12px;
  margin-top: 16px;
}

.info-section {
  display: flex;
  gap: 12px;
}

.info-tag {
  font-size: 12px;
  padding: 4px 10px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 6px;
  color: #999;
}

.info-tag.marketing {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.2));
  color: #a78bfa;
}

.action-buttons {
  display: flex;
  gap: 8px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  color: #999;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.08);
  color: #fff;
}

.action-btn.primary {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  color: #fff;
}

.action-btn.primary:hover {
  opacity: 0.9;
}
</style>
