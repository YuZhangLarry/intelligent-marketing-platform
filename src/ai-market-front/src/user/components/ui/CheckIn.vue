<template>
  <div class="checkin-card">
    <div class="checkin-header">
      <div class="checkin-icon">
        <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
        </svg>
      </div>
      <div class="checkin-info">
        <span class="checkin-title">每日签到</span>
        <span v-if="hasCheckedIn" class="checkin-status checked">已签到</span>
        <span v-else class="checkin-status unchecked">未签到</span>
      </div>
    </div>
    <div v-if="hasCheckedIn" class="checkin-success">
      <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <polyline points="20 6 9 17 4 12"/>
      </svg>
      今日已获得 {{ todayPoints }} 积分
    </div>
    <button
      v-else
      :class="['checkin-btn', { loading: checking }]"
      @click="handleCheckIn"
      :disabled="checking"
    >
      <span v-if="checking" class="spinner"></span>
      <span v-else>
        <svg width="16" height="16" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
          <path d="M12 2l3.09 6.26L22 9.27l-5 4.87 1.18 6.88L12 17.77l-6.18 3.25L7 14.14 2 9.27l6.91-1.01L12 2z"/>
        </svg>
        立即签到
      </span>
    </button>
    <div class="continuous-days">
      已连续签到 {{ continuousDays }} 天
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { authApi } from '@/shared/api'
import { useToast } from '@/shared/composables/useToast'

const toast = useToast()
const hasCheckedIn = ref(false)
const checking = ref(false)
const todayPoints = ref(0)
const continuousDays = ref(0)

const emit = defineEmits<{
  checkedIn: [points: number]
}>()

const checkStatus = async () => {
  try {
    const response = await authApi.checkCheckInStatus()
    if (response.code === 200) {
      hasCheckedIn.value = response.data || false
    }
  } catch (error) {
    console.error('检查签到状态失败:', error)
  }
}

const handleCheckIn = async () => {
  try {
    checking.value = true
    const response = await authApi.dailyCheckIn()
    if (response.code === 200) {
      hasCheckedIn.value = true
      todayPoints.value = response.data || 10
      emit('checkedIn', todayPoints.value)
    }
  } catch (error: any) {
    console.error('签到失败:', error)
    if (error.response?.data?.message) {
      toast.error(error.response.data.message)
    }
  } finally {
    checking.value = false
  }
}

onMounted(() => {
  checkStatus()
})

defineExpose({
  checkStatus
})
</script>

<style scoped>
.checkin-card {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px;
}

.checkin-header {
  display: flex;
  align-items: center;
  gap: 12px;
  margin-bottom: 16px;
}

.checkin-icon {
  width: 40px;
  height: 40px;
  background: linear-gradient(135deg, #3B82F6, #2563EB);
  border-radius: 10px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.checkin-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.checkin-title {
  font-size: 14px;
  font-weight: 500;
  color: #fff;
}

.checkin-status {
  font-size: 12px;
}

.checkin-status.checked {
  color: #10B981;
}

.checkin-status.unchecked {
  color: #999;
}

.checkin-success {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 13px;
  color: #10B981;
  background: rgba(16, 185, 129, 0.1);
  padding: 10px 14px;
  border-radius: 8px;
  margin-bottom: 12px;
}

.checkin-btn {
  width: 100%;
  height: 40px;
  background: linear-gradient(135deg, #3B82F6, #2563EB);
  border: none;
  border-radius: 10px;
  color: #fff;
  font-size: 14px;
  font-weight: 500;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  transition: all 0.3s;
}

.checkin-btn:hover:not(:disabled) {
  opacity: 0.9;
}

.checkin-btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.checkin-btn.loading {
  background: rgba(255, 255, 255, 0.1);
}

.spinner {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.8s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

.continuous-days {
  margin-top: 12px;
  text-align: center;
  font-size: 12px;
  color: #999;
}
</style>
