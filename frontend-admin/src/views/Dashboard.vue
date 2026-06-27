<template>
  <div class="dashboard">
    <!-- Stats cards -->
    <div class="stats-grid">
      <AppLoadingSkeleton v-if="loading" variant="stats" :count="4" />
      <template v-else>
        <AppStatCard
          icon="OfficeBuilding"
          :value="stats.totalRooms"
          label="会议室总数"
          color="primary"
        />
        <AppStatCard
          icon="Calendar"
          :value="stats.totalReservations"
          label="预约总数"
          color="success"
        />
        <AppStatCard
          icon="Clock"
          :value="stats.pendingReservations"
          label="待审核预约"
          color="warning"
        />
        <AppStatCard
          icon="User"
          :value="stats.totalUsers"
          label="用户总数"
          color="danger"
        />
      </template>
    </div>

    <!-- Recent reservations -->
    <AppCard title="最近预约" class="section-card">
      <AppLoadingSkeleton v-if="loading" variant="table" :count="5" :columns="5" />
      <div v-else class="table-wrapper">
        <el-table
          v-if="recentReservations.length > 0"
          :data="recentReservations"
          style="width: 100%"
          stripe
        >
          <el-table-column prop="title" label="会议主题" min-width="160" />
          <el-table-column prop="roomName" label="会议室" min-width="120" />
          <el-table-column prop="username" label="预约人" min-width="100" />
          <el-table-column label="时间" min-width="200">
            <template #default="scope">
              {{ formatDateTime(scope.row.startTime) }} ~ {{ formatTime(scope.row.endTime) }}
            </template>
          </el-table-column>
          <el-table-column label="状态" width="100">
            <template #default="scope">
              <AppStatusTag :status="scope.row.status" />
            </template>
          </el-table-column>
        </el-table>
        <el-empty v-else description="暂无预约记录" />
      </div>
    </AppCard>

    <!-- Room usage statistics -->
    <AppCard title="会议室使用统计" class="section-card">
      <template #header>
        <div class="card-header">
          <h3 class="app-card__title">会议室使用统计</h3>
          <el-select
            v-model="selectedRoom"
            placeholder="选择会议室"
            clearable
            filterable
            style="width: 200px"
            size="default"
          >
            <el-option label="所有会议室" value="" />
            <el-option
              v-for="room in uniqueRoomNames"
              :key="room"
              :label="room"
              :value="room"
            />
          </el-select>
        </div>
      </template>

      <AppLoadingSkeleton v-if="loading" variant="list" :count="3" />
      <div v-else class="room-usage">
        <div
          v-for="(room, index) in filteredRooms"
          :key="room.id"
          class="usage-item"
          :class="{ 'has-border': index > 0 }"
        >
          <div class="room-header">
            <div class="room-info">
              <span class="room-name">{{ room.roomName }}</span>
              <el-tag
                :type="room.status === 1 ? 'success' : 'danger'"
                size="small"
                effect="plain"
              >
                {{ room.status === 1 ? '已启用' : '已禁用' }}
              </el-tag>
            </div>
            <span class="room-count">{{ room.reservationCount }} 次预约</span>
          </div>

          <div class="status-bars">
            <div v-if="room.reservationCount === 0" class="empty-status">
              暂无预约记录
            </div>
            <template v-else>
              <div v-if="room.approvedPercentage > 0" class="bar-item">
                <div class="bar-label">
                  <span class="bar-text">已通过</span>
                  <span class="bar-value">{{ room.approvedPercentage }}%</span>
                </div>
                <el-progress
                  :percentage="room.approvedPercentage"
                  :show-text="false"
                  color="var(--color-success)"
                />
              </div>
              <div v-if="room.rejectedPercentage > 0" class="bar-item">
                <div class="bar-label">
                  <span class="bar-text">已拒绝</span>
                  <span class="bar-value">{{ room.rejectedPercentage }}%</span>
                </div>
                <el-progress
                  :percentage="room.rejectedPercentage"
                  :show-text="false"
                  color="var(--color-danger)"
                />
              </div>
              <div v-if="room.cancelledPercentage > 0" class="bar-item">
                <div class="bar-label">
                  <span class="bar-text">已取消</span>
                  <span class="bar-value">{{ room.cancelledPercentage }}%</span>
                </div>
                <el-progress
                  :percentage="room.cancelledPercentage"
                  :show-text="false"
                  color="var(--color-info)"
                />
              </div>
              <div v-if="room.pendingPercentage > 0" class="bar-item">
                <div class="bar-label">
                  <span class="bar-text">待审核</span>
                  <span class="bar-value">{{ room.pendingPercentage }}%</span>
                </div>
                <el-progress
                  :percentage="room.pendingPercentage"
                  :show-text="false"
                  color="var(--color-warning)"
                />
              </div>
            </template>
          </div>
        </div>

        <el-empty v-if="filteredRooms.length === 0" description="暂无会议室数据" />
      </div>
    </AppCard>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import { formatDateTime, formatTime } from '../utils/helpers'
import AppStatCard from '../components/common/AppStatCard.vue'
import AppCard from '../components/common/AppCard.vue'
import AppStatusTag from '../components/common/AppStatusTag.vue'
import AppLoadingSkeleton from '../components/common/AppLoadingSkeleton.vue'

const loading = ref(true)

const stats = reactive({
  totalRooms: 0,
  totalReservations: 0,
  pendingReservations: 0,
  totalUsers: 0
})

const recentReservations = ref([])
const roomUsage = ref([])
const selectedRoom = ref('')

const uniqueRoomNames = computed(() => {
  const names = roomUsage.value.map(r => r.roomName)
  return [...new Set(names)].sort()
})

const filteredRooms = computed(() => {
  if (!selectedRoom.value) return roomUsage.value
  return roomUsage.value.filter(r => r.roomName === selectedRoom.value)
})

onMounted(() => {
  loadDashboardData()
})

async function loadDashboardData() {
  loading.value = true
  try {
    const [roomsRes, reservationsRes, usersRes] = await Promise.all([
      api.get('/room/all').catch(() => api.get('/room/list')),
      api.get('/reservation/all'),
      api.get('/user/list')
    ])

    const rooms = roomsRes.data || []
    const reservations = reservationsRes.data || []
    const users = usersRes.data || []

    stats.totalRooms = rooms.length
    stats.totalReservations = reservations.length
    stats.pendingReservations = reservations.filter(r => r.status === 0).length
    stats.totalUsers = users.length

    // Recent 5 reservations
    recentReservations.value = reservations.slice(0, 5)

    // Room usage stats
    roomUsage.value = rooms.map(room => {
      const roomReservations = reservations.filter(r => r.roomId === room.id)
      const count = roomReservations.length

      const approvedCount = roomReservations.filter(r => r.status === 1).length
      const rejectedCount = roomReservations.filter(r => r.status === 2).length
      const cancelledCount = roomReservations.filter(r => r.status === 3).length
      const pendingCount = roomReservations.filter(r => r.status === 0).length

      const pct = (n) => count > 0 ? Math.round((n / count) * 100) : 0

      return {
        id: room.id,
        roomName: room.roomName,
        status: room.status,
        reservationCount: count,
        approvedPercentage: pct(approvedCount),
        rejectedPercentage: pct(rejectedCount),
        cancelledPercentage: pct(cancelledCount),
        pendingPercentage: pct(pendingCount)
      }
    })
  } catch (error) {
    ElMessage.error('加载数据失败')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.dashboard {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
}

.stats-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: var(--space-5);
}

.section-card {
  margin-top: 0;
}

/* Card header with filter */
.card-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  width: 100%;
  gap: var(--space-3);
}

.card-header h3 {
  margin: 0;
  white-space: nowrap;
}

/* Table wrapper for horizontal scroll */
.table-wrapper {
  overflow-x: auto;
}

/* Room usage */
.room-usage {
  display: flex;
  flex-direction: column;
}

.usage-item {
  padding: var(--space-5) 0;
}

.usage-item.has-border {
  border-top: 1px solid var(--color-border-light);
}

.room-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-4);
  flex-wrap: wrap;
  gap: var(--space-2);
}

.room-info {
  display: flex;
  align-items: center;
  gap: var(--space-2);
}

.room-name {
  font-weight: 600;
  font-size: var(--font-size-base);
  color: var(--color-text-primary);
}

.room-count {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  background: var(--color-info-light);
  padding: var(--space-1) var(--space-3);
  border-radius: var(--radius-full);
  font-weight: 500;
}

.status-bars {
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
  padding-left: var(--space-2);
}

.bar-item {
  display: flex;
  flex-direction: column;
  gap: var(--space-1);
}

.bar-label {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.bar-text {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  font-weight: 500;
}

.bar-value {
  font-size: var(--font-size-xs);
  font-weight: 600;
  color: var(--color-text-primary);
}

.empty-status {
  text-align: center;
  padding: var(--space-6);
  color: var(--color-text-placeholder);
  font-size: var(--font-size-sm);
  border: 1px dashed var(--color-border);
  border-radius: var(--radius-md);
}

/* Responsive */
@media (max-width: 1280px) {
  .stats-grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (max-width: 640px) {
  .stats-grid {
    grid-template-columns: 1fr;
  }

  .card-header {
    flex-direction: column;
    align-items: flex-start;
  }

  .card-header .el-select {
    width: 100% !important;
  }
}
</style>
