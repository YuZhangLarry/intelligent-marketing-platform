<template>
  <div
    :class="['payment-method', { active: modelValue === value, disabled: disabled }]"
    @click="handleClick"
  >
    <div class="payment-icon-wrapper" :style="{ background: iconBg }">
      <component :is="icon" class="payment-icon" />
    </div>
    <div class="payment-content">
      <span class="payment-label">{{ label }}</span>
      <span v-if="description" class="payment-desc">{{ description }}</span>
    </div>
    <div class="payment-check">
      <div :class="['radio-circle', { active: modelValue === value }]">
        <div v-if="modelValue === value" class="radio-dot"></div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
interface Props {
  value: string
  modelValue: string
  label: string
  icon: any
  description?: string
  disabled?: boolean
  iconBg?: string
}

defineProps<Props>()

const emit = defineEmits<{
  'update:modelValue': [value: string]
}>()

const handleClick = () => {
  emit('update:modelValue', value)
}
</script>

<style scoped>
.payment-method {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 14px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1.5px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.payment-method:hover:not(.disabled) {
  border-color: rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.05);
}

.payment-method.active {
  border-color: #3B82F6;
  background: rgba(59, 130, 246, 0.08);
}

.payment-method.disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.payment-icon-wrapper {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.payment-icon {
  color: #fff;
  width: 22px;
  height: 22px;
}

.payment-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.payment-label {
  font-size: 14px;
  color: #fff;
  font-weight: 500;
}

.payment-desc {
  font-size: 12px;
  color: #999;
}

.payment-check {
  flex-shrink: 0;
}

.radio-circle {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.2);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: all 0.3s;
}

.radio-circle.active {
  border-color: #3B82F6;
}

.radio-dot {
  width: 10px;
  height: 10px;
  background: #3B82F6;
  border-radius: 50%;
}
</style>
