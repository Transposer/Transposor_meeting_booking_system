<template>
  <div id="app">
    <!-- Full-page routes (login, register) -->
    <router-view v-if="isFullPageRoute" v-slot="{ Component, route }">
      <transition name="page-fade" mode="out-in">
        <component :is="Component" :key="route.path" />
      </transition>
    </router-view>

    <!-- Layout-based routes -->
    <UserLayout v-else />
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute } from 'vue-router'
import UserLayout from './layouts/UserLayout.vue'

const route = useRoute()

const FULL_PAGE_ROUTES = ['/login', '/register']

const isFullPageRoute = computed(() => {
  return FULL_PAGE_ROUTES.includes(route.path)
})
</script>

<style>
#app {
  min-height: 100vh;
}

.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.25s ease, transform 0.25s ease;
}
.page-fade-enter-from {
  opacity: 0;
  transform: translateY(10px);
}
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-10px);
}
</style>
