<template>
  <div class="room-filter-bar">
    <!-- Mobile expand trigger -->
    <div class="room-filter-bar__mobile-trigger">
      <AppSearchInput
        v-model="searchText"
        placeholder="搜索会议室名称、位置、设备"
        size="default"
        class="room-filter-bar__search"
      />
      <el-button
        class="room-filter-bar__expand-btn"
        :icon="Filter"
        @click="mobileOpen = !mobileOpen"
      >
        筛选
      </el-button>
    </div>

    <!-- Collapsible filters (always visible on desktop) -->
    <div
      class="room-filter-bar__filters"
      :class="{ 'room-filter-bar__filters--open': mobileOpen }"
    >
      <el-select
        v-model="selectedRoomName"
        placeholder="按会议室筛选"
        clearable
        filterable
        class="room-filter-bar__select"
        @change="emitFilterChange"
      >
        <el-option label="所有会议室" value="" />
        <el-option
          v-for="name in roomNames"
          :key="name"
          :label="name"
          :value="name"
        />
      </el-select>

      <el-button
        class="room-filter-bar__clear"
        size="default"
        @click="handleClear"
      >
        清除筛选
      </el-button>
    </div>
  </div>
</template>

<script setup>
import { ref, computed } from 'vue'
import { Filter } from '@element-plus/icons-vue'
import AppSearchInput from '../common/AppSearchInput.vue'

const props = defineProps({
  modelValue: { type: String, default: '' },
  roomNames: { type: Array, default: () => [] }
})

const emit = defineEmits(['update:modelValue', 'filter-change'])

const mobileOpen = ref(false)
const selectedRoomName = ref('')

const searchText = computed({
  get: () => props.modelValue,
  set: (val) => emit('update:modelValue', val)
})

function emitFilterChange() {
  emit('filter-change', {
    search: props.modelValue,
    roomName: selectedRoomName.value
  })
}

function handleClear() {
  selectedRoomName.value = ''
  emit('update:modelValue', '')
  emit('filter-change', { search: '', roomName: '' })
}
</script>

<style scoped>
.room-filter-bar {
  background: var(--color-bg-white);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  padding: var(--space-4);
}

/* Mobile trigger row */
.room-filter-bar__mobile-trigger {
  display: none;
  gap: var(--space-3);
  align-items: center;
}

.room-filter-bar__search {
  flex: 1;
  max-width: none;
}

.room-filter-bar__expand-btn {
  flex-shrink: 0;
}

/* Filters row (desktop) */
.room-filter-bar__filters {
  display: flex;
  gap: var(--space-3);
  align-items: center;
}

.room-filter-bar__select {
  width: 220px;
}

.room-filter-bar__clear {
  flex-shrink: 0;
}

@media (max-width: 768px) {
  .room-filter-bar__mobile-trigger {
    display: flex;
  }

  .room-filter-bar__filters {
    display: none;
    flex-direction: column;
    margin-top: var(--space-3);
    padding-top: var(--space-3);
    border-top: 1px solid var(--color-border-light);
    align-items: stretch;
  }

  .room-filter-bar__filters--open {
    display: flex;
  }

  .room-filter-bar__select {
    width: 100%;
  }
}
</style>
