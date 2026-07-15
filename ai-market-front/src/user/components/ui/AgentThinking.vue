<template>
  <div class="agent-thinking" :class="{ expanded: isExpanded || (props.expanded && !isThinking), completed: isCompleted }">
    <!-- 思考过程头部 -->
    <div class="thinking-header" @click="toggleExpand">
      <div class="thinking-status">
        <div class="status-icon" :class="statusClass">
          <svg v-if="isThinking" width="14" height="14" viewBox="0 0 24 24" fill="none">
            <circle cx="12" cy="12" r="10" stroke="currentColor" stroke-width="2" opacity="0.25"/>
            <path d="M12 2a10 10 0 0 1 10 10" stroke="currentColor" stroke-width="2" stroke-linecap="round">
              <animateTransform attributeName="transform" type="rotate" from="0 12 12" to="360 12 12" dur="1s" repeatCount="indefinite"/>
            </path>
          </svg>
          <svg v-else-if="isCompleted" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2.5">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
          <svg v-else width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <line x1="12" y1="16" x2="12" y2="12"/>
            <line x1="12" y1="8" x2="12.01" y2="8"/>
          </svg>
        </div>
        <span class="status-text">{{ statusText }}</span>
        <!-- 步骤计数 -->
        <span v-if="steps.length > 0" class="step-count">{{ completedStepsCount }}/{{ steps.length }}</span>
      </div>
      <div class="thinking-toggle" v-if="!isThinking">
        <span class="toggle-text">{{ isExpanded ? '收起' : '展开' }}</span>
        <svg width="16" height="16" viewBox="0 0 16 16" fill="currentColor" :class="{ rotate: isExpanded }">
          <path d="M4 6l4 4 4-4H4z"/>
        </svg>
      </div>
    </div>

    <!-- 思考步骤列表 -->
    <div class="thinking-steps" v-show="isExpanded">
      <div
        v-for="(step, index) in steps"
        :key="index"
        class="thinking-step"
        :class="{
          active: step.status === 'active',
          completed: step.status === 'completed',
          pending: step.status === 'pending'
        }"
      >
        <div class="step-indicator">
          <div class="step-dot"></div>
          <div v-if="index < steps.length - 1" class="step-line"></div>
        </div>
        <div class="step-content">
          <div class="step-title">{{ step.title }}</div>
          <div v-if="step.description" class="step-description">{{ step.description }}</div>
          <div v-if="step.details" class="step-details">
            <div v-for="(detail, dIndex) in step.details" :key="dIndex" class="detail-item">
              <span class="detail-label">{{ detail.label }}:</span>
              <span class="detail-value">{{ detail.value }}</span>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'

export interface ThinkingStep {
  title: string
  description?: string
  status: 'pending' | 'active' | 'completed' | 'error'
  details?: Array<{ label: string; value: string }>
}

const props = defineProps<{
  isThinking?: boolean
  isCompleted?: boolean
  steps?: ThinkingStep[]
  expanded?: boolean  // 外部控制的展开状态
}>()

const isExpanded = ref(false)
const defaultSteps = ref<ThinkingStep[]>([])

const steps = computed(() => props.steps || defaultSteps.value)

// 不再自动展开：StageTags作为主要进度指示，Thinking Timeline仅作为详情补充
// 用户可以点击手动展开查看详细步骤

const statusClass = computed(() => ({
  thinking: props.isThinking,
  completed: props.isCompleted
}))

const statusText = computed(() => {
  if (props.isThinking) return '思考中...'
  if (props.isCompleted) return '思考完成'
  return '准备思考'
})

// 完成的步骤计数
const completedStepsCount = computed(() => {
  return steps.value.filter(s => s.status === 'completed').length
})

const toggleExpand = () => {
  if (!props.isThinking) {
    isExpanded.value = !isExpanded.value
  }
}

// 添加步骤
const addStep = (step: ThinkingStep) => {
  defaultSteps.value.push(step)
}

// 更新步骤状态
const updateStep = (index: number, updates: Partial<ThinkingStep>) => {
  if (defaultSteps.value[index]) {
    defaultSteps.value[index] = { ...defaultSteps.value[index], ...updates }
  }
}

// 完成当前步骤，开始下一步
const completeStep = (index: number) => {
  if (defaultSteps.value[index]) {
    defaultSteps.value[index].status = 'completed'
    if (defaultSteps.value[index + 1]) {
      defaultSteps.value[index + 1].status = 'active'
    }
  }
}

// 设置错误状态
const setError = (index: number, description?: string) => {
  if (defaultSteps.value[index]) {
    defaultSteps.value[index].status = 'error'
    if (description) {
      defaultSteps.value[index].description = description
    }
  }
}

// 重置所有步骤
const resetSteps = () => {
  defaultSteps.value = []
}

// 暴露方法供父组件调用
defineExpose({
  addStep,
  updateStep,
  completeStep,
  setError,
  resetSteps
})
</script>

<style scoped>
.agent-thinking {
  background: rgba(59, 130, 246, 0.06);
  border: 1px solid rgba(59, 130, 246, 0.25);
  border-radius: 14px;
  margin-bottom: 16px;
  overflow: hidden;
  transition: all 0.3s ease;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.1);
}

.agent-thinking.expanded {
  background: rgba(59, 130, 246, 0.08);
}

.agent-thinking.completed {
  background: rgba(34, 197, 94, 0.05);
  border-color: rgba(34, 197, 94, 0.2);
}

/* 思考头部 */
.thinking-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 14px 18px;
  cursor: pointer;
  user-select: none;
  transition: background 0.2s;
}

.thinking-header:hover {
  background: rgba(255, 255, 255, 0.03);
}

.thinking-status {
  display: flex;
  align-items: center;
  gap: 10px;
}

.status-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  color: #3B82F6;
}

.status-icon.thinking {
  color: #3B82F6;
  animation: pulse 1.5s ease-in-out infinite;
}

.status-icon.completed {
  color: #22c55e;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

.status-text {
  font-size: 14px;
  font-weight: 500;
  color: #bbb;
}

.step-count {
  font-size: 12px;
  padding: 3px 10px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 12px;
  color: #888;
  margin-left: 10px;
}

.agent-thinking.completed .step-count {
  background: rgba(34, 197, 94, 0.15);
  color: #22c55e;
}

.thinking-toggle {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #666;
  font-size: 12px;
  transition: color 0.2s;
}

.thinking-header:hover .thinking-toggle {
  color: #999;
}

.toggle-text {
  opacity: 0.8;
}

.thinking-toggle svg {
  transition: transform 0.3s ease;
}

.thinking-toggle svg.rotate {
  transform: rotate(180deg);
}

/* 思考步骤 */
.thinking-steps {
  padding: 0 18px 18px;
}

.thinking-step {
  display: flex;
  gap: 14px;
  padding: 14px 0;
  position: relative;
}

.step-indicator {
  display: flex;
  flex-direction: column;
  align-items: center;
  flex-shrink: 0;
}

.step-dot {
  width: 14px;
  height: 14px;
  border-radius: 50%;
  background: #333;
  border: 2px solid #444;
  transition: all 0.3s ease;
  position: relative;
  z-index: 1;
}

.thinking-step.pending .step-dot {
  background: #333;
  border-color: #444;
}

.thinking-step.active .step-dot {
  background: #3B82F6;
  border-color: #3B82F6;
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.2);
  animation: dotPulse 2s ease-in-out infinite;
}

.thinking-step.completed .step-dot {
  background: #22c55e;
  border-color: #22c55e;
}

.thinking-step.error .step-dot {
  background: #ef4444;
  border-color: #ef4444;
}

@keyframes dotPulse {
  0%, 100% {
    box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.2);
  }
  50% {
    box-shadow: 0 0 0 8px rgba(59, 130, 246, 0.1);
  }
}

.step-line {
  width: 2px;
  flex: 1;
  background: #333;
  margin-top: 4px;
  min-height: 24px;
  transition: background 0.3s;
}

.thinking-step.completed + .thinking-step .step-line,
.thinking-step.completed .step-line {
  background: rgba(34, 197, 94, 0.3);
}

.thinking-step.active .step-line {
  background: linear-gradient(to bottom, rgba(59, 130, 246, 0.5), rgba(59, 130, 246, 0.1));
}

.step-content {
  flex: 1;
  padding-top: 2px;
}

.step-title {
  font-size: 14px;
  font-weight: 500;
  color: #e5e5e5;
  margin-bottom: 6px;
}

.thinking-step.pending .step-title {
  color: #777;
}

.thinking-step.active .step-title {
  color: #3B82F6;
}

.step-description {
  font-size: 13px;
  color: #aaa;
  line-height: 1.6;
}

.step-details {
  margin-top: 10px;
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
}

.detail-item {
  font-size: 12px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 8px;
  padding: 6px 12px;
}

.detail-label {
  color: #777;
  margin-right: 6px;
}

.detail-value {
  color: #bbb;
}

.thinking-step.active .detail-value {
  color: #3B82F6;
}
</style>
