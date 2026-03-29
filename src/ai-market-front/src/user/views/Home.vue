<template>
  <div class="home-container">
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

      <!-- 核心内容区 -->
      <div class="content-wrapper">
        <!-- 轮播图区域 -->
        <section class="carousel-section">
          <div class="carousel-container">
            <!-- 轮播内容 -->
            <div class="carousel-track" :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
              <div
                v-for="(slide, index) in slides"
                :key="index"
                class="carousel-slide"
                :class="`slide-${index + 1}`"
              >
                <div class="slide-bg">
                  <div class="gradient-orb orb-1"></div>
                  <div class="gradient-orb orb-2"></div>
                  <div class="grid-pattern"></div>
                </div>
                <div class="slide-content">
                  <div class="slide-badge">{{ slide.badge }}</div>
                  <h1 class="slide-title">{{ slide.title }}</h1>
                  <p class="slide-description">{{ slide.description }}</p>
                  <div class="slide-actions">
                    <button class="btn-primary" @click="handleSlideAction(slide)">
                      {{ slide.actionText }}
                      <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <polyline points="9 18 15 12 9 6"/>
                      </svg>
                    </button>
                    <button class="btn-secondary">了解更多</button>
                  </div>
                </div>
                <div class="slide-visual">
                  <div class="visual-card">
                    <div class="visual-icon">{{ slide.icon }}</div>
                  </div>
                </div>
              </div>
            </div>

            <!-- 轮播指示器 -->
            <div class="carousel-indicators">
              <div
                v-for="(slide, index) in slides"
                :key="index"
                :class="['indicator', { active: currentIndex === index }]"
                @click="goToSlide(index)"
              >
                <div class="indicator-progress" :style="{ width: currentIndex === index ? progress + '%' : '0%' }"></div>
              </div>
            </div>

            <!-- 轮播箭头 -->
            <button class="carousel-arrow arrow-prev" @click="prevSlide">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="15 18 9 12 15 6"/>
              </svg>
            </button>
            <button class="carousel-arrow arrow-next" @click="nextSlide">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="9 18 15 12 9 6"/>
              </svg>
            </button>
          </div>
        </section>

        <!-- 快速入口区域 -->
        <section class="quick-access-section">
          <h2 class="section-title">快速开始</h2>
          <div class="quick-cards">
            <!-- 动态加载对话模式的 bot -->
            <div
              v-for="bot in dialogueBots"
              :key="bot.botId"
              class="quick-card"
              @click="handleQuickCardClick(bot)"
            >
              <div class="quick-icon" :style="{ background: bot.iconBg ? bot.iconBg : 'linear-gradient(135deg, #3B82F6 0%, #2563EB 100%)' }">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M2 3h6a4 4 0 0 1 4 4v14a3 3 0 0 0-3-3H2z"/>
                  <path d="M22 3h-6a4 4 0 0 0-4 4v14a3 3 0 0 1 3-3h7z"/>
                </svg>
              </div>
              <h3>{{ bot.name }}</h3>
              <p>{{ bot.description }}</p>
            </div>
            <!-- 查看更多入口 -->
            <div class="quick-card" @click="router.push('/market')">
              <div class="quick-icon" style="background: linear-gradient(135deg, #10B981 0%, #059669 100%)">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="11" width="18" height="10" rx="2"/>
                  <circle cx="12" cy="5" r="2"/>
                  <path d="M12 7v4"/>
                </svg>
              </div>
              <h3>查看更多</h3>
              <p>全方位营销功能，一应俱全</p>
            </div>
          </div>
        </section>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted, h } from 'vue'
import { useRouter } from 'vue-router'
import { UserDropdown } from '@/components'
import { useUserStore } from '@/stores'
import { botApi } from '@/shared/api'

const router = useRouter()
const userStore = useUserStore()

// Bot 列表（从数据库加载）
const botList = ref<any[]>([])

// 对话模式的 bot（用于快速入口）
const dialogueBots = computed(() => {
  return botList.value
    .filter(bot => bot.modeType === 'DIALOGUE')
    .slice(0, 2) // 只显示前两个
})

// 加载机器人列表
const loadBots = async () => {
  try {
    const response = await botApi.getList() as any
    if (response.code === 200 && response.data) {
      botList.value = response.data
    }
  } catch (error) {
    console.error('加载机器人列表失败:', error)
  }
}

// 处理快速入口卡片点击
const handleQuickCardClick = (bot: any) => {
  const modeMap: Record<string, string> = {
    'STRATEGY_ANALYSIS': 'strategy',
    'CONSULTANT': 'consultant'
  }
  const mode = modeMap[bot.functionType] || 'strategy'
  router.push({ path: '/chat', query: { mode, botId: bot.botId } })
}

// 用户积分信息
const memberInfo = computed(() => ({
  points: userStore.userPoints,
  badge: '普通会员'
}))

// 图标组件
// 首页图标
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

// 导航菜单项
const navItems = [
  { id: 'landing', label: '首页', icon: HomeLandingIcon },
  { id: 'home', label: '灵感', icon: HomeIcon },
  { id: 'generate', label: '生成', icon: SparkleIcon },
  { id: 'assets', label: '资产', icon: FolderIcon }
]

// 轮播数据
const slides = [
  {
    badge: '智能营销',
    title: 'AI营销助手',
    description: '智能营销策略分析 · 专业咨询顾问 · 高效素材生成，全方位赋能您的营销工作流',
    actionText: '开始使用',
    icon: '🚀'
  },
  {
    badge: '对话模式',
    title: '营销策略分析',
    description: '已有产品？让我帮您深入分析市场定位、竞争策略和渠道选择，制定最优营销方案',
    actionText: '立即咨询',
    icon: '💡'
  },
  {
    badge: 'Agent模式',
    title: '智能营销助手',
    description: '强大的AI助手，支持智能素材生成、产品优化、视频创作等全方位营销功能',
    actionText: '立即体验',
    icon: '⚡'
  },
  {
    badge: '创作模式',
    title: '营销素材创作',
    description: '一键生成精美海报、优化产品卖点、创作营销视频，让您的营销内容更加出彩',
    actionText: '开始创作',
    icon: '✨'
  }
]

// 轮播状态
const currentIndex = ref(0)
const progress = ref(0)
let autoPlayTimer: number | null = null
let progressTimer: number | null = null
const autoPlayInterval = 5000 // 5秒自动切换

// 导航处理
const activeNav = ref('landing')

const handleNavClick = (id: string) => {
  activeNav.value = id
  if (id === 'assets') {
    router.push('/assets')
  } else if (id === 'home' || id === 'generate') {
    router.push('/market')
  }
}

// 轮播控制
const nextSlide = () => {
  currentIndex.value = (currentIndex.value + 1) % slides.length
  resetProgress()
}

const prevSlide = () => {
  currentIndex.value = (currentIndex.value - 1 + slides.length) % slides.length
  resetProgress()
}

const goToSlide = (index: number) => {
  currentIndex.value = index
  resetProgress()
}

const handleSlideAction = (slide: typeof slides[0]) => {
  if (slide.actionText === '开始使用' || slide.actionText === '立即咨询') {
    router.push('/chat?mode=strategy')
  } else {
    router.push('/market')
  }
}

// 进度条重置
const resetProgress = () => {
  progress.value = 0
}

// 自动播放
const startAutoPlay = () => {
  // 进度条动画
  progressTimer = setInterval(() => {
    progress.value += 2 // 每100ms增加2%，5秒完成
    if (progress.value >= 100) {
      progress.value = 0
    }
  }, 100) as unknown as number

  // 自动切换
  autoPlayTimer = setInterval(() => {
    nextSlide()
  }, autoPlayInterval) as unknown as number
}

const stopAutoPlay = () => {
  if (autoPlayTimer) {
    clearInterval(autoPlayTimer)
    autoPlayTimer = null
  }
  if (progressTimer) {
    clearInterval(progressTimer)
    progressTimer = null
  }
}

// 生命周期
onMounted(async () => {
  startAutoPlay()
  // 加载机器人列表
  loadBots()
  // 获取用户积分信息
  if (userStore.isLoggedIn) {
    await userStore.getPointsInfo()
  }
})

onUnmounted(() => {
  stopAutoPlay()
})
</script>

<style scoped>
.home-container {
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
  flex-shrink: 0;
}

.content-wrapper {
  flex: 1;
  display: flex;
  flex-direction: column;
}

/* 轮播区域 */
.carousel-section {
  padding: 20px 40px;
}

.carousel-container {
  position: relative;
  width: 100%;
  height: 420px;
  border-radius: 24px;
  overflow: hidden;
  background: #111;
  border: 1px solid rgba(255, 255, 255, 0.08);
}

.carousel-track {
  display: flex;
  height: 100%;
  transition: transform 0.6s cubic-bezier(0.4, 0, 0.2, 1);
}

.carousel-slide {
  min-width: 100%;
  height: 100%;
  position: relative;
  display: flex;
  align-items: center;
  padding: 48px 56px;
  overflow: hidden;
}

/* 轮播背景 */
.slide-bg {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  pointer-events: none;
}

.gradient-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.5;
}

.slide-1 .orb-1 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #3B82F6, #8B5CF6);
  top: -100px;
  right: -50px;
}

.slide-1 .orb-2 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #8B5CF6, #EC4899);
  bottom: -50px;
  left: -50px;
}

.slide-2 .orb-1 {
  width: 350px;
  height: 350px;
  background: linear-gradient(135deg, #3B82F6, #06B6D4);
  top: -80px;
  right: 50px;
}

.slide-2 .orb-2 {
  width: 280px;
  height: 280px;
  background: linear-gradient(135deg, #06B6D4, #10B981);
  bottom: -30px;
  left: 50px;
}

.slide-3 .orb-1 {
  width: 380px;
  height: 380px;
  background: linear-gradient(135deg, #10B981, #3B82F6);
  top: -90px;
  right: 0;
}

.slide-3 .orb-2 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  bottom: -80px;
  left: -30px;
}

.slide-4 .orb-1 {
  width: 360px;
  height: 360px;
  background: linear-gradient(135deg, #EC4899, #8B5CF6);
  top: -70px;
  right: -20px;
}

.slide-4 .orb-2 {
  width: 320px;
  height: 320px;
  background: linear-gradient(135deg, #EF4444, #F59E0B);
  bottom: -60px;
  left: 20px;
}

.grid-pattern {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image:
    linear-gradient(rgba(255, 255, 255, 0.02) 1px, transparent 1px),
    linear-gradient(90deg, rgba(255, 255, 255, 0.02) 1px, transparent 1px);
  background-size: 50px 50px;
}

/* 轮播内容 */
.slide-content {
  position: relative;
  z-index: 2;
  max-width: 500px;
}

.slide-badge {
  display: inline-block;
  padding: 8px 16px;
  background: rgba(59, 130, 246, 0.2);
  border: 1px solid rgba(59, 130, 246, 0.4);
  border-radius: 20px;
  color: #3B82F6;
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 20px;
}

.slide-title {
  font-size: 42px;
  font-weight: 700;
  margin-bottom: 16px;
  background: linear-gradient(135deg, #fff 0%, #3B82F6 50%, #8B5CF6 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.slide-description {
  font-size: 16px;
  color: #999;
  line-height: 1.6;
  margin-bottom: 32px;
}

.slide-actions {
  display: flex;
  gap: 16px;
  flex-wrap: wrap;
}

.btn-primary {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 14px 28px;
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  border: none;
  border-radius: 12px;
  color: #fff;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 4px 20px rgba(59, 130, 246, 0.4);
}

.btn-primary:hover {
  transform: translateY(-2px);
  box-shadow: 0 8px 30px rgba(59, 130, 246, 0.5);
}

.btn-secondary {
  padding: 14px 28px;
  background: transparent;
  border: 1px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  color: #fff;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.3);
}

/* 右侧视觉元素 */
.slide-visual {
  position: absolute;
  right: 56px;
  top: 50%;
  transform: translateY(-50%);
  z-index: 2;
}

.visual-card {
  width: 200px;
  height: 200px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
  display: flex;
  align-items: center;
  justify-content: center;
  backdrop-filter: blur(20px);
  animation: float 6s ease-in-out infinite;
}

.visual-icon {
  font-size: 64px;
}

@keyframes float {
  0%, 100% {
    transform: translateY(0);
  }
  50% {
    transform: translateY(-15px);
  }
}

/* 轮播指示器 */
.carousel-indicators {
  position: absolute;
  bottom: 24px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
  z-index: 3;
}

.indicator {
  position: relative;
  width: 48px;
  height: 4px;
  background: rgba(255, 255, 255, 0.2);
  border-radius: 2px;
  cursor: pointer;
  overflow: hidden;
  transition: background 0.3s;
}

.indicator:hover {
  background: rgba(255, 255, 255, 0.3);
}

.indicator.active {
  background: rgba(59, 130, 246, 0.4);
}

.indicator-progress {
  position: absolute;
  left: 0;
  top: 0;
  height: 100%;
  background: #3B82F6;
  border-radius: 2px;
  transition: width 0.1s linear;
}

/* 轮播箭头 */
.carousel-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 48px;
  height: 48px;
  background: rgba(255, 255, 255, 0.1);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  transition: all 0.3s;
  z-index: 3;
  color: #fff;
}

.carousel-arrow:hover {
  background: rgba(255, 255, 255, 0.2);
  border-color: rgba(255, 255, 255, 0.3);
}

.arrow-prev {
  left: 20px;
}

.arrow-next {
  right: 20px;
}

/* 快速入口区域 */
.quick-access-section {
  padding: 40px 40px 60px;
}

.section-title {
  font-size: 24px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 24px;
}

.quick-cards {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.quick-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 28px 24px;
  text-align: center;
  cursor: pointer;
  transition: all 0.3s;
}

.quick-card:hover {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(255, 255, 255, 0.15);
  transform: translateY(-4px);
}

.quick-icon {
  width: 64px;
  height: 64px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
}

.quick-icon svg {
  color: #fff;
}

.quick-card h3 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 8px;
}

.quick-card p {
  font-size: 13px;
  color: #999;
  margin: 0;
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
@media (max-width: 1024px) {
  .carousel-container {
    height: 360px;
  }

  .slide-title {
    font-size: 32px;
  }

  .slide-visual {
    display: none;
  }

  .quick-cards {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .sidebar {
    width: 70px;
  }

  .carousel-section {
    padding: 16px 20px;
  }

  .carousel-container {
    height: 320px;
  }

  .carousel-slide {
    padding: 32px 24px;
  }

  .slide-title {
    font-size: 28px;
  }

  .slide-description {
    font-size: 14px;
  }

  .carousel-arrow {
    width: 40px;
    height: 40px;
  }

  .arrow-prev {
    left: 12px;
  }

  .arrow-next {
    right: 12px;
  }

  .quick-access-section {
    padding: 24px 20px 40px;
  }
}
</style>
