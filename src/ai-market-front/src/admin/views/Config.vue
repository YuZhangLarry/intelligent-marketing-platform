<template>
  <div class="config-page">
    <div v-if="loading" class="loading-state">
      <div class="spinner"></div>
      <span>加载中...</span>
    </div>

    <div v-else class="config-section">
      <div class="section-header">
        <h3 class="section-title">积分配置</h3>
        <div class="section-actions">
          <button v-if="hasChanges()" class="btn-secondary" @click="resetChanges">
            重置更改
          </button>
          <button class="btn-primary" :disabled="saving" @click="saveChanges">
            {{ saving ? '保存中...' : '保存更改' }}
          </button>
        </div>
      </div>

      <div class="config-list">
        <div
          v-for="config in pointsConfigs"
          :key="config.id"
          class="config-item"
          :class="{ changed: isChanged(config) }"
        >
          <div class="config-info">
            <label class="config-label">{{ config.configName }}</label>
            <p v-if="config.configDesc" class="config-desc">{{ config.configDesc }}</p>
            <div v-if="isChanged(config)" class="changed-hint">
              原值: {{ getOriginalValue(config) }}
            </div>
          </div>
          <div class="config-control">
            <!-- STRING -->
            <input
              v-if="config.configType === 'STRING'"
              v-model="pendingChanges[config.configKey]"
              type="text"
              class="form-input"
              :placeholder="config.configValue"
            />

            <!-- INTEGER -->
            <input
              v-else-if="config.configType === 'INTEGER'"
              v-model.number="pendingChanges[config.configKey]"
              type="number"
              class="form-input"
              :placeholder="config.configValue"
            />

            <!-- DECIMAL -->
            <input
              v-else-if="config.configType === 'DECIMAL'"
              v-model.number="pendingChanges[config.configKey]"
              type="number"
              step="0.01"
              class="form-input"
              :placeholder="config.configValue"
            />

            <!-- BOOLEAN -->
            <label v-else-if="config.configType === 'BOOLEAN'" class="toggle-switch">
              <input
                v-model="pendingChanges[config.configKey]"
                type="checkbox"
                :true-value="'true'"
                :false-value="'false'"
              />
              <span class="toggle-slider"></span>
            </label>

            <!-- JSON -->
            <textarea
              v-else-if="config.configType === 'JSON'"
              v-model="pendingChanges[config.configKey]"
              class="form-textarea"
              rows="3"
              :placeholder="config.configValue"
            />
          </div>
        </div>
      </div>

      <div v-if="!pointsConfigs.length" class="empty-state">
        <div class="empty-icon">⚙️</div>
        <p class="empty-text">暂无积分配置</p>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { adminConfigApi } from '@/shared/api'
import type { SystemConfigData } from '@/shared/api'
import { useToast } from '@/shared/composables/useToast'

const toast = useToast()
const loading = ref(false)
const saving = ref(false)
const configs = ref<SystemConfigData[]>([])
const pendingChanges = reactive<Record<string, string>>({})

// 仅保留 POINTS 分组的配置
const pointsConfigs = computed(() =>
  configs.value
    .filter(c => c.configGroup === 'POINTS')
    .sort((a, b) => a.sortOrder - b.sortOrder)
)

const isChanged = (config: SystemConfigData) => {
  return pendingChanges[config.configKey] !== undefined &&
         pendingChanges[config.configKey] !== config.configValue
}

const getOriginalValue = (config: SystemConfigData) => {
  return config.configValue
}

const hasChanges = () => {
  return Object.keys(pendingChanges).some(key => {
    const config = configs.value.find(c => c.configKey === key)
    return config && pendingChanges[key] !== config.configValue
  })
}

const resetChanges = () => {
  Object.keys(pendingChanges).forEach(key => {
    delete pendingChanges[key]
  })
}

const loadConfigs = async () => {
  loading.value = true
  try {
    const res = await adminConfigApi.getAll()
    configs.value = res.data || []
  } catch (error) {
    console.error('加载配置失败:', error)
  } finally {
    loading.value = false
  }
}

const saveChanges = async () => {
  saving.value = true
  try {
    const changes = Object.keys(pendingChanges)
      .filter(key => {
        const config = configs.value.find(c => c.configKey === key)
        return config && pendingChanges[key] !== config.configValue
      })
      .map(key => ({
        configKey: key,
        configValue: String(pendingChanges[key])
      }))

    if (changes.length === 0) return

    await adminConfigApi.batchUpdate(changes)

    changes.forEach(change => {
      const config = configs.value.find(c => c.configKey === change.configKey)
      if (config) {
        config.configValue = change.configValue
      }
    })

    Object.keys(pendingChanges).forEach(key => {
      delete pendingChanges[key]
    })

    toast.success('保存成功')
  } catch (error) {
    console.error('保存配置失败:', error)
    toast.error('保存失败')
  } finally {
    saving.value = false
  }
}

loadConfigs()
</script>

<style scoped>
.config-page {
  display: flex;
  flex-direction: column;
}

.config-section {
  padding: 24px;
  background: rgba(26, 26, 46, 0.6);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 16px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 24px;
  padding-bottom: 16px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.section-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
}

.section-actions {
  display: flex;
  gap: 12px;
}

.btn-primary,
.btn-secondary {
  padding: 10px 20px;
  border-radius: 8px;
  font-size: 13px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.btn-secondary {
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.7);
}

.btn-secondary:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.btn-primary {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  color: #fff;
}

.btn-primary:hover:not(:disabled) {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

/* Config List */
.config-list {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.config-item {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  padding: 16px;
  background: rgba(0, 0, 0, 0.2);
  border: 1px solid rgba(255, 255, 255, 0.05);
  border-radius: 12px;
  gap: 20px;
  transition: all 0.2s;
}

.config-item.changed {
  border-color: rgba(245, 158, 11, 0.5);
  background: rgba(245, 158, 11, 0.05);
}

.config-info {
  flex: 1;
  min-width: 0;
}

.config-label {
  display: block;
  font-size: 14px;
  font-weight: 500;
  color: rgba(255, 255, 255, 0.9);
  margin-bottom: 6px;
}

.config-desc {
  font-size: 12px;
  color: rgba(255, 255, 255, 0.5);
  margin: 0;
}

.changed-hint {
  margin-top: 8px;
  font-size: 12px;
  color: #F59E0B;
}

.config-control {
  position: relative;
  display: flex;
  align-items: center;
  gap: 12px;
}

.form-input,
.form-textarea {
  width: 200px;
  padding: 8px 12px;
  background: rgba(0, 0, 0, 0.3);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 8px;
  color: #fff;
  font-size: 13px;
  font-family: inherit;
}

.form-input:focus,
.form-textarea:focus {
  outline: none;
  border-color: rgba(245, 158, 11, 0.5);
}

.form-textarea {
  resize: vertical;
  min-height: 60px;
}

/* Toggle */
.toggle-switch {
  position: relative;
  display: inline-block;
  width: 44px;
  height: 24px;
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
  border-radius: 24px;
  cursor: pointer;
  transition: all 0.3s;
}

.toggle-slider::before {
  content: '';
  position: absolute;
  width: 18px;
  height: 18px;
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
  transform: translateX(20px);
}

/* Loading */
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

/* Empty */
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
}
</style>
