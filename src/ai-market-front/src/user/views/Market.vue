<template>
  <div class="market-container">
    <AppSidebar
      :member-info="memberInfo"
      :key="`sidebar-${userStore.userPoints}`"
      @recharge="router.push('/points')"
    />

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 顶部标题区 -->
      <header class="header">
        <UserDropdown />
      </header>

      <!-- 核心内容区 - 居中 -->
      <div class="hero-section">
        <h1 class="hero-title">
          开启你的 <span class="current-mode">AI对话</span> 即刻造梦！
        </h1>

        <!-- 搜索框 -->
        <div class="search-box">
          <div class="search-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="11" cy="11" r="8"/>
              <path d="m21 21-4.35-4.35"/>
            </svg>
          </div>
          <input
            v-model="searchQuery"
            type="text"
            placeholder="说说今天想做点什么"
          >
          <div class="quick-add" title="快速操作">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="12" y1="5" x2="12" y2="19"/>
              <line x1="5" y1="12" x2="19" y2="12"/>
            </svg>
          </div>
        </div>

        <!-- 加载状态 -->
        <div v-if="isLoadingBots" class="loading-state">
          <div class="loading-spinner"></div>
          <p>加载AI助手列表...</p>
        </div>

        <!-- 按分类展示Bot -->
        <div v-else class="categories-section">
          <!-- 对话模式分类 -->
          <div v-if="dialogueBots.length > 0" class="category-section">
            <div class="category-header">
              <div class="category-icon dialogue-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                </svg>
              </div>
              <h2 class="category-title">对话模式</h2>
              <span class="category-desc">询问策略、咨询建议，快速获取专业意见</span>
            </div>
            <div class="cards-grid">
              <div
                v-for="bot in dialogueBots"
                :key="bot.botId"
                class="tool-card"
                @click="handleCardClick(bot)"
              >
                <div class="card-icon" :style="{ background: bot.iconBg || '#3B82F6' }">
                  <component :is="getIconForBot(bot.functionType)" />
                </div>
                <div class="card-content">
                  <h3 class="card-title">{{ bot.name }}</h3>
                  <p class="card-subtitle">{{ bot.description }}</p>
                </div>
                <svg class="card-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="9 18 15 12 9 6"/>
                </svg>
              </div>
            </div>
          </div>

          <!-- Agent模式分类 -->
          <div v-if="agentBots.length > 0" class="category-section">
            <div class="category-header">
              <div class="category-icon agent-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
                </svg>
              </div>
              <h2 class="category-title">Agent模式</h2>
              <span class="category-desc">生成PRD、长期计划，输出详细方案</span>
            </div>
            <div class="cards-grid">
              <div
                v-for="bot in agentBots"
                :key="bot.botId"
                class="tool-card"
                @click="handleCardClick(bot)"
              >
                <div class="card-icon" :style="{ background: bot.iconBg || '#8B5CF6' }">
                  <component :is="getIconForBot(bot.functionType)" />
                </div>
                <div class="card-content">
                  <h3 class="card-title">{{ bot.name }}</h3>
                  <p class="card-subtitle">{{ bot.description }}</p>
                </div>
                <svg class="card-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="9 18 15 12 9 6"/>
                </svg>
              </div>
            </div>
          </div>

          <!-- 创作模式分类 -->
          <div v-if="creationBots.length > 0" class="category-section">
            <div class="category-header">
              <div class="category-icon creation-icon">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 19l7-7 3 3-7 7-3-3z"/>
                  <path d="M18 13l-1.5-7.5L2 2l3.5 14.5L13 18l5-5z"/>
                  <path d="M2 2l7.586 7.586"/>
                  <circle cx="11" cy="11" r="2"/>
                </svg>
              </div>
              <h2 class="category-title">创作模式</h2>
              <span class="category-desc">一键生成，高效创作</span>
            </div>
            <div class="cards-grid">
              <div
                v-for="bot in creationBots"
                :key="bot.botId"
                class="tool-card"
                @click="handleCardClick(bot)"
              >
                <div class="card-icon" :style="{ background: bot.iconBg || '#10B981' }">
                  <component :is="getIconForBot(bot.functionType)" />
                </div>
                <div class="card-content">
                  <h3 class="card-title">{{ bot.name }}</h3>
                  <p class="card-subtitle">{{ bot.description }}</p>
                </div>
                <svg class="card-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="9 18 15 12 9 6"/>
                </svg>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, h, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { UserDropdown, AppSidebar } from '@/components'
import { botApi } from '@/shared/api'
import { useUserStore } from '@/stores'

const router = useRouter()
const userStore = useUserStore()

// ==================== 图标定义 ====================
const StrategyIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z' }),
  h('path', { d: 'M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z' })
])

const ConsultantIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z' })
])

const MarketingAgentIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z' })
])

const AutoGenerateIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M12 2v4M12 18v4M4.93 4.93l2.83 2.83M16.24 16.24l2.83 2.83M2 12h4M18 12h4M4.93 19.07l2.83-2.83M16.24 7.76l2.83-2.83' }),
  h('circle', { cx: '12', cy: '12', r: '4' })
])

const PosterIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: '2', y: '3', width: '20', height: '14', rx: '2' }),
  h('line', { x1: '8', y1: '21', x2: '16', y2: '21' }),
  h('line', { x1: '12', y1: '17', x2: '12', y2: '21' })
])

const OptimizeIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('polyline', { points: '22 12 18 12 15 21 9 3 6 12 2 12' })
])

const VideoIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('polygon', { points: '23 7 16 12 23 17 23 7' }),
  h('rect', { x: '1', y: '5', width: '15', height: '14', rx: '2', ry: '2' })
])

const DefaultIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('circle', { cx: '12', cy: '12', r: '10' }),
  h('path', { d: 'M12 16v-4M12 8h.01' })
])

// 图标映射
const iconMap: Record<string, any> = {
  'STRATEGY_ANALYSIS': StrategyIcon,
  'CONSULTANT': ConsultantIcon,
  'MARKETING_ASSISTANT': MarketingAgentIcon,
  'MATERIAL_OPTIMIZE': AutoGenerateIcon,
  'POSTER_GEN': PosterIcon,
  'PRODUCT_OPTIMIZE': OptimizeIcon,
  'VIDEO_GEN': VideoIcon
}

const getIconForBot = (functionType?: string) => {
  return iconMap[functionType || ''] || DefaultIcon
}

// ==================== 状态管理 ====================
const isLoadingBots = ref(true)
const botList = ref<any[]>([])
const searchQuery = ref('')

// ==================== 计算属性 ====================
const memberInfo = computed(() => ({
  points: userStore.userPoints,
  badge: '会员'
}))

// 按模式分类的bot列表
const dialogueBots = computed(() => {
  return filterBySearch(botList.value.filter(bot => bot.modeType === 'DIALOGUE'))
})

const agentBots = computed(() => {
  return filterBySearch(botList.value.filter(bot => bot.modeType === 'AGENT'))
})

const creationBots = computed(() => {
  return filterBySearch(botList.value.filter(bot => bot.modeType === 'CREATION'))
})

const filterBySearch = (bots: any[]) => {
  if (!searchQuery.value) return bots
  const query = searchQuery.value.toLowerCase()
  return bots.filter(bot =>
    bot.name.toLowerCase().includes(query) ||
    bot.description.toLowerCase().includes(query)
  )
}

// ==================== 方法 ====================
// 加载Bot列表
const loadBots = async () => {
  try {
    const response = await botApi.getList() as any
    if (response.code === 200 && response.data) {
      botList.value = response.data
    }
  } catch (error) {
    console.error('加载机器人列表失败:', error)
  } finally {
    isLoadingBots.value = false
  }
}

// 点击卡片 - 根据模式类型跳转到不同页面
const handleCardClick = (bot: any) => {
  // Agent模式跳转到Agent聊天页面
  if (bot.modeType === 'AGENT') {
    router.push({
      path: '/agent-chat',
      query: { agent: bot.functionType }
    })
    return
  }

  // 其他模式跳转到普通Chat页面
  const query: any = {
    botId: bot.botId,
    mode: bot.modeType?.toLowerCase()
  }

  // 如果搜索框有内容，传递过去
  if (searchQuery.value.trim()) {
    query.message = searchQuery.value.trim()
  }

  router.push({
    path: '/chat',
    query
  })
}

// ==================== 生命周期 ====================
onMounted(async () => {
  await loadBots()
  await userStore.getPointsInfo()
})
</script>

<style scoped>
.market-container {
  display: flex;
  height: 100vh;
  background: transparent;
  color: #fff;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

/* 主内容区 */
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

/* Hero区域 - 居中布局 */
.hero-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 40px 60px;
}

.hero-title {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 48px;
  color: #fff;
  text-align: center;
}

.current-mode {
  color: #3B82F6;
}

/* 搜索框 */
.search-box {
  position: relative;
  max-width: 600px;
  width: 100%;
  margin: 0 auto 48px;
  display: flex;
  align-items: center;
  background: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 16px 24px;
  transition: all 0.3s;
}

.search-box:focus-within {
  border-color: #3B82F6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.search-icon {
  color: #666;
  margin-right: 12px;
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
}

.quick-add:hover {
  color: #3B82F6;
}

/* 加载状态 */
.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
  padding: 60px 20px;
  color: #999;
}

.loading-spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #3B82F6;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 分类区域 */
.categories-section {
  width: 100%;
  max-width: 1200px;
  display: flex;
  flex-direction: column;
  gap: 48px;
}

.category-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.category-header {
  display: flex;
  align-items: center;
  gap: 12px;
}

.category-icon {
  width: 40px;
  height: 40px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.dialogue-icon {
  background: linear-gradient(135deg, #3B82F6, #2563EB);
}

.agent-icon {
  background: linear-gradient(135deg, #8B5CF6, #7C3AED);
}

.creation-icon {
  background: linear-gradient(135deg, #10B981, #059669);
}

.category-title {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
}

.category-desc {
  font-size: 14px;
  color: #999;
  margin-left: 8px;
}

/* 卡片网格 */
.cards-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 20px;
}

.tool-card {
  position: relative;
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.3s;
}

.tool-card:hover {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 255, 255, 0.15);
  transform: translateY(-2px);
  box-shadow: 0 10px 30px rgba(0, 0, 0, 0.3);
}

.card-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.card-icon :deep(svg) {
  color: #fff;
}

.card-content {
  flex: 1;
}

.card-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 4px;
}

.card-subtitle {
  font-size: 13px;
  color: #999;
}

.card-arrow {
  color: #666;
  transition: all 0.3s;
}

.tool-card:hover .card-arrow {
  color: #3B82F6;
  transform: translateX(4px);
}

/* 滚动条样式 */
.main-content::-webkit-scrollbar {
  width: 6px;
}

.main-content::-webkit-scrollbar-track {
  background: transparent;
}

.main-content::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 3px;
}

.main-content::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.25);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .hero-section {
    padding: 20px;
  }

  .hero-title {
    font-size: 24px;
  }

  .cards-grid {
    grid-template-columns: 1fr;
  }
}
</style>
