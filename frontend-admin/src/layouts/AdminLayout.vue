<template>
  <div class="admin-layout">
    <!-- Sidebar -->
    <AdminSidebar
      :collapsed="sidebarCollapsed"
      :open="mobileSidebarOpen"
      @close="mobileSidebarOpen = false"
    />

    <!-- Main area -->
    <div class="main-area" :class="{ 'sidebar-collapsed': sidebarCollapsed }">
      <!-- Header -->
      <AdminHeader
        :sidebar-open="mobileSidebarOpen"
        @toggle-sidebar="toggleSidebar"
      />

      <!-- Content -->
      <main class="main-content">
        <div class="content-wrapper">
          <router-view v-slot="{ Component }">
            <transition name="fade-slide" mode="out-in">
              <component :is="Component" />
            </transition>
          </router-view>
        </div>
      </main>
    </div>
  </div>
</template>

<script setup>
import { ref, provide, onMounted, onUnmounted } from 'vue'
import AdminSidebar from './AdminSidebar.vue'
import AdminHeader from './AdminHeader.vue'

const sidebarCollapsed = ref(false)
const mobileSidebarOpen = ref(false)
const isMobile = ref(false)

provide('isMobile', isMobile)

let resizeHandler = null

onMounted(() => {
  checkMobile()
  resizeHandler = () => checkMobile()
  window.addEventListener('resize', resizeHandler)
})

onUnmounted(() => {
  if (resizeHandler) {
    window.removeEventListener('resize', resizeHandler)
  }
})

function checkMobile() {
  const mobile = window.innerWidth <= 768
  isMobile.value = mobile
  if (!mobile) {
    mobileSidebarOpen.value = false
  }
}

function toggleSidebar() {
  if (isMobile.value) {
    mobileSidebarOpen.value = !mobileSidebarOpen.value
  } else {
    sidebarCollapsed.value = !sidebarCollapsed.value
  }
}
</script>

<style scoped>
.admin-layout {
  display: flex;
  height: 100vh;
  overflow: hidden;
  background: var(--color-bg);
}

.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
  transition: margin-left var(--transition-normal);
}

.main-content {
  flex: 1;
  overflow-y: auto;
  padding: var(--space-6);
}

.content-wrapper {
  max-width: var(--content-max-width);
  margin: 0 auto;
  width: 100%;
}

/* Page transition */
.fade-slide-enter-active,
.fade-slide-leave-active {
  transition: all var(--transition-normal);
}

.fade-slide-enter-from {
  opacity: 0;
  transform: translateY(12px);
}

.fade-slide-leave-to {
  opacity: 0;
  transform: translateY(-12px);
}

@media (max-width: 768px) {
  .main-content {
    padding: var(--space-4);
  }
}
</style>
