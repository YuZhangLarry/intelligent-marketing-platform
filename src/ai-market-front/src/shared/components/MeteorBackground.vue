<template>
  <div class="meteor-background">
    <div v-for="i in 15" :key="i" class="meteor" :style="getMeteorStyle(i)"></div>
  </div>
</template>

<script setup lang="ts">
const getMeteorStyle = (index: number) => {
  // 随机位置和延迟，让流星看起来更自然
  const top = Math.random() * 60 // 顶部 60% 范围
  const delay = Math.random() * 15 // 0-15秒延迟
  const duration = 2 + Math.random() * 3 // 2-5秒持续时间
  const size = 1 + Math.random() // 1-2px 大小
  return {
    top: `${top}%`,
    left: `${Math.random() * 100}%`,
    animationDelay: `${delay}s`,
    animationDuration: `${duration}s`,
    width: `${80 + Math.random() * 100}px`,
    height: `${size}px`
  }
}
</script>

<style scoped>
.meteor-background {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: -1;
  overflow: hidden;
}

.meteor {
  position: absolute;
  background: linear-gradient(90deg,
    rgba(255, 255, 255, 0) 0%,
    rgba(255, 255, 255, 0.8) 50%,
    rgba(255, 255, 255, 0) 100%
  );
  border-radius: 50%;
  opacity: 0;
  transform: rotate(-45deg);
  animation: meteor-fall linear infinite;
}

@keyframes meteor-fall {
  0% {
    opacity: 0;
    transform: translateX(0) translateY(0) rotate(-45deg);
  }
  5% {
    opacity: 1;
  }
  70% {
    opacity: 0;
  }
  100% {
    opacity: 0;
    transform: translateX(-500px) translateY(500px) rotate(-45deg);
  }
}

/* 流星尾迹效果 */
.meteor::before {
  content: '';
  position: absolute;
  top: 50%;
  right: 0;
  transform: translateY(-50%);
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg,
    transparent,
    rgba(138, 180, 248, 0.4),
    rgba(138, 180, 248, 0.8)
  );
  border-radius: 50%;
  filter: blur(1px);
}
</style>
