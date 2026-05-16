<template>
  <div class="market-container">
    <AppSidebar
      :member-info="memberInfo"
      :key="`sidebar-${userStore.userPoints}`"
      @recharge="router.push('/points')"
    />

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- ====== 装饰层：浮动光球 ====== -->
      <div class="floating-orbs">
        <div class="orb orb-1"></div>
        <div class="orb orb-2"></div>
        <div class="orb orb-3"></div>
      </div>

      <!-- ====== 装饰层：点阵网格 ====== -->
      <div class="dot-grid"></div>

      <!-- 顶部标题区 -->
      <header class="header">
        <UserDropdown />
      </header>

      <!-- 核心内容区 -->
      <div class="hero-section">

        <!-- ====== 装饰：标题上方光环 ====== -->
        <div class="title-aurora"></div>

        <!-- 页面标题 -->
        <div class="page-title">
          <div class="title-badge">
            <span class="badge-dot"></span>
            AI Command Deck
          </div>
          <h1>
            <span class="gradient-text">选择你的 AI 助手</span>
          </h1>
          <p class="subtitle">Choose your assistant to get started</p>

          <!-- ====== 装饰：能力标签 ====== -->
          <div class="capability-pills">
            <span class="pill pill-blue">
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
              智能对话
            </span>
            <span class="pill pill-green">
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/></svg>
              深度分析
            </span>
            <span class="pill pill-pink">
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M12 19l7-7 3 3-7 7-3-3z"/><path d="M18 13l-1.5-7.5L2 2l3.5 14.5L13 18l5-5z"/></svg>
              内容创作
            </span>
          </div>
        </div>

        <!-- 搜索框 -->
        <div class="search-wrapper">
          <div class="search-box" :class="{ focused: isSearchFocused, 'has-value': searchQuery }">
            <!-- 搜索框呼吸光边 -->
            <div class="search-glow-border"></div>
            <div class="search-inner">
              <div class="search-icon">
                <!-- 动态AI光点 -->
                <div class="ai-dot" :class="{ active: isSearchFocused || searchQuery }"></div>
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="11" cy="11" r="8"/>
                  <path d="m21 21-4.35-4.35"/>
                </svg>
              </div>
              <input
                v-model="searchQuery"
                type="text"
                placeholder="搜索 AI 助手..."
                @focus="isSearchFocused = true"
                @blur="isSearchFocused = false"
              >
              <button v-if="searchQuery" class="clear-btn" @click="searchQuery = ''">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="18" y1="6" x2="6" y2="18"/>
                  <line x1="6" y1="6" x2="18" y2="18"/>
                </svg>
              </button>
              <!-- 右侧快捷键提示 -->
              <div v-if="!searchQuery" class="search-shortcut">
                <kbd>/</kbd>
              </div>
            </div>
          </div>
        </div>

        <!-- 分类 Tab -->
        <div class="tabs-wrapper">
          <div class="tabs">
            <button
              v-for="tab in tabs"
              :key="tab.key"
              class="tab-item"
              :class="{ active: activeTab === tab.key }"
              :style="activeTab === tab.key ? { color: tab.color, '--tab-color': tab.color } : { '--tab-color': tab.color }"
              @click="switchTab(tab.key)"
            >
              <span v-if="tab.icon" class="tab-icon" v-html="tab.icon"></span>
              <span>{{ tab.label }}</span>
              <span class="tab-count">{{ getTabCount(tab.key) }}</span>
            </button>
          </div>
          <!-- ====== 装饰：Tab下发光分割线 ====== -->
          <div class="glow-divider"></div>
        </div>

        <!-- 加载骨架屏 -->
        <div v-if="isLoadingBots" class="cards-grid">
          <div v-for="i in 4" :key="i" class="skeleton-card">
            <div class="skeleton-glow"></div>
            <div class="skeleton-icon"></div>
            <div class="skeleton-title"></div>
            <div class="skeleton-desc"></div>
            <div class="skeleton-desc short"></div>
            <div class="skeleton-tag"></div>
          </div>
        </div>

        <!-- Bot 卡片区域 -->
        <div v-else-if="displayedBots.length > 0" class="cards-grid" :key="activeTab">
          <div
            v-for="(bot, index) in displayedBots"
            :key="bot.botId"
            class="bot-card"
            :style="{
              '--func-color': getFunctionColor(bot.functionType),
              '--func-color-rgb': getFunctionColorRgb(bot.functionType),
              '--stagger': index * 80 + 'ms'
            }"
            @click="handleCardClick(bot)"
          >
            <!-- 卡片渐变边框（hover时显示） -->
            <div class="card-border-glow"></div>

            <!-- 顶部功能色光斑 -->
            <div class="card-glow"></div>

            <!-- ====== 装饰：卡片内部粒子 ====== -->
            <div class="card-particles">
              <span v-for="p in 3" :key="p" class="particle" :style="{ '--p-delay': p * 0.7 + 's' }"></span>
            </div>

            <!-- 图标 -->
            <div class="card-icon-wrapper">
              <!-- 图标呼吸光环 -->
              <div class="icon-ring"></div>
              <component :is="getIconForBot(bot.functionType)" />
            </div>

            <!-- 名称 -->
            <h3 class="card-name">{{ bot.name }}</h3>

            <!-- 描述 -->
            <p class="card-desc">{{ bot.description }}</p>

            <!-- 模式标签 -->
            <div class="card-mode-tag">
              <span v-html="getModeIcon(bot.modeType)"></span>
              {{ getModeLabel(bot.modeType) }}
            </div>

            <!-- Hover 底部提示 -->
            <div class="card-hover-hint">
              <span class="hint-arrow">→</span>
              开始对话
            </div>
          </div>
        </div>

        <!-- 空状态 -->
        <div v-else class="empty-state">
          <div class="empty-icon">
            <div class="empty-rings">
              <span></span><span></span><span></span>
            </div>
            <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
              <circle cx="11" cy="11" r="8"/>
              <path d="m21 21-4.35-4.35"/>
            </svg>
          </div>
          <p class="empty-title">没有找到匹配的 AI 助手</p>
          <p class="empty-hint">试试其他关键词</p>
        </div>

        <!-- ====== 装饰：底部渐隐光带 ====== -->
        <div class="bottom-light-strip"></div>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, h, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { UserDropdown, AppSidebar } from '@/components'
import { botApi } from '@/shared/api'
import { useUserStore } from '@/stores'

const router = useRouter()
const userStore = useUserStore()

// ==================== 图标定义 ====================
const StrategyIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('path', { d: 'M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z' }),
  h('path', { d: 'M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z' })
])

const ConsultantIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('path', { d: 'M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z' })
])

const MarketingAgentIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('path', { d: 'M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z' })
])

const AutoGenerateIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('path', { d: 'M12 2v4M12 18v4M4.93 4.93l2.83 2.83M16.24 16.24l2.83 2.83M2 12h4M18 12h4M4.93 19.07l2.83-2.83M16.24 7.76l2.83-2.83' }),
  h('circle', { cx: '12', cy: '12', r: '4' })
])

const PosterIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('rect', { x: '2', y: '3', width: '20', height: '14', rx: '2' }),
  h('line', { x1: '8', y1: '21', x2: '16', y2: '21' }),
  h('line', { x1: '12', y1: '17', x2: '12', y2: '21' })
])

const OptimizeIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('polyline', { points: '22 12 18 12 15 21 9 3 6 12 2 12' })
])

const VideoIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('polygon', { points: '23 7 16 12 23 17 23 7' }),
  h('rect', { x: '1', y: '5', width: '15', height: '14', rx: '2', ry: '2' })
])

const DefaultIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('circle', { cx: '12', cy: '12', r: '10' }),
  h('path', { d: 'M12 16v-4M12 8h.01' })
])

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

// ==================== 功能色映射 ====================
const functionColorMap: Record<string, string> = {
  'STRATEGY_ANALYSIS': '#4F7CFF',
  'CONSULTANT': '#6B8CFF',
  'MARKETING_ASSISTANT': '#34D399',
  'POSTER_GEN': '#FF6B9D',
  'VIDEO_GEN': '#FFB347',
  'MATERIAL_OPTIMIZE': '#A78BFA',
  'PRODUCT_OPTIMIZE': '#F472B6'
}

const getFunctionColor = (functionType?: string) => {
  return functionColorMap[functionType || ''] || '#4F7CFF'
}

const hexToRgb = (hex: string) => {
  const r = parseInt(hex.slice(1, 3), 16)
  const g = parseInt(hex.slice(3, 5), 16)
  const b = parseInt(hex.slice(5, 7), 16)
  return `${r}, ${g}, ${b}`
}

const getFunctionColorRgb = (functionType?: string) => {
  return hexToRgb(getFunctionColor(functionType))
}

// ==================== Tab 定义 ====================
const tabs = [
  { key: 'ALL', label: '全部', color: '#4F7CFF', icon: '' },
  { key: 'DIALOGUE', label: '对话', color: '#4F7CFF', icon: '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>' },
  { key: 'AGENT', label: 'Agent', color: '#34D399', icon: '<svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/></svg>' }
]

// ==================== 状态管理 ====================
const isLoadingBots = ref(true)
const botList = ref<any[]>([])
const searchQuery = ref('')
const activeTab = ref('ALL')
const isSearchFocused = ref(false)

// ==================== 计算属性 ====================
const memberInfo = computed(() => ({
  points: userStore.userPoints,
  badge: '会员'
}))

const filterBySearch = (bots: any[]) => {
  if (!searchQuery.value) return bots
  const query = searchQuery.value.toLowerCase()
  return bots.filter(bot =>
    bot.name.toLowerCase().includes(query) ||
    bot.description.toLowerCase().includes(query)
  )
}

const displayedBots = computed(() => {
  let bots = botList.value
  if (activeTab.value !== 'ALL') {
    bots = bots.filter(bot => bot.modeType === activeTab.value)
  }
  return filterBySearch(bots)
})

const getTabCount = (key: string) => {
  if (key === 'ALL') return filterBySearch(botList.value).length
  return filterBySearch(botList.value.filter(bot => bot.modeType === key)).length
}

watch(searchQuery, (val) => {
  if (val && activeTab.value !== 'ALL') {
    activeTab.value = 'ALL'
  }
})

// ==================== 方法 ====================
const switchTab = (key: string) => {
  activeTab.value = key
}

const getModeLabel = (modeType?: string) => {
  const map: Record<string, string> = {
    'DIALOGUE': '对话',
    'AGENT': 'Agent'
  }
  return map[modeType || ''] || '对话'
}

const getModeIcon = (modeType?: string) => {
  const map: Record<string, string> = {
    'DIALOGUE': '<svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>',
    'AGENT': '<svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/></svg>'
  }
  return map[modeType || ''] || ''
}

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

const handleCardClick = (bot: any) => {
  // 统一导航到 /chat 页面，agent模式通过query参数区分
  const query: any = {
    botId: bot.botId,
    modeType: bot.modeType || 'DIALOGUE'
  }

  if (bot.modeType === 'AGENT') {
    query.agent = bot.functionType
  } else {
    // 根据functionType映射URL mode参数
    const functionTypeToMode: Record<string, string> = {
      'STRATEGY_ANALYSIS': 'strategy',
      'CONSULTANT': 'consultant'
    }
    query.mode = functionTypeToMode[bot.functionType] || 'strategy'
  }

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

/* ==============================
   装饰层：浮动光球
   ============================== */
.floating-orbs {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
  overflow: hidden;
}

.orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.12;
  animation: orbFloat 20s ease-in-out infinite;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: radial-gradient(circle, #4F7CFF, transparent 70%);
  top: -10%;
  right: 10%;
  animation-duration: 25s;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: radial-gradient(circle, #34D399, transparent 70%);
  bottom: 10%;
  left: -5%;
  animation-duration: 30s;
  animation-delay: -8s;
}

.orb-3 {
  width: 250px;
  height: 250px;
  background: radial-gradient(circle, #FF6B9D, transparent 70%);
  top: 40%;
  right: -5%;
  animation-duration: 22s;
  animation-delay: -15s;
}

@keyframes orbFloat {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  25% {
    transform: translate(30px, -40px) scale(1.1);
  }
  50% {
    transform: translate(-20px, 20px) scale(0.95);
  }
  75% {
    transform: translate(15px, 30px) scale(1.05);
  }
}

/* ==============================
   装饰层：点阵网格
   ============================== */
.dot-grid {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  pointer-events: none;
  z-index: 0;
  background-image: radial-gradient(circle, rgba(255, 255, 255, 0.04) 1px, transparent 1px);
  background-size: 40px 40px;
  mask-image: radial-gradient(ellipse at center, black 30%, transparent 75%);
  -webkit-mask-image: radial-gradient(ellipse at center, black 30%, transparent 75%);
}

/* 主内容区 */
.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  position: relative;
  z-index: 1;
}

.header {
  display: flex;
  justify-content: flex-end;
  padding: 24px 40px;
  position: relative;
  z-index: 2;
}

/* Hero区域 */
.hero-section {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px 40px 80px;
  max-width: 1000px;
  margin: 0 auto;
  width: 100%;
  position: relative;
}

/* ==============================
   装饰：标题上方极光
   ============================== */
.title-aurora {
  position: absolute;
  top: -60px;
  left: 50%;
  transform: translateX(-50%);
  width: 600px;
  height: 200px;
  background: conic-gradient(
    from 180deg at 50% 50%,
    rgba(79, 124, 255, 0) 0deg,
    rgba(79, 124, 255, 0.06) 60deg,
    rgba(52, 211, 153, 0.04) 120deg,
    rgba(255, 107, 157, 0.06) 200deg,
    rgba(167, 139, 250, 0.04) 280deg,
    rgba(79, 124, 255, 0) 360deg
  );
  filter: blur(50px);
  pointer-events: none;
  animation: auroraRotate 12s linear infinite;
}

@keyframes auroraRotate {
  to {
    transform: translateX(-50%) rotate(360deg);
  }
}

/* 页面标题 */
.page-title {
  text-align: center;
  margin-bottom: 32px;
  position: relative;
}

/* 标题小徽章 */
.title-badge {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 4px 14px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 500;
  letter-spacing: 0.5px;
  color: rgba(79, 124, 255, 0.9);
  background: rgba(79, 124, 255, 0.08);
  border: 1px solid rgba(79, 124, 255, 0.15);
  margin-bottom: 16px;
}

.badge-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #4F7CFF;
  animation: dotPulse 2s ease-in-out infinite;
}

@keyframes dotPulse {
  0%, 100% { opacity: 0.4; transform: scale(0.8); }
  50% { opacity: 1; transform: scale(1.2); }
}

.page-title h1 {
  font-size: 36px;
  font-weight: 700;
  margin: 0 0 10px;
}

.gradient-text {
  background: linear-gradient(135deg, #fff 0%, #d4e0ff 40%, #a78bfa 70%, #ff6b9d 100%);
  background-size: 200% 200%;
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
  animation: gradientShift 6s ease-in-out infinite;
}

@keyframes gradientShift {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.subtitle {
  font-size: 15px;
  font-weight: 300;
  color: var(--text-muted, #888);
  font-family: 'Outfit', -apple-system, sans-serif;
  margin: 0 0 20px;
}

/* ==============================
   装饰：能力标签
   ============================== */
.capability-pills {
  display: flex;
  gap: 10px;
  justify-content: center;
  flex-wrap: wrap;
}

.pill {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  padding: 5px 12px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 500;
  backdrop-filter: blur(8px);
  transition: all 0.3s;
}

.pill:hover {
  transform: translateY(-1px);
}

.pill-blue {
  color: rgba(79, 124, 255, 0.85);
  background: rgba(79, 124, 255, 0.06);
  border: 1px solid rgba(79, 124, 255, 0.12);
}

.pill-green {
  color: rgba(52, 211, 153, 0.85);
  background: rgba(52, 211, 153, 0.06);
  border: 1px solid rgba(52, 211, 153, 0.12);
}

.pill-pink {
  color: rgba(255, 107, 157, 0.85);
  background: rgba(255, 107, 157, 0.06);
  border: 1px solid rgba(255, 107, 157, 0.12);
}

/* ==============================
   搜索框（增强版）
   ============================== */
.search-wrapper {
  width: 100%;
  max-width: 560px;
  margin-bottom: 28px;
}

.search-box {
  position: relative;
  border-radius: 16px;
  padding: 2px; /* 为发光边框留位置 */
}

.search-glow-border {
  position: absolute;
  inset: 0;
  border-radius: 16px;
  background: linear-gradient(135deg, rgba(79, 124, 255, 0.15), rgba(167, 139, 250, 0.1), rgba(255, 107, 157, 0.1));
  opacity: 0;
  transition: opacity 0.3s;
  z-index: 0;
}

.search-box.focused .search-glow-border {
  opacity: 1;
  animation: borderBreath 3s ease-in-out infinite;
}

@keyframes borderBreath {
  0%, 100% { opacity: 0.6; }
  50% { opacity: 1; }
}

.search-inner {
  position: relative;
  z-index: 1;
  display: flex;
  align-items: center;
  background: rgba(10, 10, 15, 0.85);
  border-radius: 14px;
  padding: 14px 20px;
  backdrop-filter: blur(12px);
}

.search-icon {
  position: relative;
  color: var(--text-dim, #555);
  margin-right: 12px;
  display: flex;
  transition: color 0.2s;
}

.search-box.has-value .search-icon {
  color: #4F7CFF;
}

/* AI 光点 */
.ai-dot {
  position: absolute;
  top: -2px;
  right: -2px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #4F7CFF;
  opacity: 0;
  transition: opacity 0.3s;
}

.ai-dot.active {
  opacity: 1;
  animation: aiDotPulse 1.5s ease-in-out infinite;
  box-shadow: 0 0 6px rgba(79, 124, 255, 0.6);
}

@keyframes aiDotPulse {
  0%, 100% { transform: scale(1); opacity: 0.7; }
  50% { transform: scale(1.4); opacity: 1; }
}

.search-box input {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 15px;
}

.search-box input::placeholder {
  color: #555;
}

.clear-btn {
  background: none;
  border: none;
  color: #666;
  cursor: pointer;
  padding: 4px;
  display: flex;
  transition: color 0.2s;
}

.clear-btn:hover {
  color: #fff;
}

/* 快捷键提示 */
.search-shortcut kbd {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 22px;
  height: 22px;
  padding: 0 6px;
  border-radius: 5px;
  font-size: 11px;
  font-family: inherit;
  color: #555;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
}

/* ==============================
   分类 Tab
   ============================== */
.tabs-wrapper {
  width: 100%;
  max-width: 560px;
  margin-bottom: 32px;
}

.tabs {
  display: flex;
  gap: 4px;
  justify-content: center;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  font-size: 13px;
  color: var(--text-muted, #888);
  background: none;
  border: none;
  border-radius: 8px;
  cursor: pointer;
  position: relative;
  transition: all 0.25s ease;
}

.tab-item::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 0;
  height: 2px;
  background: var(--tab-color);
  border-radius: 1px;
  transition: width 0.25s ease;
}

.tab-item.active {
  background: color-mix(in srgb, var(--tab-color) 8%, transparent);
}

.tab-item.active::after {
  width: 60%;
}

.tab-icon {
  display: flex;
  align-items: center;
}

.tab-count {
  font-size: 11px;
  opacity: 0.6;
  min-width: 16px;
  text-align: center;
}

/* 发光分割线 */
.glow-divider {
  height: 1px;
  margin-top: 12px;
  background: linear-gradient(
    90deg,
    transparent 0%,
    rgba(79, 124, 255, 0.2) 20%,
    rgba(167, 139, 250, 0.3) 50%,
    rgba(255, 107, 157, 0.2) 80%,
    transparent 100%
  );
}

/* ==============================
   卡片网格
   ============================== */
.cards-grid {
  width: 100%;
  max-width: 900px;
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 16px;
}

/* Bot 卡片 */
.bot-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
  padding: 24px 20px;
  min-height: 240px;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 16px;
  cursor: pointer;
  overflow: hidden;
  transition: all 0.3s ease;
  animation: cardFadeIn 0.5s ease both;
  animation-delay: var(--stagger, 0ms);
}

@keyframes cardFadeIn {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 卡片渐变边框 hover */
.card-border-glow {
  position: absolute;
  inset: -1px;
  border-radius: 17px;
  background: linear-gradient(
    135deg,
    rgba(var(--func-color-rgb, 79, 124, 255), 0.3),
    transparent 40%,
    transparent 60%,
    rgba(var(--func-color-rgb, 79, 124, 255), 0.15)
  );
  opacity: 0;
  transition: opacity 0.3s;
  z-index: 0;
}

.bot-card:hover .card-border-glow {
  opacity: 1;
}

.bot-card:hover {
  transform: translateY(-4px);
  box-shadow:
    0 12px 40px rgba(0, 0, 0, 0.3),
    0 0 60px rgba(var(--func-color-rgb, 79, 124, 255), 0.06);
  background: rgba(255, 255, 255, 0.03);
}

/* 卡片内部微粒子 */
.card-particles {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.particle {
  position: absolute;
  width: 2px;
  height: 2px;
  border-radius: 50%;
  background: var(--func-color, #4F7CFF);
  opacity: 0;
}

.bot-card:hover .particle {
  animation: particleFloat 2.5s ease-in-out infinite;
  animation-delay: var(--p-delay, 0s);
}

.particle:nth-child(1) { left: 20%; bottom: 30%; }
.particle:nth-child(2) { left: 70%; bottom: 20%; }
.particle:nth-child(3) { left: 50%; bottom: 40%; }

@keyframes particleFloat {
  0% {
    opacity: 0;
    transform: translateY(0) scale(1);
  }
  30% {
    opacity: 0.6;
  }
  100% {
    opacity: 0;
    transform: translateY(-60px) scale(0.3);
  }
}

/* 顶部功能色光斑 */
.card-glow {
  position: absolute;
  top: -40px;
  left: 50%;
  transform: translateX(-50%);
  width: 160px;
  height: 100px;
  background: radial-gradient(ellipse at center, var(--func-color, #4F7CFF), transparent 70%);
  opacity: 0.08;
  pointer-events: none;
  transition: opacity 0.3s;
  z-index: 0;
}

.bot-card:hover .card-glow {
  opacity: 0.2;
}

/* 图标容器 */
.card-icon-wrapper {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(var(--func-color-rgb, 79, 124, 255), 0.12);
  border: 1px solid rgba(var(--func-color-rgb, 79, 124, 255), 0.2);
  color: var(--func-color, #4F7CFF);
  margin-bottom: 16px;
  margin-top: 12px;
  transition: transform 0.3s;
  position: relative;
  z-index: 1;
}

/* 图标呼吸光环 */
.icon-ring {
  position: absolute;
  inset: -4px;
  border-radius: 18px;
  border: 1px solid rgba(var(--func-color-rgb, 79, 124, 255), 0);
  transition: all 0.3s;
}

.bot-card:hover .icon-ring {
  border-color: rgba(var(--func-color-rgb, 79, 124, 255), 0.15);
  animation: ringPulse 2s ease-in-out infinite;
}

@keyframes ringPulse {
  0%, 100% {
    transform: scale(1);
    opacity: 1;
  }
  50% {
    transform: scale(1.15);
    opacity: 0.4;
  }
}

.bot-card:hover .card-icon-wrapper {
  transform: scale(1.1);
}

.card-icon-wrapper :deep(svg) {
  color: var(--func-color, #4F7CFF);
}

/* 卡片文字 */
.card-name {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 8px;
  position: relative;
  z-index: 1;
}

.card-desc {
  font-size: 12px;
  color: #888;
  line-height: 1.6;
  margin: 0 0 auto;
  padding-bottom: 12px;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  position: relative;
  z-index: 1;
}

/* 模式标签 */
.card-mode-tag {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  border-radius: 6px;
  font-size: 11px;
  color: var(--func-color, #4F7CFF);
  background: rgba(var(--func-color-rgb, 79, 124, 255), 0.08);
  border: 1px solid rgba(var(--func-color-rgb, 79, 124, 255), 0.15);
  position: relative;
  z-index: 1;
  margin-bottom: 8px;
}

.card-mode-tag :deep(svg) {
  color: var(--func-color, #4F7CFF);
}

/* Hover 底部提示 */
.card-hover-hint {
  position: absolute;
  bottom: 14px;
  left: 50%;
  transform: translateX(-50%) translateY(4px);
  font-size: 12px;
  font-weight: 500;
  color: var(--func-color, #4F7CFF);
  opacity: 0;
  transition: all 0.25s ease;
  white-space: nowrap;
  display: flex;
  align-items: center;
  gap: 4px;
  z-index: 1;
}

.hint-arrow {
  display: inline-block;
  transition: transform 0.2s;
}

.bot-card:hover .card-hover-hint {
  opacity: 1;
  transform: translateX(-50%) translateY(0);
}

.bot-card:hover .hint-arrow {
  animation: arrowBounce 1s ease-in-out infinite;
}

@keyframes arrowBounce {
  0%, 100% { transform: translateX(0); }
  50% { transform: translateX(3px); }
}

/* ==============================
   骨架卡片
   ============================== */
.skeleton-card {
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 24px;
  min-height: 240px;
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.06);
  border-radius: 16px;
  overflow: hidden;
}

.skeleton-card::after {
  content: '';
  position: absolute;
  top: 0;
  left: -100%;
  width: 100%;
  height: 100%;
  background: linear-gradient(90deg, transparent, rgba(255, 255, 255, 0.04), transparent);
  animation: shimmer 1.5s infinite;
}

@keyframes shimmer {
  to {
    left: 100%;
  }
}

.skeleton-glow {
  position: absolute;
  top: -40px;
  left: 50%;
  transform: translateX(-50%);
  width: 120px;
  height: 80px;
  background: radial-gradient(ellipse at center, rgba(255, 255, 255, 0.05), transparent 70%);
}

.skeleton-icon {
  width: 48px;
  height: 48px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.06);
  margin-bottom: 16px;
  margin-top: 12px;
}

.skeleton-title {
  width: 80px;
  height: 16px;
  border-radius: 4px;
  background: rgba(255, 255, 255, 0.06);
  margin-bottom: 12px;
}

.skeleton-desc {
  width: 140px;
  height: 10px;
  border-radius: 3px;
  background: rgba(255, 255, 255, 0.04);
  margin-bottom: 6px;
}

.skeleton-desc.short {
  width: 100px;
  margin-bottom: 20px;
}

.skeleton-tag {
  width: 60px;
  height: 24px;
  border-radius: 6px;
  background: rgba(255, 255, 255, 0.04);
}

/* ==============================
   空状态（增强版）
   ============================== */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 80px 20px;
}

.empty-icon {
  position: relative;
  color: var(--text-dim, #555);
  margin-bottom: 24px;
}

.empty-rings {
  position: absolute;
  inset: -20px;
}

.empty-rings span {
  position: absolute;
  inset: 0;
  border-radius: 50%;
  border: 1px solid rgba(255, 255, 255, 0.06);
  animation: emptyRingPulse 3s ease-in-out infinite;
}

.empty-rings span:nth-child(1) { animation-delay: 0s; }
.empty-rings span:nth-child(2) { inset: -8px; animation-delay: 0.5s; }
.empty-rings span:nth-child(3) { inset: -16px; animation-delay: 1s; }

@keyframes emptyRingPulse {
  0%, 100% { opacity: 0.3; transform: scale(1); }
  50% { opacity: 0.6; transform: scale(1.05); }
}

.empty-title {
  font-size: 16px;
  color: #999;
  margin: 0 0 8px;
}

.empty-hint {
  font-size: 13px;
  color: #666;
  margin: 0;
}

/* ==============================
   装饰：底部渐隐光带
   ============================== */
.bottom-light-strip {
  width: 100%;
  max-width: 600px;
  height: 1px;
  margin-top: 60px;
  background: linear-gradient(
    90deg,
    transparent,
    rgba(79, 124, 255, 0.15) 30%,
    rgba(167, 139, 250, 0.2) 50%,
    rgba(255, 107, 157, 0.15) 70%,
    transparent
  );
}

/* ==============================
   滚动条
   ============================== */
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

/* ==============================
   响应式
   ============================== */
@media (max-width: 768px) {
  .hero-section {
    padding: 20px 20px 60px;
  }

  .page-title h1 {
    font-size: 26px;
  }

  .capability-pills {
    gap: 6px;
  }

  .pill {
    font-size: 10px;
    padding: 4px 10px;
  }

  .cards-grid {
    grid-template-columns: repeat(2, 1fr);
    gap: 12px;
  }

  .tabs {
    gap: 2px;
  }

  .tab-item {
    padding: 6px 12px;
    font-size: 12px;
  }

  .floating-orbs .orb {
    opacity: 0.06;
  }

  .title-aurora {
    width: 300px;
    height: 120px;
  }
}

@media (max-width: 480px) {
  .cards-grid {
    grid-template-columns: 1fr;
  }

  .capability-pills {
    flex-direction: column;
    align-items: center;
  }
}
</style>
