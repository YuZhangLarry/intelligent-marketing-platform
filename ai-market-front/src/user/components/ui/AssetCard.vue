<template>
  <div
    :class="['asset-card', `asset-card--${type}`, { 'asset-card--selected': selected }]"
    @click="handleClick"
  >
    <div class="asset-card__checkbox">
      <div v-if="selected" class="checkbox-checked">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3">
          <polyline points="20 6 9 17 4 12"/>
        </svg>
      </div>
    </div>

    <!-- 图片预览 -->
    <div v-if="type === 'image'" class="asset-card__preview image-preview" :style="{ background: asset.preview }" @click.stop="openPreview">
      <img v-if="asset.url" :src="asset.url" :alt="asset.title" class="preview-image" />
      <svg v-else width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
        <circle cx="8.5" cy="8.5" r="1.5"/>
        <polyline points="21 15 16 10 5 21"/>
      </svg>
    </div>

    <!-- 视频预览 -->
    <div v-else-if="type === 'video'" class="asset-card__preview video-preview" @click.stop="openVideoView">
      <!-- 封面图 -->
      <img v-if="asset.thumbnailUrl" :src="asset.thumbnailUrl" class="preview-image" alt="视频封面" />
      <!-- 无封面时显示占位图 -->
      <svg v-else width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
        <rect x="2" y="2" width="20" height="20" rx="2.18" ry="2.18"></rect>
        <line x1="7" y1="2" x2="7" y2="22"></line>
        <line x1="17" y1="2" x2="17" y2="22"></line>
        <polygon points="10 9 10 15 14 12"></polygon>
      </svg>
      <!-- 播放按钮覆盖层 -->
      <div class="video-overlay">
        <svg width="32" height="32" viewBox="0 0 24 24" fill="currentColor">
          <polygon points="5 3 19 12 5 21 5 3"/>
        </svg>
      </div>
      <span v-if="asset.duration" class="video-duration">{{ asset.duration }}</span>
    </div>

    <div class="asset-card__info">
      <h3 class="asset-card__title">{{ asset.title }}</h3>
      <p class="asset-card__meta">
        <span v-if="asset.size">{{ asset.size }}</span>
        <template v-if="asset.size && asset.date"> · </template>
        <span v-if="asset.date">{{ asset.date }}</span>
      </p>
    </div>

    <div class="asset-card__actions" @click.stop>
      <button class="action-btn-icon" title="下载" @click="$emit('download', asset)">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
          <polyline points="7 10 12 15 17 10"/>
          <line x1="12" y1="15" x2="12" y2="3"/>
        </svg>
      </button>
      <button class="action-btn-icon" title="删除" @click="$emit('delete', asset.id)">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="3 6 5 6 21 6"/>
          <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
        </svg>
      </button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { useRouter } from 'vue-router'

const router = useRouter()

export interface AssetData {
  id: number | string
  title: string
  content?: string
  size?: string
  duration?: string
  date: string
  preview?: string
  url?: string
  thumbnailUrl?: string
}

interface Props {
  type: 'image' | 'video'
  asset: AssetData
  selected?: boolean
}

const props = defineProps<Props>()

const emit = defineEmits<{
  click: [asset: AssetData]
  'toggle-select': [id: number | string]
  download: [asset: AssetData]
  delete: [id: number | string]
  preview: [url: string]
}>()

const handleClick = () => {
  emit('toggle-select', props.asset.id)
}

const openPreview = () => {
  if (props.asset.url) {
    emit('preview', props.asset.url)
  }
}

const openVideoView = () => {
  if (props.asset.id) {
    router.push(`/assets/video/${props.asset.id}`)
  }
}
</script>

<style scoped>
.asset-card {
  position: relative;
  display: flex;
  gap: 16px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.asset-card:hover {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.15);
  transform: translateY(-2px);
}

.asset-card--selected {
  border-color: #3B82F6;
  background: rgba(59, 130, 246, 0.08);
}

.asset-card__checkbox {
  position: absolute;
  top: 12px;
  left: 12px;
  width: 20px;
  height: 20px;
  background: rgba(255, 255, 255, 0.1);
  border: 2px solid rgba(255, 255, 255, 0.2);
  border-radius: 6px;
  transition: all 0.3s;
}

.asset-card--selected .asset-card__checkbox {
  background: #3B82F6;
  border-color: #3B82F6;
}

.checkbox-checked {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 100%;
  height: 100%;
  color: #fff;
}

.asset-card__preview {
  width: 80px;
  height: 80px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.image-preview {
  color: rgba(255, 255, 255, 0.5);
  overflow: hidden;
  cursor: pointer;
}

.preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 12px;
}

.image-preview:hover .preview-image {
  opacity: 0.9;
}

.video-preview {
  position: relative;
  color: rgba(255, 255, 255, 0.5);
  overflow: hidden;
  cursor: pointer;
}

.video-preview .preview-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  border-radius: 12px;
}

.video-overlay {
  position: absolute;
  inset: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 12px;
}

.video-duration {
  position: absolute;
  bottom: 6px;
  right: 6px;
  font-size: 11px;
  padding: 2px 6px;
  background: rgba(0, 0, 0, 0.7);
  border-radius: 4px;
}

.asset-card__info {
  flex: 1;
  min-width: 0;
}

.asset-card__title {
  font-size: 15px;
  font-weight: 500;
  color: #fff;
  margin-bottom: 6px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.asset-card__meta {
  font-size: 12px;
  color: #666;
}

.asset-card__actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.action-btn-icon {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: #999;
  cursor: pointer;
  transition: all 0.3s;
}

.action-btn-icon:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}
</style>
