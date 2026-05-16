<template>
  <div class="profile-page">
    <!-- 侧边栏 -->
    <AppSidebar v-model="activeNav" :member-info="memberInfo" :key="`sidebar-${userStore.userPoints}`" />

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 装饰背景元素 -->
      <div class="bg-decoration">
        <div class="decoration-orb orb-1"></div>
        <div class="decoration-orb orb-2"></div>
        <div class="decoration-orb orb-3"></div>
      </div>

      <!-- 内容网格 -->
      <div class="content-grid">
        <!-- 左上：头像卡片 -->
        <div class="card avatar-card">
          <div class="card-glow"></div>
          <div class="avatar-section">
            <div class="avatar-wrapper">
              <img :src="userInfo.avatar" :alt="userInfo.name" @error="handleImageError">
              <button class="avatar-edit" @click="showAvatarDialog = true">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 20h9"/>
                  <path d="M16.5 3.5a2.121 2.121 0 0 1 3 3L7 19l-4 1 1-4 9.5-9.5z"/>
                </svg>
              </button>
            </div>
            <h2 class="user-name">{{ userInfo.name }}</h2>
            <p class="user-email">{{ userInfo.email || '未设置邮箱' }}</p>
          </div>
        </div>

        <!-- 右上：积分卡片 -->
        <div class="card points-card">
          <div class="card-glow" style="background: linear-gradient(135deg, #F59E0B, #EF4444);"></div>
          <div class="points-header">
            <div class="points-icon">
              <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
              </svg>
            </div>
            <div class="points-info">
              <span class="points-label">当前积分</span>
              <span class="points-value">{{ memberInfo.points }}</span>
            </div>
          </div>
          <div class="level-bar">
            <div class="level-progress" :style="{ width: Math.min((userStore.pointsInfo?.level || 1) * 10, 100) + '%' }"></div>
          </div>
          <div class="level-text">Lv.{{ userStore.pointsInfo?.level || 1 }}</div>
          <button class="recharge-btn" @click="router.push('/points')">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M21 12V7H5a2 2 0 0 1 0-4h14v4"/>
              <path d="M3 5v14a2 2 0 0 0 2 2h16v-5"/>
            </svg>
            充值积分
          </button>
        </div>

        <!-- 右侧：个人信息展示 -->
        <div class="card info-card">
          <div class="card-header">
            <h3>个人信息</h3>
            <button class="edit-link" @click="showEditDialog = true">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
              </svg>
              编辑
            </button>
          </div>
          <div class="info-grid">
            <div class="info-item">
              <span class="info-icon">👤</span>
              <div class="info-details">
                <span class="info-label">用户名</span>
                <span class="info-value">{{ userInfo.username }}</span>
              </div>
            </div>
            <div class="info-item">
              <span class="info-icon">✨</span>
              <div class="info-details">
                <span class="info-label">昵称</span>
                <span class="info-value">{{ userInfo.nickname || '未设置' }}</span>
              </div>
            </div>
            <div class="info-item">
              <span class="info-icon">📧</span>
              <div class="info-details">
                <span class="info-label">邮箱</span>
                <span class="info-value">{{ userInfo.email || '未设置' }}</span>
              </div>
            </div>
            <div class="info-item">
              <span class="info-icon">🆔</span>
              <div class="info-details">
                <span class="info-label">真实姓名</span>
                <span class="info-value">{{ userInfo.realName || '未设置' }}</span>
              </div>
            </div>
          </div>

          <!-- 快捷操作（内嵌在个人信息卡片中） -->
          <div class="quick-actions-section">
            <h4 class="section-title">快捷操作</h4>
            <div class="inline-actions">
              <button class="inline-action-btn" @click="showEditDialog = true">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                  <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                </svg>
                编辑资料
              </button>
              <button class="inline-action-btn" @click="showAvatarDialog = true">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="3" width="18" height="18" rx="2"/>
                  <circle cx="8.5" cy="8.5" r="1.5"/>
                  <path d="M21 15l-5-5L5 21"/>
                </svg>
                更换头像
              </button>
              <button class="inline-action-btn" @click="showPasswordDialog = true">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="11" width="18" height="11" rx="2"/>
                  <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                </svg>
                修改密码
              </button>
              <button class="inline-action-btn" @click="router.push('/assets')">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M21 16V8a2 2 0 0 0-1-1.73l-7-4a2 2 0 0 0-2 0l-7 4A2 2 0 0 0 3 9v7m4-6v6"/>
                  <path d="M3 21v-8a2 2 0 0 1 .56-1.43l6.28-6.28a2 2 0 0 1 2.83 0l6.44 6.44A2 2 0 0 1 21 13z"/>
                </svg>
                我的资产
              </button>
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
        <p class="upload-tip">支持 JPG、PNG 格式，建议尺寸 200x200 像素，最大10MB</p>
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
import { useToast } from '@/shared/composables/useToast'

const toast = useToast()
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
    toast.success('保存成功')
  } catch (error: any) {
    console.error('保存失败:', error)
    if (error.response?.data?.message) {
      toast.error(error.response.data.message)
    } else {
      toast.error('保存失败，请重试')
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
    toast.warning('请选择 JPG、PNG、GIF 或 WEBP 格式的图片')
    return
  }

  // 验证文件大小（限制为 10MB）
  const maxSize = 10 * 1024 * 1024
  if (file.size > maxSize) {
    toast.warning('图片大小不能超过 10MB')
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
      toast.success('头像上传成功')
    } else {
      throw new Error(response?.message || '上传头像失败')
    }
  } catch (error: any) {
    console.error('上传头像失败:', error)
    const errorMessage = error.response?.data?.message || error.message || '上传头像失败'
    toast.error(errorMessage)
    previewAvatar.value = ''
  } finally {
    uploadingAvatar.value = false
  }
}

const handleChangePassword = async () => {
  // 验证表单
  if (!passwordForm.value.oldPassword || !passwordForm.value.newPassword || !passwordForm.value.confirmPassword) {
    toast.warning('请填写完整信息')
    return
  }

  if (passwordForm.value.newPassword.length < 6) {
    toast.warning('新密码长度不能少于6位')
    return
  }

  if (passwordForm.value.newPassword !== passwordForm.value.confirmPassword) {
    toast.warning('两次输入的新密码不一致')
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
    toast.success('密码修改成功，请重新登录')
  } catch (error: any) {
    console.error('修改密码失败:', error)
    if (error.response?.data?.message) {
      toast.error(error.response.data.message)
    } else {
      toast.error('修改密码失败，请检查当前密码是否正确')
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
  position: relative;
  overflow-y: auto;
  overflow-x: hidden;
}

/* 装饰背景 */
.bg-decoration {
  position: absolute;
  inset: 0;
  pointer-events: none;
  overflow: hidden;
}

.decoration-orb {
  position: absolute;
  border-radius: 50%;
  filter: blur(80px);
  opacity: 0.3;
  animation: float 20s ease-in-out infinite;
}

.orb-1 {
  width: 400px;
  height: 400px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  top: -100px;
  right: -100px;
  animation-delay: 0s;
}

.orb-2 {
  width: 300px;
  height: 300px;
  background: linear-gradient(135deg, #f093fb, #f5576c);
  bottom: -50px;
  left: -50px;
  animation-delay: -7s;
}

.orb-3 {
  width: 250px;
  height: 250px;
  background: linear-gradient(135deg, #4facfe, #00f2fe);
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  animation-delay: -14s;
}

@keyframes float {
  0%, 100% {
    transform: translate(0, 0) scale(1);
  }
  25% {
    transform: translate(30px, -30px) scale(1.05);
  }
  50% {
    transform: translate(-20px, 20px) scale(0.95);
  }
  75% {
    transform: translate(20px, 30px) scale(1.02);
  }
}

/* 内容网格 */
.content-grid {
  position: relative;
  z-index: 1;
  display: grid;
  grid-template-columns: repeat(3, 1fr);
  gap: 24px;
  padding: 40px;
  align-items: start;
}

/* 通用卡片样式 */
.card {
  background: rgba(20, 20, 25, 0.8);
  backdrop-filter: blur(20px);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 24px;
  padding: 28px;
  position: relative;
  overflow: hidden;
  transition: all 0.3s ease;
}

.card:hover {
  border-color: rgba(255, 255, 255, 0.15);
  transform: translateY(-2px);
}

.card-glow {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  height: 100px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  opacity: 0.2;
  filter: blur(40px);
}

/* 头像卡片 */
.avatar-card {
  grid-column: 1;
  grid-row: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  min-height: 280px;
}

.avatar-section {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.avatar-wrapper {
  position: relative;
  margin-bottom: 20px;
}

.avatar-wrapper img {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  border: 4px solid rgba(102, 126, 234, 0.3);
  object-fit: cover;
  box-shadow: 0 8px 32px rgba(102, 126, 234, 0.3);
}

.avatar-edit {
  position: absolute;
  bottom: 0;
  right: 0;
  width: 36px;
  height: 36px;
  background: linear-gradient(135deg, #667eea, #764ba2);
  border: 3px solid rgba(20, 20, 25, 0.8);
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  cursor: pointer;
  transition: all 0.3s;
}

.avatar-edit:hover {
  transform: scale(1.1);
  box-shadow: 0 4px 16px rgba(102, 126, 234, 0.5);
}

.user-name {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 8px;
}

.user-email {
  font-size: 14px;
  color: #999;
}

/* 积分卡片 */
.points-card {
  grid-column: 2;
  grid-row: 1;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  min-height: 280px;
}

.points-header {
  display: flex;
  align-items: center;
  gap: 20px;
}

.points-icon {
  width: 64px;
  height: 64px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border-radius: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.points-info {
  display: flex;
  flex-direction: column;
}

.points-label {
  font-size: 14px;
  color: #999;
}

.points-value {
  font-size: 42px;
  font-weight: 800;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.level-bar {
  height: 6px;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
  overflow: hidden;
  margin-bottom: 12px;
}

.level-progress {
  height: 100%;
  background: linear-gradient(90deg, #F59E0B, #EF4444);
  border-radius: 3px;
  transition: width 0.5s ease;
}

.level-text {
  font-size: 13px;
  color: #999;
  margin-bottom: auto;
}

.recharge-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  padding: 16px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border: none;
  border-radius: 16px;
  color: #fff;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.3s;
}

.recharge-btn:hover {
  opacity: 0.9;
  transform: translateY(-2px);
  box-shadow: 0 8px 24px rgba(245, 158, 11, 0.3);
}

/* 信息卡片 */
.info-card {
  grid-column: 3;
  grid-row: 1;
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
}

.card-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.edit-link {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: rgba(102, 126, 234, 0.15);
  border: 1px solid rgba(102, 126, 234, 0.3);
  border-radius: 12px;
  color: #a78bfa;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.3s;
}

.edit-link:hover {
  background: rgba(102, 126, 234, 0.25);
}

.info-grid {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.info-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 16px;
  border: 1px solid rgba(255, 255, 255, 0.05);
  transition: all 0.3s;
}

.info-item:hover {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.1);
}

.info-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 14px;
}

.info-details {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.info-label {
  font-size: 12px;
  color: #999;
}

.info-value {
  font-size: 15px;
  color: #fff;
  font-weight: 500;
}

/* 快捷操作（内嵌在个人信息卡片） */
.quick-actions-section {
  margin-top: 28px;
  padding-top: 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: #999;
  margin-bottom: 16px;
}

.inline-actions {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
}

.inline-action-btn {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 14px;
  color: #ccc;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.25s;
}

.inline-action-btn:hover {
  background: rgba(255, 255, 255, 0.06);
  border-color: rgba(102, 126, 234, 0.3);
  color: #fff;
  transform: translateY(-1px);
}

/* 表单样式 */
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
  border-radius: 12px;
  padding: 14px 18px;
  color: #fff;
  font-size: 14px;
  outline: none;
  transition: all 0.3s;
}

.form-group input:focus {
  border-color: #667eea;
  box-shadow: 0 0 0 3px rgba(102, 126, 234, 0.15);
}

/* 头像上传 */
.avatar-upload {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24px;
}

.avatar-preview {
  width: 140px;
  height: 140px;
  border-radius: 50%;
  overflow: hidden;
  border: 4px solid rgba(102, 126, 234, 0.3);
}

.avatar-preview img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.upload-actions {
  display: flex;
  flex-direction: column;
  gap: 12px;
  width: 100%;
}

.upload-tip {
  font-size: 12px;
  color: #666;
  text-align: center;
}

/* 滚动条 */
.main-content::-webkit-scrollbar {
  width: 8px;
}

.main-content::-webkit-scrollbar-track {
  background: transparent;
}

.main-content::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 4px;
}

.main-content::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.25);
}

/* 响应式 */
@media (max-width: 1400px) {
  .content-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .info-card {
    grid-column: 1 / span 2;
    grid-row: 2;
  }

  .inline-actions {
    grid-template-columns: repeat(4, 1fr);
  }
}

@media (max-width: 768px) {
  .content-grid {
    grid-template-columns: 1fr;
    padding: 20px;
    gap: 16px;
  }

  .avatar-card,
  .points-card,
  .info-card {
    grid-column: 1;
    grid-row: auto;
  }

  .inline-actions {
    grid-template-columns: repeat(2, 1fr);
  }
}
</style>
