<template>
  <div class="chat-page">
    <!-- 背景装饰 -->
    <div class="page-bg">
      <div class="gradient-orb orb-1"></div>
      <div class="gradient-orb orb-2"></div>
    </div>

    <!-- 聊天头部 -->
    <ChatHeader :title="chatTitle" @back="router.push('/')">
      <template #right>
        <UserDropdown />
      </template>
    </ChatHeader>

    <!-- 聊天主内容区 -->
    <main class="chat-main" ref="chatContainer">
      <div class="messages-wrapper">
        <!-- 加载中 -->
        <div v-if="isLoading && messages.length === 0" class="loading-wrapper">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <!-- 消息列表 -->
        <div v-else class="messages-list">
          <template v-for="message in messages" :key="message.id">
            <!-- Agent模式：使用AgentChatMessage渲染（含思考步骤、工具调用、阶段标签） -->
            <AgentChatMessage
              v-if="isAgentMode && message.role === 'assistant'"
              :message="message"
              :is-streaming="isTyping && message.id === lastAssistantMsgId"
              :is-thinking="isThinking && message.id === lastAssistantMsgId"
              @copy="handleCopy"
              @regenerate="handleRegenerate"
            />
            <!-- Agent模式的用户消息 / 普通模式的所有消息 -->
            <ChatMessage
              v-else
              :message="message"
            />
          </template>
        </div>

        <!-- AI输入指示器 -->
        <div v-if="isTyping" class="typing-wrapper">
          <div class="typing-avatar">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/>
              <path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/>
            </svg>
          </div>
          <div class="typing-bubble">
            <div class="typing-dots">
              <span></span>
              <span></span>
              <span></span>
            </div>
          </div>
        </div>

        <!-- 底部留白 -->
        <div class="messages-spacer"></div>
      </div>
    </main>

    <!-- 信息补充对话框（Agent模式） -->
    <InfoRequestDialog
      v-if="isAgentMode && infoRequest"
      :missing-fields="infoRequest.missingFields"
      :prompt-message="infoRequest.promptMessage"
      :extracted-info="infoRequest.extractedInfo"
      @submit="handleSubmitInfo"
      @cancel="handleCancelInfo"
    />

    <!-- 输入区域 -->
    <footer class="chat-footer">
      <div class="footer-content">
        <!-- Agent状态提示 -->
        <div v-if="isAgentMode && agentState" class="agent-state-hint">
          <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <line x1="12" y1="16" x2="12" y2="12"/>
            <line x1="12" y1="8" x2="12.01" y2="8"/>
          </svg>
          <span>{{ agentState }}</span>
        </div>
        <ChatInput
          v-model="inputMessage"
          :placeholder="isAgentMode && isProcessing ? 'Agent正在处理中...' : '输入您的消息... (Enter 发送)'"
          :hint="isAgentMode ? '提示：提供产品名称、公司信息将获得更精准的策略' : 'AI生成的内容可能不准确，请核实重要信息'"
          @send="sendMessage"
          ref="chatInputRef"
          :disabled="isTyping || isProcessing"
        />
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ChatHeader, ChatMessage, ChatInput, UserDropdown, AgentChatMessage, InfoRequestDialog, type Message, type ImageData } from '@/components'
import { botApi, chatApi } from '@/shared/api'
import { useUserStore } from '@/stores'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const chatContainer = ref<HTMLElement>()
const chatInputRef = ref()
const inputMessage = ref('')
const isTyping = ref(false)
const isThinking = ref(false)
const isProcessing = ref(false)
const isLoading = ref(true)
const messages = ref<any[]>([])

// 机器人信息
const botInfo = ref<any>(null)
const conversationId = ref('')

// Agent模式状态
const sessionId = ref('')
const infoRequest = ref<any>(null)
const agentState = ref('')
let currentAbortController: AbortController | null = null

// 功能类型映射
const functionTypeMap: Record<string, string> = {
  'strategy': 'STRATEGY_ANALYSIS',
  'consultant': 'CONSULTANT'
}

const chatMode = computed(() => route.query.mode || 'strategy')

// Agent模式检测：通过query参数 agent 或 modeType=AGENT
const isAgentMode = computed(() => {
  if (route.query.agent) return true
  if (route.query.modeType === 'AGENT') return true
  // 如果加载的bot是AGENT模式
  if (botInfo.value?.modeType === 'AGENT') return true
  return false
})

const chatTitle = computed(() => {
  if (botInfo.value?.name) return botInfo.value.name
  if (isAgentMode.value) {
    const agentType = route.query.agent as string || 'MARKETING_ASSISTANT'
    return agentType === 'MARKETING_ANALYST' ? '营销分析专家' : '智能营销助手'
  }
  return chatMode.value === 'strategy' ? '营销策略分析' : '营销咨询顾问'
})

const lastAssistantMsgId = computed(() => {
  for (let i = messages.value.length - 1; i >= 0; i--) {
    if (messages.value[i].role === 'assistant') return messages.value[i].id
  }
  return ''
})

// 获取 token
const getToken = () => {
  const token = userStore.token || JSON.parse(localStorage.getItem('ai-market-user') || '{}').token || ''
  return token
}

// 检查登录状态
const checkLogin = () => {
  if (!userStore.isLoggedIn || !userStore.token) {
    router.push({
      path: '/login',
      query: { redirect: route.fullPath }
    })
    return false
  }
  return true
}

// 加载机器人信息
const loadBotInfo = async () => {
  if (!checkLogin()) return

  try {
    const functionType = functionTypeMap[chatMode.value] || route.query.agent as string || 'STRATEGY_ANALYSIS'
    const response = await botApi.getByFunctionType(functionType) as any
    if (response.code === 200 && response.data) {
      botInfo.value = response.data
    }
  } catch (error) {
    console.error('加载机器人信息失败:', error)
  }
}

// 加载历史消息
const loadHistory = async () => {
  const botId = botInfo.value?.botId
  if (!botId) return

  try {
    if (isAgentMode.value) {
      // Agent模式：从agent API加载历史
      const agentType = route.query.agent as string || botInfo.value?.functionType || 'MARKETING_ASSISTANT'
      const response = await fetch(`/api/ai/agent/history?agentType=${agentType}&limit=10`, {
        headers: { 'Authorization': `Bearer ${getToken()}` }
      })
      if (response.ok) {
        const result = await response.json()
        if (result.code === 200 && result.data) {
          messages.value = result.data.map((msg: any) => ({
            id: String(msg.id),
            role: msg.role === 'USER' ? 'user' : 'assistant',
            content: msg.content,
            timestamp: new Date(msg.createdAt).getTime()
          }))
        }
      }
    } else {
      // 普通模式：从chat API加载历史
      const response = await chatApi.getHistoryByBotId(botId, 10) as any
      if (response.code === 200 && response.data) {
        messages.value = response.data.map((msg: any) => ({
          id: String(msg.id),
          role: msg.role === 'USER' ? 'user' : 'assistant',
          content: msg.content,
          timestamp: new Date(msg.createdAt).getTime()
        }))
      }
    }
  } catch (error) {
    console.error('加载历史消息失败:', error)
  }
}

// ==================== 发送消息 ====================

const sendMessage = async () => {
  const content = inputMessage.value.trim()
  if (!content || isTyping.value || isProcessing.value) return

  if (!checkLogin()) return

  // 添加用户消息
  const userMessage: any = {
    id: Date.now().toString(),
    role: 'user',
    content,
    timestamp: Date.now()
  }
  messages.value.push(userMessage)
  inputMessage.value = ''

  await scrollToBottom()

  if (isAgentMode.value) {
    await sendAgentMessage(content)
  } else {
    await sendRegularMessage(content)
  }
}

// ==================== 普通对话模式 ====================

const sendRegularMessage = async (content: string) => {
  const assistantMsgIndex = messages.value.length
  const assistantMessage: any = {
    id: (Date.now() + 1).toString(),
    role: 'assistant',
    content: '',
    timestamp: Date.now()
  }
  messages.value.push(assistantMessage)
  isTyping.value = true

  await scrollToBottom()

  let accumulatedContent = ''
  let currentEventType = ''
  let hasReceivedContent = false

  try {
    const requestBody = {
      message: content,
      botId: botInfo.value?.botId,
      modeType: 'DIALOGUE',
      functionType: functionTypeMap[chatMode.value],
      conversationId: conversationId.value,
      stream: true,
      enableMemory: true
    }

    const response = await fetch('/api/ai/chat/stream', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${getToken()}`
      },
      body: JSON.stringify(requestBody)
    })

    if (!response.ok) throw new Error(`请求失败: ${response.status}`)

    const reader = response.body?.getReader()
    const decoder = new TextDecoder()
    if (!reader) throw new Error('无法读取响应流')

    let buffer = ''

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        const trimmedLine = line.trim()

        if (trimmedLine.startsWith('event:')) {
          currentEventType = trimmedLine.slice(6).trim()
          continue
        }

        if (trimmedLine.startsWith('data:')) {
          const data = trimmedLine.slice(5).trim()
          if (data === '[DONE]' || data === '') continue

          try {
            const parsed = JSON.parse(data)

            if (currentEventType === 'message' || currentEventType === '') {
              if (parsed.content) {
                if (!hasReceivedContent) {
                  hasReceivedContent = true
                  isTyping.value = false
                }
                accumulatedContent += parsed.content
                messages.value[assistantMsgIndex] = {
                  ...messages.value[assistantMsgIndex],
                  content: accumulatedContent
                }
                await scrollToBottom()
              }
            } else if (currentEventType === 'end') {
              if (parsed.conversationId) {
                conversationId.value = parsed.conversationId
              }
            } else if (currentEventType === 'error') {
              if (!hasReceivedContent) {
                hasReceivedContent = true
                isTyping.value = false
              }
              accumulatedContent += parsed.error ? `\n\n[错误: ${parsed.error}]` : '\n\n[出现错误，请重试]'
              messages.value[assistantMsgIndex] = {
                ...messages.value[assistantMsgIndex],
                content: accumulatedContent
              }
            }
            currentEventType = ''
          } catch (e) {
            console.warn('解析 SSE 数据失败:', e, trimmedLine)
          }
        }
      }
    }
  } catch (error: any) {
    console.error('发送消息失败:', error)
    isTyping.value = false
    messages.value[assistantMsgIndex] = {
      ...messages.value[assistantMsgIndex],
      content: '抱歉，发生了错误：' + (error.message || '未知错误')
    }
  } finally {
    isTyping.value = false
    await scrollToBottom()
  }
}

// ==================== Agent模式 ====================

const sendAgentMessage = async (content: string) => {
  isProcessing.value = true
  isThinking.value = true
  isTyping.value = true
  agentState.value = '正在分析...'

  if (currentAbortController) {
    currentAbortController.abort()
  }
  currentAbortController = new AbortController()

  const assistantMsgIndex = messages.value.length
  const assistantMessage: any = {
    id: (Date.now() + 1).toString(),
    role: 'assistant',
    content: '',
    timestamp: Date.now(),
    thinkingSteps: []
  }
  messages.value.push(assistantMessage)

  await scrollToBottom()

  let accumulatedContent = ''
  let hasReceivedContent = false

  try {
    const agentType = route.query.agent as string || botInfo.value?.functionType || 'MARKETING_ASSISTANT'
    const response = await fetch('/api/ai/agent/chat/stream', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${getToken()}`
      },
      body: JSON.stringify({
        agentType,
        message: content,
        sessionId: sessionId.value || undefined,
        showThinking: true,
        enableTools: true
      }),
      signal: currentAbortController.signal
    })

    if (!response.ok) throw new Error(`请求失败: ${response.status}`)

    const reader = response.body?.getReader()
    const decoder = new TextDecoder()
    if (!reader) throw new Error('无法读取响应流')

    let buffer = ''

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
              const steps = messages.value[assistantMsgIndex].thinkingSteps || []
              const newStep = parsed.thinkingSteps[0]

              if (parsed.currentStepIndex !== undefined) {
                const index = parsed.currentStepIndex
                for (let i = 0; i < index; i++) {
                  if (steps[i] && steps[i].status === 'active') {
                    steps[i] = { ...steps[i], status: 'completed' }
                  }
                }
                if (steps[index]) {
                  steps[index] = { ...steps[index], ...newStep, status: newStep.status || 'active' }
                } else {
                  steps[index] = { ...newStep, status: newStep.status || 'active' }
                }
                messages.value[assistantMsgIndex] = {
                  ...messages.value[assistantMsgIndex],
                  thinkingSteps: steps.slice(0, index + 1)
                }
              } else {
                steps.push({ ...newStep, status: newStep.status || 'active' })
                messages.value[assistantMsgIndex] = {
                  ...messages.value[assistantMsgIndex],
                  thinkingSteps: steps
                }
              }
              agentState.value = newStep.title || newStep.description || ''
            }
          }
          else if (type === 'thinking_completed') {
            if (messages.value[assistantMsgIndex].thinkingSteps) {
              messages.value[assistantMsgIndex].thinkingSteps = messages.value[assistantMsgIndex].thinkingSteps.map(
                (step: any) => ({ ...step, status: step.status === 'active' ? 'completed' : step.status })
              )
            }
            isThinking.value = false
            agentState.value = '生成回复中...'
          }
          else if (type === 'info_request') {
            isThinking.value = false
            isTyping.value = false
            infoRequest.value = {
              missingFields: parsed.missingFields || [],
              promptMessage: parsed.promptMessage || '',
              extractedInfo: parsed.extractedInfo || {}
            }
          }
          else if (type === 'tool' && parsed.toolCalls) {
            isThinking.value = false
            if (!hasReceivedContent) {
              isTyping.value = false
              hasReceivedContent = true
            }
            const existingTools = messages.value[assistantMsgIndex].toolCalls || []
            for (const tool of parsed.toolCalls) {
              const existingIdx = existingTools.findIndex((t: any) => t.name === tool.name)
              if (existingIdx >= 0) {
                existingTools[existingIdx] = { ...existingTools[existingIdx], ...tool, outputData: tool.outputData || existingTools[existingIdx].outputData }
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
            messages.value[assistantMsgIndex] = {
              ...messages.value[assistantMsgIndex],
              toolCalls: existingTools
            }
          }
          else if (type === 'content' && parsed.content) {
            if (!hasReceivedContent) {
              isThinking.value = false
              isTyping.value = false
              hasReceivedContent = true
            }
            accumulatedContent += parsed.content
            messages.value[assistantMsgIndex] = {
              ...messages.value[assistantMsgIndex],
              content: accumulatedContent
            }
          }
          else if (type === 'result' && parsed.result) {
            const result = parsed.result
            if (result.data) {
              messages.value[assistantMsgIndex] = {
                ...messages.value[assistantMsgIndex],
                metadata: { ...(messages.value[assistantMsgIndex].metadata || {}), ...result.data }
              }
            }
            if (result.score) {
              messages.value[assistantMsgIndex] = {
                ...messages.value[assistantMsgIndex],
                metadata: { ...(messages.value[assistantMsgIndex].metadata || {}), score: result.score }
              }
            }
          }
          else if (type === 'end') {
            sessionId.value = parsed.sessionId || sessionId.value
          }
          else if (type === 'error') {
            if (!hasReceivedContent) {
              isTyping.value = false
              hasReceivedContent = true
            }
            accumulatedContent += '\n\n[错误: ' + (parsed.error || '未知错误') + ']'
            messages.value[assistantMsgIndex] = {
              ...messages.value[assistantMsgIndex],
              content: accumulatedContent
            }
          }

          await scrollToBottom()
        } catch (e) {
          console.warn('解析SSE数据失败:', e, trimmedLine)
        }
      }
    }
  } catch (error: any) {
    if (error.name === 'AbortError') {
      console.log('请求已取消')
      return
    }
    console.error('Agent执行失败:', error)
    messages.value[assistantMsgIndex] = {
      ...messages.value[assistantMsgIndex],
      content: '抱歉，发生了错误：' + (error.message || '未知错误')
    }
  } finally {
    isProcessing.value = false
    isThinking.value = false
    isTyping.value = false
    agentState.value = ''
    currentAbortController = null
    await scrollToBottom()
  }
}

// ==================== 信息补充（Agent模式） ====================

const handleSubmitInfo = async (info: any) => {
  if (!sessionId.value) return

  infoRequest.value = null
  isProcessing.value = true
  isThinking.value = true
  isTyping.value = true
  agentState.value = '正在处理补充信息...'

  if (currentAbortController) {
    currentAbortController.abort()
  }
  currentAbortController = new AbortController()

  // 添加用户消息
  messages.value.push({
    id: Date.now().toString(),
    role: 'user',
    content: `补充信息：${JSON.stringify(info)}`,
    timestamp: Date.now()
  })

  // 创建助手消息
  const assistantMsgIndex = messages.value.length
  const assistantMessage: any = {
    id: (Date.now() + 1).toString(),
    role: 'assistant',
    content: '',
    timestamp: Date.now(),
    thinkingSteps: []
  }
  messages.value.push(assistantMessage)

  await scrollToBottom()

  let accumulatedContent = ''
  let hasReceivedContent = false

  try {
    const response = await fetch(`/api/ai/agent/session/${sessionId.value}/info/stream`, {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${getToken()}`
      },
      body: JSON.stringify({ message: '继续处理', info }),
      signal: currentAbortController.signal
    })

    if (!response.ok) throw new Error(`请求失败: ${response.status}`)

    const reader = response.body?.getReader()
    const decoder = new TextDecoder()
    if (!reader) throw new Error('无法读取响应流')

    let buffer = ''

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

          if (type === 'thinking') {
            if (parsed.thinkingSteps && parsed.thinkingSteps.length > 0) {
              const steps = messages.value[assistantMsgIndex].thinkingSteps || []
              const newStep = parsed.thinkingSteps[0]
              if (parsed.currentStepIndex !== undefined) {
                const index = parsed.currentStepIndex
                for (let i = 0; i < index; i++) {
                  if (steps[i] && steps[i].status === 'active') {
                    steps[i] = { ...steps[i], status: 'completed' }
                  }
                }
                if (steps[index]) {
                  steps[index] = { ...steps[index], ...newStep, status: newStep.status || 'active' }
                } else {
                  steps[index] = { ...newStep, status: newStep.status || 'active' }
                }
                messages.value[assistantMsgIndex] = {
                  ...messages.value[assistantMsgIndex],
                  thinkingSteps: steps.slice(0, index + 1)
                }
              } else {
                steps.push({ ...newStep, status: newStep.status || 'active' })
                messages.value[assistantMsgIndex] = {
                  ...messages.value[assistantMsgIndex],
                  thinkingSteps: steps
                }
              }
              agentState.value = newStep.title || newStep.description || ''
            }
          }
          else if (type === 'thinking_completed') {
            if (messages.value[assistantMsgIndex].thinkingSteps) {
              messages.value[assistantMsgIndex].thinkingSteps = messages.value[assistantMsgIndex].thinkingSteps.map(
                (step: any) => ({ ...step, status: step.status === 'active' ? 'completed' : step.status })
              )
            }
            isThinking.value = false
            agentState.value = '生成回复中...'
          }
          else if (type === 'content' && parsed.content) {
            if (!hasReceivedContent) {
              isThinking.value = false
              isTyping.value = false
              hasReceivedContent = true
            }
            accumulatedContent += parsed.content
            messages.value[assistantMsgIndex] = {
              ...messages.value[assistantMsgIndex],
              content: accumulatedContent
            }
          }
          else if (type === 'end') {
            sessionId.value = parsed.sessionId || sessionId.value
          }
          else if (type === 'error') {
            if (!hasReceivedContent) {
              isTyping.value = false
              hasReceivedContent = true
            }
            accumulatedContent += '\n\n[错误: ' + (parsed.error || '未知错误') + ']'
            messages.value[assistantMsgIndex] = {
              ...messages.value[assistantMsgIndex],
              content: accumulatedContent
            }
          }

          await scrollToBottom()
        } catch (e) {
          console.warn('解析SSE数据失败:', e, trimmedLine)
        }
      }
    }
  } catch (error: any) {
    if (error.name === 'AbortError') {
      console.log('请求已取消')
      return
    }
    console.error('提交补充信息失败:', error)
    messages.value[assistantMsgIndex] = {
      ...messages.value[assistantMsgIndex],
      content: '抱歉，处理补充信息时发生错误：' + (error.message || '未知错误')
    }
  } finally {
    isProcessing.value = false
    isThinking.value = false
    isTyping.value = false
    agentState.value = ''
    currentAbortController = null
    await scrollToBottom()
  }
}

const handleCancelInfo = () => {
  infoRequest.value = null
}

// ==================== 通用方法 ====================

const handleCopy = (content: string) => {
  navigator.clipboard.writeText(content)
}

const handleRegenerate = () => {
  const lastUserMsg = [...messages.value].reverse().find(m => m.role === 'user')
  if (lastUserMsg) {
    messages.value = messages.value.filter(m => m.role !== 'assistant' || messages.value.indexOf(m) < messages.value.lastIndexOf(lastUserMsg))
    if (isAgentMode.value) {
      sendAgentMessage(lastUserMsg.content)
    } else {
      sendRegularMessage(lastUserMsg.content)
    }
  }
}

const scrollToBottom = async () => {
  await nextTick()
  if (chatContainer.value) {
    chatContainer.value.scrollTop = chatContainer.value.scrollHeight
  }
}

onMounted(async () => {
  await loadBotInfo()
  await loadHistory()
  isLoading.value = false
  await nextTick()

  // 检查是否有初始消息（从搜索框等传递过来）
  const initialMessage = route.query.message as string
  if (initialMessage) {
    inputMessage.value = initialMessage
  }

  chatInputRef.value?.focus()
})

// 监听 chatMode 变化，重新加载 bot 信息和历史消息
watch(chatMode, async () => {
  messages.value = []
  conversationId.value = ''
  sessionId.value = ''
  await loadBotInfo()
  await loadHistory()
})

onUnmounted(() => {
  if (currentAbortController) {
    currentAbortController.abort()
    currentAbortController = null
  }
  // 通知后端结束Agent会话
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
.chat-page {
  display: flex;
  flex-direction: column;
  height: 100vh;
  background: transparent;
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
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 聊天主内容区 */
.chat-main {
  flex: 1;
  overflow-y: auto;
  position: relative;
  z-index: 1;
}

.messages-wrapper {
  max-width: 800px;
  margin: 0 auto;
  padding: 24px;
  min-height: 100%;
}

.messages-list {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* 输入指示器 */
.typing-wrapper {
  display: flex;
  gap: 12px;
  align-items: flex-end;
  animation: slideIn 0.3s ease;
}

.typing-avatar {
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #3B82F6 0%, #8B5CF6 100%);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.typing-avatar svg {
  color: #fff;
}

.typing-bubble {
  padding: 14px 18px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
}

.typing-dots {
  display: flex;
  gap: 4px;
}

.typing-dots span {
  width: 8px;
  height: 8px;
  background: #666;
  border-radius: 50%;
  animation: bounce 1.4s infinite;
}

.typing-dots span:nth-child(2) { animation-delay: 0.2s; }
.typing-dots span:nth-child(3) { animation-delay: 0.4s; }

@keyframes bounce {
  0%, 60%, 100% { transform: translateY(0); }
  30% { transform: translateY(-8px); }
}

@keyframes slideIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

.messages-spacer {
  height: 16px;
}

/* 输入区域 */
.chat-footer {
  position: relative;
  z-index: 10;
  background: linear-gradient(to top, rgba(10, 10, 10, 0.95) 0%, rgba(10, 10, 10, 0.8) 50%, transparent 100%);
  padding: 20px 24px 24px;
}

.footer-content {
  max-width: 800px;
  margin: 0 auto;
}

/* Agent状态提示 */
.agent-state-hint {
  display: flex;
  align-items: center;
  gap: 6px;
  margin-bottom: 8px;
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

/* 响应式 */
@media (max-width: 768px) {
  .messages-wrapper {
    padding: 16px;
  }

  .orb-1 { width: 250px; height: 250px; }
  .orb-2 { width: 200px; height: 200px; }
}
</style>
