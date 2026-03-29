<template>
  <div class="recharge-page">
    <!-- 侧边栏 -->
    <AppSidebar
      v-model="activeNav"
      :member-info="memberInfo"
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
        <div class="packages-grid">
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
            <button
              :class="['package-btn', { active: selectedPackage === pkg.id }]"
              @click="selectedPackage = pkg.id"
            >
              <span v-if="selectedPackage === pkg.id">
                <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
                  <polyline points="20 6 9 17 4 12"/>
                </svg>
                已选择
              </span>
              <span v-else>立即购买</span>
            </button>
          </div>
        </div>
      </section>

      <!-- 底部提示 -->
      <div class="footer-tips">
        <p>· 充值后积分立即到账，永久有效</p>
        <p>· 如有疑问请联系客服，我们将在24小时内为您处理</p>
        <p>· 最终解释权归平台所有</p>
      </div>
    </main>
  </div>
</template>

<script setup lang="ts">
import { ref, h } from 'vue'
import { AppSidebar } from '@/components'

const activeNav = ref('recharge')
const selectedPackage = ref(3)

const memberInfo = ref({
  points: 80,
  badge: '1元会员'
})

const SparkleIcon = () => h('svg', { width: 28, height: 28, viewBox: '0 0 24 24', fill: 'none', stroke: '#fff', 'stroke-width': 2 }, [
  h('path', { d: 'M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z' })
])

const FireIcon = () => h('svg', { width: 28, height: 28, viewBox: '0 0 24 24', fill: 'none', stroke: '#fff', 'stroke-width': 2 }, [
  h('path', { d: 'M8.5 14.5A2.5 2.5 0 0 0 11 12c0-1.38.5-2 1-3a.5.5 0 0 1 .5-.5c0 1.77 1.02 3 2.5 3a2.5 2.5 0 0 0 0-5c-.82 0-1.5.67-1.5 1.5a.5.5 0 0 1-.5-.5c0-1.1.9-2 2-2a2.5 2.5 0 0 1 0 5z' }),
  h('path', { d: 'M15.5 10a2.5 2.5 0 1 0-4 2.35' })
])

const CrownIcon = () => h('svg', { width: 28, height: 28, viewBox: '0 0 24 24', fill: 'none', stroke: '#fff', 'stroke-width': 2 }, [
  h('path', { d: 'M2 4l3 12h14l3-12-6 7-4-7-6 7z' }),
  h('path', { d: 'M5 10c0 2 1.5 4 4 4s4-2 4-4' })
])

const GiftIcon = () => h('svg', { width: 28, height: 28, viewBox: '0 0 24 24', fill: 'none', stroke: '#fff', 'stroke-width': 2 }, [
  h('polyline', { points: '20 12 20 22 4 22 4 12' }),
  h('rect', { x: '2', y: '7', width: '20', height: '5' }),
  h('line', { x1: '12', y1: '22', x2: '12', y2: '7' }),
  h('path', { d: 'M12 7H7.5a2.5 2.5 0 0 1 0-5C11 2 12 7 12 7z' }),
  h('path', { d: 'M12 7h4.5a2.5 2.5 0 0 0 0-5C13 2 12 7 12 7z' })
])

const packages = [
  {
    id: 1,
    title: '体验礼包',
    description: '适合新手用户，体验基础功能',
    points: 60,
    price: 6,
    originalPrice: null,
    bonus: null,
    recommended: false,
    icon: SparkleIcon,
    iconBg: 'linear-gradient(135deg, #667eea 0%, #764ba2 100%)'
  },
  {
    id: 2,
    title: '超值优惠',
    description: '性价比之选，满足日常使用需求',
    points: 200,
    price: 18,
    originalPrice: null,
    bonus: null,
    recommended: false,
    icon: FireIcon,
    iconBg: 'linear-gradient(135deg, #f093fb 0%, #f5576c 100%)'
  },
  {
    id: 3,
    title: '尊享套餐',
    description: '最受欢迎，畅享全部高级功能',
    points: 800,
    price: 68,
    originalPrice: 98,
    bonus: 100,
    recommended: true,
    icon: CrownIcon,
    iconBg: 'linear-gradient(135deg, #4facfe 0%, #00f2fe 100%)'
  },
  {
    id: 4,
    title: '至尊特权',
    description: '大额充值，特权服务一应俱全',
    points: 1300,
    price: 98,
    originalPrice: null,
    bonus: 200,
    recommended: false,
    icon: GiftIcon,
    iconBg: 'linear-gradient(135deg, #43e97b 0%, #38f9d7 100%)'
  }
]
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

.package-btn {
  width: 100%;
  height: 44px;
  border: 2px solid rgba(255, 255, 255, 0.2);
  border-radius: 12px;
  background: transparent;
  color: #fff;
  font-size: 15px;
  font-weight: 500;
  cursor: pointer;
  transition: all 0.3s;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
}

.package-btn:hover {
  background: rgba(255, 255, 255, 0.1);
  border-color: rgba(255, 255, 255, 0.3);
}

.package-btn.active {
  background: linear-gradient(135deg, #3B82F6, #2563EB);
  border-color: transparent;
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

  .packages-grid {
    grid-template-columns: 1fr;
  }
}
</style>
