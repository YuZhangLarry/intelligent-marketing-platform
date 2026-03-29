<template>
  <div class="agent-chat-message" :class="message.role">
    <!-- 思考过程展示 (仅 assistant) -->
    <div v-if="message.role === 'assistant' && showThinking" class="thinking-section">
      <AgentThinking
        :is-thinking="isThinking"
        :is-completed="isThinkingCompleted"
        :steps="thinkingSteps"
        ref="thinkingRef"
      />
    </div>

    <!-- 消息主体 -->
    <div class="message-body">
      <div class="message-avatar">
        <svg v-if="message.role === 'assistant'" width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/>
          <path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/>
        </svg>
        <svg v-else width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
          <circle cx="12" cy="7" r="4"/>
        </svg>
      </div>
      <div class="message-content">
        <div class="message-bubble" :class="{ streaming: isStreaming }">
          <div v-if="message.role === 'assistant' && isThinking && !message.content" class="thinking-placeholder">
            <span class="placeholder-dot"></span>
            <span class="placeholder-dot"></span>
            <span class="placeholder-dot"></span>
          </div>
          <div v-else class="message-text" v-html="renderedContent"></div>
        </div>
        <div class="message-actions" v-if="message.role === 'assistant' && !isThinking">
          <button class="action-btn" @click="copyContent" title="复制">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="9" y="9" width="13" height="13" rx="2" ry="2"/>
              <path d="M5 15H4a2 2 0 0 1-2-2V4a2 2 0 0 1 2-2h9a2 2 0 0 1 2 2v1"/>
            </svg>
          </button>
          <button class="action-btn" @click="regenerate" title="重新生成">
            <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 4 23 10 17 10"/>
              <path d="M20.49 15a9 9 0 1 1-2.12-9.36L23 10"/>
            </svg>
          </button>
        </div>
        <div class="message-time">{{ formattedTime }}</div>
      </div>
    </div>

    <!-- 工具调用展示 -->
    <div v-if="message.role === 'assistant' && toolCalls && toolCalls.length > 0" class="tool-calls-section">
      <div class="tool-calls-header">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M14.7 6.3a1 1 0 0 0 0 1.4l1.6 1.6a1 1 0 0 0 1.4 0l3.77-3.77a6 6 0 0 1-7.94 7.94l-6.91 6.91a2.12 2.12 0 0 1-3-3l6.91-6.91a6 6 0 0 1 7.94-7.94l-3.76 3.76z"/>
        </svg>
        <span>工具调用</span>
      </div>
      <div class="tool-calls-list">
        <div v-for="(tool, index) in toolCalls" :key="index" class="tool-call-item">
          <div class="tool-name">{{ tool.name }}</div>
          <div class="tool-status" :class="tool.status">{{ toolStatusText(tool.status) }}</div>
          <div v-if="tool.input" class="tool-input">{{ formatToolInput(tool.input) }}</div>
          <div v-if="tool.output" class="tool-output">{{ formatToolOutput(tool.output) }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import AgentThinking, { type ThinkingStep } from './AgentThinking.vue'

export interface AgentMessage {
  id: string
  role: 'user' | 'assistant'
  content: string
  timestamp: number
  thinking?: boolean
  thinkingSteps?: ThinkingStep[]
  thinkingExpanded?: boolean
  toolCalls?: ToolCall[]
  resultData?: any
}

export interface ToolCall {
  name: string
  status: 'running' | 'completed' | 'error'
  input?: Record<string, any>
  output?: string
}

const props = defineProps<{
  message: AgentMessage
  isStreaming?: boolean
  isThinking?: boolean
}>()

const emit = defineEmits<{
  copy: [content: string]
  regenerate: []
}>()

const thinkingRef = ref<InstanceType<typeof AgentThinking>>()
const showThinking = ref(false)
const isThinkingCompleted = ref(false)
const thinkingSteps = ref<ThinkingStep[]>([])

const toolCalls = computed(() => props.message.toolCalls)

watch(() => props.message.thinkingSteps, (steps) => {
  if (steps && steps.length > 0) {
    thinkingSteps.value = steps
    showThinking.value = true
  }
}, { immediate: true, deep: true })

watch(() => props.message.thinking, (thinking) => {
  showThinking.value = !!thinking
}, { immediate: true })

watch(() => props.isThinking, (thinking) => {
  if (!thinking) {
    isThinkingCompleted.value = true
  }
})

const renderedContent = computed(() => {
  if (!props.message.content) return ''

  let content = props.message.content

  // 处理标题 # ## ###
  content = content.replace(/^###\s+(.*)$/gm, '<h3 class="md-h3">$1</h3>')
  content = content.replace(/^##\s+(.*)$/gm, '<h2 class="md-h2">$1</h2>')
  content = content.replace(/^#\s+(.*)$/gm, '<h1 class="md-h1">$1</h1>')

  // 处理分隔线
  content = content.replace(/^---$/gm, '<hr class="md-hr">')

  // 处理粗体 **text**
  content = content.replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')

  // 处理斜体 *text*
  content = content.replace(/\*(.*?)\*/g, '<em>$1</em>')

  // 处理行内代码 `code`
  content = content.replace(/`([^`]+)`/g, '<code class="inline-code">$1</code>')

  // 处理代码块
  content = content.replace(/```(\w+)?\n([\s\S]*?)```/g, '<pre class="code-block"><code>$2</code></pre>')

  // 处理列表 - 支持带emoji的列表
  content = content.replace(/^[\s]*[-*•]\s+(.*)$/gm, '<li class="md-list-item">$1</li>')
  content = content.replace(/(<li class="md-list-item">.*<\/li>)\n(?!\s*[-*•])/g, '$1</ul>\n')
  content = content.replace(/(?<!<\/ul>\n)(<li class="md-list-item">)/g, '<ul class="md-list">$1')

  // 处理引用 > text
  content = content.replace(/^>\s+(.*)$/gm, '<blockquote class="md-blockquote">$1</blockquote>')

  // 处理换行（但不在HTML标签内）
  content = content.replace(/\n(?!<)/g, '<br>')

  return content
})

const formattedTime = computed(() => {
  const date = new Date(props.message.timestamp)
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${hours}:${minutes}`
})

const copyContent = () => {
  emit('copy', props.message.content)
}

const regenerate = () => {
  emit('regenerate')
}

const toolStatusText = (status: string) => {
  const statusMap: Record<string, string> = {
    running: '执行中',
    completed: '完成',
    error: '失败'
  }
  return statusMap[status] || status
}

const formatToolInput = (input: Record<string, any>) => {
  return JSON.stringify(input, null, 2)
}

const formatToolOutput = (output: string) => {
  if (output.length > 200) {
    return output.substring(0, 200) + '...'
  }
  return output
}
</script>

<script lang="ts">
export default {
  name: 'AgentChatMessage'
}
</script>

<style scoped>
.agent-chat-message {
  display: flex;
  flex-direction: column;
  gap: 8px;
  max-width: 90%;
  animation: messageIn 0.3s ease;
}

.agent-chat-message.user {
  margin-left: auto;
}

@keyframes messageIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 思考区域 */
.thinking-section {
  margin-bottom: 4px;
}

/* 消息主体 */
.message-body {
  display: flex;
  gap: 12px;
}

.agent-chat-message.user .message-body {
  flex-direction: row-reverse;
}

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.agent-chat-message.assistant .message-avatar {
  background: linear-gradient(135deg, #3B82F6 0%, #8B5CF6 100%);
}

.agent-chat-message.assistant .message-avatar svg {
  color: #fff;
}

.agent-chat-message.user .message-avatar {
  background: rgba(255, 255, 255, 0.1);
}

.agent-chat-message.user .message-avatar svg {
  color: #999;
}

.message-content {
  flex: 1;
  min-width: 0;
}

.message-bubble {
  padding: 14px 18px;
  border-radius: 16px;
  font-size: 15px;
  line-height: 1.6;
  word-break: break-word;
}

.agent-chat-message.assistant .message-bubble {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  color: #e5e5e5;
}

.agent-chat-message.user .message-bubble {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
}

.message-bubble.streaming {
  position: relative;
}

.message-bubble.streaming::after {
  content: '';
  position: absolute;
  right: 14px;
  bottom: 14px;
  width: 6px;
  height: 6px;
  background: #3B82F6;
  border-radius: 50%;
  animation: cursorBlink 1s infinite;
}

@keyframes cursorBlink {
  0%, 50% { opacity: 1; }
  51%, 100% { opacity: 0; }
}

.thinking-placeholder {
  display: flex;
  gap: 6px;
  padding: 4px 0;
}

.placeholder-dot {
  width: 6px;
  height: 6px;
  background: #666;
  border-radius: 50%;
  animation: bounce 1.4s infinite;
}

.placeholder-dot:nth-child(2) {
  animation-delay: 0.2s;
}

.placeholder-dot:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes bounce {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-6px);
  }
}

.message-text {
  white-space: pre-wrap;
}

.message-text :deep(.inline-code) {
  background: rgba(0, 0, 0, 0.3);
  border-radius: 4px;
  padding: 2px 6px;
  font-family: 'SF Mono', 'Monaco', 'Cascadia Code', monospace;
  font-size: 13px;
  color: #3B82F6;
}

.message-text :deep(.code-block) {
  background: rgba(0, 0, 0, 0.4);
  border-radius: 8px;
  padding: 12px;
  margin: 8px 0;
  overflow-x: auto;
}

.message-text :deep(.code-block code) {
  font-family: 'SF Mono', 'Monaco', 'Cascadia Code', monospace;
  font-size: 13px;
  color: #e5e5e5;
}

.message-text :deep(.bullet) {
  color: #3B82F6;
}

.agent-chat-message.user .message-text :deep(.bullet) {
  color: rgba(255, 255, 255, 0.7);
}

/* Markdown 样式 */
.message-text :deep(.md-h1) {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  margin: 16px 0 12px;
  line-height: 1.3;
}

.message-text :deep(.md-h2) {
  font-size: 17px;
  font-weight: 600;
  color: #e5e5e5;
  margin: 14px 0 10px;
  line-height: 1.4;
}

.message-text :deep(.md-h3) {
  font-size: 15px;
  font-weight: 600;
  color: #ccc;
  margin: 12px 0 8px;
  line-height: 1.4;
}

.message-text :deep(.md-hr) {
  border: none;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.1), transparent);
  margin: 16px 0;
}

.message-text :deep(.md-list) {
  margin: 8px 0;
  padding-left: 20px;
}

.message-text :deep(.md-list-item) {
  color: #ccc;
  line-height: 1.8;
  margin: 4px 0;
}

.message-text :deep(.md-blockquote) {
  background: rgba(59, 130, 246, 0.08);
  border-left: 3px solid #3B82F6;
  padding: 10px 14px;
  margin: 12px 0;
  border-radius: 0 8px 8px 0;
  color: #999;
  font-style: italic;
}

/* 消息操作按钮 */
.message-actions {
  display: flex;
  gap: 8px;
  margin-top: 8px;
  padding-left: 4px;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 28px;
  height: 28px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 6px;
  color: #666;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #999;
}

.message-time {
  font-size: 11px;
  color: #666;
  margin-top: 6px;
  padding: 0 4px;
}

.agent-chat-message.user .message-time {
  text-align: right;
}

/* 工具调用区域 */
.tool-calls-section {
  margin-top: 8px;
  background: rgba(139, 92, 246, 0.05);
  border: 1px solid rgba(139, 92, 246, 0.2);
  border-radius: 10px;
  overflow: hidden;
}

.tool-calls-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 14px;
  background: rgba(139, 92, 246, 0.1);
  font-size: 12px;
  font-weight: 500;
  color: #a78bfa;
}

.tool-calls-list {
  padding: 8px;
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.tool-call-item {
  background: rgba(0, 0, 0, 0.2);
  border-radius: 8px;
  padding: 10px 12px;
}

.tool-name {
  font-size: 13px;
  font-weight: 500;
  color: #e5e5e5;
  margin-bottom: 4px;
}

.tool-status {
  display: inline-block;
  font-size: 11px;
  padding: 2px 8px;
  border-radius: 10px;
  margin-left: 8px;
}

.tool-status.running {
  background: rgba(59, 130, 246, 0.2);
  color: #3B82F6;
}

.tool-status.completed {
  background: rgba(34, 197, 94, 0.2);
  color: #22c55e;
}

.tool-status.error {
  background: rgba(239, 68, 68, 0.2);
  color: #ef4444;
}

.tool-input,
.tool-output {
  font-size: 11px;
  font-family: 'SF Mono', 'Monaco', monospace;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 6px;
  padding: 8px;
  margin-top: 6px;
  color: #999;
  white-space: pre-wrap;
  word-break: break-all;
}

.tool-output {
  color: #22c55e;
}
</style>
