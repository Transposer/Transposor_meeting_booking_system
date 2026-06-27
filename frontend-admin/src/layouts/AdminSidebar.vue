<template>
  <div class="sidebar-wrapper">
    <!-- Mobile overlay -->
    <transition name="fade">
      <div v-if="open" class="sidebar-overlay" @click="$emit('close')" />
    </transition>

    <transition :name="isMobile ? 'slide-left' : ''">
      <aside
        v-show="!isMobile || open"
        class="admin-sidebar"
        :class="{ 'is-collapsed': collapsed, 'is-mobile': isMobile }"
      >
        <!-- Logo -->
        <router-link to="/dashboard" class="sidebar-logo">
          <el-icon :size="28" class="logo-icon"><Setting /></el-icon>
          <span v-show="!collapsed || isMobile" class="logo-text">管理后台</span>
        </router-link>

        <!-- Navigation -->
        <nav class="sidebar-nav">
          <router-link
            v-for="item in menuItems"
            :key="item.path"
            :to="item.path"
            class="nav-item"
            :class="{ 'is-active': isActive(item.path) }"
            @click="handleNavClick"
          >
            <el-icon :size="20" class="nav-icon">
              <component :is="item.icon" />
            </el-icon>
            <span v-show="!collapsed || isMobile" class="nav-label">{{ item.label }}</span>
          </router-link>
        </nav>
      </aside>
    </transition>
  </div>
</template>

<script setup>
import { computed, inject } from 'vue'
import { useRoute } from 'vue-router'

const props = defineProps({
  collapsed: { type: Boolean, default: false },
  open: { type: Boolean, default: false }
})

const emit = defineEmits(['close'])

const route = useRoute()
const isMobile = inject('isMobile', false)

const menuItems = [
  { path: '/dashboard', icon: 'Odometer', label: '仪表盘' },
  { path: '/rooms', icon: 'OfficeBuilding', label: '会议室管理' },
  { path: '/reservations', icon: 'Calendar', label: '预约管理' },
  { path: '/users', icon: 'User', label: '用户管理' }
]

function isActive(path) {
  return route.path.startsWith(path)
}

function handleNavClick() {
  if (isMobile) {
    emit('close')
  }
}
</script>

<style scoped>
.sidebar-wrapper {
  position: relative;
}

/* Overlay */
.sidebar-overlay {
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  z-index: calc(var(--z-overlay) - 1);
}

/* Sidebar */
.admin-sidebar {
  width: var(--sidebar-width);
  height: 100vh;
  background: var(--color-sidebar-bg);
  display: flex;
  flex-direction: column;
  overflow: hidden;
  transition: width var(--transition-normal);
  z-index: var(--z-sidebar);
}

.admin-sidebar.is-collapsed {
  width: var(--sidebar-collapsed-width);
}

.admin-sidebar.is-mobile {
  position: fixed;
  top: 0;
  left: 0;
  z-index: var(--z-sidebar);
}

/* Logo */
.sidebar-logo {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  height: var(--color-header-height);
  padding: 0 var(--space-4);
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  text-decoration: none;
  white-space: nowrap;
  flex-shrink: 0;
}

.logo-icon {
  color: var(--color-sidebar-active);
  flex-shrink: 0;
}

.logo-text {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-text-inverse);
  letter-spacing: 0.5px;
}

/* Navigation */
.sidebar-nav {
  flex: 1;
  padding: var(--space-3);
  display: flex;
  flex-direction: column;
  gap: var(--space-1);
  overflow-y: auto;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-2) var(--space-3);
  border-radius: var(--radius-md);
  color: var(--color-sidebar-text);
  text-decoration: none;
  font-size: var(--font-size-sm);
  transition: all var(--transition-fast);
  white-space: nowrap;
  position: relative;
  border-left: 3px solid transparent;
  cursor: pointer;
}

.nav-item:hover {
  background: var(--color-sidebar-hover);
  color: var(--color-text-inverse);
}

.nav-item.is-active {
  background: var(--color-sidebar-active-bg);
  color: var(--color-text-inverse);
  border-left-color: var(--color-sidebar-active);
}

.nav-icon {
  flex-shrink: 0;
}

.nav-label {
  flex: 1;
}

/* Collapsed: hide labels on desktop */
.is-collapsed .nav-item {
  justify-content: center;
  padding: var(--space-2);
  border-left-width: 0;
}

.is-collapsed .nav-item.is-active {
  border-left-color: transparent;
  background: var(--color-sidebar-active-bg);
  border-radius: var(--radius-md);
}

/* Transitions */
.fade-enter-active,
.fade-leave-active {
  transition: opacity var(--transition-normal);
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}

.slide-left-enter-active,
.slide-left-leave-active {
  transition: transform var(--transition-normal);
}

.slide-left-enter-from {
  transform: translateX(-100%);
}

.slide-left-leave-to {
  transform: translateX(-100%);
}
</style>
