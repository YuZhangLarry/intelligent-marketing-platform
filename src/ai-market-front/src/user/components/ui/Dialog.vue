<template>
  <Teleport to="body">
    <Transition name="dialog">
      <div v-if="show" class="dialog-overlay" @click.self="handleOverlayClick">
        <div class="dialog-container" :class="[`dialog-${size}`]" :style="{ width: customWidth }">
          <div v-if="!hideHeader" class="dialog-header">
            <slot name="header">
              <h3 class="dialog-title">{{ title }}</h3>
            </slot>
            <button v-if="showClose" class="dialog-close" @click="handleClose">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="6" x2="6" y2="18"/>
                <line x1="6" y1="6" x2="18" y2="18"/>
              </svg>
            </button>
          </div>

          <div class="dialog-body" :class="{ 'no-padding': noPadding }">
            <slot />
          </div>

          <div v-if="!hideFooter" class="dialog-footer">
            <slot name="footer">
              <button class="dialog-btn dialog-btn-cancel" @click="handleCancel">
                {{ cancelText }}
              </button>
              <button class="dialog-btn dialog-btn-confirm" @click="handleConfirm">
                {{ confirmText }}
              </button>
            </slot>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { computed, watch } from 'vue'

interface Props {
  show: boolean
  title?: string
  showClose?: boolean
  closeOnClickOverlay?: boolean
  closeOnPressEscape?: boolean
  width?: string
  size?: 'small' | 'medium' | 'large' | 'full'
  hideHeader?: boolean
  hideFooter?: boolean
  noPadding?: boolean
  cancelText?: string
  confirmText?: string
}

const props = withDefaults(defineProps<Props>(), {
  showClose: true,
  closeOnClickOverlay: true,
  closeOnPressEscape: true,
  size: 'medium',
  cancelText: 'Cancel',
  confirmText: 'Confirm'
})

const emit = defineEmits<{
  'update:show': [value: boolean]
  'close': []
  'cancel': []
  'confirm': []
}>()

const customWidth = computed(() => props.width)

const handleClose = () => {
  emit('update:show', false)
  emit('close')
}

const handleOverlayClick = () => {
  if (props.closeOnClickOverlay) {
    handleClose()
  }
}

const handleCancel = () => {
  emit('cancel')
  handleClose()
}

const handleConfirm = () => {
  emit('confirm')
}

const handleEscape = (event: KeyboardEvent) => {
  if (props.closeOnPressEscape && event.key === 'Escape' && props.show) {
    handleClose()
  }
}

watch(() => props.show, (show) => {
  if (show) {
    document.addEventListener('keydown', handleEscape)
    document.body.style.overflow = 'hidden'
  } else {
    document.removeEventListener('keydown', handleEscape)
    document.body.style.overflow = ''
  }
}, { immediate: true })
</script>

<style scoped>
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 2000;
  padding: 20px;
}

.dialog-container {
  background: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  max-height: 90vh;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.dialog-small {
  width: 400px;
}

.dialog-medium {
  width: 560px;
}

.dialog-large {
  width: 800px;
}

.dialog-full {
  width: 100%;
  height: 100%;
  max-height: 100vh;
  border-radius: 0;
}

.dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.dialog-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.dialog-close {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: transparent;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  color: #999;
  transition: all 0.3s;
}

.dialog-close:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.dialog-body {
  flex: 1;
  padding: 24px;
  overflow-y: auto;
  color: #fff;
}

.dialog-body.no-padding {
  padding: 0;
}

.dialog-footer {
  display: flex;
  align-items: center;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.dialog-btn {
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  border: none;
}

.dialog-btn-cancel {
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
}

.dialog-btn-cancel:hover {
  background: rgba(255, 255, 255, 0.1);
}

.dialog-btn-confirm {
  background: #3B82F6;
  color: #fff;
}

.dialog-btn-confirm:hover {
  background: #2563EB;
}

.dialog-enter-active,
.dialog-leave-active {
  transition: all 0.3s ease;
}

.dialog-enter-from,
.dialog-leave-to {
  opacity: 0;
}

.dialog-enter-from .dialog-container,
.dialog-leave-to .dialog-container {
  transform: scale(0.95);
}

.dialog-enter-to .dialog-container,
.dialog-leave-from .dialog-container {
  transform: scale(1);
}

.dialog-enter-to,
.dialog-leave-from {
  opacity: 1;
}

.dialog-body::-webkit-scrollbar {
  width: 6px;
}

.dialog-body::-webkit-scrollbar-track {
  background: transparent;
}

.dialog-body::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
}

.dialog-body::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}
</style>
