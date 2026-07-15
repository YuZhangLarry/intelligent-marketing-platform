<template>
  <div class="carousel-container" :class="{ 'show-indicators': showIndicators }">
    <div class="carousel-track" :style="{ transform: `translateX(-${currentIndex * 100}%)` }">
      <div
        v-for="(item, index) in items"
        :key="index"
        class="carousel-slide"
        :class="{ active: currentIndex === index }"
      >
        <slot :item="item" :index="index">
          <img v-if="item.image" :src="item.image" :alt="item.title || `Slide ${index}`" class="carousel-image">
          <div v-if="item.title || item.description" class="carousel-caption">
            <h3 v-if="item.title" class="carousel-title">{{ item.title }}</h3>
            <p v-if="item.description" class="carousel-description">{{ item.description }}</p>
          </div>
        </slot>
      </div>
    </div>

    <button
      v-if="showArrows && items.length > 1"
      class="carousel-arrow carousel-arrow-prev"
      @click="prev"
    >
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <polyline points="15 18 9 12 15 6"/>
      </svg>
    </button>

    <button
      v-if="showArrows && items.length > 1"
      class="carousel-arrow carousel-arrow-next"
      @click="next"
    >
      <svg width="24" height="24" viewBox="0 0 24 24" fill="none" stroke="currentColor" stroke-width="2">
        <polyline points="9 18 15 12 9 6"/>
      </svg>
    </button>

    <div v-if="showIndicators && items.length > 1" class="carousel-indicators">
      <button
        v-for="(_, index) in items"
        :key="index"
        class="carousel-indicator"
        :class="{ active: currentIndex === index }"
        @click="goTo(index)"
      />
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onBeforeUnmount, watch } from 'vue'

export interface CarouselItem {
  image?: string
  title?: string
  description?: string
  [key: string]: any
}

interface Props {
  items: CarouselItem[]
  autoplay?: boolean
  interval?: number
  showArrows?: boolean
  showIndicators?: boolean
  loop?: boolean
  modelValue?: number
}

const props = withDefaults(defineProps<Props>(), {
  autoplay: false,
  interval: 3000,
  showArrows: true,
  showIndicators: true,
  loop: true
})

const emit = defineEmits<{
  'update:modelValue': [index: number]
  'change': [index: number, prevIndex: number]
}>()

const currentIndex = ref(props.modelValue || 0)
let autoplayTimer: number | null = null

const next = () => {
  if (currentIndex.value < props.items.length - 1) {
    goTo(currentIndex.value + 1)
  } else if (props.loop) {
    goTo(0)
  }
}

const prev = () => {
  if (currentIndex.value > 0) {
    goTo(currentIndex.value - 1)
  } else if (props.loop) {
    goTo(props.items.length - 1)
  }
}

const goTo = (index: number) => {
  const prevIndex = currentIndex.value
  currentIndex.value = index
  emit('update:modelValue', index)
  emit('change', index, prevIndex)
}

const startAutoplay = () => {
  if (props.autoplay && props.items.length > 1) {
    autoplayTimer = window.setInterval(() => {
      next()
    }, props.interval)
  }
}

const stopAutoplay = () => {
  if (autoplayTimer) {
    clearInterval(autoplayTimer)
    autoplayTimer = null
  }
}

watch(() => props.autoplay, (autoplay) => {
  stopAutoplay()
  if (autoplay) {
    startAutoplay()
  }
})

watch(() => props.interval, () => {
  stopAutoplay()
  if (props.autoplay) {
    startAutoplay()
  }
})

watch(() => props.modelValue, (newValue) => {
  if (newValue !== undefined && newValue !== currentIndex.value) {
    currentIndex.value = newValue
  }
})

onMounted(() => {
  startAutoplay()
})

onBeforeUnmount(() => {
  stopAutoplay()
})

defineExpose({
  next,
  prev,
  goTo,
  startAutoplay,
  stopAutoplay
})
</script>

<style scoped>
.carousel-container {
  position: relative;
  width: 100%;
  overflow: hidden;
  border-radius: 16px;
}

.carousel-track {
  display: flex;
  transition: transform 0.5s ease;
}

.carousel-slide {
  min-width: 100%;
  position: relative;
}

.carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.carousel-caption {
  position: absolute;
  bottom: 0;
  left: 0;
  right: 0;
  padding: 40px 24px 24px;
  background: linear-gradient(to top, rgba(0, 0, 0, 0.8), transparent);
  color: #fff;
}

.carousel-title {
  font-size: 20px;
  font-weight: 600;
  margin-bottom: 8px;
}

.carousel-description {
  font-size: 14px;
  opacity: 0.8;
}

.carousel-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  display: flex;
  align-items: center;
  justify-content: center;
  width: 48px;
  height: 48px;
  background: rgba(0, 0, 0, 0.5);
  border: none;
  border-radius: 50%;
  cursor: pointer;
  color: #fff;
  transition: all 0.3s;
  z-index: 10;
}

.carousel-arrow:hover {
  background: rgba(0, 0, 0, 0.7);
  transform: translateY(-50%) scale(1.1);
}

.carousel-arrow-prev {
  left: 16px;
}

.carousel-arrow-next {
  right: 16px;
}

.carousel-indicators {
  position: absolute;
  bottom: 16px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 8px;
  z-index: 10;
}

.carousel-indicator {
  width: 8px;
  height: 8px;
  border-radius: 50%;
  border: none;
  background: rgba(255, 255, 255, 0.3);
  cursor: pointer;
  transition: all 0.3s;
}

.carousel-indicator:hover {
  background: rgba(255, 255, 255, 0.5);
}

.carousel-indicator.active {
  width: 24px;
  border-radius: 4px;
  background: #fff;
}

.carousel-container:not(.show-indicators) .carousel-caption {
  padding-bottom: 24px;
}
</style>
