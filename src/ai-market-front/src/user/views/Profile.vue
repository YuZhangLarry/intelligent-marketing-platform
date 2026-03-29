<template>
  <div class="profile-page">
    <!-- 侧边栏 -->
    <AppSidebar v-model="activeNav" :member-info="memberInfo" />

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 顶部导航 -->
      <header class="profile-header">
        <div class="header-content">
          <button class="back-btn" @click="router.back()">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polyline points="15 18 9 12 15 6"/>
              <line x1="9" y1="12" x2="21" y2="12"/>
            </svg>
          </button>
          <h1 class="page-title">工作台</h1>
        </div>
        <UserDropdown />
      </header>

      <!-- 内容区域 -->
      <div class="content-wrapper">
        <!-- 左侧个人信息卡片 -->
        <aside class="profile-sidebar">
          <!-- 个人信息卡 -->
          <div class="profile-card">
            <div class="profile-cover">
              <div class="cover-pattern"></div>
            </div>
            <div class="profile-avatar-wrapper">
              <div class="profile-avatar">
                <img :src="userInfo.avatar" :alt="userInfo.name">
                <button class="avatar-edit" @click="showAvatarDialog = true">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M12 20h9"/>
                    <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4 9.5-9.5z"/>
                  </svg>
                </button>
              </div>
              <div class="vip-badge" :class="`vip-${userInfo.vipLevel}`">{{ userInfo.vipText }}</div>
            </div>
            <h3 class="profile-name">{{ userInfo.name }}</h3>
            <p class="profile-company" v-if="userInfo.company">{{ userInfo.company }}</p>
            <p class="profile-bio">{{ userInfo.bio }}</p>

            <!-- 统计数据 -->
            <div class="profile-stats">
              <div class="stat-item">
                <span class="stat-value">{{ userInfo.projects }}</span>
                <span class="stat-label">项目</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <span class="stat-value">{{ userInfo.storageUsed }}%</span>
                <span class="stat-label">存储</span>
              </div>
            </div>

            <!-- 操作按钮 -->
            <div class="profile-actions">
              <Button type="primary" block size="medium" @click="showEditDialog = true">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                  <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                </svg>
                编辑资料
              </Button>
              <Button type="ghost" block size="medium" @click="handleMenuClick('wallet')">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 12V7H5a2 2 0 0 1 0-4h14v4"/>
                  <path d="M3 5v14a2 2 0 0 0 2 2h16v-5"/>
                  <path d="M18 12a2 2 0 0 0 0 4h4a2 2 0 0 0 0-4h-4z"/>
                </svg>
                充值积分
              </Button>
            </div>
          </div>

          <!-- 存储空间卡片 -->
          <div class="storage-card">
            <div class="storage-header">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 9v7m4-6v6"/>
                <path d="M3 21v-8a2 2 0 0 1 .56-1.43l6.28-6.28a2 2 0 0 1 2.83 0l6.44 6.44A2 2 0 0 1 21 13z"/>
              </svg>
              <span>积分余额</span>
            </div>
            <div class="storage-bar">
              <div class="storage-progress" :style="{ width: Math.min(memberInfo.points / 10, 100) + '%' }"></div>
            </div>
            <div class="storage-info">
              <span class="storage-used">{{ memberInfo.points }} 积分</span>
              <span class="storage-total">等级 {{ userStore.pointsInfo?.level || 1 }}</span>
            </div>
          </div>

          <!-- 快捷入口 -->
          <div class="quick-links">
            <h4 class="quick-title">快捷入口</h4>
            <div class="quick-list">
              <a class="quick-item" href="#" @click="handleMenuClick('orders')">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <circle cx="9" cy="21" r="1"/>
                  <circle cx="20" cy="21" r="1"/>
                  <path d="M1 1h4l2.68 13.39a2 2 0 0 0 2 1.61h9.72a2 2 0 0 0 2-1.61L23 6H6"/>
                </svg>
                <span>订单记录</span>
              </a>
              <a class="quick-item" href="#" @click="handleMenuClick('team')">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                  <circle cx="9" cy="7" r="4"/>
                  <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                  <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                </svg>
                <span>团队管理</span>
              </a>
              <a class="quick-item" href="#" @click="handleMenuClick('api')">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/>
                  <polyline points="12 2 2 7 12 12 22 7 12 2"/>
                </svg>
                <span>API文档</span>
              </a>
            </div>
          </div>
        </aside>

        <!-- 右侧内容区 -->
        <div class="profile-main">
          <!-- 标签页 -->
          <div class="tabs-header">
            <div
              v-for="tab in tabs"
              :key="tab.id"
              :class="['tab-item', { active: activeTab === tab.id }]"
              @click="activeTab = tab.id"
            >
              <component :is="tab.icon" v-if="tab.icon" />
              <span>{{ tab.label }}</span>
              <span v-if="tab.count" class="tab-count">{{ tab.count }}</span>
            </div>
          </div>

          <!-- 标签页内容 -->
          <div class="tabs-content">
            <!-- 我的项目 -->
            <div v-if="activeTab === 'projects'" class="projects-container">
              <div class="projects-toolbar">
                <div class="search-box">
                  <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <circle cx="11" cy="11" r="8"/>
                    <path d="m21 21-4.35-4.35"/>
                  </svg>
                  <input type="text" placeholder="搜索项目...">
                </div>
                <Button type="primary" size="medium">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="12" y1="5" x2="12" y2="19"/>
                    <line x1="5" y1="12" x2="19" y2="12"/>
                  </svg>
                  新建项目
                </Button>
              </div>
              <div class="projects-grid">
                <div
                  v-for="project in userProjects"
                  :key="project.id"
                  class="project-item"
                >
                  <div class="project-cover" :style="{ background: project.cover }">
                    <div class="project-overlay">
                      <span>编辑项目</span>
                    </div>
                  </div>
                  <div class="project-info">
                    <h4 class="project-title">{{ project.title }}</h4>
                    <p class="project-meta">
                      <span>{{ project.items }} 项内容</span>
                      <span>{{ formatDate(project.updatedAt) }}</span>
                    </p>
                  </div>
                </div>
              </div>
              <div v-if="userProjects.length === 0" class="empty-state">
                <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
                  <path d="M3 3v18h18"/>
                  <path d="M9 9h6"/>
                  <path d="M9 15h6"/>
                </svg>
                <p>还没有项目，创建您的第一个项目吧！</p>
                <Button type="primary" size="medium">创建项目</Button>
              </div>
            </div>

            <!-- 草稿箱 -->
            <div v-else-if="activeTab === 'drafts'" class="drafts-list">
              <div class="drafts-header">
                <h3>草稿 ({{ drafts.length }})</h3>
                <Button type="ghost" size="small" @click="clearAllDrafts">清空</Button>
              </div>
              <div class="drafts-container">
                <div
                  v-for="draft in drafts"
                  :key="draft.id"
                  class="draft-item"
                >
                  <div class="draft-icon">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                      <polyline points="14 2 14 8 20 8"/>
                      <line x1="16" y1="13" x2="8" y2="13"/>
                      <line x1="16" y1="17" x2="8" y2="17"/>
                    </svg>
                  </div>
                  <div class="draft-content">
                    <h4 class="draft-title">{{ draft.title }}</h4>
                    <p class="draft-preview">{{ draft.preview }}</p>
                    <p class="draft-time">保存于 {{ draft.time }}</p>
                  </div>
                  <div class="draft-actions">
                    <Button type="ghost" size="small">继续编辑</Button>
                    <Button type="ghost" size="small" danger @click="deleteDraft(draft.id)">删除</Button>
                  </div>
                </div>
              </div>
            </div>

            <!-- API管理 -->
            <div v-else-if="activeTab === 'api'" class="api-section">
              <div class="api-header">
                <h3>API 密钥管理</h3>
                <Button type="primary" size="medium" @click="showApiDialog = true">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <line x1="12" y1="5" x2="12" y2="19"/>
                    <line x1="5" y1="12" x2="19" y2="12"/>
                  </svg>
                  新建密钥
                </Button>
              </div>
              <div class="api-list">
                <div
                  v-for="key in apiKeys"
                  :key="key.id"
                  class="api-item"
                >
                  <div class="api-info">
                    <h4 class="api-name">{{ key.name }}</h4>
                    <p class="api-key">{{ maskKey(key.key) }}</p>
                    <p class="api-meta">
                      <span>创建于 {{ formatDate(key.createdAt) }}</span>
                      <span>最后使用 {{ formatDate(key.lastUsed) }}</span>
                    </p>
                  </div>
                  <div class="api-actions">
                    <Button type="ghost" size="small" @click="copyApiKey(key.key)">复制</Button>
                    <Button type="ghost" size="small" danger @click="deleteApiKey(key.id)">删除</Button>
                  </div>
                </div>
              </div>
            </div>

            <!-- 设置 -->
            <div v-else-if="activeTab === 'settings'" class="settings-content">
              <div class="settings-section">
                <h3 class="section-title">基本信息</h3>
                <div class="settings-list">
                  <div class="settings-item" @click="showEditDialog = true">
                    <div class="item-icon">
                      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                        <circle cx="12" cy="7" r="4"/>
                      </svg>
                    </div>
                    <div class="item-content">
                      <h4>个人资料</h4>
                      <p>修改昵称、公司名称、个人简介等</p>
                    </div>
                    <svg class="item-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="9 18 15 12 9 6"/>
                    </svg>
                  </div>
                  <div class="settings-item">
                    <div class="item-icon">
                      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                        <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                      </svg>
                    </div>
                    <div class="item-content">
                      <h4>账号安全</h4>
                      <p>修改密码、绑定手机、两步验证</p>
                    </div>
                    <svg class="item-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="9 18 15 12 9 6"/>
                    </svg>
                  </div>
                </div>
              </div>

              <div class="settings-section">
                <h3 class="section-title">企业服务</h3>
                <div class="settings-list">
                  <div class="settings-item" @click="handleMenuClick('team')">
                    <div class="item-icon">
                      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M17 21v-2a4 4 0 0 0-4-4H5a4 4 0 0 0-4 4v2"/>
                        <circle cx="9" cy="7" r="4"/>
                        <path d="M23 21v-2a4 4 0 0 0-3-3.87"/>
                        <path d="M16 3.13a4 4 0 0 1 0 7.75"/>
                      </svg>
                    </div>
                    <div class="item-content">
                      <h4>团队协作</h4>
                      <p>邀请成员、权限管理、团队统计</p>
                    </div>
                    <svg class="item-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="9 18 15 12 9 6"/>
                    </svg>
                  </div>
                  <div class="settings-item">
                    <div class="item-icon">
                      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M12 2L2 7l10 5 10-5-10-5zM2 17l10 5 10-5M2 12l10 5 10-5"/>
                        <polyline points="12 2 2 7 12 12 22 7 12 2"/>
                      </svg>
                    </div>
                    <div class="item-content">
                      <h4>API 文档</h4>
                      <p>查看 API 文档和开发指南</p>
                    </div>
                    <svg class="item-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="9 18 15 12 9 6"/>
                    </svg>
                  </div>
                </div>
              </div>

              <div class="settings-section">
                <h3 class="section-title">通知设置</h3>
                <div class="settings-list">
                  <div class="settings-item switch">
                    <div class="item-icon">
                      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M18 8A6 6 0 0 1 6 0c0 7-3 9-3 9h18s-3-2-3-9"/>
                        <path d="M13.73 21a2 2 0 0 1-3.46 0"/>
                      </svg>
                    </div>
                    <div class="item-content">
                      <h4>邮件通知</h4>
                      <p>接收项目动态、账单、系统更新等邮件</p>
                    </div>
                    <div class="switch-control" :class="{ active: notifications.email }" @click="notifications.email = !notifications.email">
                      <div class="switch-thumb"></div>
                    </div>
                  </div>
                  <div class="settings-item switch">
                    <div class="item-icon">
                      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <path d="M21 15v4a2 2 0 0 1-2 2H5a2 2 0 0 1-2-2v-4"/>
                        <polyline points="7 10 12 15 8.5 9 9 9"/>
                      </svg>
                    </div>
                    <div class="item-content">
                      <h4>系统消息</h4>
                      <p>接收系统公告、活动邀请等消息</p>
                    </div>
                    <div class="switch-control" :class="{ active: notifications.system }" @click="notifications.system = !notifications.system">
                      <div class="switch-thumb"></div>
                    </div>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </main>

    <!-- 编辑资料对话框 -->
    <Dialog
      v-model:show="showEditDialog"
      title="编辑资料"
      size="small"
      @confirm="handleSaveProfile"
    >
      <div class="edit-form">
        <div class="form-group">
          <label>昵称</label>
          <input v-model="editForm.name" type="text" placeholder="请输入昵称" maxlength="20">
        </div>
        <div class="form-group">
          <label>公司名称</label>
          <input v-model="editForm.company" type="text" placeholder="请输入公司名称">
        </div>
        <div class="form-group">
          <label>个人简介</label>
          <textarea v-model="editForm.bio" placeholder="介绍一下您的业务或创作方向..." rows="3" maxlength="100"></textarea>
        </div>
        <div class="form-group">
          <label>所在地</label>
          <input v-model="editForm.location" type="text" placeholder="请输入所在地">
        </div>
      </div>
    </Dialog>

    <!-- 头像上传对话框 -->
    <Dialog
      v-model:show="showAvatarDialog"
      title="更换头像"
      size="small"
      :hide-footer="true"
    >
      <div class="avatar-upload">
        <div class="avatar-preview">
          <img :src="previewAvatar || userInfo.avatar" alt="预览">
        </div>
        <div class="upload-actions">
          <Button type="primary" block>选择图片</Button>
          <Button type="ghost" block @click="showAvatarDialog = false">取消</Button>
        </div>
        <p class="upload-tip">支持 JPG、PNG 格式，建议尺寸 200x200 像素</p>
      </div>
    </Dialog>

    <!-- API 密钥对话框 -->
    <Dialog
      v-model:show="showApiDialog"
      title="新建 API 密钥"
      size="small"
      @confirm="handleCreateApiKey"
    >
      <div class="edit-form">
        <div class="form-group">
          <label>密钥名称</label>
          <input v-model="apiForm.name" type="text" placeholder="例如：生产环境">
        </div>
        <div class="form-tip">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <circle cx="12" cy="12" r="10"/>
            <line x1="12" y1="16" x2="12" y2="12"/>
          </svg>
          密钥创建后只会显示一次，请妥善保存
        </div>
      </div>
    </Dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, h, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { AppSidebar, UserDropdown, Dialog, Button } from '@/components'
import { useUserStore } from '@/stores'

const router = useRouter()
const userStore = useUserStore()

const activeNav = ref('profile')
const activeTab = ref('projects')
const showEditDialog = ref(false)
const showAvatarDialog = ref(false)
const showApiDialog = ref(false)
const previewAvatar = ref('')

const memberInfo = computed(() => ({
  points: userStore.userPoints,
  badge: '普通会员'
}))

// 从userStore获取用户信息
const userInfo = computed(() => {
  const storeUserInfo = userStore.userInfo
  return {
    name: userStore.displayName || '用户',
    company: storeUserInfo?.email ? storeUserInfo.email.split('@')[0] : '',
    username: storeUserInfo?.username || 'user',
    avatar: userStore.userAvatar,
    bio: '欢迎来到AI智能营销平台',
    points: userStore.userPoints,
    projects: 0, // 暂无项目API
    storageUsed: 0,
    storageTotal: 100,
    vipLevel: '0',
    vipText: '普通会员'
  }
})

const editForm = ref({
  name: '',
  company: '',
  bio: '',
  location: ''
})

// 初始化editForm
const initEditForm = () => {
  editForm.value = {
    name: userInfo.value.name,
    company: userInfo.value.company || '',
    bio: userInfo.value.bio,
    location: ''
  }
}

const apiForm = ref({
  name: ''
})

const notifications = ref({
  email: true,
  system: true
})

const FolderIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M22 19a2 2 0 0 1-2 2H4a2 2 0 0 1-2 2V5a2 2 0 0 1 2-2h5l2 3h9a2 2 0 0 1 2 2z' })
])

const FileTextIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z' }),
  h('polyline', { points: '14 2 14 8 20 8' }),
  h('line', { x1: '16', y1: '13', x2: '8', y2: '13' }),
  h('line', { x1: '16', y1: '17', x2: '8', y2: '17' })
])

const KeyIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M21 2v6h-3' }),
  h('path', { d: 'M14 2v6a2 2 0 0 1-2 2H8a2 2 0 0 1-2 2z' }),
  h('circle', { cx: '12', cy: '16', r: '4' })
])

const SettingsIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('circle', { cx: '12', cy: '12', r: '3' }),
  h('path', { d: 'M19.4 15a1.65 1.65 0 0 0 .33 1.82l.06.06a2 2 0 0 1 0 2.83 2 2 0 0 1-2.83 0l-.06-.06a1.65 1.65 0 0 0-1.82-.33 1.65 1.65 0 0 0-1 1.51V21a2 2 0 0 1-2 2 2 2 0 0 1-2-2v-.09A1.65 1.65 0 0 0 9 19.4a1.65 1.65 0 0 0-1.82.33l-.06.06a2 2 0 0 1-2.83 0 2 2 0 0 1 0-2.83l.06-.06a1.65 1.65 0 0 0 1.82.33H9a1.65 1.65 0 0 0 1-1.51V3a2 2 0 0 1 2-2 2 2 0 0 1 2 2v.09a1.65 1.65 0 0 0 1.51 1H21a2 2 0 0 1 2 2 2 2 0 0 1-2 2h-.09a1.65 1.65 0 0 0-1.51 1z' })
])

const tabs = [
  { id: 'projects', label: '我的项目', icon: FolderIcon, count: 12 },
  { id: 'drafts', label: '草稿箱', icon: FileTextIcon, count: 3 },
  { id: 'api', label: 'API密钥', icon: KeyIcon, count: 2 },
  { id: 'settings', label: '设置', icon: SettingsIcon }
]

const userProjects = [
  { id: 1, title: '品牌视觉设计项目', items: 24, cover: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)', updatedAt: '2024-01-15' },
  { id: 2, title: '产品宣传视频', items: 12, cover: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)', updatedAt: '2024-01-14' },
  { id: 3, title: '企业宣传片', items: 8, cover: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)', updatedAt: '2024-01-10' },
  { id: 4, title: '社交媒体素材包', items: 45, cover: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)', updatedAt: '2024-01-08' },
  { id: 5, title: '3D模型库', items: 18, cover: 'linear-gradient(135deg, #FA8BFF 0%, #2BD6FF 100%)', updatedAt: '2024-01-05' },
  { id: 6, title: '营销海报模板', items: 32, cover: 'linear-gradient(135deg, #FFD700 0%, #F7971A 100%)', updatedAt: '2024-01-01' }
]

const drafts = [
  { id: 1, title: '新项目草稿', preview: '包含5个初始模板的设计方案...', time: '2小时前' },
  { id: 2, title: '春节活动素材', preview: '新年主题的设计模板...', time: '昨天' },
  { id: 3, title: '产品介绍视频', preview: '产品展示视频脚本和分镜...', time: '3天前' }
]

const apiKeys = [
  { id: 1, name: '开发环境', key: 'sk-xxxxxxxxxxxxxxxxxxxxxxxx', createdAt: '2024-01', lastUsed: '2小时前' },
  { id: 2, name: '测试环境', key: 'sk-yyyyyyyyyyyyyyyyyyyyyy', createdAt: '2023-12', lastUsed: '1周前' }
]

const formatDate = (dateStr: string) => {
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  if (days < 30) return `${Math.floor(days / 7)}周前`
  return date.toLocaleDateString('zh-CN')
}

const maskKey = (key: string) => {
  return key.substring(0, 8) + '...' + key.substring(key.length - 4)
}

const handleSaveProfile = () => {
  // TODO: 调用后端API更新用户信息
  console.log('保存用户信息:', editForm.value)
  showEditDialog.value = false
}

const handleMenuClick = (action: string) => {
  switch (action) {
    case 'orders':
      // TODO: 导航到订单页
      break
    case 'wallet':
      router.push('/recharge')
      break
    case 'team':
      // TODO: 导航到团队管理
      break
    case 'api':
      activeTab.value = 'api'
      break
  }
}

const clearAllDrafts = () => {
  // TODO: 清空草稿逻辑
}

const deleteDraft = (id: number) => {
  // TODO: 删除草稿逻辑
}

const copyApiKey = (key: string) => {
  navigator.clipboard.writeText(key)
  // TODO: 显示复制成功提示
}

const deleteApiKey = (id: number) => {
  // TODO: 删除 API 密钥逻辑
}

const handleCreateApiKey = () => {
  // TODO: 创建 API 密钥逻辑
  showApiDialog.value = false
}

// 生命周期：组件挂载时获取用户信息
onMounted(async () => {
  if (userStore.isLoggedIn) {
    // 获取用户积分信息
    await userStore.getPointsInfo()
    // 初始化编辑表单
    initEditForm()
  }
})
</script>

<style scoped>
.profile-page {
  display: flex;
  height: 100vh;
  background: #0a0a0a;
  color: #fff;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 顶部导航 */
.profile-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 40px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.header-content {
  display: flex;
  align-items: center;
  gap: 16px;
}

.back-btn {
  width: 40px;
  height: 40px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 10px;
  color: #999;
  cursor: pointer;
  transition: all 0.3s;
}

.back-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.page-title {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
}

/* 内容区域 */
.content-wrapper {
  flex: 1;
  display: flex;
  overflow: hidden;
}

/* 左侧边栏 */
.profile-sidebar {
  width: 320px;
  padding: 24px;
  border-right: 1px solid rgba(255, 255, 255, 0.05);
  overflow-y: auto;
}

/* 个人信息卡片 */
.profile-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  padding: 0 0 20px;
  margin-bottom: 16px;
  overflow: hidden;
}

.profile-cover {
  height: 100px;
  position: relative;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
}

.cover-pattern {
  position: absolute;
  inset: 0;
  background-image:
    radial-gradient(circle at 20% 50%, rgba(255,255,255,0.1) 0%, transparent 50%),
    radial-gradient(circle at 80% 80%, rgba(255,255,255,0.1) 0%, transparent 50%);
}

.profile-avatar-wrapper {
  position: relative;
  margin-top: -50px;
  display: flex;
  justify-content: center;
  margin-bottom: 12px;
}

.profile-avatar {
  position: relative;
  width: 100px;
  height: 100px;
  border-radius: 50%;
  border: 4px solid #111;
  overflow: hidden;
}

.profile-avatar img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.avatar-edit {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 28px;
  height: 28px;
  background: #3B82F6;
  border: 3px solid #111;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.avatar-edit:hover {
  background: #2563EB;
}

.vip-badge {
  position: absolute;
  bottom: -4px;
  left: 50%;
  transform: translateX(-50%);
  background: linear-gradient(135deg, #FFD700, #FFA500);
  color: #000;
  font-size: 11px;
  font-weight: 600;
  padding: 2px 10px;
  border-radius: 10px;
}

.profile-name {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  text-align: center;
  margin-bottom: 4px;
}

.profile-company {
  font-size: 13px;
  color: #3B82F6;
  text-align: center;
  margin-bottom: 4px;
}

.profile-bio {
  font-size: 13px;
  color: #999;
  text-align: center;
  line-height: 1.6;
  margin-bottom: 16px;
  padding: 0 16px;
}

.profile-stats {
  display: flex;
  justify-content: space-around;
  padding: 16px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  margin-bottom: 16px;
}

.profile-stats .stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
}

.profile-stats .stat-value {
  font-size: 20px;
  font-weight: 700;
  color: #fff;
}

.profile-stats .stat-label {
  font-size: 12px;
  color: #999;
  margin-top: 2px;
}

.stat-divider {
  width: 1px;
  height: 24px;
  background: rgba(255, 255, 255, 0.1);
}

.profile-actions {
  padding: 0 16px;
  display: flex;
  flex-direction: column;
  gap: 10px;
}

/* 存储空间卡片 */
.storage-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  padding: 16px;
  margin-bottom: 16px;
}

.storage-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 12px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
}

.storage-bar {
  height: 6px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 8px;
}

.storage-progress {
  height: 100%;
  background: linear-gradient(90deg, #3B82F6, #60A5FA);
  border-radius: 3px;
  transition: width 0.5s ease;
}

.storage-info {
  display: flex;
  justify-content: space-between;
  font-size: 12px;
}

.storage-used {
  color: #999;
}

.storage-total {
  color: #666;
}

/* 快捷入口 */
.quick-links {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  padding: 16px;
}

.quick-title {
  font-size: 12px;
  font-weight: 600;
  color: #999;
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 12px;
}

.quick-list {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.quick-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 10px 12px;
  color: #ccc;
  text-decoration: none;
  border-radius: 8px;
  transition: all 0.3s;
}

.quick-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
}

.quick-item svg {
  width: 18px;
  height: 18px;
  color: #999;
}

/* 右侧主内容 */
.profile-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 标签页 */
.tabs-header {
  display: flex;
  padding: 0 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.tab-item {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 16px 20px;
  color: #999;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.tab-item:hover {
  color: #fff;
}

.tab-item.active {
  color: #3B82F6;
}

.tab-item.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  height: 2px;
  background: #3B82F6;
}

.tab-item svg {
  width: 18px;
  height: 18px;
}

.tab-count {
  font-size: 12px;
  color: #666;
  background: rgba(255, 255, 255, 0.05);
  padding: 2px 8px;
  border-radius: 10px;
}

/* 标签页内容 */
.tabs-content {
  flex: 1;
  overflow-y: auto;
  padding: 24px;
}

/* 项目网格 */
.projects-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.search-box {
  display: flex;
  align-items: center;
  gap: 10px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 10px 16px;
  flex: 1;
  max-width: 400px;
}

.search-box svg {
  color: #666;
}

.search-box input {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 14px;
}

.search-box input::placeholder {
  color: #666;
}

.projects-grid {
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 20px;
}

.project-item {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s;
  cursor: pointer;
}

.project-item:hover {
  border-color: rgba(255, 255, 255, 0.15);
  transform: translateY(-4px);
}

.project-cover {
  height: 140px;
  position: relative;
}

.project-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.6);
  display: flex;
  align-items: center;
  justify-content: center;
  opacity: 0;
  transition: all 0.3s;
  color: #fff;
  font-size: 14px;
}

.project-item:hover .project-overlay {
  opacity: 1;
}

.project-info {
  padding: 12px 16px;
}

.project-title {
  font-size: 15px;
  font-weight:  500;
  color: #fff;
  margin-bottom: 4px;
}

.project-meta {
  display: flex;
  gap: 12px;
  font-size: 12px;
  color: #666;
}

/* 空状态 */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: #666;
}

.empty-state svg {
  margin-bottom: 16px;
  opacity: 0.5;
}

/* 草稿列表 */
.drafts-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}

.drafts-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.drafts-container {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.draft-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  transition: all 0.3s;
}

.draft-item:hover {
  background: rgba(255, 255, 255, 0.05);
}

.draft-icon {
  width: 44px;
  height: 44px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
}

.draft-content {
  flex: 1;
}

.draft-title {
  font-size: 15px;
  font-weight: 500;
  color: #fff;
  margin-bottom: 4px;
}

.draft-preview {
  font-size: 12px;
  color: #999;
  margin-bottom: 4px;
}

.draft-time {
  font-size: 12px;
  color: #666;
}

.draft-actions {
  display: flex;
  gap: 8px;
}

/* API 管理 */
.api-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.api-header h3 {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.api-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.api-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 12px;
}

.api-info {
  flex: 1;
}

.api-name {
  font-size: 14px;
  font-weight: 500;
  color: #fff;
  margin-bottom: 4px;
}

.api-key {
  font-size: 12px;
  color: #3B82F6;
  font-family: monospace;
  margin-bottom: 4px;
}

.api-meta {
  font-size: 12px;
  color: #666;
}

.api-actions {
  display: flex;
  gap: 8px;
}

/* 设置内容 */
.settings-content {
  max-width: 600px;
}

.settings-section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 14px;
  font-weight: 600;
  color: #999;
  text-transform: uppercase;
  letter-spacing: 1px;
  margin-bottom: 16px;
}

.settings-list {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  overflow: hidden;
}

.settings-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px 20px;
  cursor: pointer;
  transition: all 0.3s;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.settings-item:last-child {
  border-bottom: none;
}

.settings-item:hover {
  background: rgba(255, 255, 255, 0.05);
}

.item-icon {
  width: 40px;
  height: 40px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #999;
}

.item-content h4 {
  font-size: 15px;
  font-weight: 500;
  color: #fff;
  margin-bottom: 2px;
}

.item-content p {
  font-size: 13px;
  color: #999;
}

.item-arrow {
  color: #666;
}

.settings-item.switch {
  cursor: default;
}

.switch-control {
  width: 48px;
  height: 26px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 13px;
  position: relative;
  cursor: pointer;
  transition: all 0.3s;
}

.switch-control.active {
  background: #3B82F6;
}

.switch-thumb {
  position: absolute;
  top: 3px;
  left: 3px;
  width: 20px;
  height: 20px;
  background: #fff;
  border-radius: 50%;
  transition: all 0.3s;
}

.switch-control.active .switch-thumb {
  left: 25px;
}

/* 编辑表单 */
.edit-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.form-group label {
  font-size: 14px;
  font-weight: 500;
  color: #fff;
}

.form-group input,
.form-group textarea {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  padding: 12px 16px;
  color: #fff;
  font-size: 14px;
  outline: none;
  transition: all 0.3s;
}

.form-group input:focus,
.form-group textarea:focus {
  border-color: #3B82F6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
}

.form-group textarea {
  resize: none;
}

.form-tip {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 12px;
  color: #666;
}

/* 头像上传 */
.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}

.avatar-preview {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid rgba(255, 255, 255, 0.1);
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  width: 100%;
}

.upload-tip {
  font-size: 12px;
  color: #666;
  text-align: center;
}

/* 滚动条 */
.profile-sidebar::-webkit-scrollbar,
.tabs-content::-webkit-scrollbar {
  width: 6px;
}

.profile-sidebar::-webkit-scrollbar-track,
.tabs-content::-webkit-scrollbar-track {
  background: transparent;
}

.profile-sidebar::-webkit-scrollbar-thumb,
.tabs-content::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
}

@media (max-width: 1024px) {
  .projects-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 768px) {
  .profile-header {
    padding: 16px 20px;
  }

  .page-title {
    font-size: 16px;
  }

  .content-wrapper {
    flex-direction: column;
  }

  .profile-sidebar {
    width: 100%;
    border-right: none;
    border-bottom: 1px solid rgba(255, 255, 255, 0.05);
  }

  .projects-grid {
    grid-template-columns: 1fr;
  }

  .tabs-header {
    overflow-x: auto;
  }
}
</style>
