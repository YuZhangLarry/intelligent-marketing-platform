<template>
  <aside class="sidebar">
    <div class="logo">
      <div class="logo-icon">AI</div>
      <span class="logo-text">Market</span>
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
    </div>
  </aside>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { sidebarNavItems, getActiveNavId, type NavItem } from '@/shared/config/sidebar'

export interface MemberInfo {
  points: number | string
  badge: string
}

interface Props {
  memberInfo?: MemberInfo
}

const props = withDefaults(defineProps<Props>(), {
  memberInfo: () => ({
    points: 0,
    badge: '会员'
  })
})

const emit = defineEmits<{
  'recharge': []
}>()

const router = useRouter()
const route = useRoute()

// 使用统一的导航配置
const navItems = sidebarNavItems

// 根据当前路由设置激活状态
const activeNav = ref(getActiveNavId(route.path))

// 监听路由变化更新激活状态
watch(() => route.path, (newPath) => {
  activeNav.value = getActiveNavId(newPath)
})

const handleNavClick = (item: NavItem) => {
  activeNav.value = item.id
  router.push(item.path)
}

const handleRechargeClick = () => {
  emit('recharge')
}

onMounted(() => {
  activeNav.value = getActiveNavId(route.path)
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

.nav-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
}

.nav-item.active {
  background: rgba(59, 130, 246, 0.2);
  color: #3B82F6;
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
