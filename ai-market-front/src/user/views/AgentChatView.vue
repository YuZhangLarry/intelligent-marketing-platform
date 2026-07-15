<template>
  <div class="agent-chat-view">
    <!-- 背景装饰 -->
    <div class="page-bg">
      <div class="gradient-orb orb-1"></div>
      <div class="gradient-orb orb-2"></div>
    </div>

    <!-- 聊天头部 -->
    <header class="chat-header">
      <div class="header-left">
        <button class="back-btn" @click="handleBack">
          <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <path d="M19 12H5M12 19l-7-7 7-7"/>
          </svg>
        </button>
        <div class="agent-info">
          <h1 class="agent-title">{{ agentConfig.name }}</h1>
          <p class="agent-desc">{{ agentConfig.description }}</p>
        </div>
      </div>
      <div class="header-right">
        <div class="agent-status" :class="{ active: isActive }">
          <span class="status-dot"></span>
          <span class="status-text">{{ isActive ? '在线' : '离线' }}</span>
        </div>
        <UserDropdown />
      </div>
    </header>

    <!-- 聊天主内容区 -->
    <main class="chat-main" ref="chatContainer">
      <div class="messages-wrapper">
        <!-- 加载中 -->
        <div v-if="isLoading" class="loading-wrapper">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <!-- 欢迎区域 -->
        <div v-else-if="messages.length === 0" class="welcome-section">
          <div class="welcome-icon">
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/>
              <path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/>
            </svg>
          </div>
          <h2 class="welcome-title">{{ agentConfig.name }}</h2>
          <p class="welcome-desc">{{ agentConfig.description }}</p>

          <!-- 快捷提示 -->
          <div class="quick-prompts">
            <button
              v-for="(prompt, index) in quickPrompts"
              :key="index"
              class="prompt-btn"
              @click="handleQuickPrompt(prompt)"
            >
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
              </svg>
              {{ prompt }}
            </button>
          </div>

          <!-- Agent能力展示 -->
          <div v-if="agentConfig.capabilities" class="capabilities">
            <div class="capabilities-title">能力</div>
            <div class="capability-tags">
              <span v-for="cap in agentConfig.capabilities" :key="cap" class="capability-tag">
                {{ cap }}
              </span>
            </div>
          </div>
        </div>

        <!-- 消息列表 -->
        <div v-else class="messages-list">
          <AgentMessage
            v-for="message in messages"
            :key="message.id"
            :message="message"
            :is-streaming="isStreaming && message.id === lastMessageId"
            :is-thinking="isThinking && message.id === lastMessageId"
            @copy="handleCopy"
            @regenerate="handleRegenerate"
          />
        </div>

        <!-- 底部留白 -->
        <div class="messages-spacer"></div>
      </div>
    </main>

    <!-- 信息补充对话框 -->
    <InfoRequestDialog
      v-if="infoRequest"
      :missing-fields="infoRequest.missingFields"
      :prompt-message="infoRequest.promptMessage"
      :extracted-info="infoRequest.extractedInfo"
      @submit="handleSubmitInfo"
      @cancel="handleCancelInfo"
    />

    <!-- 输入区域 -->
    <footer class="chat-footer">
      <div class="footer-content">
        <ChatInput
          v-model="inputMessage"
          :placeholder="inputPlaceholder"
          :hint="inputHint"
          :disabled="isProcessing"
          @send="sendMessage"
          ref="chatInputRef"
        />

        <!-- Agent状态提示 -->
        <div v-if="agentState" class="agent-state-hint">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <line x1="12" y1="16" x2="12" y2="12"/>
            <line x1="12" y1="8" x2="12.01" y2="8"/>
          </svg>
          <span>{{ agentState }}</span>
        </div>
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, nextTick, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { UserDropdown, ChatInput } from '@/components'
import AgentMessage, { type AgentMessage as AgentMessageType } from '@/user/components/ui/AgentChatMessage.vue'
import InfoRequestDialog from '@/user/components/ui/InfoRequestDialog.vue'

const router = useRouter()
const route = useRoute()

// refs
const chatContainer = ref<HTMLElement>()
const chatInputRef = ref()

// state
const inputMessage = ref('')
const messages = ref<AgentMessageType[]>([])
const isLoading = ref(true)
const isStreaming = ref(false)
const isThinking = ref(false)
const isProcessing = ref(false)
const isActive = ref(true)

// Agent配置
const agentType = ref('MARKETING_ASSISTANT')
const sessionId = ref('')
const agentConfig = ref<any>({
  name: '智能营销助手',
  description: '告诉我您的产品和需求，我将为您制定完整的营销策略',
  capabilities: ['策略分析', '内容生成', '效果评估']
})

// 信息补充
const infoRequest = ref<any>(null)

// Agent状态
const agentState = ref('')

// AbortController for SSE connections
let currentAbortController: AbortController | null = null

// 快捷提示
const quickPrompts = ref([
  '帮我为新产品制定营销策略',
  '分析我的营销方案有什么问题',
  '帮我优化营销内容'
])

// 输入提示
const inputPlaceholder = computed(() => {
  if (isThinking.value) return 'Agent正在思考中...'
  if (isProcessing.value) return '正在处理...'
  return '输入您的消息... (Enter 发送)'
})

const inputHint = computed(() => {
  if (agentType.value === 'MARKETING_ASSISTANT') {
    return '提示：提供产品名称、公司信息将获得更精准的策略'
  }
  return 'AI生成的内容可能不准确，请核实重要信息'
})

const lastMessageId = computed(() => {
  return messages.value.length > 0 ? messages.value[messages.value.length - 1].id : ''
})

// 获取token
const getToken = (): string => {
  const userStoreStr = localStorage.getItem('ai-market-user')
  return userStoreStr ? JSON.parse(userStoreStr).token : ''
}

// 获取Agent配置
const loadAgentConfig = async () => {
  const type = route.query.agent as string || 'MARKETING_ASSISTANT'
  agentType.value = type

  try {
    const response = await fetch(`/api/ai/agent/config/${type}`, {
      headers: { 'Authorization': `Bearer ${getToken()}` }
    })

    if (response.ok) {
      const result = await response.json()
      if (result.code === 200 && result.data) {
        agentConfig.value = result.data

        if (type === 'MARKETING_ANALYST') {
          quickPrompts.value = [
            '分析当前市场趋势',
            '竞争对手分析',
            '目标用户画像分析'
          ]
        }
      }
    }
  } catch (error) {
    console.error('加载Agent配置失败:', error)
  }
}

// ==================== SSE流式解析（提取为公共函数） ====================

/**
 * 通用SSE流解析函数，executeAgent 和 handleSubmitInfo 共用
 */
const parseSSEStream = async (response: Response, assistantMessage: AgentMessageType) => {
  const reader = response.body?.getReader()
  const decoder = new TextDecoder()

  if (!reader) {
    throw new Error('无法读取响应流')
  }

  let buffer = ''
  let accumulatedContent = ''
  let hasReceivedContent = false

  try {
    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        const trimmedLine = line.trim()
        if (!trimmedLine.startsWith('data:') || trimmedLine === 'data:') continue

        const data = trimmedLine.slice(5).trim()
        if (data === '[DONE]' || data === '') continue

        try {
          const parsed = JSON.parse(data)
          const type = parsed.type || 'content'

          if (type === 'session_start') {
            sessionId.value = parsed.sessionId
          }
          else if (type === 'thinking') {
            if (parsed.thinkingSteps && parsed.thinkingSteps.length > 0) {
              const steps = assistantMessage.thinkingSteps || []
              const newStep = parsed.thinkingSteps[0]

              if (parsed.currentStepIndex !== undefined) {
                const index = parsed.currentStepIndex
                for (let i = 0; i < index; i++) {
                  if (steps[i] && steps[i].status === 'active') {
                    steps[i].status = 'completed'
                  }
                }
                if (steps[index]) {
                  steps[index] = { ...steps[index], ...newStep, status: newStep.status || 'active' }
                } else {
                  steps[index] = { ...newStep, status: newStep.status || 'active' }
                }
                assistantMessage.thinkingSteps = steps.slice(0, index + 1)
              } else {
                steps.push({ ...newStep, status: newStep.status || 'active' })
                assistantMessage.thinkingSteps = steps
              }

              agentState.value = newStep.title || newStep.description || ''
            }
          }
          else if (type === 'thinking_completed') {
            if (assistantMessage.thinkingSteps) {
              assistantMessage.thinkingSteps = assistantMessage.thinkingSteps.map(step => ({
                ...step,
                status: step.status === 'active' ? 'completed' : step.status
              }))
            }
            isThinking.value = false
            agentState.value = '生成回复中...'
          }
          else if (type === 'info_request') {
            isThinking.value = false
            infoRequest.value = {
              missingFields: parsed.missingFields || [],
              promptMessage: parsed.promptMessage || '',
              extractedInfo: parsed.extractedInfo || {}
            }
          }
          else if (type === 'tool' && parsed.toolCalls) {
            isThinking.value = false
            if (!hasReceivedContent) {
              isStreaming.value = true
              hasReceivedContent = true
            }
            const existingTools = assistantMessage.toolCalls || []
            for (const tool of parsed.toolCalls) {
              const existingIdx = existingTools.findIndex((t: any) => t.name === tool.name)
              if (existingIdx >= 0) {
                existingTools[existingIdx] = {
                  ...existingTools[existingIdx],
                  ...tool,
                  outputData: tool.outputData || existingTools[existingIdx].outputData
                }
              } else {
                existingTools.push({
                  name: tool.name,
                  displayName: tool.displayName || tool.name,
                  status: tool.status || 'completed',
                  input: tool.input,
                  output: tool.output,
                  outputType: tool.outputType || 'text',
                  outputData: tool.outputData
                })
              }
            }
            assistantMessage.toolCalls = existingTools
          }
          else if (type === 'content' && parsed.content) {
            if (!hasReceivedContent) {
              isThinking.value = false
              isStreaming.value = true
              hasReceivedContent = true
            }
            accumulatedContent += parsed.content
            assistantMessage.content = accumulatedContent
          }
          else if (type === 'result' && parsed.result) {
            const result = parsed.result
            if (result.data) {
              assistantMessage.metadata = result.data
            }
            if (result.score) {
              assistantMessage.metadata = { ...assistantMessage.metadata, score: result.score }
            }
          }
          else if (type === 'end') {
            sessionId.value = parsed.sessionId || sessionId.value
          }
          else if (type === 'error') {
            assistantMessage.content += '\n\n[错误: ' + parsed.error + ']'
          }

          await scrollToBottom()
        } catch (e) {
          console.warn('解析SSE数据失败:', e, trimmedLine)
        }
      }
    }
  } finally {
    reader.releaseLock()
  }
}

// 发送消息
const sendMessage = async () => {
  const content = inputMessage.value.trim()
  if (!content || isProcessing.value) return

  const userMessage: AgentMessageType = {
    id: Date.now().toString(),
    role: 'user',
    content,
    timestamp: Date.now()
  }
  messages.value.push(userMessage)
  inputMessage.value = ''

  await scrollToBottom()
  await executeAgent(content)
}

// 执行Agent
const executeAgent = async (content: string) => {
  isProcessing.value = true
  isThinking.value = true
  agentState.value = '正在分析...'

  // 取消之前的请求
  if (currentAbortController) {
    currentAbortController.abort()
  }
  currentAbortController = new AbortController()

  const assistantMessage: AgentMessageType = {
    id: (Date.now() + 1).toString(),
    role: 'assistant',
    content: '',
    timestamp: Date.now(),
    thinkingSteps: []
  }
  messages.value.push(assistantMessage)

  await scrollToBottom()

  try {
    const response = await fetch('/api/ai/agent/chat/stream', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${getToken()}`
      },
      body: JSON.stringify({
        agentType: agentType.value,
        message: content,
        sessionId: sessionId.value || undefined,
        showThinking: true,
        enableTools: true
      }),
      signal: currentAbortController.signal
    })

    if (!response.ok) {
      throw new Error(`请求失败: ${response.status}`)
    }

    await parseSSEStream(response, messages.value[messages.value.length - 1])

  } catch (error: any) {
    if (error.name === 'AbortError') {
      console.log('请求已取消')
      return
    }
    console.error('Agent执行失败:', error)
    messages.value[messages.value.length - 1].content = '抱歉，发生了错误：' + (error.message || '未知错误')
  } finally {
    isProcessing.value = false
    isThinking.value = false
    isStreaming.value = false
    agentState.value = ''
    currentAbortController = null
    await scrollToBottom()
  }
}

// 提交补充信息（修复：使用parseSSEStream替代response.json()）
const handleSubmitInfo = async (info: any) => {
  if (!sessionId.value) return

  infoRequest.value = null
  isProcessing.value = true
  isThinking.value = true
  agentState.value = '正在处理补充信息...'

  // 取消之前的请求
  if (currentAbortController) {
    currentAbortController.abort()
  }
  currentAbortController = new AbortController()

  // 添加用户消息
  const userMessage: AgentMessageType = {
    id: Date.now().toString(),
    role: 'user',
    content: `补充信息：${JSON.stringify(info)}`,
    timestamp: Date.now()
  }
  messages.value.push(userMessage)

  // 创建助手消息
  const assistantMessage: AgentMessageType = {
    id: (Date.now() + 1).toString(),
    role: 'assistant',
    content: '',
    timestamp: Date.now(),
    thinkingSteps: []
  }
  messages.value.push(assistantMessage)

  await scrollToBottom()

  try {
    const response = await fetch(`/api/ai/agent/session/${sessionId.value}/info/stream`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${getToken()}`
      },
      body: JSON.stringify({
        message: '继续处理',
        info
      }),
      signal: currentAbortController.signal
    })

    if (!response.ok) {
      throw new Error(`请求失败: ${response.status}`)
    }

    // 使用共用的SSE解析函数
    await parseSSEStream(response, messages.value[messages.value.length - 1])

  } catch (error: any) {
    if (error.name === 'AbortError') {
      console.log('请求已取消')
      return
    }
    console.error('提交补充信息失败:', error)
    messages.value[messages.value.length - 1].content = '抱歉，处理补充信息时发生错误：' + (error.message || '未知错误')
  } finally {
    isProcessing.value = false
    isThinking.value = false
    isStreaming.value = false
    agentState.value = ''
    currentAbortController = null
    await scrollToBottom()
  }
}

// 取消信息补充
const handleCancelInfo = () => {
  infoRequest.value = null
}

// 快捷提示
const handleQuickPrompt = (prompt: string) => {
  inputMessage.value = prompt
  sendMessage()
}

// 复制内容
const handleCopy = (content: string) => {
  navigator.clipboard.writeText(content)
}

// 重新生成
const handleRegenerate = () => {
  const lastUserMsg = [...messages.value].reverse().find(m => m.role === 'user')
  if (lastUserMsg) {
    messages.value = messages.value.filter(m => m.id !== lastMessageId.value)
    executeAgent(lastUserMsg.content)
  }
}

// 返回
const handleBack = () => {
  router.push('/')
}

// 滚动到底部
const scrollToBottom = async () => {
  await nextTick()
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight
  }
}

onMounted(async () => {
  await loadAgentConfig()
  isLoading.value = false
  await nextTick()
  chatInputRef.value?.focus()
})

onUnmounted(() => {
  // 取消进行中的SSE请求
  if (currentAbortController) {
    currentAbortController.abort()
    currentAbortController = null
  }

  // 通知后端结束会话
  if (sessionId.value) {
    const token = getToken()
    fetch(`/api/ai/agent/session/${sessionId.value}`, {
      method: 'DELETE',
      headers: { 'Authorization': `Bearer ${token}` }
    }).catch(() => {})
  }
})
</script>

<style scoped>
.agent-chat-view {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: #0a0a0a;
  position: relative;
  overflow: hidden;
}

/* 背景装饰 */
.page-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
  z-index: 0;
}

.gradient-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.3;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #3B82F6 0%, #8B5CF6 100%);
  top: -100px;
  right: -100px;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #8B5CF6 0%, #EC4899 100%);
  bottom: -50px;
  left: -50px;
}

/* 头部 */
.chat-header {
  position: relative;
  z-index: 10;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 12px 20px;
  background: rgba(10, 10, 10, 0.8);
  backdrop-filter: blur(20px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 16px;
}

.back-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 8px;
  color: #999;
  cursor: pointer;
  transition: all 0.2s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.agent-info {
  flex: 1;
}

.agent-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.agent-desc {
  font-size: 12px;
  color: #666;
  margin: 2px 0 0 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

.agent-status {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: #666;
}

.agent-status.active {
  color: #22c55e;
}

.status-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #444;
}

.agent-status.active .status-dot {
  background: #22c55e;
  animation: pulse 2s infinite;
}

@keyframes pulse {
  0%, 100% { opacity: 1; }
  50% { opacity: 0.5; }
}

/* 主内容区 */
.chat-main {
  flex: 1;
  position: relative;
  z-index: 1;
  overflow-y: auto;
}

.messages-wrapper {
  max-width: 900px;
  margin: 0 auto;
  padding: 24px 20px;
  min-height: 100%;
}

/* 加载状态 */
.loading-wrapper {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #999;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #3B82F6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
  margin-bottom: 16px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 欢迎区域 */
.welcome-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 60vh;
  padding: 40px 20px;
  text-align: center;
}

.welcome-icon {
  width: 120px;
  height: 120px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.15), rgba(139, 92, 246, 0.15));
  border: 2px solid rgba(59, 130, 246, 0.3);
  border-radius: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #3B82F6;
  margin-bottom: 32px;
  box-shadow:
    0 0 40px rgba(59, 130, 246, 0.2),
    inset 0 0 40px rgba(59, 130, 246, 0.1);
  animation: float 3s ease-in-out infinite;
}

@keyframes float {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(-10px); }
}

.welcome-title {
  font-size: 36px;
  font-weight: 700;
  background: linear-gradient(135deg, #fff 0%, rgba(255, 255, 255, 0.7) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  margin: 0 0 16px 0;
  letter-spacing: -0.5px;
}

.welcome-desc {
  font-size: 16px;
  color: #888;
  margin: 0 0 48px 0;
  max-width: 480px;
  line-height: 1.6;
}

.quick-prompts {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 16px;
  margin-bottom: 48px;
  max-width: 700px;
}

.prompt-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 16px 24px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  color: #bbb;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.3s ease;
  backdrop-filter: blur(10px);
}

.prompt-btn:hover {
  background: rgba(59, 130, 246, 0.15);
  border-color: rgba(59, 130, 246, 0.4);
  color: #fff;
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(59, 130, 246, 0.2);
}

.prompt-btn svg {
  flex-shrink: 0;
  opacity: 0.6;
  transition: opacity 0.3s;
}

.prompt-btn:hover svg {
  opacity: 1;
}

.capabilities {
  text-align: center;
}

.capabilities-title {
  font-size: 13px;
  color: #666;
  margin-bottom: 16px;
  text-transform: uppercase;
  letter-spacing: 1px;
}

.capability-tags {
  display: flex;
  justify-content: center;
  flex-wrap: wrap;
  gap: 12px;
}

.capability-tag {
  padding: 10px 20px;
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.1), rgba(59, 130, 246, 0.1));
  border: 1px solid rgba(139, 92, 246, 0.2);
  border-radius: 24px;
  font-size: 14px;
  font-weight: 500;
  color: #a78bfa;
  transition: all 0.3s;
}

.capability-tag:hover {
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.2), rgba(59, 130, 246, 0.2));
  border-color: rgba(139, 92, 246, 0.4);
  transform: scale(1.05);
}

/* 消息列表 */
.messages-list {
  display: flex;
  flex-direction: column;
  gap: 28px;
  width: 100%;
}

.messages-spacer {
  height: 24px;
}

/* 底部 */
.chat-footer {
  position: relative;
  z-index: 10;
  background: linear-gradient(to top, rgba(10, 10, 10, 0.98) 0%, rgba(10, 10, 10, 0.85) 50%, transparent 100%);
  padding: 16px 20px 28px;
}

.footer-content {
  max-width: 900px;
  margin: 0 auto;
}

.agent-state-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-top: 8px;
  padding: 0 4px;
  font-size: 11px;
  color: #3B82F6;
}

/* 滚动条 */
.chat-main::-webkit-scrollbar {
  width: 6px;
}

.chat-main::-webkit-scrollbar-track {
  background: transparent;
}

.chat-main::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 3px;
}

.chat-main::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.25);
}
</style>
