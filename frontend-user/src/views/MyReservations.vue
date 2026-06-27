<template>
  <div class="my-reservations-page">
    <AppPageHeader title="我的预约" />

    <!-- Filters -->
    <div class="my-reservations-page__filters">
      <!-- Status tabs -->
      <el-radio-group
        v-model="statusFilter"
        class="my-reservations-page__tabs"
        @change="loadReservations"
      >
        <el-radio-button label="">全部</el-radio-button>
        <el-radio-button
          v-for="(cfg, key) in RESERVATION_STATUS_MAP"
          :key="key"
          :label="key"
        >
          {{ cfg.text }}
        </el-radio-button>
      </el-radio-group>

      <!-- Search -->
      <AppSearchInput
        v-model="searchText"
        placeholder="搜索会议主题"
        class="my-reservations-page__search"
      />
    </div>

    <!-- Loading -->
    <AppLoadingSkeleton
      v-if="loading"
      variant="table"
      :count="5"
      :columns="7"
    />

    <!-- Empty -->
    <AppEmptyState
      v-else-if="filteredReservations.length === 0"
      title="暂无预约记录"
      description="您还没有提交任何会议预约"
      icon="Calendar"
      action-text="去预约"
      @action="goToReserve"
    />

    <!-- Desktop table -->
    <el-table
      v-else-if="isDesktop"
      :data="filteredReservations"
      class="my-reservations-page__table"
      stripe
    >
      <el-table-column prop="title" label="会议主题" min-width="160" show-overflow-tooltip />
      <el-table-column prop="roomName" label="会议室" width="140" show-overflow-tooltip />
      <el-table-column label="时间" width="320">
        <template #default="{ row }">
          <div class="time-cell">
            <span>{{ formatDateTime(row.startTime) }}</span>
            <span class="time-cell__sep">~</span>
            <span>{{ formatDateTime(row.endTime) }}</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="attendeeCount" label="参会人数" width="100" align="center" />
      <el-table-column label="状态" width="100" align="center">
        <template #default="{ row }">
          <AppStatusTag :status="row.status" />
        </template>
      </el-table-column>
      <el-table-column label="审核备注" width="160" show-overflow-tooltip>
        <template #default="{ row }">
          <span v-if="row.auditRemark" class="audit-remark">{{ row.auditRemark }}</span>
          <span v-else class="audit-remark--empty">-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="100" align="center" fixed="right">
        <template #default="{ row }">
          <el-button
            v-if="row.status === 0"
            type="danger"
            size="small"
            @click="cancelReservation(row)"
          >
            取消
          </el-button>
          <span v-else class="action-empty">-</span>
        </template>
      </el-table-column>
    </el-table>

    <!-- Mobile cards -->
    <div v-else class="my-reservations-page__cards">
      <div
        v-for="item in filteredReservations"
        :key="item.id"
        class="reservation-card"
      >
        <div class="reservation-card__header">
          <h4 class="reservation-card__title">{{ item.title }}</h4>
          <AppStatusTag :status="item.status" />
        </div>
        <div class="reservation-card__body">
          <div class="reservation-card__row">
            <el-icon><Location /></el-icon>
            <span>{{ item.roomName }}</span>
          </div>
          <div class="reservation-card__row">
            <el-icon><Timer /></el-icon>
            <span>{{ formatDateTime(item.startTime) }} ~ {{ formatDateTime(item.endTime) }}</span>
          </div>
          <div class="reservation-card__row">
            <el-icon><User /></el-icon>
            <span>{{ item.attendeeCount }}人</span>
          </div>
          <div v-if="item.auditRemark" class="reservation-card__row reservation-card__remark">
            <span class="remark-label">审核备注：</span>
            <span>{{ item.auditRemark }}</span>
          </div>
        </div>
        <div v-if="item.status === 0" class="reservation-card__actions">
          <el-button type="danger" size="small" @click="cancelReservation(item)">
            取消预约
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Location, Timer, User } from '@element-plus/icons-vue'
import { RESERVATION_STATUS_MAP } from '../utils/constants'
import { formatDateTime } from '../utils/helpers'
import AppPageHeader from '../components/common/AppPageHeader.vue'
import AppSearchInput from '../components/common/AppSearchInput.vue'
import AppLoadingSkeleton from '../components/common/AppLoadingSkeleton.vue'
import AppEmptyState from '../components/common/AppEmptyState.vue'
import AppStatusTag from '../components/common/AppStatusTag.vue'

const router = useRouter()
const userStore = useUserStore()

const reservations = ref([])
const loading = ref(true)
const statusFilter = ref('')
const searchText = ref('')
const windowWidth = ref(window.innerWidth)

const isDesktop = computed(() => windowWidth.value > 768)

const filteredReservations = computed(() => {
  let result = reservations.value

  // Status filter (numeric compare since radio-group values are strings)
  if (statusFilter.value !== '') {
    const numStatus = Number(statusFilter.value)
    result = result.filter((r) => r.status === numStatus)
  }

  // Search by title
  if (searchText.value) {
    const q = searchText.value.toLowerCase()
    result = result.filter((r) => r.title && r.title.toLowerCase().includes(q))
  }

  return result
})

function onResize() {
  windowWidth.value = window.innerWidth
}

function goToReserve() {
  router.push('/room-list')
}

async function loadReservations() {
  loading.value = true
  try {
    const data = await api.get('/reservation/my', {
      params: { userId: userStore.user.id }
    })
    reservations.value = Array.isArray(data) ? data : []
  } catch (err) {
    console.error('加载预约记录失败:', err)
  } finally {
    loading.value = false
  }
}

async function cancelReservation(row) {
  try {
    await ElMessageBox.confirm('确定要取消这个预约吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    await api.post('/reservation/cancel', {
      id: row.id,
      userId: userStore.user.id
    })

    ElMessage.success('预约已取消')
    loadReservations()
  } catch (err) {
    // 'cancel' or 'close' means user dismissed the dialog
    if (err && (err === 'cancel' || err === 'close')) return
    console.error('取消预约失败:', err)
  }
}

onMounted(() => {
  loadReservations()
  window.addEventListener('resize', onResize)
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
})
</script>

<style scoped>
.my-reservations-page {
  padding: var(--space-6);
  max-width: var(--content-max-width);
  margin: 0 auto;
}

.my-reservations-page__filters {
  display: flex;
  flex-wrap: wrap;
  align-items: center;
  gap: var(--space-4);
  margin-bottom: var(--space-6);
}

.my-reservations-page__tabs {
  flex-shrink: 0;
}

.my-reservations-page__search {
  flex: 1;
  min-width: 200px;
  max-width: 320px;
}

/* Table */
.my-reservations-page__table {
  width: 100%;
}

.time-cell {
  display: flex;
  align-items: center;
  gap: var(--space-1);
  font-size: var(--font-size-sm);
}

.time-cell__sep {
  color: var(--color-text-placeholder);
}

.audit-remark {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.audit-remark--empty {
  color: var(--color-text-placeholder);
}

.action-empty {
  color: var(--color-text-placeholder);
}

/* Mobile cards */
.my-reservations-page__cards {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}

.reservation-card {
  background: var(--color-bg-white);
  border: 1px solid var(--color-border);
  border-radius: var(--radius-lg);
  overflow: hidden;
}

.reservation-card__header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: var(--space-4);
  border-bottom: 1px solid var(--color-border-light);
}

.reservation-card__title {
  font-size: var(--font-size-base);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
  flex: 1;
  min-width: 0;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-right: var(--space-3);
}

.reservation-card__body {
  padding: var(--space-3) var(--space-4);
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.reservation-card__row {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.reservation-card__remark {
  align-items: flex-start;
}

.remark-label {
  flex-shrink: 0;
  color: var(--color-text-secondary);
}

.reservation-card__actions {
  padding: var(--space-3) var(--space-4);
  border-top: 1px solid var(--color-border-light);
  display: flex;
  justify-content: flex-end;
}

@media (max-width: 768px) {
  .my-reservations-page__filters {
    flex-direction: column;
    align-items: stretch;
  }

  .my-reservations-page__tabs {
    display: flex;
    flex-wrap: nowrap;
    overflow-x: auto;
  }

  .my-reservations-page__search {
    max-width: none;
  }
}
</style>
