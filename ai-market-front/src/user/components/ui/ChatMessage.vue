<template>
  <div class="chat-message" :class="message.role">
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
      <!-- 图片渲染 -->
      <div v-if="message.images && message.images.length > 0" class="message-images">
        <ChatImage
          v-for="(img, index) in message.images"
          :key="index"
          :image="img"
          :show-info="true"
          @regenerate="handleRegenerateImage(index)"
          @download="handleDownloadImage"
        />
      </div>

      <!-- 文本内容 -->
      <div v-if="message.content" class="message-bubble" v-html="renderedContent"></div>
      <div class="message-time">{{ formattedTime }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import ChatImage from './ChatImage.vue'
import type { ImageData } from './ChatImage.vue'

export interface Message {
  id: string
  role: 'user' | 'assistant'
  content: string
  timestamp: number
  images?: ImageData[]
}

const props = defineProps<{
  message: Message
}>()

const emit = defineEmits<{
  regenerateImage: [index: number]
  downloadImage: [data: ImageData]
}>()

const renderedContent = computed(() => {
  return props.message.content
    .replace(/\*\*(.*?)\*\*/g, '<strong>$1</strong>')
    .replace(/\*(.*?)\*/g, '<em>$1</em>')
    .replace(/• /g, '<span class="bullet">•</span> ')
    .replace(/\n/g, '<br>')
})

const formattedTime = computed(() => {
  const date = new Date(props.message.timestamp)
  const hours = date.getHours().toString().padStart(2, '0')
  const minutes = date.getMinutes().toString().padStart(2, '0')
  return `${hours}:${minutes}`
})

const handleRegenerateImage = (index: number) => {
  emit('regenerateImage', index)
}

const handleDownloadImage = (data: ImageData) => {
  emit('downloadImage', data)
}
</script>

<script lang="ts">
export default {
  name: 'ChatMessage'
}
</script>

<style scoped>
.chat-message {
  display: flex;
  gap: 12px;
  max-width: 85%;
  animation: messageIn 0.3s ease;
}

.chat-message.user {
  margin-left: auto;
  flex-direction: row-reverse;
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

.message-avatar {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.chat-message.assistant .message-avatar {
  background: linear-gradient(135deg, #3B82F6 0%, #8B5CF6 100%);
}

.chat-message.assistant .message-avatar svg {
  color: #fff;
}

.chat-message.user .message-avatar {
  background: rgba(255, 255, 255, 0.1);
}

.chat-message.user .message-avatar svg {
  color: #999;
}

.message-content {
  flex: 1;
}

.message-bubble {
  padding: 14px 18px;
  border-radius: 16px;
  font-size: 15px;
  line-height: 1.6;
  word-break: break-word;
}

.message-images {
  margin-bottom: 8px;
}

.chat-message.assistant .message-bubble {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.08);
  color: #e5e5e5;
}

.chat-message.user .message-bubble {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
}

.message-bubble .bullet {
  color: #3B82F6;
}

.chat-message.user .message-bubble .bullet {
  color: rgba(255, 255, 255, 0.7);
}

.message-time {
  font-size: 11px;
  color: #666;
  margin-top: 6px;
  padding: 0 4px;
}

.chat-message.user .message-time {
  text-align: right;
}
</style>
