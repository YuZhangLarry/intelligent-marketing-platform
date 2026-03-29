import request from '@/shared/utils/request'
import type { AxiosPromise } from 'axios'

// 登录请求参数
interface LoginData {
  username: string
  password: string
}

// 注册请求参数
interface RegisterData {
  username: string
  password: string
  confirmPassword: string
  phone: string
  code: string
}

// 获取工具列表参数
interface GetToolsParams {
  page?: number
  pageSize?: number
  category?: string
  keyword?: string
}

// 工具数据
interface ToolData {
  name: string
  description: string
  category?: string
  url?: string
  [key: string]: any
}

// 用户相关 API
export const authApi = {
  login(data: LoginData): AxiosPromise {
    return request({
      url: '/auth/login',
      method: 'post',
      data
    })
  },

  register(data: RegisterData): AxiosPromise {
    return request({
      url: '/auth/register',
      method: 'post',
      data
    })
  },

  logout(): AxiosPromise {
    return request({
      url: '/auth/logout',
      method: 'post'
    })
  },

  getUserInfo(): AxiosPromise {
    return request({
      url: '/auth/user/info',
      method: 'get'
    })
  },

  checkLogin(): AxiosPromise {
    return request({
      url: '/auth/check',
      method: 'get'
    })
  },

  getTokenInfo(): AxiosPromise {
    return request({
      url: '/auth/token/info',
      method: 'get'
    })
  },

  sendCode(phone: string): AxiosPromise {
    return request({
      url: '/auth/send-code',
      method: 'post',
      params: { phone }
    })
  },

  // 获取用户积分信息
  getMyPoints(): AxiosPromise {
    return request({
      url: '/points/my',
      method: 'get'
    })
  },

  // 每日签到
  dailyCheckIn(): AxiosPromise {
    return request({
      url: '/points/check-in',
      method: 'post'
    })
  },

  // Token 续期
  renewToken(): AxiosPromise<{ timeout: number }> {
    return request({
      url: '/auth/token/renew',
      method: 'post'
    })
  },

  // 获取 Token 剩余有效期
  getTokenTimeout(): AxiosPromise<{ timeout: number }> {
    return request({
      url: '/auth/token/timeout',
      method: 'get'
    })
  }
}

// AI 工具相关 API
export const toolApi = {
  getList(params?: GetToolsParams): AxiosPromise {
    return request({
      url: '/tools',
      method: 'get',
      params
    })
  },

  getDetail(id: number | string): AxiosPromise {
    return request({
      url: `/tools/${id}`,
      method: 'get'
    })
  },

  create(data: ToolData): AxiosPromise {
    return request({
      url: '/tools',
      method: 'post',
      data
    })
  },

  update(id: number | string, data: Partial<ToolData>): AxiosPromise {
    return request({
      url: `/tools/${id}`,
      method: 'put',
      data
    })
  },

  delete(id: number | string): AxiosPromise {
    return request({
      url: `/tools/${id}`,
      method: 'delete'
    })
  }
}

export default request

// ==================== 聊天相关类型定义 ====================

// 聊天请求参数
interface ChatRequestData {
  message: string
  conversationId?: string
  botId?: string
  modeType?: string
  functionType?: string
  stream?: boolean
  enableMemory?: boolean
}

// 聊天响应数据
interface ChatResponseData {
  content: string
  conversationId: string
  model: string
}

// AI消息数据
interface AIMessageData {
  id: number
  userId: number
  botId?: string
  content: string
  role: 'USER' | 'ASSISTANT'
  createdAt: string
  [key: string]: any
}

// 机器人数据
interface BotData {
  id: number
  botId: string
  name: string
  description: string
  avatar?: string
  systemPrompt?: string
  functionType: string
  modeType: string
  status: number
  sortOrder: number
  [key: string]: any
}

// ==================== 聊天相关 API ====================

// 机器人相关 API
export const botApi = {
  // 获取所有启用的机器人列表
  getList(): AxiosPromise {
    return request({
      url: '/ai/bot/list',
      method: 'get'
    })
  },

  // 根据botId获取机器人详情
  getById(botId: string): AxiosPromise {
    return request({
      url: `/ai/bot/${botId}`,
      method: 'get'
    })
  },

  // 根据功能类型获取机器人
  getByFunctionType(functionType: string): AxiosPromise {
    return request({
      url: `/ai/bot/detail/${functionType}`,
      method: 'get'
    })
  }
}

// 聊天相关 API
export const chatApi = {
  // 普通聊天（非流式）
  chat(data: ChatRequestData): AxiosPromise<ChatResponseData> {
    return request({
      url: '/ai/chat',
      method: 'post',
      data
    })
  },

  // 流式聊天（SSE）
  chatStream(data: ChatRequestData): EventSource {
    const url = new URL('/api/ai/chat/stream', import.meta.env.VITE_API_BASE_URL || window.location.origin)
    Object.keys(data).forEach(key => {
      if (data[key as keyof ChatRequestData] !== undefined) {
        url.searchParams.append(key, String(data[key as keyof ChatRequestData]))
      }
    })
    return new EventSource(url.toString())
  },

  // 获取与指定机器人的对话历史
  getHistoryByBotId(botId: string, limit = 10): AxiosPromise<AIMessageData[]> {
    return request({
      url: `/ai/chat/history/${botId}`,
      method: 'get',
      params: { limit }
    })
  },

  // 获取对话历史（根据功能类型）
  getHistory(functionType: string, limit = 20): AxiosPromise<AIMessageData[]> {
    return request({
      url: '/ai/chat/history',
      method: 'get',
      params: { functionType, limit }
    })
  },

  // 清除对话历史
  clearHistory(functionType: string): AxiosPromise<{ count: number }> {
    return request({
      url: '/ai/chat/history',
      method: 'delete',
      params: { functionType }
    })
  }
}

// ==================== 资产相关类型定义 ====================

// 资产数据
interface AssetData {
  id: number
  userId: number
  type: number           // 1-文本, 2-图片, 3-视频, 4-音频
  title: string
  content?: string
  url?: string
  thumbnailUrl?: string
  fileSize?: number
  width?: number
  height?: number
  duration?: number
  model?: string
  tokensUsed?: number
  status: number
  statusDesc?: string
  errorMessage?: string
  createdAt: string
}

// 分页结果
interface PageResult<T> {
  records: T[]
  total: number
  page: number
  size: number
}

// 获取资产列表参数
interface GetAssetsParams {
  type?: number         // 1-文本, 2-图片, 3-视频, 4-音频
  page?: number
  size?: number
}

// ==================== 资产相关 API ====================

export const assetApi = {
  // 获取用户资产列表
  getMyAssets(params?: GetAssetsParams): AxiosPromise<PageResult<AssetData>> {
    return request({
      url: '/asset/my',
      method: 'get',
      params
    })
  },

  // 获取资产详情
  getById(id: number | string): AxiosPromise<AssetData> {
    return request({
      url: `/asset/${id}`,
      method: 'get'
    })
  },

  // 获取资产统计
  getStats(): AxiosPromise<number[]> {
    return request({
      url: '/asset/stats',
      method: 'get'
    })
  },

  // 更新资产信息
  update(id: number | string, data: { title: string; content?: string }): AxiosPromise<void> {
    return request({
      url: `/asset/${id}`,
      method: 'put',
      params: data
    })
  },

  // 删除资产
  delete(id: number | string): AxiosPromise<void> {
    return request({
      url: `/asset/${id}`,
      method: 'delete'
    })
  },

  // 批量删除资产
  batchDelete(ids: number[]): AxiosPromise<void> {
    return request({
      url: '/asset/batch',
      method: 'delete',
      data: ids
    })
  }
}

// ==================== 文件上传相关 API ====================

// 上传结果
interface UploadResult {
  url: string
  filename: string
  originalFilename: string
  fileSize: number
  contentType: string
  assetId: number
}

export const fileApi = {
  // 上传图片
  uploadImage(file: File): AxiosPromise<UploadResult> {
    const formData = new FormData()
    formData.append('file', file)
    return request({
      url: '/file/upload/image',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // 上传视频
  uploadVideo(file: File): AxiosPromise<UploadResult> {
    const formData = new FormData()
    formData.append('file', file)
    return request({
      url: '/file/upload/video',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // 上传音频
  uploadAudio(file: File): AxiosPromise<UploadResult> {
    const formData = new FormData()
    formData.append('file', file)
    return request({
      url: '/file/upload/audio',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // 上传文档
  uploadDocument(file: File): AxiosPromise<UploadResult> {
    const formData = new FormData()
    formData.append('file', file)
    return request({
      url: '/file/upload/document',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // 下载文件
  download(filePath: string): string {
    const baseUrl = import.meta.env.VITE_API_BASE_URL || '/api'
    return `${baseUrl}/file/download/${filePath}`
  }
}
