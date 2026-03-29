<template>
  <button
    :class="buttonClasses"
    :disabled="disabled || loading"
    @click="handleClick"
  >
    <span v-if="loading" class="loading-spinner">
      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
        <circle cx="12" cy="12" r="10" opacity="0.25"/>
        <path d="M12 2a10 10 0 0 1 10 10" stroke-linecap="round"/>
      </svg>
    </span>
    <span v-if="prefixIcon && !loading" class="button-icon prefix">
      <component :is="prefixIcon" />
    </span>
    <span v-if="$slots.default" class="button-text">
      <slot />
    </span>
    <span v-if="suffixIcon && !loading" class="button-icon suffix">
      <component :is="suffixIcon" />
    </span>
  </button>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  type?: 'primary' | 'secondary' | 'danger' | 'ghost' | 'text' | 'gradient' | 'package' | 'package-highlight'
  variant?: 'solid' | 'outline' | 'light'
  size?: 'small' | 'medium' | 'large' | 'xlarge'
  disabled?: boolean
  loading?: boolean
  block?: boolean
  fullWidth?: boolean
  round?: boolean
  pill?: boolean
  prefixIcon?: any
  suffixIcon?: any
}

const props = withDefaults(defineProps<Props>(), {
  type: 'primary',
  variant: 'solid',
  size: 'medium',
  disabled: false,
  loading: false,
  block: false,
  fullWidth: false,
  round: false,
  pill: false
})

const emit = defineEmits<{
  click: [event: MouseEvent]
}>()

const buttonClasses = computed(() => [
  'btn',
  `btn-${props.type}`,
  `btn-${props.variant}`,
  `btn-${props.size}`,
  {
    'btn-block': props.block || props.fullWidth,
    'btn-round': props.round,
    'btn-pill': props.pill,
    'btn-disabled': props.disabled,
    'btn-loading': props.loading
  }
])

const handleClick = (event: MouseEvent) => {
  if (!props.disabled && !props.loading) {
    emit('click', event)
  }
}
</script>

<style scoped>
.btn {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border: none;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.25s ease;
  outline: none;
  position: relative;
  overflow: hidden;
}

.btn:active:not(.btn-disabled):not(.btn-loading) {
  transform: scale(0.98);
}

.btn-block {
  width: 100%;
  display: flex;
}

.btn-round {
  border-radius: 9999px;
}

.btn-pill {
  border-radius: 24px;
}

/* Sizes */
.btn-small {
  height: 32px;
  padding: 0 16px;
  font-size: 13px;
  border-radius: 8px;
}

.btn-medium {
  height: 40px;
  padding: 0 20px;
  font-size: 14px;
  border-radius: 10px;
}

.btn-large {
  height: 48px;
  padding: 0 28px;
  font-size: 16px;
  border-radius: 12px;
}

.btn-xlarge {
  height: 56px;
  padding: 0 32px;
  font-size: 18px;
  border-radius: 14px;
}

/* Button Text */
.btn-text {
  font-weight: 500;
}

/* Icons */
.button-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.button-icon svg {
  width: 16px;
  height: 16px;
}

.btn-large .button-icon svg,
.btn-xlarge .button-icon svg {
  width: 20px;
  height: 20px;
}

/* Loading Spinner */
.loading-spinner {
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.loading-spinner svg {
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  from {
    transform: rotate(0deg);
  }
  to {
    transform: rotate(360deg);
  }
}

/* Types - Solid Variant */
.btn-primary.btn-solid {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.3);
}

.btn-primary.btn-solid:hover:not(.btn-disabled):not(.btn-loading) {
  background: linear-gradient(135deg, #2563EB 0%, #1D4ED8 100%);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.4);
  transform: translateY(-1px);
}

.btn-secondary.btn-solid {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.btn-secondary.btn-solid:hover:not(.btn-disabled):not(.btn-loading) {
  background: rgba(255, 255, 255, 0.15);
}

.btn-danger.btn-solid {
  background: linear-gradient(135deg, #EF4444 0%, #DC2626 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(239, 68, 68, 0.3);
}

.btn-danger.btn-solid:hover:not(.btn-disabled):not(.btn-loading) {
  background: linear-gradient(135deg, #DC2626 0%, #B91C1C 100%);
  box-shadow: 0 6px 20px rgba(239, 68, 68, 0.4);
}

.btn-gradient.btn-solid {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  box-shadow: 0 4px 12px rgba(102, 126, 234, 0.3);
}

.btn-gradient.btn-solid:hover:not(.btn-disabled):not(.btn-loading) {
  background: linear-gradient(135deg, #764ba2 0%, #667eea 100%);
  box-shadow: 0 6px 20px rgba(102, 126, 234, 0.4);
  transform: translateY(-1px);
}

/* Outline Variant */
.btn-primary.btn-outline {
  background: transparent;
  color: #3B82F6;
  border: 1.5px solid #3B82F6;
}

.btn-primary.btn-outline:hover:not(.btn-disabled):not(.btn-loading) {
  background: rgba(59, 130, 246, 0.1);
}

.btn-ghost.btn-outline {
  background: transparent;
  color: #fff;
  border: 1.5px solid rgba(255, 255, 255, 0.2);
}

.btn-ghost.btn-outline:hover:not(.btn-disabled):not(.btn-loading) {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.3);
}

/* Light Variant */
.btn-primary.btn-light {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.btn-primary.btn-light:hover:not(.btn-disabled):not(.btn-loading) {
  background: rgba(59, 130, 246, 0.25);
}

/* Ghost Type */
.btn-ghost:not(.btn-outline):not(.btn-light) {
  background: transparent;
  color: #999;
}

.btn-ghost:not(.btn-outline):not(.btn-light):hover:not(.btn-disabled):not(.btn-loading) {
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
}

/* Text Type */
.btn-text:not(.btn-outline):not(.btn-light) {
  background: transparent;
  color: #3B82F6;
  padding: 0 12px;
  height: auto;
}

.btn-text:not(.btn-outline):not(.btn-light):hover:not(.btn-disabled):not(.btn-loading) {
  background: rgba(59, 130, 246, 0.1);
}

/* Disabled State */
.btn-disabled {
  opacity: 0.5;
  cursor: not-allowed;
  pointer-events: none;
}

/* Loading State */
.btn-loading {
  pointer-events: none;
}

/* Package Button Type */
.btn-package:not(.btn-outline):not(.btn-light) {
  background: #FFFFFF;
  color: #333;
  box-shadow: none;
}

.btn-package:not(.btn-outline):not(.btn-light):hover:not(.btn-disabled):not(.btn-loading) {
  background: #F5F5F5;
  transform: translateY(-1px);
}

/* Package Highlight Button (Recommended) */
.btn-package-highlight:not(.btn-outline):not(.btn-light) {
  background: linear-gradient(90deg, #00C2FF 0%, #00A0E9 100%);
  color: #fff;
  box-shadow: inset 0 2px 4px rgba(0, 136, 204, 0.3), 0 4px 16px rgba(0, 194, 255, 0.3);
}

.btn-package-highlight:not(.btn-outline):not(.btn-light):hover:not(.btn-disabled):not(.btn-loading) {
  background: linear-gradient(90deg, #00D0FF 0%, #00B0F7 100%);
  box-shadow: inset 0 2px 4px rgba(0, 136, 204, 0.3), 0 6px 24px rgba(0, 194, 255, 0.5);
  transform: translateY(-2px);
}
</style>
