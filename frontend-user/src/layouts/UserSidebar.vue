<template>
  <div class="sidebar-container" :class="{ 'sidebar--open': open }">
    <!-- Overlay for mobile -->
    <div class="sidebar-overlay" @click="$emit('close')" />

    <aside class="sidebar">
      <div class="sidebar-brand" @click="$router.push('/home')">
        <el-icon :size="24" color="#2563EB"><Calendar /></el-icon>
        <span class="brand-text">会议预约</span>
      </div>

      <nav class="sidebar-nav">
        <router-link to="/home" class="nav-item" active-class="nav-item--active">
          <el-icon :size="20"><HomeFilled /></el-icon>
          <span>首页</span>
        </router-link>
        <router-link to="/room-list" class="nav-item" active-class="nav-item--active">
          <el-icon :size="20"><OfficeBuilding /></el-icon>
          <span>会议室</span>
        </router-link>
        <router-link to="/my-reservations" class="nav-item" active-class="nav-item--active">
          <el-icon :size="20"><Document /></el-icon>
          <span>我的预约</span>
        </router-link>
        <router-link to="/create-reservation" class="nav-item" active-class="nav-item--active">
          <el-icon :size="20"><Plus /></el-icon>
          <span>预约会议室</span>
        </router-link>
        <router-link to="/profile" class="nav-item" active-class="nav-item--active">
          <el-icon :size="20"><User /></el-icon>
          <span>个人中心</span>
        </router-link>
      </nav>
    </aside>
  </div>
</template>

<script setup>
defineProps({
  open: { type: Boolean, default: false }
})
defineEmits(['close'])
</script>

<style scoped>
.sidebar-container {
  position: fixed;
  top: 0;
  left: 0;
  height: 100vh;
  z-index: var(--z-sidebar);
}

.sidebar-overlay {
  display: none;
  position: fixed;
  inset: 0;
  background: rgba(0, 0, 0, 0.4);
  z-index: -1;
}

.sidebar {
  width: var(--sidebar-width);
  height: 100vh;
  background: var(--color-sidebar-bg);
  border-right: 1px solid var(--color-border);
  display: flex;
  flex-direction: column;
  transition: transform var(--transition-normal);
  overflow-y: auto;
}

.sidebar-brand {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-5) var(--space-6);
  cursor: pointer;
  border-bottom: 1px solid var(--color-border-light);
}

.brand-text {
  font-size: var(--font-size-lg);
  font-weight: 700;
  color: var(--color-text-primary);
}

.sidebar-nav {
  flex: 1;
  padding: var(--space-3);
  display: flex;
  flex-direction: column;
  gap: var(--space-1);
}

.nav-item {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-3) var(--space-4);
  border-radius: var(--radius-md);
  color: var(--color-sidebar-text);
  text-decoration: none;
  font-size: var(--font-size-sm);
  font-weight: 500;
  transition: all var(--transition-fast);
}

.nav-item:hover {
  background: var(--color-sidebar-hover);
  color: var(--color-text-primary);
}

.nav-item--active {
  background: var(--color-sidebar-active-bg);
  color: var(--color-sidebar-active);
}

/* Mobile styles */
@media (max-width: 1023px) {
  .sidebar-container {
    pointer-events: none;
  }
  .sidebar-container.sidebar--open {
    pointer-events: auto;
  }
  .sidebar-container.sidebar--open .sidebar-overlay {
    display: block;
  }
  .sidebar {
    transform: translateX(-100%);
  }
  .sidebar--open .sidebar {
    transform: translateX(0);
  }
}
</style>
