<template>
  <div class="checkin-calendar">
    <div class="calendar-header">
      <span class="calendar-title">签到日历</span>
      <span class="calendar-month">{{ currentMonth }}</span>
    </div>
    <div class="calendar-weekdays">
      <span v-for="day in weekdays" :key="day" class="weekday">{{ day }}</span>
    </div>
    <div class="calendar-days">
      <span
        v-for="(day, index) in calendarDays"
        :key="index"
        :class="['calendar-day', {
          empty: day === null,
          checked: day?.checked,
          today: day?.isToday
        }]"
      >
        <template v-if="day">
          <span class="day-number">{{ day.date }}</span>
          <svg v-if="day.checked" class="check-icon" width="14" height="14" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
            <polyline points="20 6 9 17 4 12"/>
          </svg>
        </template>
      </span>
    </div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'

interface Props {
  history?: any[]
}

const props = withDefaults(defineProps<Props>(), {
  history: () => []
})

const weekdays = ['日', '一', '二', '三', '四', '五', '六']

// 获取当月的签到日期集合
const checkedDates = computed(() => {
  const dates = new Set<string>()
  const now = new Date()
  const currentMonth = now.getMonth()
  const currentYear = now.getFullYear()

  props.history.forEach((record: any) => {
    const recordDate = new Date(record.createdAt)
    // 只显示当月的签到记录
    if (recordDate.getMonth() === currentMonth && recordDate.getFullYear() === currentYear) {
      const dateStr = recordDate.getDate().toString()
      dates.add(dateStr)
    }
  })

  return dates
})

const currentMonth = computed(() => {
  const now = new Date()
  return `${now.getFullYear()}年${now.getMonth() + 1}月`
})

// 生成日历数据
const calendarDays = computed(() => {
  const now = new Date()
  const year = now.getFullYear()
  const month = now.getMonth()
  const today = now.getDate()

  // 获取当月第一天是星期几
  const firstDay = new Date(year, month, 1).getDay()
  // 获取当月有多少天
  const daysInMonth = new Date(year, month + 1, 0).getDate()

  const days: Array<{ date: number; checked: boolean; isToday: boolean } | null> = []

  // 填充前面的空白
  for (let i = 0; i < firstDay; i++) {
    days.push(null)
  }

  // 填充日期
  for (let i = 1; i <= daysInMonth; i++) {
    const dateStr = i.toString()
    days.push({
      date: i,
      checked: checkedDates.value.has(dateStr),
      isToday: i === today
    })
  }

  return days
})
</script>

<style scoped>
.checkin-calendar {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.08);
  border-radius: 16px;
  padding: 20px;
}

.calendar-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.calendar-title {
  font-size: 16px;
  font-weight: 600;
  color: #fff;
}

.calendar-month {
  font-size: 14px;
  color: #999;
}

.calendar-weekdays {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
  margin-bottom: 12px;
}

.weekday {
  text-align: center;
  font-size: 12px;
  color: #666;
  padding: 8px 0;
}

.calendar-days {
  display: grid;
  grid-template-columns: repeat(7, 1fr);
  gap: 8px;
}

.calendar-day {
  aspect-ratio: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 10px;
  font-size: 13px;
  color: #999;
  position: relative;
}

.calendar-day.empty {
  background: transparent;
}

.calendar-day:not(.empty) {
  background: rgba(255, 255, 255, 0.03);
  border: 1px solid rgba(255, 255, 255, 0.05);
  transition: all 0.2s;
}

.calendar-day.checked {
  background: rgba(16, 185, 129, 0.15);
  border-color: rgba(16, 185, 129, 0.3);
  color: #10B981;
}

.calendar-day.today {
  border-color: #3B82F6;
  color: #3B82F6;
}

.day-number {
  margin-bottom: 4px;
}

.check-icon {
  color: #10B981;
}

@media (max-width: 768px) {
  .weekday,
  .calendar-day {
    font-size: 11px;
  }
}
</style>
