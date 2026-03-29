<template>
  <div
    :class="['package-card', { active: active, recommended: recommended }]"
    @click="$emit('click', id)"
  >
    <div v-if="recommended" class="recommend-badge">推荐</div>
    <div v-if="discount" class="discount-badge">{{ discount }}折</div>
    <div class="package-price">¥{{ price }}</div>
    <div class="package-points">{{ points }} 积分</div>
    <div v-if="bonus" class="package-bonus">赠送 {{ bonus }} 积分</div>
    <div v-if="active" class="check-mark">
      <svg width="20" height="20" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <polyline points="20 6 9 17 4 12"/>
      </svg>
    </div>
  </div>
</template>

<script setup lang="ts">
export interface PackageCardProps {
  id: string | number
  price: number
  points: number
  bonus?: number
  recommended?: boolean
  active?: boolean
  discount?: number
}

interface Props extends PackageCardProps {}

defineProps<Props>()

defineEmits<{
  click: [id: string | number]
}>()
</script>

<style scoped>
.package-card {
  position: relative;
  background: rgba(255, 255, 255, 0.03);
  border: 1.5px solid rgba(255, 255, 255, 0.1);
  border-radius: 12px;
  padding: 20px 16px;
  cursor: pointer;
  transition: all 0.3s;
  text-align: center;
  min-height: 100px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}

.package-card:hover {
  border-color: rgba(255, 255, 255, 0.2);
  background: rgba(255, 255, 255, 0.05);
  transform: translateY(-2px);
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
  right: 12px;
  background: linear-gradient(135deg, #F59E0B, #EF4444);
  color: #fff;
  font-size: 10px;
  padding: 3px 10px;
  border-radius: 0 0 6px 6px;
  font-weight: 500;
}

.discount-badge {
  position: absolute;
  top: 8px;
  left: 8px;
  background: #EF4444;
  color: #fff;
  font-size: 10px;
  padding: 2px 6px;
  border-radius: 4px;
  font-weight: 500;
}

.package-price {
  font-size: 26px;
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
  color: #10B981;
  margin-top: 4px;
}

.check-mark {
  position: absolute;
  bottom: 8px;
  right: 8px;
  color: #3B82F6;
}
</style>
