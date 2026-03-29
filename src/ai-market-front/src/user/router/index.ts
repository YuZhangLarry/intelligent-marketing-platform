import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/user/views/Login.vue')
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/user/views/Register.vue')
  },
  {
    path: '/',
    name: 'Home',
    component: () => import('@/user/views/Home.vue')
  },
  {
    path: '/market',
    name: 'Market',
    component: () => import('@/user/views/Market.vue')
  },
  {
    path: '/chat',
    name: 'Chat',
    component: () => import('@/user/views/Chat.vue')
  },
  {
    path: '/agent',
    name: 'AgentChat',
    component: () => import('@/user/views/AgentChatView.vue')
  },
  {
    path: '/create',
    name: 'Create',
    component: () => import('@/user/views/Create.vue')
  },
  {
    path: '/assets',
    name: 'Assets',
    component: () => import('@/user/views/Assets.vue')
  },
  {
    path: '/points',
    name: 'Points',
    component: () => import('@/user/views/Points.vue')
  },
  {
    path: '/recharge',
    name: 'Recharge',
    component: () => import('@/user/views/Recharge.vue')
  },
  {
    path: '/profile',
    name: 'Profile',
    component: () => import('@/user/views/Profile.vue')
  },
  {
    path: '/competitor',
    name: 'Competitor',
    component: () => import('@/user/views/Competitor.vue')
  }
]

export default routes
