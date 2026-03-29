<template>
  <div class="competitor-page">
    <AppSidebar
      v-model="activeNav"
      :nav-items="navItems"
      :member-info="memberInfo"
      @nav-click="handleNavClick"
      @recharge="router.push('/recharge')"
    />

    <main class="main-content">
      <header class="header">
        <UserDropdown />
      </header>

      <div class="content-wrapper">
        <!-- 页面标题 -->
        <div class="page-header">
          <div class="header-left">
            <h1 class="page-title">竞品分析</h1>
            <p class="page-subtitle">监控竞品动态，洞察行业趋势</p>
          </div>
          <div class="header-actions">
            <button class="btn-secondary" @click="showAddDialog = true">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="12" y1="5" x2="12" y2="19"/>
                <line x1="5" y1="12" x2="19" y2="12"/>
              </svg>
              添加竞品
            </button>
            <button class="btn-primary" @click="exportReport">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                <polyline points="7 10 12 15 17 10"/>
                <line x1="12" y1="15" x2="12" y2="3"/>
              </svg>
              导出报告
            </button>
          </div>
        </div>

        <!-- 统计概览卡片 -->
        <div class="stats-overview">
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(59, 130, 246, 0.2)">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                <circle cx="9" cy="7" r="4"/>
                <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
              </svg>
            </div>
            <div class="stat-content">
              <span class="stat-value">{{ competitors.length }}</span>
              <span class="stat-label">监控竞品</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(16, 185, 129, 0.2)">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="22 12 18 12 15 21 9 3 6 12 2 12"/>
              </svg>
            </div>
            <div class="stat-content">
              <span class="stat-value">1,234</span>
              <span class="stat-label">今日内容</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(245, 158, 11, 0.2)">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/>
              </svg>
            </div>
            <div class="stat-content">
              <span class="stat-value">8</span>
              <span class="stat-label">热点话题</span>
            </div>
          </div>
          <div class="stat-card">
            <div class="stat-icon" style="background: rgba(139, 92, 246, 0.2)">
              <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="12" cy="12" r="10"/>
                <polyline points="12 6 12 12 16 14"/>
              </svg>
            </div>
            <div class="stat-content">
              <span class="stat-value">实时</span>
              <span class="stat-label">更新频率</span>
            </div>
          </div>
        </div>

        <!-- 标签页 -->
        <div class="tabs-section">
          <div
            v-for="tab in tabs"
            :key="tab.id"
            :class="['tab-item', { active: activeTab === tab.id }]"
            @click="activeTab = tab.id"
          >
            <component :is="tab.icon" class="tab-icon" />
            <span>{{ tab.label }}</span>
            <span v-if="tab.count" class="tab-count">{{ tab.count }}</span>
          </div>
        </div>

        <!-- 竞品列表 Tab -->
        <div v-show="activeTab === 'competitors'" class="tab-content">
          <!-- 搜索和筛选 -->
          <div class="filter-bar">
            <div class="search-input">
              <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <circle cx="11" cy="11" r="8"/>
                <path d="m21 21-4.35-4.35"/>
              </svg>
              <input v-model="searchQuery" type="text" placeholder="搜索竞品名称或标签...">
            </div>
            <div class="filter-tags">
              <span
                v-for="tag in filterTags"
                :key="tag"
                :class="['filter-tag', { active: selectedTag === tag }]"
                @click="selectedTag = tag"
              >
                {{ tag }}
              </span>
            </div>
          </div>

          <!-- 竞品卡片网格 -->
          <div class="competitors-grid">
            <CompetitorCard
              v-for="competitor in filteredCompetitors"
              :key="competitor.id"
              :competitor="competitor"
              @analyze="analyzeCompetitor"
              @delete="deleteCompetitor"
            />
            <div
              v-if="filteredCompetitors.length === 0"
              class="empty-state"
            >
              <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
                <circle cx="11" cy="11" r="8"/>
                <path d="m21 21-4.35-4.35"/>
              </svg>
              <p>暂无竞品数据，点击上方按钮添加</p>
            </div>
          </div>
        </div>

        <!-- 数据对比 Tab -->
        <div v-show="activeTab === 'compare'" class="tab-content">
          <div class="compare-section">
            <!-- 对比指标选择 -->
            <div class="metrics-selector">
              <span
                v-for="metric in metrics"
                :key="metric.id"
                :class="['metric-btn', { active: selectedMetric === metric.id }]"
                @click="selectedMetric = metric.id"
              >
                {{ metric.label }}
              </span>
            </div>

            <!-- 对比图表区域 -->
            <div class="compare-chart">
              <CompareChart
                :competitors="competitors.slice(0, 5)"
                :metric="selectedMetric"
              />
            </div>

            <!-- 对比数据表格 -->
            <div class="compare-table">
              <table>
                <thead>
                  <tr>
                    <th>竞品</th>
                    <th>粉丝数</th>
                    <th>日均内容</th>
                    <th>平均互动</th>
                    <th>增长率</th>
                    <th>操作</th>
                  </tr>
                </thead>
                <tbody>
                  <tr v-for="comp in competitors" :key="comp.id">
                    <td class="competitor-name">
                      <img :src="comp.avatar" :alt="comp.name">
                      <span>{{ comp.name }}</span>
                    </td>
                    <td>{{ formatNumber(comp.followers) }}</td>
                    <td>{{ comp.dailyPosts }}</td>
                    <td>{{ formatNumber(comp.avgEngagement) }}</td>
                    <td :class="getGrowthClass(comp.growth)">
                      {{ comp.growth > 0 ? '+' : '' }}{{ comp.growth }}%
                    </td>
                    <td>
                      <button class="btn-sm" @click="analyzeCompetitor(comp)">分析</button>
                    </td>
                  </tr>
                </tbody>
              </table>
            </div>
          </div>
        </div>

        <!-- 热点追踪 Tab -->
        <div v-show="activeTab === 'trends'" class="tab-content">
          <div class="trends-section">
            <!-- 热点话题列表 -->
            <div class="hot-topics">
              <h3 class="section-title">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M13 2L3 14h9l-1 8 10-12h-9l1-8z"/>
                </svg>
                热点话题
              </h3>
              <div class="topics-list">
                <div
                  v-for="(topic, index) in hotTopics"
                  :key="topic.id"
                  class="topic-item"
                >
                  <span class="topic-rank" :class="`rank-${index + 1}`">{{ index + 1 }}</span>
                  <div class="topic-content">
                    <h4 class="topic-title">{{ topic.title }}</h4>
                    <p class="topic-desc">{{ topic.description }}</p>
                    <div class="topic-meta">
                      <span class="topic-heat">
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor">
                          <path d="M12 2C6.48 2 2 6.48 2 12s4.48 10 10 10 10-4.48 10-10S17.52 2 12 2zm-2 15l-5-5 1.41-1.41L10 14.17l7.59-7.59L19 8l-9 9z"/>
                        </svg>
                        {{ topic.heat }}
                      </span>
                      <span class="topic-trend" :class="topic.trendClass">
                        {{ topic.trend }}
                      </span>
                    </div>
                  </div>
                  <button class="btn-use-topic" @click="useTopic(topic)">
                    借势创作
                  </button>
                </div>
              </div>
            </div>

            <!-- 爆款内容拆解 -->
            <div class="viral-content">
              <h3 class="section-title">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
                </svg>
                爆款内容拆解
              </h3>
              <div class="viral-list">
                <div
                  v-for="item in viralContents"
                  :key="item.id"
                  class="viral-item"
                >
                  <div class="viral-preview" :style="{ background: item.preview }">
                    <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polygon points="5 3 19 12 5 21 5 3"/>
                    </svg>
                  </div>
                  <div class="viral-info">
                    <h4 class="viral-title">{{ item.title }}</h4>
                    <p class="viral-author">{{ item.author }}</p>
                    <div class="viral-stats">
                      <span>
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                          <path d="M20.84 4.61a5.5 5.5 0 0 0-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 0 0-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 0 0 0-7.78z"/>
                        </svg>
                        {{ item.likes }}
                      </span>
                      <span>
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                          <path d="M21 11.5a8.38 8.38 0 0 1-.9 3.8 8.5 8.5 0 0 1-7.6 4.7 8.38 8.38 0 0 1-3.8-.9L3 21l1.9-5.7a8.38 8.38 0 0 1-.9-3.8 8.5 8.5 0 0 1 4.7-7.6 8.38 8.38 0 0 1 3.8-.9h.5a8.48 8.48 0 0 1 8 8v.5z"/>
                        </svg>
                        {{ item.comments }}
                      </span>
                      <span>
                        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                          <path d="M18 13v6a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2V8a2 2 0 0 1 2-2h6"/>
                          <polyline points="15 3 21 3 21 9"/>
                          <line x1="10" y1="14" x2="21" y2="3"/>
                        </svg>
                        {{ item.shares }}
                      </span>
                    </div>
                  </div>
                  <button class="btn-analyze" @click="analyzeViral(item)">
                    AI拆解
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>

        <!-- 行业分析 Tab -->
        <div v-show="activeTab === 'industry'" class="tab-content">
          <div class="industry-section">
            <!-- 行业趋势图 -->
            <div class="trend-chart-container">
              <h3 class="section-title">行业趋势</h3>
              <TrendChart :data="industryTrendData" />
            </div>

            <!-- AI 分析建议 -->
            <div class="ai-analysis">
              <h3 class="section-title">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
                </svg>
                AI 洞察建议
              </h3>
              <div class="analysis-cards">
                <div
                  v-for="(insight, index) in aiInsights"
                  :key="index"
                  class="insight-card"
                >
                  <div class="insight-icon" :style="{ background: insight.color }">
                    <component :is="insight.icon" />
                  </div>
                  <div class="insight-content">
                    <h4>{{ insight.title }}</h4>
                    <p>{{ insight.description }}</p>
                  </div>
                  <button class="btn-apply" @click="applyInsight(insight)">
                    应用
                  </button>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- 添加竞品对话框 -->
    <AddCompetitorDialog
      v-model:show="showAddDialog"
      @add="handleAddCompetitor"
    />

    <!-- 竞品分析对话框 -->
    <CompetitorAnalysisDialog
      v-model:show="showAnalysisDialog"
      :competitor="selectedCompetitor"
    />

    <!-- 病毒内容分析对话框 -->
    <ViralAnalysisDialog
      v-model:show="showViralDialog"
      :content="selectedViral"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, h, type Component } from 'vue'
import { useRouter } from 'vue-router'
import { AppSidebar, UserDropdown } from '@/components'
import CompetitorCard from './competitor/CompetitorCard.vue'
import CompareChart from './competitor/CompareChart.vue'
import TrendChart from './competitor/TrendChart.vue'
import AddCompetitorDialog from './competitor/AddCompetitorDialog.vue'
import CompetitorAnalysisDialog from './competitor/CompetitorAnalysisDialog.vue'
import ViralAnalysisDialog from './competitor/ViralAnalysisDialog.vue'

const router = useRouter()

// 图标组件
const HomeLandingIcon: Component = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z' })
])

const HomeIcon: Component = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: '3', y: '11', width: '18', height: '10', rx: '2' }),
  h('circle', { cx: '12', cy: '5', r: '2' }),
  h('path', { d: 'M12 7v4' }),
  h('line', { x1: '8', y1: '16', x2: '8', y2: '16' }),
  h('line', { x1: '16', y1: '16', x2: '16', y2: '16' })
])

const SparkleIcon: Component = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z' })
])

const FolderIcon: Component = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z' })
])

const CompetitorIcon: Component = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2' }),
  h('circle', { cx: '9', cy: '7', r: '4' }),
  h('path', { d: 'M23 21v-2a4 4 0 0 0-3-3.87' }),
  h('path', { d: 'M16 3.13a4 4 0 0 1 0 7.75' })
])

const CompareIcon: Component = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('line', { x1: '18', y1: '20', x2: '18', y2: '10' }),
  h('line', { x1: '12', y1: '20', x2: '12', y2: '4' }),
  h('line', { x1: '6', y1: '20', x2: '6', y2: '14' })
])

const TrendIcon: Component = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('polyline', { points: '23 6 13.5 15.5 8.5 10.5 1 18' }),
  h('polyline', { points: '17 6 23 6 23 12' })
])

const IndustryIcon: Component = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: '2', y: '3', width: '20', height: '14', rx: '2' }),
  h('line', { x1: '8', y1: '21', x2: '16', y2: '21' }),
  h('line', { x1: '12', y1: '17', x2: '12', y2: '21' })
])

// 类型定义
interface Competitor {
  id: number
  name: string
  avatar: string
  platform: string
  followers: number
  dailyPosts: number
  avgEngagement: number
  growth: number
  tags: string[]
}

interface HotTopic {
  id: number
  title: string
  description: string
  heat: string
  trend: string
  trendClass: string
}

interface ViralContent {
  id: number
  title: string
  author: string
  likes: string
  comments: string
  shares: string
  preview: string
}

// 导航菜单
const navItems = [
  { id: 'landing', label: '首页', icon: HomeLandingIcon },
  { id: 'home', label: '灵感', icon: HomeIcon },
  { id: 'generate', label: '生成', icon: SparkleIcon },
  { id: 'assets', label: '资产', icon: FolderIcon },
  { id: 'competitor', label: '竞品', icon: CompetitorIcon }
]

// 会员信息
const memberInfo = {
  points: 80,
  badge: '1元会员'
}

// 标签页
const tabs = [
  { id: 'competitors', label: '竞品列表', icon: CompetitorIcon },
  { id: 'compare', label: '数据对比', icon: CompareIcon },
  { id: 'trends', label: '热点追踪', icon: TrendIcon },
  { id: 'industry', label: '行业分析', icon: IndustryIcon }
]

// 模拟数据 - 竞品列表
const competitors = ref<Competitor[]>([
  {
    id: 1,
    name: '某品牌官方',
    avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=brand1',
    platform: '小红书',
    followers: 125000,
    dailyPosts: 3.2,
    avgEngagement: 8500,
    growth: 12.5,
    tags: ['美妆', '护肤', '国货']
  },
  {
    id: 2,
    name: '竞品大号',
    avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=brand2',
    platform: '抖音',
    followers: 580000,
    dailyPosts: 2.5,
    avgEngagement: 32000,
    growth: 8.3,
    tags: ['电商', '直播', '带货']
  },
  {
    id: 3,
    name: '行业KOL',
    avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=brand3',
    platform: '公众号',
    followers: 89000,
    dailyPosts: 1.0,
    avgEngagement: 5200,
    growth: -2.1,
    tags: ['科技', '数码', '测评']
  },
  {
    id: 4,
    name: '新锐品牌',
    avatar: 'https://api.dicebear.com/7.x/avataaars/svg?seed=brand4',
    platform: '微博',
    followers: 234000,
    dailyPosts: 5.1,
    avgEngagement: 15000,
    growth: 23.8,
    tags: ['时尚', '潮流', '年轻']
  }
])

// 热点话题
const hotTopics = ref<HotTopic[]>([
  {
    id: 1,
    title: '春节营销',
    description: '年货节、团圆饭、新年愿望等节日主题',
    heat: '128万+',
    trend: '上升 156%',
    trendClass: 'up'
  },
  {
    id: 2,
    title: 'AI技术应用',
    description: 'AI绘画、AI写作、AI视频生成等',
    heat: '89万+',
    trend: '上升 89%',
    trendClass: 'up'
  },
  {
    id: 3,
    title: '可持续环保',
    description: '绿色生活、低碳环保、可持续时尚',
    heat: '67万+',
    trend: '上升 45%',
    trendClass: 'up'
  },
  {
    id: 4,
    title: '国潮复兴',
    description: '传统文化创新、国货品牌崛起',
    heat: '54万+',
    trend: '下降 12%',
    trendClass: 'down'
  },
  {
    id: 5,
    title: '户外露营',
    description: '精致露营、户外装备、自然体验',
    heat: '42万+',
    trend: '上升 23%',
    trendClass: 'up'
  }
])

// 爆款内容
const viralContents = ref<ViralContent[]>([
  {
    id: 1,
    title: '这款产品让我惊呆了！',
    author: '某品牌官方',
    likes: '12.5万',
    comments: '8,234',
    shares: '5,621',
    preview: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    id: 2,
    title: '终于找到了平替！',
    author: '美妆博主',
    likes: '8.9万',
    comments: '5,123',
    shares: '3,456',
    preview: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  },
  {
    id: 3,
    title: '沉浸式开箱视频',
    author: '数码达人',
    likes: '6.7万',
    comments: '2,891',
    shares: '1,234',
    preview: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  }
])

// 对比指标
const metrics = [
  { id: 'followers', label: '粉丝数' },
  { id: 'engagement', label: '互动率' },
  { id: 'posts', label: '发帖频率' },
  { id: 'growth', label: '增长率' }
]

// AI 洞察建议
const aiInsights = ref([
  {
    title: '内容形式建议',
    description: '竞品普遍采用短视频+图文组合形式，互动率提升30%',
    color: 'rgba(59, 130, 246, 0.2)',
    icon: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('rect', { x: '2', y: '2', width: '20', height: '20', rx: '5', ry: '5' }),
      h('path', { d: 'M16 11.37A4 4 0 1 1 12.63 8 4 4 0 0 1 16 11.37z' }),
      h('line', { x1: '17.5', y1: '6.5', x2: '17.51', y2: '6.5' })
    ])
  },
  {
    title: '发布时机优化',
    description: '建议在19:00-21:00发布，竞品此时段曝光量最高',
    color: 'rgba(16, 185, 129, 0.2)',
    icon: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('circle', { cx: '12', cy: '12', r: '10' }),
      h('polyline', { points: '12 6 12 12 16 14' })
    ])
  },
  {
    title: '话题借势机会',
    description: '「春节营销」话题热度上升156%，建议借势创作',
    color: 'rgba(245, 158, 11, 0.2)',
    icon: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('path', { d: 'M13 2L3 14h9l-1 8 10-12h-9l1-8z' })
    ])
  }
])

// 行业趋势数据
const industryTrendData = ref({
  labels: ['1月', '2月', '3月', '4月', '5月', '6月'],
  datasets: [
    { label: '行业平均', data: [65, 72, 78, 85, 92, 98], color: '#3B82F6' },
    { label: '您的表现', data: [45, 52, 58, 68, 75, 82], color: '#10B981' }
  ]
})

// 筛选标签
const filterTags = ['全部', '小红书', '抖音', '公众号', '微博']

// 状态
const activeNav = ref('competitor')
const activeTab = ref('competitors')
const searchQuery = ref('')
const selectedTag = ref('全部')
const selectedMetric = ref('followers')
const showAddDialog = ref(false)
const showAnalysisDialog = ref(false)
const showViralDialog = ref(false)
const selectedCompetitor = ref<Competitor | null>(null)
const selectedViral = ref<ViralContent | null>(null)

// 计算属性
const filteredCompetitors = computed(() => {
  let result = competitors.value

  // 按标签筛选
  if (selectedTag.value !== '全部') {
    result = result.filter(c => c.platform === selectedTag.value)
  }

  // 按搜索关键词筛选
  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(c =>
      c.name.toLowerCase().includes(query) ||
      c.tags.some(t => t.toLowerCase().includes(query))
    )
  }

  return result
})

// 方法
const handleNavClick = (item: { id: string }) => {
  if (item.id === 'landing') {
    router.push('/')
  } else if (item.id === 'home' || item.id === 'generate') {
    router.push('/market')
  } else if (item.id === 'assets') {
    router.push('/assets')
  }
}

const formatNumber = (num: number) => {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + '万'
  }
  return num.toLocaleString()
}

const getGrowthClass = (growth: number) => {
  if (growth > 0) return 'growth-up'
  if (growth < 0) return 'growth-down'
  return 'growth-flat'
}

const analyzeCompetitor = (competitor: Competitor) => {
  selectedCompetitor.value = competitor
  showAnalysisDialog.value = true
}

const deleteCompetitor = (id: number) => {
  if (confirm('确定要删除这个竞品监控吗？')) {
    competitors.value = competitors.value.filter(c => c.id !== id)
  }
}

const handleAddCompetitor = (data: { name: string; platform: string; url: string }) => {
  const newId = Math.max(...competitors.value.map(c => c.id)) + 1
  competitors.value.push({
    id: newId,
    name: data.name,
    avatar: `https://api.dicebear.com/7.x/avataaars/svg?seed=${newId}`,
    platform: data.platform,
    followers: 0,
    dailyPosts: 0,
    avgEngagement: 0,
    growth: 0,
    tags: []
  })
}

const analyzeViral = (content: ViralContent) => {
  selectedViral.value = content
  showViralDialog.value = true
}

const useTopic = (topic: HotTopic) => {
  router.push({ path: '/chat', query: { topic: topic.title } })
}

const applyInsight = (insight: typeof aiInsights.value[0]) => {
  router.push({ path: '/chat', query: { insight: insight.title } })
}

const exportReport = () => {
  alert('导出竞品分析报告...')
}
</script>

<style scoped>
.competitor-page {
  display: flex;
  height: 100vh;
  background: #0a0a0a;
  color: #fff;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif;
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
  flex-shrink: 0;
}

.content-wrapper {
  flex: 1;
  padding: 0 40px 40px;
  overflow-y: auto;
}

/* 页面标题 */
.page-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 32px;
}

.header-left .page-title {
  font-size: 28px;
  font-weight: 700;
  color: #fff;
  margin: 0 0 8px 0;
}

.page-subtitle {
  font-size: 14px;
  color: #999;
  margin: 0;
}

.header-actions {
  display: flex;
  gap: 12px;
}

.btn-secondary,
.btn-primary {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  border-radius: 12px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  border: none;
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: #fff;
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.2);
}

.btn-primary {
  background: #3B82F6;
  color: #fff;
}

.btn-primary:hover {
  background: #2563EB;
}

/* 统计概览 */
.stats-overview {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
  margin-bottom: 32px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.stat-content {
  display: flex;
  flex-direction: column;
}

.stat-value {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
}

.stat-label {
  font-size: 12px;
  color: #999;
}

/* 标签页 */
.tabs-section {
  display: flex;
  gap: 8px;
  margin-bottom: 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding-bottom: 16px;
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 20px;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  color: #999;
  font-size: 14px;
}

.tab-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
}

.tab-item.active {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.tab-icon {
  width: 18px;
  height: 18px;
}

.tab-count {
  background: rgba(255, 255, 255, 0.1);
  padding: 2px 8px;
  border-radius: 10px;
  font-size: 11px;
}

.tab-item.active .tab-count {
  background: rgba(59, 130, 246, 0.3);
}

/* 标签内容 */
.tab-content {
  animation: fadeIn 0.3s ease;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 筛选栏 */
.filter-bar {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 24px;
}

.search-input {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  width: 320px;
  color: #999;
}

.search-input input {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 14px;
}

.search-input input::placeholder {
  color: #666;
}

.filter-tags {
  display: flex;
  gap: 8px;
}

.filter-tag {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  font-size: 13px;
  color: #999;
  cursor: pointer;
  transition: all 0.3s;
}

.filter-tag:hover {
  border-color: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.filter-tag.active {
  background: #3B82F6;
  border-color: #3B82F6;
  color: #fff;
}

/* 竞品网格 */
.competitors-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
}

.empty-state {
  grid-column: 1 / -1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 80px 20px;
  color: #666;
}

.empty-state svg {
  margin-bottom: 16px;
  opacity: 0.5;
}

/* 对比区域 */
.compare-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.metrics-selector {
  display: flex;
  gap: 12px;
  justify-content: center;
}

.metric-btn {
  padding: 12px 24px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  font-size: 14px;
  color: #999;
  cursor: pointer;
  transition: all 0.3s;
}

.metric-btn:hover {
  border-color: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.metric-btn.active {
  background: #3B82F6;
  border-color: #3B82F6;
  color: #fff;
}

.compare-chart {
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 24px;
  min-height: 300px;
}

.compare-table {
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  overflow: hidden;
}

.compare-table table {
  width: 100%;
  border-collapse: collapse;
}

.compare-table th,
.compare-table td {
  padding: 16px 20px;
  text-align: left;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.compare-table th {
  font-size: 12px;
  font-weight: 600;
  color: #999;
  text-transform: uppercase;
}

.compare-table td {
  font-size: 14px;
  color: #fff;
}

.compare-table tr:last-child td {
  border-bottom: none;
}

.competitor-name {
  display: flex;
  align-items: center;
  gap: 12px;
}

.competitor-name img {
  width: 36px;
  height: 36px;
  border-radius: 50%;
}

.growth-up {
  color: #10B981;
}

.growth-down {
  color: #EF4444;
}

.growth-flat {
  color: #999;
}

.btn-sm {
  padding: 6px 12px;
  background: #3B82F6;
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-sm:hover {
  background: #2563EB;
}

/* 热点追踪 */
.trends-section {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 24px;
}

.section-title {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 20px;
}

.section-title svg {
  color: #3B82F6;
}

.hot-topics,
.viral-content {
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 24px;
}

.topics-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.topic-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  transition: all 0.3s;
}

.topic-item:hover {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.1);
}

.topic-rank {
  width: 32px;
  height: 32px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  font-size: 14px;
  background: rgba(255, 255, 255, 0.1);
  color: #999;
}

.topic-rank.rank-1 {
  background: linear-gradient(135deg, #FFD700 0%, #FFA500 100%);
  color: #000;
}

.topic-rank.rank-2 {
  background: linear-gradient(135deg, #C0C0C0 0%, #808080 100%);
  color: #000;
}

.topic-rank.rank-3 {
  background: linear-gradient(135deg, #CD7F32 0%, #8B4513 100%);
  color: #fff;
}

.topic-content {
  flex: 1;
}

.topic-title {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 4px 0;
}

.topic-desc {
  font-size: 12px;
  color: #999;
  margin: 0 0 8px 0;
}

.topic-meta {
  display: flex;
  gap: 16px;
  font-size: 12px;
}

.topic-heat {
  display: flex;
  align-items: center;
  gap: 4px;
  color: #fff;
}

.topic-trend {
  color: #10B981;
}

.topic-trend.down {
  color: #EF4444;
}

.btn-use-topic {
  padding: 8px 16px;
  background: #3B82F6;
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-use-topic:hover {
  background: #2563EB;
}

/* 病毒内容 */
.viral-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.viral-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  transition: all 0.3s;
}

.viral-item:hover {
  background: rgba(255, 255, 255, 0.05);
}

.viral-preview {
  width: 80px;
  height: 60px;
  border-radius: 8px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.viral-preview svg {
  color: rgba(255, 255, 255, 0.8);
}

.viral-info {
  flex: 1;
}

.viral-title {
  font-size: 14px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 4px 0;
}

.viral-author {
  font-size: 12px;
  color: #999;
  margin: 0 0 8px 0;
}

.viral-stats {
  display: flex;
  gap: 16px;
  font-size: 12px;
  color: #999;
}

.viral-stats span {
  display: flex;
  align-items: center;
  gap: 4px;
}

.btn-analyze {
  padding: 8px 16px;
  background: rgba(139, 92, 246, 0.2);
  border: 1px solid rgba(139, 92, 246, 0.4);
  border-radius: 10px;
  color: #A78BFA;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s;
  white-space: nowrap;
}

.btn-analyze:hover {
  background: rgba(139, 92, 246, 0.3);
}

/* 行业分析 */
.industry-section {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

.trend-chart-container {
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 24px;
}

.ai-analysis {
  background: rgba(255, 255, 255, 0.02);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 24px;
}

.analysis-cards {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.insight-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
}

.insight-icon {
  width: 48px;
  height: 48px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.insight-content {
  flex: 1;
}

.insight-content h4 {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 4px 0;
}

.insight-content p {
  font-size: 13px;
  color: #999;
  margin: 0;
}

.btn-apply {
  padding: 8px 16px;
  background: #3B82F6;
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s;
}

.btn-apply:hover {
  background: #2563EB;
}

/* 滚动条 */
.main-content::-webkit-scrollbar,
.content-wrapper::-webkit-scrollbar {
  width: 8px;
}

.main-content::-webkit-scrollbar-track,
.content-wrapper::-webkit-scrollbar-track {
  background: transparent;
}

.main-content::-webkit-scrollbar-thumb,
.content-wrapper::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 4px;
}

.main-content::-webkit-scrollbar-thumb:hover,
.content-wrapper::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.3);
}

/* 响应式 */
@media (max-width: 1024px) {
  .stats-overview {
    grid-template-columns: repeat(2, 1fr);
  }

  .trends-section {
    grid-template-columns: 1fr;
  }
}

@media (max-width: 768px) {
  .content-wrapper {
    padding: 0 20px 20px;
  }

  .page-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 16px;
  }

  .stats-overview {
    grid-template-columns: 1fr;
  }

  .competitors-grid {
    grid-template-columns: 1fr;
  }

  .filter-bar {
    flex-direction: column;
    align-items: stretch;
  }

  .search-input {
    width: 100%;
  }
}
</style>
