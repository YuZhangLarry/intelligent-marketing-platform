<template>
  <aside class="sidebar">
    <div class="logo">
      <div class="logo-icon">AI</div>
      <span class="logo-text">{{ logoText }}</span>
    </div>

    <nav class="nav-menu">
      <div
        v-for="item in navItems"
        :key="item.id"
        :class="['nav-item', { active: activeNav === item.id }]"
        @click="handleNavClick(item)"
      >
        <component :is="item.icon" class="nav-icon" />
        <span>{{ item.label }}</span>
      </div>
    </nav>

    <div class="sidebar-footer">
      <div class="member-card" @click="handleRechargeClick">
        <div class="member-points">
          <span class="points-value">{{ memberInfo.points }}</span>
          <span class="points-label">积分</span>
        </div>
        <div class="member-badge">{{ memberInfo.badge }}</div>
        <div class="recharge-hint">
          <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="12 5 12 19"/>
            <polyline points="5 12 19 12"/>
          </svg>
          充值
        </div>
      </div>
      <div class="sidebar-actions">
        <div class="action-btn" :title="actions.api.title" @click="actions.api.onClick">
          <component :is="actions.api.icon" />
        </div>
        <div class="action-btn" :title="actions.settings.title" @click="actions.settings.onClick">
          <component :is="actions.settings.icon" />
        </div>
      </div>
    </div>
  </aside>
</template>

<script setup lang="ts">
import { h, ref, watch } from 'vue'

export interface NavItem {
  id: string
  label: string
  icon: any
  disabled?: boolean
}

export interface MemberInfo {
  points: number | string
  badge: string
}

export interface ActionConfig {
  title: string
  icon: any
  onClick: () => void
}

interface Props {
  navItems?: NavItem[]
  memberInfo?: MemberInfo
  actions?: {
    api: ActionConfig
    settings: ActionConfig
  }
  logoText?: string
  modelValue?: string
}

const props = withDefaults(defineProps<Props>(), {
  logoText: 'Market',
  memberInfo: () => ({
    points: 80,
    badge: '1元会员'
  }),
  actions: () => ({
    api: {
      title: 'API',
      icon: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
        h('path', { d: 'M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5' })
      ]),
      onClick: () => {}
    },
    settings: {
      title: 'Settings',
      icon: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
        h('line', { x1: 3, y1: 12, x2: 21, y2: 12 }),
        h('line', { x1: 3, y1: 6, x2: 21, y2: 6 }),
        h('line', { x1: 3, y1: 18, x2: 21, y2: 18 })
      ]),
      onClick: () => {}
    }
  })
})

const emit = defineEmits<{
  'update:modelValue': [value: string]
  'nav-click': [item: NavItem]
  'recharge': []
}>()

const activeNav = ref(props.modelValue || props.navItems?.[0]?.id || '')

const handleNavClick = (item: NavItem) => {
  if (item.disabled) return
  activeNav.value = item.id
  emit('update:modelValue', item.id)
  emit('nav-click', item)
}

const handleRechargeClick = () => {
  emit('recharge')
}

watch(() => props.modelValue, (newValue) => {
  if (newValue !== undefined) {
    activeNav.value = newValue
  }
})
</script>

<style scoped>
.sidebar {
  width: 100px;
  background: #111;
  border-right: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  flex-direction: column;
  padding: 20px 0;
  flex-shrink: 0;
  height: 100%;
}

.logo {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 40px;
  padding: 0 10px;
}

.logo-icon {
  width: 50px;
  height: 50px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: bold;
  font-size: 20px;
  margin-bottom: 8px;
}

.logo-text {
  font-size: 14px;
  color: #999;
}

.nav-menu {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 0 12px;
}

.nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 12px 8px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  color: #999;
}

.nav-item:hover:not(.disabled) {
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
}

.nav-item.active {
  background: rgba(59, 130, 246, 0.2);
  color: #3B82F6;
}

.nav-item.disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.nav-icon {
  margin-bottom: 6px;
}

.nav-item span {
  font-size: 12px;
}

.sidebar-footer {
  padding: 0 12px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
  padding-top: 16px;
}

.member-card {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
  overflow: hidden;
}

.member-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
}

.recharge-hint {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 4px;
  margin-top: 8px;
  font-size: 11px;
  color: rgba(255, 255, 255, 0.8);
  background: rgba(255, 255, 255, 0.15);
  padding: 4px 8px;
  border-radius: 6px;
}

.member-points {
  display: flex;
  flex-direction: column;
  align-items: center;
  margin-bottom: 8px;
}

.points-value {
  font-size: 24px;
  font-weight: bold;
  color: #fff;
}

.points-label {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.8);
}

.member-badge {
  text-align: center;
  font-size: 12px;
  color: #fff;
  background: rgba(255, 255, 255, 0.2);
  padding: 4px 8px;
  border-radius: 6px;
}

.sidebar-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
  color: #999;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

@media (max-width: 768px) {
  .sidebar {
    width: 70px;
  }

  .logo-icon {
    width: 40px;
    height: 40px;
    font-size: 16px;
  }

  .logo-text {
    font-size: 12px;
  }

  .points-value {
    font-size: 20px;
  }
}
</style>
