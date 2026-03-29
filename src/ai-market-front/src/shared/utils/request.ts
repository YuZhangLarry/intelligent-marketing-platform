import axios, { type AxiosInstance, type AxiosError, type AxiosResponse, type InternalAxiosRequestConfig } from 'axios'
import router from '@/router'

// 简单的消息提示工具
const message = {
  error: (msg: string) => console.error(`[请求错误] ${msg}`),
  warning: (msg: string) => console.warn(`[请求警告] ${msg}`)
}

// 请求配置接口
interface RequestConfig extends InternalAxiosRequestConfig {
  skipAuth?: boolean
  retry?: boolean
  _retry?: boolean
  _retryCount?: number
  skipErrorNotification?: boolean  // 跳过错误提示，由组件自行处理
}

// 是否正在刷新token
let isRefreshing = false
// 重试请求队列
let requests: Array<() => void> = []

// 创建 axios 实例
const service: AxiosInstance = axios.create({
  baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
  timeout: 60000, // 增加超时时间到 60 秒
  headers: {
    'Content-Type': 'application/json;charset=UTF-8'
  }
})

/**
 * 刷新Token
 */
async function refreshToken(): Promise<boolean> {
  try {
    const response = await axios.post(
      `${import.meta.env.VITE_API_BASE_URL || '/api'}/auth/token/renew`,
      {},
      {
        headers: {
          Authorization: `Bearer ${localStorage.getItem('ai-market-user') ? JSON.parse(localStorage.getItem('ai-market-user')!).token : ''}`
        }
      }
    )
    if (response.data.code === 200) {
      // 更新本地存储的token信息
      const userStoreStr = localStorage.getItem('ai-market-user')
      if (userStoreStr) {
        const userData = JSON.parse(userStoreStr)
        // token不需要更新，后端已经续期
        // 只需要更新过期时间（如果需要的话）
        localStorage.setItem('ai-market-user', JSON.stringify(userData))
      }
      return true
    }
    return false
  } catch (error) {
    console.error('刷新Token失败:', error)
    return false
  }
}

/**
 * 处理401错误
 */
async function handle401Error(error: AxiosError) {
  const config = error.config as RequestConfig

  // 如果已经在刷新token，将请求加入队列
  if (isRefreshing) {
    return new Promise((resolve) => {
      requests.push(() => {
        resolve(service(config))
      })
    })
  }

  // 标记为已重试，防止无限循环
  config._retry = true

  // 开始刷新token
  isRefreshing = true

  try {
    const success = await refreshToken()
    if (success) {
      // 刷新成功，重试队列中的请求
      requests.forEach((cb) => cb())
      requests = []
      // 重试当前请求
      return service(config)
    } else {
      // 刷新失败，清除用户信息并跳转登录页
      clearAuthAndRedirect()
      return Promise.reject(error)
    }
  } catch (err) {
    clearAuthAndRedirect()
    return Promise.reject(error)
  } finally {
    isRefreshing = false
  }
}

/**
 * 清除认证信息并跳转登录页
 */
function clearAuthAndRedirect() {
  // 清除本地存储
  localStorage.removeItem('ai-market-user')
  // 跳转登录页
  if (window.location.pathname !== '/login') {
    router.push({
      path: '/login',
      query: { redirect: window.location.pathname + window.location.search }
    })
  }
}

/**
 * 显示错误消息
 */
function showError(message: string): void {
  message.error(message)
}

/**
 * 显示警告消息
 */
function showWarning(message: string): void {
  message.warning(message)
}

// 请求拦截器
service.interceptors.request.use(
  (config: RequestConfig) => {
    // 如果明确跳过认证，直接返回
    if (config.skipAuth) {
      return config
    }

    // 从 localStorage 获取 token
    const userStoreStr = localStorage.getItem('ai-market-user')
    if (userStoreStr) {
      try {
        const userData = JSON.parse(userStoreStr)
        if (userData.token) {
          config.headers['Authorization'] = `Bearer ${userData.token}`
        } else {
          console.warn('Token不存在，用户数据:', userData)
        }
      } catch (e) {
        console.error('解析用户数据失败:', e)
        // 清除无效数据
        localStorage.removeItem('ai-market-user')
      }
    } else {
      console.warn('用户未登录，请求路径:', config.url)
    }

    // 添加时间戳防止缓存
    if (config.method === 'get') {
      config.params = {
        ...config.params,
        _t: Date.now()
      }
    }

    return config
  },
  (error: AxiosError) => {
    console.error('Request error:', error)
    return Promise.reject(error)
  }
)

// 响应拦截器
service.interceptors.response.use(
  (response: AxiosResponse) => {
    const res = response.data
    const requestConfig = response.config as RequestConfig

    // 如果是文件下载等直接返回响应
    if (response.config.responseType === 'blob') {
      return response
    }

    // 根据实际 API 响应格式调整
    if (res.code !== undefined && res.code !== 200) {
      const errorMsg = res.message || '请求失败'

      // Token 失效处理
      if (res.code === 401) {
        showWarning('登录已过期，请重新登录')
        clearAuthAndRedirect()
        return Promise.reject(new Error(errorMsg))
      }

      // 其他错误（如果设置了跳过错误提示，则不显示）
      if (!requestConfig.skipErrorNotification) {
        showError(errorMsg)
      }
      return Promise.reject(new Error(errorMsg))
    }

    return res
  },
  async (error: AxiosError) => {
    const { response, message: errMsg, config } = error
    const requestConfig = config as RequestConfig

    // 没有响应（网络错误、超时等）
    if (!response) {
      if (!requestConfig.skipErrorNotification) {
        if (errMsg?.includes('timeout')) {
          showError('请求超时，请稍后重试')
        } else if (errMsg?.includes('Network Error')) {
          showError('网络连接失败，请检查网络')
        } else {
          showError('请求失败，请稍后重试')
        }
      }
      return Promise.reject(error)
    }

    const { status, data } = response

    // 处理不同的HTTP状态码
    switch (status) {
      case 401:
        // 检查是否已经重试过
        if (requestConfig._retry) {
          // 已经重试过，直接跳转登录页
          clearAuthAndRedirect()
          return Promise.reject(error)
        }
        // 尝试刷新token或跳转登录页
        return handle401Error(error)

      case 403:
        if (!requestConfig.skipErrorNotification) {
          showError('没有权限访问此资源')
        }
        break

      case 404:
        if (!requestConfig.skipErrorNotification) {
          showError('请求的资源不存在')
        }
        break

      case 500:
      case 502:
      case 503:
      case 504:
        if (!requestConfig.skipErrorNotification) {
          showError('服务器错误，请稍后重试')
        }
        break

      default:
        if (!requestConfig.skipErrorNotification) {
          const errorMsg = (data as any)?.message || error.message || '请求失败'
          showError(errorMsg)
        }
    }

    return Promise.reject(error)
  }
)

export default service

// 导出类型
export type { RequestConfig }
