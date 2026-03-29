<template>
  <div class="dropdown-container" :class="[`dropdown-${position}`]">
    <slot name="trigger" :toggle="toggle" :isOpen="isOpen">
      <button class="dropdown-trigger" @click="toggle">
        <slot name="trigger-content">{{ triggerText }}</slot>
        <svg class="dropdown-arrow" :class="{ open: isOpen }" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="6 9 12 15 18 9"/>
        </svg>
      </button>
    </slot>

    <Transition name="dropdown">
      <div v-if="isOpen" class="dropdown-menu" :class="[`dropdown-${position}`]">
        <div
          v-for="(item, index) in items"
          :key="index"
          class="dropdown-item"
          :class="{ active: modelValue === item.value, disabled: item.disabled }"
          @click="selectItem(item)"
        >
          <component v-if="item.icon" :is="item.icon" class="dropdown-item-icon" />
          <span class="dropdown-item-label">{{ item.label }}</span>
          <svg v-if="item.checked" class="dropdown-item-check" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
        </div>
        <div v-if="$slots.default" class="dropdown-custom">
          <slot />
        </div>
      </div>
    </Transition>
  </div>
</template>

<script setup lang="ts">
import { ref, watch, onMounted, onBeforeUnmount } from 'vue'

export interface DropdownItem {
  label: string
  value?: string | number
  icon?: any
  disabled?: boolean
  checked?: boolean
  action?: () => void
}

interface Props {
  items?: DropdownItem[]
  modelValue?: string | number
  position?: 'bottom' | 'top' | 'left' | 'right'
  triggerText?: string
  closeOnClick?: boolean
  clickOutside?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  items: () => [],
  position: 'bottom',
  triggerText: 'Select',
  closeOnClick: true,
  clickOutside: true
})

const emit = defineEmits<{
  'update:modelValue': [value: string | number]
  'select': [item: DropdownItem]
  'open': []
  'close': []
}>()

const isOpen = ref(false)

const toggle = () => {
  isOpen.value = !isOpen.value
  if (isOpen.value) {
    emit('open')
  } else {
    emit('close')
  }
}

const selectItem = (item: DropdownItem) => {
  if (item.disabled) return

  if (item.value !== undefined) {
    emit('update:modelValue', item.value)
  }
  emit('select', item)

  if (item.action) {
    item.action()
  }

  if (props.closeOnClick) {
    isOpen.value = false
  }
}

const close = () => {
  isOpen.value = false
  emit('close')
}

const handleClickOutside = (event: MouseEvent) => {
  if (props.clickOutside && isOpen.value) {
    const target = event.target as Node
    const dropdown = document.querySelector('.dropdown-container')
    if (dropdown && !dropdown.contains(target)) {
      close()
    }
  }
}

onMounted(() => {
  if (props.clickOutside) {
    document.addEventListener('click', handleClickOutside)
  }
})

onBeforeUnmount(() => {
  if (props.clickOutside) {
    document.removeEventListener('click', handleClickOutside)
  }
})

defineExpose({
  open: () => { isOpen.value = true },
  close,
  toggle
})
</script>

<style scoped>
.dropdown-container {
  position: relative;
  display: inline-block;
}

.dropdown-trigger {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
}

.dropdown-trigger:hover {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.2);
}

.dropdown-arrow {
  transition: transform 0.3s;
}

.dropdown-arrow.open {
  transform: rotate(180deg);
}

.dropdown-menu {
  position: absolute;
  min-width: 160px;
  background: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.5);
  z-index: 1000;
}

.dropdown-bottom {
  top: calc(100% + 8px);
  left: 0;
}

.dropdown-top {
  bottom: calc(100% + 8px);
  left: 0;
}

.dropdown-left {
  right: calc(100% + 8px);
  top: 0;
}

.dropdown-right {
  left: calc(100% + 8px);
  top: 0;
}

.dropdown-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
  font-size: 14px;
}

.dropdown-item:hover:not(.disabled) {
  background: rgba(255, 255, 255, 0.05);
}

.dropdown-item.active {
  color: #3B82F6;
  background: rgba(59, 130, 246, 0.1);
}

.dropdown-item.disabled {
  color: #666;
  cursor: not-allowed;
}

.dropdown-item-icon {
  width: 18px;
  height: 18px;
  flex-shrink: 0;
}

.dropdown-item-label {
  flex: 1;
}

.dropdown-item-check {
  width: 16px;
  height: 16px;
  color: #3B82F6;
}

.dropdown-custom {
  padding: 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.dropdown-enter-active,
.dropdown-leave-active {
  transition: all 0.2s ease;
}

.dropdown-enter-from,
.dropdown-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

.dropdown-enter-to,
.dropdown-leave-from {
  opacity: 1;
  transform: translateY(0);
}
</style>
