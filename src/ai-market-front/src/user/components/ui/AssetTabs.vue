<template>
  <div class="asset-tabs">
    <div
      v-for="tab in tabs"
      :key="tab.id"
      :class="['asset-tabs__item', { 'asset-tabs__item--active': modelValue === tab.id }]"
      @click="$emit('update:modelValue', tab.id)"
    >
      <component :is="tab.icon" class="tab-icon" />
      <span>{{ tab.label }}</span>
      <span class="tab-count">{{ getCount(tab.id) }}</span>
    </div>
  </div>
</template>

<script setup lang="ts">
export interface AssetTab {
  id: string
  label: string
  icon: any
}

interface Props {
  tabs: AssetTab[]
  modelValue: string
  counts?: Record<string, number>
}

const props = defineProps<Props>()

defineEmits<{
  'update:modelValue': [value: string]
}>()

const getCount = (id: string) => {
  return props.counts?.[id] ?? 0
}
</script>

<style scoped>
.asset-tabs {
  display: flex;
  gap: 8px;
  padding: 0 0 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.asset-tabs__item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  color: #999;
  font-size: 14px;
}

.asset-tabs__item:hover {
  background: rgba(255, 255, 255, 0.06);
  color: #fff;
}

.asset-tabs__item--active {
  background: #3B82F6;
  border-color: #3B82F6;
  color: #fff;
}

.tab-icon {
  width: 18px;
  height: 18px;
}

.tab-count {
  font-size: 12px;
  background: rgba(255, 255, 255, 0.15);
  padding: 2px 8px;
  border-radius: 10px;
}

.asset-tabs__item--active .tab-count {
  background: rgba(255, 255, 255, 0.25);
}
</style>
