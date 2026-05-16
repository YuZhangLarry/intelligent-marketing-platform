import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'
import { useUserStore } from '@/user/stores/user'

// 简单的消息提示工具
const message = {
  warning: (msg: string) => console.warn(`[路由警告] ${msg}`),
  error: (msg: string) => console.error(`[路由错误] ${msg}`)
}

// ==================== 类型定义 ====================
interface RouteMeta {
  title?: string
  requiresAuth?: boolean
  adminOnly?: boolean
}

// ==================== 工具函数 ====================

/**
 * 验证重定向路径是否合法
 * 防止用户通过 URL 参数构造 redirect 实现权限绕过
 */
function validateRedirectPath(redirect: string, userIsAdmin: boolean): boolean {
  // 管理员可以访问所有路径
  if (userIsAdmin) {
    return true
  }

  // 普通用户不能访问 /admin 路径
  if (redirect.startsWith('/admin')) {
    return false
  }

  return true
}

/**
 * 获取登录后的默认跳转路径
 */
function getDefaultRedirectPath(isAdmin: boolean): string {
  return isAdmin ? '/admin/dashboard' : '/'
}

/**
 * 获取登录页路径
 */
function getLoginPath(targetPath: string): string {
  return targetPath.startsWith('/admin') ? '/admin/login' : '/login'
}

// ==================== 用户端路由 ====================
const userRoutes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/user/views/Login.vue'),
    meta: { title: '登录', requiresAuth: false }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/user/views/Register.vue'),
    meta: { title: '注册', requiresAuth: false }
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/user/views/Home.vue'),
    meta: { title: '首页', requiresAuth: true }
  },
  {
    path: '/market',
    name: 'Market',
    component: () => import('@/user/views/Market.vue'),
    meta: { title: '素材市场', requiresAuth: true }
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('@/user/views/Chat.vue'),
    meta: { title: 'AI 对话', requiresAuth: true }
  },
  {
    path: '/agent-chat',
    redirect: to => ({
      path: '/chat',
      query: { agent: to.query.agent || 'MARKETING_ASSISTANT', modeType: 'AGENT' }
    })
  },
  {
    path: '/assets',
    name: 'Assets',
    component: () => import('@/user/views/Assets.vue'),
    meta: { title: '我的资产', requiresAuth: true }
  },
  {
    path: '/create',
    name: 'Create',
    component: () => import('@/user/views/Create.vue'),
    meta: { title: 'AI创作', requiresAuth: true }
  },
  {
    path: '/assets/video/:id',
    name: 'VideoAssetView',
    component: () => import('@/user/views/VideoAssetView.vue'),
    meta: { title: '视频预览', requiresAuth: true }
  },
  {
    path: '/points',
    name: 'Points',
    component: () => import('@/user/views/Points.vue'),
    meta: { title: '积分中心', requiresAuth: true }
  },
  {
    path: '/recharge',
    name: 'Recharge',
    component: () => import('@/user/views/Recharge.vue'),
    meta: { title: '充值中心', requiresAuth: true }
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/user/views/Profile.vue'),
    meta: { title: '个人中心', requiresAuth: true }
  },
]

// ==================== 管理端路由 ====================
// 注意：具体路径必须放在父路径之前，否则会被父路径匹配
const adminRoutes: RouteRecordRaw[] = [
  // 管理端登录入口（必须放在 /admin 之前）
  {
    path: '/admin/login',
    name: 'AdminLogin',
    component: () => import('@/admin/views/Login.vue'),
    meta: { title: '管理员登录', requiresAuth: false }
  },
  // 管理端主路由
  {
    path: '/admin',
    component: () => import('@/admin/components/AdminLayout.vue'),
    meta: { requiresAuth: true, adminOnly: true },
    children: [
      {
        path: '',
        redirect: '/admin/dashboard'
      },
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/admin/views/Dashboard.vue'),
        meta: { title: '数据中心', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'bots',
        name: 'AdminBots',
        component: () => import('@/admin/views/Bots.vue'),
        meta: { title: '机器人管理', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/admin/views/Users.vue'),
        meta: { title: '用户管理', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'chats',
        name: 'AdminChats',
        component: () => import('@/admin/views/Chats.vue'),
        meta: { title: '对话管理', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'points',
        name: 'AdminPoints',
        component: () => import('@/admin/views/PointsRecord.vue'),
        meta: { title: '积分记录', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'products',
        name: 'AdminProducts',
        component: () => import('@/admin/views/Products.vue'),
        meta: { title: '产品管理', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'content',
        name: 'AdminContent',
        component: () => import('@/admin/views/Content.vue'),
        meta: { title: '内容管理', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'assets',
        name: 'AdminAssets',
        component: () => import('@/admin/views/Assets.vue'),
        meta: { title: '资产管理', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'roles',
        name: 'AdminRoles',
        component: () => import('@/admin/views/Roles.vue'),
        meta: { title: '角色管理', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'permissions',
        name: 'AdminPermissions',
        component: () => import('@/admin/views/Permissions.vue'),
        meta: { title: '权限管理', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'notifications',
        name: 'AdminNotifications',
        component: () => import('@/admin/views/Notifications.vue'),
        meta: { title: '通知管理', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'logs',
        name: 'AdminLogs',
        component: () => import('@/admin/views/Logs.vue'),
        meta: { title: '日志管理', requiresAuth: true, adminOnly: true }
      },
      {
        path: 'config',
        name: 'AdminConfig',
        component: () => import('@/admin/views/Config.vue'),
        meta: { title: '配置管理', requiresAuth: true, adminOnly: true }
      }
    ]
  }
]

// ==================== 错误页面路由 ====================
const errorRoutes: RouteRecordRaw[] = [
  {
    path: '/403',
    name: 'Forbidden',
    component: () => import('@/shared/views/403.vue'),
    meta: { title: '无权限访问', requiresAuth: false }
  },
  {
    path: '/404',
    name: 'NotFound',
    component: () => import('@/shared/views/404.vue'),
    meta: { title: '页面不存在', requiresAuth: false }
  },
  {
    path: '/:pathMatch(.*)*',
    redirect: '/404'
  }
]

// 合并所有路由
const routes: RouteRecordRaw[] = [...userRoutes, ...adminRoutes, ...errorRoutes]

// 创建路由实例
const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes
})

// ==================== 路由守卫 ====================
router.beforeEach(async (to, from, next) => {
  // 设置页面标题
  const meta = to.meta as RouteMeta
  if (meta.title) {
    document.title = `${meta.title} - AI 营销助手`
  }

  const userStore = useUserStore()
  const isLoggedIn = userStore.isLoggedIn

  // ==================== 不需要认证的页面 ====================
  if (!meta.requiresAuth) {
    // 已登录用户访问登录页，根据角色重定向
    if (isLoggedIn) {
      if (to.path === '/login' || to.path === '/register' || to.path === '/admin/login') {
        next({ path: getDefaultRedirectPath(userStore.isAdmin) })
        return
      }
    }
    next()
    return
  }

  // ==================== 需要认证的页面 ====================

  // 未登录，跳转到登录页
  if (!isLoggedIn) {
    message.warning('请先登录')
    next({
      path: getLoginPath(to.path),
      query: { redirect: to.fullPath }
    })
    return
  }

  // 已登录但用户信息为空，尝试获取
  if (!userStore.userInfo) {
    try {
      await userStore.getUserInfo()
    } catch (error) {
      message.error('登录已过期，请重新登录')
      await userStore.logout()
      next({
        path: getLoginPath(to.path),
        query: { redirect: to.fullPath }
      })
      return
    }
  }

  // ==================== 权限检查 ====================

  // 检查是否是管理端路由（isAdmin 在 getUserInfo 之后重新读取，避免快照过期）
  const isAdminRoute = to.meta.adminOnly === true || to.path.startsWith('/admin')

  if (isAdminRoute && !userStore.isAdmin) {
    message.error('您没有权限访问管理页面')
    next({ path: '/' })
    return
  }

  next()
})

// 全局后置钩子
router.afterEach((to, from) => {
  // 生产环境可以移除或使用监控工具替代
  if (import.meta.env.DEV) {
    console.log(`路由跳转: ${from.path} -> ${to.path}`)
  }
})

export default router
