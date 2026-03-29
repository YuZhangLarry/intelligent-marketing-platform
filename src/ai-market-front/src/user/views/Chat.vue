<template>
  <div class="chat-page">
    <!-- 背景装饰 -->
    <div class="page-bg">
      <div class="gradient-orb orb-1"></div>
      <div class="gradient-orb orb-2"></div>
      <div class="grid-pattern"></div>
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
        <div v-if="isLoading" class="loading-wrapper">
          <div class="loading-spinner"></div>
          <p>加载中...</p>
        </div>

        <!-- 欢迎区域 -->
        <ChatWelcome
          v-else-if="messages.length === 0"
          :title="chatTitle"
          :description="chatDescription"
          :prompts="quickPrompts"
          @select-prompt="handleQuickPrompt"
        />

        <!-- 消息列表 -->
        <div v-else class="messages-list">
          <div v-for="message in messages" :key="message.id" class="message-item">
            <ChatMessage :message="message" />
          </div>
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

    <!-- 输入区域 -->
    <footer class="chat-footer">
      <div class="footer-content">
        <ChatInput
          v-model="inputMessage"
          placeholder="输入您的消息... (Enter 发送)"
          hint="AI生成的内容可能不准确，请核实重要信息"
          @send="sendMessage"
          ref="chatInputRef"
          :disabled="isTyping"
        />
      </div>
    </footer>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, nextTick, onMounted, onUnmounted, watch } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ChatHeader, ChatWelcome, ChatMessage, ChatInput, UserDropdown, type Message, type ImageData } from '@/components'
import { botApi, interactiveMarketingApi } from '@/shared/api'
import { useUserStore } from '@/stores'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const chatContainer = ref<HTMLElement>()
const chatInputRef = ref()
const inputMessage = ref('')
const isTyping = ref(false)
const isLoading = ref(true)
const messages = ref<Message[]>([])

// 机器人信息
const botInfo = ref<any>(null)
const conversationId = ref('')

// Agent 模式状态
const isAgentMode = computed(() => route.query.agent === 'marketing')
const agentSessionId = ref('')
const isProcessingAgent = ref(false)

// 功能类型映射
const functionTypeMap: Record<string, string> = {
  'strategy': 'STRATEGY_ANALYSIS',
  'consultant': 'CONSULTANT'
}

const chatMode = computed(() => route.query.mode || 'strategy')

const chatTitle = computed(() => {
  if (isAgentMode.value) {
    return '智能营销助手'
  }
  return botInfo.value?.name || (chatMode.value === 'strategy' ? '营销策略分析' : '营销咨询顾问')
})

const chatDescription = computed(() => {
  if (isAgentMode.value) {
    return '告诉我您的产品和需求，我将为您制定完整的营销策略'
  }
  return botInfo.value?.description || (
    chatMode.value === 'strategy'
      ? '已有产品？我来帮您分析营销策略'
      : '有什么创意想法？我来提供专业建议'
  )
})

const quickPrompts = computed(() => {
  if (isAgentMode.value) {
    return [
      '帮我为新产品制定营销策略',
      '分析我的营销方案有什么问题',
      '帮我优化营销内容'
    ]
  }
  if (chatMode.value === 'strategy') {
    return [
      '如何制定新产品的市场推广策略？',
      '怎样分析竞争对手的营销方式？',
      '如何提升品牌在社交媒体上的影响力？'
    ]
  }
  return [
    '我有一个产品创意，想听听建议',
    '如何确定目标用户群体？',
    '营销预算应该怎么分配？'
  ]
})

// 获取 token
const getToken = () => {
  const token = userStore.token || ''
  console.log('Chat.vue - 获取 token:', token ? `${token.substring(0, 10)}...` : 'EMPTY')
  console.log('Chat.vue - isLoggedIn:', userStore.isLoggedIn)
  return token
}

// 检查登录状态
const checkLogin = () => {
  if (!userStore.isLoggedIn || !userStore.token) {
    console.warn('用户未登录，跳转到登录页')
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

  // Agent 模式不需要加载机器人信息
  if (isAgentMode.value) {
    isLoading.value = false
    return
  }

  try {
    const functionType = functionTypeMap[chatMode.value] || 'STRATEGY_ANALYSIS'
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
  // Agent 模式不加载历史消息
  if (isAgentMode.value) return
  if (!botInfo.value?.botId) return

  const token = getToken()
  if (!token) {
    console.warn('Token 为空，无法加载历史消息')
    return
  }

  try {
    // 按 botId 查询历史，每个bot有独立的历史消息
    // 使用新的API路径 /api/ai/chat/bot/{botId}/history
    const response = await fetch(`/api/ai/chat/bot/${botInfo.value.botId}/history?limit=10`, {
      headers: {
        'Authorization': `Bearer ${token}`
      }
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
  } catch (error) {
    console.error('加载历史消息失败:', error)
  }
}

// 发送消息（流式）
const sendMessage = async () => {
  const content = inputMessage.value.trim()
  if (!content || isTyping.value || isProcessingAgent.value) return

  // Agent 模式使用交互式营销助手
  if (isAgentMode.value) {
    await sendAgentMessage(content)
    return
  }

  // 检查登录状态
  if (!checkLogin()) return

  // 添加用户消息
  const userMessage: Message = {
    id: Date.now().toString(),
    role: 'user',
    content,
    timestamp: Date.now()
  }
  messages.value.push(userMessage)
  inputMessage.value = ''

  await scrollToBottom()

  // 创建助手消息索引（用于流式更新）
  const assistantMsgIndex = messages.value.length
  const assistantMessage: Message = {
    id: (Date.now() + 1).toString(),
    role: 'assistant',
    content: '',
    timestamp: Date.now()
  }
  messages.value.push(assistantMessage)
  isTyping.value = true

  await scrollToBottom()

  // 使用本地变量累积内容，确保实时更新
  let accumulatedContent = ''

  try {
    // 使用流式 API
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

    if (!response.ok) {
      throw new Error(`请求失败: ${response.status}`)
    }

    const reader = response.body?.getReader()
    const decoder = new TextDecoder()

    if (!reader) {
      throw new Error('无法读取响应流')
    }

    let buffer = ''
    let currentEventType = ''
    let hasReceivedContent = false

    while (true) {
      const { done, value } = await reader.read()
      if (done) break

      buffer += decoder.decode(value, { stream: true })
      const lines = buffer.split('\n')
      buffer = lines.pop() || ''

      for (const line of lines) {
        const trimmedLine = line.trim()

        // 解析 event 类型
        if (trimmedLine.startsWith('event:')) {
          currentEventType = trimmedLine.slice(6).trim()
          continue
        }

        // 解析 data 内容
        if (trimmedLine.startsWith('data:')) {
          const data = trimmedLine.slice(5).trim()
          if (data === '[DONE]' || data === '') continue

          try {
            const parsed = JSON.parse(data)

            // 根据 event 类型处理
            if (currentEventType === 'message' || currentEventType === '') {
              // 处理不同类型的消息
              const messageType = parsed.type || 'content'

              if (messageType === 'thinking' && parsed.thinkingSteps) {
                // 处理思考步骤
                const steps = parsed.thinkingSteps
                if (steps && steps.length > 0) {
                  // 更新消息的思考步骤
                  const currentSteps = messages.value[assistantMsgIndex].thinkingSteps || []
                  const step = steps[0]

                  // 更新或添加步骤
                  if (parsed.currentStepIndex !== undefined) {
                    currentSteps[parsed.currentStepIndex] = step
                  } else {
                    currentSteps.push(step)
                  }

                  messages.value[assistantMsgIndex] = {
                    ...messages.value[assistantMsgIndex],
                    thinkingSteps: [...currentSteps]
                  }
                }
                await scrollToBottom()
              } else if (messageType === 'thinking_completed') {
                // 思考完成，标记所有步骤为已完成
                const currentSteps = messages.value[assistantMsgIndex].thinkingSteps || []
                currentSteps.forEach((step: any) => {
                  if (step.status === 'active') {
                    step.status = 'completed'
                  }
                })
                messages.value[assistantMsgIndex] = {
                  ...messages.value[assistantMsgIndex],
                  thinkingSteps: [...currentSteps]
                }
                await scrollToBottom()
              } else if (messageType === 'tool' && parsed.toolCalls) {
                // 处理工具调用
                const currentToolCalls = messages.value[assistantMsgIndex].toolCalls || []
                currentToolCalls.push(...parsed.toolCalls)
                messages.value[assistantMsgIndex] = {
                  ...messages.value[assistantMsgIndex],
                  toolCalls: [...currentToolCalls]
                }
                await scrollToBottom()
              } else if (parsed.content) {
                // 处理内容消息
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
              // 处理结束消息
              if (parsed.conversationId) {
                conversationId.value = parsed.conversationId
              }
            } else if (currentEventType === 'error') {
              // 处理错误消息
              if (!hasReceivedContent) {
                hasReceivedContent = true
                isTyping.value = false
              }
              if (parsed.error) {
                accumulatedContent += '\n\n[错误: ' + parsed.error + ']'
              } else {
                accumulatedContent += '\n\n[出现错误，请重试]'
              }
              messages.value[assistantMsgIndex] = {
                ...messages.value[assistantMsgIndex],
                content: accumulatedContent
              }
            }

            // 重置 event 类型
            currentEventType = ''
          } catch (e) {
            console.warn('解析 SSE 数据失败:', e, trimmedLine)
          }
        }
      }
    }
  } catch (error: any) {
    console.error('发送消息失败:', error)
    // 确保在错误时也隐藏 typing 动画
    isTyping.value = false
    messages.value[assistantMsgIndex] = {
      ...messages.value[assistantMsgIndex],
      content: '抱歉，发生了错误：' + (error.message || '未知错误')
    }
  } finally {
    // 确保无论如何都隐藏 typing 动画
    isTyping.value = false
    await scrollToBottom()
  }
}

// Agent 模式：发送交互式营销助手消息
const sendAgentMessage = async (content: string) => {
  if (!checkLogin()) return

  isProcessingAgent.value = true

  // 添加用户消息
  const userMessage: Message = {
    id: Date.now().toString(),
    role: 'user',
    content,
    timestamp: Date.now()
  }
  messages.value.push(userMessage)
  inputMessage.value = ''

  await scrollToBottom()

  // 创建助手消息索引
  const assistantMsgIndex = messages.value.length
  const assistantMessage: Message = {
    id: (Date.now() + 1).toString(),
    role: 'assistant',
    content: '',
    timestamp: Date.now()
  }
  messages.value.push(assistantMessage)
  isTyping.value = true

  await scrollToBottom()

  try {
    const response = await interactiveMarketingApi.chat({
      sessionId: agentSessionId.value || undefined,
      message: content
    }) as any

    isTyping.value = false

    if (response.code === 200 && response.data) {
      const { sessionId, reply, needMoreInfo, isCompleted, extractedInfo } = response.data

      // 保存会话ID
      if (sessionId) {
        agentSessionId.value = sessionId
      }

      // 更新回复内容
      messages.value[assistantMsgIndex] = {
        ...messages.value[assistantMsgIndex],
        content: reply || ''
      }

      // 如果需要更多信息，添加提示
      if (needMoreInfo && extractedInfo) {
        messages.value[assistantMsgIndex] = {
          ...messages.value[assistantMsgIndex],
          content: reply + '\n\n*请补充以上信息以便我更好地为您服务*'
        }
      }

      // 如果已完成，开始轮询结果
      if (isCompleted) {
        await pollAgentResult(sessionId, assistantMsgIndex)
      }
    } else {
      messages.value[assistantMsgIndex] = {
        ...messages.value[assistantMsgIndex],
        content: '抱歉，发生了错误：' + (response.message || '未知错误')
      }
    }
  } catch (error: any) {
    console.error('Agent 消息发送失败:', error)
    isTyping.value = false
    messages.value[assistantMsgIndex] = {
      ...messages.value[assistantMsgIndex],
      content: '抱歉，发生了错误：' + (error.message || '未知错误')
    }
  } finally {
    isProcessingAgent.value = false
    await scrollToBottom()
  }
}

// 轮询 Agent 结果
const pollAgentResult = async (sessionId: string, msgIndex: number) => {
  const maxAttempts = 30 // 最多轮询30次（约30秒）
  let attempts = 0

  const poll = async () => {
    try {
      const response = await interactiveMarketingApi.getResult(sessionId) as any

      if (response.code === 200 && response.data) {
        const { status, marketingStrategy, marketingContent, marketAnalysis, score, feedback } = response.data

        if (status === 'completed') {
          // 显示完整结果
          let resultText = '## 营销策略生成完成！\n\n'

          if (marketAnalysis) {
            resultText += '### 市场分析\n' + marketAnalysis + '\n\n'
          }

          if (marketingStrategy) {
            resultText += '### 营销策略\n' + marketingStrategy + '\n\n'
          }

          if (marketingContent) {
            resultText += '### 营销内容\n' + marketingContent + '\n\n'
          }

          if (score) {
            resultText += `### 评分: ${score}/100\n`
          }

          if (feedback) {
            resultText += '\n### 评估意见\n' + feedback
          }

          messages.value[msgIndex] = {
            ...messages.value[msgIndex],
            content: resultText
          }
          await scrollToBottom()
          return
        } else if (status === 'failed') {
          messages.value[msgIndex] = {
            ...messages.value[msgIndex],
            content: '抱歉，营销策略生成失败：' + (response.data.error || '未知错误')
          }
          await scrollToBottom()
          return
        }

        // 继续轮询
        attempts++
        if (attempts < maxAttempts) {
          setTimeout(poll, 2000) // 每2秒轮询一次
        } else {
          messages.value[msgIndex] = {
            ...messages.value[msgIndex],
            content: messages.value[msgIndex].content + '\n\n*处理时间较长，请稍后手动刷新查看结果*'
          }
        }
      }
    } catch (error) {
      console.error('轮询结果失败:', error)
    }
  }

  setTimeout(poll, 2000) // 开始轮询
}

const handleQuickPrompt = (prompt: string) => {
  inputMessage.value = prompt
  sendMessage()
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
  if (!isAgentMode.value) {
    // 清空当前消息
    messages.value = []
    conversationId.value = ''
    // 重新加载 bot 信息和历史
    await loadBotInfo()
    await loadHistory()
  }
})

onUnmounted(() => {
  // 清理工作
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

.grid-pattern {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.02) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.02) 1px, transparent 1px);
  background-size: 50px 50px;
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

.message-item {
  animation: slideIn 0.3s ease;
}

@keyframes slideIn {
  from {
    opacity: 0;
    transform: translateY(10px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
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

.typing-dots span:nth-child(2) {
  animation-delay: 0.2s;
}

.typing-dots span:nth-child(3) {
  animation-delay: 0.4s;
}

@keyframes bounce {
  0%, 60%, 100% {
    transform: translateY(0);
  }
  30% {
    transform: translateY(-8px);
  }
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

  .orb-1 {
    width: 250px;
    height: 250px;
  }

  .orb-2 {
    width: 200px;
    height: 200px;
  }
}
</style>
