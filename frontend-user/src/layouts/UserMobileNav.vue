<template>
  <nav class="mobile-nav">
    <router-link to="/home" class="mobile-nav-item" active-class="mobile-nav-item--active">
      <el-icon :size="22"><HomeFilled /></el-icon>
      <span>首页</span>
    </router-link>
    <router-link to="/room-list" class="mobile-nav-item" active-class="mobile-nav-item--active">
      <el-icon :size="22"><OfficeBuilding /></el-icon>
      <span>会议室</span>
    </router-link>
    <router-link to="/create-reservation" class="mobile-nav-item mobile-nav-item--cta">
      <span class="cta-icon">
        <el-icon :size="22"><Plus /></el-icon>
      </span>
      <span>预约</span>
    </router-link>
    <router-link to="/my-reservations" class="mobile-nav-item" active-class="mobile-nav-item--active">
      <el-icon :size="22"><Document /></el-icon>
      <span>预约</span>
    </router-link>
    <router-link to="/profile" class="mobile-nav-item" active-class="mobile-nav-item--active">
      <el-icon :size="22"><User /></el-icon>
      <span>我的</span>
    </router-link>
  </nav>
</template>

<script setup>
</script>

<style scoped>
.mobile-nav {
  display: none;
  position: fixed;
  bottom: 0;
  left: 0;
  right: 0;
  height: var(--mobile-nav-height);
  background: var(--color-bg-white);
  border-top: 1px solid var(--color-border);
  z-index: var(--z-sidebar);
  justify-content: space-around;
  align-items: center;
  padding-bottom: env(safe-area-inset-bottom, 0);
}

.mobile-nav-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  text-decoration: none;
  color: var(--color-text-secondary);
  font-size: 11px;
  font-weight: 500;
  padding: var(--space-1) var(--space-2);
  min-width: 56px;
  transition: color var(--transition-fast);
}

.mobile-nav-item--active {
  color: var(--color-primary);
}

.mobile-nav-item--cta .cta-icon {
  display: flex;
  align-items: center;
  justify-content: center;
  width: 44px;
  height: 44px;
  background: var(--color-primary);
  color: white;
  border-radius: var(--radius-full);
  margin-top: -20px;
  box-shadow: var(--shadow-lg);
  transition: transform var(--transition-fast), box-shadow var(--transition-fast);
}

.mobile-nav-item--cta:hover .cta-icon {
  transform: scale(1.05);
  box-shadow: var(--shadow-xl);
}

@media (max-width: 1023px) {
  .mobile-nav {
    display: flex;
  }
}
</style>
