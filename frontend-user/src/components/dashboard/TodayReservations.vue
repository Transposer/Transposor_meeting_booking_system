<template>
  <div class="today-reservations">
    <div class="card-header">
      <div class="header-left">
        <el-icon :size="18"><Calendar /></el-icon>
        <h3>今日预约</h3>
        <el-tag size="small" type="primary" effect="light" round>
          {{ reservations.length }}
        </el-tag>
      </div>
    </div>

    <!-- Loading state -->
    <div v-if="loading" class="card-body loading-body">
      <AppLoadingSkeleton variant="list" :count="3" />
    </div>

    <!-- Empty state -->
    <div v-else-if="reservations.length === 0" class="card-body empty-body">
      <div class="empty-state">
        <el-icon :size="48" class="empty-icon"><Calendar /></el-icon>
        <h4 class="empty-title">今天暂无预约</h4>
        <p class="empty-desc">今天还没有任何会议预约</p>
        <el-button type="primary" @click="navigateToCreate">
          立即预约
        </el-button>
      </div>
    </div>

    <!-- List state -->
    <div v-else class="card-body list-body">
      <div class="reservation-list">
        <div
          v-for="item in reservations"
          :key="item.id"
          class="reservation-item"
        >
          <div class="item-main">
            <span class="item-title">{{ item.title }}</span>
            <div class="item-meta">
              <span class="meta-room">{{ item.roomName }}</span>
              <span class="meta-divider">|</span>
              <span class="meta-time">
                {{ formatTime(item.startTime) }} - {{ formatTime(item.endTime) }}
              </span>
            </div>
          </div>
          <AppStatusTag :status="item.status" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { Calendar } from '@element-plus/icons-vue'
import AppStatusTag from '../common/AppStatusTag.vue'
import AppLoadingSkeleton from '../common/AppLoadingSkeleton.vue'
import { formatTime } from '../../utils/helpers'

defineProps({
  reservations: {
    type: Array,
    default: () => []
  },
  loading: {
    type: Boolean,
    default: false
  }
})

const router = useRouter()
const navigateToCreate = () => router.push('/create-reservation')
</script>

<style scoped>
.today-reservations {
  background: var(--color-bg-white);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  transition: box-shadow var(--transition-normal);
  height: 100%;
  display: flex;
  flex-direction: column;
}

.today-reservations:hover {
  box-shadow: var(--shadow-md);
}

.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-5) var(--space-6);
  border-bottom: 1px solid var(--color-border-light);
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  color: var(--color-text-primary);
}

.header-left h3 {
  font-size: var(--font-size-base);
  font-weight: 600;
  margin: 0;
}

.header-left .el-icon {
  color: var(--color-primary);
}

.card-body {
  position: relative;
  flex: 1;
}

.loading-body {
  padding: var(--space-4) var(--space-6);
}

.empty-body {
  padding: 0;
}

.list-body {
  padding: 0;
}

/* Empty state */
.empty-state {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: var(--space-12) var(--space-6);
  text-align: center;
}

.empty-icon {
  color: var(--color-text-placeholder);
  margin-bottom: var(--space-4);
  opacity: 0.4;
}

.empty-title {
  font-size: var(--font-size-lg);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0 0 var(--space-2);
}

.empty-desc {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin: 0 0 var(--space-6);
}

/* List */
.reservation-list {
  max-height: 360px;
  overflow-y: auto;
}

.reservation-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: var(--space-4);
  padding: var(--space-4) var(--space-6);
  border-bottom: 1px solid var(--color-border-light);
  transition: background var(--transition-fast);
}

.reservation-item:last-child {
  border-bottom: none;
}

.reservation-item:hover {
  background: var(--color-bg);
}

.item-main {
  flex: 1;
  min-width: 0;
}

.item-title {
  display: block;
  font-size: var(--font-size-sm);
  font-weight: 500;
  color: var(--color-text-primary);
  margin-bottom: var(--space-1);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.item-meta {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
}

.meta-room {
  color: var(--color-primary);
  font-weight: 500;
}

.meta-divider {
  color: var(--color-border);
}

/* Scrollbar styles */
.reservation-list::-webkit-scrollbar {
  width: 4px;
}

.reservation-list::-webkit-scrollbar-track {
  background: transparent;
}

.reservation-list::-webkit-scrollbar-thumb {
  background: var(--color-border);
  border-radius: var(--radius-full);
}

.reservation-list::-webkit-scrollbar-thumb:hover {
  background: var(--color-text-placeholder);
}

@media (max-width: 640px) {
  .card-header {
    padding: var(--space-4);
  }

  .reservation-item {
    padding: var(--space-3) var(--space-4);
  }

  .empty-state {
    padding: var(--space-8) var(--space-4);
  }

  .loading-body {
    padding: var(--space-3) var(--space-4);
  }
}
</style>
