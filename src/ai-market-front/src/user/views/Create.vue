<template>
  <div class="create-page">
    <!-- 顶部导航 -->
    <header class="top-header">
      <div class="header-left">
        <h1 class="logo">AI Studio</h1>
        <nav class="tabs">
          <button :class="['tab-btn', { active: activeTab === 'image' }]" @click="activeTab = 'image'">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <rect x="3" y="3" width="18" height="18" rx="2"/>
              <circle cx="8.5" cy="8.5" r="1.5"/>
              <path d="M21 15l-5-5L5 21"/>
            </svg>
            图片生成
          </button>
          <button :class="['tab-btn', { active: activeTab === 'video' }]" @click="activeTab = 'video'">
            <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polygon points="23 7 16 12 23 17 23 7"/>
              <rect x="1" y="5" width="15" height="14" rx="2"/>
            </svg>
            视频生成
            <span class="beta-badge">Beta</span>
          </button>
        </nav>
      </div>
      <div class="header-right">
        <UserDropdown />
      </div>
    </header>

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 生图面板 -->
      <ImagePanel v-if="activeTab === 'image'" />

      <!-- 生视频面板 -->
      <VideoPanel v-else />
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import ImagePanel from './create/ImagePanel.vue'
import VideoPanel from './create/VideoPanel.vue'
import { UserDropdown } from '@/components'

const activeTab = ref<'image' | 'video'>('image')
</script>

<script lang="ts">
export default {
  name: 'Create'
}
</script>

<style scoped>
.create-page {
  min-height: 100vh;
  background: transparent;
  display: flex;
  flex-direction: column;
}

/* 顶部导航 */
.top-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
  background: rgba(15, 15, 15, 0.8);
  backdrop-filter: blur(20px);
}

.header-left {
  display: flex;
  align-items: center;
  gap: 32px;
}

.logo {
  font-size: 20px;
  font-weight: 600;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.tabs {
  display: flex;
  gap: 4px;
}

.tab-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 16px;
  background: transparent;
  border: none;
  border-radius: 8px;
  color: #999;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.tab-btn:hover {
  color: #fff;
  background: rgba(255, 255, 255, 0.05);
}

.tab-btn.active {
  color: #fff;
  background: rgba(102, 126, 234, 0.15);
}

.beta-badge {
  display: inline-flex;
  align-items: center;
  padding: 2px 6px;
  background: linear-gradient(135deg, #f093fb 0%, #f5576c 100%);
  border-radius: 4px;
  font-size: 10px;
  font-weight: 500;
  margin-left: 4px;
}

.header-right {
  display: flex;
  align-items: center;
  gap: 16px;
}

/* 主内容 */
.main-content {
  flex: 1;
  overflow: hidden;
}
</style>
