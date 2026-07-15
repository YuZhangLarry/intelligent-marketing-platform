<template>
  <div class="permission-demo">
    <h2>权限控制示例</h2>

    <!-- 用户信息展示 -->
    <div class="user-info-card">
      <h3>当前用户信息</h3>
      <div v-if="isLoggedIn">
        <p><strong>用户ID:</strong> {{ userId }}</p>
        <p><strong>用户名:</strong> {{ username }}</p>
        <p><strong>昵称:</strong> {{ nickname }}</p>
        <p><strong>角色:</strong> {{ roles.join(', ') || '无' }}</p>
        <p><strong>权限数量:</strong> {{ permissions.length }} 个</p>
      </div>
      <div v-else>
        <p>未登录</p>
      </div>
    </div>

    <!-- 权限指令示例 -->
    <div class="demo-section">
      <h3>权限指令示例</h3>

      <div class="demo-group">
        <h4>基于权限的控制</h4>
        <button v-permission="'user:add'" class="demo-btn success">
          有 user:add 权限可见
        </button>
        <button v-permission="'user:delete'" class="demo-btn danger">
          有 user:delete 权限可见
        </button>
        <button v-permission="['user:add', 'user:edit']" class="demo-btn primary">
          有 user:add 或 user:edit 任一权限可见
        </button>
      </div>

      <div class="demo-group">
        <h4>基于角色的控制</h4>
        <button v-role="'ROLE_ADMIN'" class="demo-btn admin">
          管理员专属按钮
        </button>
        <button v-role="'ROLE_MANAGER'" class="demo-btn warning">
          运营管理员专属按钮
        </button>
        <button v-admin class="demo-btn admin">
          超级管理员按钮
        </button>
      </div>
    </div>

    <!-- Composable 示例 -->
    <div class="demo-section">
      <h3>Composable 权限检查</h3>

      <div class="permission-checks">
        <div class="check-item" :class="{ active: isAdmin }">
          <span class="label">是否是管理员:</span>
          <span class="value">{{ isAdmin ? '是' : '否' }}</span>
        </div>

        <div class="check-item" :class="{ active: hasRole('ROLE_ADMIN') }">
          <span class="label">有管理员角色:</span>
          <span class="value">{{ hasRole('ROLE_ADMIN') ? '是' : '否' }}</span>
        </div>

        <div class="check-item" :class="{ active: hasPermission('user:add') }">
          <span class="label">有添加用户权限:</span>
          <span class="value">{{ hasPermission('user:add') ? '是' : '否' }}</span>
        </div>

        <div class="check-item" :class="{ active: hasAnyPermission(['user:add', 'user:edit']) }">
          <span class="label">有添加或编辑权限:</span>
          <span class="value">{{ hasAnyPermission(['user:add', 'user:edit']) ? '是' : '否' }}</span>
        </div>
      </div>
    </div>

    <!-- 角色列表 -->
    <div class="demo-section" v-if="roles.length > 0">
      <h3>当前用户角色</h3>
      <div class="role-list">
        <span
          v-for="role in roles"
          :key="role"
          class="role-tag"
          :class="getRoleClass(role)"
        >
          {{ role }}
        </span>
      </div>
    </div>

    <!-- 部分权限列表 -->
    <div class="demo-section" v-if="permissions.length > 0">
      <h3>当前用户权限 (前20个)</h3>
      <div class="permission-list">
        <code
          v-for="(perm, index) in displayedPermissions"
          :key="index"
          class="permission-item"
        >
          {{ perm }}
        </code>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useAuth } from '@/shared/composables'

const {
  isLoggedIn,
  userId,
  username,
  nickname,
  roles,
  permissions,
  isAdmin,
  hasRole,
  hasPermission,
  hasAnyPermission
} = useAuth()

// 只显示前20个权限
const displayedPermissions = computed(() => {
  return permissions.value.slice(0, 20)
})

// 根据角色获取样式类
const getRoleClass = (role: string): string => {
  if (role === 'ROLE_ADMIN') return 'admin'
  if (role === 'ROLE_MANAGER') return 'manager'
  return 'user'
}
</script>

<style scoped>
.permission-demo {
  padding: 20px;
  max-width: 1200px;
  margin: 0 auto;
}

.permission-demo h2 {
  font-size: 24px;
  margin-bottom: 24px;
  color: #333;
}

.user-info-card {
  background: #f5f5f5;
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 24px;
}

.user-info-card h3 {
  margin-top: 0;
  margin-bottom: 16px;
}

.user-info-card p {
  margin: 8px 0;
  font-size: 14px;
}

.demo-section {
  margin-bottom: 32px;
}

.demo-section h3 {
  font-size: 18px;
  margin-bottom: 16px;
  color: #555;
}

.demo-group {
  margin-bottom: 20px;
}

.demo-group h4 {
  font-size: 14px;
  margin-bottom: 12px;
  color: #666;
}

.demo-btn {
  padding: 10px 20px;
  border: none;
  border-radius: 6px;
  margin-right: 12px;
  margin-bottom: 12px;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.3s;
}

.demo-btn.success {
  background: #10b981;
  color: white;
}

.demo-btn.danger {
  background: #ef4444;
  color: white;
}

.demo-btn.primary {
  background: #3b82f6;
  color: white;
}

.demo-btn.admin {
  background: linear-gradient(135deg, #8b5cf6, #6366f1);
  color: white;
}

.demo-btn.warning {
  background: #f59e0b;
  color: white;
}

.permission-checks {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(250px, 1fr));
  gap: 16px;
}

.check-item {
  padding: 12px 16px;
  background: #f5f5f5;
  border-radius: 8px;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.check-item.active {
  background: #d1fae5;
  border: 1px solid #10b981;
}

.check-item .label {
  font-size: 14px;
  color: #666;
}

.check-item .value {
  font-weight: 600;
  color: #333;
}

.check-item.active .value {
  color: #10b981;
}

.role-list {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.role-tag {
  padding: 8px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 500;
}

.role-tag.admin {
  background: linear-gradient(135deg, rgba(139, 92, 246, 0.2), rgba(99, 102, 241, 0.2));
  color: #6366f1;
  border: 1px solid rgba(139, 92, 246, 0.3);
}

.role-tag.manager {
  background: rgba(245, 158, 11, 0.1);
  color: #f59e0b;
  border: 1px solid rgba(245, 158, 11, 0.3);
}

.role-tag.user {
  background: rgba(59, 130, 246, 0.1);
  color: #3b82f6;
  border: 1px solid rgba(59, 130, 246, 0.3);
}

.permission-list {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.permission-item {
  padding: 6px 12px;
  background: #f3f4f6;
  border-radius: 4px;
  font-size: 12px;
  color: #6b7280;
  font-family: 'Courier New', monospace;
}
</style>
