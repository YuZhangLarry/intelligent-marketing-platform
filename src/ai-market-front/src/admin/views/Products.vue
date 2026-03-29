<template>
  <div class="admin-page">
    <div class="page-header">
      <div class="page-search">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/>
          <path d="m21 21-4.35-4.35"/>
        </svg>
        <input type="text" placeholder="搜索商品...">
      </div>
      <button class="add-btn">添加商品</button>
    </div>

    <div class="products-grid">
      <div v-for="product in products" :key="product.id" class="product-card">
        <div class="product-image">
          <div class="product-placeholder">{{ product.name[0] }}</div>
        </div>
        <div class="product-info">
          <h4 class="product-name">{{ product.name }}</h4>
          <p class="product-desc">{{ product.desc }}</p>
          <div class="product-meta">
            <span class="product-price">{{ product.price }}</span>
            <span class="product-sales">已售 {{ product.sales }}</span>
          </div>
          <div class="product-actions">
            <button class="action-btn edit">编辑</button>
            <button class="action-btn delete">下架</button>
          </div>
        </div>
      </div>
    </div>

    <div class="pagination">
      <button class="page-btn">上一页</button>
      <span class="page-info">第 1 页，共 3 页</span>
      <button class="page-btn">下一页</button>
    </div>
  </div>
</template>

<script setup lang="ts">
const products = [
  { id: 1, name: 'AI 绘画月卡', desc: 'Midjourney + SD 高质量绘图', price: '¥99/月', sales: 1248 },
  { id: 2, name: 'GPT-4 接口', desc: 'OpenAI GPT-4 API 接口服务', price: '¥199/月', sales: 892 },
  { id: 3, name: '年度会员', desc: '全平台 AI 工具无限使用', price: '¥999/年', sales: 456 },
  { id: 4, name: 'AI 写作助手', desc: '智能文案生成与润色', price: '¥159/月', sales: 623 },
  { id: 5, name: 'Claude Pro', desc: 'Anthropic Claude 对话服务', price: '¥129/月', sales: 345 },
  { id: 6, name: 'AI 视频生成', desc: 'Runway + Pika 视频生成', price: '¥299/月', sales: 234 }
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

.add-btn {
  padding: 10px 20px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.add-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 20px rgba(245, 158, 11, 0.3);
}

.products-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.product-card {
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.2s;
}

.product-card:hover {
  border-color: rgba(245, 158, 11, 0.3);
  transform: translateY(-2px);
}

.product-image {
  width: 100%;
  height: 160px;
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.1), rgba(239, 68, 68, 0.1));
  display: flex;
  align-items: center;
  justify-content: center;
}

.product-placeholder {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border-radius: 16px;
  font-size: 24px;
  font-weight: 700;
  color: #fff;
}

.product-info {
  padding: 20px;
}

.product-name {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.product-desc {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 16px;
}

.product-meta {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.product-price {
  font-size: 18px;
  font-weight: 700;
  color: #F59E0B;
}

.product-sales {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.product-actions {
  display: flex;
  gap: 8px;
}

.action-btn {
  flex: 1;
  padding: 8px;
  border: none;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn.edit {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.action-btn.edit:hover {
  background: rgba(59, 130, 246, 0.25);
}

.action-btn.delete {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
}

.action-btn.delete:hover {
  background: rgba(239, 68, 68, 0.25);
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
