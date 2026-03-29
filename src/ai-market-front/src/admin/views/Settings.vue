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
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, h } from 'vue'

const activeTab = ref('basic')

// Icon components using h function
const SettingsIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('circle', { cx: 12, cy: 12, r: 3 }),
  h('path', { d: 'M19.4 15a1.65 1.65 0 00.33 1.82l.06.06a2 2 0 010 2.83 2 2 0 01-2.83 0l-.06-.06a1.65 1.65 0 00-1.82-.33 1.65 1.65 0 00-1 1.51V21a2 2 0 01-2 2 2 2 0 01-2-2v-.09A1.65 1.65 0 009 19.4a1.65 1.65 0 00-1.82.33l-.06.06a2 2 0 01-2.83 0 2 2 0 010-2.83l.06-.06a1.65 1.65 0 00.33-1.82 1.65 1.65 0 00-1.51-1H3a2 2 0 01-2-2 2 2 0 012-2h.09A1.65 1.65 0 004.6 9a1.65 1.65 0 00-.33-1.82l-.06-.06a2 2 0 010-2.83 2 2 0 012.83 0l.06.06a1.65 1.65 0 001.82.33H9a1.65 1.65 0 001-1.51V3a2 2 0 012-2 2 2 0 012 2v.09a1.65 1.65 0 001 1.51 1.65 1.65 0 001.82-.33l.06-.06a2 2 0 012.83 0 2 2 0 010 2.83l-.06.06a1.65 1.65 0 00-.33 1.82V9a1.65 1.65 0 001.51 1H21a2 2 0 012 2 2 2 0 01-2 2h-.09a1.65 1.65 0 00-1.51 1z' })
])

const PaymentIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: 1, y: 4, width: 22, height: 16, rx: 2, ry: 2 }),
  h('line', { x1: 1, y1: 10, x2: 23, y2: 10 })
])

const SecurityIcon = () => h('svg', { width: 18, height: 18, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
  h('rect', { x: 3, y: 11, width: 18, height: 11, rx: 2, ry: 2 }),
  h('path', { d: 'M7 11V7a5 5 0 0110 0v4' })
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
  }
]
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
</style>
