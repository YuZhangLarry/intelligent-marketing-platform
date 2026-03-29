import { h, type Component } from 'vue'

export interface NavItem {
  id: string
  label: string
  icon: Component
  path: string
}

// 图标组件
const HomeIcon: Component = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 1.5 }, [
  h('path', { d: 'M3 9l9-7 9 7v11a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2z' })
])

const MarketIcon: Component = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 1.5 }, [
  h('path', { d: 'M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z' })
])

const ChatIcon: Component = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 1.5 }, [
  h('rect', { x: '3', y: '11', width: '18', height: '10', rx: '2' }),
  h('circle', { cx: '12', cy: '5', r: '2' }),
  h('path', { d: 'M12 7v4' }),
  h('line', { x1: '8', y1: '16', x2: '8', y2: '16' }),
  h('line', { x1: '16', y1: '16', x2: '16', y2: '16' })
])

const AssetsIcon: Component = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 1.5 }, [
  h('path', { d: 'M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2-2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z' })
])

const PointsIcon: Component = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 1.5 }, [
  h('path', { d: 'M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z' })
])

const CompetitorIcon: Component = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 1.5 }, [
  h('path', { d: 'M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2' }),
  h('circle', { cx: '9', cy: '7', r: '4' }),
  h('path', { d: 'M23 21v-2a4 4 0 0 0-3-3.87' }),
  h('path', { d: 'M16 3.13a4 4 0 0 1 0 7.75' })
])

const CreateIcon: Component = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 1.5 }, [
  h('path', { d: 'M12 19l7-7 3 3-7-7-7 7-7-7 3 3 7-7z' }),
  h('circle', { cx: '12', cy: '12', r: '3' })
])

// 统一的侧边栏导航配置
export const sidebarNavItems: NavItem[] = [
  { id: 'home', label: '首页', icon: HomeIcon, path: '/' },
  { id: 'market', label: 'AI对话', icon: ChatIcon, path: '/market' },
  { id: 'create', label: 'AI创作', icon: CreateIcon, path: '/create' },
  { id: 'assets', label: '我的素材', icon: AssetsIcon, path: '/assets' },
  { id: 'points', label: '积分中心', icon: PointsIcon, path: '/points' },
  { id: 'competitor', label: '竞品分析', icon: CompetitorIcon, path: '/competitor' }
]

// 根据当前路径获取激活的导航ID
export function getActiveNavId(path: string): string {
  const activeItem = sidebarNavItems.find(item => item.path === path)
  if (activeItem) return activeItem.id

  return 'home'
}
