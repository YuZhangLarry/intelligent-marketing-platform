<template>
  <div
    :class="['filter-tag', { active: active, disabled: disabled }]"
    @click="handleClick"
  >
    <component v-if="icon" :is="icon" class="filter-icon" />
    <span class="filter-label">{{ label }}</span>
    <button
      v-if="active && closable"
      class="filter-close"
      @click.stop="handleClose"
    >
      <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <line x1="18" y1="6" x2="6" y2="18"/>
        <line x1="6" y1="6" x2="18" y2="18"/>
      </svg>
    </button>
  </div>
</template>

<script setup lang="ts">
interface Props {
  label: string
  icon?: any
  active?: boolean
  disabled?: boolean
  closable?: boolean
  value?: string | number
}

const props = defineProps<Props>()

const emit = defineEmits<{
  'click': []
  'close': []
}>()

const handleClick = () => {
  if (!props.disabled) {
    emit('click')
  }
}

const handleClose = () => {
  emit('close')
}
</script>

<style scoped>
.filter-tag {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  color: #999;
  font-size: 14px;
  user-select: none;
}

.filter-tag:hover:not(.disabled) {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.filter-tag.active {
  background: #3B82F6;
  border-color: #3B82F6;
  color: #fff;
}

.filter-tag.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.filter-icon {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
}

.filter-label {
  white-space: nowrap;
}

.filter-close {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 16px;
  height: 16px;
  background: rgba(255, 255, 255, 0.2);
  border: none;
  border-radius: 4px;
  cursor: pointer;
  padding: 0;
  margin-left: 4px;
  color: #fff;
  transition: all 0.2s;
}

.filter-close:hover {
  background: rgba(255, 255, 255, 0.3);
}

.filter-close svg {
  display: block;
}
</style>
