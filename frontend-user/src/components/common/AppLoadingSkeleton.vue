<template>
  <div class="app-skeleton" :class="`app-skeleton--${variant}`">
    <!-- Card skeleton -->
    <template v-if="variant === 'card'">
      <div v-for="i in count" :key="i" class="skeleton-card">
        <div class="skeleton-line skeleton-image"></div>
        <div class="skeleton-line skeleton-title"></div>
        <div class="skeleton-line skeleton-text short"></div>
        <div class="skeleton-line skeleton-text"></div>
      </div>
    </template>

    <!-- Table skeleton -->
    <template v-if="variant === 'table'">
      <div class="skeleton-table">
        <div v-for="i in count" :key="i" class="skeleton-row">
          <div class="skeleton-line skeleton-cell" v-for="j in columns" :key="j" :style="{ width: `${100/columns}%` }"></div>
        </div>
      </div>
    </template>

    <!-- List skeleton -->
    <template v-if="variant === 'list'">
      <div v-for="i in count" :key="i" class="skeleton-list-item">
        <div class="skeleton-line skeleton-avatar"></div>
        <div class="skeleton-list-content">
          <div class="skeleton-line skeleton-title"></div>
          <div class="skeleton-line skeleton-text"></div>
        </div>
      </div>
    </template>

    <!-- Stat skeleton -->
    <template v-if="variant === 'stats'">
      <div class="skeleton-stats">
        <div v-for="i in count" :key="i" class="skeleton-stat-card">
          <div class="skeleton-line skeleton-stat-icon"></div>
          <div class="skeleton-line skeleton-stat-value"></div>
          <div class="skeleton-line skeleton-stat-label"></div>
        </div>
      </div>
    </template>
  </div>
</template>

<script setup>
defineProps({
  variant: { type: String, default: 'card', validator: v => ['card', 'table', 'list', 'stats'].includes(v) },
  count: { type: Number, default: 4 },
  columns: { type: Number, default: 4 }
})
</script>

<style scoped>
.app-skeleton {
  width: 100%;
}

.skeleton-line {
  background: linear-gradient(90deg, #E5E7EB 25%, #F3F4F6 50%, #E5E7EB 75%);
  background-size: 200% 100%;
  animation: shimmer 1.5s ease-in-out infinite;
  border-radius: var(--radius-sm);
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

/* Card */
.skeleton-cards { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: var(--space-4); }
.skeleton-card { padding: var(--space-4); background: var(--color-bg-white); border-radius: var(--radius-lg); border: 1px solid var(--color-border); }
.skeleton-image { height: 160px; margin-bottom: var(--space-3); }
.skeleton-title { height: 20px; width: 60%; margin-bottom: var(--space-2); }
.skeleton-text { height: 14px; margin-bottom: var(--space-2); }
.skeleton-text.short { width: 40%; }

/* Table */
.skeleton-table { background: var(--color-bg-white); border-radius: var(--radius-lg); overflow: hidden; }
.skeleton-row { display: flex; padding: var(--space-3) var(--space-4); border-bottom: 1px solid var(--color-border-light); gap: var(--space-4); }
.skeleton-cell { height: 20px; }

/* List */
.skeleton-list-item { display: flex; align-items: center; gap: var(--space-4); padding: var(--space-4); }
.skeleton-avatar { width: 40px; height: 40px; border-radius: var(--radius-full); flex-shrink: 0; }
.skeleton-list-content { flex: 1; }

/* Stats */
.skeleton-stats { display: grid; grid-template-columns: repeat(auto-fill, minmax(200px, 1fr)); gap: var(--space-4); }
.skeleton-stat-card { padding: var(--space-5); background: var(--color-bg-white); border-radius: var(--radius-lg); border: 1px solid var(--color-border); }
.skeleton-stat-icon { width: 40px; height: 40px; border-radius: var(--radius-md); margin-bottom: var(--space-3); }
.skeleton-stat-value { height: 28px; width: 50%; margin-bottom: var(--space-2); }
.skeleton-stat-label { height: 14px; width: 70%; }
</style>
