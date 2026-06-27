<template>
  <div class="reservation-management">
    <!-- Page Header -->
    <div class="page-header">
      <AppPageHeader title="预约管理" />
    </div>

    <!-- Filters -->
    <div class="filter-bar">
      <!-- Status pills -->
      <div class="status-pills">
        <el-radio-group
          v-model="statusFilter"
          class="pill-group"
          @change="onFilterChange"
        >
          <el-radio-button
            v-for="opt in statusOptions"
            :key="opt.value"
            :value="opt.value"
            class="pill-btn"
          >
            {{ opt.label }}
          </el-radio-button>
        </el-radio-group>
      </div>

      <div class="filter-controls">
        <!-- Room filter -->
        <el-select
          v-model="roomFilter"
          filterable
          clearable
          placeholder="按会议室筛选"
          class="filter-select"
        >
          <el-option label="所有会议室" value="" />
          <el-option
            v-for="room in availableRooms"
            :key="room.id"
            :label="room.roomName"
            :value="room.id"
          />
        </el-select>

        <!-- Text search -->
        <AppSearchInput
          v-model="searchText"
          placeholder="搜索会议主题、预约人、描述"
          class="search-input"
        />
      </div>
    </div>

    <!-- Loading State -->
    <AppLoadingSkeleton
      v-if="loading"
      variant="table"
    />

    <!-- Empty State -->
    <AppEmptyState
      v-else-if="filteredReservations.length === 0"
      description="暂无预约记录"
    />

    <!-- Desktop Table -->
    <div v-else-if="isDesktop" class="table-wrapper">
      <el-table
        :data="filteredReservations"
        stripe
        style="width: 100%"
        row-key="id"
        class="reservation-table"
      >
        <el-table-column prop="title" label="会议主题" min-width="140" show-overflow-tooltip />
        <el-table-column prop="roomName" label="会议室" width="130" show-overflow-tooltip />
        <el-table-column prop="userName" label="预约人" width="100" />
        <el-table-column prop="description" label="描述" min-width="160">
          <template #default="{ row }">
            <span
              v-if="row.description"
              :title="row.description"
              class="truncate-text"
            >
              {{ truncateText(row.description, 30) }}
            </span>
            <span v-else class="empty-value">-</span>
          </template>
        </el-table-column>
        <el-table-column label="开始时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.startTime) }}
          </template>
        </el-table-column>
        <el-table-column label="结束时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.endTime) }}
          </template>
        </el-table-column>
        <el-table-column prop="attendeeCount" label="参会人数" width="80" align="center" />
        <el-table-column label="状态" width="90" align="center">
          <template #default="{ row }">
            <AppStatusTag
              :status="row.status"
              :map="RESERVATION_STATUS_MAP"
            />
          </template>
        </el-table-column>
        <el-table-column label="审核备注" width="140">
          <template #default="{ row }">
            <span
              v-if="row.auditRemark"
              :title="row.auditRemark"
              class="truncate-text"
            >
              {{ truncateText(row.auditRemark, 15) }}
            </span>
            <span v-else class="empty-value">-</span>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="160" align="center" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === RESERVATION_STATUS.PENDING">
              <el-button
                type="success"
                size="small"
                plain
                @click="openAuditDialog(row, 1)"
              >
                通过
              </el-button>
              <el-button
                type="danger"
                size="small"
                plain
                @click="openAuditDialog(row, 2)"
              >
                拒绝
              </el-button>
            </template>
            <span v-else class="empty-value">-</span>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Mobile Cards -->
    <div v-else class="mobile-list">
      <div
        v-for="reservation in filteredReservations"
        :key="reservation.id"
        class="mobile-card"
      >
        <div class="mobile-card-header">
          <span class="mobile-card-title">{{ reservation.title }}</span>
          <AppStatusTag
            :status="reservation.status"
            :map="RESERVATION_STATUS_MAP"
          />
        </div>
        <div class="mobile-card-body">
          <div class="mobile-card-row">
            <span class="mobile-label">会议室：</span>
            <span>{{ reservation.roomName }}</span>
          </div>
          <div class="mobile-card-row">
            <span class="mobile-label">预约人：</span>
            <span>{{ reservation.userName }}</span>
          </div>
          <div class="mobile-card-row">
            <span class="mobile-label">时间：</span>
            <span>{{ formatDateTime(reservation.startTime) }} ~ {{ formatDateTime(reservation.endTime) }}</span>
          </div>
          <div class="mobile-card-row">
            <span class="mobile-label">参会人数：</span>
            <span>{{ reservation.attendeeCount }}人</span>
          </div>
          <div v-if="reservation.auditRemark" class="mobile-card-row">
            <span class="mobile-label">备注：</span>
            <span>{{ reservation.auditRemark }}</span>
          </div>
        </div>
        <div v-if="reservation.status === RESERVATION_STATUS.PENDING" class="mobile-card-actions">
          <el-button type="success" size="small" plain @click="openAuditDialog(reservation, 1)">
            通过
          </el-button>
          <el-button type="danger" size="small" plain @click="openAuditDialog(reservation, 2)">
            拒绝
          </el-button>
        </div>
      </div>
    </div>

    <!-- Audit Dialog -->
    <AuditDialog
      :visible="auditDialogVisible"
      :reservation="auditingReservation"
      @update:visible="auditDialogVisible = $event"
      @audited="loadReservations"
    />
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import api from '../utils/api'
import { RESERVATION_STATUS, RESERVATION_STATUS_MAP } from '../utils/constants'
import { formatDateTime, truncateText } from '../utils/helpers'
import AuditDialog from '../components/reservations/AuditDialog.vue'
import AppPageHeader from '../components/common/AppPageHeader.vue'
import AppCard from '../components/common/AppCard.vue'
import AppStatusTag from '../components/common/AppStatusTag.vue'
import AppSearchInput from '../components/common/AppSearchInput.vue'
import AppLoadingSkeleton from '../components/common/AppLoadingSkeleton.vue'
import AppEmptyState from '../components/common/AppEmptyState.vue'

const reservations = ref([])
const availableRooms = ref([])
const loading = ref(true)
const statusFilter = ref('')
const roomFilter = ref('')
const searchText = ref('')
const auditDialogVisible = ref(false)
const auditingReservation = ref(null)

// Responsive
const windowWidth = ref(window.innerWidth)
const isDesktop = computed(() => windowWidth.value >= 768)

const onResize = () => {
  windowWidth.value = window.innerWidth
}

// Status pill options
const statusOptions = [
  { label: '全部', value: '' },
  { label: '待审核', value: RESERVATION_STATUS.PENDING },
  { label: '已通过', value: RESERVATION_STATUS.APPROVED },
  { label: '已拒绝', value: RESERVATION_STATUS.REJECTED },
  { label: '已取消', value: RESERVATION_STATUS.CANCELLED }
]

// Filtered reservations
const filteredReservations = computed(() => {
  let result = reservations.value

  // Status filter
  if (statusFilter.value !== '') {
    result = result.filter(r => r.status === statusFilter.value)
  }

  // Room filter
  if (roomFilter.value) {
    result = result.filter(r => r.roomId === roomFilter.value)
  }

  // Text search
  if (searchText.value) {
    const kw = searchText.value.toLowerCase()
    result = result.filter(r =>
      (r.title && r.title.toLowerCase().includes(kw)) ||
      (r.userName && r.userName.toLowerCase().includes(kw)) ||
      (r.roomName && r.roomName.toLowerCase().includes(kw)) ||
      (r.description && r.description.toLowerCase().includes(kw))
    )
  }

  return result
})

// Load data
const loadReservations = async () => {
  loading.value = true
  try {
    const res = await api.get('/reservation/all')
    if (res.code === 200) {
      reservations.value = res.data
    } else {
      console.error('加载预约列表失败:', res.message)
    }
  } catch (err) {
    console.error('加载预约列表错误:', err)
  } finally {
    loading.value = false
  }
}

const loadAvailableRooms = async () => {
  try {
    const res = await api.get('/room/all')
    if (res.code === 200) {
      availableRooms.value = res.data
    }
  } catch (err) {
    console.error('加载会议室列表错误:', err)
  }
}

const onFilterChange = () => {
  // placeholdler for future use
}

// Audit dialog
const openAuditDialog = (reservation, presetStatus) => {
  auditingReservation.value = { ...reservation }
  auditDialogVisible.value = true
}

onMounted(() => {
  window.addEventListener('resize', onResize)
  loadReservations()
  loadAvailableRooms()
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
})
</script>

<style scoped>
.reservation-management {
  padding: var(--space-6);
  max-width: var(--content-max-width, 1400px);
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-5);
}

/* Filter bar */
.filter-bar {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
  margin-bottom: var(--space-5);
}

.status-pills {
  display: flex;
  flex-wrap: wrap;
}

.pill-group {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-1);
}

.pill-group :deep(.el-radio-button__inner) {
  padding: var(--space-2) var(--space-4);
  font-size: var(--font-size-sm, 14px);
  border-radius: var(--radius-full, 9999px) !important;
  border: 1px solid var(--color-border, #E5E7EB);
  background: var(--color-bg-white, #FFFFFF);
  color: var(--color-text-secondary, #6B7280);
  white-space: nowrap;
}

.pill-group :deep(.el-radio-button.is-active .el-radio-button__inner) {
  background: var(--color-primary-light, #DBEAFE);
  color: var(--color-primary, #2563EB);
  border-color: var(--color-primary, #2563EB);
  box-shadow: none;
}

.pill-group :deep(.el-radio-button:not(.is-active) .el-radio-button__inner:hover) {
  color: var(--color-primary, #2563EB);
  border-color: var(--color-primary, #2563EB);
}

.filter-controls {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  flex-wrap: wrap;
}

.filter-select {
  width: 180px;
}

.search-input {
  width: 260px;
}

/* Table */
.table-wrapper {
  background: var(--color-bg-card, #FFFFFF);
  border-radius: var(--radius-lg, 12px);
  box-shadow: var(--shadow-sm, 0 1px 2px rgba(0,0,0,0.05));
  overflow: hidden;
}

.reservation-table :deep(.el-table__header th) {
  background: var(--color-bg, #F1F5F9);
  color: var(--color-text-secondary, #6B7280);
  font-weight: 600;
  font-size: var(--font-size-sm, 14px);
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
.mobile-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}

.mobile-card {
  background: var(--color-bg-card, #FFFFFF);
  border-radius: var(--radius-lg, 12px);
  box-shadow: var(--shadow-sm, 0 1px 2px rgba(0,0,0,0.05));
  padding: var(--space-4);
}

.mobile-card-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-start;
  gap: var(--space-2);
  margin-bottom: var(--space-3);
}

.mobile-card-title {
  font-size: var(--font-size-base, 16px);
  font-weight: 600;
  color: var(--color-text-primary, #111827);
  flex: 1;
}

.mobile-card-body {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  font-size: var(--font-size-sm, 14px);
  color: var(--color-text-primary, #111827);
}

.mobile-card-row {
  display: flex;
  gap: var(--space-1);
}

.mobile-label {
  color: var(--color-text-secondary, #6B7280);
  white-space: nowrap;
  flex-shrink: 0;
}

.mobile-card-actions {
  margin-top: var(--space-3);
  padding-top: var(--space-3);
  border-top: 1px solid var(--color-border-light, #F3F4F6);
  display: flex;
  gap: var(--space-2);
}
</style>
