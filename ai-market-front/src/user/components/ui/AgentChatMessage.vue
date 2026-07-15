<template>
  <div class="agent-chat-message" :class="message.role">
    <!-- 思考过程展示 (仅 assistant，默认折叠，用户点击展开) -->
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
      <div v-if="!(message.role === 'assistant' && isThinking && !message.content)" class="message-avatar">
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

          <!-- 流式指示器：底部渐变流光条 -->
          <div v-if="isStreaming" class="stream-bar"></div>
        </div>

        <!-- 阶段进度 Tags（在气泡下方、操作按钮上方） -->
        <AgentStageTags
          v-if="message.role === 'assistant' && thinkingSteps.length > 0"
          :stages="thinkingSteps"
        />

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
        <div v-for="(tool, index) in toolCalls" :key="index" class="tool-call-item" :class="{ 'tool-table': tool.outputType === 'table', 'tool-file': tool.outputType === 'file', 'tool-search': tool.outputType === 'search' }">
          <div class="tool-name-row">
            <span class="tool-name">{{ toolDisplayName(tool) }}</span>
            <span class="tool-status" :class="tool.status">{{ toolStatusText(tool.status) }}</span>
          </div>

          <!-- 表格渲染 -->
          <div v-if="tool.outputType === 'table' && tool.outputData" class="table-wrapper">
            <div v-if="tool.outputData.title" class="table-title">{{ tool.outputData.title }}</div>
            <table class="data-table">
              <thead>
                <tr>
                  <th v-for="(header, hi) in tool.outputData.headers" :key="hi">{{ header }}</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="(row, ri) in tool.outputData.rows" :key="ri">
                  <td v-for="(cell, ci) in row" :key="ci">{{ cell }}</td>
                </tr>
              </tbody>
            </table>
            <div v-if="tool.outputData.rowCount !== undefined" class="table-info">
              {{ tool.outputData.rowCount }} 行 × {{ tool.outputData.columnCount }} 列
            </div>
          </div>

          <!-- 搜索结果 -->
          <div v-if="tool.outputType === 'search' && tool.outputData && tool.status === 'completed'" class="search-results-area">
            <div class="search-query">搜索: {{ tool.outputData.query }}</div>
            <div class="search-content">{{ tool.outputData.content }}</div>
          </div>

          <!-- 文件下载按钮 -->
          <div v-if="tool.outputType === 'file' && tool.outputData && tool.status === 'completed'" class="file-download-area">
            <div class="file-info">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <polyline points="14 2 14 8 20 8"/>
                <line x1="16" y1="13" x2="8" y2="13"/>
                <line x1="16" y1="17" x2="8" y2="17"/>
              </svg>
              <span class="file-name">{{ tool.outputData.fileName }}</span>
              <span class="file-size" v-if="tool.outputData.sizeFormatted">{{ tool.outputData.sizeFormatted }}</span>
            </div>
            <button class="download-btn" @click="downloadFile(tool.outputData)">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                <polyline points="7 10 12 15 17 10"/>
                <line x1="12" y1="15" x2="12" y2="3"/>
              </svg>
              下载文件
            </button>
          </div>

          <!-- 错误信息 -->
          <div v-if="tool.outputType === 'file' && tool.outputData?.error" class="tool-error">
            {{ tool.outputData.error }}
          </div>

          <!-- 普通文本输出 -->
          <div v-if="tool.output && tool.outputType !== 'table' && tool.outputType !== 'file' && tool.outputType !== 'search'" class="tool-output">{{ formatToolOutput(tool.output) }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'
import AgentThinking, { type ThinkingStep } from './AgentThinking.vue'
import AgentStageTags from './AgentStageTags.vue'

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
  metadata?: any
}

export interface ToolCall {
  name: string
  displayName?: string
  status: 'running' | 'completed' | 'error'
  input?: Record<string, any>
  output?: string
  outputType?: 'table' | 'file' | 'search' | 'text'
  outputData?: Record<string, any>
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
    // 默认不展开思考区域，StageTags作为主要进度指示
    // showThinking保持false，除非用户手动展开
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

  // 处理列表
  content = content.replace(/^[\s]*[-*]\s+(.*)$/gm, '<li class="md-list-item">$1</li>')
  content = content.replace(/(<li class="md-list-item">.*<\/li>)\n(?!\s*[-*])/g, '$1</ul>\n')
  content = content.replace(/(?<!<\/ul>\n)(<li class="md-list-item">)/g, '<ul class="md-list">$1')

  // 处理引用 > text
  content = content.replace(/^>\s+(.*)$/gm, '<blockquote class="md-blockquote">$1</blockquote>')

  // 处理换行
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

const toolDisplayName = (tool: ToolCall) => {
  const nameMap: Record<string, string> = {
    generate_table: '生成表格',
    download_file: '生成下载文件',
    web_search: '联网搜索'
  }
  return tool.displayName || nameMap[tool.name] || tool.name
}

const downloadFile = (outputData: Record<string, any>) => {
  if (!outputData.base64Content || !outputData.fileName) return

  try {
    const binaryStr = atob(outputData.base64Content)
    const bytes = new Uint8Array(binaryStr.length)
    for (let i = 0; i < binaryStr.length; i++) {
      bytes[i] = binaryStr.charCodeAt(i)
    }
    const blob = new Blob([bytes], { type: outputData.mimeType || 'application/octet-stream' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = outputData.fileName
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
  } catch (e) {
    // fallback: download text content directly
    const blob = new Blob([outputData.textContent || ''], { type: 'text/plain;charset=UTF-8' })
    const url = URL.createObjectURL(blob)
    const link = document.createElement('a')
    link.href = url
    link.download = outputData.fileName
    document.body.appendChild(link)
    link.click()
    document.body.removeChild(link)
    URL.revokeObjectURL(url)
  }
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
  gap: 10px;
  width: 100%;
  animation: messageIn 0.4s ease;
}

.agent-chat-message.user {
  margin-left: auto;
}

@keyframes messageIn {
  from {
    opacity: 0;
    transform: translateY(10px) scale(0.98);
  }
  to {
    opacity: 1;
    transform: translateY(0) scale(1);
  }
}

/* 思考区域 */
.thinking-section {
  margin-bottom: 4px;
}

/* 消息主体 */
.message-body {
  display: flex;
  gap: 14px;
  max-width: 100%;
}

.agent-chat-message.assistant .message-body {
  max-width: 750px;
}

.agent-chat-message.user .message-body {
  margin-left: auto;
}

.agent-chat-message.user .message-body {
  flex-direction: row-reverse;
}

/* 头像 + 发光环 */
.message-avatar {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
}

.agent-chat-message.assistant .message-avatar svg {
  width: 20px;
  height: 20px;
}

.agent-chat-message.user .message-avatar svg {
  width: 20px;
  height: 20px;
}

.agent-chat-message.assistant .message-avatar {
  background: linear-gradient(135deg, #3B82F6 0%, #8B5CF6 100%);
  box-shadow:
    0 4px 12px rgba(0, 0, 0, 0.2),
    0 0 0 2px rgba(59, 130, 246, 0.2);
}

.agent-chat-message.assistant .message-avatar svg {
  color: #fff;
}

.agent-chat-message.user .message-avatar {
  background: rgba(255, 255, 255, 0.1);
  box-shadow:
    0 4px 12px rgba(0, 0, 0, 0.2),
    0 0 0 2px rgba(255, 255, 255, 0.08);
}

.agent-chat-message.user .message-avatar svg {
  color: #999;
}

.message-content {
  flex: 1;
  min-width: 0;
  max-width: 100%;
}

.agent-chat-message.assistant .message-content {
  max-width: 680px;
}

.agent-chat-message.user .message-content {
  max-width: 500px;
}

/* 消息气泡 — 升级样式 */
.message-bubble {
  padding: 14px 18px;
  border-radius: 16px;
  font-size: 15px;
  line-height: 1.7;
  word-break: break-word;
  position: relative;
  overflow: hidden;
}

/* 助手气泡：glass效果 */
.agent-chat-message.assistant .message-bubble {
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: #e5e5e5;
  backdrop-filter: blur(10px);
  box-shadow:
    0 4px 16px rgba(0, 0, 0, 0.15),
    0 8px 32px rgba(0, 0, 0, 0.1),
    inset 0 1px 0 rgba(255, 255, 255, 0.05);
}

/* 用户气泡：三色渐变 + 内高光 */
.agent-chat-message.user .message-bubble {
  background: linear-gradient(135deg, #3B82F6 0%, #6366F1 50%, #8B5CF6 100%);
  color: #fff;
  box-shadow:
    0 4px 16px rgba(59, 130, 246, 0.3),
    0 8px 32px rgba(99, 102, 241, 0.15),
    inset 0 1px 0 rgba(255, 255, 255, 0.15);
}

/* 流式指示器：底部渐变流光条 */
.stream-bar {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: linear-gradient(90deg, transparent, #3B82F6, #8B5CF6, #3B82F6, transparent);
  background-size: 200% 100%;
  animation: streamBar 1.5s linear infinite;
}

@keyframes streamBar {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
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
  gap: 10px;
  margin-top: 10px;
  padding-left: 4px;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  background: rgba(255, 255, 255, 0.06);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 8px;
  color: #777;
  cursor: pointer;
  transition: all 0.25s;
}

.action-btn:hover {
  background: rgba(59, 130, 246, 0.15);
  border-color: rgba(59, 130, 246, 0.3);
  color: #3B82F6;
  transform: translateY(-1px);
}

.message-time {
  font-size: 12px;
  color: #666;
  margin-top: 8px;
  padding: 0 6px;
  font-weight: 500;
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

/* 表格渲染 */
.tool-table {
  padding: 0;
  overflow: hidden;
}

.table-wrapper {
  overflow-x: auto;
  padding: 12px;
}

.table-title {
  font-size: 14px;
  font-weight: 600;
  color: #e5e5e5;
  margin-bottom: 10px;
  text-align: center;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.data-table th {
  background: rgba(59, 130, 246, 0.15);
  color: #93c5fd;
  padding: 8px 12px;
  text-align: left;
  font-weight: 600;
  border-bottom: 2px solid rgba(59, 130, 246, 0.3);
  white-space: nowrap;
}

.data-table td {
  padding: 7px 12px;
  color: #ccc;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.data-table tbody tr:hover {
  background: rgba(255, 255, 255, 0.04);
}

.data-table tbody tr:nth-child(even) {
  background: rgba(255, 255, 255, 0.02);
}

.table-info {
  font-size: 11px;
  color: #666;
  margin-top: 8px;
  text-align: right;
}

/* 文件下载 */
.tool-file {
  padding: 0;
  overflow: hidden;
}

.file-download-area {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 14px;
  gap: 12px;
}

.file-info {
  display: flex;
  align-items: center;
  gap: 8px;
  color: #ccc;
  min-width: 0;
  flex: 1;
}

.file-name {
  font-size: 13px;
  font-weight: 500;
  color: #e5e5e5;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.file-size {
  font-size: 11px;
  color: #666;
  flex-shrink: 0;
}

.download-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  background: linear-gradient(135deg, #3B82F6, #6366F1);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  flex-shrink: 0;
  white-space: nowrap;
}

.download-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

.download-btn:active {
  transform: translateY(0);
}

.tool-error {
  padding: 10px 14px;
  color: #ef4444;
  font-size: 12px;
}

.tool-name-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 12px;
  gap: 8px;
}

/* 搜索结果 */
.tool-search {
  padding: 0;
  overflow: hidden;
}

.search-results-area {
  padding: 12px 14px;
}

.search-query {
  font-size: 12px;
  color: #a78bfa;
  margin-bottom: 10px;
  padding: 6px 10px;
  background: rgba(139, 92, 246, 0.1);
  border-radius: 6px;
  border-left: 3px solid #8B5CF6;
}

.search-content {
  font-size: 13px;
  color: #ccc;
  line-height: 1.7;
  white-space: pre-wrap;
  word-break: break-word;
}
</style>
