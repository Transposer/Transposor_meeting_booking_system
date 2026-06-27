<template>
  <div class="dashboard-hero">
    <!-- Welcome banner -->
    <div class="welcome-banner">
      <div class="banner-content">
        <div class="banner-text">
          <h1 class="greeting">👋 欢迎回来，{{ userName }}</h1>
          <p class="date">{{ todayDate }}</p>
        </div>
        <div class="banner-decoration">
          <el-icon :size="80" class="deco-icon"><Calendar /></el-icon>
        </div>
      </div>

      <!-- Stats integrated at the bottom of the banner -->
      <div class="stats-row">
        <div class="stat-item">
          <span class="stat-value">{{ stats.todayReservations ?? 0 }}</span>
          <span class="stat-label">今日预约</span>
        </div>
        <div class="stat-divider" />
        <div class="stat-item">
          <span class="stat-value pending">{{ stats.pendingReservations ?? 0 }}</span>
          <span class="stat-label">待审核</span>
        </div>
        <div class="stat-divider" />
        <div class="stat-item">
          <span class="stat-value">{{ stats.totalReservations ?? 0 }}</span>
          <span class="stat-label">总预约</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed } from 'vue'
import { Calendar } from '@element-plus/icons-vue'

const props = defineProps({
  userName: { type: String, default: '' },
  stats: {
    type: Object,
    default: () => ({
      todayReservations: 0,
      pendingReservations: 0,
      totalReservations: 0
    })
  }
})

const todayDate = computed(() => {
  const now = new Date()
  return now.toLocaleDateString('zh-CN', {
    year: 'numeric',
    month: 'long',
    day: 'numeric',
    weekday: 'long'
  })
})
</script>

<style scoped>
.dashboard-hero {
  margin-bottom: var(--space-6);
}

/* Welcome banner */
.welcome-banner {
  background: linear-gradient(135deg, #93C5FD 0%, #A5B4FC 50%, #C4B5FD 100%);
  border-radius: var(--radius-xl);
  overflow: hidden;
  position: relative;
}

.welcome-banner::before {
  content: '';
  position: absolute;
  top: -60%;
  right: -10%;
  width: 400px;
  height: 400px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.04);
  pointer-events: none;
}

.welcome-banner::after {
  content: '';
  position: absolute;
  bottom: -30%;
  left: 30%;
  width: 200px;
  height: 200px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.03);
  pointer-events: none;
}

.banner-content {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-8) var(--space-10) var(--space-4);
  position: relative;
  z-index: 1;
}

.banner-text {
  color: #1E3A5F;
}

.greeting {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  margin: 0 0 var(--space-2);
  line-height: 1.3;
  color: #1E3A5F;
}

.date {
  font-size: var(--font-size-sm);
  opacity: 0.7;
  margin: 0;
  color: #334155;
}

.banner-decoration {
  flex-shrink: 0;
  opacity: 0.12;
  color: #1E3A5F;
}

/* Stats row — embedded at banner bottom */
.stats-row {
  display: flex;
  align-items: center;
  background: rgba(255, 255, 255, 0.55);
  backdrop-filter: blur(8px);
  margin: 0 var(--space-4) var(--space-4);
  border-radius: var(--radius-lg);
  padding: var(--space-4) var(--space-6);
  position: relative;
  z-index: 1;
}

.stat-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 2px;
  color: #334155;
}

.stat-value {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  line-height: 1.2;
  color: #1E3A5F;
}

.stat-value.pending {
  color: #D97706;
}

.stat-label {
  font-size: var(--font-size-xs);
  opacity: 0.65;
  font-weight: 500;
}

.stat-divider {
  width: 1px;
  height: 32px;
  background: rgba(0, 0, 0, 0.1);
  flex-shrink: 0;
}

/* Responsive */
@media (max-width: 640px) {
  .banner-content {
    padding: var(--space-6) var(--space-6) var(--space-3);
  }

  .greeting {
    font-size: var(--font-size-xl);
  }

  .deco-icon {
    width: 50px;
    height: 50px;
  }

  .stats-row {
    margin: 0 var(--space-3) var(--space-3);
    padding: var(--space-3) var(--space-4);
  }

  .stat-value {
    font-size: var(--font-size-xl);
  }
}
</style>
