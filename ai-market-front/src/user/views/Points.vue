<template>
  <div class="points-page">
    <AppSidebar
      :member-info="memberInfo"
      :key="`sidebar-${userStore.userPoints}`"
      @recharge="handleRechargeClick"
    />

    <main class="main-content">
      <!-- 顶部用户头像栏 -->
      <header class="top-header">
        <UserDropdown />
      </header>

      <!-- 可滚动内容区 -->
      <div class="scrollable-content">
        <!-- 居中内容容器 -->
        <div class="centered-container">
        <!-- 页面标题 -->
        <header class="page-header">
          <h1 class="page-title">
            <svg width="32" height="32" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
            </svg>
            积分中心
          </h1>
          <p class="page-subtitle">管理和充值您的积分余额</p>
        </header>

        <!-- 积分概览卡片 -->
        <div class="balance-card">
          <div class="balance-glow"></div>
          <div class="balance-header">
            <div class="balance-icon">
              <svg width="28" height="28" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
              </svg>
            </div>
            <div class="balance-main">
              <span class="balance-label">当前积分余额</span>
              <span class="balance-value">{{ pointsInfo.balance || 0 }}</span>
            </div>
          </div>
          <div class="balance-stats">
            <div class="stat-item income">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/>
                <polyline points="17 6 23 6 23 12"/>
              </svg>
              <div class="stat-info">
                <span class="stat-value">+{{ pointsInfo.totalIncome || 0 }}</span>
                <span class="stat-label">累计收入</span>
              </div>
            </div>
            <div class="stat-item expense">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"/>
                <polyline points="17 18 23 18 23 12"/>
              </svg>
              <div class="stat-info">
                <span class="stat-value">-{{ pointsInfo.totalExpense || 0 }}</span>
                <span class="stat-label">累计支出</span>
              </div>
            </div>
          </div>
          <GradientButton
            type="galaxy"
            variant="starry"
            size="medium"
            @click="handleRechargeClick"
            class="recharge-btn"
          >
            <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
            </svg>
            立即充值
          </GradientButton>
        </div>

        <!-- 积分变更记录卡片 -->
        <div class="history-card">
          <div class="history-header">
            <h2 class="history-title">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M14 2H6a2 2 0 0 0-2 2v16a2 2 0 0 0 2 2h12a2 2 0 0 0 2-2V8z"/>
                <polyline points="14 2 14 8 20 8"/>
                <line x1="16" y1="13" x2="8" y2="13"/>
                <line x1="16" y1="17" x2="8" y2="17"/>
              </svg>
              积分变更记录
            </h2>
            <span class="record-count">{{ total }} 条</span>
          </div>

          <div v-if="loading" class="loading-state">
            <div class="spinner"></div>
            <p>加载中...</p>
          </div>

          <div v-else-if="historyRecords.length === 0" class="empty-state">
            <svg width="64" height="64" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="1">
              <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
            </svg>
            <p>暂无积分变更记录</p>
            <span class="empty-hint">充值或消费后记录将显示在这里</span>
          </div>

          <div v-else class="history-list">
            <div
              v-for="record in historyRecords"
              :key="record.id"
              class="history-item"
            >
              <div class="history-icon" :class="record.type === 1 ? 'income' : 'expense'">
                <svg v-if="record.type === 1" width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="23 6 13.5 15.5 8.5 10.5 1 18"/>
                  <polyline points="17 6 23 6 23 12"/>
                </svg>
                <svg v-else width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="23 18 13.5 8.5 8.5 13.5 1 6"/>
                  <polyline points="17 18 23 18 23 12"/>
                </svg>
              </div>
              <div class="history-content">
                <span class="history-desc">{{ record.sourceDesc || record.remark || '积分变动' }}</span>
                <span class="history-time">{{ formatTime(record.createdAt) }}</span>
              </div>
              <span class="history-amount" :class="record.type === 1 ? 'income' : 'expense'">
                {{ record.type === 1 ? '+' : '-' }}{{ record.amount }}
              </span>
            </div>

            <div v-if="hasMore" class="load-more">
              <button @click="loadMore" :disabled="loadingMore" class="load-more-btn">
                {{ loadingMore ? '加载中...' : '加载更多' }}
              </button>
            </div>
          </div>
        </div>
        </div>
      </div>
    </main>

    <!-- 充值弹窗 -->
    <Teleport to="body">
      <Transition name="modal">
        <div v-if="showRechargeDialog" class="modal-overlay" @click="showRechargeDialog = false">
          <div class="recharge-modal" @click.stop>
            <div class="modal-header">
              <h3>
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
                </svg>
                积分充值
              </h3>
              <button class="close-btn" @click="showRechargeDialog = false">
                <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <line x1="18" y1="6" x2="6" y2="18"/>
                  <line x1="6" y1="6" x2="18" y2="18"/>
                </svg>
              </button>
            </div>

            <div class="modal-body">
              <!-- 套餐列表 -->
              <div class="packages-section">
                <div class="section-label">选择套餐</div>
                <div class="packages">
                  <div
                    v-for="pkg in packages"
                    :key="pkg.id"
                    :class="['package-item', { active: selectedPackage === pkg.id, recommended: pkg.recommended }]"
                    @click="selectedPackage = pkg.id"
                  >
                    <div v-if="pkg.recommended" class="tag-recommend">
                      <svg width="12" height="12" viewBox="0 0 24 24" fill="currentColor">
                        <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
                      </svg>
                      推荐
                    </div>
                    <div class="pkg-amount">{{ pkg.points }}</div>
                    <div class="pkg-unit">积分</div>
                    <div class="pkg-price">¥{{ pkg.price }}</div>
                    <div v-if="pkg.bonus" class="pkg-bonus">+{{ pkg.bonus }}赠送</div>
                  </div>
                </div>
              </div>

              <!-- 支付方式 -->
              <div class="payment-section">
                <div class="section-label">支付方式</div>
                <div class="payment-methods">
                  <div
                    v-for="method in paymentMethods"
                    :key="method.id"
                    :class="['payment-item', { active: selectedPayment === method.id }]"
                    @click="selectedPayment = method.id"
                  >
                    <div class="payment-icon">
                      <component :is="method.icon" />
                    </div>
                    <span class="payment-name">{{ method.label }}</span>
                    <div v-if="selectedPayment === method.id" class="check-icon">
                      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                        <polyline points="20 6 9 17 4 12"/>
                      </svg>
                    </div>
                  </div>
                </div>
              </div>

              <!-- 支付按钮 -->
              <GradientButton
                type="galaxy"
                variant="meteor"
                size="large"
                :loading="rechargeLoading"
                :disabled="!selectedPayment"
                block
                class="pay-btn"
                @click="handleRecharge"
              >
                确认支付 ¥{{ selectedPackageData?.price }}
              </GradientButton>
            </div>
          </div>
        </div>
      </Transition>
    </Teleport>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, h, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { AppSidebar, UserDropdown } from '@/components'
import { authApi } from '@/shared/api'
import { GradientButton } from '@/shared/components'
import { useToast } from '@/shared/composables/useToast'
import { useUserStore } from '@/stores'

const toast = useToast()
const router = useRouter()
const userStore = useUserStore()

// 状态
const loading = ref(false)
const loadingMore = ref(false)
const showRechargeDialog = ref(false)
const rechargeLoading = ref(false)
const selectedPackage = ref(3)
const selectedPayment = ref('wechat')

// 积分信息
const pointsInfo = ref({
  balance: 0,
  totalIncome: 0,
  totalExpense: 0
})

// 会员信息（从后端获取）
const memberInfo = computed(() => ({
  points: pointsInfo.value.balance,
  badge: '会员'
}))

// 历史记录
const historyRecords = ref<any[]>([])
const currentPage = ref(0)
const pageSize = 20
const total = ref(0)

const hasMore = computed(() => {
  return historyRecords.value.length < total.value
})

// 充值套餐
const packages = [
  { id: 1, points: 60, price: 6, bonus: null, recommended: false },
  { id: 2, points: 200, price: 18, bonus: null, recommended: false },
  { id: 3, points: 500, price: 48, bonus: 20, recommended: true },
  { id: 4, points: 1000, price: 98, bonus: 50, recommended: false },
  { id: 5, points: 2000, price: 188, bonus: 120, recommended: false }
]

const selectedPackageData = computed(() => {
  return packages.find(pkg => pkg.id === selectedPackage.value)
})

// 支付方式
const paymentMethods = [
  {
    id: 'wechat',
    label: '微信支付',
    icon: () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'currentColor' }, [
      h('path', { d: 'M8.5 13.5A1.5 1.5 0 1 1 7 12a1.5 1.5 0 0 1 1.5 1.5m7.5-3A1.5 1.5 0 1 0 17.5 9 1.5 1.5 0 0 0 16 10.5m-7.72-2h7.44c4.06 0 7.5 3.08 7.5 7 0 1.64-.54 3.12-1.44 4.29l.94 2.91-3.32-.92A9.04 9.04 0 0 1 15.72 18H8.28c-4.06 0-7.5-3.08-7.5-7s3.44-7.5 7.5-7.5z' })
    ])
  },
  {
    id: 'alipay',
    label: '支付宝',
    icon: () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'currentColor' }, [
      h('path', { d: 'M20.42 9.22a.6.6 0 0 0-.15-.08 10.1 10.1 0 0 0-3.88-7.67A11.48 11.48 0 0 0 11.66 0a11.48 11.48 0 0 0-4.73 1.47A10.1 10.1 0 0 0 3.05 9.14a.6.6 0 0 0-.15.08 9.6 9.6 0 0 0 3.28 13.15L11.66 24l5.48-1.63a9.6 9.6 0 0 0 3.28-13.15zm-9.7 5.53a5.12 5.12 0 1 1 5.12-5.12 5.13 5.13 0 0 1-5.12 5.12z' })
    ])
  }
]

const formatTime = (timeStr: string) => {
  const date = new Date(timeStr)
  const now = new Date()
  const diff = now.getTime() - date.getTime()

  if (diff < 60000) return '刚刚'
  if (diff < 3600000) return `${Math.floor(diff / 60000)}分钟前`
  if (diff < 86400000) return `${Math.floor(diff / 3600000)}小时前`
  if (diff < 604800000) return `${Math.floor(diff / 86400000)}天前`

  return `${date.getMonth() + 1}-${date.getDate()}`
}

const loadPointsInfo = async () => {
  try {
    const response = await authApi.getMyPoints()
    if (response.code === 200 && response.data) {
      // 响应拦截器返回完整响应对象，data字段包含积分信息
      const data = response.data as any
      pointsInfo.value = {
        balance: data.balance || 0,
        totalIncome: data.totalIncome || 0,
        totalExpense: data.totalExpense || 0
      }
    }
  } catch (error) {
    console.error('加载积分信息失败:', error)
  }
}

const loadHistory = async (reset = true) => {
  try {
    if (reset) {
      loading.value = true
      currentPage.value = 0
    } else {
      loadingMore.value = true
    }

    const response = await authApi.getPointsHistory({
      page: currentPage.value,
      size: pageSize
    })

    if (response.code === 200) {
      const data = response.data
      if (reset) {
        historyRecords.value = data?.records || data?.data?.records || []
      } else {
        historyRecords.value.push(...(data?.records || data?.data?.records || []))
      }
      total.value = data?.total || data?.data?.total || 0
    }
  } catch (error) {
    console.error('加载积分记录失败:', error)
  } finally {
    loading.value = false
    loadingMore.value = false
  }
}

const loadMore = () => {
  currentPage.value++
  loadHistory(false)
}

// 打开充值弹窗
const handleRechargeClick = () => {
  showRechargeDialog.value = true
}

const handleRecharge = async () => {
  if (!selectedPackageData.value) return

  try {
    rechargeLoading.value = true

    // 调用充值 API
    const response = await authApi.recharge({
      packageId: selectedPackageData.value.id,
      paymentMethod: selectedPayment.value
    })

    // 响应拦截器已经返回了 response.data，所以直接检查 code
    if (response.code === 200) {
      // 充值成功
      const bonusPoints = selectedPackageData.value.bonus || 0
      toast.success(`充值成功！获得 ${selectedPackageData.value.points + bonusPoints} 积分`)
      await loadPointsInfo()
      // 等待 Vue 的响应式系统完成更新
      await nextTick()
      showRechargeDialog.value = false
    } else {
      toast.error(response.message || '充值失败，请重试')
    }
  } catch (error) {
    console.error('充值失败:', error)
    toast.error('充值失败，请重试')
  } finally {
    rechargeLoading.value = false
  }
}

onMounted(async () => {
  await Promise.all([loadPointsInfo(), loadHistory()])
})
</script>

<style scoped>
.points-page {
  display: flex;
  height: 100vh;
  background: transparent;
  color: #fff;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
}

/* 顶部用户头像栏 */
.top-header {
  display: flex;
  justify-content: flex-end;
  padding: 20px 40px;
  flex-shrink: 0;
}

/* 可滚动内容区 */
.scrollable-content {
  flex: 1;
  overflow-y: auto;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 0 40px 40px;
}

/* 居中容器 */
.centered-container {
  width: 100%;
  max-width: 800px;
  display: flex;
  flex-direction: column;
  gap: 32px;
}

/* 页面标题 */
.page-header {
  text-align: center;
}

.page-title {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 12px;
  font-size: 28px;
  font-weight: 700;
  margin: 0 0 12px 0;
  background: linear-gradient(135deg, #fff 0%, rgba(255,255,255,0.7) 100%);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
  background-clip: text;
}

.page-title svg {
  color: #8B5CF6;
  -webkit-text-fill-color: initial;
  filter: drop-shadow(0 0 12px rgba(139, 92, 246, 0.5));
}

.page-subtitle {
  font-size: 14px;
  color: #666;
  margin: 0;
}

/* 积分概览卡片 */
.balance-card {
  position: relative;
  background: linear-gradient(145deg, rgba(30, 30, 30, 0.9), rgba(20, 20, 20, 0.95));
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 24px;
  padding: 28px;
  overflow: hidden;
}

.balance-glow {
  position: absolute;
  top: -50%;
  right: -20%;
  width: 200px;
  height: 200px;
  background: radial-gradient(circle, rgba(139, 92, 246, 0.2) 0%, rgba(59, 130, 246, 0.1) 50%, transparent 70%);
  border-radius: 50%;
  pointer-events: none;
}

.balance-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 24px;
}

.balance-icon {
  width: 56px;
  height: 56px;
  background: linear-gradient(135deg, #8B5CF6, #6366F1);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  box-shadow: 0 8px 24px rgba(139, 92, 246, 0.4);
}

.balance-main {
  display: flex;
  flex-direction: column;
  gap: 4px;
}

.balance-label {
  font-size: 13px;
  color: #888;
}

.balance-value {
  font-size: 36px;
  font-weight: 700;
  color: #fff;
  line-height: 1;
}

.balance-stats {
  display: flex;
  gap: 16px;
  margin-bottom: 20px;
}

.stat-item {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 14px 16px;
  border-radius: 14px;
  background: rgba(255, 255, 255, 0.03);
}

.stat-item.income svg {
  color: #10B981;
}

.stat-item.expense svg {
  color: #EF4444;
}

.stat-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.stat-item .stat-value {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.stat-item .stat-label {
  font-size: 11px;
  color: #888;
}

.recharge-btn {
  width: 100%;
  position: relative;
  z-index: 10;
}

/* 积分变更记录卡片 */
.history-card {
  background: linear-gradient(145deg, rgba(30, 30, 30, 0.9), rgba(20, 20, 20, 0.95));
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 24px;
  overflow: hidden;
}

.history-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 20px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.history-title {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 16px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.history-title svg {
  color: #666;
}

.record-count {
  font-size: 12px;
  color: #888;
  padding: 4px 10px;
  background: rgba(255, 255, 255, 0.05);
  border-radius: 20px;
}

.loading-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 48px 24px;
  color: #888;
}

.spinner {
  width: 36px;
  height: 36px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #3B82F6;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 56px 24px;
  color: #888;
}

.empty-state svg {
  margin-bottom: 16px;
  color: #333;
}

.empty-state p {
  font-size: 15px;
  font-weight: 500;
  color: #666;
  margin: 0 0 4px 0;
}

.empty-hint {
  font-size: 12px;
  color: #555;
}

.history-list {
  max-height: 420px;
  overflow-y: auto;
}

.history-item {
  display: flex;
  align-items: center;
  gap: 14px;
  padding: 16px 24px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.04);
  transition: background 0.2s;
}

.history-item:hover {
  background: rgba(255, 255, 255, 0.02);
}

.history-item:last-child {
  border-bottom: none;
}

.history-icon {
  width: 36px;
  height: 36px;
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.history-icon.income {
  background: rgba(16, 185, 129, 0.12);
  color: #10B981;
}

.history-icon.expense {
  background: rgba(239, 68, 68, 0.12);
  color: #EF4444;
}

.history-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: 3px;
}

.history-desc {
  font-size: 14px;
  color: #eee;
}

.history-time {
  font-size: 11px;
  color: #777;
}

.history-amount {
  font-size: 16px;
  font-weight: 600;
}

.history-amount.income {
  color: #10B981;
}

.history-amount.expense {
  color: #EF4444;
}

.load-more {
  padding: 16px;
  text-align: center;
  border-top: 1px solid rgba(255, 255, 255, 0.06);
}

.load-more-btn {
  padding: 10px 24px;
  font-size: 13px;
  color: #999;
  background: transparent;
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 10px;
  cursor: pointer;
  transition: all 0.2s;
}

.load-more-btn:hover:not(:disabled) {
  color: #fff;
  border-color: rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.03);
}

.load-more-btn:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

/* 弹窗样式 */
.modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.8);
  backdrop-filter: blur(4px);
  display: flex;
  align-items: center;
  justify-content: center;
  z-index: 1000;
  padding: 20px;
}

.modal-enter-active,
.modal-leave-active {
  transition: opacity 0.25s ease;
}

.modal-enter-from,
.modal-leave-to {
  opacity: 0;
}

.recharge-modal {
  width: 100%;
  max-width: 580px;
  background: linear-gradient(145deg, #1a1a1a, #151515);
  border: 1px solid rgba(255, 255, 255, 0.1);
  border-radius: 24px;
  overflow: hidden;
  box-shadow: 0 24px 48px rgba(0, 0, 0, 0.5);
}

.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 24px 28px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.06);
}

.modal-header h3 {
  display: flex;
  align-items: center;
  gap: 10px;
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin: 0;
}

.modal-header h3 svg {
  color: #8B5CF6;
}

.close-btn {
  width: 36px;
  height: 36px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: transparent;
  border: none;
  border-radius: 10px;
  color: #888;
  cursor: pointer;
  transition: all 0.2s;
}

.close-btn:hover {
  background: rgba(255, 255, 255, 0.05);
  color: #fff;
}

.modal-body {
  padding: 28px;
}

.packages-section,
.payment-section {
  margin-bottom: 28px;
}

.section-label {
  font-size: 14px;
  font-weight: 500;
  color: #888;
  margin-bottom: 16px;
}

.packages {
  display: grid;
  grid-template-columns: repeat(5, 1fr);
  gap: 12px;
}

.package-item {
  position: relative;
  background: rgba(255, 255, 255, 0.03);
  border: 2px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px 12px 16px;
  text-align: center;
  cursor: pointer;
  transition: all 0.25s ease;
}

.package-item:hover {
  border-color: rgba(255, 255, 255, 0.15);
  background: rgba(255, 255, 255, 0.05);
  transform: translateY(-2px);
}

.package-item.active {
  border-color: #8B5CF6;
  background: rgba(139, 92, 246, 0.15);
  box-shadow: 0 0 20px rgba(139, 92, 246, 0.3);
}

.package-item.recommended {
  border-color: rgba(139, 92, 246, 0.3);
}

.tag-recommend {
  position: absolute;
  top: 8px;
  right: 8px;
  display: flex;
  align-items: center;
  gap: 3px;
  background: linear-gradient(135deg, #8B5CF6, #6366F1);
  color: #fff;
  font-size: 9px;
  font-weight: 600;
  padding: 2px 8px;
  border-radius: 8px;
}

.pkg-amount {
  font-size: 24px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 2px;
}

.pkg-unit {
  font-size: 11px;
  color: #888;
}

.pkg-price {
  margin-top: 8px;
  font-size: 18px;
  font-weight: 600;
  color: #8B5CF6;
}

.pkg-bonus {
  margin-top: 6px;
  font-size: 11px;
  color: #10B981;
}

.payment-methods {
  display: flex;
  gap: 16px;
}

.payment-item {
  flex: 1;
  position: relative;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 12px;
  padding: 20px 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 2px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  cursor: pointer;
  transition: all 0.25s ease;
}

.payment-item:hover {
  border-color: rgba(255, 255, 255, 0.15);
}

.payment-item.active {
  border-color: #8B5CF6;
  background: rgba(139, 92, 246, 0.12);
}

.payment-icon {
  color: #fff;
}

.payment-name {
  font-size: 13px;
  color: #999;
}

.payment-item.active .payment-name {
  color: #8B5CF6;
}

.check-icon {
  position: absolute;
  top: 8px;
  right: 8px;
  color: #8B5CF6;
}

.pay-btn {
  margin-top: 16px;
}

/* 滚动条 */
.scrollable-content::-webkit-scrollbar,
.history-list::-webkit-scrollbar {
  width: 6px;
}

.scrollable-content::-webkit-scrollbar-track,
.history-list::-webkit-scrollbar-track {
  background: transparent;
}

.scrollable-content::-webkit-scrollbar-thumb,
.history-list::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.1);
  border-radius: 3px;
}

.scrollable-content::-webkit-scrollbar-thumb:hover,
.history-list::-webkit-scrollbar-thumb:hover {
  background: rgba(255, 255, 255, 0.15);
}

/* 响应式 */
@media (max-width: 768px) {
  .top-header {
    padding: 16px 20px;
  }

  .scrollable-content {
    padding: 0 20px 20px;
  }

  .centered-container {
    gap: 24px;
  }

  .page-title {
    font-size: 24px;
  }

  .balance-card {
    padding: 20px;
  }

  .balance-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 12px;
  }

  .balance-stats {
    flex-direction: column;
    gap: 10px;
  }

  .packages {
    grid-template-columns: repeat(3, 1fr);
  }

  .package-item:nth-child(4),
  .package-item:nth-child(5) {
    grid-row: 2;
  }
}
</style>
