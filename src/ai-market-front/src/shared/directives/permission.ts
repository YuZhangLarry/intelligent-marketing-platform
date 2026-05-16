import type { Directive, DirectiveBinding } from 'vue'
import { useUserStore } from '@/user/stores'

/**
 * 权限指令
 *
 * 使用方式：
 * v-permission="'user:add'" - 需要特定权限
 * v-permission="['user:add', 'user:edit']" - 需要任一权限
 * v-role="'ROLE_ADMIN'" - 需要特定角色
 * v-role="['ROLE_ADMIN', 'ROLE_MANAGER']" - 需要任一角色
 */
export const permission: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const { value } = binding
    const userStore = useUserStore()

    if (value) {
      const permissions = Array.isArray(value) ? value : [value]
      const hasPermission = permissions.some(permission =>
        userStore.hasPermission(permission)
      )

      if (!hasPermission) {
        // 移除元素
        el.parentNode?.removeChild(el)
      }
    }
  }
}

/**
 * 角色指令
 */
export const role: Directive = {
  mounted(el: HTMLElement, binding: DirectiveBinding) {
    const { value } = binding
    const userStore = useUserStore()

    if (value) {
      const roles = Array.isArray(value) ? value : [value]
      const hasRole = roles.some(role =>
        userStore.hasRole(role)
      )

      if (!hasRole) {
        // 移除元素
        el.parentNode?.removeChild(el)
      }
    }
  }
}

/**
 * 管理员指令
 */
export const admin: Directive = {
  mounted(el: HTMLElement) {
    const userStore = useUserStore()

    if (!userStore.isAdmin) {
      // 移除元素
      el.parentNode?.removeChild(el)
    }
  }
}

/**
 * 注册所有权限指令
 */
export function registerPermissionDirectives(app: any) {
  app.directive('permission', permission)
  app.directive('role', role)
  app.directive('admin', admin)
}
