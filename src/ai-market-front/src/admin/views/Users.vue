<template>
  <div class="admin-page">
    <div class="page-header">
      <div class="page-search">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/>
          <path d="m21 21-4.35-4.35"/>
        </svg>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索用户名、邮箱、手机号..."
          @keyup.enter="handleSearch"
        >
        <button v-if="searchKeyword" class="clear-btn" @click="clearSearch">×</button>
      </div>
      <div class="page-filters">
        <select v-model="filterRoleId" class="role-filter" @change="handleSearch">
          <option :value="0">全部角色</option>
          <option v-for="role in allRoles" :key="role.id" :value="role.id">{{ role.roleName }}</option>
        </select>
      </div>
      <button class="add-btn" @click="showCreateDialog = true">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        添加用户
      </button>
    </div>

    <div class="table-card">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>用户名</th>
            <th>昵称</th>
            <th>邮箱</th>
            <th>手机号</th>
            <th>角色</th>
            <th>状态</th>
            <th>最后登录</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="9" class="loading-row">
              <div class="spinner"></div>
              <span>加载中...</span>
            </td>
          </tr>
          <tr v-else-if="users.length === 0">
            <td colspan="9" class="empty-row">暂无用户数据</td>
          </tr>
          <tr v-else v-for="user in users" :key="user.id">
            <td>{{ user.id }}</td>
            <td>{{ user.username }}</td>
            <td>{{ user.nickname || '-' }}</td>
            <td>{{ user.email || '-' }}</td>
            <td>{{ user.phone || '-' }}</td>
            <td>
              <span v-if="user.roles && user.roles.length" class="role-tags">
                <span v-for="role in user.roles" :key="role.id" class="role-tag">{{ role.roleName }}</span>
              </span>
              <span v-else class="text-muted">-</span>
            </td>
            <td>
              <span class="status-badge" :class="user.status === 1 ? 'success' : 'danger'">
                {{ user.status === 1 ? '正常' : '禁用' }}
              </span>
            </td>
            <td>
              <span v-if="user.lastLoginAt" class="text-muted">{{ formatDate(user.lastLoginAt) }}</span>
              <span v-else class="text-muted">-</span>
            </td>
            <td>
              <div class="action-buttons">
                <button class="action-btn edit" @click="editUser(user)" title="编辑">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                    <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                  </svg>
                </button>
                <button class="action-btn role" @click="assignUserRoles(user)" title="分配角色">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                  </svg>
                </button>
                <button class="action-btn reset" @click="resetUserPassword(user)" title="重置密码">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                    <path d="M7 11V7a5 5 0 0 1 10 0v4"/>
                  </svg>
                </button>
                <button
                  class="action-btn"
                  :class="user.status === 1 ? 'disable' : 'enable'"
                  @click="toggleUserStatus(user)"
                  :title="user.status === 1 ? '禁用' : '启用'"
                >
                  <svg v-if="user.status === 1" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
                    <line x1="9" y1="9" x2="15" y2="15"/>
                    <line x1="15" y1="9" x2="9" y2="15"/>
                  </svg>
                  <svg v-else width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
                    <polyline points="22 4 12 14.01 9 11.01"/>
                  </svg>
                </button>
                <button class="action-btn delete" @click="deleteUser(user)" title="删除">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="3 6 5 6 21 6"/>
                    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                  </svg>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <div class="pagination" v-if="totalPages > 1">
      <button class="page-btn" :disabled="currentPage === 0" @click="changePage(currentPage - 1)">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="15 18 9 12 15 6"/>
        </svg>
      </button>
      <span class="page-info">第 {{ currentPage + 1 }} 页，共 {{ totalPages }} 页</span>
      <button class="page-btn" :disabled="currentPage >= totalPages - 1" @click="changePage(currentPage + 1)">
        <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <polyline points="9 18 15 12 9 6"/>
        </svg>
      </button>
    </div>

    <!-- 创建/编辑用户弹窗 -->
    <div v-if="showCreateDialog || showEditDialog" class="dialog-overlay" @click.self="closeDialog">
      <div class="dialog">
        <div class="dialog-header">
          <h3>{{ showEditDialog ? '编辑用户' : '添加用户' }}</h3>
          <button class="close-btn" @click="closeDialog">×</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="saveUser">
            <div class="form-group">
              <label>用户名 <span class="required">*</span></label>
              <input
                v-model="formData.username"
                type="text"
                placeholder="请输入用户名"
                :disabled="showEditDialog"
                required
                minlength="3"
                maxlength="20"
                pattern="^[a-zA-Z0-9_]+$"
                title="用户名只能包含字母、数字和下划线"
              >
            </div>
            <div class="form-group" v-if="!showEditDialog">
              <label>密码 <span class="required">*</span></label>
              <input
                v-model="formData.password"
                type="password"
                placeholder="请输入密码（6-20位）"
                required
                minlength="6"
                maxlength="20"
              >
            </div>
            <div class="form-group">
              <label>昵称</label>
              <input
                v-model="formData.nickname"
                type="text"
                placeholder="请输入昵称"
                maxlength="50"
              >
            </div>
            <div class="form-group">
              <label>真实姓名</label>
              <input
                v-model="formData.realName"
                type="text"
                placeholder="请输入真实姓名"
                maxlength="50"
              >
            </div>
            <div class="form-group">
              <label>邮箱</label>
              <input
                v-model="formData.email"
                type="email"
                placeholder="请输入邮箱"
              >
            </div>
            <div class="form-group">
              <label>手机号</label>
              <input
                v-model="formData.phone"
                type="tel"
                placeholder="请输入手机号"
                pattern="^1[3-9]\d{9}$"
                title="请输入正确的手机号"
              >
            </div>
            <div class="form-group" v-if="!showEditDialog">
              <label>角色</label>
              <div class="checkbox-group">
                <label v-for="role in allRoles" :key="role.id" class="checkbox-label">
                  <input type="checkbox" :value="role.id" v-model="formData.roleIds">
                  <span>{{ role.roleName }}</span>
                </label>
              </div>
            </div>
            <div class="dialog-footer">
              <button type="button" class="btn-secondary" @click="closeDialog">取消</button>
              <button type="submit" class="btn-primary" :disabled="saving">
                {{ saving ? '保存中...' : '保存' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 角色分配弹窗 -->
    <div v-if="showRoleDialog" class="dialog-overlay" @click.self="showRoleDialog = false">
      <div class="dialog">
        <div class="dialog-header">
          <h3>分配角色 - {{ currentUser?.username }}</h3>
          <button class="close-btn" @click="showRoleDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <div class="checkbox-group">
            <label v-for="role in allRoles" :key="role.id" class="checkbox-label">
              <input type="checkbox" :value="role.id" v-model="selectedRoleIds">
              <span>{{ role.roleName }} ({{ role.roleCode }})</span>
            </label>
          </div>
          <div class="dialog-footer">
            <button type="button" class="btn-secondary" @click="showRoleDialog = false">取消</button>
            <button type="button" class="btn-primary" :disabled="saving" @click="saveRoles">
              {{ saving ? '保存中...' : '保存' }}
            </button>
          </div>
        </div>
      </div>
    </div>

    <!-- 密码重置弹窗 -->
    <div v-if="showPasswordDialog" class="dialog-overlay" @click.self="showPasswordDialog = false">
      <div class="dialog dialog-sm">
        <div class="dialog-header">
          <h3>重置密码</h3>
          <button class="close-btn" @click="showPasswordDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <div v-if="newPassword" class="password-result">
            <p>新密码已生成，请妥善保管：</p>
            <div class="password-display">
              <code>{{ newPassword }}</code>
              <button class="copy-btn" @click="copyPassword">复制</button>
            </div>
          </div>
          <div v-else class="password-confirm">
            <p>确定要重置用户 <strong>{{ currentUser?.username }}</strong> 的密码吗？</p>
            <p class="text-muted">重置后将生成随机密码</p>
            <div class="dialog-footer">
              <button type="button" class="btn-secondary" @click="showPasswordDialog = false">取消</button>
              <button type="button" class="btn-primary" :disabled="saving" @click="confirmResetPassword">
                {{ saving ? '重置中...' : '确定重置' }}
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 确认删除弹窗 -->
    <div v-if="showDeleteDialog" class="dialog-overlay" @click.self="showDeleteDialog = false">
      <div class="dialog dialog-sm">
        <div class="dialog-header">
          <h3>确认删除</h3>
          <button class="close-btn" @click="showDeleteDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <p>确定要删除用户 <strong>{{ currentUser?.username }}</strong> 吗？</p>
          <p class="text-warning">此操作不可恢复！</p>
          <div class="dialog-footer">
            <button type="button" class="btn-secondary" @click="showDeleteDialog = false">取消</button>
            <button type="button" class="btn-danger" :disabled="deleting" @click="confirmDelete">
              {{ deleting ? '删除中...' : '确定删除' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { adminUserApi, adminRoleApi, type AdminUserData, type RoleData } from '@/shared/api'
import { useToast } from '@/shared/composables/useToast'
import { useConfirm } from '@/shared/composables/useConfirm'

const toast = useToast()
const { confirm } = useConfirm()
// 数据状态
const users = ref<AdminUserData[]>([])
const allRoles = ref<RoleData[]>([])
const loading = ref(false)
const saving = ref(false)
const deleting = ref(false)

// 分页状态
const currentPage = ref(0)
const pageSize = ref(10)
const totalPages = ref(0)
const totalItems = ref(0)

// 搜索与筛选
const searchKeyword = ref('')
const filterRoleId = ref(0)

// 弹窗状态
const showCreateDialog = ref(false)
const showEditDialog = ref(false)
const showRoleDialog = ref(false)
const showPasswordDialog = ref(false)
const showDeleteDialog = ref(false)

// 当前操作的用户
const currentUser = ref<AdminUserData | null>(null)

// 表单数据
const formData = reactive({
  username: '',
  password: '',
  nickname: '',
  realName: '',
  email: '',
  phone: '',
  roleIds: [] as number[]
})

// 角色选择
const selectedRoleIds = ref<number[]>([])
const newPassword = ref('')

// 加载用户列表
const loadUsers = async () => {
  loading.value = true
  try {
    const res = await adminUserApi.getPage({
      page: currentPage.value,
      size: pageSize.value,
      username: searchKeyword.value || undefined,
      roleId: filterRoleId.value || undefined
    })
    if (res.code === 200) {
      users.value = res.data.records
      totalItems.value = res.data.total
      totalPages.value = Math.ceil(res.data.total / pageSize.value)
    }
  } catch (error) {
    console.error('加载用户列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载角色列表
const loadRoles = async () => {
  try {
    const res = await adminRoleApi.getList()
    if (res.code === 200) {
      allRoles.value = res.data
    }
  } catch (error) {
    console.error('加载角色列表失败:', error)
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 0
  loadUsers()
}

// 清除搜索
const clearSearch = () => {
  searchKeyword.value = ''
  filterRoleId.value = 0
  currentPage.value = 0
  loadUsers()
}

// 分页
const changePage = (page: number) => {
  if (page < 0 || page >= totalPages.value) return
  currentPage.value = page
  loadUsers()
}

// 重置表单
const resetForm = () => {
  formData.username = ''
  formData.password = ''
  formData.nickname = ''
  formData.realName = ''
  formData.email = ''
  formData.phone = ''
  formData.roleIds = []
}

// 关闭弹窗
const closeDialog = () => {
  showCreateDialog.value = false
  showEditDialog.value = false
  resetForm()
}

// 编辑用户
const editUser = (user: AdminUserData) => {
  currentUser.value = user
  formData.username = user.username
  formData.nickname = user.nickname || ''
  formData.realName = user.realName || ''
  formData.email = user.email || ''
  formData.phone = user.phone || ''
  showEditDialog.value = true
}

// 保存用户
const saveUser = async () => {
  saving.value = true
  try {
    if (showEditDialog.value && currentUser.value) {
      // 更新用户
      await adminUserApi.update(currentUser.value.id, {
        nickname: formData.nickname || undefined,
        realName: formData.realName || undefined,
        email: formData.email || undefined,
        phone: formData.phone || undefined
      })
    } else {
      // 创建用户
      await adminUserApi.create({
        username: formData.username,
        password: formData.password,
        nickname: formData.nickname || undefined,
        realName: formData.realName || undefined,
        email: formData.email || undefined,
        phone: formData.phone || undefined,
        roleIds: formData.roleIds.length > 0 ? formData.roleIds : undefined
      })
    }
    closeDialog()
    loadUsers()
  } catch (error) {
    console.error('保存用户失败:', error)
  } finally {
    saving.value = false
  }
}

// 分配角色
const assignUserRoles = async (user: AdminUserData) => {
  currentUser.value = user
  selectedRoleIds.value = []

  // 加载用户当前角色
  if (user.roles && user.roles.length > 0) {
    selectedRoleIds.value = user.roles.map(r => r.id)
  } else {
    try {
      const res = await adminUserApi.getRoles(user.id)
      if (res.code === 200) {
        selectedRoleIds.value = res.data.map(r => r.id)
      }
    } catch (error) {
      console.error('加载用户角色失败:', error)
    }
  }

  showRoleDialog.value = true
}

// 保存角色
const saveRoles = async () => {
  if (!currentUser.value) return
  saving.value = true
  try {
    await adminUserApi.assignRoles(currentUser.value.id, selectedRoleIds.value)
    showRoleDialog.value = false
    loadUsers()
  } catch (error) {
    console.error('分配角色失败:', error)
  } finally {
    saving.value = false
  }
}

// 重置密码
const resetUserPassword = (user: AdminUserData) => {
  currentUser.value = user
  newPassword.value = ''
  showPasswordDialog.value = true
}

// 确认重置密码
const confirmResetPassword = async () => {
  if (!currentUser.value) return
  saving.value = true
  try {
    const res = await adminUserApi.resetPassword(currentUser.value.id)
    if (res.code === 200) {
      newPassword.value = res.data.password
    }
  } catch (error) {
    console.error('重置密码失败:', error)
    showPasswordDialog.value = false
  } finally {
    saving.value = false
  }
}

// 复制密码
const copyPassword = () => {
  navigator.clipboard.writeText(newPassword.value)
  toast.success('密码已复制到剪贴板')
  showPasswordDialog.value = false
}

// 切换用户状态
const toggleUserStatus = async (user: AdminUserData) => {
  const newStatus = user.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '禁用'
  if (!await confirm({ message: `确定要${action}用户 ${user.username} 吗？`, type: 'warning' })) return

  try {
    await adminUserApi.updateStatus(user.id, newStatus)
    loadUsers()
  } catch (error) {
    console.error('更新用户状态失败:', error)
  }
}

// 删除用户
const deleteUser = (user: AdminUserData) => {
  currentUser.value = user
  showDeleteDialog.value = true
}

// 确认删除
const confirmDelete = async () => {
  if (!currentUser.value) return
  deleting.value = true
  try {
    await adminUserApi.delete(currentUser.value.id)
    showDeleteDialog.value = false
    loadUsers()
  } catch (error) {
    console.error('删除用户失败:', error)
  } finally {
    deleting.value = false
  }
}

// 格式化日期
const formatDate = (dateStr: string) => {
  if (!dateStr) return '-'
  const date = new Date(dateStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()
  const days = Math.floor(diff / (1000 * 60 * 60 * 24))
  if (days === 0) return '今天'
  if (days === 1) return '昨天'
  if (days < 7) return `${days}天前`
  return date.toLocaleDateString('zh-CN')
}

onMounted(() => {
  loadUsers()
  loadRoles()
})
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
  position: relative;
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

.clear-btn {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.5);
  font-size: 18px;
  cursor: pointer;
  padding: 0;
  width: 20px;
  height: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.clear-btn:hover {
  color: #fff;
}

.page-filters {
  display: flex;
  align-items: center;
}

.role-filter {
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  cursor: pointer;
  min-width: 140px;
}

.role-filter:focus {
  outline: none;
  border-color: rgba(245, 158, 11, 0.5);
}

.role-filter option {
  background: #1a1a2e;
  color: #fff;
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 8px;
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

.loading-row,
.empty-row {
  text-align: center;
  padding: 40px !important;
  color: rgba(255, 255, 255, 0.4);
}

.loading-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
}

.spinner {
  width: 20px;
  height: 20px;
  border: 2px solid rgba(255, 255, 255, 0.1);
  border-top-color: #F59E0B;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.text-muted {
  color: rgba(255, 255, 255, 0.4);
}

.text-warning {
  color: #F59E0B;
}

.role-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 4px;
}

.role-tag {
  padding: 2px 8px;
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
  border-radius: 4px;
  font-size: 12px;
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

.status-badge.danger {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
}

.action-buttons {
  display: flex;
  gap: 6px;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn:hover {
  transform: scale(1.1);
}

.action-btn.edit {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.action-btn.role {
  background: rgba(139, 92, 246, 0.15);
  color: #8B5CF6;
}

.action-btn.reset {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.action-btn.disable {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
}

.action-btn.enable {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.action-btn.delete {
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
  display: flex;
  align-items: center;
  padding: 8px 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.page-btn:disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.page-info {
  font-size: 13px;
  color: rgba(255, 255, 255, 0.5);
}

/* 弹窗样式 */
.dialog-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
}

.dialog {
  width: 480px;
  max-width: 90vw;
  max-height: 90vh;
  background: rgba(30, 30, 50, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  overflow: hidden;
}

.dialog-sm {
  width: 380px;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.dialog-header h3 {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.close-btn {
  background: none;
  border: none;
  font-size: 24px;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  padding: 0;
  width: 30px;
  height: 30px;
  display: flex;
  align-items: center;
  justify-content: center;
}

.close-btn:hover {
  color: #fff;
}

.dialog-body {
  padding: 24px;
  max-height: calc(90vh - 140px);
  overflow-y: auto;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.required {
  color: #EF4444;
}

.form-group input[type="text"],
.form-group input[type="email"],
.form-group input[type="tel"],
.form-group input[type="password"] {
  width: 100%;
  padding: 10px 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  box-sizing: border-box;
}

.form-group input:focus {
  outline: none;
  border-color: rgba(245, 158, 11, 0.5);
}

.form-group input:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.checkbox-group {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
}

.checkbox-label input[type="checkbox"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  margin-top: 24px;
}

.btn-secondary,
.btn-primary,
.btn-danger {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.7);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.15);
}

.btn-primary {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  color: #fff;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 15px rgba(245, 158, 11, 0.3);
}

.btn-primary:disabled,
.btn-danger:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-danger {
  background: #EF4444;
  color: #fff;
}

.btn-danger:hover:not(:disabled) {
  background: #DC2626;
}

/* 密码重置结果 */
.password-result p {
  margin-bottom: 12px;
  color: rgba(255, 255, 255, 0.7);
}

.password-display {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 8px;
}

.password-display code {
  flex: 1;
  padding: 8px 12px;
  background: rgba(0, 0, 0, 0.3);
  border-radius: 6px;
  font-family: monospace;
  font-size: 16px;
  color: #10B981;
  word-break: break-all;
}

.copy-btn {
  padding: 8px 16px;
  background: rgba(59, 130, 246, 0.2);
  border: none;
  border-radius: 6px;
  color: #3B82F6;
  cursor: pointer;
  font-size: 14px;
}

.copy-btn:hover {
  background: rgba(59, 130, 246, 0.3);
}

.password-confirm {
  text-align: center;
}

.password-confirm p {
  margin-bottom: 8px;
  color: rgba(255, 255, 255, 0.7);
}
</style>
