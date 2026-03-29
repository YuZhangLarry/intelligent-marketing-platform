<template>
  <div class="dashboard">
    <!-- Stats Cards -->
    <div class="stats-grid">
      <div v-for="stat in stats" :key="stat.label" class="stat-card">
        <div class="stat-icon" :style="{ background: stat.color }">
          <component :is="stat.icon" />
        </div>
        <div class="stat-info">
          <p class="stat-label">{{ stat.label }}</p>
          <h3 class="stat-value">{{ stat.value }}</h3>
          <p class="stat-change" :class="{ up: stat.change > 0, down: stat.change < 0 }">
            <svg v-if="stat.change > 0" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/>
              <polyline points="17 6 23 6 23 12"/>
            </svg>
            <svg v-else width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"/>
              <polyline points="17 18 23 18 23 12"/>
            </svg>
            {{ Math.abs(stat.change) }}%
          </p>
        </div>
      </div>
    </div>

    <!-- Charts Row -->
    <div class="charts-row">
      <div class="chart-card">
        <h3 class="chart-title">访问趋势</h3>
        <div class="chart-placeholder">
          <svg viewBox="0 0 400 200" class="chart-svg">
            <defs>
              <linearGradient id="chartGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                <stop offset="0%" stop-color="#F59E0B" stop-opacity="0.3"/>
                <stop offset="100%" stop-color="#F59E0B" stop-opacity="0"/>
              </linearGradient>
            </defs>
            <path
              d="M0 150 Q50 120 100 130 T200 100 T300 80 T400 60 L400 200 L0 200 Z"
              fill="url(#chartGradient)"
            />
            <path
              d="M0 150 Q50 120 100 130 T200 100 T300 80 T400 60"
              fill="none"
              stroke="#F59E0B"
              stroke-width="2"
            />
          </svg>
        </div>
      </div>

      <div class="chart-card">
        <h3 class="chart-title">收入统计</h3>
        <div class="chart-placeholder">
          <svg viewBox="0 0 400 200" class="chart-svg">
            <defs>
              <linearGradient id="barGradient" x1="0%" y1="0%" x2="0%" y2="100%">
                <stop offset="0%" stop-color="#EF4444"/>
                <stop offset="100%" stop-color="#F59E0B"/>
              </linearGradient>
            </defs>
            <rect x="30" y="80" width="30" height="100" rx="4" fill="url(#barGradient)"/>
            <rect x="90" y="60" width="30" height="120" rx="4" fill="url(#barGradient)"/>
            <rect x="150" y="90" width="30" height="90" rx="4" fill="url(#barGradient)"/>
            <rect x="210" y="50" width="30" height="130" rx="4" fill="url(#barGradient)"/>
            <rect x="270" y="70" width="30" height="110" rx="4" fill="url(#barGradient)"/>
            <rect x="330" y="40" width="30" height="140" rx="4" fill="url(#barGradient)"/>
          </svg>
        </div>
      </div>
    </div>

    <!-- Recent Orders -->
    <div class="table-card">
      <div class="table-header">
        <h3 class="table-title">最近订单</h3>
        <button class="view-all-btn">查看全部</button>
      </div>
      <table class="data-table">
        <thead>
          <tr>
            <th>订单号</th>
            <th>用户</th>
            <th>商品</th>
            <th>金额</th>
            <th>状态</th>
            <th>时间</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="order in orders" :key="order.id">
            <td>{{ order.id }}</td>
            <td>{{ order.user }}</td>
            <td>{{ order.product }}</td>
            <td>{{ order.amount }}</td>
            <td>
              <span class="status-badge" :class="order.statusClass">{{ order.status }}</span>
            </td>
            <td>{{ order.time }}</td>
          </tr>
        </tbody>
      </table>
    </div>
  </div>
</template>

<script setup lang="ts">
import { h } from 'vue'

// Icon components using h function
const UsersIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M17 21v-2a4 4 0 00-4-4H5a4 4 0 00-4 4v2' }),
  h('circle', { cx: 9, cy: 7, r: 4 })
])

const DollarIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('line', { x1: 12, y1: 1, x2: 12, y2: 23 }),
  h('path', { d: 'M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6' })
])

const ActivityIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('polyline', { points: '22 12 18 12 15 21 9 3 6 12 2 12' })
])

const CartIcon = () => h('svg', { width: 20, height: 20, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('circle', { cx: 9, cy: 21, r: 1 }),
  h('circle', { cx: 20, cy: 21, r: 1 }),
  h('path', { d: 'M1 1h4l2.68 13.39a2 2 0 002 1.61h9.72a2 2 0 002-1.61L23 6H6' })
])

const stats = [
  {
    label: '总用户数',
    value: '12,845',
    change: 12.5,
    color: 'linear-gradient(135deg, #F59E0B, #EF4444)',
    icon: UsersIcon
  },
  {
    label: '今日收入',
    value: '¥32,450',
    change: 8.2,
    color: 'linear-gradient(135deg, #10B981, #34D399)',
    icon: DollarIcon
  },
  {
    label: '活跃用户',
    value: '3,428',
    change: -2.4,
    color: 'linear-gradient(135deg, #3B82F6, #6366F1)',
    icon: ActivityIcon
  },
  {
    label: '总订单数',
    value: '8,942',
    change: 5.8,
    color: 'linear-gradient(135deg, #8B5CF6, #A78BFA)',
    icon: CartIcon
  }
]

const orders = [
  { id: '#ORD-001', user: '张三', product: 'AI 绘画套餐', amount: '¥299', status: '已完成', statusClass: 'success', time: '10:30' },
  { id: '#ORD-002', user: '李四', product: 'GPT-4 接口', amount: '¥199', status: '处理中', statusClass: 'warning', time: '10:25' },
  { id: '#ORD-003', user: '王五', product: '月度会员', amount: '¥99', status: '已完成', statusClass: 'success', time: '10:18' },
  { id: '#ORD-004', user: '赵六', product: 'AI 写作助手', amount: '¥159', status: '待支付', statusClass: 'pending', time: '10:05' },
  { id: '#ORD-005', user: '钱七', product: '年度会员', amount: '¥999', status: '已完成', statusClass: 'success', time: '09:58' }
]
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
  font-size: 24px;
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
  margin-bottom: 20px;
}

.chart-placeholder {
  height: 200px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.chart-svg {
  width: 100%;
  height: 100%;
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

.view-all-btn {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.view-all-btn:hover {
  background: rgba(255, 255, 255, 0.1);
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

.status-badge {
  display: inline-flex;
  align-items: center;
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.success {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.status-badge.warning {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.status-badge.pending {
  background: rgba(107, 114, 128, 0.15);
  color: #9CA3AF;
}
</style>
