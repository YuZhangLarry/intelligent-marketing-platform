<template>
  <div class="competitor-page">
    <AppSidebar
      :member-info="memberInfo"
      :key="`sidebar-${userStore.userPoints}`"
      @recharge="handleRechargeClick"
    />

    <main class="main-content">
      <header class="header">
        <UserDropdown />
      </header>

      <div class="content-wrapper">
        <!-- 开发中提示 -->
        <div class="coming-soon">
          <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
            <circle cx="12" cy="12" r="10"/>
            <path d="M12 6v6l4 2"/>
          </svg>
          <h2>功能开发中</h2>
          <p>竞品分析功能正在开发中，敬请期待...</p>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, h, computed, type Component, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { AppSidebar, UserDropdown } from '@/components'
import { useUserStore } from '@/stores'

const router = useRouter()
const userStore = useUserStore()

const CompetitorIcon: Component = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2' }),
  h('circle', { cx: '9', cy: '7', r: '4' }),
  h('path', { d: 'M23 21v-2a4 4 0 0 0-3-3.87' }),
  h('path', { d: 'M16 3.13a4 4 0 0 1 0 7.75' })
])

// 从 userStore 计算会员信息
const memberInfo = computed(() => ({
  points: userStore.userPoints,
  badge: '会员'
}))

// 跳转到充值页面
const handleRechargeClick = () => {
  router.push('/points')
}

onMounted(async () => {
  // 初始化时获取积分信息
  await userStore.getPointsInfo()
})

const showAddDialog = ref(false)
</script>

<style scoped>
.competitor-page {
  display: flex;
  height: 100vh;
  background: transparent;
  color: #fff;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
}

.header {
  display: flex;
  justify-content: flex-end;
  padding: 20px 40px;
}

.content-wrapper {
  flex: 1;
  padding: 0 40px 40px;
}

.coming-soon {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 100px 20px;
  text-align: center;
  color: #666;
}

.coming-soon svg {
  margin-bottom: 24px;
  opacity: 0.3;
}

.coming-soon h2 {
  font-size: 24px;
  margin-bottom: 12px;
  color: #999;
}

.coming-soon p {
  font-size: 14px;
}
</style>
