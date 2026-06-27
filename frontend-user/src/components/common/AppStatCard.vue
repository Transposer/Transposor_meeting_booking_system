<template>
  <div class="app-stat-card" :class="`app-stat-card--${color}`">
    <div class="stat-icon">
      <el-icon :size="24">
        <component :is="icon" />
      </el-icon>
    </div>
    <div class="stat-content">
      <span class="stat-value">{{ value }}</span>
      <span class="stat-label">{{ label }}</span>
    </div>
  </div>
</template>

<script setup>
defineProps({
  icon: { type: String, required: true },
  value: { type: [Number, String], required: true },
  label: { type: String, required: true },
  color: { type: String, default: 'primary', validator: v => ['primary', 'success', 'warning', 'danger'].includes(v) }
})
</script>

<style scoped>
.app-stat-card {
  display: flex;
  align-items: center;
  gap: var(--space-4);
  padding: var(--space-5) var(--space-6);
  background: var(--color-bg-white);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  transition: box-shadow var(--transition-fast), transform var(--transition-fast);
}

.app-stat-card:hover {
  box-shadow: var(--shadow-md);
  transform: translateY(-1px);
}

.stat-icon {
  width: 48px;
  height: 48px;
  border-radius: var(--radius-lg);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.app-stat-card--primary .stat-icon {
  background: var(--color-primary-light);
  color: var(--color-primary);
}
.app-stat-card--success .stat-icon {
  background: var(--color-success-light);
  color: var(--color-success);
}
.app-stat-card--warning .stat-icon {
  background: var(--color-warning-light);
  color: var(--color-warning);
}
.app-stat-card--danger .stat-icon {
  background: var(--color-danger-light);
  color: var(--color-danger);
}

.stat-content {
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.stat-value {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  color: var(--color-text-primary);
  line-height: 1.2;
}

.stat-label {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin-top: var(--space-1);
}

@media (max-width: 640px) {
  .app-stat-card {
    padding: var(--space-4);
  }
  .stat-value {
    font-size: var(--font-size-xl);
  }
}
</style>
