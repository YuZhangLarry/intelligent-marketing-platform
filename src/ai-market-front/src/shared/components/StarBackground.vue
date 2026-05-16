<template>
  <div class="star-background">
    <div v-for="star in stars" :key="star.id" class="star" :style="star.style"></div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'

interface Star {
  id: number
  style: Record<string, string>
}

const stars = ref<Star[]>([])

// 星星颜色调色板
const starColors = [
  '255, 255, 255', // 纯白
  '200, 220, 255', // 淡蓝
  '255, 220, 200', // 暖白
  '200, 255, 220', // 淡绿
  '255, 200, 255', // 淡紫
  '255, 255, 200', // 淡黄
  '180, 210, 255', // 天蓝
  '255, 180, 220', // 粉色
]

onMounted(() => {
  const starList: Star[] = []
  for (let i = 0; i < 150; i++) {
    const size = Math.random() * 2.5 + 0.5 // 0.5 - 3px
    const color = starColors[Math.floor(Math.random() * starColors.length)]
    const top = Math.random() * 100
    const left = Math.random() * 100
    const delay = Math.random() * 5 // 0-5秒延迟
    const duration = 2 + Math.random() * 4 // 2-6秒闪烁周期

    starList.push({
      id: i,
      style: {
        top: `${top}%`,
        left: `${left}%`,
        width: `${size}px`,
        height: `${size}px`,
        backgroundColor: `rgba(${color}, ${0.6 + Math.random() * 0.4})`,
        animationDelay: `${delay}s`,
        animationDuration: `${duration}s`,
        boxShadow: `0 0 ${size * 2}px rgba(${color}, ${0.3 + Math.random() * 0.3})`,
      }
    })
  }
  stars.value = starList
})
</script>

<style scoped>
.star-background {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 1;
  overflow: hidden;
}

.star {
  position: absolute;
  border-radius: 50%;
  animation: twinkle ease-in-out infinite;
}

@keyframes twinkle {
  0%, 100% {
    opacity: 0.3;
    transform: scale(0.8);
  }
  50% {
    opacity: 1;
    transform: scale(1.2);
  }
}

/* 部分星星添加额外闪烁动画 */
.star:nth-child(3n) {
  animation-name: twinkle-pulse;
}

@keyframes twinkle-pulse {
  0%, 100% {
    opacity: 0.2;
    transform: scale(0.7);
  }
  25% {
    opacity: 0.8;
    transform: scale(1);
  }
  50% {
    opacity: 1;
    transform: scale(1.3);
  }
  75% {
    opacity: 0.5;
    transform: scale(0.9);
  }
}
</style>
