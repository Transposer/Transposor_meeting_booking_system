<template>
  <div class="user-layout">
    <!-- Sidebar: visible on lg+ (desktop), overlay on mobile -->
    <UserSidebar :open="sidebarOpen" @close="sidebarOpen = false" />

    <div class="layout-main" :class="{ 'layout-main--full': !isDesktop }">
      <!-- Header -->
      <UserHeader
        :sidebar-open="sidebarOpen"
        @toggle-sidebar="sidebarOpen = !sidebarOpen"
      />

      <!-- Page Content -->
      <main class="layout-content">
        <router-view v-slot="{ Component, route }">
          <transition name="page-fade" mode="out-in">
            <component :is="Component" :key="route.path" />
          </transition>
        </router-view>
      </main>

      <!-- Mobile Bottom Nav -->
      <UserMobileNav />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import UserSidebar from './UserSidebar.vue'
import UserHeader from './UserHeader.vue'
import UserMobileNav from './UserMobileNav.vue'

const sidebarOpen = ref(false)
const windowWidth = ref(window.innerWidth)

const isDesktop = computed(() => windowWidth.value >= 1024)

const onResize = () => {
  windowWidth.value = window.innerWidth
  // Auto-close sidebar when switching to mobile
  if (windowWidth.value < 1024) {
    sidebarOpen.value = false
  }
}

onMounted(() => {
  window.addEventListener('resize', onResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
})
</script>

<style scoped>
.user-layout {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg);
}

.layout-main {
  flex: 1;
  margin-left: var(--sidebar-width);
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  transition: margin-left var(--transition-normal);
}

.layout-main--full {
  margin-left: 0;
}

.layout-content {
  flex: 1;
  padding: var(--space-6);
  max-width: var(--content-max-width);
  width: 100%;
  margin: 0 auto;
}

/* Page transitions */
.page-fade-enter-active,
.page-fade-leave-active {
  transition: opacity 0.2s ease, transform 0.2s ease;
}
.page-fade-enter-from {
  opacity: 0;
  transform: translateY(8px);
}
.page-fade-leave-to {
  opacity: 0;
  transform: translateY(-8px);
}

@media (max-width: 1023px) {
  .layout-content {
    padding: var(--space-4);
    padding-bottom: calc(var(--mobile-nav-height) + var(--space-6));
  }
}

@media (max-width: 640px) {
  .layout-content {
    padding: var(--space-3);
    padding-bottom: calc(var(--mobile-nav-height) + var(--space-4));
  }
}
</style>
