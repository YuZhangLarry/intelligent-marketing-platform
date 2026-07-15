import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: 'dashboard',
    name: 'AdminDashboard',
    component: () => import('@/admin/views/Dashboard.vue'),
    meta: { title: '数据中心' }
  },
  {
    path: 'bots',
    name: 'AdminBots',
    component: () => import('@/admin/views/Bots.vue'),
    meta: { title: '机器人管理' }
  },
  {
    path: 'users',
    name: 'AdminUsers',
    component: () => import('@/admin/views/Users.vue'),
    meta: { title: '用户管理' }
  },
  {
    path: 'roles',
    name: 'AdminRoles',
    component: () => import('@/admin/views/Roles.vue'),
    meta: { title: '角色管理' }
  },
  {
    path: 'permissions',
    name: 'AdminPermissions',
    component: () => import('@/admin/views/Permissions.vue'),
    meta: { title: '权限管理' }
  },
  {
    path: 'chats',
    name: 'AdminChats',
    component: () => import('@/admin/views/Chats.vue'),
    meta: { title: '对话管理' }
  },
  {
    path: 'points',
    name: 'AdminPoints',
    component: () => import('@/admin/views/PointsRecord.vue'),
    meta: { title: '积分记录' }
  },
  {
    path: 'products',
    name: 'AdminProducts',
    component: () => import('@/admin/views/Products.vue'),
    meta: { title: '商品管理' }
  },
  {
    path: 'content',
    name: 'AdminContent',
    component: () => import('@/admin/views/Content.vue'),
    meta: { title: '内容管理' }
  },
  {
    path: 'logs',
    name: 'AdminLogs',
    component: () => import('@/admin/views/Logs.vue'),
    meta: { title: '日志管理' }
  },
  {
    path: 'config',
    name: 'AdminConfig',
    component: () => import('@/admin/views/Config.vue'),
    meta: { title: '配置管理' }
  },
  {
    path: 'settings',
    name: 'AdminSettings',
    component: () => import('@/admin/views/Settings.vue'),
    meta: { title: '系统设置' }
  },
  {
    path: 'notifications',
    name: 'AdminNotifications',
    component: () => import('@/admin/views/Notifications.vue'),
    meta: { title: '通知管理' }
  },
  {
    path: 'assets',
    name: 'AdminAssets',
    component: () => import('@/admin/views/Assets.vue'),
    meta: { title: '资产管理' }
  }
]

export default routes
