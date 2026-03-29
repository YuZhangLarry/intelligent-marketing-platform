<template>
  <div class="asset-empty">
    <div class="asset-empty__icon">
      <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
        <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
        <polyline points="7 10 12 15 17 10"/>
        <line x1="12" y1="15" x2="12" y2="3"/>
      </svg>
    </div>
    <h3 class="asset-empty__title">{{ title }}</h3>
    <p class="asset-empty__desc">{{ description }}</p>
    <slot>
      <button class="asset-empty__btn" @click="$emit('action')">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        {{ actionText }}
      </button>
    </slot>
  </div>
</template>

<script setup lang="ts">
interface Props {
  type?: 'text' | 'image' | 'video'
  title?: string
  description?: string
  actionText?: string
}

const props = withDefaults(defineProps<Props>(), {
  type: 'text',
  title: '暂无资产',
  description: '开始创作，您的资产将在这里展示',
  actionText: '开始创作'
})

defineEmits<{
  action: []
}>()

const typeLabels = {
  text: '文案',
  image: '图片',
  video: '视频'
}
</script>

<style scoped>
.asset-empty {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: #666;
}

.asset-empty__icon {
  margin-bottom: 20px;
  opacity: 0.5;
  color: #666;
}

.asset-empty__title {
  font-size: 18px;
  font-weight: 500;
  color: #999;
  margin-bottom: 8px;
}

.asset-empty__desc {
  font-size: 14px;
  margin-bottom: 24px;
}

.asset-empty__btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 24px;
  background: #3B82F6;
  border: none;
  border-radius: 12px;
  color: #fff;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.asset-empty__btn:hover {
  background: #2563EB;
}
</style>
