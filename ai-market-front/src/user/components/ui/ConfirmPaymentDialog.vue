<template>
  <Teleport to="body">
    <Transition name="fade">
      <div v-if="show" class="confirm-overlay" @click="handleClose">
        <div class="confirm-dialog" @click.stop>
          <!-- 头部 -->
          <div class="dialog-header">
            <h3 class="dialog-title">确认充值</h3>
            <button class="close-btn" @click="handleClose">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <line x1="18" y1="6" x2="6" y2="18"/>
                <line x1="6" y1="6" x2="18" y2="18"/>
              </svg>
            </button>
          </div>

          <!-- 内容 -->
          <div class="dialog-body">
            <!-- 套餐信息卡片 -->
            <div class="package-summary-card">
              <div class="package-header">
                <div class="package-badge" :style="{ background: packageData?.iconBg }">
                  <component :is="packageData?.icon" />
                </div>
                <div class="package-info">
                  <h4 class="package-name">{{ packageData?.title }}</h4>
                  <p class="package-desc">{{ packageData?.description }}</p>
                </div>
              </div>
              <div class="package-details">
                <div class="detail-item">
                  <span class="detail-label">充值积分</span>
                  <span class="detail-value primary">{{ packageData?.points }} 积分</span>
                </div>
                <div v-if="packageData?.bonus" class="detail-item">
                  <span class="detail-label">赠送积分</span>
                  <span class="detail-value bonus">+{{ packageData.bonus }} 积分</span>
                </div>
                <div class="detail-item total">
                  <span class="detail-label">共计</span>
                  <span class="detail-value">{{ (packageData?.points || 0) + (packageData?.bonus || 0) }} 积分</span>
                </div>
              </div>
            </div>

            <!-- 支付方式 -->
            <div class="payment-section">
              <h4 class="section-title">选择支付方式</h4>
              <div class="payment-methods">
                <div
                  v-for="method in paymentMethods"
                  :key="method.id"
                  :class="['payment-item', { active: selectedPayment === method.id }]"
                  @click="selectedPayment = method.id"
                >
                  <component :is="method.icon" class="payment-icon" />
                  <span class="payment-label">{{ method.label }}</span>
                  <div v-if="selectedPayment === method.id" class="check-icon">
                    <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                      <polyline points="20 6 9 17 4 12"/>
                    </svg>
                  </div>
                </div>
              </div>
            </div>

            <!-- 支付金额 -->
            <div class="pay-amount">
              <span class="amount-label">支付金额</span>
              <span class="amount-value">¥{{ packageData?.price }}</span>
            </div>
          </div>

          <!-- 底部按钮 -->
          <div class="dialog-footer">
            <button class="cancel-btn" @click="handleClose">取消</button>
            <GradientButton
              type="galaxy"
              variant="starry"
              size="medium"
              :disabled="!selectedPayment"
              :loading="loading"
              @click="handleConfirm"
              class="confirm-action-btn"
            >
              确认支付 ¥{{ packageData?.price }}
            </GradientButton>
          </div>
        </div>
      </div>
    </Transition>
  </Teleport>
</template>

<script setup lang="ts">
import { ref, h, watch } from 'vue'
import { GradientButton } from '@/shared/components'

export interface PackageData {
  id: number
  title: string
  description: string
  points: number
  price: number
  originalPrice?: number | null
  bonus?: number | null
  recommended?: boolean
  icon?: any
  iconBg?: string
}

export interface PaymentMethod {
  id: string
  label: string
  icon: any
}

interface Props {
  show: boolean
  packageData?: PackageData | null
  paymentMethods?: PaymentMethod[]
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  paymentMethods: () => [
    {
      id: 'wechat',
      label: '微信支付',
      icon: () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'currentColor' }, [
        h('path', { d: 'M8.5 13.5A1.5 1.5 0 1 1 7 12a1.5 1.5 0 0 1 1.5 1.5m7.5-3A1.5 1.5 0 1 0 17.5 9 1.5 1.5 0 0 0 16 10.5m-7.72-2h7.44c4.06 0 7.5 3.08 7.5 7 0 1.64-.54 3.12-1.44 4.29l.94 2.91-3.32-.92A9.04 9.04 0 0 1 15.72 18H8.28c-4.06 0-7.5-3.08-7.5-7s3.44-7.5 7.5-7.5z' })
      ])
    },
    {
      id: 'alipay',
      label: '支付宝支付',
      icon: () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'currentColor' }, [
        h('path', { d: 'M20.42 9.22a.6.6 0 0 0-.15-.08 10.1 10.1 0 0 0-3.88-7.67A11.48 11.48 0 0 0 11.66 0a11.48 11.48 0 0 0-4.73 1.47A10.1 10.1 0 0 0 3.05 9.14a.6.6 0 0 0-.15.08 9.6 9.6 0 0 0 3.28 13.15L11.66 24l5.48-1.63a9.6 9.6 0 0 0 3.28-13.15zm-9.7 5.53a5.12 5.12 0 1 1 5.12-5.12 5.13 5.13 0 0 1-5.12 5.12z' })
      ])
    }
  ],
  loading: false
})

const emit = defineEmits<{
  'update:show': [value: boolean]
  'confirm': [paymentMethod: string]
}>()

const selectedPayment = ref('wechat')

// 当弹框打开时重置支付方式
watch(() => props.show, (newVal) => {
  if (newVal) {
    selectedPayment.value = 'wechat'
  }
})

const handleClose = () => {
  emit('update:show', false)
}

const handleConfirm = () => {
  if (selectedPayment.value) {
    emit('confirm', selectedPayment.value)
  }
}
</script>

<style scoped>
.confirm-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.75);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.confirm-dialog {
  width: 100%;
  max-width: 480px;
  background: linear-gradient(145deg, #1a1a2e 0%, #16162a 100%);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
  box-shadow: 0 20px 60px rgba(0, 0, 0, 0.5);
  overflow: hidden;
}

/* 头部 */
.dialog-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 28px 20px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.dialog-title {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.close-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: rgba(255, 255, 255, 0.05);
  border: none;
  border-radius: 10px;
  color: #999;
  cursor: pointer;
  transition: all 0.2s;
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  color: #fff;
}

/* 内容 */
.dialog-body {
  padding: 24px 28px;
}

/* 套餐汇总卡片 */
.package-summary-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px;
  margin-bottom: 24px;
}

.package-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.package-badge {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  flex-shrink: 0;
}

.package-info {
  flex: 1;
}

.package-name {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0 0 4px;
}

.package-desc {
  font-size: 13px;
  color: #999;
  margin: 0;
}

.package-details {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.detail-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid rgba(255, 255, 255, 0.05);
}

.detail-item:last-child {
  border-bottom: none;
}

.detail-item.total {
  padding-top: 8px;
  margin-top: 4px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.detail-label {
  font-size: 14px;
  color: #999;
}

.detail-value {
  font-size: 15px;
  font-weight: 500;
  color: #fff;
}

.detail-value.primary {
  color: #3B82F6;
}

.detail-value.bonus {
  color: #10B981;
}

/* 支付方式 */
.payment-section {
  margin-bottom: 24px;
}

.section-title {
  font-size: 14px;
  font-weight: 500;
  color: #fff;
  margin-bottom: 12px;
}

.payment-methods {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.payment-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 18px;
  background: rgba(255, 255, 255, 0.03);
  border: 1.5px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.payment-item:hover {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.15);
}

.payment-item.active {
  background: rgba(59, 130, 246, 0.08);
  border-color: #3B82F6;
}

.payment-icon {
  width: 28px;
  height: 28px;
  color: #fff;
  flex-shrink: 0;
}

.payment-label {
  flex: 1;
  font-size: 15px;
  color: #fff;
}

.check-icon {
  color: #3B82F6;
}

/* 支付金额 */
.pay-amount {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 18px 20px;
  background: linear-gradient(135deg, rgba(59, 130, 246, 0.1), rgba(37, 99, 235, 0.1));
  border: 1px solid rgba(59, 130, 246, 0.2);
  border-radius: 12px;
}

.amount-label {
  font-size: 15px;
  color: #999;
}

.amount-value {
  font-size: 28px;
  font-weight: 700;
  color: #3B82F6;
}

/* 底部按钮 */
.dialog-footer {
  display: flex;
  gap: 12px;
  padding: 20px 28px 28px;
}

.cancel-btn {
  flex: 1;
  height: 50px;
  background: rgba(255, 255, 255, 0.05);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  color: #fff;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
}

.cancel-btn:hover {
  background: rgba(255, 255, 255, 0.08);
}

.confirm-action-btn {
  flex: 2;
  height: 50px;
  font-size: 15px;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* 过渡动画 */
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.3s ease;
}

.fade-enter-active .confirm-dialog,
.fade-leave-active .confirm-dialog {
  transition: transform 0.3s ease, opacity 0.3s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.fade-enter-from .confirm-dialog,
.fade-leave-to .confirm-dialog {
  transform: scale(0.9) translateY(20px);
  opacity: 0;
}

@media (max-width: 480px) {
  .confirm-overlay {
    padding: 16px;
  }

  .confirm-dialog {
    max-width: 100%;
  }

  .dialog-header,
  .dialog-body,
  .dialog-footer {
    padding-left: 20px;
    padding-right: 20px;
  }

  .amount-value {
    font-size: 24px;
  }
}
</style>
