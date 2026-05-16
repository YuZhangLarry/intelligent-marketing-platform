<template>
  <div class="dashboard">
    <!-- Loading -->
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <p>加载仪表盘数据中...</p>
    </div>

    <!-- Error -->
    <div v-else-if="error" class="error-state">
      <p>{{ error }}</p>
      <button class="retry-btn" @click="fetchData">重新加载</button>
    </div>

    <template v-else>
    <!-- Stats Cards -->
    <div class="stats-grid">
      <div v-for="stat in statsCards" :key="stat.label" class="stat-card">
        <div class="stat-icon" :style="{ background: stat.color }">
          <component :is="stat.icon" />
        </div>
        <div class="stat-info">
          <p class="stat-label">{{ stat.label }}</p>
          <h3 class="stat-value">{{ stat.value }}</h3>
          <p class="stat-change" :class="{ up: stat.change > 0, down: stat.change < 0, neutral: stat.change === 0 }">
            <svg v-if="stat.change > 0" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/>
              <polyline points="17 6 23 6 23 12"/>
            </svg>
            <svg v-else-if="stat.change < 0" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"/>
              <polyline points="17 18 23 18 23 12"/>
            </svg>
            <span>{{ stat.changeText }}</span>
          </p>
        </div>
      </div>
    </div>

      <!-- Charts Row -->
      <div class="charts-row">
        <div class="chart-card">
          <h3 class="chart-title">用户增长趋势（近7日）</h3>
          <div ref="userTrendChart" class="chart-container"></div>
        </div>

        <div class="chart-card">
          <h3 class="chart-title">Token消耗趋势（近7日）</h3>
          <div ref="tokenTrendChart" class="chart-container"></div>
        </div>
      </div>

      <!-- Second Charts Row -->
      <div class="charts-row">
        <div class="chart-card">
          <h3 class="chart-title">充值趋势（近7日）</h3>
          <div ref="rechargeTrendChart" class="chart-container"></div>
        </div>

        <div class="chart-card">
          <h3 class="chart-title">Bot使用分布</h3>
          <div ref="botUsageChart" class="chart-container"></div>
        </div>
      </div>

      <!-- Third Charts Row -->
      <div class="charts-row">
        <div class="chart-card">
          <h3 class="chart-title">资产类型分布</h3>
          <div ref="assetTypeChart" class="chart-container"></div>
        </div>

        <div class="chart-card">
          <h3 class="chart-title">积分来源分布</h3>
          <div ref="pointsSourceChart" class="chart-container"></div>
        </div>
      </div>

      <!-- Recent Activity Table -->
      <div class="table-card">
        <div class="table-header">
          <h3 class="table-title">热门Bot排行</h3>
        </div>
        <table class="data-table">
          <thead>
            <tr>
              <th>排名</th>
              <th>Bot名称</th>
              <th>使用次数</th>
              <th>占比</th>
            </tr>
          </thead>
          <tbody>
            <tr v-for="(bot, index) in topBots" :key="index">
              <td>
                <span class="rank-badge" :class="{ top3: index < 3 }">{{ index + 1 }}</span>
              </td>
              <td>{{ bot.name }}</td>
              <td>{{ formatNumber(bot.value) }}</td>
              <td>{{ bot.percentage.toFixed(1) }}%</td>
            </tr>
            <tr v-if="topBots.length === 0">
              <td colspan="4" class="empty-text">暂无数据</td>
            </tr>
          </tbody>
        </table>
      </div>
    </template>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed, h, nextTick } from 'vue'
import * as echarts from 'echarts'
import type { ECharts } from 'echarts'
import { adminDashboardApi } from '@/shared/api'
import type {
  DashboardStatsData,
  DashboardTrendData,
  DashboardDistributionData,
  TrendDataPoint,
  NameValueData
} from '@/shared/api'

// Icon components
const UsersIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('path', { d: 'M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2' }),
  h('circle', { cx: 9, cy: 7, r: 4 })
])

const DollarIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('line', { x1: 12, y1: 1, x2: 12, y2: 23 }),
  h('path', { d: 'M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6' })
])

const ActivityIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('polyline', { points: '22 12 18 12 15 21 9 3 6 12 2 12' })
])

const AssetIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('rect', { x: 3, y: 3, width: 7, height: 7 }),
  h('rect', { x: 14, y: 3, width: 7, height: 7 }),
  h('rect', { x: 14, y: 14, width: 7, height: 7 }),
  h('rect', { x: 3, y: 14, width: 7, height: 7 })
])

const MessageIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('path', { d: 'M21 15a2 2 0 01-2 2H7l-4 4V5a2 2 0 012-2h14a2 2 0 012 2z' })
])

const TokenIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('circle', { cx: 12, cy: 12, r: 10 }),
  h('path', { d: 'M12 6v6l4 2' })
])

// State
const loading = ref(true)
const error = ref<string | null>(null)

// Reactive data from API
const statsData = ref<DashboardStatsData | null>(null)
const trendData = ref<DashboardTrendData | null>(null)
const distributionData = ref<DashboardDistributionData | null>(null)

// Chart refs
const userTrendChart = ref<HTMLDivElement>()
const tokenTrendChart = ref<HTMLDivElement>()
const rechargeTrendChart = ref<HTMLDivElement>()
const botUsageChart = ref<HTMLDivElement>()
const assetTypeChart = ref<HTMLDivElement>()
const pointsSourceChart = ref<HTMLDivElement>()

// Chart instances
let charts: ECharts[] = []

// Computed stats cards
const statsCards = computed(() => {
  if (!statsData.value) return []

  const stats = statsData.value

  return [
    {
      label: '总用户数',
      value: formatNumber(stats.totalUsers),
      change: stats.userGrowthRate,
      changeText: `${stats.userGrowthRate >= 0 ? '+' : ''}${stats.userGrowthRate.toFixed(1)}%`,
      color: 'linear-gradient(135deg, #F59E0B, #EF4444)',
      icon: UsersIcon
    },
    {
      label: '今日新增',
      value: formatNumber(stats.todayNewUsers),
      change: null as number | null,
      changeText: '今日新增',
      color: 'linear-gradient(135deg, #3B82F6, #6366F1)',
      icon: UsersIcon
    },
    {
      label: '活跃用户',
      value: formatNumber(stats.activeUsers),
      change: null as number | null,
      changeText: 'DAU',
      color: 'linear-gradient(135deg, #10B981, #34D399)',
      icon: ActivityIcon
    },
    {
      label: '今日对话',
      value: formatNumber(stats.todayMessages),
      change: null as number | null,
      changeText: '今日消息',
      color: 'linear-gradient(135deg, #8B5CF6, #A78BFA)',
      icon: MessageIcon
    },
    {
      label: 'Token消耗',
      value: formatNumber(stats.todayTokens),
      change: stats.tokenGrowthRate,
      changeText: `${stats.tokenGrowthRate >= 0 ? '+' : ''}${stats.tokenGrowthRate.toFixed(1)}%`,
      color: 'linear-gradient(135deg, #EC4899, #F472B6)',
      icon: TokenIcon
    },
    {
      label: '今日生成',
      value: formatNumber(stats.todayAssets),
      change: null as number | null,
      changeText: '资产数量',
      color: 'linear-gradient(135deg, #14B8A6, #2DD4BF)',
      icon: AssetIcon
    },
    {
      label: '今日充值',
      value: `¥${stats.todayRecharge.toFixed(2)}`,
      change: stats.rechargeGrowthRate,
      changeText: `${stats.rechargeGrowthRate >= 0 ? '+' : ''}${stats.rechargeGrowthRate.toFixed(1)}%`,
      color: 'linear-gradient(135deg, #F97316, #FB923C)',
      icon: DollarIcon
    },
    {
      label: '用户增长率',
      value: `${stats.userGrowthRate >= 0 ? '+' : ''}${stats.userGrowthRate.toFixed(1)}%`,
      change: null as number | null,
      changeText: '较昨日',
      color: 'linear-gradient(135deg, #6366F1, #8B5CF6)',
      icon: ActivityIcon
    }
  ]
})

const topBots = computed((): NameValueData[] => {
  return distributionData.value?.botUsage?.slice(0, 5) || []
})

// Format number
function formatNumber(num: number): string {
  if (num >= 10000) {
    return (num / 10000).toFixed(1) + 'w'
  } else if (num >= 1000) {
    return (num / 1000).toFixed(1) + 'k'
  }
  return num.toString()
}

// Initialize charts with real data
async function initCharts() {
  disposeCharts()

  const trend = trendData.value
  const distribution = distributionData.value

  if (!trend || !distribution) return

  // User trend chart
  if (userTrendChart.value) {
    const chart = echarts.init(userTrendChart.value)
    charts.push(chart)
    chart.setOption({
      grid: { top: 10, right: 10, bottom: 20, left: 40 },
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: trend.userTrend.map(d => d.date),
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
        axisLabel: { color: 'rgba(255,255,255,0.6)' }
      },
      yAxis: {
        type: 'value',
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
        axisLabel: { color: 'rgba(255,255,255,0.6)' },
        splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } }
      },
      series: [{
        data: trend.userTrend.map(d => d.value),
        type: 'line',
        smooth: true,
        lineStyle: { color: '#F59E0B', width: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(245, 158, 11, 0.3)' },
            { offset: 1, color: 'rgba(245, 158, 11, 0)' }
          ])
        }
      }]
    })
  }

  // Token trend chart
  if (tokenTrendChart.value) {
    const chart = echarts.init(tokenTrendChart.value)
    charts.push(chart)
    chart.setOption({
      grid: { top: 10, right: 10, bottom: 20, left: 40 },
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: trend.tokenTrend.map(d => d.date),
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
        axisLabel: { color: 'rgba(255,255,255,0.6)' }
      },
      yAxis: {
        type: 'value',
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
        axisLabel: { color: 'rgba(255,255,255,0.6)', formatter: (v: number) => (v / 1000).toFixed(0) + 'k' },
        splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } }
      },
      series: [{
        data: trend.tokenTrend.map(d => d.value),
        type: 'line',
        smooth: true,
        lineStyle: { color: '#EC4899', width: 2 },
        areaStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: 'rgba(236, 72, 153, 0.3)' },
            { offset: 1, color: 'rgba(236, 72, 153, 0)' }
          ])
        }
      }]
    })
  }

  // Recharge trend chart
  if (rechargeTrendChart.value) {
    const chart = echarts.init(rechargeTrendChart.value)
    charts.push(chart)
    chart.setOption({
      grid: { top: 10, right: 10, bottom: 20, left: 40 },
      tooltip: { trigger: 'axis' },
      xAxis: {
        type: 'category',
        data: trend.rechargeTrend.map(d => d.date),
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
        axisLabel: { color: 'rgba(255,255,255,0.6)' }
      },
      yAxis: {
        type: 'value',
        axisLine: { lineStyle: { color: 'rgba(255,255,255,0.1)' } },
        axisLabel: { color: 'rgba(255,255,255,0.6)', formatter: (v: number) => '¥' + (v / 100).toFixed(0) },
        splitLine: { lineStyle: { color: 'rgba(255,255,255,0.05)' } }
      },
      series: [{
        data: trend.rechargeTrend.map(d => d.value),
        type: 'bar',
        itemStyle: {
          color: new echarts.graphic.LinearGradient(0, 0, 0, 1, [
            { offset: 0, color: '#F97316' },
            { offset: 1, color: '#FB923C' }
          ]),
          borderRadius: [4, 4, 0, 0]
        }
      }]
    })
  }

  // Bot usage chart
  if (botUsageChart.value) {
    const chart = echarts.init(botUsageChart.value)
    charts.push(chart)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      series: [{
        type: 'pie',
        radius: ['40%', '70%'],
        center: ['50%', '50%'],
        data: distribution.botUsage.map(d => ({ name: d.name, value: d.value })),
        label: { color: 'rgba(255,255,255,0.7)' },
        labelLine: { lineStyle: { color: 'rgba(255,255,255,0.2)' } },
        itemStyle: { borderRadius: 4, borderColor: '#1a1a2e', borderWidth: 2 }
      }]
    })
  }

  // Asset type chart
  if (assetTypeChart.value) {
    const chart = echarts.init(assetTypeChart.value)
    charts.push(chart)
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      series: [{
        type: 'pie',
        radius: '60%',
        center: ['50%', '50%'],
        data: distribution.assetType.map(d => ({ name: d.name, value: d.value })),
        label: { color: 'rgba(255,255,255,0.7)' },
        labelLine: { lineStyle: { color: 'rgba(255,255,255,0.2)' } },
        itemStyle: { borderRadius: 4, borderColor: '#1a1a2e', borderWidth: 2 }
      }]
    })
  }

  // Points source chart
  if (pointsSourceChart.value) {
    const chart = echarts.init(pointsSourceChart.value)
    charts.push(chart)
    const colors = ['#F59E0B', '#10B981', '#3B82F6', '#8B5CF6', '#EC4899']
    chart.setOption({
      tooltip: { trigger: 'item', formatter: '{b}: {c} ({d}%)' },
      series: [{
        type: 'pie',
        radius: ['50%', '70%'],
        center: ['50%', '50%'],
        data: distribution.pointsSource.filter(d => d.value > 0).map((d, i) => ({
          name: d.name,
          value: d.value,
          itemStyle: { color: colors[i % colors.length] }
        })),
        label: { color: 'rgba(255,255,255,0.7)' },
        labelLine: { lineStyle: { color: 'rgba(255,255,255,0.2)' } },
        itemStyle: { borderRadius: 4, borderColor: '#1a1a2e', borderWidth: 2 }
      }]
    })
  }
}

// Dispose charts
function disposeCharts() {
  charts.forEach(chart => chart.dispose())
  charts = []
}

// Handle resize
function handleResize() {
  charts.forEach(chart => chart.resize())
}

// Fetch dashboard data
async function fetchData() {
  loading.value = true
  error.value = null

  try {
    const overviewRes = await adminDashboardApi.getOverview()
    const data = overviewRes.data

    if (data && data.stats) {
      statsData.value = data.stats
      trendData.value = data.trendData
      distributionData.value = data.distributionData
    }

    await nextTick()
    initCharts()
  } catch (e: any) {
    error.value = e?.message || '加载仪表盘数据失败'
    console.error('Dashboard fetch error:', e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
  window.addEventListener('resize', handleResize)
})

onUnmounted(() => {
  disposeCharts()
  window.removeEventListener('resize', handleResize)
})
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: 24px;
}

/* Stats Grid */
.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.stat-card {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
}

.stat-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 12px;
  color: #fff;
}

.stat-info {
  flex: 1;
}

.stat-label {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 4px;
}

.stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 4px;
}

.stat-change {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
}

.stat-change.up {
  color: #10B981;
}

.stat-change.down {
  color: #EF4444;
}

.stat-change.neutral {
  color: rgba(255, 255, 255, 0.5);
}

/* Charts Row */
.charts-row {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 20px;
}

.chart-card {
  padding: 24px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
}

.chart-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 16px;
}

.chart-container {
  height: 250px;
}

/* Table Card */
.table-card {
  padding: 24px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
}

.table-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.table-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th {
  padding: 12px 16px;
  text-align: left;
  font-size: 12px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.5);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.data-table td {
  padding: 16px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  border-bottom: 1px solid rgba(255, 255, 255, 0.03);
}

.data-table tr:last-child td {
  border-bottom: none;
}

.rank-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 24px;
  height: 24px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.7);
  font-size: 12px;
  font-weight: 500;
}

.rank-badge.top3 {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  color: #fff;
}

.empty-text {
  text-align: center;
  color: rgba(255, 255, 255, 0.3);
  padding: 20px;
}

@media (max-width: 1200px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .charts-row {
    grid-template-columns: 1fr;
  }
}

/* Loading & Error states */
.loading-state, .error-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 400px;
  color: rgba(255, 255, 255, 0.6);
  gap: 16px;
}

.spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #3B82F6;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.retry-btn {
  padding: 8px 20px;
  background: linear-gradient(135deg, #3B82F6, #6366F1);
  border: none;
  border-radius: 8px;
  color: #fff;
  cursor: pointer;
  font-size: 14px;
}
</style>
