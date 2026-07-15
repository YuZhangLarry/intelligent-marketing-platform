import { defineStore } from 'pinia'
import { authApi } from '@/shared/api'
import router from '@/router'

// 简单的消息提示工具
const message = {
  warning: (msg: string) => console.warn(msg),
  error: (msg: string) => console.error(msg)
}

// ==================== 类型定义 ====================

interface UserInfo {
  id?: number
  username?: string
  nickname?: string
  realName?: string
  email?: string
  phone?: string
  avatar?: number       // 头像文件ID
  avatarUrl?: string    // 头像URL（可选，用于显示）
  roles?: string[]
  permissions?: string[]
  status?: number
  deptId?: number
  lastLoginAt?: string
  [key: string]: any
}

interface PointsInfo {
  balance: number
  totalIncome: number
  totalExpense: number
  level: number
  experience: number
  nextLevelExp: number
  levelProgress: number
}

interface LoginRequest {
  phone?: string
  username?: string
  password?: string
  code?: string
  loginType?: string
}

interface RegisterRequest {
  username: string
  password: string
  confirmPassword: string
  phone: string
  code: string
}

interface ApiResponse<T = any> {
  code: number
  message: string
  data: T
}

interface UserState {
  token: string
  userInfo: UserInfo | null
  pointsInfo: PointsInfo | null
}

// Token 剩余有效期（秒）
let tokenTimeout = 0
// 检查 token 有效期的定时器
let checkTokenTimer: number | null = null

// ==================== 工具函数 ====================

/**
 * 验证重定向路径是否合法
 */
function validateRedirectPath(redirect: string, isAdmin: boolean): boolean {
  if (isAdmin) {
    return true
  }
  return !redirect.startsWith('/admin')
}

/**
 * 获取登录后的默认跳转路径
 */
function getDefaultRedirectPath(isAdmin: boolean): string {
  return isAdmin ? '/admin/dashboard' : '/'
}

/**
 * 获取登出后的跳转路径
 */
function getLogoutPath(): string {
  const currentPath = router.currentRoute.value.path
  return currentPath.startsWith('/admin') ? '/admin/login' : '/login'
}

export const useUserStore = defineStore('user', {
  state: (): UserState => ({
    token: '',
    userInfo: null,
    pointsInfo: null
  }),

  getters: {
    isLoggedIn: (state): boolean => !!state.token,

    hasRole: (state) => (role: string): boolean => {
      return state.userInfo?.roles?.includes(role) ?? false
    },

    hasPermission: (state) => (permission: string): boolean => {
      return state.userInfo?.permissions?.includes(permission) ?? false
    },

    isAdmin: (state): boolean => {
      const roles = state.userInfo?.roles || []
      // 支持多种角色名称格式
      return roles.some(r =>
        r === 'ROLE_ADMIN' ||
        r === 'ADMIN' ||
        r === 'admin' ||
        r?.includes('admin')
      )
    },

    // 显示名称：优先使用昵称，然后是真实姓名，最后是用户名
    displayName: (state): string => {
      const info = state.userInfo
      return info?.nickname || info?.realName || info?.username || '用户'
    },

    // 用户头像
    userAvatar: (state): string => {
      // 优先使用 avatarUrl（如果有）
      if (state.userInfo?.avatarUrl) {
        return state.userInfo.avatarUrl
      }
      // 如果用户有文件ID，构造文件访问URL
      if (state.userInfo?.avatar) {
        const baseUrl = import.meta.env.VITE_API_BASE_URL || '/api'
        return `${baseUrl}/file/${state.userInfo.avatar}`
      }
      // 默认头像：使用首字母生成的SVG Data URL
      const name = state.userInfo?.nickname || state.userInfo?.username || 'U'
      const initial = name.charAt(0).toUpperCase()
      const colors = ['#667eea', '#764ba2', '#f093fb', '#f5576c', '#4facfe', '#00f2fe', '#43e97b', '#38f9d7']
      const colorIndex = (name.charCodeAt(0) || 0) % colors.length
      const bgColor = colors[colorIndex]
      const svg = `data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' viewBox='0 0 100 100'%3E%3Crect fill='${bgColor}' width='100' height='100'/%3E%3Ctext x='50' y='50' font-size='50' text-anchor='middle' dy='.3em' fill='white' font-family='sans-serif'%3E${initial}%3C/text%3E%3C/svg%3E`
      return svg
    },

    // 用户积分余额
    userPoints: (state): number => {
      return state.pointsInfo?.balance || 0
    }
  },

  actions: {
    setToken(token: string): void {
      this.token = token
    },

    setUserInfo(userInfo: UserInfo | null): void {
      this.userInfo = userInfo
    },

    setPointsInfo(pointsInfo: PointsInfo | null): void {
      // 确保响应式更新：先设置为null再赋值新值，或者使用Object.assign
      // 这里直接赋值应该也能工作，但如果存在旧对象引用，Vue可能无法检测到变化
      if (pointsInfo) {
        // 创建新对象以确保Vue能检测到变化
        this.pointsInfo = { ...pointsInfo }
      } else {
        this.pointsInfo = null
      }
    },

    /**
     * 用户登录
     */
    async login(loginData: LoginRequest): Promise<void> {
      const response = await authApi.login(loginData) as ApiResponse<{
        token: string
        userId: number
        username: string
        nickname?: string
        avatar?: string
        roles?: string[]
      }>

      if (response.code !== 200 || !response.data) {
        throw new Error(response.message || '登录失败')
      }

      const { token, userId, username, phone, nickname, avatar, roles } = response.data

      // 先设置 token 和基础用户信息（包含角色，确保 isAdmin 立即可用）
      this.setToken(token)
      this.setUserInfo({
        id: userId,
        username,
        phone,
        nickname,
        avatar,
        roles: roles || []
      })

      // 强制将 token 写入 localStorage，确保后续请求能携带认证头
      const persisted = JSON.parse(localStorage.getItem('ai-market-user') || '{}')
      persisted.token = token
      localStorage.setItem('ai-market-user', JSON.stringify(persisted))

      // 获取完整的用户信息（包含权限）- 必须等待完成
      await this.getUserInfo()

      // 登录成功后获取积分信息（非阻塞）
      this.getPointsInfo().catch(err => {
        console.warn('获取积分信息失败:', err)
      })

      // 启动 token 有效期检查
      this.startTokenCheck()

      // 处理跳转（此时userInfo和isAdmin已正确设置）
      this.handleLoginRedirect()
    },

    /**
     * 处理登录后的跳转
     */
    handleLoginRedirect(): void {
      const redirectParam = router.currentRoute.value.query.redirect as string

      if (redirectParam) {
        // 验证 redirect 参数的合法性
        if (validateRedirectPath(redirectParam, this.isAdmin)) {
          router.push(redirectParam)
        } else {
          message.warning('跳转路径不合法')
          router.push(getDefaultRedirectPath(this.isAdmin))
        }
      } else {
        // 没有 redirect 参数，跳转到默认页面
        router.push(getDefaultRedirectPath(this.isAdmin))
      }
    },

    /**
     * 用户注册
     */
    async register(registerData: RegisterRequest): Promise<void> {
      const response = await authApi.register(registerData) as ApiResponse<{
        userId: number
        username: string
      }>

      if (response.code !== 200) {
        throw new Error(response.message || '注册失败')
      }

      // 注册成功后自动登录
      await this.login({
        phone: registerData.phone,
        password: registerData.password,
        loginType: 'PASSWORD'
      })
    },

    /**
     * 获取用户信息
     */
    async getUserInfo(): Promise<void> {
      const response = await authApi.getUserInfo() as ApiResponse<UserInfo>

      if (response.code !== 200 || !response.data) {
        throw new Error(response.message || '获取用户信息失败')
      }

      // 调试：打印用户信息
      console.log('用户信息:', response.data)
      console.log('用户角色:', response.data.roles)
      console.log('是否为管理员:', response.data.roles?.includes('ROLE_ADMIN'))

      this.setUserInfo(response.data)
    },

    /**
     * 用户登出
     */
    async logout(): Promise<void> {
      // 获取登出前的路径，用于确定跳转目标
      const logoutPath = getLogoutPath()

      try {
        await authApi.logout()
      } catch (error) {
        console.warn('登出请求失败:', error)
      } finally {
        // 清除状态
        this.token = ''
        this.userInfo = null
        this.pointsInfo = null
        this.stopTokenCheck()

        // 跳转到登录页
        router.push(logoutPath)
      }
    },

    /**
     * 检查登录状态
     */
    async checkLogin(): Promise<boolean> {
      if (!this.token) {
        return false
      }

      try {
        const response = await authApi.getUserInfo() as ApiResponse<UserInfo>

        if (response.code === 200 && response.data) {
          this.setUserInfo(response.data)
          this.startTokenCheck()
          return true
        }

        return false
      } catch {
        this.token = ''
        this.userInfo = null
        return false
      }
    },

    /**
     * 获取用户积分信息
     */
    async getPointsInfo(): Promise<void> {
      try {
        const response = await authApi.getMyPoints() as ApiResponse<PointsInfo>

        if (response.code === 200 && response.data) {
          // 确保balance是数字类型（后端BigDecimal可能被序列化为各种类型）
          const pointsData = response.data
          if (typeof pointsData.balance !== 'number') {
            pointsData.balance = Number(pointsData.balance) || 0
          }
          this.setPointsInfo(pointsData)
        }
      } catch (error) {
        console.error('获取积分信息异常:', error)
      }
    },

    /**
     * 每日签到
     */
    async dailyCheckIn(): Promise<number> {
      const response = await authApi.dailyCheckIn() as ApiResponse<number>

      if (response.code === 200) {
        // 签到成功后重新获取积分信息
        await this.getPointsInfo()
        return response.data || 0
      }

      throw new Error(response.message || '签到失败')
    },

    /**
     * 启动 token 有效期检查
     * 当 token 剩余有效期少于 7 天时，自动续期
     */
    startTokenCheck(): void {
      this.stopTokenCheck()

      // 立即检查一次
      this.checkTokenTimeout().catch(err => {
        console.warn('Token 有效期检查失败:', err)
      })

      // 每小时检查一次
      checkTokenTimer = window.setInterval(() => {
        this.checkTokenTimeout().catch(err => {
          console.warn('Token 有效期检查失败:', err)
        })
      }, 60 * 60 * 1000)
    },

    /**
     * 停止 token 有效期检查
     */
    stopTokenCheck(): void {
      if (checkTokenTimer !== null) {
        clearInterval(checkTokenTimer)
        checkTokenTimer = null
      }
    },

    /**
     * 检查 token 有效期并自动续期
     */
    async checkTokenTimeout(): Promise<void> {
      const response = await authApi.getTokenTimeout() as ApiResponse<number>

      if (response.code === 200 && response.data !== undefined) {
        tokenTimeout = response.data

        // 如果剩余有效期少于 7 天（604800 秒），自动续期
        const SEVEN_DAYS = 7 * 24 * 60 * 60
        if (tokenTimeout > 0 && tokenTimeout < SEVEN_DAYS) {
          console.log('Token 即将过期，自动续期')
          await this.renewToken()
        }
      }
    },

    /**
     * 手动续期 token
     */
    async renewToken(): Promise<void> {
      const response = await authApi.renewToken() as ApiResponse<number>

      if (response.code === 200) {
        console.log('Token 续期成功，新的有效期:', response.data, '秒')
      } else {
        throw new Error(response.message || 'Token 续期失败')
      }
    }
  },

  persist: {
    key: 'ai-market-user',
    storage: localStorage,
    pick: ['token', 'userInfo', 'pointsInfo']
  }
})
