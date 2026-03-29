<template>
  <svg
    class="svg-icon"
    :width="size"
    :height="size"
    :viewBox="viewBox"
    fill="none"
    stroke="currentColor"
    stroke-width="2"
    :stroke="color"
    v-bind="$attrs"
  >
    <slot />
  </svg>
</template>

<script setup lang="ts">
interface Props {
  name?: string
  size?: number | string
  color?: string
  viewBox?: string
}

withDefaults(defineProps<Props>(), {
  size: 24,
  color: 'currentColor',
  viewBox: '0 0 24 24'
})
</script>

<style scoped>
.svg-icon {
  display: inline-block;
  vertical-align: middle;
  flex-shrink: 0;
}
</style>
