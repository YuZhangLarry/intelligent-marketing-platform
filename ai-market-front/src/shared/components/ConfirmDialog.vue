<template>
  <Teleport to="body">
    <Transition name="confirm">
      <div v-if="state.show" class="confirm-overlay" @click.self="onCancel">
        <div class="confirm-card">
          <div class="confirm-header">
            <span class="confirm-icon" :class="`icon-${state.type}`" v-html="icons[state.type]"></span>
            <h3 class="confirm-title">{{ state.title }}</h3>
          </div>
          <p class="confirm-message">{{ state.message }}</p>
          <div class="confirm-footer">
            <button class="confirm-btn confirm-btn-cancel" @click="onCancel">
              {{ state.cancelText }}
            </button>
            <button
              class="confirm-btn confirm-btn-ok"
              :class="`btn-${state.type}`"
              @click="onConfirm"
            >
              {{ state.confirmText }}
            </button>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { watch } from 'vue'
import { useConfirm } from '@/shared/composables/useConfirm'

const { state, onConfirm, onCancel } = useConfirm()

function handleEscape(e: KeyboardEvent) {
  if (e.key === 'Escape' && state.show) {
    onCancel()
  }
}

watch(() => state.show, (show) => {
  if (show) {
    document.addEventListener('keydown', handleEscape)
    document.body.style.overflow = 'hidden'
  } else {
    document.removeEventListener('keydown', handleEscape)
    document.body.style.overflow = ''
  }
})

const icons: Record<string, string> = {
  danger: `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="8" x2="12" y2="12"/><line x1="12" y1="16" x2="12.01" y2="16"/></svg>`,
  warning: `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M10.29 3.86L1.82 18a2 2 0 001.71 3h16.94a2 2 0 001.71-3L13.71 3.86a2 2 0 00-3.42 0z"/></svg>`,
  info: `<svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="10"/><line x1="12" y1="16" x2="12" y2="12"/><line x1="12" y1="8" x2="12.01" y2="8"/></svg>`
}
</script>

<style scoped>
.confirm-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 9000;
  padding: 20px;
}

.confirm-card {
  background: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 28px;
  width: 420px;
  max-width: 100%;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.confirm-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.confirm-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.confirm-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.icon-danger { color: #ef4444; }
.icon-warning { color: #f59e0b; }
.icon-info { color: #3b82f6; }

.confirm-message {
  color: #999;
  font-size: 14px;
  line-height: 1.6;
  margin-bottom: 24px;
}

.confirm-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
}

.confirm-btn {
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  border: none;
  transition: all 0.3s;
}

.confirm-btn-cancel {
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
}

.confirm-btn-cancel:hover {
  background: rgba(255, 255, 255, 0.1);
}

.confirm-btn-ok {
  color: #fff;
}

.btn-danger { background: #ef4444; }
.btn-danger:hover { background: #dc2626; }
.btn-warning { background: #f59e0b; }
.btn-warning:hover { background: #d97706; }
.btn-info { background: #3b82f6; }
.btn-info:hover { background: #2563eb; }

.confirm-enter-active,
.confirm-leave-active {
  transition: all 0.25s ease;
}

.confirm-enter-from,
.confirm-leave-to {
  opacity: 0;
}

.confirm-enter-from .confirm-card,
.confirm-leave-to .confirm-card {
  transform: scale(0.95);
}
</style>
