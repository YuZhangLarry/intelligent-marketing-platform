<template>
  <div class="recharge-page">
    <!-- 侧边栏 -->
    <AppSidebar
      v-model="activeNav"
      :member-info="memberInfo"
      :key="`sidebar-${userStore.userPoints}`"
    />

    <!-- 主内容区 -->
    <main class="main-content">
      <!-- 营销横幅 -->
      <div class="marketing-banner">
        <div class="banner-content">
          <h1 class="banner-title">积分充值 · 开启无限创作</h1>
          <p class="banner-subtitle">充值即享超值优惠，让您的创意无限延伸</p>
          <div class="banner-features">
            <span class="feature-item">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="20 6 9 17 4 12"/>
              </svg>
              即时到账
            </span>
            <span class="feature-item">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="20 6 9 17 4 12"/>
              </svg>
              永久有效
            </span>
            <span class="feature-item">
              <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <polyline points="20 6 9 17 4 12"/>
              </svg>
              安全保障
            </span>
          </div>
        </div>
        <div class="banner-decoration">
          <div class="circle circle-1"></div>
          <div class="circle circle-2"></div>
          <div class="circle circle-3"></div>
        </div>
      </div>

      <!-- 当前积分 -->
      <div class="current-points-section">
        <div class="points-card">
          <div class="points-icon">
            <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
              <polygon points="12 2 15.09 8.26 22 9.27 17 14.14 18.18 21.02 12 17.77 5.82 21.02 7 14.14 2 9.27 8.91 8.26 12 2"/>
            </svg>
          </div>
          <div class="points-info">
            <span class="points-label">当前积分</span>
            <span class="points-value">{{ memberInfo.points }}</span>
          </div>
        </div>
      </div>

      <!-- 充值套餐 -->
      <section class="packages-section">
        <h2 class="section-title">选择充值套餐</h2>

        <!-- 加载状态 -->
        <div v-if="packagesLoading" class="packages-loading">
          <div class="spinner"></div>
          <p>加载套餐中...</p>
        </div>

        <!-- 套餐列表 -->
        <div v-else class="packages-grid">
          <div
            v-for="pkg in packages"
            :key="pkg.id"
            :class="['package-card', { active: selectedPackage === pkg.id, recommended: pkg.recommended }]"
          >
            <!-- 推荐标签 -->
            <div v-if="pkg.recommended" class="recommend-badge">
              <svg width="14" height="14" viewBox="0 0 24 24" fill="currentColor">
                <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
              </svg>
              推荐
            </div>

            <!-- 套餐图标 -->
            <div class="package-icon" :style="{ background: pkg.iconBg }">
              <component :is="pkg.icon" />
            </div>

            <!-- 套餐标题 -->
            <h3 class="package-title">{{ pkg.title }}</h3>

            <!-- 套餐描述 -->
            <p class="package-desc">{{ pkg.description }}</p>

            <!-- 积分展示 -->
            <div class="package-points">
              <span class="points-number">{{ pkg.points }}</span>
              <span class="points-unit">积分</span>
            </div>

            <!-- 价格 -->
            <div class="package-price">
              <span class="price-symbol">¥</span>
              <span class="price-value">{{ pkg.price }}</span>
              <span v-if="pkg.originalPrice" class="price-original">¥{{ pkg.originalPrice }}</span>
            </div>

            <!-- 赠送积分 -->
            <div v-if="pkg.bonus" class="package-bonus">
              <svg width="12" height="12" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                <path d="M12 5v14M5 12h14"/>
              </svg>
              赠送 {{ pkg.bonus }} 积分
            </div>

            <!-- 购买按钮 -->
            <GradientButton
              type="aurora"
              variant="starry"
              size="small"
              :class="{ 'is-selected': selectedPackage === pkg.id }"
              @click="selectedPackage = pkg.id"
              block
            >
              <span v-if="selectedPackage === pkg.id">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="20 6 9 17 4 12"/>
                </svg>
                已选择
              </span>
              <span v-else>立即购买</span>
            </GradientButton>
          </div>
        </div>

        <!-- 底部确认充值按钮 -->
        <div class="confirm-section">
          <div class="confirm-info">
            <span class="confirm-label">已选择套餐</span>
            <span class="confirm-package">{{ selectedPackageData?.title }}</span>
            <span class="confirm-points">{{ selectedPackageData?.points }} 积分</span>
            <span v-if="selectedPackageData?.bonus" class="confirm-bonus">+{{ selectedPackageData.bonus }} 赠送</span>
          </div>
          <GradientButton
            type="galaxy"
            variant="starry"
            size="large"
            @click="showConfirmDialog = true"
            class="confirm-action"
          >
            <span class="confirm-price">¥{{ selectedPackageData?.price }}</span>
            <span class="confirm-text">确认充值</span>
          </GradientButton>
        </div>
      </section>

      <!-- 底部提示 -->
      <div class="footer-tips">
        <p>· 充值后积分立即到账，永久有效</p>
        <p>· 如有疑问请联系客服，我们将在24小时内为您处理</p>
        <p>· 最终解释权归平台所有</p>
      </div>
    </main>

    <!-- 确认充值弹框 -->
    <ConfirmPaymentDialog
      :show="showConfirmDialog"
      :package-data="selectedPackageData"
      :payment-methods="paymentMethods"
      @update:show="showConfirmDialog = $event"
      @confirm="handleRecharge"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, h, computed, onMounted, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { AppSidebar } from '@/components'
import { authApi } from '@/shared/api'
import { GradientButton } from '@/shared/components'
import { useToast } from '@/shared/composables/useToast'
import { useUserStore } from '@/stores'
import ConfirmPaymentDialog from '@/user/components/ui/ConfirmPaymentDialog.vue'

const toast = useToast()
const router = useRouter()
const userStore = useUserStore()
const activeNav = ref('recharge')
const selectedPackage = ref(3)
const showConfirmDialog = ref(false)
const rechargeLoading = ref(false)

// 从 userStore 计算会员信息
const memberInfo = computed(() => {
  const level = userStore.pointsInfo?.level || 1
  return {
    points: userStore.userPoints,
    badge: getBadgeByLevel(level)
  }
})

const getBadgeByLevel = (level: number) => {
  if (level >= 10) return '钻石会员'
  if (level >= 5) return '黄金会员'
  if (level >= 3) return '白银会员'
  return '免费会员'
}

// 图标组件
const SparkleIcon = () => h('svg', { width: 28, height: 28, viewBox: '0 0 24 24', fill: 'none', stroke: '#fff', strokeWidth: 2 }, [
  h('path', { d: 'M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z' })
])

const FireIcon = () => h('svg', { width: 28, height: 28, viewBox: '0 0 24 24', fill: 'none', stroke: '#fff', strokeWidth: 2 }, [
  h('path', { d: 'M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38.5-2 1-3a.5.5 0 0 1 .5-.5c0 1.77 1.02 3 2.5 3a2.5 2.5 0 0 0 0-5c-.82 0-1.5.67-1.5 1.5a.5.5 0 0 1-.5-.5c0-1.1.9-2 2-2a2.5 2.5 0 0 1 0 5z' }),
  h('path', { d: 'M15.5 10a2.5 2.5 0 1 0-4 2.35' })
])

const CrownIcon = () => h('svg', { width: 28, height: 28, viewBox: '0 0 24 24', fill: 'none', stroke: '#fff', strokeWidth: 2 }, [
  h('path', { d: 'M2 4l3 12h14l3-12-6 7-4-7-6 7z' }),
  h('path', { d: 'M5 10c0 2 1.5 4 4 4s4-2 4-4' })
])

const GiftIcon = () => h('svg', { width: 28, height: 28, viewBox: '0 0 24 24', fill: 'none', stroke: '#fff', strokeWidth: 2 }, [
  h('polyline', { points: '20 12 20 22 4 22 4 12' }),
  h('rect', { x: '2', y: '7', width: '20', height: '5' }),
  h('line', { x1: '12', y1: '22', x2: '12', y2: '7' }),
  h('path', { d: 'M12 7H7.5a2.5 2.5 0 0 1 0-5C11 2 12 7 12 7z' }),
  h('path', { d: 'M12 7h4.5a2.5 2.5 0 0 0 0-5C13 2 12 7 12 7z' })
])

// 图标映射
const iconMap: Record<number, any> = {
  1: SparkleIcon,
  2: FireIcon,
  3: CrownIcon,
  4: GiftIcon
}

const iconBgMap: Record<number, string> = {
  1: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)',
  2: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)',
  3: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)',
  4: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
}

// 充值套餐数据（从后端加载）
const packages = ref<any[]>([])
const packagesLoading = ref(false)

// 加载充值套餐
const loadPackages = async () => {
  try {
    packagesLoading.value = true
    const response = await authApi.getRechargePackages()
    if (response.code === 200) {
      const backendPackages = response.data || []
      packages.value = backendPackages.map((pkg: any) => ({
        ...pkg,
        icon: iconMap[pkg.id] || SparkleIcon,
        iconBg: iconBgMap[pkg.id] || iconBgMap[1]
      }))
      // 如果没有选中项，默认选择推荐套餐或第一个
      if (selectedPackage.value === 3 && !packages.value.find(p => p.id === 3)) {
        const recommended = packages.value.find(p => p.recommended)
        selectedPackage.value = recommended?.id || packages.value[0]?.id
      }
    }
  } catch (error) {
    console.error('加载套餐失败:', error)
    // 加载失败时使用默认套餐
    packages.value = [
      { id: 1, title: '体验礼包', description: '适合新手用户', points: 60, price: 6, bonus: null, recommended: false, icon: SparkleIcon, iconBg: iconBgMap[1] },
      { id: 2, title: '超值优惠', description: '性价比之选', points: 200, price: 18, bonus: null, recommended: false, icon: FireIcon, iconBg: iconBgMap[2] },
      { id: 3, title: '尊享套餐', description: '最受欢迎', points: 500, price: 48, bonus: 20, recommended: true, icon: CrownIcon, iconBg: iconBgMap[3] },
      { id: 4, title: '至尊特权', description: '大额充值', points: 1000, price: 98, bonus: 50, recommended: false, icon: GiftIcon, iconBg: iconBgMap[4] }
    ]
  } finally {
    packagesLoading.value = false
  }
}

// 计算当前选中的套餐数据
const selectedPackageData = computed(() => {
  return packages.value.find(pkg => pkg.id === selectedPackage.value)
})

// 支付方式数据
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
    label: '支付宝支付',
    icon: () => h('svg', { width: 24, height: 24, viewBox: '0 0 24 24', fill: 'currentColor' }, [
      h('path', { d: 'M20.42 9.22a.6.6 0 0 0-.15-.08 10.1 10.1 0 0 0-3.88-7.67A11.48 11.48 0 0 0 11.66 0a11.48 11.48 0 0 0-4.73 1.47A10.1 10.1 0 0 0 3.05 9.14a.6.6 0 0 0-.15.08 9.6 9.6 0 0 0 3.28 13.15L11.66 24l5.48-1.63a9.6 9.6 0 0 0 3.28-13.15zm-9.7 5.53a5.12 5.12 0 1 1 5.12-5.12 5.13 5.13 0 0 1-5.12 5.12z' })
    ])
  }
]

onMounted(async () => {
  // 初始化时获取积分信息和套餐列表
  await Promise.all([userStore.getPointsInfo(), loadPackages()])
})

// 处理充值确认
const handleRecharge = async (paymentMethod: string) => {
  if (!selectedPackageData.value) return

  try {
    rechargeLoading.value = true

    // 调用充值 API
    const response = await authApi.recharge({
      packageId: selectedPackageData.value.id,
      paymentMethod
    })

    if (response?.code === 200) {
      // 充值成功
      toast.success(`充值成功！获得 ${selectedPackageData.value.points + (selectedPackageData.value.bonus || 0)} 积分`)

      // 更新全局用户Store中的积分信息
      await userStore.getPointsInfo()

      // 等待 Vue 的响应式系统完成更新
      await nextTick()
    } else {
      console.error('充值失败，响应:', response)
      toast.error(response?.message || '充值失败，请重试')
    }
  } catch (error) {
    console.error('充值失败:', error)
    toast.error('充值失败，请重试')
  } finally {
    rechargeLoading.value = false
    showConfirmDialog.value = false
  }
}
</script>

<style scoped>
.recharge-page {
  display: flex;
  height: 100vh;
  background: #0a0a0a;
  color: #fff;
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding: 0 40px 40px;
}

/* 营销横幅 */
.marketing-banner {
  position: relative;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 20px;
  padding: 40px;
  margin: 40px 0 32px;
  overflow: hidden;
}

.banner-content {
  position: relative;
  z-index: 2;
}

.banner-title {
  font-size: 32px;
  font-weight: 700;
  color: #fff;
  margin-bottom: 12px;
}

.banner-subtitle {
  font-size: 16px;
  color: rgba(255, 255, 255, 0.8);
  margin-bottom: 24px;
}

.banner-features {
  display: flex;
  gap: 24px;
}

.feature-item {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.9);
}

.banner-decoration {
  position: absolute;
  top: 0;
  right: 0;
  width: 200px;
  height: 100%;
  overflow: hidden;
}

.circle {
  position: absolute;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.1);
}

.circle-1 {
  width: 120px;
  height: 120px;
  top: -30px;
  right: -20px;
}

.circle-2 {
  width: 80px;
  height: 80px;
  bottom: -20px;
  right: 40px;
}

.circle-3 {
  width: 50px;
  height: 50px;
  top: 50%;
  right: -10px;
}

/* 当前积分 */
.current-points-section {
  margin-bottom: 32px;
}

.points-card {
  display: flex;
  align-items: center;
  gap: 16px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px 24px;
}

.points-icon {
  width: 48px;
  height: 48px;
  background: linear-gradient(135deg, #3B82F6, #2563EB);
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.points-info {
  display: flex;
  align-items: baseline;
  gap: 12px;
}

.points-label {
  font-size: 14px;
  color: #999;
}

.points-value {
  font-size: 32px;
  font-weight: 700;
  background: linear-gradient(135deg, #3B82F6, #60A5FA);
  -webkit-background-clip: text;
  -webkit-text-fill-color: transparent;
}

/* 套餐区域 */
.packages-section {
  margin-bottom: 32px;
}

.section-title {
  font-size: 20px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 24px;
}

.packages-loading {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 16px;
  padding: 60px 20px;
  color: #888;
}

.packages-loading .spinner {
  width: 40px;
  height: 40px;
  border: 3px solid rgba(255, 255, 255, 0.1);
  border-top-color: #8B5CF6;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.packages-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 20px;
}

.package-card {
  position: relative;
  background: rgba(255, 255, 255, 0.03);
  border: 2px solid rgba(255, 255, 255, 0.08);
  border-radius: 20px;
  padding: 24px 20px;
  text-align: center;
  transition: all 0.3s ease;
  cursor: pointer;
}

.package-card:hover {
  background: rgba(255, 255, 255, 0.05);
  border-color: rgba(255, 255, 255, 0.15);
  transform: translateY(-4px);
}

.package-card.active {
  background: rgba(59, 130, 246, 0.08);
  border-color: #3B82F6;
  box-shadow: 0 0 0 4px rgba(59, 130, 246, 0.15);
}

.package-card.recommended {
  border-color: rgba(59, 130, 246, 0.3);
}

.recommend-badge {
  position: absolute;
  top: 12px;
  right: 12px;
  display: flex;
  align-items: center;
  gap: 4px;
  background: linear-gradient(135deg, #FFD700, #FFA500);
  color: #000;
  font-size: 12px;
  font-weight: 600;
  padding: 4px 10px;
  border-radius: 20px;
}

.package-icon {
  width: 56px;
  height: 56px;
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 16px;
}

.package-title {
  font-size: 18px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 8px;
}

.package-desc {
  font-size: 13px;
  color: #999;
  margin-bottom: 16px;
  line-height: 1.5;
  min-height: 40px;
}

.package-points {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 4px;
  margin-bottom: 12px;
}

.points-number {
  font-size: 36px;
  font-weight: 700;
  color: #fff;
}

.points-unit {
  font-size: 14px;
  color: #999;
}

.package-price {
  display: flex;
  align-items: baseline;
  justify-content: center;
  gap: 4px;
  margin-bottom: 8px;
}

.price-symbol {
  font-size: 16px;
  color: #999;
}

.price-value {
  font-size: 32px;
  font-weight: 700;
  color: #3B82F6;
}

.price-original {
  font-size: 14px;
  color: #666;
  text-decoration: line-through;
  margin-left: 8px;
}

.package-bonus {
  display: inline-flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #10B981;
  background: rgba(16, 185, 129, 0.1);
  padding: 4px 10px;
  border-radius: 12px;
  margin-bottom: 16px;
}

/* 套餐卡片内的按钮样式 */
.package-card :deep(.gradient-btn) {
  height: 44px;
  font-size: 14px;
}

.package-card :deep(.is-selected) {
  opacity: 0.9;
}

/* 确认充值区域 */
.confirm-section {
  margin-top: 32px;
  padding: 24px;
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.confirm-info {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-wrap: wrap;
}

.confirm-label {
  font-size: 14px;
  color: #999;
}

.confirm-package {
  font-size: 16px;
  font-weight: 500;
  color: #fff;
}

.confirm-points {
  font-size: 16px;
  font-weight: 600;
  color: #3B82F6;
}

.confirm-bonus {
  font-size: 13px;
  color: #10B981;
  background: rgba(16, 185, 129, 0.15);
  padding: 2px 8px;
  border-radius: 6px;
}

.confirm-action {
  min-width: 200px;
}

.confirm-action :deep(.button-text) {
  display: flex;
  align-items: center;
  gap: 12px;
}

.confirm-price {
  font-size: 22px;
  font-weight: 700;
}

.confirm-text {
  font-size: 15px;
}

/* 底部提示 */
.footer-tips {
  margin-top: 40px;
  padding: 20px 0;
  border-top: 1px solid rgba(255, 255, 255, 0.05);
}

.footer-tips p {
  font-size: 13px;
  color: #666;
  line-height: 1.8;
  text-align: center;
}

/* 滚动条样式 */
.main-content::-webkit-scrollbar {
  width: 6px;
}

.main-content::-webkit-scrollbar-track {
  background: transparent;
}

.main-content::-webkit-scrollbar-thumb {
  background: rgba(255, 255, 255, 0.2);
  border-radius: 3px;
}

@media (max-width: 1200px) {
  .packages-grid {
    grid-template-columns: repeat(2, 1fr);
  }

  .confirm-section {
    flex-direction: column;
    gap: 16px;
  }

  .confirm-info {
    justify-content: center;
  }

  .confirm-action {
    width: 100%;
  }
}

@media (max-width: 768px) {
  .main-content {
    padding: 0 20px 20px;
  }

  .marketing-banner {
    padding: 24px;
    margin: 20px 0 24px;
  }

  .banner-title {
    font-size: 24px;
  }

  .banner-features {
    flex-direction: column;
    gap: 12px;
  }

  .confirm-section {
    padding: 16px;
  }

  .confirm-info {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
}
</style>
