<template>
  <div id="app" :class="{ 'user-page': !isAdminRoute }">
    <template v-if="!isAdminRoute">
      <StarBackground />
    </template>
    <router-view />
    <Toast />
    <ConfirmDialog />
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import { StarBackground, Toast, ConfirmDialog } from '@/shared/components'

const route = useRoute()
const isAdminRoute = computed(() => route.path.startsWith('/admin'))
</script>

<style>
* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

#app {
  width: 100%;
  min-height: 100vh;
  background: #0a0a0a;
  color: #fff;
}

#app.user-page {
  background:
    linear-gradient(180deg, rgba(10, 10, 10, 0.97) 0%, rgba(10, 10, 10, 0.94) 50%, rgba(10, 10, 10, 0.97) 100%),
    url(/background.png) center / cover no-repeat fixed;
}

body {
  font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, 'Helvetica Neue', Arial, sans-serif;
  background: transparent;
}
</style>
