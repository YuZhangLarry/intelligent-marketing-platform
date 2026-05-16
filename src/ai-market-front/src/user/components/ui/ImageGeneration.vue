<template>
  <div class="image-generation">
    <div class="generation-header">
      <h2 class="title">AI 文生图</h2>
      <p class="subtitle">输入文字描述，AI 将为您生成精美的图片</p>
    </div>

    <div class="generation-form">
      <!-- 提示词输入 -->
      <div class="form-group">
        <label class="form-label">
          <span>提示词</span>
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
          placeholder="描述您想要生成的图片，例如：一只可爱的橙色小猫坐在窗台上，阳光透过窗户洒进来，温暖而宁静的氛围"
          :disabled="generating || enhancing"
          rows="4"
          maxlength="2000"
        />
      </div>

      <!-- 负面提示词 -->
      <div class="form-group">
        <label class="form-label">负面提示词（可选）</label>
        <textarea
          v-model="negativePrompt"
          class="prompt-input negative"
          placeholder="描述您不希望出现的元素，例如：模糊, 低质量, 变形"
          :disabled="generating"
          rows="2"
          maxlength="2000"
        />
      </div>

      <!-- 高级选项 -->
      <div class="form-group">
        <button class="toggle-advanced" @click="showAdvanced = !showAdvanced">
          <span>高级选项</span>
          <svg :class="{ rotate: showAdvanced }" width="16" height="16" viewBox="0 0 16 16" fill="currentColor">
            <path d="M4 6l4 4 4-4H4z"/>
          </svg>
        </button>
      </div>

      <div v-if="showAdvanced" class="advanced-options">
        <div class="option-row">
          <div class="option-item">
            <label class="option-label">图片宽度</label>
            <select v-model.number="width" :disabled="generating" class="option-select">
              <option :value="512">512px</option>
              <option :value="768">768px</option>
              <option :value="1024">1024px</option>
              <option :value="1280">1280px</option>
              <option :value="1536">1536px</option>
            </select>
          </div>
          <div class="option-item">
            <label class="option-label">图片高度</label>
            <select v-model.number="height" :disabled="generating" class="option-select">
              <option :value="512">512px</option>
              <option :value="768">768px</option>
              <option :value="1024">1024px</option>
              <option :value="1280">1280px</option>
              <option :value="1536">1536px</option>
            </select>
          </div>
        </div>

        <div class="option-row">
          <div class="option-item">
            <label class="option-label">生成数量</label>
            <select v-model.number="count" :disabled="generating" class="option-select">
              <option :value="1">1 张</option>
              <option :value="2">2 张</option>
              <option :value="3">3 张</option>
              <option :value="4">4 张</option>
            </select>
          </div>
          <div class="option-item">
            <label class="option-label">风格</label>
            <select v-model="style" :disabled="generating" class="option-select">
              <option value="">默认</option>
              <option value="realistic">写实</option>
              <option value="anime">动漫</option>
              <option value="cinematic">电影感</option>
              <option value="3d_render">3D渲染</option>
              <option value="watercolor">水彩</option>
              <option value="oil_painting">油画</option>
            </select>
          </div>
        </div>

        <div class="option-row">
          <div class="option-item">
            <label class="option-label">提示词权重: {{ promptWeight }}</label>
            <input
              v-model.number="promptWeight"
              type="range"
              min="1"
              max="20"
              step="0.5"
              :disabled="generating"
              class="option-slider"
            />
          </div>
          <div class="option-item">
            <label class="option-label">随机种子</label>
            <input
              v-model.number="seed"
              type="number"
              placeholder="留空随机"
              :disabled="generating"
              class="option-input"
            />
          </div>
        </div>
      </div>

      <!-- 生成按钮 -->
      <button
        class="generate-btn"
        :disabled="!prompt.trim() || generating || enhancing"
        @click="generateImage"
      >
        <span v-if="generating" class="loading-spinner"></span>
        <span>{{ generating ? '生成中...' : '生成图片' }}</span>
      </button>
    </div>

    <!-- 生成结果 -->
    <div v-if="generatedImages.length > 0 || generating" class="generation-result">
      <h3 class="result-title">生成结果</h3>

      <div v-if="generating" class="loading-state">
        <div class="loading-animation"></div>
        <p>AI 正在创作中，请稍候...</p>
      </div>

      <div v-else class="images-grid">
        <div
          v-for="(image, index) in generatedImages"
          :key="index"
          class="image-item"
        >
          <img :src="image.url" :alt="'Generated image ' + (index + 1)" />
          <div class="image-actions">
            <button class="action-btn" @click="downloadImage(image.url, index)" title="下载">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                <polyline points="7 10 12 15 17 10"/>
                <line x1="12" y1="15" x2="12" y2="3"/>
              </svg>
            </button>
            <button class="action-btn" @click="copyImageUrl(image.url)" title="复制链接">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <rect x="9" y="9" width="13" height="13" rx="2" ry="2"/>
                <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>
              </svg>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { generateImage as apiGenerateImage, imageApi } from '@/shared/api'
import { useToast } from '@/shared/composables/useToast'

const toast = useToast()

interface GeneratedImage {
  url: string
  index?: number
}

const prompt = ref('')
const negativePrompt = ref('')
const width = ref(1024)
const height = ref(1024)
const count = ref(1)
const style = ref('')
const promptWeight = ref(7.0)
const seed = ref<number | null>(null)
const showAdvanced = ref(false)
const generating = ref(false)
const enhancing = ref(false)

// 增强提示词
const enhancePrompt = async () => {
  if (!prompt.value.trim() || enhancing.value) return

  const originalPrompt = prompt.value
  enhancing.value = true

  try {
    const response = await imageApi.enhancePrompt(originalPrompt)
    if (response.data?.enhancedPrompt) {
      prompt.value = response.data.enhancedPrompt
    }
  } catch (error: any) {
    console.error('增强提示词失败:', error)
    toast.error(error?.response?.data?.message || error?.message || '增强失败，请稍后重试')
  } finally {
    enhancing.value = false
  }
}
const generatedImages = ref<GeneratedImage[]>([])

const generateImage = async () => {
  if (!prompt.value.trim() || generating.value) return

  generating.value = true
  generatedImages.value = []

  try {
    const response = await apiGenerateImage({
      prompt: prompt.value,
      negativePrompt: negativePrompt.value || undefined,
      width: width.value,
      height: height.value,
      count: count.value,
      style: style.value || undefined,
      promptWeight: promptWeight.value,
      seed: seed.value || undefined
    })

    if (response.data?.data) {
      generatedImages.value = response.data.data
    }
  } catch (error: any) {
    console.error('生成图片失败:', error)
    toast.error(error?.response?.data?.message || error?.message || '生成图片失败，请稍后重试')
  } finally {
    generating.value = false
  }
}

const downloadImage = (url: string, index: number) => {
  const link = document.createElement('a')
  link.href = url
  link.download = `ai-image-${Date.now()}-${index}.png`
  link.click()
}

const copyImageUrl = async (url: string) => {
  try {
    await navigator.clipboard.writeText(url)
    toast.success('链接已复制到剪贴板')
  } catch {
    toast.error('复制失败，请手动复制')
  }
}
</script>

<style scoped>
.image-generation {
  max-width: 1200px;
  margin: 0 auto;
  padding: 24px;
}

.generation-header {
  text-align: center;
  margin-bottom: 32px;
}

.title {
  font-size: 28px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.subtitle {
  font-size: 14px;
  color: #999;
}

.generation-form {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 24px;
  margin-bottom: 24px;
}

.form-group {
  margin-bottom: 20px;
}

.form-label {
  display: flex;
  justify-content: space-between;
  align-items: center;
  font-size: 14px;
  font-weight: 500;
  color: #fff;
  margin-bottom: 8px;
}

.char-count {
  font-size: 12px;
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

.prompt-input {
  width: 100%;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 16px;
  color: #fff;
  font-size: 14px;
  resize: vertical;
  transition: all 0.3s;
}

.prompt-input:focus {
  outline: none;
  border-color: #3B82F6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.prompt-input.negative {
  border-color: rgba(239, 68, 68, 0.3);
}

.prompt-input:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.toggle-advanced {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 10px;
  padding: 12px 16px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.toggle-advanced:hover {
  background: rgba(255, 255, 255, 0.08);
}

.toggle-advanced svg {
  transition: transform 0.3s;
}

.toggle-advanced svg.rotate {
  transform: rotate(180deg);
}

.advanced-options {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 12px;
  padding: 16px;
  margin-top: 12px;
}

.option-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 16px;
  margin-bottom: 16px;
}

.option-row:last-child {
  margin-bottom: 0;
}

.option-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.option-label {
  font-size: 13px;
  color: #999;
}

.option-select,
.option-input {
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 10px 12px;
  color: #fff;
  font-size: 14px;
}

.option-select:focus,
.option-input:focus {
  outline: none;
  border-color: #3B82F6;
}

.option-slider {
  width: 100%;
  height: 6px;
  -webkit-appearance: none;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
  outline: none;
}

.option-slider::-webkit-slider-thumb {
  -webkit-appearance: none;
  width: 18px;
  height: 18px;
  background: #3B82F6;
  border-radius: 50%;
  cursor: pointer;
}

.generate-btn {
  width: 100%;
  height: 48px;
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  border: none;
  border-radius: 12px;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  transition: all 0.3s;
}

.generate-btn:hover:not(:disabled) {
  background: linear-gradient(135deg, #2563EB 0%, #1D4ED8 100%);
  transform: translateY(-1px);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
}

.generate-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
  transform: none;
}

.loading-spinner {
  width: 20px;
  height: 20px;
  border: 2px solid transparent;
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to {
    transform: rotate(360deg);
  }
}

.generation-result {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 24px;
}

.result-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 20px;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #999;
}

.loading-animation {
  width: 60px;
  height: 60px;
  border: 4px solid rgba(59, 130, 246, 0.2);
  border-top-color: #3B82F6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

.images-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.image-item {
  position: relative;
  border-radius: 12px;
  overflow: hidden;
  background: rgba(0, 0, 0, 0.3);
}

.image-item img {
  width: 100%;
  aspect-ratio: 1;
  object-fit: cover;
  display: block;
}

.image-actions {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  display: flex;
  gap: 8px;
  padding: 12px;
  background: linear-gradient(transparent, rgba(0, 0, 0, 0.8));
  opacity: 0;
  transition: opacity 0.3s;
}

.image-item:hover .image-actions {
  opacity: 1;
}

.action-btn {
  flex: 1;
  height: 36px;
  background: rgba(255, 255, 255, 0.9);
  border: none;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn:hover {
  background: #fff;
  transform: scale(1.05);
}

@media (max-width: 640px) {
  .option-row {
    grid-template-columns: 1fr;
  }

  .images-grid {
    grid-template-columns: 1fr;
  }
}
</style>
