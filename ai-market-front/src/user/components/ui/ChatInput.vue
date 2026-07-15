<template>
  <div class="chat-input-container">
    <div class="input-wrapper" :class="{ focused: isFocused }">
      <!-- 输入框 -->
      <textarea
        ref="textareaRef"
        v-model="inputValue"
        class="chat-textarea"
        :placeholder="placeholder"
        rows="1"
        @keydown.enter.exact.prevent="handleSend"
        @input="handleInput"
        @focus="isFocused = true"
        @blur="isFocused = false"
      ></textarea>

      <!-- 发送按钮 -->
      <button
        :class="['send-btn', { active: canSend }]"
        :disabled="!canSend"
        @click="handleSend"
      >
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="22" y1="2" x2="11" y2="13"/>
          <polygon points="22 2 15 22 11 13 2 9 22 2"/>
        </svg>
      </button>
    </div>

    <!-- 底部提示 -->
    <div class="input-hint">
      <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="12" cy="12" r="10"/>
        <line x1="12" y1="16" x2="12" y2="12"/>
        <line x1="12" y1="8" x2="12.01" y2="8"/>
      </svg>
      {{ hint }}
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, nextTick } from 'vue'

const props = defineProps<{
  modelValue: string
  placeholder?: string
  hint?: string
  disabled?: boolean
}>()

const emit = defineEmits<{
  'update:modelValue': [value: string]
  'send': []
}>()

const textareaRef = ref<HTMLTextAreaElement>()
const isFocused = ref(false)

const inputValue = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

const canSend = computed(() => {
  return inputValue.value.trim().length > 0 && !props.disabled
})

// 确保 modelValue 清空时 textarea 同步清空
watch(() => props.modelValue, (newVal) => {
  if (!newVal && textareaRef.value) {
    textareaRef.value.value = ''
    nextTick(() => adjustHeight())
  }
})

const handleInput = () => {
  adjustHeight()
}

const handleSend = () => {
  if (!canSend.value) return
  emit('send')
}

const adjustHeight = () => {
  const textarea = textareaRef.value
  if (!textarea) return
  textarea.style.height = 'auto'
  textarea.style.height = Math.min(textarea.scrollHeight, 120) + 'px'
}

const focus = () => {
  textareaRef.value?.focus()
}

defineExpose({
  focus
})
</script>

<script lang="ts">
export default {
  name: 'ChatInput'
}
</script>

<style scoped>
.chat-input-container {
  width: 100%;
}

.input-wrapper {
  display: flex;
  align-items: flex-end;
  gap: 14px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.12);
  border-radius: 22px;
  padding: 14px 18px;
  transition: all 0.3s;
  box-shadow: 0 4px 20px rgba(0, 0, 0, 0.2);
}

.input-wrapper.focused {
  border-color: rgba(59, 130, 246, 0.5);
  background: rgba(255, 255, 255, 0.06);
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.15), 0 4px 20px rgba(0, 0, 0, 0.2);
}

.chat-textarea {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 16px;
  line-height: 1.6;
  resize: none;
  max-height: 140px;
  font-family: inherit;
  padding: 2px 0;
}

.chat-textarea::placeholder {
  color: #777;
}

.send-btn {
  width: 46px;
  height: 46px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.06);
  border: none;
  border-radius: 14px;
  color: #666;
  cursor: not-allowed;
  transition: all 0.3s;
  flex-shrink: 0;
}

.send-btn.active {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
  cursor: pointer;
  box-shadow: 0 4px 15px rgba(59, 130, 246, 0.3);
}

.send-btn.active:hover {
  transform: scale(1.08);
  box-shadow: 0 6px 20px rgba(59, 130, 246, 0.5);
}

.send-btn.active:active {
  transform: scale(1);
}

.input-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 12px;
  color: #777;
  margin-top: 14px;
}
</style>
