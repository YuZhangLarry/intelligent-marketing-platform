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
            rows="4"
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
          <div class="progress-ring">
            <svg width="120" height="120">
              <circle
                cx="60"
                cy="60"
                r="50"
                fill="none"
                stroke="rgba(255,255,255,0.1)"
                stroke-width="8"
              />
              <circle
                cx="60"
                cy="60"
                r="50"
                fill="none"
                stroke="url(#gradient)"
                stroke-width="8"
                stroke-linecap="round"
                :stroke-dasharray="progress * 314"
                stroke-dashoffset="314"
                class="progress-circle"
              />
              <defs>
                <linearGradient id="gradient" x1="0%" y1="0%" x2="100%" y2="100%">
                  <stop offset="0%" stop-color="#667eea"/>
                  <stop offset="100%" stop-color="#764ba2"/>
                </linearGradient>
              </defs>
            </svg>
            <div class="progress-text">{{ Math.round(progress * 100) }}%</div>
          </div>
          <p class="status-text">{{ statusText }}</p>
          <p v-if="taskId" class="task-id">任务ID: {{ taskId }}</p>
        </div>

        <!-- 视频展示 -->
        <div v-if="generatedVideo" class="video-display">
          <div class="video-container">
            <video :src="generatedVideo.url" controls class="main-video"></video>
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
              <button class="action-btn" @click="handleRegenerate">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="23 4 23 10 17 10"/>
                  <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/>
                </svg>
                重新生成
              </button>
            </div>
          </div>
        </div>
      </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/user/stores/user'

const userStore = useUserStore()

const mode = ref<'text' | 'image'>('text')
const prompt = ref('')
const marketingStyle = ref('')
const selectedDuration = ref(5)
const selectedRatio = ref('16:9')
const cameraMovement = ref('')
const isGenerating = ref(false)
const enhancing = ref(false)
const progress = ref(0)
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
    const token = userStore.token || ''
    const response = await fetch('/api/video/enhance-prompt', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({ prompt: originalPrompt })
    })

    const data = await response.json()
    if (data.code === 200 && data.data?.enhancedPrompt) {
      prompt.value = data.data.enhancedPrompt
    } else {
      throw new Error(data.message || '增强失败')
    }
  } catch (error: any) {
    console.error('增强提示词失败:', error)
    alert('增强失败：' + (error.message || '请稍后重试'))
  } finally {
    enhancing.value = false
  }
}

onMounted(async () => {
  try {
    const token = userStore.token || ''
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
  if (!canGenerate.value || isGenerating.value) return

  isGenerating.value = true
  progress.value = 0
  statusText.value = '正在提交任务...'

  try {
    const requestBody: any = {
      prompt: prompt.value,
      mode: mode.value === 'image' ? 'image_binary' : 'text',
      duration: selectedDuration.value,
      aspectRatio: selectedRatio.value,
      model: 'doubao-seedance-1-0-pro-250528'
    }

    if (marketingStyle.value) {
      requestBody.marketingStyle = marketingStyle.value
    }
    if (cameraMovement.value) {
      requestBody.cameraMovement = cameraMovement.value
    }
    if (mode.value === 'image' && referenceImageBase64.value) {
      requestBody.frameBinary = referenceImageBase64.value
    }

    // 获取token
    const token = userStore.token || ''

    const response = await fetch('/api/video/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({ message: prompt.value })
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
            if (parsed.type === 'video') {
              if (parsed.status === 'submitted') {
                taskId.value = parsed.data?.taskId || ''
                statusText.value = '任务已提交，正在生成中...'
              } else if (parsed.status === 'processing') {
                progress.value = (parsed.data?.progress || 0) / 100
                statusText.value = parsed.message || '正在生成中...'
              } else if (parsed.status === 'completed') {
                progress.value = 1
                statusText.value = '视频生成完成！'
                generatedVideo.value = {
                  url: parsed.data?.videoUrl || '',
                  cover: parsed.data?.coverUrl
                }
              } else if (parsed.status === 'error') {
                throw new Error(parsed.message || '生成失败')
              }
            }
          } catch (e) {
            // ignore parse errors
          }
        }
      }
    }
  } catch (error: any) {
    alert('生成失败：' + (error.message || '未知错误'))
    statusText.value = '生成失败'
  } finally {
    isGenerating.value = false
  }
}

function downloadVideo() {
  if (!generatedVideo.value) return
  const link = document.createElement('a')
  link.href = generatedVideo.value.url
  link.download = `ai-video-${Date.now()}.mp4`
  link.click()
}

function handleRegenerate() {
  if (canGenerate.value) {
    handleGenerate()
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
  width: 340px;
  display: flex;
  flex-direction: column;
  gap: 16px;
  padding: 20px;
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
  gap: 8px;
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
  padding: 10px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 10px;
  color: #999;
  font-size: 13px;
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
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  color: #fff;
  font-size: 14px;
  resize: vertical;
  font-family: inherit;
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
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 10px;
  color: #fff;
  font-size: 13px;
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
  padding: 10px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  color: #999;
  font-size: 13px;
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
  gap: 6px;
  padding: 10px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  color: #999;
  font-size: 12px;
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

.progress-ring {
  position: relative;
  margin-bottom: 24px;
}

.progress-circle {
  transform: rotate(-90deg);
  transition: stroke-dashoffset 0.3s;
}

.progress-text {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  font-size: 24px;
  font-weight: 600;
  color: #fff;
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
}

.video-container {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.4);
  border-radius: 12px;
  overflow: hidden;
}

.main-video {
  max-width: 100%;
  max-height: 450px;
  border-radius: 8px;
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
