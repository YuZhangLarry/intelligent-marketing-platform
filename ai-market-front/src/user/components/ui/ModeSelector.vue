<template>
  <div class="mode-selector-wrapper">
    <div
      class="mode-selector"
      :class="{ open: isOpen }"
      @click="toggleDropdown"
    >
      <span class="mode-label">{{ currentModeLabel }}</span>
      <svg class="dropdown-arrow" :class="{ open: isOpen }" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <polyline points="6 9 12 15 18 9"/>
      </svg>
      <div v-if="isOpen" class="mode-dropdown" @click.stop>
        <div
          v-for="mode in modes"
          :key="mode.value"
          class="mode-option"
          :class="{ active: modelValue === mode.value }"
          @click="selectMode(mode)"
        >
          <span class="mode-option-label">{{ mode.label }}</span>
          <svg v-if="modelValue === mode.value" class="mode-option-check" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onBeforeUnmount } from 'vue'

export interface ModeOption {
  label: string
  value: string
  icon?: any
  disabled?: boolean
}

interface Props {
  modes: ModeOption[]
  modelValue: string
}

const props = defineProps<Props>()

const emit = defineEmits<{
  'update:modelValue': [value: string]
  'change': [mode: ModeOption]
}>()

const isOpen = ref(false)

const currentModeLabel = computed(() => {
  const mode = props.modes.find(m => m.value === props.modelValue)
  return mode?.label || props.modes[0]?.label || ''
})

const toggleDropdown = () => {
  isOpen.value = !isOpen.value
}

const selectMode = (mode: ModeOption) => {
  if (mode.disabled) return
  emit('update:modelValue', mode.value)
  emit('change', mode)
  isOpen.value = false
}

const close = () => {
  isOpen.value = false
}

const handleClickOutside = (event: MouseEvent) => {
  const target = event.target as Node
  const selector = document.querySelector('.mode-selector-wrapper')
  if (selector && !selector.contains(target)) {
    close()
  }
}

onMounted(() => {
  document.addEventListener('click', handleClickOutside)
})

onBeforeUnmount(() => {
  document.removeEventListener('click', handleClickOutside)
})

defineExpose({
  open: () => { isOpen.value = true },
  close
})
</script>

<style scoped>
.mode-selector-wrapper {
  position: relative;
  display: inline-block;
}

.mode-selector {
  position: relative;
  display: inline-flex;
  align-items: center;
  gap: 8px;
  color: #3B82F6;
  cursor: pointer;
  padding: 4px 12px;
  border-radius: 8px;
  transition: all 0.3s;
}

.mode-selector:hover {
  background: rgba(59, 130, 246, 0.1);
}

.mode-selector.open {
  background: rgba(59, 130, 246, 0.1);
}

.mode-label {
  font-weight: 500;
}

.dropdown-arrow {
  transition: transform 0.3s;
}

.dropdown-arrow.open {
  transform: rotate(180deg);
}

.mode-dropdown {
  position: absolute;
  top: calc(100% + 8px);
  left: 50%;
  transform: translateX(-50%);
  background: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  min-width: 140px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.5);
  z-index: 100;
}

.mode-option {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 16px;
  cursor: pointer;
  transition: all 0.3s;
  color: #fff;
}

.mode-option:hover:not(.disabled) {
  background: rgba(255, 255, 255, 0.05);
}

.mode-option.active {
  color: #3B82F6;
  background: rgba(59, 130, 246, 0.1);
}

.mode-option.disabled {
  color: #666;
  cursor: not-allowed;
}

.mode-option-label {
  font-size: 14px;
}

.mode-option-check {
  color: #3B82F6;
}
</style>
