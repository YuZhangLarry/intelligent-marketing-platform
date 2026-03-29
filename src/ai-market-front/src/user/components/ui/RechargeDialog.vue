<template>
  <Dialog
    :show="show"
    :title="title"
    size="small"
    :show-close="true"
    @update:show="$emit('update:show', $event)"
    @confirm="handleConfirm"
  >
    <template #default>
      <div class="recharge-dialog">
        <!-- 当前积分显示 -->
        <div class="current-points">
          <span class="points-label">当前积分</span>
          <span class="points-value">{{ currentPoints }}</span>
        </div>

        <!-- 充值套餐 -->
        <div class="section-title">充值套餐</div>
        <div class="packages-grid">
          <div
            v-for="pkg in packages"
            :key="pkg.id"
            :class="['package-card', { active: selectedPackage === pkg.id, recommended: pkg.recommended }]"
            @click="selectedPackage = pkg.id"
          >
            <div v-if="pkg.recommended" class="recommend-badge">推荐</div>
            <div class="package-price">¥{{ pkg.price }}</div>
            <div class="package-points">{{ pkg.points }} 积分</div>
            <div v-if="pkg.bonus" class="package-bonus">赠送 {{ pkg.bonus }} 积分</div>
          </div>
        </div>

        <!-- 支付方式 -->
        <div class="section-title">支付方式</div>
        <div class="payment-methods">
          <div
            v-for="method in paymentMethods"
            :key="method.id"
            :class="['payment-method', { active: selectedPayment === method.id, disabled: method.disabled }]"
            @click="!method.disabled && (selectedPayment = method.id)"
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
    </template>

    <template #footer>
      <div class="dialog-footer-action">
        <Button type="primary" size="large" block :loading="loading" @click="handleConfirm">
          立即充值
        </Button>
      </div>
    </template>
  </Dialog>
</template>

<script setup lang="ts">
import { ref, h } from 'vue'
import Dialog from './Dialog.vue'

export interface PackageItem {
  id: string | number
  price: number
  points: number
  bonus?: number
  recommended?: boolean
}

export interface PaymentMethod {
  id: string
  label: string
  icon: any
  disabled?: boolean
}

interface Props {
  show: boolean
  title?: string
  currentPoints?: number
  packages?: PackageItem[]
  paymentMethods?: PaymentMethod[]
  loading?: boolean
}

const props = withDefaults(defineProps<Props>(), {
  title: '积分充值',
  currentPoints: 80,
  loading: false,
  packages: () => [
    { id: 1, price: 6, points: 60 },
    { id: 2, price: 18, points: 200 },
    { id: 3, price: 68, points: 800, recommended: true },
    { id: 4, price: 98, points: 1300 }
  ],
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
    },
    {
      id: 'ecny',
      label: '数字人民币',
      icon: () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'none', stroke: 'currentColor', 'stroke-width': 2 }, [
        h('rect', { x: '2', y: '5', width: '20', height: '14', rx: '2' }),
        h('line', { x1: '2', y1: '10', x2: '22', y2: '10' })
      ]),
      disabled: true
    }
  ]
})

const emit = defineEmits<{
  'update:show': [value: boolean]
  'confirm': [packageId: string | number, paymentMethod: string]
  'close': []
}>()

const selectedPackage = ref(props.packages[2]?.id || '')
const selectedPayment = ref('wechat')

const handleConfirm = () => {
  emit('confirm', selectedPackage.value, selectedPayment.value)
  emit('update:show', false)
}
</script>

<script lang="ts">
import Button from './Button.vue'

export default {
  components: { Button }
}
</script>

<style scoped>
.recharge-dialog {
  padding: 0 4px;
}

.current-points {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  padding: 20px;
  background: rgba(255, 255, 255, 0.03);
  border-radius: 12px;
  margin-bottom: 24px;
}

.points-label {
  font-size: 14px;
  color: #999;
}

.points-value {
  font-size: 28px;
  font-weight: bold;
  color: #3B82F6;
}

.section-title {
  font-size: 14px;
  color: #fff;
  margin-bottom: 12px;
  font-weight: 500;
}

.packages-grid {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 24px;
}

.package-card {
  position: relative;
  background: rgba(255, 255, 255, 0.03);
  border: 1.5px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 16px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
}

.package-card:hover {
  border-color: rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.05);
}

.package-card.active {
  border-color: #3B82F6;
  background: rgba(59, 130, 246, 0.1);
}

.package-card.recommended {
  border-color: #F59E0B;
}

.package-card.recommended.active {
  border-color: #3B82F6;
}

.recommend-badge {
  position: absolute;
  top: -1px;
  right: 8px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  color: #fff;
  font-size: 10px;
  padding: 2px 8px;
  border-radius: 0 0 6px 6px;
  font-weight: 500;
}

.package-price {
  font-size: 24px;
  font-weight: bold;
  color: #fff;
  margin-bottom: 4px;
}

.package-points {
  font-size: 13px;
  color: #999;
}

.package-bonus {
  font-size: 11px;
  color: #F59E0B;
  margin-top: 4px;
}

.payment-methods {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.payment-method {
  display: flex;
  align-items: center;
  gap: 12px;
  padding: 14px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1.5px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.3s;
  position: relative;
}

.payment-method:hover:not(.disabled) {
  border-color: rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.05);
}

.payment-method.active {
  border-color: #3B82F6;
  background: rgba(59, 130, 246, 0.1);
}

.payment-method.disabled {
  opacity: 0.4;
  cursor: not-allowed;
}

.payment-icon {
  color: #fff;
  flex-shrink: 0;
}

.payment-label {
  flex: 1;
  font-size: 14px;
  color: #fff;
}

.check-icon {
  color: #3B82F6;
  margin-left: auto;
}

.dialog-footer-action {
  padding: 0;
}

.dialog-footer-action :deep(.btn) {
  height: 52px;
  font-size: 17px;
  border-radius: 14px;
}

:deep(.dialog-footer) {
  padding-top: 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}
</style>
