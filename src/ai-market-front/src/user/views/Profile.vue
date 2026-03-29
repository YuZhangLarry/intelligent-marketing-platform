<template>
  <div class="profile-page">
    <!-- 侧边栏 -->
    <AppSidebar v-model="activeNav" :member-info="memberInfo" :key="`sidebar-${userStore.userPoints}`" />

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
          <h1 class="page-title">个人中心</h1>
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
                <button class="avatar-edit" @click="showAvatarDialog = true" title="更换头像">
                  <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M12 20h9"/>
                    <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4 9.5-9.5z"/>
                  </svg>
                </button>
              </div>
              <div class="vip-badge" :class="`vip-${userInfo.vipLevel}`">{{ userInfo.vipText }}</div>
            </div>
            <h3 class="profile-name">{{ userInfo.name }}</h3>
            <p class="profile-company" v-if="userInfo.email">{{ userInfo.email }}</p>
            <p class="profile-bio">{{ userInfo.bio }}</p>

            <!-- 统计数据 -->
            <div class="profile-stats">
              <div class="stat-item">
                <span class="stat-value">{{ memberInfo.points }}</span>
                <span class="stat-label">积分</span>
              </div>
              <div class="stat-divider"></div>
              <div class="stat-item">
                <span class="stat-value">{{ userStore.pointsInfo?.level || 1 }}</span>
                <span class="stat-label">等级</span>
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
              <Button type="ghost" block size="medium" @click="router.push('/recharge')">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 12V7H5a2 2 0 0 1 0-4h14v4"/>
                  <path d="M3 5v14a2 2 0 0 0 2 2h16v-5"/>
                  <path d="M18 12a2 2 0 0 0 0 4h4a2 2 0 0 0 0-4h-4z"/>
                </svg>
                充值积分
              </Button>
            </div>
          </div>

          <!-- 积分余额卡片 -->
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
        </aside>

        <!-- 右侧内容区 -->
        <div class="profile-main">
          <div class="settings-content">
            <!-- 基本信息 -->
            <div class="settings-section">
              <h3 class="section-title">个人信息</h3>
              <div class="settings-list">
                <div class="settings-item-info">
                  <div class="info-row">
                    <span class="info-label">用户名</span>
                    <span class="info-value">{{ userInfo.username }}</span>
                  </div>
                </div>
                <div class="settings-item-info">
                  <div class="info-row">
                    <span class="info-label">昵称</span>
                    <span class="info-value">{{ userInfo.nickname || '未设置' }}</span>
                  </div>
                </div>
                <div class="settings-item-info">
                  <div class="info-row">
                    <span class="info-label">邮箱</span>
                    <span class="info-value">{{ userInfo.email || '未设置' }}</span>
                  </div>
                </div>
                <div class="settings-item-info">
                  <div class="info-row">
                    <span class="info-label">真实姓名</span>
                    <span class="info-value">{{ userInfo.realName || '未设置' }}</span>
                  </div>
                </div>
              </div>
            </div>

            <!-- 账号设置 -->
            <div class="settings-section">
              <h3 class="section-title">账号设置</h3>
              <div class="settings-list">
                <div class="settings-item" @click="showEditDialog = true">
                  <div class="item-icon">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <path d="M20 21v-2a4 4 0 0 0-4-4H8a4 4 0 0 0-4 4v2"/>
                      <circle cx="12" cy="7" r="4"/>
                    </svg>
                  </div>
                  <div class="item-content">
                    <h4>编辑资料</h4>
                    <p>修改昵称、邮箱、真实姓名等</p>
                  </div>
                  <svg class="item-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="9 18 15 12 9 6"/>
                  </svg>
                </div>
                <div class="settings-item" @click="showAvatarDialog = true">
                  <div class="item-icon">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
                      <circle cx="8.5" cy="8.5" r="1.5"/>
                      <path d="M21 15l-5-5L5 21"/>
                    </svg>
                  </div>
                  <div class="item-content">
                    <h4>更换头像</h4>
                    <p>上传或修改您的头像图片</p>
                  </div>
                  <svg class="item-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="9 18 15 12 9 6"/>
                  </svg>
                </div>
                <div class="settings-item" @click="showPasswordDialog = true">
                  <div class="item-icon">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                      <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                    </svg>
                  </div>
                  <div class="item-content">
                    <h4>修改密码</h4>
                    <p>更改您的登录密码</p>
                  </div>
                  <svg class="item-arrow" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="9 18 15 12 9 6"/>
                  </svg>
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
          <input v-model="editForm.nickname" type="text" placeholder="请输入昵称" maxlength="20">
        </div>
        <div class="form-group">
          <label>邮箱</label>
          <input v-model="editForm.email" type="email" placeholder="请输入邮箱">
        </div>
        <div class="form-group">
          <label>真实姓名</label>
          <input v-model="editForm.realName" type="text" placeholder="请输入真实姓名">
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
          <img :src="previewAvatar || userInfo.avatar" alt="预览" @error="handleImageError">
        </div>
        <div class="upload-actions">
          <input
            ref="avatarInputRef"
            type="file"
            accept="image/jpeg,image/png,image/gif,image/webp"
            style="display: none"
            @change="handleAvatarSelect"
          >
          <Button
            type="primary"
            block
            :disabled="uploadingAvatar"
            @click="triggerAvatarSelect"
          >
            {{ uploadingAvatar ? '上传中...' : '选择图片' }}
          </Button>
          <Button
            type="ghost"
            block
            :disabled="uploadingAvatar"
            @click="cancelAvatarUpload"
          >
            取消
          </Button>
        </div>
        <p class="upload-tip">支持 JPG、PNG 格式，建议尺寸 200x200 像素，最大5MB</p>
      </div>
    </Dialog>

    <!-- 修改密码对话框 -->
    <Dialog
      v-model:show="showPasswordDialog"
      title="修改密码"
      size="small"
      @confirm="handleChangePassword"
    >
      <div class="edit-form">
        <div class="form-group">
          <label>当前密码</label>
          <input v-model="passwordForm.oldPassword" type="password" placeholder="请输入当前密码">
        </div>
        <div class="form-group">
          <label>新密码</label>
          <input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码（至少6位）">
        </div>
        <div class="form-group">
          <label>确认新密码</label>
          <input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码">
        </div>
      </div>
    </Dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { AppSidebar, UserDropdown, Dialog, Button } from '@/components'
import { useUserStore } from '@/stores'
import { authApi, fileApi } from '@/shared/api'

const router = useRouter()
const userStore = useUserStore()

const activeNav = ref('profile')
const showEditDialog = ref(false)
const showAvatarDialog = ref(false)
const showPasswordDialog = ref(false)
const previewAvatar = ref('')
const avatarInputRef = ref<HTMLInputElement | null>(null)
const uploadingAvatar = ref(false)

const passwordForm = ref({
  oldPassword: '',
  newPassword: '',
  confirmPassword: ''
})

const memberInfo = computed(() => ({
  points: userStore.userPoints,
  badge: '普通会员'
}))

// 从userStore获取用户信息
const userInfo = computed(() => {
  const storeUserInfo = userStore.userInfo
  // 添加时间戳破坏缓存，确保头像更新后能立即显示（仅对上传的头像）
  const avatarUrl = userStore.userAvatar
  const isUploadedAvatar = storeUserInfo?.avatar && avatarUrl.startsWith('http')
  const avatarWithTimestamp = isUploadedAvatar ? avatarUrl + '?t=' + Date.now() : avatarUrl

  return {
    id: storeUserInfo?.id,
    username: storeUserInfo?.username || 'user',
    nickname: storeUserInfo?.nickname || '',
    name: storeUserInfo?.nickname || storeUserInfo?.username || '用户',
    email: storeUserInfo?.email || '',
    realName: storeUserInfo?.realName || '',
    avatar: avatarWithTimestamp,
    bio: '欢迎来到AI智能营销平台',
    vipLevel: '0',
    vipText: '普通会员'
  }
})

const editForm = ref({
  nickname: '',
  email: '',
  realName: ''
})

// 初始化editForm
const initEditForm = () => {
  editForm.value = {
    nickname: userInfo.value.nickname || '',
    email: userInfo.value.email || '',
    realName: userInfo.value.realName || ''
  }
}

const handleSaveProfile = async () => {
  try {
    await authApi.updateProfile({
      nickname: editForm.value.nickname,
      email: editForm.value.email,
      realName: editForm.value.realName
    })
    // 刷新用户信息
    await userStore.getUserInfo()
    showEditDialog.value = false
    alert('保存成功')
  } catch (error: any) {
    console.error('保存失败:', error)
    if (error.response?.data?.message) {
      alert(error.response.data.message)
    } else {
      alert('保存失败，请重试')
    }
  }
}

// 触发文件选择
const triggerAvatarSelect = () => {
  avatarInputRef.value?.click()
}

// 取消头像上传
const cancelAvatarUpload = () => {
  previewAvatar.value = ''
  showAvatarDialog.value = false
}

// 处理头像文件选择
const handleAvatarSelect = async (event: Event) => {
  const target = event.target as HTMLInputElement
  const file = target.files?.[0]

  if (!file) return

  // 验证文件类型
  const allowedTypes = ['image/jpeg', 'image/png', 'image/gif', 'image/webp']
  if (!allowedTypes.includes(file.type)) {
    alert('请选择 JPG、PNG、GIF 或 WEBP 格式的图片')
    return
  }

  // 验证文件大小（限制为 5MB）
  const maxSize = 5 * 1024 * 1024
  if (file.size > maxSize) {
    alert('图片大小不能超过 5MB')
    return
  }

  // 创建预览
  previewAvatar.value = URL.createObjectURL(file)

  // 上传头像
  await uploadAvatar(file)

  // 清空 input 以便下次可以选择同一文件
  target.value = ''
}

// 上传头像
const uploadAvatar = async (file: File) => {
  if (uploadingAvatar.value) return

  uploadingAvatar.value = true
  try {
    // 使用专门的上传头像接口（一步完成上传和更新）
    const response = await authApi.uploadAvatar(file)
    console.log('上传头像响应:', response)

    if (response?.code === 200) {
      // 刷新用户信息
      await userStore.getUserInfo()
      console.log('用户信息已刷新, 新头像:', userStore.userInfo?.avatar)
      console.log('avatarUrl:', userStore.userInfo?.avatarUrl)
      console.log('userAvatar getter:', userStore.userAvatar)

      showAvatarDialog.value = false
      previewAvatar.value = ''
      alert('头像上传成功')
    } else {
      throw new Error(response?.message || '上传头像失败')
    }
  } catch (error: any) {
    console.error('上传头像失败:', error)
    const errorMessage = error.response?.data?.message || error.message || '上传头像失败'
    alert(errorMessage)
    previewAvatar.value = ''
  } finally {
    uploadingAvatar.value = false
  }
}

const handleChangePassword = async () => {
  // 验证表单
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword || !passwordForm.value.confirmPassword) {
    alert('请填写完整信息')
    return
  }

  if (passwordForm.value.newPassword.length < 6) {
    alert('新密码长度不能少于6位')
    return
  }

  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    alert('两次输入的新密码不一致')
    return
  }

  try {
    await authApi.changePassword({
      oldPassword: passwordForm.value.oldPassword,
      newPassword: passwordForm.value.newPassword
    })
    showPasswordDialog.value = false
    // 清空表单
    passwordForm.value = {
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    }
    alert('密码修改成功，请重新登录')
  } catch (error: any) {
    console.error('修改密码失败:', error)
    if (error.response?.data?.message) {
      alert(error.response.data.message)
    } else {
      alert('修改密码失败，请检查当前密码是否正确')
    }
  }
}

// 图片加载失败处理 - 使用默认头像
const handleImageError = (event: Event) => {
  const img = event.target as HTMLImageElement
  console.warn('头像加载失败:', img.src)
  // 使用默认头像生成逻辑
  const name = userStore.userInfo?.nickname || userStore.userInfo?.username || 'U'
  const initial = name.charAt(0).toUpperCase()
  const colors = ['#667eea', '#764ba2', '#f093fb', '#f5576c', '#4facfe', '#00f2fe', '#43e97b', '#38f9d7']
  const colorIndex = (name.charCodeAt(0) || 0) % colors.length
  const bgColor = colors[colorIndex]
  img.src = `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect fill='${bgColor}' width='100' height='100'/%3E%3Ctext x='50' y='50' font-size='50' text-anchor='middle' dy='.3em' fill='white' font-family='sans-serif'%3E${initial}%3C/text%3E%3C/svg%3E`
}

// 生命周期：组件挂载时获取用户信息
onMounted(async () => {
  if (userStore.isLoggedIn) {
    // 获取用户信息
    await userStore.getUserInfo()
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
  background: transparent;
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
  bottom: -2px;
  right: -2px;
  width: 32px;
  height: 32px;
  background: linear-gradient(135deg, #3B82F6, #2563EB);
  border: 3px solid #1a1a1a;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.4);
  z-index: 10;
}

.avatar-edit:hover {
  background: linear-gradient(135deg, #60A5FA, #3B82F6);
  transform: scale(1.1);
  box-shadow: 0 4px 12px rgba(59, 130, 246, 0.5);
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

/* 右侧主内容 */
.profile-main {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow-y: auto;
  padding: 24px;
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

.settings-item-info {
  padding: 16px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.settings-item-info:last-child {
  border-bottom: none;
}

.info-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.info-label {
  font-size: 14px;
  color: #999;
}

.info-value {
  font-size: 14px;
  color: #fff;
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
  margin-left: auto;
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

.form-group input {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  padding: 12px 16px;
  color: #fff;
  font-size: 14px;
  outline: none;
  transition: all 0.3s;
}

.form-group input:focus {
  border-color: #3B82F6;
  box-shadow: 0 0 0 3px rgba(59, 130, 246, 0.1);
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
.profile-main::-webkit-scrollbar {
  width: 6px;
}

.profile-sidebar::-webkit-scrollbar-track,
.profile-main::-webkit-scrollbar-track {
  background: transparent;
}

.profile-sidebar::-webkit-scrollbar-thumb,
.profile-main::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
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
}
</style>
