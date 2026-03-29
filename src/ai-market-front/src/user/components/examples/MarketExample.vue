<template>
  <div class="market-container">
    <!-- 使用 AppSidebar 组件 -->
    <AppSidebar
      v-model="activeNav"
      :nav-items="navItems"
      :member-info="memberInfo"
      :actions="sidebarActions"
      @nav-click="handleNavClick"
    />

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 顶部标题区 -->
      <header class="header">
        <!-- 使用 UserAvatar 组件 -->
        <UserAvatar
          src="https://api.dicebear.com/7.x/avataaars/svg?seed=Felix"
          :size="48"
          clickable
          status="online"
          @click="handleAvatarClick"
        />
      </header>

      <!-- 标题和模式选择 -->
      <div class="hero-section">
        <h1 class="hero-title">
          开启你的
          <ModeSelector
            v-model="currentMode"
            :modes="modes"
            @change="handleModeChange"
          />
          即刻造梦！
        </h1>

        <!-- 使用 SearchBox 组件 -->
        <SearchBox
          v-model="searchQuery"
          placeholder="说说今天想做点什么"
          @search="handleSearch"
          @quick-action="handleQuickAction"
        />

        <!-- 使用 FilterTag 组件 -->
        <div class="filter-tags">
          <FilterTag
            v-for="filter in filters"
            :key="filter.id"
            :label="filter.label"
            :icon="filter.icon"
            :active="activeFilter === filter.id"
            @click="activeFilter = filter.id"
          />
          <div class="filter-more">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="6 9 12 15 18 9"/>
            </svg>
          </div>
        </div>
      </div>

      <!-- 使用 ToolCard 组件 -->
      <div class="cards-section">
        <ToolCard
          v-for="card in filteredCards"
          :key="card.id"
          :icon="card.icon"
          :icon-bg="card.iconBg"
          :title="card.title"
          :subtitle="card.subtitle"
          :version="card.version"
          :value="card"
          @click="handleCardClick"
        />
      </div>

      <!-- 使用 ContentTab 组件 -->
      <div class="content-tabs">
        <ContentTab
          v-for="tab in tabs"
          :key="tab.id"
          :label="tab.label"
          :active="activeTab === tab.id"
          :is-search="tab.isSearch"
          :search-placeholder="tab.searchPlaceholder"
          v-model:search-value="tabSearchValue"
          @click="activeTab = tab.id"
        />
      </div>
    </main>

    <!-- 使用 Dialog 组件示例 -->
    <Dialog
      v-model:show="showDialog"
      title="提示"
      @confirm="handleDialogConfirm"
    >
      <p>这是一个对话框示例内容</p>
    </Dialog>

    <!-- 使用 Dropdown 组件示例 -->
    <Dropdown
      :items="dropdownItems"
      v-model="dropdownValue"
      trigger-text="选择选项"
      @select="handleDropdownSelect"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, computed, h } from 'vue'
import {
  AppSidebar,
  SearchBox,
  ModeSelector,
  FilterTag,
  ToolCard,
  ContentTab,
  UserAvatar,
  Dialog,
  Dropdown
} from '../index'
import type { NavItem, DropdownItem, ModeOption } from '../index'

// 图标组件
const HomeIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z' }),
  h('polyline', { points: '9 22 9 12 15 12 15 22' })
])

const SparkleIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z' })
])

const FolderIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z' })
])

const GridIcon = () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: '3', y: '3', width: '7', height: '7' }),
  h('rect', { x: '14', y: '3', width: '7', height: '7' }),
  h('rect', { x: '14', y: '14', width: '7', height: '7' }),
  h('rect', { x: '3', y: '14', width: '7', height: '7' })
])

const AutoIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('circle', { cx: '12', cy: '12', r: '10' }),
  h('path', { d: 'M12 6v6l4 2' })
])

const SearchIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('circle', { cx: '11', cy: '11', r: '8' }),
  h('path', { d: 'm21 21-4.35-4.35' })
])

const PaletteIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('circle', { cx: '13.5', cy: '6.5', r: '.5' }),
  h('circle', { cx: '17.5', cy: '10.5', r: '.5' }),
  h('circle', { cx: '8.5', cy: '7.5', r: '.5' }),
  h('circle', { cx: '6.5', cy: '12.5', r: '.5' }),
  h('path', { d: 'M12 2C6.5 2 2 6.5 2 12s4.5 10 10 10c.926 0 1.648-.746 1.648-1.688 0-.437-.18-.835-.437-1.125-.29-.289-.438-.652-.438-1.125a1.64 1.64 0 0 1 1.668-1.668h1.996c3.051 0 5.555-2.503 5.555-5.554C21.965 6.012 17.461 2 12 2z' })
])

const CanvasIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: '3', y: '3', width: '18', height: '18', rx: '2' }),
  h('circle', { cx: '8.5', cy: '8.5', r: '1.5' }),
  h('polyline', { points: '21 15 16 10 5 21' })
])

const ImageIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: '3', y: '3', width: '18', height: '18', rx: '2', ry: '2' }),
  h('circle', { cx: '8.5', cy: '8.5', r: '1.5' }),
  h('polyline', { points: '21 15 16 10 5 21' })
])

const VideoIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('polygon', { points: '23 7 16 12 23 17 23 7' }),
  h('rect', { x: '1', y: '5', width: '15', height: '14', rx: '2', ry: '2' })
])

const UserIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2' }),
  h('circle', { cx: '12', cy: '7', r: '4' })
])

const MicIcon = () => h('svg', { width: 32, height: 32, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M12 1a3 3 0 0 0-3 3v8a3 3 0 0 0 6 0V4a3 3 0 0 0-3-3z' }),
  h('path', { d: 'M19 10v2a7 7 0 0 1-14 0v-2' }),
  h('line', { x1: '12', y1: '19', x2: '12', y2: '23' }),
  h('line', { x1: '8', y1: '23', x2: '16', y2: '23' })
])

// 导航菜单项
const navItems: NavItem[] = [
  { id: 'home', label: '灵感', icon: HomeIcon },
  { id: 'generate', label: '生成', icon: SparkleIcon },
  { id: 'assets', label: '资产', icon: FolderIcon },
  { id: 'canvas', label: '画布', icon: GridIcon }
]

// 会员信息
const memberInfo = {
  points: 80,
  badge: '1元会员'
}

// 侧边栏操作
const sidebarActions = {
  api: {
    title: 'API',
    icon: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('path', { d: 'M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5' })
    ]),
    onClick: () => console.log('API clicked')
  },
  settings: {
    title: 'Settings',
    icon: () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
      h('line', { x1: 3, y1: 12, x2: 21, y2: 12 }),
      h('line', { x1: 3, y1: 6, x2: 21, y2: 6 }),
      h('line', { x1: 3, y1: 18, x2: 21, y2: 18 })
    ]),
    onClick: () => console.log('Settings clicked')
  }
}

// 模式选项
const modes: ModeOption[] = [
  { label: 'Agent 模式', value: 'agent' },
  { label: '创作模式', value: 'creative' },
  { label: '对话模式', value: 'chat' }
]

// 筛选标签
const filters = [
  { id: 'agent', label: 'Agent模式', icon: null },
  { id: 'auto', label: '自动', icon: AutoIcon },
  { id: 'search', label: '灵感搜索', icon: SearchIcon },
  { id: 'creative', label: '创意设计', icon: PaletteIcon }
]

// 功能卡片
const cards = [
  {
    id: 1,
    title: '无限画布',
    subtitle: '灵感无界·自由创作',
    icon: CanvasIcon,
    iconBg: '#3B82F6',
    version: null,
    category: 'agent'
  },
  {
    id: 2,
    title: '图片生成',
    subtitle: '智能美学提升',
    icon: ImageIcon,
    iconBg: '#10B981',
    version: '4.1',
    category: 'auto'
  },
  {
    id: 3,
    title: '视频生成',
    subtitle: '支持音画同出',
    icon: VideoIcon,
    iconBg: '#3B82F6',
    version: '3.5 PRO',
    category: 'agent'
  },
  {
    id: 4,
    title: '数字人',
    subtitle: '大师模式',
    icon: UserIcon,
    iconBg: '#EF4444',
    version: null,
    category: 'search'
  },
  {
    id: 5,
    title: '配音生成',
    subtitle: '声临其境',
    icon: MicIcon,
    iconBg: '#F59E0B',
    version: null,
    category: 'creative'
  }
]

// 内容标签
const tabs = [
  { id: 'discover', label: '发现' },
  { id: 'short', label: '短片' },
  { id: 'activity', label: '活动' },
  { id: 'figure', label: '手办', isSearch: true, searchPlaceholder: '手办' }
]

// 下拉菜单项
const dropdownItems: DropdownItem[] = [
  { label: '选项一', value: '1' },
  { label: '选项二', value: '2' },
  { label: '选项三', value: '3' }
]

// 响应式数据
const activeNav = ref('home')
const activeFilter = ref('agent')
const activeTab = ref('discover')
const searchQuery = ref('')
const currentMode = ref('agent')
const tabSearchValue = ref('')
const showDialog = ref(false)
const dropdownValue = ref('1')

// 计算属性
const filteredCards = computed(() => {
  let result = cards

  if (activeFilter.value !== 'agent') {
    result = result.filter(card => card.category === activeFilter.value)
  }

  if (searchQuery.value) {
    const query = searchQuery.value.toLowerCase()
    result = result.filter(card =>
      card.title.toLowerCase().includes(query) ||
      card.subtitle.toLowerCase().includes(query)
    )
  }

  return result
})

// 方法
const handleNavClick = (item: NavItem) => {
  console.log('导航点击:', item)
}

const handleAvatarClick = () => {
  console.log('头像点击')
}

const handleModeChange = (mode: ModeOption) => {
  console.log('模式切换:', mode)
}

const handleSearch = (value: string) => {
  console.log('搜索:', value)
}

const handleQuickAction = () => {
  console.log('快速操作')
}

const handleCardClick = (card: typeof cards[0]) => {
  console.log('点击卡片:', card.title)
}

const handleDialogConfirm = () => {
  console.log('对话框确认')
  showDialog.value = false
}

const handleDropdownSelect = (item: DropdownItem) => {
  console.log('下拉选择:', item)
}
</script>

<style scoped>
.market-container {
  display: flex;
  height: 100vh;
  background: #0a0a0a;
  color: #fff;
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  padding: 0 40px 40px;
}

.header {
  display: flex;
  justify-content: flex-end;
  padding: 20px 0;
}

.hero-section {
  text-align: center;
  margin: 40px 0 60px;
}

.hero-title {
  font-size: 36px;
  font-weight: 700;
  margin-bottom: 32px;
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
}

.filter-tags {
  display: flex;
  gap: 12px;
  justify-content: center;
  flex-wrap: wrap;
}

.filter-more {
  display: flex;
  align-items: center;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  color: #999;
}

.filter-more:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.cards-section {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(280px, 1fr));
  gap: 20px;
  margin-bottom: 40px;
}

.content-tabs {
  display: flex;
  gap: 8px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
  padding-bottom: 16px;
}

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
</style>
