import request from '@/shared/utils/request'
import type { AxiosPromise } from 'axios'

// 登录请求参数
interface LoginData {
  phone?: string
  username?: string
  password?: string
  code?: string
  loginType?: string  // PASSWORD / SMS / ADMIN，默认PASSWORD
}

// ==================== 积分记录相关类型 ====================

// 积分记录数据
interface PointsHistoryData {
  id: number
  userId: number
  username?: string
  type: number           // 1-收入，2-支出
  typeDesc: string
  source: number
  sourceDesc: string
  amount: number
  beforeBalance: number
  afterBalance: number
  refId?: string
  refType?: string
  remark?: string
  createdAt: string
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

// 管理员登录请求参数
interface AdminLoginData {
  username: string
  password: string
}

// 用户相关 API
export const authApi = {
  login(data: LoginData): AxiosPromise {
    return request({
      url: '/auth/login',
      method: 'post',
      data,
      skipErrorNotification: true  // 登录错误由登录页面自行处理
    })
  },

  adminLogin(data: AdminLoginData): AxiosPromise {
    return request({
      url: '/auth/admin/login',
      method: 'post',
      data,
      skipErrorNotification: true
    })
  },

  register(data: RegisterData): AxiosPromise {
    return request({
      url: '/auth/register',
      method: 'post',
      data,
      skipErrorNotification: true  // 注册错误由注册页面自行处理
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

  // 检查今日是否已签到
  checkCheckInStatus(): AxiosPromise {
    return request({
      url: '/points/check-in/status',
      method: 'get'
    })
  },

  // 获取积分记录历史（包括收入和支出）
  getPointsHistory(params?: { page?: number; size?: number }): AxiosPromise {
    return request({
      url: '/points/history/my',
      method: 'get',
      params
    })
  },

  // 积分充值
  recharge(data: { packageId: number; paymentMethod: string }): AxiosPromise {
    return request({
      url: '/points/recharge',
      method: 'post',
      data
    })
  },

  // 获取充值套餐列表
  getRechargePackages(): AxiosPromise {
    return request({
      url: '/points/packages',
      method: 'get'
    })
  },

  // 获取支出记录列表
  getExpenseRecords(params?: { page?: number; size?: number }): AxiosPromise {
    return request({
      url: '/points/expense/records',
      method: 'get',
      params
    })
  },

  // 获取总支出积分
  getTotalExpensePoints(): AxiosPromise {
    return request({
      url: '/points/expense/total',
      method: 'get'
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
  },

  // 获取当前用户信息
  getCurrentUser(): AxiosPromise {
    return request({
      url: '/auth/user/info',
      method: 'get'
    })
  },

  // 更新用户资料
  updateProfile(data: { nickname?: string; email?: string; realName?: string }): AxiosPromise {
    return request({
      url: '/user/profile',
      method: 'put',
      data
    })
  },

  // 更新用户头像（传入头像URL）
  updateAvatar(avatar: string): AxiosPromise {
    return request({
      url: '/user/avatar',
      method: 'put',
      data: { avatar }
    })
  },

  // 上传头像（传入文件对象）
  uploadAvatar(file: File): AxiosPromise<{ url: string }> {
    const formData = new FormData()
    formData.append('file', file)
    return request({
      url: '/user/avatar/upload',
      method: 'post',
      data: formData,
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // 修改密码
  changePassword(data: { oldPassword: string; newPassword: string }): AxiosPromise {
    return request({
      url: '/user/password',
      method: 'put',
      data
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

// ==================== 视频生成相关类型定义 ====================

// 视频生成请求参数
interface VideoGenerationRequestData {
  prompt: string
  mode?: string
  duration?: number
  aspectRatio?: string
  model?: string
  style?: string
  cameraMovement?: string
  frameImageUrl?: string
  frameBinary?: string
  marketingStyle?: string
}

// 视频生成响应数据
interface VideoGenerationResponseData {
  code: number
  message: string
  taskId?: string
}

// ==================== 视频生成相关 API ====================

export const videoApi = {
  // 增强视频提示词
  enhancePrompt(prompt: string): AxiosPromise<{ enhancedPrompt: string }> {
    return request({
      url: '/video/enhance-prompt',
      method: 'post',
      data: { prompt }
    })
  },

  // 查询视频任务状态
  getTaskStatus(taskId: string): AxiosPromise<{
    taskId: string
    status: string
    videoUrl?: string
    coverUrl?: string
    model?: string
    message?: string
  }> {
    return request({
      url: `/video/task/${taskId}`,
      method: 'get'
    })
  }
}

// 导出类型供外部使用
export type {
  VideoGenerationRequestData,
  VideoGenerationResponseData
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
    const baseUrl = import.meta.env.VITE_API_BASE_URL || '/api'
    const url = new URL(`${baseUrl}/ai/chat/stream`, window.location.origin)
    Object.keys(data).forEach(key => {
      if (data[key as keyof ChatRequestData] !== undefined) {
        url.searchParams.append(key, String(data[key as keyof ChatRequestData]))
      }
    })
    return new EventSource(url.toString())
  },

  // 获取与指定机器人的对话历史（新API路径）
  getHistoryByBotId(botId: string, limit = 10): AxiosPromise<AIMessageData[]> {
    return request({
      url: `/ai/chat/bot/${botId}/history`,
      method: 'get',
      params: { limit }
    })
  },

  // 清除指定机器人的对话历史
  clearHistoryByBotId(botId: string): AxiosPromise<{ count: number }> {
    return request({
      url: `/ai/chat/bot/${botId}/history`,
      method: 'delete'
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
  type: number           // 2-图片, 3-视频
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
  type?: number         // 2-图片, 3-视频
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

// ==================== 文生图相关类型定义 ====================

// 文生图请求参数
interface ImageGenerationRequestData {
  prompt: string
  negativePrompt?: string
  width?: number
  height?: number
  count?: number
  seed?: number
  promptWeight?: number
  style?: string
  aspectRatio?: string
}

// 生成的图片数据
interface GeneratedImageData {
  url: string
  b64Image?: string
  index?: number
}

// 文生图响应数据
interface ImageGenerationResponseData {
  code: number
  message: string
  requestId?: string
  data?: GeneratedImageData[]
  usage?: {
    promptTokens: number
    totalTokens: number
  }
}

// ==================== 文生图相关 API ====================

export const imageApi = {
  // 生成图片
  generate(data: ImageGenerationRequestData): AxiosPromise<ImageGenerationResponseData> {
    return request({
      url: '/image/generate',
      method: 'post',
      data
    })
  },

  // 快速生成图片（GET方式）
  quickGenerate(prompt: string, width = 1024, height = 1024): AxiosPromise<ImageGenerationResponseData> {
    return request({
      url: '/image/generate',
      method: 'get',
      params: { prompt, width, height }
    })
  },

  // 对话生成图片（SSE流式）- 从用户对话中直接生成图片
  chatGenerate(message: string): Promise<Response> {
    const userStoreStr = localStorage.getItem('ai-market-user')
    const token = userStoreStr ? JSON.parse(userStoreStr).token : ''
    return fetch('/api/image/chat', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`
      },
      body: JSON.stringify({ message })
    })
  },

  // 增强图片提示词
  enhancePrompt(prompt: string): AxiosPromise<{ enhancedPrompt: string }> {
    return request({
      url: '/image/enhance-prompt',
      method: 'post',
      data: { prompt }
    })
  }
}

// 导出generateImage函数供组件使用
export const generateImage = imageApi.generate

// ==================== 营销助手相关类型定义 ====================

// 营销策略生成请求参数
interface MarketingRequestData {
  input: string
}

// 营销策略生成结果
interface MarketingResultData {
  taskId: string
  message: string
}

// 营销策略详情
interface MarketingDetailData {
  status: 'processing' | 'completed' | 'validation_failed' | 'failed'
  message?: string
  error?: string
  extractedInfo?: {
    product_name: string
    company_name: string
    industry: string
    target_audience: string
    budget: number
    timeline: string
    marketing_goal: string
  }
  marketAnalysis?: string
  marketingStrategy?: string
  marketingContent?: string
  score?: number
  feedback?: string
  optimizationCount?: number
}

// ==================== 营销助手相关 API ====================

export const marketingApi = {
  // 异步生成营销策略
  generateStrategy(data: MarketingRequestData): AxiosPromise<MarketingResultData> {
    return request({
      url: '/marketing/generate',
      method: 'post',
      data
    })
  },

  // 同步生成营销策略（用于测试）
  generateStrategySync(data: MarketingRequestData): AxiosPromise<MarketingDetailData> {
    return request({
      url: '/marketing/generate-sync',
      method: 'post',
      data
    })
  },

  // 查询营销策略生成结果
  getResult(taskId: string): AxiosPromise<MarketingDetailData> {
    return request({
      url: `/marketing/result/${taskId}`,
      method: 'get'
    })
  }
}

// ==================== 交互式营销助手相关类型定义 ====================

// 交互式聊天请求参数
interface InteractiveChatRequestData {
  sessionId?: string
  message: string
}

// 交互式聊天响应数据
interface InteractiveChatResponseData {
  sessionId: string
  reply: string
  needMoreInfo: boolean
  isCompleted: boolean
  extractedInfo?: Record<string, any>
}

// 交互式会话结果
interface InteractiveSessionResultData {
  sessionId: string
  status: 'need_more_info' | 'processing' | 'completed' | 'failed'
  message?: string
  promptMessage?: string
  extractedInfo?: Record<string, any>
  error?: string
  [key: string]: any
}

// ==================== 交互式营销助手相关 API ====================

export const interactiveMarketingApi = {
  // 发送消息（会话不存在时自动创建新会话）
  chat(data: InteractiveChatRequestData): AxiosPromise<InteractiveChatResponseData> {
    return request({
      url: '/marketing/interactive/chat',
      method: 'post',
      data
    })
  },

  // 查询会话结果
  getResult(sessionId: string): AxiosPromise<InteractiveSessionResultData> {
    return request({
      url: `/marketing/interactive/result/${sessionId}`,
      method: 'get'
    })
  },

  // 结束会话
  endSession(sessionId: string): AxiosPromise<void> {
    return request({
      url: `/marketing/interactive/session/${sessionId}`,
      method: 'delete'
    })
  }
}

// ==================== 管理员API密钥相关类型定义 ====================

// API密钥数据
interface ApiKeyData {
  id: number
  name: string
  keySuffix: string
  accessKey?: string
  scopes: string
  expiresAt?: string
  lastUsedAt?: string
  usageCount: number
  status: number
  statusDesc: string
  createdAt: string
}

// 创建API密钥请求参数
interface CreateApiKeyData {
  name: string
  scopes?: string
  expireDays?: number
}

// ==================== 管理员API密钥相关 API ====================

export const adminApiKeyApi = {
  // 创建API密钥
  create(data: CreateApiKeyData): AxiosPromise<ApiKeyData> {
    return request({
      url: '/admin/apikey/create',
      method: 'post',
      data
    })
  },

  // 获取所有API密钥列表
  list(): AxiosPromise<ApiKeyData[]> {
    return request({
      url: '/admin/apikey/list',
      method: 'get'
    })
  },

  // 删除API密钥
  delete(keyId: number): AxiosPromise<void> {
    return request({
      url: `/admin/apikey/${keyId}`,
      method: 'delete'
    })
  },

  // 禁用API密钥
  disable(keyId: number): AxiosPromise<void> {
    return request({
      url: `/admin/apikey/${keyId}/disable`,
      method: 'put'
    })
  },

  // 启用API密钥
  enable(keyId: number): AxiosPromise<void> {
    return request({
      url: `/admin/apikey/${keyId}/enable`,
      method: 'put'
    })
  }
}

// ==================== 消息通知相关类型定义 ====================

// 通知数据
interface NotificationData {
  id: number
  userId?: number
  type: number
  typeName: string
  title: string
  content: string
  linkUrl?: string
  linkType?: string
  isRead: boolean
  readAt?: string
  createdAt: string
}

// 分页通知结果
interface NotificationPageResult {
  records: NotificationData[]
  total: number
  current: number
  size: number
}

// 获取通知列表参数
interface GetNotificationsParams {
  type?: number
  isRead?: boolean
  page?: number
  size?: number
}

// ==================== 消息通知相关 API ====================

export const notificationApi = {
  // 获取通知列表
  getList(params?: GetNotificationsParams): AxiosPromise<NotificationPageResult> {
    return request({
      url: '/notification/list',
      method: 'get',
      params
    })
  },

  // 获取未读通知数量
  getUnreadCount(): AxiosPromise<number> {
    return request({
      url: '/notification/unread-count',
      method: 'get'
    })
  },

  // 标记通知为已读
  markAsRead(notifyId: number): AxiosPromise<void> {
    return request({
      url: `/notification/read/${notifyId}`,
      method: 'post'
    })
  },

  // 标记所有通知为已读
  markAllAsRead(): AxiosPromise<void> {
    return request({
      url: '/notification/read-all',
      method: 'post'
    })
  },

  // 批量标记通知为已读
  batchMarkAsRead(notifyIds: number[]): AxiosPromise<void> {
    return request({
      url: '/notification/read-batch',
      method: 'post',
      data: notifyIds
    })
  },

  // 删除通知
  delete(notifyId: number): AxiosPromise<void> {
    return request({
      url: `/notification/${notifyId}`,
      method: 'delete'
    })
  }
}

// 导出类型供外部使用
export type { NotificationData, NotificationPageResult, GetNotificationsParams, SendNotificationParams }

// ==================== 管理员用户管理相关类型定义 ====================

// 用户数据（管理员）
interface AdminUserData {
  id: number
  username: string
  nickname?: string
  realName?: string
  email?: string
  phone?: string
  avatar?: number
  status: number
  statusDesc?: string
  deptId?: number
  roles?: RoleVO[]
  lastLoginAt?: string
  lastLoginIp?: string
  createdAt?: string
}

// 角色数据（简略）
interface RoleVO {
  id: number
  roleCode: string
  roleName: string
}

// 创建用户请求参数
interface CreateUserData {
  username: string
  password: string
  nickname?: string
  realName?: string
  email?: string
  phone?: string
  roleIds?: number[]
}

// 更新用户请求参数
interface UpdateUserData {
  nickname?: string
  realName?: string
  email?: string
  phone?: string
  deptId?: number
}

// 分页结果
interface PageResult<T> {
  records: T[]
  total: number
  current: number
  size: number
}

// ==================== 管理员用户管理相关 API ====================

export const adminUserApi = {
  // 分页查询用户列表
  getPage(params: { page?: number; size?: number; username?: string; roleId?: number }): AxiosPromise<PageResult<AdminUserData>> {
    return request({
      url: '/admin/user/page',
      method: 'get',
      params
    })
  },

  // 获取用户详情
  getById(userId: number): AxiosPromise<AdminUserData> {
    return request({
      url: `/admin/user/${userId}`,
      method: 'get'
    })
  },

  // 创建用户
  create(data: CreateUserData): AxiosPromise<{ id: number }> {
    return request({
      url: '/admin/user/create',
      method: 'post',
      data
    })
  },

  // 更新用户信息
  update(userId: number, data: UpdateUserData): AxiosPromise<void> {
    return request({
      url: `/admin/user/${userId}`,
      method: 'put',
      data
    })
  },

  // 更新用户状态
  updateStatus(userId: number, status: number): AxiosPromise<void> {
    return request({
      url: `/admin/user/${userId}/status`,
      method: 'put',
      params: { status }
    })
  },

  // 删除用户
  delete(userId: number): AxiosPromise<void> {
    return request({
      url: `/admin/user/${userId}`,
      method: 'delete'
    })
  },

  // 获取用户角色列表
  getRoles(userId: number): AxiosPromise<RoleVO[]> {
    return request({
      url: `/admin/user/${userId}/roles`,
      method: 'get'
    })
  },

  // 为用户分配角色
  assignRoles(userId: number, roleIds: number[]): AxiosPromise<void> {
    return request({
      url: `/admin/user/${userId}/roles`,
      method: 'post',
      data: roleIds
    })
  },

  // 重置用户密码
  resetPassword(userId: number): AxiosPromise<{ password: string }> {
    return request({
      url: `/admin/user/${userId}/reset-password`,
      method: 'post'
    })
  }
}

// ==================== 管理员角色管理相关 API ====================

interface RoleData {
  id: number
  roleCode: string
  roleName: string
  description?: string
  sortOrder?: number
  createdAt?: string
}

export const adminRoleApi = {
  // 获取所有角色列表
  getList(): AxiosPromise<RoleData[]> {
    return request({
      url: '/admin/role/list',
      method: 'get'
    })
  },

  // 分页查询角色列表
  getPage(params: { page?: number; size?: number }): AxiosPromise<PageResult<RoleData>> {
    return request({
      url: '/admin/role/page',
      method: 'get',
      params
    })
  },

  // 获取角色详情
  getById(roleId: number): AxiosPromise<RoleData> {
    return request({
      url: `/admin/role/${roleId}`,
      method: 'get'
    })
  },

  // 创建角色
  create(data: { roleCode: string; roleName: string; description?: string; sortOrder?: number }): AxiosPromise<RoleData> {
    return request({
      url: '/admin/role',
      method: 'post',
      data
    })
  },

  // 更新角色
  update(data: { id: number; roleCode: string; roleName: string; description?: string; sortOrder?: number }): AxiosPromise<RoleData> {
    return request({
      url: '/admin/role',
      method: 'put',
      data
    })
  },

  // 删除角色
  delete(roleId: number): AxiosPromise<void> {
    return request({
      url: `/admin/role/${roleId}`,
      method: 'delete'
    })
  },

  // 获取角色权限
  getPermissions(roleId: number): AxiosPromise<number[]> {
    return request({
      url: `/admin/role/${roleId}/permissions`,
      method: 'get'
    })
  },

  // 分配角色权限
  assignPermissions(roleId: number, permissionIds: number[]): AxiosPromise<void> {
    return request({
      url: `/admin/role/${roleId}/permissions`,
      method: 'put',
      data: permissionIds
    })
  }
}

// ==================== Admin Dashboard 相关类型定义 ====================

// Dashboard 核心指标数据
interface DashboardStatsData {
  totalUsers: number
  todayNewUsers: number
  activeUsers: number
  todayMessages: number
  todayTokens: number
  todayAssets: number
  todayRecharge: number
  userGrowthRate: number
  tokenGrowthRate: number
  rechargeGrowthRate: number
}

// 趋势数据点
interface TrendDataPoint {
  date: string
  value: number
  fullDate?: string
}

// 趋势数据
interface DashboardTrendData {
  userTrend: TrendDataPoint[]
  tokenTrend: TrendDataPoint[]
  rechargeTrend: TrendDataPoint[]
  messageTrend: TrendDataPoint[]
}

// 名称-值数据点
interface NameValueData {
  name: string
  value: number
  percentage: number
}

// 分布数据
interface DashboardDistributionData {
  botUsage: NameValueData[]
  assetType: NameValueData[]
  pointsSource: NameValueData[]
}

// Dashboard 概览数据
interface DashboardOverviewData {
  stats: DashboardStatsData
  trendData: DashboardTrendData
  distributionData: DashboardDistributionData
}

// ==================== Admin Dashboard 相关 API ====================

export const adminDashboardApi = {
  // 获取概览数据
  getOverview(): AxiosPromise<DashboardOverviewData> {
    return request({
      url: '/admin/dashboard/overview',
      method: 'get'
    })
  },

  // 获取趋势数据
  getTrend(days: number = 7): AxiosPromise<DashboardTrendData> {
    return request({
      url: '/admin/dashboard/trend',
      method: 'get',
      params: { days }
    })
  },

  // 获取分布数据
  getDistribution(): AxiosPromise<DashboardDistributionData> {
    return request({
      url: '/admin/dashboard/distribution',
      method: 'get'
    })
  }
}

// ==================== 管理员权限管理相关 API ====================

export const adminPermissionApi = {
  // 获取所有权限
  getList(): AxiosPromise<PermissionData[]> {
    return request({
      url: '/admin/permission/list',
      method: 'get'
    })
  },

  // 分页查询权限
  getPage(params?: { page?: number; size?: number }): AxiosPromise<PageResult<PermissionData>> {
    return request({
      url: '/admin/permission/page',
      method: 'get',
      params
    })
  },

  // 获取权限详情
  getById(permissionId: number): AxiosPromise<PermissionData> {
    return request({
      url: `/admin/permission/${permissionId}`,
      method: 'get'
    })
  },

  // 创建权限
  create(data: Partial<PermissionData>): AxiosPromise<PermissionData> {
    return request({
      url: '/admin/permission',
      method: 'post',
      data
    })
  },

  // 更新权限
  update(data: Partial<PermissionData>): AxiosPromise<PermissionData> {
    return request({
      url: '/admin/permission',
      method: 'put',
      data
    })
  },

  // 删除权限
  delete(permissionId: number): AxiosPromise<void> {
    return request({
      url: `/admin/permission/${permissionId}`,
      method: 'delete'
    })
  }
}

// 权限数据类型
interface PermissionData {
  id: number
  parentId?: number
  permissionCode: string
  permissionName: string
  permissionType?: number
  path?: string
  perms?: string
  icon?: string
  sortOrder?: number
  createdAt?: string
}

// ==================== 管理员通知管理相关 API ====================

// 发送通知参数
interface SendNotificationParams {
  type: number
  title: string
  content: string
}

export const adminNotificationApi = {
  // 分页查询所有通知
  getPage(params?: { page?: number; size?: number; type?: number }): AxiosPromise<NotificationPageResult> {
    return request({
      url: '/admin/notification/page',
      method: 'get',
      params
    })
  },

  // 向所有用户广播通知
  send(data: SendNotificationParams): AxiosPromise<void> {
    return request({
      url: '/admin/notification/send',
      method: 'post',
      data
    })
  },

  // 删除通知
  delete(notifyId: number): AxiosPromise<void> {
    return request({
      url: `/admin/notification/${notifyId}`,
      method: 'delete'
    })
  }
}

// ==================== 管理员商品管理相关 API ====================

interface ProductData {
  id?: number
  name: string
  description?: string
  price: number
  points?: number
  bonus?: number
  sales?: number
  imageUrl?: string
  sortOrder?: number
  status?: number
  createdAt?: string
}

export const adminProductApi = {
  getPage(params?: { page?: number; size?: number; keyword?: string }): AxiosPromise<PageResult<ProductData>> {
    return request({ url: '/admin/product/page', method: 'get', params })
  },

  getList(): AxiosPromise<ProductData[]> {
    return request({ url: '/admin/product/list', method: 'get' })
  },

  getById(id: number): AxiosPromise<ProductData> {
    return request({ url: `/admin/product/${id}`, method: 'get' })
  },

  create(data: Partial<ProductData>): AxiosPromise<ProductData> {
    return request({ url: '/admin/product', method: 'post', data })
  },

  update(data: Partial<ProductData>): AxiosPromise<ProductData> {
    return request({ url: '/admin/product', method: 'put', data })
  },

  delete(id: number): AxiosPromise<void> {
    return request({ url: `/admin/product/${id}`, method: 'delete' })
  }
}

// ==================== 管理员内容管理相关 API ====================

interface ArticleData {
  id?: number
  title: string
  content?: string
  excerpt?: string
  type?: number
  coverImage?: string
  views?: number
  likes?: number
  comments?: number
  status?: number
  createdAt?: string
}

export const adminArticleApi = {
  getPage(params?: { page?: number; size?: number; keyword?: string; type?: number }): AxiosPromise<PageResult<ArticleData>> {
    return request({ url: '/admin/article/page', method: 'get', params })
  },

  getById(id: number): AxiosPromise<ArticleData> {
    return request({ url: `/admin/article/${id}`, method: 'get' })
  },

  create(data: Partial<ArticleData>): AxiosPromise<ArticleData> {
    return request({ url: '/admin/article', method: 'post', data })
  },

  update(data: Partial<ArticleData>): AxiosPromise<ArticleData> {
    return request({ url: '/admin/article', method: 'put', data })
  },

  delete(id: number): AxiosPromise<void> {
    return request({ url: `/admin/article/${id}`, method: 'delete' })
  }
}

// ==================== 管理员积分记录相关类型定义 ====================

// 积分历史数据
interface AdminPointsHistoryData {
  id: number
  userId: number
  username?: string
  type: number
  typeDesc: string
  source: number
  sourceDesc: string
  amount: number
  beforeBalance: number
  afterBalance: number
  refId?: string
  refType?: string
  remark?: string
  createdAt: string
}

// ==================== 管理员积分记录相关 API ====================

export const adminPointsHistoryApi = {
  // 分页查询所有积分记录
  getPage(params?: { page?: number; size?: number; keyword?: string; type?: number }): AxiosPromise<PageResult<AdminPointsHistoryData>> {
    return request({
      url: '/admin/points/history/page',
      method: 'get',
      params
    })
  },

  // 获取指定用户积分记录
  getByUserId(userId: number, params?: { page?: number; size?: number }): AxiosPromise<PageResult<AdminPointsHistoryData>> {
    return request({
      url: `/admin/points/history/${userId}`,
      method: 'get',
      params
    })
  }
}

// ==================== 管理员 Bot 管理相关类型定义 ====================

// Bot 数据（管理员）
interface AdminBotData {
  id?: number
  botId?: string
  name: string
  description?: string
  systemPrompt?: string
  functionType: string
  modeType: string
  status: number
  sortOrder?: number
  createdAt?: string
  updatedAt?: string
}

// ==================== 管理员 Bot 管理相关 API ====================

export const adminBotApi = {
  // 分页查询
  getPage(params?: { page?: number; size?: number; keyword?: string }): AxiosPromise<PageResult<AdminBotData>> {
    return request({
      url: '/admin/bot/page',
      method: 'get',
      params
    })
  },

  // 获取所有
  getList(): AxiosPromise<AdminBotData[]> {
    return request({
      url: '/admin/bot/list',
      method: 'get'
    })
  },

  // 获取详情
  getById(id: number): AxiosPromise<AdminBotData> {
    return request({
      url: `/admin/bot/${id}`,
      method: 'get'
    })
  },

  // 创建
  create(data: Partial<AdminBotData>): AxiosPromise<AdminBotData> {
    return request({
      url: '/admin/bot',
      method: 'post',
      data
    })
  },

  // 更新
  update(id: number, data: Partial<AdminBotData>): AxiosPromise<AdminBotData> {
    return request({
      url: `/admin/bot/${id}`,
      method: 'put',
      data
    })
  },

  // 删除
  delete(id: number): AxiosPromise<void> {
    return request({
      url: `/admin/bot/${id}`,
      method: 'delete'
    })
  },

  // 切换状态
  toggleStatus(id: number): AxiosPromise<void> {
    return request({
      url: `/admin/bot/${id}/toggle-status`,
      method: 'put'
    })
  }
}

// 导出类型
export type {
  AdminUserData,
  RoleVO,
  CreateUserData,
  UpdateUserData,
  RoleData,
  PageResult,
  DashboardStatsData,
  TrendDataPoint,
  DashboardTrendData,
  NameValueData,
  DashboardDistributionData,
  DashboardOverviewData,
  AdminBotData,
  AdminPointsHistoryData,
  PermissionData,
  ProductData,
  ArticleData
}

// ==================== 管理员资产管理相关 API ====================

export const adminAssetApi = {
  // 分页查询所有资产
  getPage(params?: { page?: number; size?: number; keyword?: string; type?: number; userId?: number }): AxiosPromise {
    return request({
      url: '/admin/asset/page',
      method: 'get',
      params
    })
  },

  // 资产统计
  getStats(): AxiosPromise<{ total: number; image: number; video: number }> {
    return request({
      url: '/admin/asset/stats',
      method: 'get'
    })
  },

  // 获取资产详情
  getById(id: number): AxiosPromise {
    return request({
      url: `/admin/asset/${id}`,
      method: 'get'
    })
  },

  // 删除资产
  delete(id: number): AxiosPromise<void> {
    return request({
      url: `/admin/asset/${id}`,
      method: 'delete'
    })
  },

  // 批量删除资产
  batchDelete(ids: number[]): AxiosPromise<void> {
    return request({
      url: '/admin/asset/batch',
      method: 'delete',
      data: ids
    })
  }
}

// ==================== 管理员对话管理相关 API ====================

export const adminChatApi = {
  // 获取对话统计
  getStats(): AxiosPromise {
    return request({
      url: '/admin/chat/stats',
      method: 'get'
    })
  },

  // 分页查询对话列表
  getPage(params?: Record<string, any>): AxiosPromise {
    return request({
      url: '/admin/chat',
      method: 'get',
      params
    })
  }
}

// ==================== 系统配置相关类型定义 ====================

// 系统配置数据
interface SystemConfigData {
  id: number
  configKey: string
  configValue: string
  configType: string
  configGroup: string
  configName: string
  configDesc?: string
  isPublic: boolean
  sortOrder: number
  createdAt: string
  updatedAt: string
}

// 更新配置请求参数
interface UpdateConfigData {
  configKey: string
  configValue: string
}

// ==================== 系统配置相关 API ====================

export const adminConfigApi = {
  // 获取所有配置
  getAll(): AxiosPromise<SystemConfigData[]> {
    return request({
      url: '/admin/config',
      method: 'get'
    })
  },

  // 根据分组获取配置
  getByGroup(group: string): AxiosPromise<SystemConfigData[]> {
    return request({
      url: `/admin/config/group/${group}`,
      method: 'get'
    })
  },

  // 获取单个配置
  get(configKey: string): AxiosPromise<SystemConfigData> {
    return request({
      url: `/admin/config/${configKey}`,
      method: 'get'
    })
  },

  // 更新配置
  update(data: UpdateConfigData): AxiosPromise<void> {
    return request({
      url: '/admin/config',
      method: 'put',
      data
    })
  },

  // 批量更新配置
  batchUpdate(data: UpdateConfigData[]): AxiosPromise<void> {
    return request({
      url: '/admin/config/batch',
      method: 'put',
      data
    })
  },

  // 创建配置
  create(data: Partial<SystemConfigData>): AxiosPromise<void> {
    return request({
      url: '/admin/config',
      method: 'post',
      data
    })
  },

  // 删除配置
  delete(configKey: string): AxiosPromise<void> {
    return request({
      url: `/admin/config/${configKey}`,
      method: 'delete'
    })
  },

  // 获取按分组的配置Map
  getGroupAsMap(group: string): AxiosPromise<Record<string, string>> {
    return request({
      url: `/admin/config/map/${group}`,
      method: 'get'
    })
  }
}

// ==================== 日志相关类型定义 ====================

// 统一日志数据（合并登录日志和操作日志）
export interface LogData {
  id: number
  userId?: number
  username?: string
  logType: string           // LOGIN/OPERATION
  operationType: string     // LOGIN/LOGOUT/CREATE/UPDATE/DELETE/OTHER
  module?: string
  description?: string
  requestMethod?: string
  requestUrl?: string
  requestParams?: string
  responseData?: string
  ipAddress?: string
  location?: string
  userAgent?: string
  browser?: string
  os?: string
  status: number
  errorMsg?: string
  executeTime?: number
  createdAt: string
  updatedAt?: string
}

// 分页查询参数
export interface LogPageParams {
  pageNum: number
  pageSize: number
  logType?: string          // LOGIN/OPERATION - 用于过滤日志类型
  userId?: number
  username?: string
  operationType?: string
  module?: string
  status?: number
  startTime?: string
  endTime?: string
}

// 分页结果
export interface LogPageResult {
  records: LogData[]
  total: number
  current: number
  size: number
}

// ==================== 日志相关 API ====================

// 统一日志API
export const adminLogApi = {
  // 分页查询日志（通过logType参数过滤登录日志或操作日志）
  page(params: LogPageParams): AxiosPromise<LogPageResult> {
    return request({
      url: '/admin/log/page',
      method: 'get',
      params
    })
  },

  // 获取日志详情
  getById(id: number): AxiosPromise<LogData> {
    return request({
      url: `/admin/log/${id}`,
      method: 'get'
    })
  },

  // 删除日志
  delete(id: number): AxiosPromise<void> {
    return request({
      url: `/admin/log/${id}`,
      method: 'delete'
    })
  },

  // 清空指定类型的日志
  clean(logType: string): AxiosPromise<void> {
    return request({
      url: `/admin/log/clean/${logType}`,
      method: 'delete'
    })
  },

  // 导出日志
  export(params: LogPageParams): AxiosPromise<Blob> {
    return request({
      url: '/admin/log/export',
      method: 'get',
      params,
      responseType: 'blob'
    })
  }
}

// 兼容旧API（保持向后兼容）
export interface OperationLogData {
  id: number
  userId: number
  username: string
  operationType: string
  module: string
  description: string
  requestMethod: string
  requestUrl: string
  requestParams?: string
  responseData?: string
  ipAddress: string
  userAgent: string
  status: number
  errorMsg?: string
  executeTime?: number
  createdAt: string
}

export interface LoginLogData {
  id: number
  userId: number
  username: string
  loginType: string
  ipAddress: string
  location?: string
  browser?: string
  os?: string
  status: number
  errorMsg?: string
  createdAt: string
}

export const adminOperationLogApi = {
  // 分页查询操作日志
  page(params: LogPageParams): AxiosPromise<LogPageResult<OperationLogData>> {
    return request({
      url: '/admin/log/page',
      method: 'get',
      params: { ...params, logType: 'OPERATION' }
    })
  },

  // 获取操作日志详情
  getById(id: number): AxiosPromise<OperationLogData> {
    return request({
      url: `/admin/log/${id}`,
      method: 'get'
    })
  },

  // 删除操作日志
  delete(id: number): AxiosPromise<void> {
    return request({
      url: `/admin/log/${id}`,
      method: 'delete'
    })
  }
}

export const adminLoginLogApi = {
  // 分页查询登录日志
  page(params: LogPageParams): AxiosPromise<LogPageResult<LoginLogData>> {
    return request({
      url: '/admin/log/page',
      method: 'get',
      params: { ...params, logType: 'LOGIN' }
    })
  },

  // 获取登录日志详情
  getById(id: number): AxiosPromise<LoginLogData> {
    return request({
      url: `/admin/log/${id}`,
      method: 'get'
    })
  }
}

