import { computed } from 'vue'
import { useUserStore } from '@/user/stores'

/**
 * 认证相关的composable
 *
 * 提供登录状态、权限检查等功能
 */
export function useAuth() {
  const userStore = useUserStore()

  // 登录状态
  const isLoggedIn = computed(() => userStore.isLoggedIn)

  // 用户信息
  const userInfo = computed(() => userStore.userInfo)

  // 用户ID
  const userId = computed(() => userStore.userInfo?.id)

  // 用户名
  const username = computed(() => userStore.userInfo?.username)

  // 昵称
  const nickname = computed(() => userStore.userInfo?.nickname || userStore.userInfo?.username)

  // 头像
  const avatar = computed(() => userStore.userInfo?.avatar)

  // 角色列表
  const roles = computed(() => userStore.userInfo?.roles || [])

  // 权限列表
  const permissions = computed(() => userStore.userInfo?.permissions || [])

  // 是否是管理员
  const isAdmin = computed(() => userStore.isAdmin)

  // 检查是否有指定角色
  const hasRole = (role: string): boolean => {
    return userStore.hasRole(role)
  }

  // 检查是否有任一角色
  const hasAnyRole = (roleList: string[]): boolean => {
    return roleList.some(role => userStore.hasRole(role))
  }

  // 检查是否有所有角色
  const hasAllRoles = (roleList: string[]): boolean => {
    return roleList.every(role => userStore.hasRole(role))
  }

  // 检查是否有指定权限
  const hasPermission = (permission: string): boolean => {
    return userStore.hasPermission(permission)
  }

  // 检查是否有任一权限
  const hasAnyPermission = (permissionList: string[]): boolean => {
    return permissionList.some(permission => userStore.hasPermission(permission))
  }

  // 检查是否有所有权限
  const hasAllPermissions = (permissionList: string[]): boolean => {
    return permissionList.every(permission => userStore.hasPermission(permission))
  }

  return {
    isLoggedIn,
    userInfo,
    userId,
    username,
    nickname,
    avatar,
    roles,
    permissions,
    isAdmin,
    hasRole,
    hasAnyRole,
    hasAllRoles,
    hasPermission,
    hasAnyPermission,
    hasAllPermissions
  }
}
