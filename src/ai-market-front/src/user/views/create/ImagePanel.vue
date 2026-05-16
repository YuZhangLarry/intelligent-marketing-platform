<template>
  <div class="image-panel">
    <!-- 左侧：控制面板 -->
    <aside class="sidebar">
      <!-- 生成模式选择 -->
      <div class="control-group">
        <label class="control-label">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="3"/>
            <path d="M12 1v6m0 6v6M4.93 4.93l4.24 4.24m8.48 0l4.24-4.24M1 12h6m6 0h6M4.93 19.07l4.24-4.24m8.48 0l4.24 4.24"/>
          </svg>
          生成模式
        </label>
        <div class="mode-options">
          <button
            :class="['mode-btn', { active: mode === 'text' }]"
            @click="mode = 'text'"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-5"/>
              <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-5 9.5-9.5z"/>
            </svg>
            文生图
          </button>
          <button
            :class="['mode-btn', { active: mode === 'image' }]"
            @click="mode = 'image'"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="18" height="18" rx="2"/>
              <circle cx="8.5" cy="8.5" r="1.5"/>
              <path d="M21 15l-5-5L5 21"/>
            </svg>
            图生图
          </button>
        </div>
      </div>

      <!-- 参考图上传（图生图模式） -->
      <div v-if="mode === 'image'" class="control-group">
        <label class="control-label">参考图片</label>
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
            <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
              <polyline points="17 8 12 3 7 8"/>
              <line x1="12" y1="3" x2="12" y2="15"/>
            </svg>
            <span>点击或拖拽上传</span>
          </div>
        </div>
        <button v-if="referenceImage" class="clear-btn" @click.stop="clearReferenceImage">清除</button>
      </div>

      <!-- 提示词输入 -->
      <div class="control-group">
        <label class="control-label">
          <div class="label-left">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-5"/>
              <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-5 9.5-9.5z"/>
            </svg>
            画面描述
          </div>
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
          class="prompt-textarea"
          :placeholder="mode === 'image' ? '描述你想要修改的内容' : '描述你想要生成的画面'"
          :disabled="isGenerating || enhancing"
          rows="8"
          maxlength="2000"
        ></textarea>
      </div>

      <!-- 营销风格选择 -->
      <div class="control-group">
        <label class="control-label">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
          </svg>
          营销风格（可选）
        </label>
        <select v-model="marketingStyle" class="style-select">
          <option value="">不使用营销风格</option>
          <option v-for="(desc, name) in marketingStyles" :key="name" :value="name">
            {{ name }} - {{ desc }}
          </option>
        </select>
      </div>

      <!-- 艺术风格选择 -->
      <div class="control-group">
        <label class="control-label">艺术风格</label>
        <div class="style-options">
          <button
            v-for="style in styles"
            :key="style.value"
            :class="['style-option', { active: selectedStyle === style.value }]"
            @click="selectedStyle = style.value"
          >
            <span class="style-emoji">{{ style.emoji }}</span>
            <span class="style-name">{{ style.label }}</span>
          </button>
        </div>
      </div>

      <!-- 尺寸选择 -->
      <div class="control-group">
        <label class="control-label">尺寸</label>
        <div class="size-options">
          <button
            v-for="size in sizes"
            :key="size.value"
            :class="['size-option', { active: selectedSize === size.value }]"
            @click="selectedSize = size.value"
          >
            <div class="size-preview" :class="size.previewClass"></div>
            <span>{{ size.label }}</span>
          </button>
        </div>
      </div>

      <!-- 高级选项 -->
      <div class="control-group">
        <button class="accordion-trigger" @click="showAdvanced = !showAdvanced">
          <span>高级选项</span>
          <svg :class="['chevron', { open: showAdvanced }]" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="6 9 12 15 18 9"/>
          </svg>
        </button>
        <div v-show="showAdvanced" class="accordion-content">
          <div class="advanced-options">
            <div class="option-row">
              <label>负向提示词</label>
              <textarea
                v-model="negativePrompt"
                class="small-input"
                placeholder="不希望出现的内容，例如：低质量、模糊、变形..."
                rows="2"
              ></textarea>
            </div>
            <div v-if="mode === 'image'" class="option-row">
              <label>重绘强度</label>
              <input
                v-model.number="strength"
                type="range"
                min="0.1"
                max="1"
                step="0.1"
                class="range-input"
              >
              <span class="range-value">{{ strength }}</span>
            </div>
            <div class="option-row">
              <label>随机种子</label>
              <input
                v-model.number="seed"
                type="number"
                class="small-input"
                placeholder="留空则随机"
              >
            </div>
          </div>
        </div>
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
            <path d="M12 19l7-7 3 3-7-7-7 7-7-7 3 3 7-7z"/>
            <path d="M12 19V5"/>
          </svg>
          <div v-else class="btn-spinner"></div>
        </div>
        {{ isGenerating ? '生成中...' : '立即生成' }}
      </button>

      <!-- 生成历史 -->
      <div v-if="generatedImages.length > 0" class="history-section">
        <div class="history-header">
          <span>历史记录</span>
          <button class="clear-btn" @click="clearHistory">清空</button>
        </div>
        <div class="history-list">
          <div
            v-for="(img, index) in generatedImages"
            :key="img.id"
            :class="['history-item', { active: selectedImageIndex === index }]"
            @click="selectedImageIndex = index"
          >
            <img :src="img.url" alt="">
          </div>
        </div>
      </div>
    </aside>

    <!-- 右侧：结果展示 -->
    <main class="result-area">
      <!-- 空状态 -->
      <div v-if="!selectedImage && !isGenerating" class="empty-state">
        <div class="empty-icon">
          <svg width="80" height="80" viewBox="0 0 24 24" fill="none" stroke="rgba(255,255,255,0.1)" stroke-width="1">
            <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
            <circle cx="8.5" cy="8.5" r="1.5"/>
            <path d="M21 15l-5-5L5 21"/>
          </svg>
        </div>
        <h3>{{ mode === 'image' ? '图生图创作' : 'AI 创作中心' }}</h3>
        <p>{{ mode === 'image' ? '上传参考图并描述修改内容' : '在左侧输入描述，点击生成按钮开始创作' }}</p>
      </div>

      <!-- 生成中状态 -->
      <div v-if="isGenerating" class="generating-state">
        <div class="loading-animation">
          <div class="loading-bar"></div>
          <div class="loading-bar delay-1"></div>
          <div class="loading-bar delay-2"></div>
        </div>
        <p class="loading-text">{{ loadingText }}</p>
      </div>

      <!-- 图片展示 -->
      <div v-if="selectedImage" class="image-display">
        <div class="image-container">
          <img :src="selectedImage.url" alt="Generated Image" class="main-image">
        </div>

        <!-- 操作栏 -->
        <div class="action-bar">
          <div class="info-section">
            <span class="info-item">{{ selectedImage.width }}×{{ selectedImage.height }}</span>
            <span class="info-item" v-if="selectedImage.style">{{ styleName(selectedImage.style) }}</span>
            <span class="info-item marketing-tag" v-if="selectedImage.marketingStyle">
              🎯 {{ selectedImage.marketingStyle }}
            </span>
          </div>
          <div class="action-buttons">
            <button class="action-btn primary" @click="downloadImage">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                <polyline points="7 10 12 15 17 10"/>
                <line x1="12" y1="15" x2="12" y2="3"/>
              </svg>
              下载
            </button>
            <button class="action-btn" @click="copyPrompt">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="9" y="9" width="13" height="13" rx="2" ry="2"/>
                <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1a2 2 0 0 1-2 2h-2"/>
              </svg>
              复制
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
import { imageApi } from '@/shared/api'
import { useUserStore } from '@/user/stores/user'
import { useToast } from '@/shared/composables/useToast'

const toast = useToast()
const userStore = useUserStore()

const mode = ref<'text' | 'image'>('text')
const prompt = ref('')
const negativePrompt = ref('')
const selectedStyle = ref('realism')
const selectedSize = ref('1:1')
const marketingStyle = ref('')
const seed = ref<number | undefined>()
const strength = ref(0.7)
const showAdvanced = ref(false)
const isGenerating = ref(false)
const enhancing = ref(false)
const loadingText = ref('正在初始化...')
const selectedImageIndex = ref(0)
const referenceImage = ref('')
const referenceImageBase64 = ref('')

const generatedImages = ref<Array<{
  id: string
  url: string
  prompt: string
  width: number
  height: number
  style: string
  marketingStyle?: string
}>>([])

const selectedImage = computed(() => generatedImages.value[selectedImageIndex.value] || null)

const canGenerate = computed(() => {
  if (mode.value === 'image') {
    return referenceImageBase64.value && prompt.value.trim()
  }
  return prompt.value.trim()
})

const marketingStyles = ref<Record<string, string>>({})

const styles = [
  { value: 'realism', label: '写实', emoji: '📷' },
  { value: 'anime', label: '动漫', emoji: '🎨' },
  { value: 'cinematic', label: '电影', emoji: '🎬' },
  { value: 'watercolor', label: '水彩', emoji: '🖼️' },
  { value: 'oil_painting', label: '油画', emoji: '🖌️' },
  { value: '3d', label: '3D', emoji: '🎮' },
  { value: 'pencil_sketch', label: '素描', emoji: '✏️' }
]

const sizes = [
  { value: '1:1', label: '1:1', previewClass: 'square', width: 1024, height: 1024 },
  { value: '16:9', label: '16:9', previewClass: 'landscape', width: 1344, height: 768 },
  { value: '9:16', label: '9:16', previewClass: 'portrait', width: 768, height: 1344 },
  { value: '4:3', label: '4:3', previewClass: 'standard', width: 1024, height: 768 },
  { value: '3:4', label: '3:4', previewClass: 'portrait-standard', width: 768, height: 1024 }
]

const loadingMessages = [
  '正在解析您的描述...',
  '正在构建画面...',
  'AI 正在创作中...',
  '正在优化细节...'
]

onMounted(async () => {
  try {
    const token = userStore.token || JSON.parse(localStorage.getItem('ai-market-user') || '{}').token || ''
    const response = await fetch('/api/image/marketing-styles', {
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

function styleName(style: string) {
  const s = styles.find(s => s.value === style)
  return s?.label || style
}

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
    // 转换为base64（去掉data:image/xxx;base64,前缀）
    const base64 = e.target?.result as string
    referenceImageBase64.value = base64.split(',')[1]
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
  let msgIndex = 0
  loadingText.value = loadingMessages[0]

  const messageInterval = setInterval(() => {
    msgIndex = (msgIndex + 1) % loadingMessages.length
    loadingText.value = loadingMessages[msgIndex]
  }, 2500)

  try {
    // 获取选中尺寸对应的宽高
    const sizeInfo = sizes.find(s => s.value === selectedSize.value) || sizes[0]

    const requestBody: any = {
      prompt: prompt.value,
      mode: mode.value,
      style: selectedStyle.value,
      width: sizeInfo.width,
      height: sizeInfo.height,
      count: 1
    }

    if (negativePrompt.value) {
      requestBody.negativePrompt = negativePrompt.value
    }
    if (marketingStyle.value) {
      requestBody.marketingStyle = marketingStyle.value
    }
    if (mode.value === 'image' && referenceImageBase64.value) {
      requestBody.binary = referenceImageBase64.value
      requestBody.strength = strength.value
    }
    if (seed.value) {
      requestBody.seed = seed.value
    }

    // 获取token（优先从store，兜底从localStorage）
    const token = userStore.token || JSON.parse(localStorage.getItem('ai-market-user') || '{}').token || ''

    const response = await fetch('/api/image/generate', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify(requestBody)
    })

    const data = await response.json()

    if (data.code === 200 && data.data && data.data.length > 0) {
      const imageData = data.data[0]
      const sizeInfo = sizes.find(s => s.value === selectedSize.value) || sizes[0]

      generatedImages.value.unshift({
        id: Date.now().toString(),
        url: imageData.url,
        prompt: prompt.value,
        width: sizeInfo.width,
        height: sizeInfo.height,
        style: selectedStyle.value,
        marketingStyle: marketingStyle.value || undefined
      })
      selectedImageIndex.value = 0
    } else {
      toast.error('生成失败：' + (data.message || '未知错误'))
    }
  } catch (error: any) {
    toast.error('生成失败：' + (error.message || '未知错误'))
  } finally {
    clearInterval(messageInterval)
    isGenerating.value = false
  }
}

function downloadImage() {
  if (!selectedImage.value) return
  const link = document.createElement('a')
  link.href = selectedImage.value.url
  link.download = `ai-image-${Date.now()}.png`
  link.click()
}

function copyPrompt() {
  if (selectedImage.value) {
    navigator.clipboard.writeText(selectedImage.value.prompt)
    toast.success('提示词已复制')
  }
}

function handleRegenerate() {
  if (canGenerate.value) {
    handleGenerate()
  }
}

function clearHistory() {
  generatedImages.value = []
  selectedImageIndex.value = 0
}

// 增强提示词
async function enhancePrompt() {
  if (!prompt.value.trim() || enhancing.value) return

  const originalPrompt = prompt.value
  enhancing.value = true

  try {
    const { data } = await imageApi.enhancePrompt(originalPrompt)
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
</script>

<script lang="ts">
export default {
  name: 'ImagePanel'
}
</script>

<style scoped>
.image-panel {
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
}

.control-group {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.control-label {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 6px;
  font-size: 13px;
  color: #999;
  font-weight: 500;
}

.label-left {
  display: flex;
  align-items: center;
  gap: 6px;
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

/* 模式选择 */
.mode-options {
  display: flex;
  gap: 8px;
}

.mode-btn {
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

.mode-btn:hover {
  background: rgba(255, 255, 255, 0.05);
}

.mode-btn.active {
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

.upload-placeholder svg {
  color: #999;
}

.clear-btn {
  align-self: flex-end;
  font-size: 11px;
  color: #f43f5e;
  background: none;
  border: none;
  cursor: pointer;
  padding: 4px 8px;
}

.clear-btn:hover {
  text-decoration: underline;
}

/* 风格选择 */
.style-select {
  width: 100%;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
}

.style-select:focus {
  outline: none;
  border-color: rgba(102, 126, 234, 0.5);
}

.style-select option {
  background: #1a1a1a;
  color: #fff;
}

/* 提示词输入 */
.prompt-textarea {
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
  transition: border-color 0.2s;
}

.prompt-textarea:focus {
  outline: none;
  border-color: rgba(102, 126, 234, 0.5);
}

.prompt-textarea::placeholder {
  color: #666;
}

.char-count {
  text-align: right;
  font-size: 11px;
  color: #666;
}

/* 风格选项 */
.style-options {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 10px;
}

.style-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.style-option:hover {
  background: rgba(255, 255, 255, 0.05);
}

.style-option.active {
  background: rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.3);
}

.style-emoji {
  font-size: 20px;
}

.style-name {
  font-size: 12px;
  color: #999;
}

.style-option.active .style-name {
  color: #fff;
}

/* 尺寸选项 */
.size-options {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
}

.size-option {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  padding: 10px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
}

.size-option:hover {
  background: rgba(255, 255, 255, 0.05);
}

.size-option.active {
  background: rgba(102, 126, 234, 0.15);
  border-color: rgba(102, 126, 234, 0.3);
}

.size-preview {
  border: 2px solid #666;
  border-radius: 3px;
}

.size-preview.square { width: 28px; height: 28px; }
.size-preview.landscape { width: 36px; height: 20px; }
.size-preview.portrait { width: 20px; height: 36px; }
.size-preview.standard { width: 32px; height: 24px; }
.size-preview.portrait-standard { width: 24px; height: 32px; }

.size-option.active .size-preview {
  border-color: #667eea;
}

.size-option span {
  font-size: 11px;
  color: #999;
}

.size-option.active span {
  color: #fff;
}

/* 高级选项 */
.accordion-trigger {
  display: flex;
  justify-content: space-between;
  align-items: center;
  width: 100%;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 8px;
  color: #999;
  font-size: 14px;
  cursor: pointer;
}

.accordion-trigger:hover {
  background: rgba(255, 255, 255, 0.05);
}

.chevron {
  transition: transform 0.3s;
}

.chevron.open {
  transform: rotate(180deg);
}

.accordion-content {
  margin-top: 8px;
}

.advanced-options {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.option-row {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.option-row label {
  font-size: 12px;
  color: #999;
}

.small-input {
  width: 100%;
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
}

.small-input:focus {
  outline: none;
  border-color: rgba(102, 126, 234, 0.3);
}

.range-input {
  width: 100%;
  accent-color: #667eea;
}

.range-value {
  font-size: 12px;
  color: #667eea;
  text-align: right;
}

/* 生成按钮 */
.generate-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  width: 100%;
  padding: 14px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border: none;
  border-radius: 12px;
  color: #fff;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  position: relative;
  overflow: hidden;
}

.generate-btn:hover:not(:disabled) {
  opacity: 0.9;
  transform: translateY(-1px);
}

.generate-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.generate-btn.loading {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.btn-spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 历史记录 */
.history-section {
  border-top: 1px solid rgba(255, 255, 255, 0.06);
  padding-top: 16px;
  margin-top: auto;
}

.history-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 12px;
}

.history-header span {
  font-size: 12px;
  color: #999;
}

.clear-btn {
  font-size: 11px;
  color: #667eea;
  background: none;
  border: none;
  cursor: pointer;
}

.clear-btn:hover {
  text-decoration: underline;
}

.history-list {
  display: flex;
  gap: 6px;
  overflow-x: auto;
  padding-bottom: 4px;
}

.history-item {
  width: 48px;
  height: 48px;
  flex-shrink: 0;
  border-radius: 8px;
  overflow: hidden;
  cursor: pointer;
  border: 2px solid transparent;
  transition: all 0.2s;
}

.history-item img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.history-item.active {
  border-color: #667eea;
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
}

.empty-icon svg {
  margin-bottom: 20px;
}

.empty-state h3 {
  font-size: 18px;
  color: #fff;
  margin: 0 0 8px;
}

.empty-state p {
  font-size: 14px;
  color: #666;
  margin: 0;
}

/* 生成中状态 */
.generating-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.loading-animation {
  display: flex;
  gap: 6px;
  margin-bottom: 24px;
}

.loading-bar {
  width: 4px;
  height: 32px;
  background: linear-gradient(180deg, #667eea 0%, #764ba2 100%);
  border-radius: 2px;
  animation: pulse 1.2s ease-in-out infinite;
}

.loading-bar.delay-1 {
  animation-delay: 0.2s;
}

.loading-bar.delay-2 {
  animation-delay: 0.4s;
}

@keyframes pulse {
  0%, 100% {
    opacity: 0.4;
    transform: scaleY(0.8);
  }
  50% {
    opacity: 1;
    transform: scaleY(1.2);
  }
}

.loading-text {
  font-size: 14px;
  color: #999;
}

/* 图片展示 */
.image-display {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.image-container {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 16px;
  overflow: hidden;
}

.main-image {
  max-width: 100%;
  max-height: 500px;
  border-radius: 12px;
}

/* 操作栏 */
.action-bar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: rgba(255, 255, 255, 0.02);
  border-radius: 12px;
  margin-top: 16px;
}

.info-section {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.info-item {
  font-size: 12px;
  color: #999;
}

.marketing-tag {
  background: linear-gradient(135deg, rgba(102, 126, 234, 0.2), rgba(118, 75, 162, 0.2));
  padding: 2px 8px;
  border-radius: 4px;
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
  padding: 8px 14px;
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
