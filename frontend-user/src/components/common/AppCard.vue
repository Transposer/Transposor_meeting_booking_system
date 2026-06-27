<template>
  <div class="app-card" :class="{ 'app-card--hover': hoverable }">
    <div v-if="title || $slots.header" class="app-card__header">
      <h3 v-if="title" class="app-card__title">{{ title }}</h3>
      <slot name="header" />
    </div>
    <div class="app-card__body">
      <slot />
    </div>
    <div v-if="$slots.footer" class="app-card__footer">
      <slot name="footer" />
    </div>
  </div>
</template>

<script setup>
defineProps({
  title: { type: String, default: '' },
  hoverable: { type: Boolean, default: false }
})
</script>

<style scoped>
.app-card {
  background: var(--color-bg-white);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  transition: box-shadow var(--transition-normal);
}

.app-card--hover:hover {
  box-shadow: var(--shadow-lg);
}

.app-card__header {
  padding: var(--space-5) var(--space-6);
  border-bottom: 1px solid var(--color-border-light);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.app-card__title {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.app-card__body {
  padding: var(--space-6);
}

.app-card__footer {
  padding: var(--space-4) var(--space-6);
  border-top: 1px solid var(--color-border-light);
}

@media (max-width: 640px) {
  .app-card__body {
    padding: var(--space-4);
  }
}
</style>
