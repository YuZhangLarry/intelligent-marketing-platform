<template>
  <div class="stage-tags" v-if="stages && stages.length > 0">
    <div
      v-for="(stage, index) in stages"
      :key="index"
      class="stage-tag"
      :class="stage.status"
      :style="{ animationDelay: `${index * 80}ms` }"
    >
      <!-- 状态圆点 -->
      <span class="tag-dot">
        <!-- pending: 灰色圆点 -->
        <span v-if="stage.status === 'pending'" class="dot dot-pending"></span>
        <!-- active: 蓝色脉冲 + spinner -->
        <span v-else-if="stage.status === 'active'" class="dot dot-active">
          <svg class="spinner" width="12" height="12" viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="3" opacity="0.2"/>
            <path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="3" stroke-linecap="round">
              <animateTransform attributeName="transform" type="rotate" from="0 12 12" to="360 12 12" dur="0.8s" repeatCount="indefinite"/>
            </path>
          </svg>
        </span>
        <!-- completed: 绿色对勾 -->
        <span v-else-if="stage.status === 'completed'" class="dot dot-completed">
          <svg width="10" height="10" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
        </span>
      </span>

      <!-- 标题文字 -->
      <span class="tag-text">{{ stage.title }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { ThinkingStep } from './AgentThinking.vue'

defineProps<{
  stages: ThinkingStep[]
}>()
</script>

<style scoped>
.stage-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
  padding: 10px 0;
}

.stage-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 5px 12px 5px 8px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
  line-height: 1;
  transition: all 0.3s ease;
  animation: tagEnter 0.35s ease both;
}

@keyframes tagEnter {
  from {
    opacity: 0;
    transform: scale(0.8);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}

/* pending */
.stage-tag.pending {
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  color: rgba(255, 255, 255, 0.35);
}

/* active */
.stage-tag.active {
  background: rgba(59, 130, 246, 0.12);
  border: 1px solid rgba(59, 130, 246, 0.3);
  color: #60a5fa;
  box-shadow: 0 0 12px rgba(59, 130, 246, 0.15);
  animation: tagEnter 0.35s ease both, tagPulse 2s ease-in-out infinite;
}

@keyframes tagPulse {
  0%, 100% {
    box-shadow: 0 0 12px rgba(59, 130, 246, 0.15);
  }
  50% {
    box-shadow: 0 0 20px rgba(59, 130, 246, 0.25);
  }
}

/* completed */
.stage-tag.completed {
  background: rgba(34, 197, 94, 0.1);
  border: 1px solid rgba(34, 197, 94, 0.25);
  color: #4ade80;
}

/* 圆点容器 */
.tag-dot {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 14px;
  height: 14px;
  flex-shrink: 0;
}

.dot {
  display: flex;
  align-items: center;
  justify-content: center;
}

.dot-pending {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.2);
}

.dot-active {
  color: #60a5fa;
}

.spinner {
  width: 12px;
  height: 12px;
}

.dot-completed {
  color: #4ade80;
}

.tag-text {
  white-space: nowrap;
}
</style>
