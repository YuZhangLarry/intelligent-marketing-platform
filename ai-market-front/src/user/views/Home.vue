<template>
  <div class="home-container">
    <AppSidebar :member-info="memberInfo" :key="`sidebar-${userStore.userPoints}`" @recharge="router.push('/points')" />

    <main class="main-content" ref="mainRef">
      <header class="header">
        <UserDropdown />
      </header>

      <!-- ==================== Hero ==================== -->
      <section class="hero-section">
        <!-- 粒子 -->
        <div class="particles">
          <span v-for="i in 30" :key="i" class="particle" :style="particleStyle(i)" />
        </div>

        <!-- 中心光球 -->
        <div class="hero-orb">
          <div class="orb-core" />
          <div class="orb-ring orb-ring-1" />
          <div class="orb-ring orb-ring-2" />
          <div class="orb-ring orb-ring-3" />
          <div class="orb-glow" />
        </div>

        <!-- 网格线 -->
        <div class="hero-grid" />

        <div class="hero-content">
          <div class="hero-badge reveal hero-fade">
            <span class="badge-dot" />
            <span>Powered by AI</span>
          </div>
          <h1 class="hero-title reveal hero-fade" style="--delay: 0.15s">
            <span class="title-line">公域智能营销平台</span>
          </h1>
          <p class="hero-subtitle reveal hero-fade" style="--delay: 0.3s">
            Where Strategy Meets Intelligence
          </p>
          <p class="hero-slogan reveal hero-fade" style="--delay: 0.45s">
            智能驱动营销决策 · 创意赋能品牌增长
          </p>

          <!-- 能力标签 -->
          <div class="hero-tags reveal hero-fade" style="--delay: 0.6s">
            <span class="hero-tag" style="--tag-color: #4F7CFF">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/></svg>
              智能对话
            </span>
            <span class="hero-tag" style="--tag-color: #34D399">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><circle cx="12" cy="12" r="3"/><path d="M12 1v6m0 6v6m-7-7h6m6 0h6"/></svg>
              Agent 编排
            </span>
            <span class="hero-tag" style="--tag-color: #FF6B9D">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><rect x="3" y="3" width="18" height="18" rx="2"/><circle cx="8.5" cy="8.5" r="1.5"/><polyline points="21 15 16 10 5 21"/></svg>
              AI 绘图
            </span>
            <span class="hero-tag" style="--tag-color: #FFB347">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2"><polygon points="5 3 19 12 5 21 5 3"/></svg>
              AI 视频
            </span>
          </div>
        </div>

        <div class="scroll-hint reveal hero-fade" style="--delay: 0.8s">
          <span class="scroll-text">向下探索</span>
          <svg class="scroll-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
            <polyline points="6 9 12 15 18 9" />
          </svg>
        </div>
      </section>

      <!-- ==================== 项目简介 ==================== -->
      <section class="intro-section">
        <div class="intro-decoration">
          <div class="intro-line-h" />
          <div class="intro-diamond" />
          <div class="intro-line-h" />
        </div>

        <div class="intro-content">
          <p v-for="(line, idx) in introLines" :key="idx"
            class="intro-line reveal scroll-reveal"
            :style="{ '--delay': idx * 0.12 + 's' }"
          >
            <template v-for="(seg, sIdx) in line.segments" :key="sIdx">
              <span :class="{ 'intro-highlight': seg.highlight }">{{ seg.text }}</span>
            </template>
          </p>
        </div>
      </section>

      <!-- ==================== 四大能力 Bento Grid ==================== -->
      <section class="bento-section">
        <h2 class="section-heading reveal scroll-reveal">核心能力</h2>

        <div class="bento-grid">
          <!-- 智能对话 -->
          <div class="bento-card bento-chat reveal scroll-reveal" style="--delay: 0.1s">
            <div class="bento-card-glow" style="--glow-color: #4F7CFF" />
            <div class="bento-card-content">
              <div class="bento-icon" style="--icon-color: #4F7CFF">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M21 15a2 2 0 0 1-2 2H7l-4 4V5a2 2 0 0 1 2-2h14a2 2 0 0 1 2 2z"/>
                </svg>
              </div>
              <h3 class="bento-title">LLM 智能对话</h3>
              <p class="bento-desc">多模型接入 · 流式响应 · 上下文记忆</p>
            </div>
            <!-- 模拟对话气泡 -->
            <div class="chat-preview">
              <div class="chat-bubble chat-user">分析一下竞品的营销策略</div>
              <div class="chat-bubble chat-ai">
                <span class="typing-dot" /><span class="typing-dot" /><span class="typing-dot" />
              </div>
            </div>
          </div>

          <!-- Agent 编排 -->
          <div class="bento-card bento-agent reveal scroll-reveal" style="--delay: 0.2s" @click="router.push('/chat?agent=MARKETING_ASSISTANT&modeType=AGENT')">
            <div class="bento-card-glow" style="--glow-color: #34D399" />
            <div class="bento-card-content">
              <div class="bento-icon" style="--icon-color: #34D399">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <circle cx="12" cy="12" r="3"/><path d="M12 1v4m0 14v4m-9-9h4m14 0h4"/>
                  <path d="M5.6 5.6l2.9 2.9m7 7l2.9 2.9m0-12.8l-2.9 2.9m-7 7l-2.9 2.9"/>
                </svg>
              </div>
              <h3 class="bento-title">Agent 智能编排</h3>
              <p class="bento-desc">多节点协作 · 策略规划 · 自动执行</p>
            </div>
            <!-- 模拟节点流 -->
            <div class="agent-preview">
              <div class="agent-node node-1">
                <span class="node-dot" style="--dot-color: #34D399" />提取信息
              </div>
              <div class="agent-line" />
              <div class="agent-node node-2">
                <span class="node-dot" style="--dot-color: #4F7CFF" />市场分析
              </div>
              <div class="agent-line" />
              <div class="agent-node node-3">
                <span class="node-dot" style="--dot-color: #FFB347" />策略生成
              </div>
              <div class="agent-pulse" />
            </div>
          </div>

          <!-- AI 绘图 -->
          <div class="bento-card bento-image reveal scroll-reveal" style="--delay: 0.3s">
            <div class="bento-card-glow" style="--glow-color: #FF6B9D" />
            <div class="bento-card-content">
              <div class="bento-icon" style="--icon-color: #FF6B9D">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <rect x="3" y="3" width="18" height="18" rx="2"/>
                  <circle cx="8.5" cy="8.5" r="1.5"/>
                  <polyline points="21 15 16 10 5 21"/>
                </svg>
              </div>
              <h3 class="bento-title">AI 图像创作</h3>
              <p class="bento-desc">文生图 · 风格化 · 营销海报</p>
            </div>
            <!-- 模拟色彩渐变画布 -->
            <div class="image-preview">
              <div class="color-swatch swatch-1" />
              <div class="color-swatch swatch-2" />
              <div class="color-swatch swatch-3" />
              <div class="color-swatch swatch-4" />
              <div class="image-frame">
                <div class="image-gradient" />
              </div>
            </div>
          </div>

          <!-- AI 视频 -->
          <div class="bento-card bento-video reveal scroll-reveal" style="--delay: 0.4s">
            <div class="bento-card-glow" style="--glow-color: #FFB347" />
            <div class="bento-card-content">
              <div class="bento-icon" style="--icon-color: #FFB347">
                <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <rect x="2" y="4" width="20" height="16" rx="2"/>
                  <polygon points="10 9 16 12 10 15" fill="currentColor" stroke="none"/>
                </svg>
              </div>
              <h3 class="bento-title">AI 视频生成</h3>
              <p class="bento-desc">智能视频 · 动态内容 · 多场景</p>
            </div>
            <!-- 模拟播放器 -->
            <div class="video-preview">
              <div class="video-screen">
                <div class="video-wave wave-1" />
                <div class="video-wave wave-2" />
                <div class="video-wave wave-3" />
              </div>
              <div class="video-timeline">
                <div class="timeline-progress" />
                <div class="timeline-dot" />
              </div>
            </div>
          </div>
        </div>
      </section>

      <!-- ==================== 技术栈 ==================== -->
      <section class="stack-section">
        <h2 class="section-heading reveal scroll-reveal">技术架构</h2>

        <div class="stack-visual reveal scroll-reveal" style="--delay: 0.15s">
          <div class="stack-layer">
            <span class="layer-label">前端</span>
            <div class="layer-tags">
              <span class="layer-tag" v-for="t in ['Vue 3', 'TypeScript', 'Pinia', 'Vite', 'ECharts']" :key="t">{{ t }}</span>
            </div>
          </div>
          <div class="stack-connector">
            <svg width="2" height="32" viewBox="0 0 2 32"><line x1="1" y1="0" x2="1" y2="32" stroke="rgba(79,124,255,0.2)" stroke-width="2" stroke-dasharray="4 4"/></svg>
          </div>
          <div class="stack-layer">
            <span class="layer-label">后端</span>
            <div class="layer-tags">
              <span class="layer-tag" v-for="t in ['Spring AI', 'MyBatis-Plus', 'Sa-Token', 'Spring Boot']" :key="t">{{ t }}</span>
            </div>
          </div>
          <div class="stack-connector">
            <svg width="2" height="32" viewBox="0 0 2 32"><line x1="1" y1="0" x2="1" y2="32" stroke="rgba(79,124,255,0.2)" stroke-width="2" stroke-dasharray="4 4"/></svg>
          </div>
          <div class="stack-layer">
            <span class="layer-label">AI / 数据</span>
            <div class="layer-tags">
              <span class="layer-tag" v-for="t in ['Milvus RAG', '火山引擎', 'Agent 编排', '向量检索']" :key="t">{{ t }}</span>
            </div>
          </div>
        </div>

        <div class="stack-footer reveal scroll-reveal" style="--delay: 0.3s">
          <div class="footer-line" />
          <p class="footer-text">毕业设计 · 2025</p>
          <p class="footer-sub">AI 驱动的智能矩阵营销平台</p>
        </div>
      </section>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { UserDropdown, AppSidebar } from '@/components'
import { useUserStore } from '@/stores'

const router = useRouter()
const userStore = useUserStore()
const mainRef = ref<HTMLElement | null>(null)

const memberInfo = computed(() => ({
  points: userStore.userPoints,
  badge: '普通会员'
}))

// 粒子
const particleStyle = (i: number) => {
  const size = 1 + Math.random() * 2.5
  const x = Math.random() * 100
  const y = Math.random() * 100
  const duration = 25 + Math.random() * 35
  const delay = Math.random() * -60
  const hue = 200 + Math.random() * 50
  const lightness = 65 + Math.random() * 35
  return {
    width: `${size}px`,
    height: `${size}px`,
    left: `${x}%`,
    top: `${y}%`,
    '--drift-x': `${(Math.random() - 0.5) * 150}px`,
    '--drift-y': `${(Math.random() - 0.5) * 150}px`,
    animationDuration: `${duration}s`,
    animationDelay: `${delay}s`,
    background: `hsl(${hue}, 60%, ${lightness}%)`,
    opacity: 0.2 + Math.random() * 0.5
  }
}

// 简介文案
const introLines = [
  { segments: [{ text: '基于 ' }, { text: 'Spring AI', highlight: true }, { text: ' + ' }, { text: 'Vue 3', highlight: true }, { text: ' 构建的' }] },
  { segments: [{ text: '智能营销解决方案平台。' }] },
  { segments: [{ text: '' }] },
  { segments: [{ text: '融合大语言模型对话、' }, { text: 'Agent', highlight: true }, { text: ' 智能体编排、' }] },
  { segments: [{ text: 'AI 图像生成', highlight: true }, { text: '与' }, { text: '视频创作', highlight: true }, { text: '四大核心能力，' }] },
  { segments: [{ text: '为营销从业者提供从策略到执行的' }] },
  { segments: [{ text: '全链路 ', highlight: false }, { text: 'AI 赋能', highlight: true }, { text: '。' }] }
]

// IntersectionObserver
let observer: IntersectionObserver | null = null

onMounted(async () => {
  setTimeout(() => {
    document.querySelectorAll('.hero-fade').forEach(el => el.classList.add('revealed'))
  }, 100)

  observer = new IntersectionObserver(
    (entries) => {
      entries.forEach(entry => {
        if (entry.isIntersecting) {
          entry.target.classList.add('revealed')
          observer?.unobserve(entry.target)
        }
      })
    },
    { threshold: 0.1 }
  )
  document.querySelectorAll('.scroll-reveal').forEach(el => observer?.observe(el))

  if (userStore.isLoggedIn) {
    await userStore.getPointsInfo()
  }
})

onUnmounted(() => {
  observer?.disconnect()
})
</script>

<style scoped>
@import url('https://fonts.googleapis.com/css2?family=Outfit:wght@300;400;500;600;700&display=swap');

/* ==================== 变量 ==================== */
.home-container {
  --bg-deep: #050510;
  --accent: #4F7CFF;
  --accent-glow: rgba(79, 124, 255, 0.15);
  --text-primary: #E8EAFF;
  --text-secondary: #C8CAE0;
  --text-muted: #888DA0;
  --text-dim: #4A4E63;
  --border-subtle: rgba(255, 255, 255, 0.04);
  --card-bg: rgba(255, 255, 255, 0.02);
  --card-border: rgba(255, 255, 255, 0.06);
  --font-display: 'Outfit', sans-serif;
  --font-body: -apple-system, 'PingFang SC', 'Noto Sans SC', 'Microsoft YaHei', sans-serif;
  --font-mono: 'SF Mono', 'JetBrains Mono', 'Fira Code', monospace;
  --ease: cubic-bezier(0.16, 1, 0.3, 1);
}

/* ==================== 布局 ==================== */
.home-container {
  display: flex;
  height: 100vh;
  background: var(--bg-deep);
  color: var(--text-primary);
  font-family: var(--font-body);
}

.main-content {
  flex: 1;
  overflow-y: auto;
  scroll-behavior: smooth;
}

.header {
  position: sticky;
  top: 0;
  z-index: 10;
  display: flex;
  justify-content: flex-end;
  padding: 20px 40px;
}

/* ==================== 动画基础 ==================== */
.reveal {
  opacity: 0;
  transform: translateY(28px);
  transition: opacity 0.8s var(--ease), transform 0.8s var(--ease);
  transition-delay: var(--delay, 0s);
}
.reveal.revealed {
  opacity: 1;
  transform: translateY(0);
}

.section-heading {
  font-size: 13px;
  font-weight: 500;
  color: var(--text-dim);
  letter-spacing: 0.3em;
  text-align: center;
  margin: 0 0 48px;
  text-transform: uppercase;
}

/* ==================== Hero ==================== */
.hero-section {
  position: relative;
  min-height: calc(100vh - 72px);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  overflow: hidden;
}

/* 粒子 */
.particles { position: absolute; inset: 0; pointer-events: none; }
.particle {
  position: absolute;
  border-radius: 50%;
  animation: drift linear infinite;
}
@keyframes drift {
  0%, 100% { transform: translate(0, 0); }
  25% { transform: translate(var(--drift-x), calc(var(--drift-y) * -0.6)); }
  50% { transform: translate(calc(var(--drift-x) * -0.7), var(--drift-y)); }
  75% { transform: translate(calc(var(--drift-x) * 0.4), calc(var(--drift-y) * -0.3)); }
}

/* 网格 */
.hero-grid {
  position: absolute;
  inset: 0;
  background-image:
    linear-gradient(rgba(79, 124, 255, 0.015) 1px, transparent 1px),
    linear-gradient(90deg, rgba(79, 124, 255, 0.015) 1px, transparent 1px);
  background-size: 80px 80px;
  mask-image: radial-gradient(ellipse 60% 50% at 50% 50%, black 20%, transparent 70%);
  -webkit-mask-image: radial-gradient(ellipse 60% 50% at 50% 50%, black 20%, transparent 70%);
  pointer-events: none;
}

/* 中心光球 */
.hero-orb {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 400px;
  height: 400px;
  pointer-events: none;
}

.orb-core {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 8px;
  height: 8px;
  transform: translate(-50%, -50%);
  background: var(--accent);
  border-radius: 50%;
  box-shadow: 0 0 40px 10px rgba(79, 124, 255, 0.3), 0 0 80px 30px rgba(79, 124, 255, 0.1);
}

.orb-ring {
  position: absolute;
  top: 50%;
  left: 50%;
  border-radius: 50%;
  border: 1px solid rgba(79, 124, 255, 0.08);
  transform: translate(-50%, -50%);
  animation: pulse-ring 4s ease-in-out infinite;
}

.orb-ring-1 {
  width: 120px;
  height: 120px;
  animation-delay: 0s;
}

.orb-ring-2 {
  width: 220px;
  height: 220px;
  border-color: rgba(79, 124, 255, 0.05);
  animation-delay: 0.8s;
}

.orb-ring-3 {
  width: 340px;
  height: 340px;
  border-color: rgba(79, 124, 255, 0.03);
  animation-delay: 1.6s;
}

@keyframes pulse-ring {
  0%, 100% { transform: translate(-50%, -50%) scale(1); opacity: 1; }
  50% { transform: translate(-50%, -50%) scale(1.08); opacity: 0.5; }
}

.orb-glow {
  position: absolute;
  top: 50%;
  left: 50%;
  width: 500px;
  height: 500px;
  transform: translate(-50%, -50%);
  background: radial-gradient(circle, rgba(79, 124, 255, 0.06) 0%, rgba(79, 124, 255, 0.02) 30%, transparent 65%);
}

/* Hero 内容 */
.hero-content {
  text-align: center;
  z-index: 2;
  position: relative;
}

.hero-badge {
  display: inline-flex;
  align-items: center;
  gap: 8px;
  padding: 6px 16px;
  border-radius: 20px;
  border: 1px solid rgba(79, 124, 255, 0.2);
  background: rgba(79, 124, 255, 0.06);
  font-size: 12px;
  color: var(--accent);
  letter-spacing: 0.05em;
  margin-bottom: 28px;
}

.badge-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--accent);
  animation: badge-pulse 2s ease-in-out infinite;
}

@keyframes badge-pulse {
  0%, 100% { opacity: 1; box-shadow: 0 0 0 0 rgba(79, 124, 255, 0.4); }
  50% { opacity: 0.6; box-shadow: 0 0 0 6px rgba(79, 124, 255, 0); }
}

.hero-title {
  font-size: 52px;
  font-weight: 700;
  letter-spacing: 0.12em;
  margin: 0 0 18px;
  line-height: 1.2;
}

.title-line {
  background: linear-gradient(135deg, #E8EAFF 0%, #4F7CFF 50%, #34D399 100%);
  background-size: 200% 200%;
  -webkit-background-clip: text;
  background-clip: text;
  -webkit-text-fill-color: transparent;
  animation: gradient-shift 6s ease infinite;
}

@keyframes gradient-shift {
  0%, 100% { background-position: 0% 50%; }
  50% { background-position: 100% 50%; }
}

.hero-subtitle {
  font-family: var(--font-display);
  font-size: 18px;
  font-weight: 300;
  color: var(--text-muted);
  margin: 0 0 12px;
  letter-spacing: 0.06em;
}

.hero-slogan {
  font-size: 14px;
  color: var(--text-dim);
  margin: 0 0 36px;
  letter-spacing: 0.08em;
}

/* 能力标签 */
.hero-tags {
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
}

.hero-tag {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 6px 14px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  font-size: 12px;
  color: var(--tag-color);
  transition: all 0.3s;
}

.hero-tag:hover {
  background: rgba(255, 255, 255, 0.06);
  border-color: var(--tag-color);
  box-shadow: 0 0 20px color-mix(in srgb, var(--tag-color) 20%, transparent);
  transform: translateY(-2px);
}

.hero-tag svg {
  opacity: 0.8;
}

/* 滚动提示 */
.scroll-hint {
  position: absolute;
  bottom: 36px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  z-index: 1;
  animation: float-hint 2.5s ease-in-out infinite;
}
.scroll-text { font-size: 11px; color: var(--text-dim); letter-spacing: 0.12em; }
.scroll-arrow { color: var(--text-dim); }
@keyframes float-hint {
  0%, 100% { transform: translateY(0); }
  50% { transform: translateY(8px); }
}

/* ==================== 项目简介 ==================== */
.intro-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 70vh;
  padding: 80px 40px;
}

.intro-decoration {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 56px;
}

.intro-line-h {
  width: 60px;
  height: 1px;
  background: linear-gradient(90deg, transparent, rgba(79, 124, 255, 0.3), transparent);
}

.intro-diamond {
  width: 8px;
  height: 8px;
  background: var(--accent);
  transform: rotate(45deg);
  opacity: 0.6;
}

.intro-content { max-width: 640px; text-align: center; }

.intro-line {
  font-size: 21px;
  font-weight: 400;
  line-height: 2.0;
  color: var(--text-secondary);
  margin: 0;
  min-height: 1em;
}

.intro-highlight {
  color: var(--accent);
  font-weight: 500;
  position: relative;
}

.intro-highlight::after {
  content: '';
  position: absolute;
  bottom: 2px;
  left: 0;
  right: 0;
  height: 1px;
  background: linear-gradient(90deg, var(--accent), transparent);
  opacity: 0.3;
}

/* ==================== Bento Grid ==================== */
.bento-section {
  padding: 80px 40px;
}

.bento-grid {
  display: grid;
  grid-template-columns: 1fr 1.4fr;
  grid-template-rows: auto auto;
  gap: 16px;
  max-width: 900px;
  margin: 0 auto;
}

.bento-card {
  position: relative;
  border-radius: 20px;
  border: 1px solid var(--card-border);
  background: var(--card-bg);
  backdrop-filter: blur(20px);
  padding: 28px;
  overflow: hidden;
  cursor: pointer;
  transition: all 0.4s var(--ease);
  min-height: 220px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
}

.bento-card:hover {
  border-color: rgba(255, 255, 255, 0.12);
  transform: translateY(-4px);
  background: rgba(255, 255, 255, 0.04);
}

.bento-card-glow {
  position: absolute;
  top: -60px;
  right: -60px;
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, color-mix(in srgb, var(--glow-color) 8%, transparent), transparent 70%);
  pointer-events: none;
  transition: opacity 0.4s;
}

.bento-card:hover .bento-card-glow {
  opacity: 1.5;
}

.bento-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  background: color-mix(in srgb, var(--icon-color) 10%, transparent);
  border: 1px solid color-mix(in srgb, var(--icon-color) 20%, transparent);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--icon-color);
  margin-bottom: 16px;
}

.bento-title {
  font-size: 17px;
  font-weight: 600;
  margin: 0 0 6px;
  color: var(--text-primary);
}

.bento-desc {
  font-size: 13px;
  color: var(--text-muted);
  margin: 0;
}

/* --- 对话卡片预览 --- */
.chat-preview {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.chat-bubble {
  padding: 8px 14px;
  border-radius: 12px;
  font-size: 12px;
  max-width: 80%;
}

.chat-user {
  background: rgba(79, 124, 255, 0.12);
  color: #a0b8ff;
  align-self: flex-end;
  border-bottom-right-radius: 4px;
}

.chat-ai {
  background: rgba(255, 255, 255, 0.05);
  color: var(--text-muted);
  align-self: flex-start;
  border-bottom-left-radius: 4px;
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 10px 16px;
}

.typing-dot {
  width: 5px;
  height: 5px;
  background: var(--text-muted);
  border-radius: 50%;
  animation: typing-bounce 1.4s ease-in-out infinite;
}
.typing-dot:nth-child(2) { animation-delay: 0.2s; }
.typing-dot:nth-child(3) { animation-delay: 0.4s; }

@keyframes typing-bounce {
  0%, 60%, 100% { transform: translateY(0); opacity: 0.4; }
  30% { transform: translateY(-6px); opacity: 1; }
}

/* --- Agent 预览 --- */
.agent-preview {
  margin-top: 20px;
  display: flex;
  align-items: center;
  gap: 0;
  position: relative;
}

.agent-node {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 6px 12px;
  background: rgba(255, 255, 255, 0.04);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 8px;
  font-size: 11px;
  color: var(--text-muted);
  white-space: nowrap;
}

.node-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--dot-color);
  flex-shrink: 0;
}

.agent-line {
  width: 20px;
  height: 1px;
  background: linear-gradient(90deg, rgba(52, 211, 153, 0.3), rgba(79, 124, 255, 0.3));
  flex-shrink: 0;
}

.agent-pulse {
  position: absolute;
  left: 0;
  top: 50%;
  width: 6px;
  height: 6px;
  background: #34D399;
  border-radius: 50%;
  transform: translateY(-50%);
  animation: agent-flow 3s ease-in-out infinite;
  box-shadow: 0 0 8px rgba(52, 211, 153, 0.6);
}

@keyframes agent-flow {
  0% { left: 5%; opacity: 0; }
  10% { opacity: 1; }
  90% { opacity: 1; }
  100% { left: 92%; opacity: 0; }
}

/* --- 绘图预览 --- */
.image-preview {
  margin-top: 20px;
  display: flex;
  gap: 10px;
  align-items: flex-end;
}

.color-swatch {
  width: 16px;
  border-radius: 4px;
  animation: swatch-grow 3s ease-in-out infinite;
}

.swatch-1 { height: 32px; background: linear-gradient(180deg, #FF6B9D, #FF8A65); animation-delay: 0s; }
.swatch-2 { height: 48px; background: linear-gradient(180deg, #A78BFA, #6366F1); animation-delay: 0.3s; }
.swatch-3 { height: 40px; background: linear-gradient(180deg, #34D399, #059669); animation-delay: 0.6s; }
.swatch-4 { height: 24px; background: linear-gradient(180deg, #FFB347, #F59E0B); animation-delay: 0.9s; }

@keyframes swatch-grow {
  0%, 100% { transform: scaleY(1); }
  50% { transform: scaleY(1.3); }
}

.image-frame {
  flex: 1;
  height: 56px;
  border-radius: 8px;
  overflow: hidden;
  border: 1px solid rgba(255, 255, 255, 0.06);
}

.image-gradient {
  width: 300%;
  height: 100%;
  background: linear-gradient(90deg, #FF6B9D, #A78BFA, #4F7CFF, #34D399, #FFB347, #FF6B9D);
  animation: gradient-scroll 8s linear infinite;
}

@keyframes gradient-scroll {
  0% { transform: translateX(0); }
  100% { transform: translateX(-66.67%); }
}

/* --- 视频预览 --- */
.video-preview {
  margin-top: 20px;
}

.video-screen {
  height: 48px;
  border-radius: 8px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  overflow: hidden;
  display: flex;
  align-items: flex-end;
  gap: 2px;
  padding: 0 12px;
}

.video-wave {
  flex: 1;
  border-radius: 2px 2px 0 0;
  animation: wave-pulse 2s ease-in-out infinite;
}

.wave-1 { background: rgba(255, 179, 71, 0.3); height: 60%; animation-delay: 0s; }
.wave-2 { background: rgba(255, 179, 71, 0.5); height: 80%; animation-delay: 0.3s; }
.wave-3 { background: rgba(255, 179, 71, 0.2); height: 40%; animation-delay: 0.6s; }

@keyframes wave-pulse {
  0%, 100% { height: var(--h, 60%); }
  50% { height: calc(var(--h, 60%) * 0.4); }
}

.wave-1 { --h: 60%; }
.wave-2 { --h: 80%; }
.wave-3 { --h: 40%; }

.video-timeline {
  position: relative;
  height: 3px;
  background: rgba(255, 255, 255, 0.06);
  border-radius: 2px;
  margin-top: 10px;
  overflow: visible;
}

.timeline-progress {
  width: 40%;
  height: 100%;
  background: linear-gradient(90deg, #FFB347, #FF8A65);
  border-radius: 2px;
  animation: timeline-move 4s ease-in-out infinite;
}

.timeline-dot {
  position: absolute;
  top: 50%;
  left: 40%;
  width: 8px;
  height: 8px;
  background: #FFB347;
  border-radius: 50%;
  transform: translate(-50%, -50%);
  box-shadow: 0 0 8px rgba(255, 179, 71, 0.5);
  animation: timeline-move-dot 4s ease-in-out infinite;
}

@keyframes timeline-move {
  0%, 100% { width: 20%; }
  50% { width: 75%; }
}

@keyframes timeline-move-dot {
  0%, 100% { left: 20%; }
  50% { left: 75%; }
}

/* ==================== 技术栈 ==================== */
.stack-section {
  padding: 80px 40px 100px;
}

.stack-visual {
  max-width: 600px;
  margin: 0 auto 56px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 0;
}

.stack-layer {
  display: flex;
  align-items: center;
  gap: 20px;
  width: 100%;
  padding: 16px 0;
}

.layer-label {
  font-size: 11px;
  font-weight: 500;
  color: var(--text-dim);
  letter-spacing: 0.1em;
  min-width: 60px;
  text-align: right;
}

.layer-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.layer-tag {
  padding: 5px 12px;
  border-radius: 6px;
  font-family: var(--font-mono);
  font-size: 12px;
  color: var(--text-muted);
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.06);
  transition: all 0.25s;
  cursor: default;
}

.layer-tag:hover {
  color: var(--accent);
  border-color: rgba(79, 124, 255, 0.3);
  background: rgba(79, 124, 255, 0.06);
  box-shadow: 0 0 16px rgba(79, 124, 255, 0.1);
}

.stack-connector {
  display: flex;
  justify-content: center;
  padding-left: 80px;
}

.stack-footer {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.footer-line {
  width: 40px;
  height: 1px;
  background: var(--border-subtle);
  margin-bottom: 16px;
}

.footer-text {
  font-size: 13px;
  color: var(--text-dim);
  letter-spacing: 0.12em;
  margin: 0;
}

.footer-sub {
  font-size: 12px;
  color: var(--text-dim);
  margin: 0;
  opacity: 0.5;
}

/* ==================== 滚动条 ==================== */
.main-content::-webkit-scrollbar { width: 5px; }
.main-content::-webkit-scrollbar-track { background: transparent; }
.main-content::-webkit-scrollbar-thumb { background: rgba(255, 255, 255, 0.08); border-radius: 3px; }
.main-content::-webkit-scrollbar-thumb:hover { background: rgba(255, 255, 255, 0.15); }

/* ==================== 响应式 ==================== */
@media (max-width: 768px) {
  .header { padding: 16px 20px; }
  .hero-title { font-size: 34px; }
  .hero-subtitle { font-size: 15px; }
  .hero-tags { gap: 8px; }
  .hero-tag { padding: 5px 10px; font-size: 11px; }
  .intro-section { padding: 60px 24px; }
  .intro-line { font-size: 17px; }
  .bento-section { padding: 60px 20px; }
  .bento-grid { grid-template-columns: 1fr; }
  .bento-card { min-height: 180px; }
  .agent-preview { flex-wrap: wrap; gap: 6px; }
  .agent-line { display: none; }
  .stack-section { padding: 60px 20px 80px; }
  .stack-layer { flex-direction: column; align-items: flex-start; gap: 8px; }
  .layer-label { text-align: left; }
  .stack-connector { padding-left: 0; }
}
</style>
