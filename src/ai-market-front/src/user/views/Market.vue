<template>
  <div class="market-container">
    <!-- 左侧导航栏 -->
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
          @click="handleNavClick(item.id)"
        >
          <component :is="item.icon" class="nav-icon" />
          <span>{{ item.label }}</span>
        </div>
      </nav>

      <div class="sidebar-footer">
        <div class="member-card" @click="router.push('/recharge')">
          <div class="member-points">
            <span class="points-value">80</span>
            <span class="points-label">积分</span>
          </div>
          <div class="member-badge">1元会员</div>
          <div class="recharge-hint">
            <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="12 5 12 19"/>
              <polyline points="5 12 19 12"/>
            </svg>
            充值
          </div>
        </div>
        <div class="sidebar-actions">
          <div class="action-btn" title="API">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/>
            </svg>
          </div>
          <div class="action-btn" title="设置">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="3" y1="12" x2="21" y2="12"/>
              <line x1="3" y1="6" x2="21" y2="6"/>
              <line x1="3" y1="18" x2="21" y2="18"/>
            </svg>
          </div>
        </div>
      </div>
    </aside>

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 顶部标题区 -->
      <header class="header">
        <UserDropdown />
      </header>

      <!-- 核心内容区 - 居中 -->
      <div class="hero-section">
        <h1 class="hero-title">
          开启你的 <span class="current-mode">{{ currentModeLabel }}</span> 即刻造梦！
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

        <!-- 筛选标签 -->
        <div class="filter-tags">
          <div
            v-for="filter in filters"
            :key="filter.id"
            :class="['filter-tag', { active: activeFilter === filter.id }]"
            @click="activeFilter = filter.id"
          >
            <span>{{ filter.label }}</span>
          </div>
        </div>

        <!-- 加载状态 -->
        <div v-if="isLoadingBots" class="loading-state">
          <div class="loading-spinner"></div>
          <p>加载机器人列表...</p>
        </div>

        <!-- 功能卡片 -->
        <div v-else class="cards-section">
          <div
            v-for="card in filteredCards"
            :key="card.botId"
            :class="['tool-card', { 'is-chat': card.modeType === 'DIALOGUE' }]"
            @click="handleCardClick(card)"
          >
            <div class="card-icon" :style="{ background: card.iconBg || '#3B82F6' }">
              <component :is="getIconForBot(card.functionType)" />
            </div>
            <div class="card-content">
              <h3 class="card-title">{{ card.name }}</h3>
              <p class="card-subtitle">{{ card.description }}</p>
            </div>
            <svg v-if="card.modeType === 'DIALOGUE'" class="card-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="9 18 15 12 9 6"/>
            </svg>
          </div>
        </div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, h, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { UserDropdown } from '@/components'
import { botApi } from '@/shared/api'

const router = useRouter()

// 图标组件
const HomeLandingIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z' })
])

const HomeIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: '3', y: '11', width: '18', height: '10', rx: '2' }),
  h('circle', { cx: '12', cy: '5', r: '2' }),
  h('path', { d: 'M12 7v4' }),
  h('line', { x1: '8', y1: '16', x2: '8', y2: '16' }),
  h('line', { x1: '16', y1: '16', x2: '16', y2: '16' })
])

const SparkleIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z' })
])

const FolderIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z' })
])

// Bot 图标定义
const StrategyIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z' }),
  h('path', { d: 'M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z' })
])

const ConsultantIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z' })
])

const AssistantIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: '3', y: '11', width: '18', height: '10', rx: '2' }),
  h('circle', { cx: '12', cy: '5', r: '2' }),
  h('path', { d: 'M12 7v4' }),
  h('line', { x1: '8', y1: '16', x2: '8', y2: '16' }),
  h('line', { x1: '16', y1: '16', x2: '16', y2: '16' })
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

// 默认图标（当没有匹配时使用）
const DefaultIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('circle', { cx: '12', cy: '12', r: '10' }),
  h('path', { d: 'M12 16v-4M12 8h.01' })
])

// 导航菜单项
const navItems = [
  { id: 'landing', label: '首页', icon: HomeLandingIcon },
  { id: 'home', label: '灵感', icon: HomeIcon },
  { id: 'generate', label: '生成', icon: SparkleIcon },
  { id: 'assets', label: '资产', icon: FolderIcon }
]

// 筛选标签
const filters = [
  { id: 'DIALOGUE', label: '对话模式' },
  { id: 'AGENT', label: 'Agent模式' },
  { id: 'CREATION', label: '创作模式' }
]

// 响应式数据
const activeNav = ref('home')
const activeFilter = ref('DIALOGUE')
const searchQuery = ref('')
const isLoadingBots = ref(true)

// Bot 列表（从数据库加载）
const botList = ref<any[]>([])

// 功能类型到图标的映射
const iconMap: Record<string, any> = {
  'STRATEGY_ANALYSIS': StrategyIcon,
  'CONSULTANT': ConsultantIcon,
  'MARKETING_ASSISTANT': AssistantIcon,
  'MATERIAL_OPTIMIZE': AutoGenerateIcon,
  'POSTER_GEN': PosterIcon,
  'PRODUCT_OPTIMIZE': OptimizeIcon,
  'VIDEO_GEN': VideoIcon
}

// 获取 bot 对应的图标
const getIconForBot = (functionType: string) => {
  return iconMap[functionType] || DefaultIcon
}

// 加载机器人列表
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

// 导航点击处理
const handleNavClick = (id: string) => {
  activeNav.value = id
  if (id === 'landing') {
    router.push('/')
  } else if (id === 'assets') {
    router.push('/assets')
  }
}

// 计算属性
const filteredCards = computed(() => {
  let result = botList.value

  // 按筛选标签过滤（modeType）
  result = result.filter(bot => bot.modeType === activeFilter.value)

  // 按搜索关键词过滤
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(bot =>
      bot.name.toLowerCase().includes(query) ||
      bot.description.toLowerCase().includes(query)
    )
  }

  return result
})

const currentModeLabel = computed(() => {
  const filter = filters.find(f => f.id === activeFilter.value)
  return filter?.label || '对话模式'
})

// 方法
const handleCardClick = (bot: any) => {
  // 对话模式卡片跳转到聊天页面
  if (bot.modeType === 'DIALOGUE') {
    // 根据功能类型确定 mode 参数
    const modeMap: Record<string, string> = {
      'STRATEGY_ANALYSIS': 'strategy',
      'CONSULTANT': 'consultant'
    }
    const mode = modeMap[bot.functionType] || 'strategy'
    router.push({ path: '/chat', query: { mode, botId: bot.botId } })
  } else {
    console.log('点击卡片:', bot.name, bot.functionType)
    // TODO: 处理其他模式的跳转
  }
}

// 组件挂载时加载数据
onMounted(() => {
  loadBots()
})
</script>

<style scoped>
.market-container {
  display: flex;
  height: 100vh;
  background: #0a0a0a;
  color: #fff;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

/* 左侧导航栏 */
.sidebar {
  width: 100px;
  background: #111;
  border-right: 1px solid rgba(255, 255, 255, 0.1);
  display: flex;
  flex-direction: column;
  padding: 20px 0;
  flex-shrink: 0;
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
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.member-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 20px rgba(102, 126, 234, 0.3);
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
  justify-content: center;
  padding: 60px 40px;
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

/* 筛选标签 */
.filter-tags {
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
  margin-bottom: 56px;
}

.filter-tag {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  color: #999;
  font-size: 14px;
}

.filter-tag:hover {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.filter-tag.active {
  background: #3B82F6;
  border-color: #3B82F6;
  color: #fff;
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

/* 功能卡片区 */
.cards-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  width: 100%;
  max-width: 900px;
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
  width: 64px;
  height: 64px;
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
  font-size: 18px;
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

.tool-card.is-chat:hover .card-arrow {
  color: #3B82F6;
  transform: translateX(4px);
}

/* 滚动条样式 */
.main-content::-webkit-scrollbar {
  width: 8px;
}

.main-content::-webkit-scrollbar-track {
  background: #0a0a0a;
}

.main-content::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 4px;
}

.main-content::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 响应式设计 */
@media (max-width: 768px) {
  .sidebar {
    width: 70px;
  }

  .hero-section {
    padding: 24px;
  }

  .hero-title {
    font-size: 24px;
  }

  .search-box {
    padding: 12px 16px;
  }

  .cards-section {
    grid-template-columns: 1fr;
  }
}
</style>
