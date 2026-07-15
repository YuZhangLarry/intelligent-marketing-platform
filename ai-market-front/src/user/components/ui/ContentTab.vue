<template>
  <div
    :class="['tab-item', { active: active, search: isSearch, disabled: disabled }]"
    @click="handleClick"
  >
    <template v-if="isSearch">
      <svg class="tab-search-icon" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <circle cx="11" cy="11" r="8"/>
        <path d="m21 21-4.35-4.35"/>
      </svg>
      <input
        :value="searchValue"
        type="text"
        :placeholder="searchPlaceholder"
        @input="handleSearchInput"
        @click.stop
      >
    </template>
    <template v-else>
      <component v-if="icon" :is="icon" class="tab-icon" />
      <span class="tab-label">{{ label }}</span>
      <span v-if="count !== undefined" class="tab-count">{{ count }}</span>
    </template>
  </div>
</template>

<script setup lang="ts">
interface Props {
  label: string
  active?: boolean
  disabled?: boolean
  isSearch?: boolean
  icon?: any
  count?: number
  searchPlaceholder?: string
  searchValue?: string
  value?: string | number
}

const props = withDefaults(defineProps<Props>(), {
  isSearch: false,
  searchPlaceholder: 'Search...',
  searchValue: ''
})

const emit = defineEmits<{
  'click': []
  'update:searchValue': [value: string]
  'search': [value: string]
}>()

const handleClick = () => {
  if (!props.disabled && !props.isSearch) {
    emit('click')
  }
}

const handleSearchInput = (event: Event) => {
  const target = event.target as HTMLInputElement
  emit('update:searchValue', target.value)
  emit('search', target.value)
}
</script>

<style scoped>
.tab-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 10px 20px;
  color: #999;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 8px;
  font-size: 14px;
  user-select: none;
}

.tab-item:hover:not(.disabled) {
  color: #fff;
  background: rgba(255, 255, 255, 0.05);
}

.tab-item.active {
  color: #3B82F6;
}

.tab-item.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.tab-icon {
  width: 16px;
  height: 16px;
  flex-shrink: 0;
}

.tab-label {
  white-space: nowrap;
}

.tab-count {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 20px;
  height: 20px;
  padding: 0 6px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  font-size: 11px;
  color: #999;
}

.tab-item.active .tab-count {
  background: rgba(59, 130, 246, 0.2);
  color: #3B82F6;
}

.tab-item.search {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  padding: 8px 16px;
  cursor: default;
}

.tab-item.search:hover {
  background: rgba(255, 255, 255, 0.05);
}

.tab-item.search .tab-search-icon {
  color: #666;
  flex-shrink: 0;
}

.tab-item.search input {
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 14px;
  width: 80px;
  min-width: 0;
}

.tab-item.search input::placeholder {
  color: #666;
}
</style>
