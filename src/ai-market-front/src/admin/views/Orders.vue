<template>
  <div class="admin-page">
    <div class="page-header">
      <div class="page-search">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/>
          <path d="m21 21-4.35-4.35"/>
        </svg>
        <input type="text" placeholder="搜索订单...">
      </div>
      <div class="filter-tabs">
        <button class="filter-tab active">全部</button>
        <button class="filter-tab">待支付</button>
        <button class="filter-tab">已完成</button>
        <button class="filter-tab">已退款</button>
      </div>
    </div>

    <div class="table-card">
      <table class="data-table">
        <thead>
          <tr>
            <th>订单号</th>
            <th>用户</th>
            <th>商品</th>
            <th>金额</th>
            <th>支付方式</th>
            <th>状态</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-for="order in orders" :key="order.id">
            <td>{{ order.id }}</td>
            <td>{{ order.user }}</td>
            <td>{{ order.product }}</td>
            <td>{{ order.amount }}</td>
            <td>{{ order.payment }}</td>
            <td>
              <span class="status-badge" :class="order.statusClass">{{ order.status }}</span>
            </td>
            <td>{{ order.createTime }}</td>
            <td>
              <button class="action-btn">查看详情</button>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination">
      <button class="page-btn">上一页</button>
      <span class="page-info">第 1 页，共 25 页</span>
      <button class="page-btn">下一页</button>
    </div>
  </div>
</template>

<script setup lang="ts">
const orders = [
  { id: '#ORD-20240215-001', user: '张三', product: 'AI 绘画月卡', amount: '¥99', payment: '微信支付', status: '已完成', statusClass: 'success', createTime: '2024-02-15 10:30' },
  { id: '#ORD-20240215-002', user: '李四', product: 'GPT-4 接口', amount: '¥199', payment: '支付宝', status: '处理中', statusClass: 'warning', createTime: '2024-02-15 10:25' },
  { id: '#ORD-20240215-003', user: '王五', product: '年度会员', amount: '¥999', payment: '微信支付', status: '待支付', statusClass: 'pending', createTime: '2024-02-15 10:18' },
  { id: '#ORD-20240215-004', user: '赵六', product: 'AI 写作助手', amount: '¥159', payment: '微信支付', status: '已完成', statusClass: 'success', createTime: '2024-02-15 10:05' },
  { id: '#ORD-20240215-005', user: '钱七', product: '月度会员', amount: '¥99', payment: '支付宝', status: '已退款', statusClass: 'danger', createTime: '2024-02-15 09:58' }
]
</script>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-search {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 320px;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.5);
}

.page-search input {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 14px;
}

.page-search input::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.filter-tabs {
  display: flex;
  gap: 8px;
}

.filter-tab {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.filter-tab:hover {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
}

.filter-tab.active {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border-color: transparent;
  color: #fff;
}

.table-card {
  padding: 24px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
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

.status-badge.danger {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
}

.action-btn {
  padding: 6px 12px;
  background: rgba(59, 130, 246, 0.15);
  border: none;
  border-radius: 6px;
  color: #3B82F6;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  background: rgba(59, 130, 246, 0.25);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 20px;
  padding: 16px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
}

.page-btn {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.page-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.page-info {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}
</style>
