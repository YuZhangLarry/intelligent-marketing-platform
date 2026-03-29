import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: 'dashboard',
    name: 'AdminDashboard',
    component: () => import('@/admin/views/Dashboard.vue'),
    meta: { title: '控制台' }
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
    path: 'orders',
    name: 'AdminOrders',
    component: () => import('@/admin/views/Orders.vue'),
    meta: { title: '订单管理' }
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
    path: 'settings',
    name: 'AdminSettings',
    component: () => import('@/admin/views/Settings.vue'),
    meta: { title: '系统设置' }
  }
]

export default routes
