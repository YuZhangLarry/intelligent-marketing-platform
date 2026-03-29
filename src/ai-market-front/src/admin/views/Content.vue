<template>
  <div class="admin-page">
    <div class="page-header">
      <div class="page-search">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/>
          <path d="m21 21-4.35-4.35"/>
        </svg>
        <input type="text" placeholder="搜索内容...">
      </div>
      <div class="filter-tabs">
        <button class="filter-tab active">全部</button>
        <button class="filter-tab">文章</button>
        <button class="filter-tab">教程</button>
        <button class="filter-tab">公告</button>
      </div>
      <button class="add-btn">发布内容</button>
    </div>

    <div class="content-list">
      <div v-for="item in contentList" :key="item.id" class="content-item">
        <div class="content-cover">
          <div class="cover-placeholder">{{ item.title[0] }}</div>
        </div>
        <div class="content-info">
          <div class="content-meta">
            <span class="content-tag" :class="item.tagClass">{{ item.tag }}</span>
            <span class="content-date">{{ item.date }}</span>
          </div>
          <h4 class="content-title">{{ item.title }}</h4>
          <p class="content-excerpt">{{ item.excerpt }}</p>
          <div class="content-stats">
            <span class="stat">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z"/>
                <circle cx="12" cy="12" r="3"/>
              </svg>
              {{ item.views }}
            </span>
            <span class="stat">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 15a2 2 0 01-2 2H7l-4 4V5a2 2 0 012-2h14a2 2 0 012 2z"/>
              </svg>
              {{ item.comments }}
            </span>
            <span class="stat">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M20.84 4.61a5.5 5.5 0 00-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 00-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 000-7.78z"/>
              </svg>
              {{ item.likes }}
            </span>
          </div>
        </div>
        <div class="content-actions">
          <button class="icon-btn edit">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M11 4H4a2 2 0 00-2 2v14a2 2 0 002 2h14a2 2 0 002-2v-7"/>
              <path d="M18.5 2.5a2.121 2.121 0 013 3L12 15l-4 1 1-4 9.5-9.5z"/>
            </svg>
          </button>
          <button class="icon-btn delete">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="3 6 5 6 21 6"/>
              <path d="M19 6v14a2 2 0 01-2 2H7a2 2 0 01-2-2V6m3 0V4a2 2 0 012-2h4a2 2 0 012 2v2"/>
            </svg>
          </button>
        </div>
      </div>
    </div>

    <div class="pagination">
      <button class="page-btn">上一页</button>
      <span class="page-info">第 1 页，共 5 页</span>
      <button class="page-btn">下一页</button>
    </div>
  </div>
</template>

<script setup lang="ts">
const contentList = [
  {
    id: 1,
    tag: '文章',
    tagClass: 'article',
    title: 'AI 绘画入门指南：从零开始学习 Midjourney',
    excerpt: '详细介绍 Midjourney 的使用方法，包括提示词编写、参数设置等内容...',
    date: '2024-02-15',
    views: 3248,
    comments: 56,
    likes: 128
  },
  {
    id: 2,
    tag: '教程',
    tagClass: 'tutorial',
    title: 'GPT-4 API 接入完整教程',
    excerpt: '手把手教你如何接入 GPT-4 API，包含详细的代码示例和常见问题解答...',
    date: '2024-02-14',
    views: 2156,
    comments: 42,
    likes: 89
  },
  {
    id: 3,
    tag: '公告',
    tagClass: 'announcement',
    title: '平台功能更新通知（2024年2月）',
    excerpt: '本月我们新增了 Claude Pro 支持，优化了用户体验，修复了若干问题...',
    date: '2024-02-10',
    views: 5678,
    comments: 23,
    likes: 45
  },
  {
    id: 4,
    tag: '文章',
    tagClass: 'article',
    title: 'AI 写作工具深度评测',
    excerpt: '对比市面上主流的 AI 写作工具，帮助你选择最适合的产品...',
    date: '2024-02-08',
    views: 1823,
    comments: 31,
    likes: 67
  }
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
  gap: 20px;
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

.content-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.content-item {
  display: flex;
  gap: 20px;
  padding: 20px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
  transition: all 0.2s;
}

.content-item:hover {
  border-color: rgba(255, 255, 255, 0.1);
}

.content-cover {
  width: 140px;
  height: 100px;
  flex-shrink: 0;
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.1), rgba(239, 68, 68, 0.1));
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.cover-placeholder {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border-radius: 10px;
  font-size: 18px;
  font-weight: 700;
  color: #fff;
}

.content-info {
  flex: 1;
  display: flex;
  flex-direction: column;
}

.content-meta {
  display: flex;
  gap: 12px;
  margin-bottom: 8px;
}

.content-tag {
  padding: 4px 10px;
  border-radius: 20px;
  font-size: 11px;
  font-weight: 500;
}

.content-tag.article {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.content-tag.tutorial {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.content-tag.announcement {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.content-date {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.4);
}

.content-title {
  font-size: 15px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 6px;
}

.content-excerpt {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 12px;
}

.content-stats {
  display: flex;
  gap: 16px;
}

.content-stats .stat {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.content-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.icon-btn {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: all 0.2s;
}

.icon-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.8);
}

.icon-btn.delete:hover {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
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
