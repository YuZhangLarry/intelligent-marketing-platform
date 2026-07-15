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
          placeholder="搜索角色名称、角色代码..."
          @keyup.enter="handleSearch"
        >
        <button v-if="searchKeyword" class="clear-btn" @click="clearSearch">×</button>
      </div>
      <button class="add-btn" @click="openCreateDialog">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        添加角色
      </button>
    </div>

    <div class="table-card">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>角色名称</th>
            <th>角色代码</th>
            <th>权限数量</th>
            <th>状态</th>
            <th>创建时间</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="loading">
            <td colspan="7" class="loading-row">
              <div class="spinner"></div>
              <span>加载中...</span>
            </td>
          </tr>
          <tr v-else-if="filteredRoles.length === 0">
            <td colspan="7" class="empty-row">暂无角色数据</td>
          </tr>
          <tr v-else v-for="role in paginatedRoles" :key="role.id">
            <td>{{ role.id }}</td>
            <td>{{ role.roleName }}</td>
            <td>
              <code class="code-badge">{{ role.roleCode }}</code>
            </td>
            <td>
              <span class="permission-count">
                <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <rect x="3" y="11" width="18" height="11" rx="2" ry="2"/>
                  <path d="M7 11V7a5 5 0 0110 0v4"/>
                </svg>
                {{ role.permissions?.length || 0 }} 项
              </span>
            </td>
            <td>
              <span class="status-badge" :class="role.status === 1 ? 'success' : 'danger'">
                {{ role.status === 1 ? '启用' : '禁用' }}
              </span>
            </td>
            <td class="text-muted">{{ formatDate(role.createdAt) }}</td>
            <td>
              <div class="action-buttons">
                <button class="action-btn edit" @click="editRole(role)" title="编辑">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                    <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                  </svg>
                </button>
                <button class="action-btn permission" @click="assignPermissions(role)" title="分配权限">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M12 22s8-4 8-10V5l-8-3-8 3v7c0 6 8 10 8 10z"/>
                  </svg>
                </button>
                <button
                  class="action-btn"
                  :class="role.status === 1 ? 'disable' : 'enable'"
                  @click="toggleRoleStatus(role)"
                  :title="role.status === 1 ? '禁用' : '启用'"
                >
                  <svg v-if="role.status === 1" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <rect x="3" y="3" width="18" height="18" rx="2" ry="2"/>
                    <line x1="9" y1="9" x2="15" y2="15"/>
                    <line x1="15" y1="9" x2="9" y2="15"/>
                  </svg>
                  <svg v-else width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M22 11.08V12a10 10 0 1 1-5.93-9.14"/>
                    <polyline points="22 4 12 14.01 9 11.01"/>
                  </svg>
                </button>
                <button class="action-btn delete" @click="deleteRole(role)" title="删除">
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

    <!-- 创建/编辑角色弹窗 -->
    <div v-if="showRoleDialog" class="dialog-overlay" @click.self="closeRoleDialog">
      <div class="dialog dialog-lg">
        <div class="dialog-header">
          <h3>{{ isEditMode ? '编辑角色' : '添加角色' }}</h3>
          <button class="close-btn" @click="closeRoleDialog">×</button>
        </div>
        <div class="dialog-body">
          <form @submit.prevent="saveRole">
            <div class="form-row">
              <div class="form-group">
                <label>角色名称 <span class="required">*</span></label>
                <input
                  v-model="formData.roleName"
                  type="text"
                  placeholder="请输入角色名称"
                  required
                  maxlength="50"
                >
              </div>
              <div class="form-group">
                <label>角色代码 <span class="required">*</span></label>
                <input
                  v-model="formData.roleCode"
                  type="text"
                  placeholder="如: ROLE_ADMIN"
                  :disabled="isEditMode"
                  required
                  pattern="^[A-Z_]+$"
                  title="角色代码只能包含大写字母和下划线"
                  maxlength="50"
                >
              </div>
            </div>
            <div class="form-group">
              <label>角色描述</label>
              <input
                v-model="formData.description"
                type="text"
                placeholder="请输入角色描述"
                maxlength="200"
              >
            </div>
            <div class="form-group">
              <label>排序</label>
              <input
                v-model.number="formData.sortOrder"
                type="number"
                placeholder="排序值，越小越靠前"
                min="0"
              >
            </div>
            <div class="dialog-footer">
              <button type="button" class="btn-secondary" @click="closeRoleDialog">取消</button>
              <button type="submit" class="btn-primary" :disabled="saving">
                {{ saving ? '保存中...' : '保存' }}
              </button>
            </div>
          </form>
        </div>
      </div>
    </div>

    <!-- 权限分配弹窗 -->
    <div v-if="showPermissionDialog" class="dialog-overlay" @click.self="closePermissionDialog">
      <div class="dialog dialog-lg">
        <div class="dialog-header">
          <h3>分配权限 - {{ currentRole?.roleName }}</h3>
          <button class="close-btn" @click="closePermissionDialog">×</button>
        </div>
        <div class="dialog-body">
          <div class="permission-search">
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="11" cy="11" r="8"/>
              <path d="m21 21-4.35-4.35"/>
            </svg>
            <input
              v-model="permissionSearch"
              type="text"
              placeholder="搜索权限..."
            >
          </div>
          <div class="permission-tree">
            <div v-for="module in filteredPermissionModules" :key="module.name" class="permission-module">
              <div class="module-header">
                <input
                  type="checkbox"
                  :id="'module-' + module.name"
                  :checked="isModuleAllSelected(module)"
                  @change="toggleModule(module)"
                >
                <label :for="'module-' + module.name">{{ module.label }}</label>
              </div>
              <div class="module-permissions">
                <label v-for="perm in module.permissions" :key="perm.id" class="permission-label">
                  <input
                    type="checkbox"
                    :value="perm.id"
                    v-model="selectedPermissionIds"
                  >
                  <span>{{ perm.permissionName }}</span>
                  <span class="permission-code">{{ perm.permissionCode }}</span>
                </label>
              </div>
            </div>
          </div>
          <div class="selected-summary">
            已选择 {{ selectedPermissionIds.length }} 项权限
          </div>
          <div class="dialog-footer">
            <button type="button" class="btn-secondary" @click="closePermissionDialog">取消</button>
            <button type="button" class="btn-primary" :disabled="saving" @click="savePermissions">
              {{ saving ? '保存中...' : '保存' }}
            </button>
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
          <p>确定要删除角色 <strong>{{ currentRole?.roleName }}</strong> 吗？</p>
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
import { ref, reactive, computed, onMounted } from 'vue'
import { adminRoleApi, adminPermissionApi } from '@/shared/api'
import type { RoleData, PermissionData } from '@/shared/api'
import { useConfirm } from '@/shared/composables/useConfirm'

const { confirm } = useConfirm()
// 权限模块
interface PermissionModule {
  name: string
  label: string
  permissions: PermissionData[]
}

// 数据状态
const roles = ref<RoleData[]>([])
const loading = ref(false)
const saving = ref(false)
const deleting = ref(false)
const total = ref(0)

// 分页状态
const currentPage = ref(0)
const pageSize = ref(10)

// 搜索状态
const searchKeyword = ref('')

// 弹窗状态
const showRoleDialog = ref(false)
const showPermissionDialog = ref(false)
const showDeleteDialog = ref(false)

// 当前操作的角色
const currentRole = ref<RoleData | null>(null)

// 表单数据
const formData = reactive({
  roleName: '',
  roleCode: '',
  description: '',
  sortOrder: 0
})

// 权限选择
const selectedPermissionIds = ref<number[]>([])
const permissionSearch = ref('')
const allPermissions = ref<PermissionData[]>([])
const rolePermissions = ref<number[]>([])

// 是否编辑模式
const isEditMode = computed(() => currentRole.value !== null)

// 权限模块
const permissionModules = computed<PermissionModule[]>(() => {
  const moduleMap: Record<string, { label: string; permissions: PermissionData[] }> = {
    user: { label: '用户管理', permissions: [] },
    role: { label: '角色管理', permissions: [] },
    permission: { label: '权限管理', permissions: [] },
    bot: { label: '机器人管理', permissions: [] },
    chat: { label: '对话管理', permissions: [] },
    asset: { label: '资产管理', permissions: [] },
    points: { label: '积分管理', permissions: [] },
    system: { label: '系统管理', permissions: [] }
  }

  allPermissions.value.forEach(perm => {
    const mod = perm.permissionCode.split(':')[0] || 'system'
    if (moduleMap[mod]) {
      moduleMap[mod].permissions.push(perm)
    } else {
      if (!moduleMap['system']) moduleMap['system'] = { label: '其他', permissions: [] }
      moduleMap['system'].permissions.push(perm)
    }
  })

  return Object.entries(moduleMap)
    .filter(([_, data]) => data.permissions.length > 0)
    .map(([name, data]) => ({ name, label: data.label, permissions: data.permissions }))
})

// 过滤后的权限模块
const filteredPermissionModules = computed(() => {
  if (!permissionSearch.value) return permissionModules.value
  const search = permissionSearch.value.toLowerCase()
  return permissionModules.value
    .map(m => ({
      ...m,
      permissions: m.permissions.filter(p =>
        p.permissionName.toLowerCase().includes(search) ||
        p.permissionCode.toLowerCase().includes(search)
      )
    }))
    .filter(m => m.permissions.length > 0)
})

// 过滤后的角色
const filteredRoles = computed(() => {
  if (!searchKeyword.value) return roles.value
  const search = searchKeyword.value.toLowerCase()
  return roles.value.filter(r =>
    r.roleName.toLowerCase().includes(search) ||
    r.roleCode.toLowerCase().includes(search)
  )
})

// 总页数
const totalPages = computed(() => Math.max(1, Math.ceil(filteredRoles.value.length / pageSize.value)))

// 当前页的角色
const paginatedRoles = computed(() => {
  const start = currentPage.value * pageSize.value
  const end = start + pageSize.value
  return filteredRoles.value.slice(start, end)
})

// 加载角色列表
const loadRoles = async () => {
  loading.value = true
  try {
    const res = await adminRoleApi.getPage({ page: 0, size: 100 })
    const data = res.data
    if (data) {
      // IPage returns records in data.records
      const records = (data as any).records || data
      roles.value = Array.isArray(records) ? records : (records as any)?.records || []
    }
  } catch (e) {
    console.error('加载角色失败:', e)
  } finally {
    loading.value = false
  }
}

// 加载所有权限
const loadPermissions = async () => {
  try {
    const res = await adminPermissionApi.getList()
    allPermissions.value = res.data || []
  } catch (e) {
    console.error('加载权限失败:', e)
  }
}

// 搜索
const handleSearch = () => {
  currentPage.value = 0
}

// 清除搜索
const clearSearch = () => {
  searchKeyword.value = ''
  currentPage.value = 0
}

// 分页
const changePage = (page: number) => {
  if (page < 0 || page >= totalPages.value) return
  currentPage.value = page
}

// 重置表单
const resetForm = () => {
  formData.roleName = ''
  formData.roleCode = ''
  formData.description = ''
  formData.sortOrder = 0
}

// 打开创建对话框
const openCreateDialog = () => {
  currentRole.value = null
  resetForm()
  showRoleDialog.value = true
}

// 关闭角色对话框
const closeRoleDialog = () => {
  showRoleDialog.value = false
  resetForm()
  currentRole.value = null
}

// 编辑角色
const editRole = (role: RoleData) => {
  currentRole.value = role
  formData.roleName = role.roleName
  formData.roleCode = role.roleCode
  formData.description = role.description || ''
  formData.sortOrder = role.sortOrder || 0
  showRoleDialog.value = true
}

// 保存角色（真实API）
const saveRole = async () => {
  saving.value = true
  try {
    if (isEditMode.value && currentRole.value) {
      await adminRoleApi.update({
        id: currentRole.value.id,
        roleCode: formData.roleCode,
        roleName: formData.roleName,
        description: formData.description,
        sortOrder: formData.sortOrder
      })
    } else {
      await adminRoleApi.create({
        roleCode: formData.roleCode,
        roleName: formData.roleName,
        description: formData.description,
        sortOrder: formData.sortOrder
      })
    }
    closeRoleDialog()
    await loadRoles()
  } catch (e) {
    console.error('保存角色失败:', e)
  } finally {
    saving.value = false
  }
}

// 分配权限
const assignPermissions = async (role: RoleData) => {
  currentRole.value = role
  permissionSearch.value = ''
  // 加载角色的权限
  try {
    const res = await adminRoleApi.getPermissions(role.id)
    selectedPermissionIds.value = res.data || []
  } catch (e) {
    selectedPermissionIds.value = []
  }
  showPermissionDialog.value = true
}

// 关闭权限对话框
const closePermissionDialog = () => {
  showPermissionDialog.value = false
  selectedPermissionIds.value = []
  permissionSearch.value = ''
  currentRole.value = null
}

// 判断模块是否全选
const isModuleAllSelected = (module: PermissionModule) => {
  return module.permissions.every(p => selectedPermissionIds.value.includes(p.id))
}

// 切换模块全选
const toggleModule = (module: PermissionModule) => {
  const moduleIds = module.permissions.map(p => p.id)
  if (isModuleAllSelected(module)) {
    selectedPermissionIds.value = selectedPermissionIds.value.filter(id => !moduleIds.includes(id))
  } else {
    moduleIds.forEach(id => {
      if (!selectedPermissionIds.value.includes(id)) {
        selectedPermissionIds.value.push(id)
      }
    })
  }
}

// 保存权限（真实API）
const savePermissions = async () => {
  if (!currentRole.value) return
  saving.value = true
  try {
    await adminRoleApi.assignPermissions(currentRole.value.id, selectedPermissionIds.value)
    closePermissionDialog()
    await loadRoles()
  } catch (e) {
    console.error('保存权限失败:', e)
  } finally {
    saving.value = false
  }
}

// 切换角色状态
const toggleRoleStatus = async (role: RoleData) => {
  const newStatus = role.status === 1 ? 0 : 1
  const action = newStatus === 1 ? '启用' : '禁用'
  if (!await confirm({ message: `确定要${action}角色 ${role.roleName} 吗？`, type: 'warning' })) return

  try {
    // Role entity doesn't have toggle-status endpoint, use update instead
    await adminRoleApi.update({ id: role.id, roleCode: role.roleCode, roleName: role.roleName, status: newStatus as any })
    await loadRoles()
  } catch (e) {
    console.error('更新角色状态失败:', e)
  }
}

// 删除角色
const deleteRole = (role: RoleData) => {
  currentRole.value = role
  showDeleteDialog.value = true
}

// 确认删除（真实API）
const confirmDelete = async () => {
  if (!currentRole.value) return
  deleting.value = true
  try {
    await adminRoleApi.delete(currentRole.value.id)
    showDeleteDialog.value = false
    currentRole.value = null
    await loadRoles()
  } catch (e) {
    console.error('删除角色失败:', e)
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
  loadRoles()
  loadPermissions()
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

.code-badge {
  padding: 3px 8px;
  background: rgba(139, 92, 246, 0.15);
  color: #8B5CF6;
  border-radius: 4px;
  font-size: 12px;
  font-family: 'Monaco', 'Menlo', monospace;
}

.permission-count {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  padding: 4px 10px;
  background: rgba(59, 130, 246, 0.1);
  border-radius: 20px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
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

.action-btn.permission {
  background: rgba(139, 92, 246, 0.15);
  color: #8B5CF6;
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

.dialog-lg {
  width: 600px;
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

.form-row {
  display: flex;
  gap: 16px;
}

.form-row .form-group {
  flex: 1;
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
.form-group input[type="password"],
.form-group input[type="number"] {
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

/* 权限树样式 */
.permission-search {
  position: relative;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  margin-bottom: 16px;
}

.permission-search input {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 14px;
}

.permission-search input::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.permission-tree {
  max-height: 400px;
  overflow-y: auto;
  padding: 4px;
}

.permission-module {
  margin-bottom: 16px;
  background: rgba(255, 255, 255, 0.02);
  border-radius: 10px;
  overflow: hidden;
}

.module-header {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.05);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.module-header input[type="checkbox"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
}

.module-header label {
  font-size: 14px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.8);
  cursor: pointer;
  margin: 0;
}

.module-permissions {
  padding: 8px;
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 4px;
}

.permission-label {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 8px 12px;
  border-radius: 6px;
  cursor: pointer;
  transition: background 0.2s;
}

.permission-label:hover {
  background: rgba(255, 255, 255, 0.05);
}

.permission-label input[type="checkbox"] {
  width: 16px;
  height: 16px;
  cursor: pointer;
}

.permission-label span:first-of-type {
  flex: 1;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
}

.permission-code {
  font-size: 11px;
  color: rgba(255, 255, 255, 0.4);
  font-family: 'Monaco', 'Menlo', monospace;
}

.selected-summary {
  margin-top: 16px;
  padding: 12px;
  background: rgba(59, 130, 246, 0.1);
  border-radius: 8px;
  text-align: center;
  font-size: 13px;
  color: #3B82F6;
}

/* 滚动条样式 */
.permission-tree::-webkit-scrollbar,
.dialog-body::-webkit-scrollbar {
  width: 6px;
}

.permission-tree::-webkit-scrollbar-track,
.dialog-body::-webkit-scrollbar-track {
  background: rgba(255, 255, 255, 0.05);
  border-radius: 3px;
}

.permission-tree::-webkit-scrollbar-thumb,
.dialog-body::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 3px;
}

.permission-tree::-webkit-scrollbar-thumb:hover,
.dialog-body::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.25);
}
</style>
