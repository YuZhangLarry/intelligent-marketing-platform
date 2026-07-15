<template>
  <div class="settings">
    <div class="settings-layout">
      <!-- Sidebar -->
      <aside class="settings-sidebar">
        <nav class="settings-nav">
          <button
            v-for="tab in tabs"
            :key="tab.key"
            class="nav-item"
            :class="{ active: activeTab === tab.key }"
            @click="activeTab = tab.key"
          >
            <component :is="tab.icon" class="nav-icon" />
            <span class="nav-label">{{ tab.label }}</span>
          </button>
        </nav>
      </aside>

      <!-- Content -->
      <div class="settings-content">
        <!-- 基本设置 -->
        <div v-if="activeTab === 'basic'" class="setting-section">
          <h3 class="section-title">基本设置</h3>

          <div class="setting-group">
            <h4 class="group-title">站点信息</h4>
            <div class="form-item">
              <label class="form-label">站点名称</label>
              <input type="text" class="form-input" value="AI Market">
            </div>
            <div class="form-item">
              <label class="form-label">站点描述</label>
              <textarea class="form-textarea" rows="3">探索无界智能未来</textarea>
            </div>
            <div class="form-item">
              <label class="form-label">站点Logo</label>
              <div class="logo-upload">
                <div class="logo-preview">A</div>
                <button class="upload-btn">上传Logo</button>
              </div>
            </div>
          </div>

          <div class="setting-group">
            <h4 class="group-title">联系方式</h4>
            <div class="form-item">
              <label class="form-label">客服邮箱</label>
              <input type="email" class="form-input" value="support@aimarket.com">
            </div>
            <div class="form-item">
              <label class="form-label">客服电话</label>
              <input type="tel" class="form-input" value="400-123-4567">
            </div>
          </div>

          <div class="setting-actions">
            <button class="save-btn">保存更改</button>
          </div>
        </div>

        <!-- 支付设置 -->
        <div v-if="activeTab === 'payment'" class="setting-section">
          <h3 class="section-title">支付设置</h3>

          <div class="setting-group">
            <h4 class="group-title">支付方式</h4>
            <div class="payment-methods">
              <label class="payment-item">
                <input type="checkbox" checked class="payment-checkbox">
                <span class="payment-info">
                  <span class="payment-name">微信支付</span>
                  <span class="payment-status">已启用</span>
                </span>
                <button class="config-btn">配置</button>
              </label>
              <label class="payment-item">
                <input type="checkbox" checked class="payment-checkbox">
                <span class="payment-info">
                  <span class="payment-name">支付宝</span>
                  <span class="payment-status">已启用</span>
                </span>
                <button class="config-btn">配置</button>
              </label>
              <label class="payment-item">
                <input type="checkbox" class="payment-checkbox">
                <span class="payment-info">
                  <span class="payment-name">Stripe</span>
                  <span class="payment-status">未启用</span>
                </span>
                <button class="config-btn">配置</button>
              </label>
            </div>
          </div>

          <div class="setting-actions">
            <button class="save-btn">保存更改</button>
          </div>
        </div>

        <!-- 安全设置 -->
        <div v-if="activeTab === 'security'" class="setting-section">
          <h3 class="section-title">安全设置</h3>

          <div class="setting-group">
            <h4 class="group-title">管理员密码</h4>
            <div class="form-item">
              <label class="form-label">当前密码</label>
              <input type="password" class="form-input" placeholder="请输入当前密码">
            </div>
            <div class="form-item">
              <label class="form-label">新密码</label>
              <input type="password" class="form-input" placeholder="请输入新密码">
            </div>
            <div class="form-item">
              <label class="form-label">确认新密码</label>
              <input type="password" class="form-input" placeholder="请再次输入新密码">
            </div>
          </div>

          <div class="setting-group">
            <h4 class="group-title">两步验证</h4>
            <div class="toggle-item">
              <div class="toggle-info">
                <span class="toggle-label">启用管理员两步验证</span>
                <span class="toggle-desc">登录时需要额外的验证码</span>
              </div>
              <label class="toggle-switch">
                <input type="checkbox">
                <span class="toggle-slider"></span>
              </label>
            </div>
          </div>

          <div class="setting-actions">
            <button class="save-btn">保存更改</button>
          </div>
        </div>

        <!-- API密钥管理 -->
        <div v-if="activeTab === 'apikey'" class="setting-section">
          <div class="section-header">
            <h3 class="section-title">API密钥管理</h3>
            <button class="create-btn" @click="openCreateDialog">
              <span>+</span> 创建密钥
            </button>
          </div>

          <div v-if="loading" class="loading-state">
            <div class="spinner"></div>
            <span>加载中...</span>
          </div>

          <div v-else-if="apiKeys.length === 0" class="empty-state">
            <div class="empty-icon">🔑</div>
            <p class="empty-text">暂无API密钥</p>
            <button class="empty-action-btn" @click="openCreateDialog">创建第一个密钥</button>
          </div>

          <div v-else class="apikey-list">
            <div v-for="key in apiKeys" :key="key.id" class="apikey-item">
              <div class="apikey-info">
                <div class="apikey-name-row">
                  <span class="apikey-name">{{ key.name }}</span>
                  <span class="apikey-status" :class="{ active: key.status === 1 }">
                    {{ key.statusDesc }}
                  </span>
                </div>
                <div class="apikey-key">{{ maskKey(key.keySuffix) }}</div>
                <div class="apikey-meta">
                  <span class="meta-item">
                    <span class="meta-label">权限:</span> {{ key.scopes }}
                  </span>
                  <span class="meta-item">
                    <span class="meta-label">使用次数:</span> {{ key.usageCount }}
                  </span>
                  <span v-if="key.lastUsedAt" class="meta-item">
                    <span class="meta-label">最后使用:</span> {{ key.lastUsedAt }}
                  </span>
                  <span v-if="key.expiresAt" class="meta-item">
                    <span class="meta-label">过期时间:</span> {{ key.expiresAt }}
                  </span>
                  <span v-else class="meta-item">
                    <span class="meta-label">过期时间:</span> 永不过期
                  </span>
                </div>
              </div>
              <div class="apikey-actions">
                <button
                  class="action-btn"
                  :class="{ disabled: key.status === 0 }"
                  @click="toggleApiKeyStatus(key.id, key.status)"
                >
                  {{ key.status === 1 ? '禁用' : '启用' }}
                </button>
                <button class="action-btn danger" @click="deleteApiKey(key.id)">删除</button>
              </div>
            </div>
          </div>

          <!-- 创建密钥弹窗 -->
          <div v-if="showCreateDialog" class="dialog-overlay" @click="closeCreateDialog">
            <div class="dialog-content" @click.stop>
              <div class="dialog-header">
                <h4 class="dialog-title">创建API密钥</h4>
                <button class="dialog-close" @click="closeCreateDialog">×</button>
              </div>

              <div v-if="!showKeySuccess" class="dialog-body">
                <div class="form-item">
                  <label class="form-label">密钥名称</label>
                  <input v-model="apiKeyForm.name" type="text" class="form-input" placeholder="例如: 生产环境密钥">
                </div>
                <div class="form-item">
                  <label class="form-label">权限范围</label>
                  <select v-model="apiKeyForm.scopes" class="form-input">
                    <option value="all">全部权限</option>
                    <option value="read">只读</option>
                    <option value="write">读写</option>
                  </select>
                </div>
                <div class="form-item">
                  <label class="form-label">过期天数</label>
                  <input v-model.number="apiKeyForm.expireDays" type="number" class="form-input" placeholder="留空表示永不过期" min="1">
                </div>
              </div>

              <div v-else class="dialog-body success-body">
                <div class="success-icon">✓</div>
                <p class="success-text">API密钥创建成功！</p>
                <div class="key-display">
                  <div class="key-label">请妥善保存您的密钥，关闭后将无法再次查看完整密钥：</div>
                  <div class="key-value">
                    <code>{{ createdKey?.accessKey }}</code>
                    <button class="copy-btn" @click="copyApiKey(createdKey!.accessKey!)">复制</button>
                  </div>
                </div>
              </div>

              <div class="dialog-footer">
                <button v-if="!showKeySuccess" class="dialog-btn secondary" @click="closeCreateDialog">取消</button>
                <button v-if="!showKeySuccess" class="dialog-btn primary" :disabled="creating" @click="createApiKey">
                  {{ creating ? '创建中...' : '创建' }}
                </button>
                <button v-else class="dialog-btn primary" @click="closeCreateDialog">完成</button>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, h, onMounted } from 'vue'
import { adminApiKeyApi, type ApiKeyData } from '@/shared/api'
import { useToast } from '@/shared/composables/useToast'
import { useConfirm } from '@/shared/composables/useConfirm'

const toast = useToast()
const { confirm } = useConfirm()
const activeTab = ref('basic')

// API Key Management
const apiKeys = ref<ApiKeyData[]>([])
const showCreateDialog = ref(false)
const creating = ref(false)
const loading = ref(false)

const apiKeyForm = ref({
  name: '',
  scopes: 'all',
  expireDays: null as number | null
})

const createdKey = ref<ApiKeyData | null>(null)
const showKeySuccess = ref(false)

// Icon components using h function
const SettingsIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('circle', { cx: 12, cy: 12, r: 3 }),
  h('path', { d: 'M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 010 2.83 2 2 0 01-2.83 0l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-2 2 2 2 0 01-2-2v-.09A1.65 1.65 0 009 19.4a1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83 0 2 2 0 010-2.83l.06-.06a1.65 1.65 0 00.33-1.82 1.65 1.65 0 00-1.51-1H3a2 2 0 01-2-2 2 2 0 012-2h.09A1.65 1.65 0 004.6 9a1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 010-2.83 2 2 0 012.83 0l.06.06a1.65 1.65 0 001.82.33H9a1.65 1.65 0 001-1.51V3a2 2 0 012-2 2 2 0 012 2v.09a1.65 1.65 0 001 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 0 2 2 0 010 2.83l-.06.06a1.65 1.65 0 00-.33 1.82V9a1.65 1.65 0 001.51 1H21a2 2 0 012 2 2 2 0 01-2 2h-.09a1.65 1.65 0 00-1.51 1z' })
])

const PaymentIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('rect', { x: 1, y: 4, width: 22, height: 16, rx: 2, ry: 2 }),
  h('line', { x1: 1, y1: 10, x2: 23, y2: 10 })
])

const SecurityIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('rect', { x: 3, y: 11, width: 18, height: 11, rx: 2, ry: 2 }),
  h('path', { d: 'M7 11V7a5 5 0 0110 0v4' })
])

const KeyIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', strokeWidth: 2 }, [
  h('path', { d: 'M21 2l-2 2m-7.61 7.61a5.5 5.5 0 11-7.778 7.778 5.5 5.5 0 017.777-7.777zm0 0L15.5 7.5m0 0l3 3L22 7l-3-3m-3.5 3.5L19 4' })
])

const tabs = [
  {
    key: 'basic',
    label: '基本设置',
    icon: SettingsIcon
  },
  {
    key: 'payment',
    label: '支付设置',
    icon: PaymentIcon
  },
  {
    key: 'security',
    label: '安全设置',
    icon: SecurityIcon
  },
  {
    key: 'apikey',
    label: 'API密钥',
    icon: KeyIcon
  }
]

// API Key Management Functions
const loadApiKeys = async () => {
  loading.value = true
  try {
    const res = await adminApiKeyApi.list() as any
    apiKeys.value = res.data || []
  } catch (error) {
    console.error('Failed to load API keys:', error)
  } finally {
    loading.value = false
  }
}

const openCreateDialog = () => {
  apiKeyForm.value = {
    name: '',
    scopes: 'all',
    expireDays: null
  }
  createdKey.value = null
  showKeySuccess.value = false
  showCreateDialog.value = true
}

const closeCreateDialog = () => {
  showCreateDialog.value = false
  createdKey.value = null
  showKeySuccess.value = false
}

const createApiKey = async () => {
  if (!apiKeyForm.value.name.trim()) {
    toast.warning('请输入密钥名称')
    return
  }

  creating.value = true
  try {
    const res = await adminApiKeyApi.create({
      name: apiKeyForm.value.name,
      scopes: apiKeyForm.value.scopes,
      expireDays: apiKeyForm.value.expireDays || undefined
    }) as any
    createdKey.value = res.data
    showKeySuccess.value = true
    await loadApiKeys()
  } catch (error) {
    console.error('Failed to create API key:', error)
    toast.error('创建API密钥失败')
  } finally {
    creating.value = false
  }
}

const deleteApiKey = async (keyId: number) => {
  if (!await confirm({ message: '确定要删除此API密钥吗？删除后无法恢复。', type: 'danger' })) {
    return
  }

  try {
    await adminApiKeyApi.delete(keyId)
    await loadApiKeys()
  } catch (error) {
    console.error('Failed to delete API key:', error)
    toast.error('删除API密钥失败')
  }
}

const toggleApiKeyStatus = async (keyId: number, currentStatus: number) => {
  try {
    if (currentStatus === 1) {
      await adminApiKeyApi.disable(keyId)
    } else {
      await adminApiKeyApi.enable(keyId)
    }
    await loadApiKeys()
  } catch (error) {
    console.error('Failed to toggle API key status:', error)
    toast.error('更改API密钥状态失败')
  }
}

const copyApiKey = (accessKey: string) => {
  navigator.clipboard.writeText(accessKey).then(() => {
    toast.success('API密钥已复制到剪贴板')
  }).catch(() => {
    toast.error('复制失败，请手动复制')
  })
}

const maskKey = (keySuffix: string) => {
  return `sk-********************${keySuffix}`
}

// Load API keys when component mounts
onMounted(() => {
  loadApiKeys()
})
</script>

<style scoped>
.settings {
  display: flex;
  flex-direction: column;
}

.settings-layout {
  display: flex;
  gap: 24px;
}

/* Sidebar */
.settings-sidebar {
  width: 200px;
  flex-shrink: 0;
}

.settings-nav {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid transparent;
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.6);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.nav-item:hover {
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.8);
}

.nav-item.active {
  background: linear-gradient(135deg, rgba(245, 158, 11, 0.15), rgba(239, 68, 68, 0.15));
  border-color: rgba(245, 158, 11, 0.3);
  color: #F59E0B;
}

.nav-icon {
  flex-shrink: 0;
}

.nav-label {
  flex: 1;
  text-align: left;
}

/* Content */
.settings-content {
  flex: 1;
}

.setting-section {
  padding: 24px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.setting-group {
  margin-bottom: 32px;
}

.group-title {
  font-size: 14px;
  font-weight: 600;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 16px;
}

.form-item {
  margin-bottom: 20px;
}

.form-label {
  display: block;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 8px;
}

.form-input,
.form-textarea {
  width: 100%;
  max-width: 400px;
  padding: 10px 14px;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
  font-family: inherit;
}

.form-input:focus,
.form-textarea:focus {
  outline: none;
  border-color: rgba(245, 158, 11, 0.5);
}

.form-textarea {
  resize: vertical;
}

.logo-upload {
  display: flex;
  align-items: center;
  gap: 16px;
}

.logo-preview {
  width: 60px;
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border-radius: 12px;
  font-size: 20px;
  font-weight: 700;
  color: #fff;
}

.upload-btn {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.upload-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

/* Payment Methods */
.payment-methods {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.payment-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: rgba(0, 0, 0, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  cursor: pointer;
}

.payment-checkbox {
  width: 18px;
  height: 18px;
  accent-color: #F59E0B;
  cursor: pointer;
}

.payment-info {
  flex: 1;
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.payment-name {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.payment-status {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.config-btn {
  padding: 6px 14px;
  background: rgba(245, 158, 11, 0.15);
  border: 1px solid rgba(245, 158, 11, 0.3);
  border-radius: 6px;
  color: #F59E0B;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
}

.config-btn:hover {
  background: rgba(245, 158, 11, 0.25);
}

/* Toggle */
.toggle-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px;
  background: rgba(0, 0, 0, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
}

.toggle-info {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.toggle-label {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
}

.toggle-desc {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.toggle-switch {
  position: relative;
  width: 48px;
  height: 26px;
}

.toggle-switch input {
  opacity: 0;
  width: 0;
  height: 0;
}

.toggle-slider {
  position: absolute;
  inset: 0;
  background: rgba(255, 255, 255, 0.1);
  border-radius: 26px;
  cursor: pointer;
  transition: all 0.3s;
}

.toggle-slider::before {
  content: '';
  position: absolute;
  width: 20px;
  height: 20px;
  left: 3px;
  top: 3px;
  background: #fff;
  border-radius: 50%;
  transition: all 0.3s;
}

.toggle-switch input:checked + .toggle-slider {
  background: #F59E0B;
}

.toggle-switch input:checked + .toggle-slider::before {
  transform: translateX(22px);
}

/* Actions */
.setting-actions {
  display: flex;
  gap: 12px;
  padding-top: 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

.save-btn {
  padding: 10px 24px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.save-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 20px rgba(245, 158, 11, 0.3);
}

/* API Key Management */
.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.section-header .section-title {
  margin-bottom: 0;
  padding-bottom: 0;
  border-bottom: none;
}

.create-btn {
  display: flex;
  align-items: center;
  gap: 6px;
  padding: 8px 16px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border: none;
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.create-btn span {
  font-size: 16px;
}

.create-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
  color: rgba(255, 255, 255, 0.5);
  gap: 16px;
}

.spinner {
  width: 32px;
  height: 32px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #F59E0B;
  border-radius: 50%;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 60px 20px;
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 16px;
  opacity: 0.5;
}

.empty-text {
  font-size: 14px;
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 20px;
}

.empty-action-btn {
  padding: 10px 20px;
  background: rgba(245, 158, 11, 0.15);
  border: 1px solid rgba(245, 158, 11, 0.3);
  border-radius: 8px;
  color: #F59E0B;
  font-size: 13px;
  cursor: pointer;
  transition: all 0.2s;
}

.empty-action-btn:hover {
  background: rgba(245, 158, 11, 0.25);
}

.apikey-list {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.apikey-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px;
  background: rgba(0, 0, 0, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  gap: 16px;
}

.apikey-info {
  flex: 1;
  min-width: 0;
}

.apikey-name-row {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
}

.apikey-name {
  font-size: 14px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.9);
}

.apikey-status {
  padding: 2px 8px;
  border-radius: 4px;
  font-size: 11px;
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.5);
}

.apikey-status.active {
  background: rgba(34, 197, 94, 0.15);
  color: #22c55e;
}

.apikey-key {
  font-family: 'Monaco', 'Menlo', monospace;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 8px;
}

.apikey-meta {
  display: flex;
  flex-wrap: wrap;
  gap: 12px;
}

.meta-item {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.meta-label {
  color: rgba(255, 255, 255, 0.4);
}

.apikey-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  flex-shrink: 0;
}

.action-btn {
  padding: 6px 12px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 6px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
}

.action-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.action-btn.disabled {
  background: rgba(239, 68, 68, 0.1);
  border-color: rgba(239, 68, 68, 0.2);
  color: #ef4444;
}

.action-btn.danger {
  color: #ef4444;
}

.action-btn.danger:hover {
  background: rgba(239, 68, 68, 0.15);
}

/* Dialog */
.dialog-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  backdrop-filter: blur(4px);
}

.dialog-content {
  width: 90%;
  max-width: 480px;
  background: rgba(26, 26, 46, 0.95);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.dialog-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.dialog-close {
  width: 28px;
  height: 28px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 6px;
  color: rgba(255, 255, 255, 0.5);
  font-size: 18px;
  cursor: pointer;
  transition: all 0.2s;
}

.dialog-close:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.dialog-body {
  padding: 24px;
}

.dialog-body.success-body {
  display: flex;
  flex-direction: column;
  align-items: center;
  text-align: center;
}

.success-icon {
  width: 48px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(34, 197, 94, 0.15);
  border-radius: 50%;
  color: #22c55e;
  font-size: 24px;
  margin-bottom: 16px;
}

.success-text {
  font-size: 15px;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 20px;
}

.key-display {
  width: 100%;
  text-align: left;
}

.key-label {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  margin-bottom: 12px;
}

.key-value {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 12px;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
}

.key-value code {
  flex: 1;
  font-family: 'Monaco', 'Menlo', monospace;
  font-size: 12px;
  color: #F59E0B;
  word-break: break-all;
}

.copy-btn {
  padding: 6px 12px;
  background: rgba(245, 158, 11, 0.15);
  border: 1px solid rgba(245, 158, 11, 0.3);
  border-radius: 6px;
  color: #F59E0B;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
  flex-shrink: 0;
}

.copy-btn:hover {
  background: rgba(245, 158, 11, 0.25);
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding: 16px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

.dialog-btn {
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.dialog-btn.secondary {
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.7);
}

.dialog-btn.secondary:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.dialog-btn.primary {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border: none;
  color: #fff;
}

.dialog-btn.primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
}

.dialog-btn.primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}
</style>
