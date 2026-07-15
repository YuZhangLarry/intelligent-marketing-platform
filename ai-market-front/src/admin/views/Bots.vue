<template>
  <div class="admin-page">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="page-search">
        <svg width="18" height="18" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <circle cx="11" cy="11" r="8"/>
          <path d="m21 21-4.35-4.35"/>
        </svg>
        <input
          v-model="searchKeyword"
          type="text"
          placeholder="搜索机器人..."
          @input="handleSearch"
        >
      </div>
      <button class="add-btn" @click="showCreateDialog = true">
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <line x1="12" y1="5" x2="12" y2="19"/>
          <line x1="5" y1="12" x2="19" y2="12"/>
        </svg>
        添加机器人
      </button>
    </div>

    <!-- 表格 -->
    <div class="table-card">
      <table class="data-table">
        <thead>
          <tr>
            <th>ID</th>
            <th>名称</th>
            <th>Bot ID</th>
            <th>功能类型</th>
            <th>模式</th>
            <th>状态</th>
            <th>排序</th>
            <th>操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="bots.length === 0">
            <td colspan="9" class="empty-state">
              <div class="empty-content">
                <svg width="48" height="48" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1.5">
                  <path d="M12 8v4m0 4h.01M21 12a9 9 0 11-18 0 9 9 0 0118 0z"/>
                </svg>
                <p>暂无机器人数据</p>
              </div>
            </td>
          </tr>
          <tr v-for="bot in bots" :key="bot.id">
            <td>{{ bot.id }}</td>
            <td>
              <div class="bot-name">
                <div v-if="bot.iconBg" class="bot-icon" :style="{ background: bot.iconBg }">
                  {{ bot.name.charAt(0) }}
                </div>
                {{ bot.name }}
              </div>
            </td>
            <td class="bot-id">{{ bot.botId }}</td>
            <td>
              <span class="type-badge">{{ functionTypeMap[bot.functionType] || bot.functionType }}</span>
            </td>
            <td>
              <span class="mode-badge">{{ modeTypeMap[bot.modeType] || bot.modeType }}</span>
            </td>
            <td>
              <span class="status-badge" :class="bot.status === 1 ? 'success' : 'danger'">
                {{ bot.status === 1 ? '启用' : '禁用' }}
              </span>
            </td>
            <td>{{ bot.sortOrder }}</td>
            <td>
              <div class="action-buttons">
                <button class="action-btn edit" @click="handleEdit(bot)" title="编辑">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M11 4H4a2 2 0 0 0-2 2v14a2 2 0 0 0 2 2h14a2 2 0 0 0 2-2v-7"/>
                    <path d="M18.5 2.5a2.121 2.121 0 0 1 3 3L12 15l-4 1 1-4 9.5-9.5z"/>
                  </svg>
                </button>
                <button class="action-btn toggle" @click="handleToggleStatus(bot)" title="切换状态">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <path d="M18.36 6.64a9 9 0 1 1-12.73 0"/>
                    <line x1="12" y1="2" x2="12" y2="12"/>
                  </svg>
                </button>
                <button class="action-btn delete" @click="handleDelete(bot)" title="删除">
                  <svg width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                    <polyline points="3 6 5 6 21 6"/>
                    <path d="M19 6v14a2 2 0 0 1-2 2H7a2 2 0 0 1-2-2V6m3 0V4a2 2 0 0 1 2-2h4a2 2 0 0 1 2 2v2"/>
                  </svg>
                </button>
              </div>
            </td>
          </tr>
        </tbody>
      </table>
    </div>

    <!-- 分页 -->
    <div class="pagination" v-if="totalPages > 1">
      <button class="page-btn" :disabled="currentPage === 1" @click="handlePageChange(currentPage - 1)">
        上一页
      </button>
      <span class="page-info">第 {{ currentPage }} 页，共 {{ totalPages }} 页 ({{ total }} 条)</span>
      <button class="page-btn" :disabled="currentPage === totalPages" @click="handlePageChange(currentPage + 1)">
        下一页
      </button>
    </div>

    <!-- 创建/编辑对话框 -->
    <div v-if="showCreateDialog || showEditDialog" class="dialog-overlay" @click.self="closeDialog">
      <div class="dialog-card">
        <div class="dialog-header">
          <h3>{{ isEditMode ? '编辑机器人' : '添加机器人' }}</h3>
          <button class="close-btn" @click="closeDialog">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <line x1="18" y1="6" x2="6" y2="18"/>
              <line x1="6" y1="6" x2="18" y2="18"/>
            </svg>
          </button>
        </div>
        <div class="dialog-body">
          <div class="form-group">
            <label>机器人名称 *</label>
            <input v-model="formData.name" type="text" placeholder="请输入机器人名称">
          </div>
          <div class="form-group">
            <label>Bot ID</label>
            <input v-model="formData.botId" type="text" placeholder="留空自动生成" :disabled="isEditMode">
          </div>
          <div class="form-group">
            <label>描述</label>
            <textarea v-model="formData.description" placeholder="请输入机器人描述" rows="3"></textarea>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>功能类型 *</label>
              <select v-model="formData.functionType">
                <option value="STRATEGY_ANALYSIS">营销策略分析</option>
                <option value="CONSULTANT">营销咨询顾问</option>
                <option value="MARKETING_ASSISTANT">智能营销助手</option>
                <option value="MATERIAL_OPTIMIZE">素材优化</option>
              </select>
            </div>
            <div class="form-group">
              <label>模式</label>
              <select v-model="formData.modeType">
                <option value="DIALOGUE">对话模式</option>
                <option value="AGENT">代理模式</option>
              </select>
            </div>
          </div>
          <div class="form-group">
            <label>系统提示词</label>
            <textarea v-model="formData.systemPrompt" placeholder="请输入系统提示词" rows="4"></textarea>
          </div>
          <div class="form-row">
            <div class="form-group">
              <label>图标背景色</label>
              <input v-model="formData.iconBg" type="text" placeholder="#8B5CF6">
            </div>
            <div class="form-group">
              <label>排序</label>
              <input v-model.number="formData.sortOrder" type="number" placeholder="0">
            </div>
          </div>
          <div class="form-group">
            <label>状态</label>
            <div class="radio-group">
              <label class="radio-label">
                <input v-model="formData.status" :value="1" type="radio">
                <span>启用</span>
              </label>
              <label class="radio-label">
                <input v-model="formData.status" :value="0" type="radio">
                <span>禁用</span>
              </label>
            </div>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="btn cancel" @click="closeDialog">取消</button>
          <button class="btn confirm" @click="handleSubmit" :disabled="submitting">
            {{ submitting ? '提交中...' : '确定' }}
          </button>
        </div>
      </div>
    </div>

    <!-- 删除确认对话框 -->
    <div v-if="showDeleteDialog" class="dialog-overlay" @click.self="showDeleteDialog = false">
      <div class="dialog-card dialog-sm">
        <div class="dialog-header">
          <h3>确认删除</h3>
        </div>
        <div class="dialog-body">
          <p>确定要删除机器人 <strong>{{ deleteTarget?.name }}</strong> 吗？此操作不可恢复。</p>
        </div>
        <div class="dialog-footer">
          <button class="btn cancel" @click="showDeleteDialog = false">取消</button>
          <button class="btn delete" @click="confirmDelete" :disabled="submitting">
            {{ submitting ? '删除中...' : '确认删除' }}
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { adminBotApi } from '@/shared/api'
import type { AdminBotData } from '@/shared/api'
import { useToast } from '@/shared/composables/useToast'

// 类型别名
type ChatBot = AdminBotData

// 状态
const bots = ref<ChatBot[]>([])
const loading = ref(false)
const submitting = ref(false)
const searchKeyword = ref('')
const currentPage = ref(1)
const pageSize = ref(10)
const total = ref(0)

const toast = useToast()

// 对话框状态
const showCreateDialog = ref(false)
const showEditDialog = ref(false)
const showDeleteDialog = ref(false)
const editTarget = ref<ChatBot | null>(null)
const deleteTarget = ref<ChatBot | null>(null)

// 表单数据
const formData = reactive({
  name: '',
  botId: '',
  description: '',
  iconBg: '',
  systemPrompt: '',
  functionType: 'STRATEGY_ANALYSIS',
  modeType: 'DIALOGUE',
  status: 1,
  sortOrder: 0
})

// 类型映射
const functionTypeMap: Record<string, string> = {
  STRATEGY_ANALYSIS: '策略分析',
  CONSULTANT: '咨询顾问',
  MARKETING_ASSISTANT: '营销助手',
  MATERIAL_OPTIMIZE: '素材优化'
}

const modeTypeMap: Record<string, string> = {
  DIALOGUE: '对话',
  AGENT: '代理'
}

const isEditMode = computed(() => showEditDialog.value && editTarget.value !== null)

const totalPages = computed(() => Math.ceil(total.value / pageSize.value))

// 加载bot列表（真实API）
const loadBots = async () => {
  loading.value = true
  try {
    const res = await adminBotApi.getPage({
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value || undefined
    })
    const data = res.data
    if (data) {
      bots.value = data.records || []
      total.value = data.total || 0
    }
  } catch (error) {
    console.error('加载机器人列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 搜索
let searchTimer: ReturnType<typeof setTimeout> | null = null
const handleSearch = () => {
  if (searchTimer) clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    loadBots()
  }, 300)
}

// 分页
const handlePageChange = (page: number) => {
  if (page >= 1 && page <= totalPages.value) {
    currentPage.value = page
    loadBots()
  }
}

// 编辑
const handleEdit = (bot: ChatBot) => {
  editTarget.value = bot
  Object.assign(formData, {
    name: bot.name,
    botId: bot.botId || '',
    description: bot.description || '',
    iconBg: '',
    systemPrompt: bot.systemPrompt || '',
    functionType: bot.functionType,
    modeType: bot.modeType,
    status: bot.status,
    sortOrder: bot.sortOrder ?? 0
  })
  showEditDialog.value = true
}

// 切换状态（真实API）
const handleToggleStatus = async (bot: ChatBot) => {
  if (!bot.id) return
  try {
    await adminBotApi.toggleStatus(bot.id)
    await loadBots()
  } catch (error) {
    console.error('切换状态失败:', error)
  }
}

// 删除
const handleDelete = (bot: ChatBot) => {
  deleteTarget.value = bot
  showDeleteDialog.value = true
}

const confirmDelete = async () => {
  if (!deleteTarget.value?.id) return

  submitting.value = true
  try {
    await adminBotApi.delete(deleteTarget.value.id)
    showDeleteDialog.value = false
    deleteTarget.value = null
    await loadBots()
  } catch (error) {
    console.error('删除失败:', error)
  } finally {
    submitting.value = false
  }
}

// 关闭对话框
const closeDialog = () => {
  showCreateDialog.value = false
  showEditDialog.value = false
  editTarget.value = null
  resetForm()
}

// 重置表单
const resetForm = () => {
  Object.assign(formData, {
    name: '',
    botId: '',
    description: '',
    iconBg: '',
    systemPrompt: '',
    functionType: 'STRATEGY_ANALYSIS',
    modeType: 'DIALOGUE',
    status: 1,
    sortOrder: 0
  })
}

// 提交表单（真实API）
const handleSubmit = async () => {
  if (!formData.name.trim()) {
    toast.warning('请输入机器人名称')
    return
  }

  submitting.value = true
  try {
    if (isEditMode.value && editTarget.value?.id) {
      await adminBotApi.update(editTarget.value.id, {
        name: formData.name,
        description: formData.description,
        systemPrompt: formData.systemPrompt,
        functionType: formData.functionType,
        modeType: formData.modeType,
        status: formData.status,
        sortOrder: formData.sortOrder
      })
    } else {
      await adminBotApi.create({
        botId: formData.botId || undefined,
        name: formData.name,
        description: formData.description,
        systemPrompt: formData.systemPrompt,
        functionType: formData.functionType,
        modeType: formData.modeType,
        status: formData.status,
        sortOrder: formData.sortOrder
      })
    }

    closeDialog()
    await loadBots()
  } catch (error) {
    console.error('提交失败:', error)
    toast.error('操作失败，请稍后重试')
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  loadBots()
})
</script>

<style scoped>
.admin-page {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.page-search {
  display: flex;
  align-items: center;
  gap: 10px;
  width: 320px;
  padding: 10px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: rgba(255, 255, 255, 0.5);
}

.page-search input {
  flex: 1;
  background: none;
  border: none;
  outline: none;
  color: #fff;
  font-size: 14px;
}

.page-search input::placeholder {
  color: rgba(255, 255, 255, 0.4);
}

.add-btn {
  display: flex;
  align-items: center;
  gap: 8px;
  padding: 10px 20px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.add-btn:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 20px rgba(245, 158, 11, 0.3);
}

.table-card {
  padding: 24px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
}

.data-table {
  width: 100%;
  border-collapse: collapse;
}

.data-table th {
  padding: 12px 16px;
  text-align: left;
  font-size: 12px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.5);
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.data-table td {
  padding: 16px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.8);
  border-bottom: 1px solid rgba(255, 255, 255, 0.03);
}

.data-table tr:last-child td {
  border-bottom: none;
}

.empty-state {
  padding: 40px;
  text-align: center;
}

.empty-content {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  color: rgba(255, 255, 255, 0.3);
}

.bot-name {
  display: flex;
  align-items: center;
  gap: 10px;
}

.bot-icon {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #8B5CF6, #3B82F6);
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;
}

.bot-id {
  font-family: monospace;
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
}

.type-badge {
  display: inline-block;
  padding: 4px 10px;
  background: rgba(139, 92, 246, 0.15);
  color: #8B5CF6;
  border-radius: 12px;
  font-size: 12px;
}

.mode-badge {
  display: inline-block;
  padding: 4px 10px;
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
  border-radius: 12px;
  font-size: 12px;
}

.status-badge {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 12px;
  font-size: 12px;
  font-weight: 500;
}

.status-badge.success {
  background: rgba(16, 185, 129, 0.15);
  color: #10B981;
}

.status-badge.danger {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
}

.action-buttons {
  display: flex;
  gap: 6px;
}

.action-btn {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border: none;
  border-radius: 6px;
  cursor: pointer;
  transition: all 0.2s;
}

.action-btn.edit {
  background: rgba(59, 130, 246, 0.15);
  color: #3B82F6;
}

.action-btn.edit:hover {
  background: rgba(59, 130, 246, 0.25);
}

.action-btn.toggle {
  background: rgba(245, 158, 11, 0.15);
  color: #F59E0B;
}

.action-btn.toggle:hover {
  background: rgba(245, 158, 11, 0.25);
}

.action-btn.delete {
  background: rgba(239, 68, 68, 0.15);
  color: #EF4444;
}

.action-btn.delete:hover {
  background: rgba(239, 68, 68, 0.25);
}

.pagination {
  display: flex;
  justify-content: center;
  align-items: center;
  gap: 16px;
}

.page-btn {
  padding: 8px 16px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.page-btn:hover:not(:disabled) {
  background: rgba(255, 255, 255, 0.1);
}

.page-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.page-info {
  color: rgba(255, 255, 255, 0.5);
  font-size: 14px;
}

/* 对话框样式 */
.dialog-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.7);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.dialog-card {
  background: linear-gradient(135deg, rgba(30, 25, 50, 0.95), rgba(20, 20, 40, 0.95));
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 20px;
  width: 100%;
  max-width: 500px;
  max-height: 90vh;
  overflow: hidden;
  display: flex;
  flex-direction: column;
  backdrop-filter: blur(20px);
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
}

.dialog-card.dialog-sm {
  max-width: 400px;
}

.dialog-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.1);
}

.dialog-header h3 {
  margin: 0;
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.close-btn {
  background: none;
  border: none;
  color: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  padding: 4px;
  display: flex;
}

.close-btn:hover {
  color: rgba(255, 255, 255, 0.8);
}

.dialog-body {
  padding: 24px;
  overflow-y: auto;
}

.form-group {
  margin-bottom: 16px;
}

.form-group label {
  display: block;
  margin-bottom: 8px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
}

.form-group input,
.form-group select,
.form-group textarea {
  width: 100%;
  padding: 10px 14px;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 14px;
}

.form-group input:focus,
.form-group select:focus,
.form-group textarea:focus {
  outline: none;
  border-color: rgba(139, 92, 246, 0.5);
  box-shadow: 0 0 0 3px rgba(139, 92, 246, 0.1);
}

.form-group input:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.form-group textarea {
  resize: vertical;
  min-height: 80px;
}

.form-row {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 16px;
}

.radio-group {
  display: flex;
  gap: 16px;
}

.radio-label {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
}

.radio-label input[type="radio"] {
  accent-color: #8B5CF6;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 12px;
  padding: 16px 24px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.btn {
  padding: 10px 20px;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
}

.btn.cancel {
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.7);
}

.btn.cancel:hover {
  background: rgba(255, 255, 255, 0.1);
}

.btn.confirm {
  background: linear-gradient(135deg, #8B5CF6, #3B82F6);
  color: #fff;
}

.btn.confirm:hover:not(:disabled) {
  box-shadow: 0 4px 20px rgba(139, 92, 246, 0.3);
}

.btn.confirm:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn.delete {
  background: linear-gradient(135deg, #EF4444, #DC2626);
  color: #fff;
}

.btn.delete:hover:not(:disabled) {
  box-shadow: 0 4px 20px rgba(239, 68, 68, 0.3);
}

.dialog-body p {
  color: rgba(255, 255, 255, 0.7);
  font-size: 14px;
  margin: 0;
}

.dialog-body strong {
  color: #fff;
}
</style>
