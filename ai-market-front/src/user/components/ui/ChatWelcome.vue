<template>
  <div class="chat-welcome">
    <!-- 装饰背景 -->
    <div class="welcome-bg">
      <div class="bg-circle circle-1"></div>
      <div class="bg-circle circle-2"></div>
      <div class="bg-circle circle-3"></div>
    </div>

    <!-- 主要内容 -->
    <div class="welcome-content">
      <div class="welcome-icon">
        <div class="icon-inner">
          <svg width="40" height="40" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/>
            <path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/>
          </svg>
        </div>
        <div class="icon-glow"></div>
      </div>

      <h2 class="welcome-title">{{ title }}</h2>
      <p class="welcome-desc">{{ description }}</p>

      <!-- 快速提示词 -->
      <div class="quick-prompts">
        <div
          v-for="(prompt, index) in prompts"
          :key="index"
          class="prompt-card"
          :style="{ '--delay': index * 0.1 + 's' }"
          @click="$emit('select-prompt', prompt)"
        >
          <div class="prompt-icon">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
            </svg>
          </div>
          <span>{{ prompt }}</span>
          <svg class="prompt-arrow" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="9 18 15 12 9 6"/>
          </svg>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  title: string
  description: string
  prompts: string[]
}>()

defineEmits<{
  'select-prompt': [prompt: string]
}>()
</script>

<script lang="ts">
export default {
  name: 'ChatWelcome'
}
</script>

<style scoped>
.chat-welcome {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 50vh;
  padding: 40px 20px;
  position: relative;
}

/* 装饰背景 */
.welcome-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  overflow: hidden;
  pointer-events: none;
}

.bg-circle {
  position: absolute;
  border-radius: 50%;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1), rgba(139, 92, 246, 0.05));
  filter: blur(60px);
}

.circle-1 {
  width: 300px;
  height: 300px;
  top: -100px;
  left: -100px;
}

.circle-2 {
  width: 200px;
  height: 200px;
  bottom: -50px;
  right: -50px;
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.1), rgba(59, 130, 246, 0.05));
}

.circle-3 {
  width: 150px;
  height: 150px;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: radial-gradient(circle, rgba(59, 130, 246, 0.05) 0%, transparent 70%);
}

.welcome-content {
  position: relative;
  z-index: 1;
  text-align: center;
  max-width: 480px;
  width: 100%;
}

.welcome-icon {
  position: relative;
  width: 80px;
  height: 80px;
  margin: 0 auto 24px;
}

.icon-inner {
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #3B82F6 0%, #8B5CF6 100%);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  position: relative;
  z-index: 2;
}

.icon-inner svg {
  color: #fff;
}

.icon-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 100%;
  height: 100%;
  background: linear-gradient(135deg, #3B82F6, #8B5CF6);
  border-radius: 20px;
  filter: blur(20px);
  opacity: 0.5;
  animation: glow 2s ease-in-out infinite;
}

@keyframes glow {
  0%, 100% {
    opacity: 0.4;
    transform: translate(-50%, -50%) scale(1);
  }
  50% {
    opacity: 0.6;
    transform: translate(-50%, -50%) scale(1.05);
  }
}

.welcome-title {
  font-size: 26px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 12px;
  background: linear-gradient(135deg, #fff 0%, #ccc 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.welcome-desc {
  font-size: 14px;
  color: #999;
  margin: 0 0 36px;
}

/* 快速提示词 */
.quick-prompts {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.prompt-card {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 16px 20px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  color: #ccc;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: left;
  animation: promptIn 0.5s ease backwards;
  animation-delay: var(--delay);
}

@keyframes promptIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

.prompt-card:hover {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(59, 130, 246, 0.3);
  transform: translateX(4px);
  color: #fff;
}

.prompt-icon {
  width: 32px;
  height: 32px;
  background: rgba(59, 130, 246, 0.1);
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #3B82F6;
  flex-shrink: 0;
}

.prompt-card span {
  flex: 1;
}

.prompt-arrow {
  color: #666;
  transition: all 0.3s;
  flex-shrink: 0;
}

.prompt-card:hover .prompt-arrow {
  color: #3B82F6;
  transform: translateX(4px);
}
</style>
