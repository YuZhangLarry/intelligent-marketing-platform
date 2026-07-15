<template>
  <div class="recharge-example">
    <AppSidebar
      v-model="activeNav"
      :member-info="memberInfo"
      @recharge="showRechargeDialog = true"
    />

    <div class="content">
      <h1>积分充值示例</h1>

      <Button @click="showRechargeDialog = true">打开充值对话框</Button>

      <!-- 使用独立的组件 -->
      <div class="component-showcase">
        <h2>套餐卡片组件</h2>
        <div class="packages-grid">
          <PackageCard
            v-for="pkg in packages"
            :key="pkg.id"
            v-bind="pkg"
            :active="selectedPackage === pkg.id"
            @click="selectedPackage = pkg.id"
          />
        </div>
      </div>

      </div>
    </div>

    <!-- 充值对话框 -->
    <RechargeDialog
      v-model:show="showRechargeDialog"
      :current-points="memberInfo.points"
      @confirm="handleRecharge"
    />
  </div>
</template>

<script setup lang="ts">
import { ref, h } from 'vue'
import { AppSidebar, RechargeDialog, PackageCard, Button } from '@/components'
import { useToast } from '@/shared/composables/useToast'

const toast = useToast()
const activeNav = ref('home')
const showRechargeDialog = ref(false)
const selectedPackage = ref(3)

const memberInfo = ref({
  points: 80,
  badge: '1元会员'
})

const packages = [
  { id: 1, price: 6, points: 60 },
  { id: 2, price: 18, points: 200 },
  { id: 3, price: 68, points: 800, recommended: true, bonus: 100 },
  { id: 4, price: 98, points: 1300, discount: 85 }
]

const handleRecharge = (packageId: number | string, paymentMethod: string) => {
  const pkg = packages.find(p => p.id === packageId)
  console.log('充值:', { packageId, paymentMethod, pkg })
  toast.info(`充值确认：套餐 ¥${pkg?.price} - ${paymentMethod}`)
}
</script>

<style scoped>
.recharge-example {
  display: flex;
  height: 100vh;
  background: #0a0a0a;
  color: #fff;
}

.content {
  flex: 1;
  padding: 40px;
  overflow-y: auto;
}

.component-showcase {
  margin-top: 40px;
  padding-top: 40px;
  border-top: 1px solid rgba(255, 255, 255, 0.1);
}

.packages-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 16px;
  max-width: 600px;
}
</style>
