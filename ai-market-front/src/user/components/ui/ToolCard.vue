<template>
  <div
    :class="['tool-card', { disabled: disabled }]"
    @click="handleClick"
  >
    <div class="card-icon" :style="{ background: iconBg }">
      <component :is="icon" />
    </div>
    <div class="card-content">
      <h3 class="card-title">{{ title }}</h3>
      <p class="card-subtitle">{{ subtitle }}</p>
    </div>
    <div v-if="version" class="card-version" :style="{ color: iconBg }">
      {{ version }}
    </div>
    <div v-if="badge" class="card-badge" :style="{ background: badgeBg }">
      {{ badge }}
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  icon: any
  iconBg?: string
  title: string
  subtitle: string
  version?: string
  badge?: string
  badgeBg?: string
  disabled?: boolean
  value?: any
}

const props = defineProps<Props>()

const emit = defineEmits<{
  'click': [value: any]
}>()

const handleClick = () => {
  if (!props.disabled) {
    emit('click', props.value)
  }
}
</script>

<style scoped>
.tool-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s;
  user-select: none;
}

.tool-card:hover:not(.disabled) {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 255, 255, 0.15);
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
}

.tool-card.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.card-icon {
  width: 64px;
  height: 64px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.card-icon :deep(svg) {
  color: #fff;
}

.card-content {
  flex: 1;
  min-width: 0;
}

.card-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-subtitle {
  font-size: 13px;
  color: #999;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.card-version {
  position: absolute;
  top: 12px;
  right: 12px;
  font-size: 14px;
  font-weight: 600;
}

.card-badge {
  position: absolute;
  bottom: 12px;
  right: 12px;
  font-size: 11px;
  font-weight: 600;
  padding: 4px 8px;
  border-radius: 6px;
  color: #fff;
}
</style>
