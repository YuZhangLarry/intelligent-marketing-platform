<template>
  <div class="config-page">
    <div class="config-layout">
      <!-- Sidebar -->
      <aside class="config-sidebar">
        <nav class="config-nav">
          <button
            v-for="group in configGroups"
            :key="group.key"
            class="nav-item"
            :class="{ active: activeGroup === group.key }"
            @click="activeGroup = group.key"
          >
            <component :is="group.icon" class="nav-icon" />
            <span class="nav-label">{{ group.label }}</span>
            <span v-if="getChangedCount(group.key)" class="change-badge">{{ getChangedCount(group.key) }}</span>
          </button>
        </nav>
      </aside>

      <!-- Content -->
      <div class="config-content">
        <div v-if="loading" class="loading-state">
          <div class="spinner"></div>
          <span>加载中...</span>
        </div>

        <div v-else class="config-section">
          <div class="section-header">
            <h3 class="section-title">{{ getCurrentGroupLabel() }}</h3>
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
              v-for="config in groupedConfigs[activeGroup]"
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
                <!-- STRING类型 -->
                <input
                  v-if="config.configType === 'STRING'"
                  v-model="pendingChanges[config.configKey]"
                  type="text"
                  class="form-input"
                  :placeholder="config.configValue"
                />

                <!-- INTEGER类型 -->
                <input
                  v-else-if="config.configType === 'INTEGER'"
                  v-model.number="pendingChanges[config.configKey]"
                  type="number"
                  class="form-input"
                  :placeholder="config.configValue"
                />

                <!-- DECIMAL类型 -->
                <input
                  v-else-if="config.configType === 'DECIMAL'"
                  v-model.number="pendingChanges[config.configKey]"
                  type="number"
                  step="0.01"
                  class="form-input"
                  :placeholder="config.configValue"
                />

                <!-- BOOLEAN类型 -->
                <label v-else-if="config.configType === 'BOOLEAN'" class="toggle-switch">
                  <input
                    v-model="pendingChanges[config.configKey]"
                    type="checkbox"
                    :true-value="'true'"
                    :false-value="'false'"
                  />
                  <span class="toggle-slider"></span>
                </label>

                <!-- JSON类型 -->
                <textarea
                  v-else-if="config.configType === 'JSON'"
                  v-model="pendingChanges[config.configKey]"
                  class="form-textarea"
                  rows="3"
                  :placeholder="config.configValue"
                />

                <!-- 公开标识 -->
                <span v-if="config.isPublic" class="public-badge" title="前端可获取">公开</span>
              </div>
            </div>
          </div>

          <div v-if="!groupedConfigs[activeGroup]?.length" class="empty-state">
            <div class="empty-icon">⚙️</div>
            <p class="empty-text">该分组暂无配置</p>
          </div>
        </div>
      </div>
    </div>

    <!-- 新建配置弹窗 -->
    <div v-if="showCreateDialog" class="dialog-overlay" @click="showCreateDialog = false">
      <div class="dialog-content" @click.stop>
        <div class="dialog-header">
          <h4 class="dialog-title">新建配置</h4>
          <button class="dialog-close" @click="showCreateDialog = false">×</button>
        </div>
        <div class="dialog-body">
          <div class="form-item">
            <label class="form-label">配置键</label>
            <input v-model="newConfig.configKey" type="text" class="form-input" placeholder="如: points.daily_reward">
          </div>
          <div class="form-item">
            <label class="form-label">配置名称</label>
            <input v-model="newConfig.configName" type="text" class="form-input" placeholder="如: 每日奖励积分">
          </div>
          <div class="form-item">
            <label class="form-label">配置分组</label>
            <select v-model="newConfig.configGroup" class="form-input">
              <option value="POINTS">积分配置</option>
              <option value="RECHARGE">充值配置</option>
              <option value="AI">AI功能</option>
              <option value="SYSTEM">系统配置</option>
              <option value="LEVEL">等级配置</option>
              <option value="CONTENT">内容配置</option>
            </select>
          </div>
          <div class="form-item">
            <label class="form-label">配置类型</label>
            <select v-model="newConfig.configType" class="form-input">
              <option value="STRING">字符串</option>
              <option value="INTEGER">整数</option>
              <option value="DECIMAL">小数</option>
              <option value="BOOLEAN">布尔值</option>
              <option value="JSON">JSON</option>
            </select>
          </div>
          <div class="form-item">
            <label class="form-label">配置值</label>
            <input v-model="newConfig.configValue" type="text" class="form-input" placeholder="配置值">
          </div>
          <div class="form-item">
            <label class="form-label">描述</label>
            <input v-model="newConfig.configDesc" type="text" class="form-input" placeholder="配置描述">
          </div>
          <div class="form-item">
            <label class="checkbox-label">
              <input v-model="newConfig.isPublic" type="checkbox">
              <span>前端可获取（公开配置）</span>
            </label>
          </div>
        </div>
        <div class="dialog-footer">
          <button class="dialog-btn secondary" @click="showCreateDialog = false">取消</button>
          <button class="dialog-btn primary" @click="createConfig">创建</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, h, onMounted } from 'vue'
import { adminConfigApi, type SystemConfigData } from '@/shared/api'

// Icon components
const PointsIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M12 2v20M17 5H9.5a3.5 3.5 0 000 7h5a3.5 3.5 0 010 7H6' })
])

const RechargeIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: 1, y: 4, width: 22, height: 16, rx: 2, ry: 2 }),
  h('line', { x1: 1, y1: 10, x2: 23, y2: 10 })
])

const AIIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M12 2a2 2 0 012 2c0 .74-.4 1.39-1 1.73V7h1a7 7 0 017 7h1a1 1 0 011 1v3a1 1 0 01-1 1h-1v1a2 2 0 01-2 2H5a2 2 0 01-2-2v-1H2a1 1 0 01-1-1v-3a1 1 0 011-1h1a7 7 0 017-7V5.73C9.4 5.39 9 4.74 9 4a2 2 0 012-2z' }),
  h('circle', { cx: '9', cy: '12', r: '1' }),
  h('circle', { cx: '15', cy: '12', r: '1' })
])

const SystemIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: 2, y: 3, width: 20, height: 14, rx: 2, ry: 2 }),
  h('line', { x1: 8, y1: 21, x2: 16, y2: 21 }),
  h('line', { x1: 12, y1: 17, x2: 12, y2: 21 })
])

const LevelIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M6 9H4.5a2.5 2.5 0 010-5H6' }),
  h('path', { d: 'M18 9h1.5a2.5 2.5 0 000-5H18' }),
  h('path', { d: 'M4 22h16' }),
  h('path', { d: 'M10 14.66V17c0 .55-.47.98-.97 1.21C7.85 18.75 7 20.24 7 22' }),
  h('path', { d: 'M14 14.66V17c0 .55.47.98.97 1.21C16.15 18.75 17 20.24 17 22' }),
  h('path', { d: 'M18 2h6v6' }),
  h('path', { d: 'M22 2l-6 6' }),
  h('path', { d: 'M22 16l-6-6' }),
  h('path', { d: 'M16 22l6-6' })
])

const ContentIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('path', { d: 'M14 2H6a2 2 0 00-2 2v16a2 2 0 002 2h12a2 2 0 002-2V8z' }),
  h('polyline', { points: '14 2 14 8 20 8' }),
  h('line', { x1: 16, y1: 13, x2: 8, y2: 13 }),
  h('line', { x1: 16, y1: 17, x2: 8, y2: 17 }),
  h('line', { x1: 10, y1: 9, x2: 8, y2: 9 })
])

// 配置分组
const configGroups = [
  { key: 'POINTS', label: '积分配置', icon: PointsIcon },
  { key: 'RECHARGE', label: '充值配置', icon: RechargeIcon },
  { key: 'AI', label: 'AI功能', icon: AIIcon },
  { key: 'SYSTEM', label: '系统配置', icon: SystemIcon },
  { key: 'LEVEL', label: '等级配置', icon: LevelIcon },
  { key: 'CONTENT', label: '内容配置', icon: ContentIcon }
]

// State
const activeGroup = ref('POINTS')
const loading = ref(false)
const saving = ref(false)
const showCreateDialog = ref(false)
const configs = ref<SystemConfigData[]>([])
const originalValues = reactive<Record<string, string>>({})
const pendingChanges = reactive<Record<string, string>>({})

// 新建配置表单
const newConfig = reactive({
  configKey: '',
  configName: '',
  configGroup: 'POINTS',
  configType: 'STRING',
  configValue: '',
  configDesc: '',
  isPublic: false
})

// 按分组组织配置
const groupedConfigs = computed(() => {
  const result: Record<string, SystemConfigData[]> = {}
  configGroups.forEach(g => {
    result[g.key] = configs.value
      .filter(c => c.configGroup === g.key)
      .sort((a, b) => a.sortOrder - b.sortOrder)
  })
  return result
})

// 获取当前分组标签
const getCurrentGroupLabel = () => {
  return configGroups.find(g => g.key === activeGroup.value)?.label || '配置'
}

// 判断配置是否有更改
const isChanged = (config: SystemConfigData) => {
  return pendingChanges[config.configKey] !== undefined &&
         pendingChanges[config.configKey] !== config.configValue
}

// 获取原始值
const getOriginalValue = (config: SystemConfigData) => {
  return config.configValue
}

// 获取分组的更改数量
const getChangedCount = (group: string) => {
  return groupedConfigs.value[group]?.filter(c => isChanged(c)).length || 0
}

// 是否有更改
const hasChanges = () => {
  return Object.keys(pendingChanges).some(key => {
    const config = configs.value.find(c => c.configKey === key)
    return config && pendingChanges[key] !== config.configValue
  })
}

// 重置更改
const resetChanges = () => {
  Object.keys(pendingChanges).forEach(key => {
    delete pendingChanges[key]
  })
}

// 保存更改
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

    // 重新加载配置
    await loadConfigs()

    // 清空待保存的更改
    Object.keys(pendingChanges).forEach(key => {
      delete pendingChanges[key]
    })

    alert('保存成功')
  } catch (error) {
    console.error('保存配置失败:', error)
    alert('保存失败')
  } finally {
    saving.value = false
  }
}

// 加载配置
const loadConfigs = async () => {
  loading.value = true
  try {
    const { data } = await adminConfigApi.getAll()
    configs.value = data.data || []
  } catch (error) {
    console.error('加载配置失败:', error)
  } finally {
    loading.value = false
  }
}

// 创建配置
const createConfig = async () => {
  if (!newConfig.configKey || !newConfig.configName || !newConfig.configValue) {
    alert('请填写完整信息')
    return
  }

  try {
    await adminConfigApi.create(newConfig)
    showCreateDialog.value = false
    await loadConfigs()
    // 重置表单
    Object.assign(newConfig, {
      configKey: '',
      configName: '',
      configGroup: 'POINTS',
      configType: 'STRING',
      configValue: '',
      configDesc: '',
      isPublic: false
    })
    alert('创建成功')
  } catch (error) {
    console.error('创建配置失败:', error)
    alert('创建失败')
  }
}

onMounted(() => {
  loadConfigs()
})
</script>

<style scoped>
.config-page {
  display: flex;
  flex-direction: column;
}

.config-layout {
  display: flex;
  gap: 24px;
}

/* Sidebar */
.config-sidebar {
  width: 200px;
  flex-shrink: 0;
}

.config-nav {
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
  position: relative;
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

.change-badge {
  position: absolute;
  right: 8px;
  top: 50%;
  transform: translateY(-50%);
  width: 18px;
  height: 18px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #F59E0B;
  color: #fff;
  border-radius: 50%;
  font-size: 11px;
  font-weight: 600;
}

/* Content */
.config-content {
  flex: 1;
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

.public-badge {
  padding: 2px 8px;
  background: rgba(34, 197, 94, 0.15);
  color: #22c55e;
  border-radius: 4px;
  font-size: 11px;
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

.form-item {
  margin-bottom: 16px;
}

.form-label {
  display: block;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.6);
  margin-bottom: 8px;
}

.checkbox-label {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: rgba(255, 255, 255, 0.7);
  cursor: pointer;
}

.checkbox-label input[type="checkbox"] {
  width: 16px;
  height: 16px;
  accent-color: #F59E0B;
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
  border: none;
}

.dialog-btn.secondary {
  background: rgba(255, 255, 255, 0.05);
  color: rgba(255, 255, 255, 0.7);
}

.dialog-btn.secondary:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

.dialog-btn.primary {
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  color: #fff;
}

.dialog-btn.primary:hover {
  transform: translateY(-1px);
  box-shadow: 0 4px 12px rgba(245, 158, 11, 0.3);
}
</style>
