<template>
  <div
    :class="['user-avatar', { clickable: clickable }]"
    :style="{ width: size, height: size }"
    @click="handleClick"
  >
    <img
      v-if="src"
      :src="src"
      :alt="alt"
      @error="handleImageError"
    >
    <div v-else class="avatar-fallback" :style="{ fontSize: fontSize }">
      {{ fallbackText }}
    </div>
    <div v-if="status" class="avatar-status" :class="`status-${status}`" />
    <div v-if="badge" class="avatar-badge">
      {{ badge }}
    </div>
    <slot name="overlay" />
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'

interface Props {
  src?: string
  alt?: string
  name?: string
  size?: string | number
  clickable?: boolean
  status?: 'online' | 'offline' | 'away' | 'busy'
  badge?: string | number
}

const props = withDefaults(defineProps<Props>(), {
  alt: 'User Avatar',
  size: 48
})

const emit = defineEmits<{
  'click': []
}>()

const imageError = ref(false)

const numericSize = computed(() => {
  if (typeof props.size === 'number') {
    return props.size
  }
  const match = props.size.toString().match(/^(\d+)/)
  return match ? parseInt(match[1]) : 48
})

const fontSize = computed(() => {
  return `${numericSize.value * 0.4}px`
})

const fallbackText = computed(() => {
  if (props.name) {
    const parts = props.name.trim().split(/\s+/)
    if (parts.length >= 2) {
      return (parts[0][0] + parts[parts.length - 1][0]).toUpperCase()
    }
    return props.name.slice(0, 2).toUpperCase()
  }
  return '?'
})

const handleClick = () => {
  if (props.clickable) {
    emit('click')
  }
}

const handleImageError = () => {
  imageError.value = true
}
</script>

<style scoped>
.user-avatar {
  position: relative;
  border-radius: 50%;
  overflow: hidden;
  border: 2px solid rgba(255, 255, 255, 0.1);
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
}

.user-avatar.clickable {
  cursor: pointer;
  transition: all 0.3s;
}

.user-avatar.clickable:hover {
  border-color: rgba(255, 255, 255, 0.2);
  transform: scale(1.05);
}

.user-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-fallback {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: #fff;
  font-weight: 600;
}

.avatar-status {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 12px;
  height: 12px;
  border-radius: 50%;
  border: 2px solid #0a0a0a;
}

.status-online {
  background: #10B981;
}

.status-offline {
  background: #6B7280;
}

.status-away {
  background: #F59E0B;
}

.status-busy {
  background: #EF4444;
}

.avatar-badge {
  position: absolute;
  top: -4px;
  right: -4px;
  min-width: 18px;
  height: 18px;
  padding: 0 5px;
  background: #EF4444;
  border-radius: 9px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 10px;
  font-weight: 600;
  color: #fff;
  border: 2px solid #0a0a0a;
}
</style>
