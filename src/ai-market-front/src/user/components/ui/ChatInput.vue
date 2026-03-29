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
import { ref, computed, nextTick } from 'vue'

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
  gap: 12px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 18px;
  padding: 10px 16px;
  transition: all 0.3s;
}

.input-wrapper.focused {
  border-color: rgba(59, 130, 246, 0.5);
  background: rgba(255, 255, 255, 0.05);
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.chat-textarea {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 15px;
  line-height: 1.5;
  resize: none;
  max-height: 120px;
  font-family: inherit;
}

.chat-textarea::placeholder {
  color: #666;
}

.send-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 12px;
  color: #666;
  cursor: not-allowed;
  transition: all 0.3s;
  flex-shrink: 0;
}

.send-btn.active {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
  cursor: pointer;
}

.send-btn.active:hover {
  transform: scale(1.05);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.4);
}

.input-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 11px;
  color: #666;
  margin-top: 12px;
}
</style>
