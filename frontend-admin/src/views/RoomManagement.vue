<template>
  <div class="room-management">
    <!-- Page Header -->
    <div class="page-header">
      <AppPageHeader title="会议室管理" />
      <el-button type="primary" :icon="Plus" @click="openCreateDialog">
        添加会议室
      </el-button>
    </div>

    <!-- Search & Filter Bar -->
    <div class="filter-bar">
      <AppSearchInput
        v-model="searchKeyword"
        placeholder="搜索会议室名称、位置、设备"
        class="search-input"
      />
      <el-select
        v-model="statusFilter"
        placeholder="状态筛选"
        class="filter-select"
      >
        <el-option label="全部" value="all" />
        <el-option label="启用" value="enabled" />
        <el-option label="禁用" value="disabled" />
      </el-select>
    </div>

    <!-- Loading State -->
    <AppLoadingSkeleton
      v-if="loading"
      variant="table"
    />

    <!-- Empty State -->
    <AppEmptyState
      v-else-if="filteredRooms.length === 0"
      description="暂无会议室数据"
    />

    <!-- Desktop Table -->
    <div v-else-if="isDesktop" class="table-wrapper">
      <el-table
        :data="filteredRooms"
        stripe
        style="width: 100%"
        row-key="id"
        class="room-table"
      >
        <el-table-column label="图片" width="90" align="center">
          <template #default="{ row }">
            <div v-if="row.imageUrl" class="room-image-cell">
              <el-image
                :src="row.imageUrl"
                fit="cover"
                class="room-thumb"
                :preview-src-list="allImageUrls"
                :initial-index="getImageIndex(row.imageUrl)"
                preview-teleported
              >
                <template #error>
                  <div class="image-error-placeholder">
                    <el-icon><Picture /></el-icon>
                  </div>
                </template>
              </el-image>
            </div>
            <div v-else class="no-image-cell">
              <el-icon><Picture /></el-icon>
              <span>无图片</span>
            </div>
          </template>
        </el-table-column>
        <el-table-column prop="roomName" label="会议室名称" min-width="140" show-overflow-tooltip />
        <el-table-column prop="location" label="位置" min-width="140" show-overflow-tooltip />
        <el-table-column prop="capacity" label="容量" width="80" align="center" />
        <el-table-column prop="equipment" label="设备" min-width="160" show-overflow-tooltip>
          <template #default="{ row }">
            <span v-if="row.equipment" :title="row.equipment" class="truncate-text">
              {{ row.equipment }}
            </span>
            <span v-else class="empty-value">-</span>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <el-tag
              :type="ROOM_STATUS_MAP[row.status]?.type || 'info'"
              size="small"
              effect="plain"
            >
              {{ ROOM_STATUS_MAP[row.status]?.text || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="180" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              type="primary"
              link
              size="small"
              @click="openEditDialog(row)"
            >
              编辑
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              @click="handleDelete(row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Mobile Cards -->
    <div v-else class="mobile-grid">
      <div
        v-for="room in filteredRooms"
        :key="room.id"
        class="mobile-card"
      >
        <div class="card-image">
          <el-image
            v-if="room.imageUrl"
            :src="room.imageUrl"
            fit="cover"
            class="card-thumb"
            :preview-src-list="[room.imageUrl]"
            preview-teleported
          />
          <div v-else class="card-no-image">
            <el-icon :size="32"><Picture /></el-icon>
          </div>
        </div>
        <div class="card-body">
          <div class="card-title">{{ room.roomName }}</div>
          <div class="card-tag">
            <el-tag
              :type="ROOM_STATUS_MAP[room.status]?.type || 'info'"
              size="small"
              effect="plain"
            >
              {{ ROOM_STATUS_MAP[room.status]?.text || '未知' }}
            </el-tag>
          </div>
          <div class="card-info">
            <span>位置：{{ room.location }}</span>
            <span>容量：{{ room.capacity }}人</span>
          </div>
          <div v-if="room.equipment" class="card-equipment">
            设备：{{ room.equipment }}
          </div>
          <div class="card-actions">
            <el-button type="primary" link size="small" @click="openEditDialog(room)">
              编辑
            </el-button>
            <el-button type="danger" link size="small" @click="handleDelete(room)">
              删除
            </el-button>
          </div>
        </div>
      </div>
    </div>

    <!-- Room Form Dialog -->
    <RoomFormDialog
      :visible="dialogVisible"
      :room="editingRoom"
      @update:visible="dialogVisible = $event"
      @saved="loadRooms"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Plus, Picture } from '@element-plus/icons-vue'
import api from '../utils/api'
import { ROOM_STATUS_MAP } from '../utils/constants'
import RoomFormDialog from '../components/rooms/RoomFormDialog.vue'
import AppPageHeader from '../components/common/AppPageHeader.vue'
import AppCard from '../components/common/AppCard.vue'
import AppSearchInput from '../components/common/AppSearchInput.vue'
import AppLoadingSkeleton from '../components/common/AppLoadingSkeleton.vue'
import AppEmptyState from '../components/common/AppEmptyState.vue'

const rooms = ref([])
const loading = ref(true)
const searchKeyword = ref('')
const statusFilter = ref('all')
const dialogVisible = ref(false)
const editingRoom = ref(null)

// Responsive detection
const windowWidth = ref(window.innerWidth)
const isDesktop = computed(() => windowWidth.value >= 768)

const onResize = () => {
  windowWidth.value = window.innerWidth
}

onMounted(() => {
  window.addEventListener('resize', onResize)
  loadRooms()
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
})

// Image preview
const allImageUrls = computed(() => {
  return rooms.value
    .filter(r => r.imageUrl)
    .map(r => r.imageUrl)
})

const getImageIndex = (url) => {
  return allImageUrls.value.indexOf(url)
}

// Filtered rooms
const filteredRooms = computed(() => {
  let result = rooms.value

  // Status filter
  if (statusFilter.value === 'enabled') {
    result = result.filter(r => r.status === 1)
  } else if (statusFilter.value === 'disabled') {
    result = result.filter(r => r.status === 0)
  }

  // Text search
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    result = result.filter(r =>
      (r.roomName && r.roomName.toLowerCase().includes(kw)) ||
      (r.location && r.location.toLowerCase().includes(kw)) ||
      (r.equipment && r.equipment.toLowerCase().includes(kw))
    )
  }

  return result
})

// Load data
const loadRooms = async () => {
  loading.value = true
  try {
    const res = await api.get('/room/all')
    if (res.code === 200) {
      rooms.value = res.data
    } else {
      ElMessage.error(res.message || '加载会议室列表失败')
    }
  } catch (err) {
    ElMessage.error(err.message || '加载会议室列表失败')
  } finally {
    loading.value = false
  }
}

// Dialog actions
const openCreateDialog = () => {
  editingRoom.value = null
  dialogVisible.value = true
}

const openEditDialog = (room) => {
  editingRoom.value = { ...room }
  dialogVisible.value = true
}

// Delete
const handleDelete = async (room) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除会议室「${room.roomName}」吗？此操作不可撤销。`,
      '删除确认',
      {
        confirmButtonText: '确定删除',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )
    const res = await api.delete(`/room/${room.id}`)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadRooms()
    } else {
      ElMessage.error(res.message || '删除失败')
    }
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || '删除失败')
    }
  }
}
</script>

<style scoped>
.room-management {
  padding: var(--space-6);
  max-width: var(--content-max-width, 1400px);
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-5);
  flex-wrap: wrap;
  gap: var(--space-3);
}

/* Filter bar */
.filter-bar {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-bottom: var(--space-5);
  flex-wrap: wrap;
}

.search-input {
  width: 280px;
}

.filter-select {
  width: 130px;
}

/* Table */
.table-wrapper {
  background: var(--color-bg-card, #FFFFFF);
  border-radius: var(--radius-lg, 12px);
  box-shadow: var(--shadow-sm, 0 1px 2px rgba(0,0,0,0.05));
  overflow: hidden;
}

.room-table {
  width: 100%;
}

.room-table :deep(.el-table__header th) {
  background: var(--color-bg, #F1F5F9);
  color: var(--color-text-secondary, #6B7280);
  font-weight: 600;
  font-size: var(--font-size-sm, 14px);
}

/* Image column */
.room-image-cell {
  display: flex;
  justify-content: center;
  align-items: center;
}

.room-thumb {
  width: 64px;
  height: 48px;
  border-radius: var(--radius-sm, 6px);
  cursor: pointer;
  object-fit: cover;
}

.no-image-cell {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: var(--color-text-placeholder, #9CA3AF);
  font-size: var(--font-size-xs, 12px);
  gap: 2px;
}

.no-image-cell .el-icon {
  font-size: 22px;
}

.image-error-placeholder {
  width: 64px;
  height: 48px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg, #F1F5F9);
  border-radius: var(--radius-sm, 6px);
}

.truncate-text {
  display: inline-block;
  max-width: 200px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.empty-value {
  color: var(--color-text-placeholder, #9CA3AF);
}

/* Mobile cards */
.mobile-grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: var(--space-4);
}

.mobile-card {
  display: flex;
  background: var(--color-bg-card, #FFFFFF);
  border-radius: var(--radius-lg, 12px);
  box-shadow: var(--shadow-sm, 0 1px 2px rgba(0,0,0,0.05));
  overflow: hidden;
}

.card-image {
  width: 120px;
  min-height: 100px;
  flex-shrink: 0;
}

.card-thumb {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.card-no-image {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg, #F1F5F9);
  color: var(--color-text-placeholder, #9CA3AF);
}

.card-body {
  flex: 1;
  padding: var(--space-3) var(--space-4);
  display: flex;
  flex-direction: column;
  gap: var(--space-1);
}

.card-title {
  font-size: var(--font-size-base, 16px);
  font-weight: 600;
  color: var(--color-text-primary, #111827);
}

.card-tag {
  margin-bottom: var(--space-1);
}

.card-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  font-size: var(--font-size-sm, 14px);
  color: var(--color-text-secondary, #6B7280);
}

.card-equipment {
  font-size: var(--font-size-sm, 14px);
  color: var(--color-text-secondary, #6B7280);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.card-actions {
  margin-top: var(--space-2);
  display: flex;
  gap: var(--space-3);
}
</style>
