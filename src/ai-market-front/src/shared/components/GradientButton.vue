<template>
  <button
    :class="buttonClasses"
    :disabled="disabled || loading"
    @click="handleClick"
    @mouseenter="handleMouseEnter"
    @mouseleave="handleMouseLeave"
    :style="buttonStyle"
  >
    <!-- 流星效果层 -->
    <span v-if="showMeteor" class="meteor-effect" :style="meteorStyle">
      <span class="meteor-tail"></span>
    </span>

    <!-- 光芒效果 -->
    <span v-if="hasGlow" class="glow-effect" :style="glowStyle"></span>

    <!-- 波纹效果 -->
    <span class="ripple-container">
      <span
        v-for="ripple in ripples"
        :key="ripple.id"
        class="ripple"
        :style="{ ...ripple.style, animation: 'ripple 0.6s linear' }"
      ></span>
    </span>

    <!-- 渐变背景层 -->
    <span v-if="type === 'shimmer'" class="shimmer-effect"></span>

    <!-- 加载状态 -->
    <span v-if="loading" class="loading-spinner">
      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
        <circle cx="12" cy="12" r="10" opacity="0.25"/>
        <path d="M12 2a10 10 0 0 1 10 10" stroke-linecap="round"/>
      </svg>
    </span>

    <!-- 前缀图标 -->
    <span v-if="prefixIcon && !loading" class="button-icon prefix">
      <component :is="prefixIcon" />
    </span>

    <!-- 按钮文字 -->
    <span v-if="$slots.default" class="button-text">
      <slot />
    </span>

    <!-- 后缀图标 -->
    <span v-if="suffixIcon && !loading" class="button-icon suffix">
      <component :is="suffixIcon" />
    </span>

    <!-- 星星装饰 -->
    <span v-if="hasStars" class="stars-decoration">
      <span v-for="i in 3" :key="i" class="star" :style="{ '--delay': `${i * 0.2}s` }">
        <svg width="8" height="8" viewBox="0 0 24 24" fill="currentColor">
          <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
        </svg>
      </span>
    </span>
  </button>
</template>

<script setup lang="ts">
import { computed, ref, reactive } from 'vue'

interface Props {
  type?: 'sunset' | 'ocean' | 'forest' | 'aurora' | 'galaxy' | 'fire' | 'rose' | 'lavender' | 'shimmer' | 'neon' | 'golden'
  variant?: 'solid' | 'outline' | 'glow' | 'meteor' | 'shimmer' | 'starry'
  size?: 'small' | 'medium' | 'large' | 'xlarge'
  disabled?: boolean
  loading?: boolean
  block?: boolean
  fullWidth?: boolean
  round?: boolean
  pill?: boolean
  prefixIcon?: any
  suffixIcon?: any
  customGradient?: string
  glowColor?: string
}

const props = withDefaults(defineProps<Props>(), {
  type: 'aurora',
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

// 波纹效果
const ripples = ref<Array<{ id: number, style: Record<string, string> }>([])
let rippleId = 0

// 流星效果
const showMeteor = ref(false)
const meteorPosition = ref({ x: 0, y: 0 })
const meteorStyle = computed(() => ({
  '--meteor-x': `${meteorPosition.value.x}px`,
  '--meteor-y': `${meteorPosition.value.y}px`
}))

// 光芒效果
const hasGlow = computed(() => props.variant === 'glow' || props.variant === 'meteor')
const glowStyle = computed(() => ({
  '--glow-color': props.glowColor || gradientColors.value.glow
}))

// 星星装饰
const hasStars = computed(() => props.variant === 'meteor' || props.variant === 'shimmer' || props.variant === 'starry')

// 渐变配色方案
const gradientSchemes = {
  sunset: {
    bg: 'linear-gradient(135deg, #FF6B6B 0%, #FF8E53 50%, #FEC163 100%)',
    hover: 'linear-gradient(135deg, #FF8E53 0%, #FEC163 50%, #FFD93D 100%)',
    glow: 'rgba(255, 107, 107, 0.5)',
    shadow: 'rgba(255, 107, 107, 0.4)'
  },
  ocean: {
    bg: 'linear-gradient(135deg, #00C6FF 0%, #0072FF 50%, #00D4FF 100%)',
    hover: 'linear-gradient(135deg, #00D4FF 0%, #0088FF 50%, #00E5FF 100%)',
    glow: 'rgba(0, 198, 255, 0.5)',
    shadow: 'rgba(0, 198, 255, 0.4)'
  },
  forest: {
    bg: 'linear-gradient(135deg, #11998E 0%, #38EF7D 50%, #56AB2F 100%)',
    hover: 'linear-gradient(135deg, #38EF7D 0%, #56AB2F 50%, #7ED321 100%)',
    glow: 'rgba(56, 239, 125, 0.5)',
    shadow: 'rgba(56, 239, 125, 0.4)'
  },
  aurora: {
    bg: 'linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%)',
    hover: 'linear-gradient(135deg, #764ba2 0%, #f093fb 50%, #4facfe 100%)',
    glow: 'rgba(102, 126, 234, 0.5)',
    shadow: 'rgba(102, 126, 234, 0.4)'
  },
  galaxy: {
    bg: 'linear-gradient(135deg, #0c0c1e 0%, #1a1a3e 25%, #2d1b69 50%, #4c1d95 75%, #6b21a8 100%)',
    hover: 'linear-gradient(135deg, #1a1a3e 0%, #2d1b69 25%, #4c1d95 50%, #6b21a8 75%, #7c3aed 100%)',
    glow: 'rgba(139, 92, 246, 0.5)',
    shadow: 'rgba(139, 92, 246, 0.4)'
  },
  fire: {
    bg: 'linear-gradient(135deg, #ff416c 0%, #ff4b1f 50%, #ff9068 100%)',
    hover: 'linear-gradient(135deg, #ff4b1f 0%, #ff9068 50%, #ffb347 100%)',
    glow: 'rgba(255, 65, 108, 0.5)',
    shadow: 'rgba(255, 65, 108, 0.4)'
  },
  rose: {
    bg: 'linear-gradient(135deg, #ee9ca7 0%, #ffdde1 50%, #fbc2eb 100%)',
    hover: 'linear-gradient(135deg, #ffdde1 0%, #fbc2eb 50%, #a18cd1 100%)',
    glow: 'rgba(238, 156, 167, 0.5)',
    shadow: 'rgba(238, 156, 167, 0.4)'
  },
  lavender: {
    bg: 'linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%)',
    hover: 'linear-gradient(135deg, #c084fc 0%, #e879f9 100%)',
    glow: 'rgba(161, 140, 209, 0.5)',
    shadow: 'rgba(161, 140, 209, 0.4)'
  },
  neon: {
    bg: 'linear-gradient(135deg, #00f260 0%, #0575e6 100%)',
    hover: 'linear-gradient(135deg, #0575e6 0%, #00f260 100%)',
    glow: 'rgba(0, 242, 96, 0.6)',
    shadow: 'rgba(5, 117, 230, 0.5)'
  },
  golden: {
    bg: 'linear-gradient(135deg, #f5af19 0%, #f12711 50%, #f5af19 100%)',
    hover: 'linear-gradient(135deg, #ffd700 0%, #ff8c00 50%, #ffd700 100%)',
    glow: 'rgba(245, 175, 25, 0.5)',
    shadow: 'rgba(245, 175, 25, 0.4)'
  }
}

const gradientColors = computed(() => gradientSchemes[props.type] || gradientSchemes.aurora)

const buttonClasses = computed(() => [
  'gradient-btn',
  `gradient-btn-${props.type}`,
  `gradient-btn-${props.variant}`,
  `gradient-btn-${props.size}`,
  {
    'gradient-btn-block': props.block || props.fullWidth,
    'gradient-btn-round': props.round,
    'gradient-btn-pill': props.pill,
    'gradient-btn-disabled': props.disabled,
    'gradient-btn-loading': props.loading,
    'has-meteor': props.variant === 'meteor',
    'has-glow': props.variant === 'glow',
    'has-shimmer': props.variant === 'shimmer' || props.type === 'shimmer',
    'has-starry': props.variant === 'starry'
  }
])

const buttonStyle = computed(() => {
  const styles: Record<string, string> = {}
  if (props.customGradient) {
    styles['--btn-gradient'] = props.customGradient
  } else {
    styles['--btn-gradient'] = gradientColors.value.bg
    styles['--btn-hover-gradient'] = gradientColors.value.hover
    styles['--btn-glow'] = gradientColors.value.glow
    styles['--btn-shadow'] = gradientColors.value.shadow
  }
  return styles
})

const handleClick = (event: MouseEvent) => {
  if (!props.disabled && !props.loading) {
    // 暂时禁用波纹效果，优先保证点击功能正常
    // createRipple(event)
    emit('click', event)
  }
}

const createRipple = (event: MouseEvent) => {
  const button = event.currentTarget as HTMLElement
  const rect = button.getBoundingClientRect()
  const size = Math.max(rect.width, rect.height)
  const x = event.clientX - rect.left - size / 2
  const y = event.clientY - rect.top - size / 2

  const ripple = {
    id: rippleId++,
    style: {
      left: `${x}px`,
      top: `${y}px`,
      width: `${size}px`,
      height: `${size}px`
    }
  }

  // 安全检查：确保 ripples.value 是数组
  if (!ripples.value) {
    ripples.value = []
  }

  ripples.value.push(ripple)

  // 移除波纹
  setTimeout(() => {
    if (ripples.value) {
      const index = ripples.value.findIndex(r => r.id === ripple.id)
      if (index > -1) ripples.value.splice(index, 1)
    }
  }, 600)
}

const handleMouseEnter = (event: MouseEvent) => {
  if (props.variant === 'meteor') {
    const button = event.currentTarget as HTMLElement
    const rect = button.getBoundingClientRect()
    meteorPosition.value = {
      x: event.clientX - rect.left,
      y: event.clientY - rect.top
    }
    showMeteor.value = true
  }
}

const handleMouseLeave = () => {
  showMeteor.value = false
}
</script>

<style scoped>
.gradient-btn {
  --btn-gradient: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  --btn-hover-gradient: linear-gradient(135deg, #764ba2 0%, #f093fb 100%);
  --btn-glow: rgba(102, 126, 234, 0.5);
  --btn-shadow: rgba(102, 126, 234, 0.4);

  position: relative;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  border: none;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.4, 0, 0.2, 1);
  outline: none;
  overflow: hidden;
  background: var(--btn-gradient);
  color: #fff;
  box-shadow: 0 4px 15px var(--btn-shadow);
}

.gradient-btn:not(.gradient-btn-disabled):not(.gradient-btn-loading):hover {
  background: var(--btn-hover-gradient);
  box-shadow: 0 6px 25px var(--btn-glow);
  transform: translateY(-2px);
}

.gradient-btn:active:not(.gradient-btn-disabled):not(.gradient-btn-loading) {
  transform: translateY(0) scale(0.98);
}

/* 尺寸 */
.gradient-btn-small {
  height: 32px;
  padding: 0 16px;
  font-size: 13px;
  border-radius: 10px;
}

.gradient-btn-medium {
  height: 40px;
  padding: 0 20px;
  font-size: 14px;
  border-radius: 12px;
}

.gradient-btn-large {
  height: 48px;
  padding: 0 28px;
  font-size: 16px;
  border-radius: 14px;
}

.gradient-btn-xlarge {
  height: 56px;
  padding: 0 32px;
  font-size: 18px;
  border-radius: 16px;
}

/* 圆角 */
.gradient-btn-round {
  border-radius: 9999px;
}

.gradient-btn-pill {
  border-radius: 24px;
}

/* 全宽 */
.gradient-btn-block {
  width: 100%;
  display: flex;
}

/* 禁用状态 */
.gradient-btn-disabled {
  opacity: 0.5;
  cursor: not-allowed;
  pointer-events: none;
}

/* 加载状态 */
.gradient-btn-loading {
  pointer-events: none;
}

/* 光芒效果 */
.glow-effect {
  position: absolute;
  inset: -2px;
  background: var(--btn-gradient);
  border-radius: inherit;
  filter: blur(15px);
  opacity: 0;
  transition: opacity 0.3s;
  z-index: -1;
}

.has-glow .glow-effect {
  opacity: 0.6;
  animation: pulse 2s ease-in-out infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 0.4; transform: scale(1); }
  50% { opacity: 0.7; transform: scale(1.02); }
}

/* 流星效果 */
.meteor-effect {
  position: absolute;
  width: 4px;
  height: 100px;
  pointer-events: none;
  opacity: 0;
  transform-origin: center top;
}

.has-meteor:hover .meteor-effect {
  opacity: 1;
  animation: meteorFall 0.8s ease-out;
}

.meteor-effect::before {
  content: '';
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  background: linear-gradient(to bottom, rgba(255,255,255,0.8) 0%, transparent 100%);
  border-radius: 9999px;
}

.meteor-tail {
  position: absolute;
  top: 20px;
  left: 50%;
  transform: translateX(-50%);
  width: 2px;
  height: 60px;
  background: linear-gradient(to bottom, rgba(255,255,255,0.6) 0%, transparent 100%);
}

@keyframes meteorFall {
  0% {
    transform: translateY(-100px) translateX(var(--meteor-x, -50px)) rotate(45deg);
    opacity: 0;
  }
  10% {
    opacity: 1;
  }
  100% {
    transform: translateY(200px) translateX(calc(var(--meteor-x, -50px) + 100px)) rotate(45deg);
    opacity: 0;
  }
}

/* 波纹效果 */
.ripple-container {
  position: absolute;
  inset: 0;
  overflow: hidden;
  border-radius: inherit;
  pointer-events: none;
}

.ripple {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.4);
  transform: scale(0);
  pointer-events: none;
}

@keyframes ripple {
  to {
    transform: scale(2);
    opacity: 0;
  }
}

/* 微光效果 */
.shimmer-effect {
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(255, 255, 255, 0.3) 50%,
    transparent 100%
  );
  transition: left 0.5s;
}

.has-shimmer:hover .shimmer-effect {
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  0% { left: -100%; }
  100% { left: 200%; }
}

/* 星空效果 */
.has-starry {
  position: relative;
  overflow: hidden;
}

.has-starry::before {
  content: '';
  position: absolute;
  inset: 0;
  background-image:
    radial-gradient(2px 2px at 20% 30%, rgba(255, 255, 255, 0.8), transparent),
    radial-gradient(2px 2px at 60% 70%, rgba(255, 255, 255, 0.6), transparent),
    radial-gradient(1px 1px at 50% 50%, rgba(255, 255, 255, 0.9), transparent),
    radial-gradient(1px 1px at 80% 10%, rgba(255, 255, 255, 0.7), transparent),
    radial-gradient(2px 2px at 90% 60%, rgba(255, 255, 255, 0.5), transparent),
    radial-gradient(1px 1px at 33% 80%, rgba(255, 255, 255, 0.8), transparent),
    radial-gradient(1px 1px at 15% 60%, rgba(255, 255, 255, 0.6), transparent),
    radial-gradient(2px 2px at 75% 85%, rgba(255, 255, 255, 0.7), transparent);
  background-size: 200% 200%;
  animation: starryMove 8s linear infinite;
  pointer-events: none;
}

.has-starry:hover::before {
  animation: starryMove 4s linear infinite;
}

@keyframes starryMove {
  0% { background-position: 0% 0%, 0% 0%, 0% 0%, 0% 0%, 0% 0%, 0% 0%, 0% 0%, 0% 0%; }
  100% { background-position: 50% 100%, 30% 80%, 70% 50%, 90% 20%, 40% 90%, 60% 60%, 80% 40%, 20% 70%; }
}

.has-starry::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 50%;
  height: 100%;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(255, 255, 255, 0.2) 50%,
    transparent 100%
  );
  transition: left 0.8s;
  pointer-events: none;
}

.has-starry:hover::after {
  animation: starryShine 1.5s ease-in-out;
}

@keyframes starryShine {
  0% { left: -100%; }
  50% { left: 150%; }
  100% { left: 150%; }
}

/* 星星装饰 */
.stars-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.star {
  position: absolute;
  color: rgba(255, 255, 255, 0.6);
  animation: twinkle 2s ease-in-out infinite;
  animation-delay: var(--delay);
}

.star:nth-child(1) { top: 20%; left: 15%; }
.star:nth-child(2) { top: 50%; right: 20%; }
.star:nth-child(3) { bottom: 20%; left: 60%; }

@keyframes twinkle {
  0%, 100% { opacity: 0.3; transform: scale(0.8); }
  50% { opacity: 1; transform: scale(1.2); }
}

/* 加载动画 */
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
  from { transform: rotate(0deg); }
  to { transform: rotate(360deg); }
}

/* 图标 */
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

.gradient-btn-large .button-icon svg,
.gradient-btn-xlarge .button-icon svg {
  width: 20px;
  height: 20px;
}

/* 文字 */
.button-text {
  position: relative;
  z-index: 1;
}

/* Outline 变体 */
.gradient-btn-outline {
  background: transparent !important;
  border: 2px solid;
  border-image: var(--btn-gradient) 1;
  color: #fff;
  box-shadow: none !important;
}

.gradient-btn-outline:not(.gradient-btn-disabled):not(.gradient-btn-loading):hover {
  background: var(--btn-gradient) !important;
  box-shadow: 0 6px 25px var(--btn-glow) !important;
}

/* 特殊配色增强 */
.gradient-btn-sunset {
  --btn-gradient: linear-gradient(135deg, #FF6B6B 0%, #FF8E53 50%, #FEC163 100%);
  --btn-hover-gradient: linear-gradient(135deg, #FF8E53 0%, #FEC163 50%, #FFD93D 100%);
}

.gradient-btn-ocean {
  --btn-gradient: linear-gradient(135deg, #00C6FF 0%, #0072FF 50%, #00D4FF 100%);
  --btn-hover-gradient: linear-gradient(135deg, #00D4FF 0%, #0088FF 50%, #00E5FF 100%);
}

.gradient-btn-forest {
  --btn-gradient: linear-gradient(135deg, #11998E 0%, #38EF7D 50%, #56AB2F 100%);
  --btn-hover-gradient: linear-gradient(135deg, #38EF7D 0%, #56AB2F 50%, #7ED321 100%);
}

.gradient-btn-aurora {
  --btn-gradient: linear-gradient(135deg, #667eea 0%, #764ba2 50%, #f093fb 100%);
  --btn-hover-gradient: linear-gradient(135deg, #764ba2 0%, #f093fb 50%, #4facfe 100%);
}

.gradient-btn-galaxy {
  --btn-gradient: linear-gradient(135deg, #0c0c1e 0%, #1a1a3e 25%, #2d1b69 50%, #4c1d95 75%, #6b21a8 100%);
  --btn-hover-gradient: linear-gradient(135deg, #1a1a3e 0%, #2d1b69 25%, #4c1d95 50%, #6b21a8 75%, #7c3aed 100%);
}

.gradient-btn-fire {
  --btn-gradient: linear-gradient(135deg, #ff416c 0%, #ff4b1f 50%, #ff9068 100%);
  --btn-hover-gradient: linear-gradient(135deg, #ff4b1f 0%, #ff9068 50%, #ffb347 100%);
}

.gradient-btn-rose {
  --btn-gradient: linear-gradient(135deg, #ee9ca7 0%, #ffdde1 50%, #fbc2eb 100%);
  --btn-hover-gradient: linear-gradient(135deg, #ffdde1 0%, #fbc2eb 50%, #a18cd1 100%);
}

.gradient-btn-lavender {
  --btn-gradient: linear-gradient(135deg, #a18cd1 0%, #fbc2eb 100%);
  --btn-hover-gradient: linear-gradient(135deg, #c084fc 0%, #e879f9 100%);
}

.gradient-btn-neon {
  --btn-gradient: linear-gradient(135deg, #00f260 0%, #0575e6 100%);
  --btn-hover-gradient: linear-gradient(135deg, #0575e6 0%, #00f260 100%);
}

.gradient-btn-golden {
  --btn-gradient: linear-gradient(135deg, #f5af19 0%, #f12711 50%, #f5af19 100%);
  --btn-hover-gradient: linear-gradient(135deg, #ffd700 0%, #ff8c00 50%, #ffd700 100%);
}
</style>
