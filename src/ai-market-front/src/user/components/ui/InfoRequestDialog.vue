<template>
  <teleport to="body">
    <div v-if="visible" class="info-request-overlay" @click.self="handleCancel">
      <div class="info-request-dialog">
        <!-- 头部 -->
        <div class="dialog-header">
          <div class="header-icon">
            <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <circle cx="12" cy="12" r="10"/>
              <line x1="12" y1="16" x2="12" y2="12"/>
              <line x1="12" y1="8" x2="12.01" y2="8"/>
            </svg>
          </div>
          <div class="header-text">
            <h3 class="header-title">需要补充信息</h3>
            <p class="header-desc">为了更好地为您服务，请提供以下信息</p>
          </div>
        </div>

        <!-- 已提取的信息 -->
        <div v-if="extractedInfo && Object.keys(extractedInfo).length > 0" class="extracted-info">
          <div class="info-label">已获取的信息</div>
          <div class="info-tags">
            <span v-for="(value, key) in extractedInfo" :key="key" class="info-tag">
              {{ getFieldDisplayName(key) }}: {{ value }}
            </span>
          </div>
        </div>

        <!-- 提示消息 -->
        <div v-if="promptMessage" class="prompt-message">
          {{ promptMessage }}
        </div>

        <!-- 表单 -->
        <div class="form-fields">
          <div v-for="field in missingFields" :key="field" class="form-field">
            <label class="field-label">{{ getFieldDisplayName(field) }}</label>
            <input
              v-model="formData[field]"
              type="text"
              class="field-input"
              :placeholder="getFieldPlaceholder(field)"
              @keypress.enter="handleSubmit"
            />
          </div>
        </div>

        <!-- 操作按钮 -->
        <div class="dialog-actions">
          <button class="action-btn secondary" @click="handleCancel">
            取消
          </button>
          <button class="action-btn primary" @click="handleSubmit" :disabled="!isFormValid">
            <span v-if="isSubmitting">提交中...</span>
            <span v-else>提交</span>
          </button>
        </div>
      </div>
    </div>
  </teleport>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue'

const props = defineProps<{
  missingFields: string[]
  promptMessage?: string
  extractedInfo?: Record<string, any>
}>()

const emit = defineEmits<{
  submit: [info: Record<string, any>]
  cancel: []
}>()

const visible = ref(true)
const formData = ref<Record<string, string>>({})
const isSubmitting = ref(false)

// 字段显示名称映射
const fieldDisplayNames: Record<string, string> = {
  product_name: '产品名称',
  company_name: '公司名称',
  industry: '所属行业',
  target_audience: '目标受众',
  budget: '营销预算',
  timeline: '营销时间',
  marketing_goal: '营销目标'
}

// 字段占位符
const fieldPlaceholders: Record<string, string> = {
  product_name: '如：AI聊天机器人',
  company_name: '如：某某科技有限公司',
  industry: '如：互联网、电商、教育',
  target_audience: '如：年轻白领、宝妈群体',
  budget: '如：10万',
  timeline: '如：1个月、3个月',
  marketing_goal: '如：品牌推广、用户增长'
}

const getFieldDisplayName = (field: string) => {
  return fieldDisplayNames[field] || field
}

const getFieldPlaceholder = (field: string) => {
  return fieldPlaceholders[field] || `请输入${fieldDisplayNames[field] || field}`
}

const isFormValid = computed(() => {
  return props.missingFields.every(field => {
    const value = formData.value[field]
    return value && value.trim().length > 0
  })
})

const handleSubmit = () => {
  if (!isFormValid.value) return

  isSubmitting.value = true

  // 延迟模拟提交
  setTimeout(() => {
    emit('submit', {
      ...formData.value,
      ...props.extractedInfo
    })
    isSubmitting.value = false
    visible.value = false
  }, 300)
}

const handleCancel = () => {
  visible.value = false
  emit('cancel')
}

// 监听props变化，重置表单
watch(() => props.missingFields, (fields) => {
  formData.value = {}
  fields.forEach(field => {
    // 如果已提取的信息中有该字段，自动填充
    if (props.extractedInfo && props.extractedInfo[field]) {
      formData.value[field] = props.extractedInfo[field]
    }
  })
}, { immediate: true })

// 监听visible变化，重置状态
watch(visible, (val) => {
  if (!val) {
    // 动画结束后清空
    setTimeout(() => {
      formData.value = {}
    }, 300)
  }
})
</script>

<style scoped>
.info-request-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.7);
  backdrop-filter: blur(8px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.info-request-dialog {
  width: 100%;
  max-width: 480px;
  background: #1a1a1a;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 16px;
  padding: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
  animation: slideUp 0.3s ease;
}

@keyframes slideUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* 头部 */
.dialog-header {
  display: flex;
  align-items: flex-start;
  gap: 12px;
  margin-bottom: 20px;
}

.header-icon {
  width: 36px;
  height: 36px;
  background: rgba(59, 130, 246, 0.1);
  border: 1px solid rgba(59, 130, 246, 0.3);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #3B82F6;
  flex-shrink: 0;
}

.header-text {
  flex: 1;
}

.header-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 4px 0;
}

.header-desc {
  font-size: 12px;
  color: #999;
  margin: 0;
}

/* 已提取信息 */
.extracted-info {
  background: rgba(34, 197, 94, 0.05);
  border: 1px solid rgba(34, 197, 94, 0.2);
  border-radius: 10px;
  padding: 12px 16px;
  margin-bottom: 16px;
}

.info-label {
  font-size: 11px;
  color: #22c55e;
  margin-bottom: 8px;
}

.info-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 6px;
}

.info-tag {
  padding: 4px 10px;
  background: rgba(34, 197, 94, 0.1);
  border-radius: 6px;
  font-size: 11px;
  color: #22c55e;
}

/* 提示消息 */
.prompt-message {
  background: rgba(59, 130, 246, 0.05);
  border-left: 3px solid #3B82F6;
  padding: 12px 16px;
  border-radius: 8px;
  font-size: 13px;
  color: #ccc;
  margin-bottom: 20px;
  line-height: 1.6;
}

/* 表单 */
.form-fields {
  display: flex;
  flex-direction: column;
  gap: 16px;
  margin-bottom: 24px;
}

.form-field {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.field-label {
  font-size: 12px;
  font-weight: 500;
  color: #999;
}

.field-input {
  padding: 12px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  transition: all 0.2s;
}

.field-input:focus {
  outline: none;
  border-color: #3B82F6;
  background: rgba(255, 255, 255, 0.05);
}

.field-input::placeholder {
  color: #666;
}

/* 操作按钮 */
.dialog-actions {
  display: flex;
  gap: 12px;
  justify-content: flex-end;
}

.action-btn {
  padding: 10px 24px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.action-btn.secondary {
  background: rgba(255, 255, 255, 0.05);
  color: #999;
}

.action-btn.secondary:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.action-btn.primary {
  background: linear-gradient(135deg, #3B82F6 0%, #2563EB 100%);
  color: #fff;
}

.action-btn.primary:hover:not(:disabled) {
  background: linear-gradient(135deg, #2563EB 0%, #1d4ed8 100%);
  transform: translateY(-1px);
}

.action-btn.primary:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}
</style>
