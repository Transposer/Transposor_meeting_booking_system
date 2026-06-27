<template>
  <div class="room-card" @click="$emit('click')">
    <!-- Image / Placeholder -->
    <div class="room-card__image-wrapper">
      <img
        v-if="room.imageUrl"
        :src="room.imageUrl"
        :alt="room.roomName"
        class="room-card__image"
        loading="lazy"
      />
      <div v-else class="room-card__placeholder">
        <el-icon :size="48"><OfficeBuilding /></el-icon>
      </div>
      <div class="room-card__status">
        <el-tag
          :type="room.status === 1 ? 'success' : 'danger'"
          size="small"
          effect="dark"
        >
          {{ room.status === 1 ? '已启用' : '已禁用' }}
        </el-tag>
      </div>
    </div>

    <!-- Info -->
    <div class="room-card__body">
      <h3 class="room-card__name">{{ room.roomName }}</h3>

      <div class="room-card__meta">
        <span class="room-card__location">
          <el-icon><Location /></el-icon>
          {{ room.location }}
        </span>
        <span class="room-card__capacity">
          <el-icon><User /></el-icon>
          {{ room.capacity }}人
        </span>
      </div>

      <p v-if="room.equipment" class="room-card__equipment">
        {{ room.equipment }}
      </p>
    </div>

    <!-- Action -->
    <div class="room-card__footer">
      <el-button
        type="primary"
        size="default"
        class="room-card__btn"
        :disabled="room.status !== 1"
        @click.stop="$emit('reserve', room.id)"
      >
        预约
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { OfficeBuilding, Location, User } from '@element-plus/icons-vue'

defineProps({
  room: {
    type: Object,
    required: true
  }
})

defineEmits(['click', 'reserve'])
</script>

<style scoped>
.room-card {
  background: var(--color-bg-white);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
  cursor: pointer;
  transition: box-shadow var(--transition-normal), transform var(--transition-normal);
  display: flex;
  flex-direction: column;
}

.room-card:hover {
  box-shadow: var(--shadow-lg);
  transform: translateY(-2px);
}

/* Image */
.room-card__image-wrapper {
  position: relative;
  width: 100%;
  height: 180px;
  overflow: hidden;
  background: var(--color-bg);
}

.room-card__image {
  width: 100%;
  height: 100%;
  object-fit: cover;
  display: block;
}

.room-card__placeholder {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: rgba(255, 255, 255, 0.8);
}

.room-card__status {
  position: absolute;
  top: var(--space-2);
  right: var(--space-2);
}

/* Body */
.room-card__body {
  padding: var(--space-4);
  flex: 1;
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.room-card__name {
  font-size: var(--font-size-lg);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
  line-height: 1.4;
}

.room-card__meta {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-3);
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.room-card__location,
.room-card__capacity {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.room-card__equipment {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin: 0;
  line-height: 1.5;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

/* Footer */
.room-card__footer {
  padding: var(--space-3) var(--space-4);
  border-top: 1px solid var(--color-border-light);
}

.room-card__btn {
  width: 100%;
}
</style>
