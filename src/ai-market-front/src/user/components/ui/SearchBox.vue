<template>
  <div class="search-box" :class="{ focused: isFocused }">
    <div class="search-icon">
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="11" cy="11" r="8"/>
        <path d="m21 21-4.35-4.35"/>
      </svg>
    </div>
    <input
      :value="modelValue"
      type="text"
      :placeholder="placeholder"
      @input="handleInput"
      @focus="isFocused = true"
      @blur="isFocused = false"
      @keyup.enter="handleEnter"
    >
    <div v-if="showQuickAction" class="quick-add" :title="quickActionTitle" @click="handleQuickAction">
      <slot name="quick-action">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
      </slot>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'

interface Props {
  modelValue?: string
  placeholder?: string
  showQuickAction?: boolean
  quickActionTitle?: string
}

const props = withDefaults(defineProps<Props>(), {
  placeholder: 'Search...',
  showQuickAction: true,
  quickActionTitle: 'Quick Action'
})

const emit = defineEmits<{
  'update:modelValue': [value: string]
  'search': [value: string]
  'quick-action': []
  'enter': [value: string]
}>()

const isFocused = ref(false)

const handleInput = (event: Event) => {
  const target = event.target as HTMLInputElement
  emit('update:modelValue', target.value)
  emit('search', target.value)
}

const handleQuickAction = () => {
  emit('quick-action')
}

const handleEnter = (event: Event) => {
  const target = event.target as HTMLInputElement
  emit('enter', target.value)
}
</script>

<style scoped>
.search-box {
  position: relative;
  display: flex;
  align-items: center;
  background: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 16px 24px;
  transition: all 0.3s;
}

.search-box.focused {
  border-color: #3B82F6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.search-icon {
  color: #666;
  margin-right: 12px;
  flex-shrink: 0;
}

.search-box input {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 16px;
}

.search-box input::placeholder {
  color: #666;
}

.quick-add {
  color: #666;
  cursor: pointer;
  transition: color 0.3s;
  flex-shrink: 0;
}

.quick-add:hover {
  color: #3B82F6;
}

.search-box :deep(svg) {
  display: block;
}
</style>
