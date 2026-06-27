<template>
  <div class="quick-actions">
    <div
      v-for="action in actions"
      :key="action.path"
      class="action-card"
      tabindex="0"
      role="button"
      @click="navigate(action.path)"
      @keydown.enter="navigate(action.path)"
    >
      <div class="action-icon" :class="`icon-${action.color}`">
        <el-icon :size="22">
          <component :is="action.icon" />
        </el-icon>
      </div>
      <span class="action-label">{{ action.title }}</span>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import {
  OfficeBuilding,
  Plus,
  Document,
  User
} from '@element-plus/icons-vue'

const router = useRouter()

const actions = [
  {
    icon: OfficeBuilding,
    title: '会议室',
    path: '/room-list',
    color: 'blue'
  },
  {
    icon: Plus,
    title: '新预约',
    path: '/create-reservation',
    color: 'green'
  },
  {
    icon: Document,
    title: '我的预约',
    path: '/my-reservations',
    color: 'orange'
  },
  {
    icon: User,
    title: '个人中心',
    path: '/profile',
    color: 'purple'
  }
]

const navigate = (path) => {
  router.push(path)
}
</script>

<style scoped>
.quick-actions {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-4);
  margin-bottom: var(--space-6);
}

.action-card {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  padding: var(--space-4) var(--space-5);
  background: var(--color-bg-white);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  cursor: pointer;
  transition: all var(--transition-fast);
  outline: none;
}

.action-card:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
  border-color: var(--color-primary-light);
}

.action-card:focus-visible {
  box-shadow: 0 0 0 2px var(--color-primary);
}

.action-icon {
  width: 42px;
  height: 42px;
  border-radius: var(--radius-md);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.icon-blue   { background: var(--color-primary-light); color: var(--color-primary); }
.icon-green  { background: var(--color-success-light); color: var(--color-success); }
.icon-orange { background: var(--color-warning-light); color: var(--color-warning); }
.icon-purple { background: #ede9fe; color: #7c3aed; }

.action-label {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-primary);
  white-space: nowrap;
}

@media (max-width: 768px) {
  .quick-actions {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 480px) {
  .quick-actions {
    grid-template-columns: 1fr 1fr;
  }
  .action-card {
    padding: var(--space-3) var(--space-4);
  }
}
</style>
