<template>
  <div class="dashboard">
    <h2>仪表盘</h2>
    
    <el-row :gutter="20" class="stats-row">
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="40" color="#409EFF"><OfficeBuilding /></el-icon>
            </div>
            <div class="stat-info">
              <h3>{{ stats.totalRooms }}</h3>
              <p>会议室总数</p>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="40" color="#67C23A"><Calendar /></el-icon>
            </div>
            <div class="stat-info">
              <h3>{{ stats.totalReservations }}</h3>
              <p>预约总数</p>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="40" color="#E6A23C"><Clock /></el-icon>
            </div>
            <div class="stat-info">
              <h3>{{ stats.pendingReservations }}</h3>
              <p>待审核预约</p>
            </div>
          </div>
        </el-card>
      </el-col>
      
      <el-col :span="6">
        <el-card class="stat-card">
          <div class="stat-content">
            <div class="stat-icon">
              <el-icon size="40" color="#F56C6C"><User /></el-icon>
            </div>
            <div class="stat-info">
              <h3>{{ stats.totalUsers }}</h3>
              <p>用户总数</p>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <el-row :gutter="20" class="content-row">
      <el-col :span="24">
        <el-card>
          <template #header>
            <span>最近预约</span>
          </template>
          <el-table :data="recentReservations" style="width: 100%">
            <el-table-column prop="title" label="会议主题" />
            <el-table-column prop="roomName" label="会议室" />
            <el-table-column prop="startTime" label="开始时间" />
            <el-table-column prop="status" label="状态">
              <template #default="scope">
                <el-tag :type="getStatusType(scope.row.status)">
                  {{ getStatusText(scope.row.status) }}
                </el-tag>
              </template>
            </el-table-column>
          </el-table>
        </el-card>
      </el-col>
    </el-row>

    <el-row :gutter="20" class="content-row">
      <el-col :span="24">
        <el-card>
          <template #header>
            <div class="card-header">
              <span>会议室预约状态统计</span>
              <div class="filter-container">
                <el-select
                  v-model="selectedRoom"
                  placeholder="选择会议室"
                  clearable
                  filterable
                  style="width: 200px"
                >
                  <el-option
                    label="所有会议室"
                    value=""
                  />
                  <el-option
                    v-for="room in uniqueRoomNames"
                    :key="room"
                    :label="room"
                    :value="room"
                  />
                </el-select>
              </div>
            </div>
          </template>
          <div class="room-usage">
            <div 
              v-for="(room, index) in filteredRooms" 
              :key="room.id" 
              class="usage-item"
            >
              <!-- 会议室分隔线（除第一个外） -->
              <div class="room-separator" v-if="index > 0"></div>
              
              <div class="room-header">
                <div class="room-title-container">
                  <div class="room-name-container">
                    <span class="room-name">{{ room.roomName }}</span>
                    <el-tag 
                      :type="room.status === 1 ? 'success' : 'danger'" 
                      size="small"
                      class="room-status-tag"
                    >
                      {{ room.status === 1 ? '启用' : '禁用' }}
                    </el-tag>
                  </div>
                  <span class="room-stats">{{ room.reservationCount }}次预约</span>
                </div>
              </div>
              
              <!-- 预约状态统计区域 -->
              <div class="status-container">
                <!-- 已通过预约 -->
                <div class="status-item" v-if="room.approvedPercentage > 0">
                  <div class="status-info">
                    <span class="status-label">已通过：</span>
                    <span class="status-value">{{ room.approvedPercentage }}%</span>
                  </div>
                  <el-progress :percentage="room.approvedPercentage" :show-text="false" color="#67C23A" />
                </div>
                
                <!-- 已拒绝预约 -->
                <div class="status-item" v-if="room.rejectedPercentage > 0">
                  <div class="status-info">
                    <span class="status-label">已拒绝：</span>
                    <span class="status-value">{{ room.rejectedPercentage }}%</span>
                  </div>
                  <el-progress :percentage="room.rejectedPercentage" :show-text="false" color="#F56C6C" />
                </div>
                
                <!-- 已取消预约 -->
                <div class="status-item" v-if="room.cancelledPercentage > 0">
                  <div class="status-info">
                    <span class="status-label">已取消：</span>
                    <span class="status-value">{{ room.cancelledPercentage }}%</span>
                  </div>
                  <el-progress :percentage="room.cancelledPercentage" :show-text="false" color="#909399" />
                </div>
                
                <!-- 待审核预约 -->
                <div class="status-item" v-if="room.pendingPercentage > 0">
                  <div class="status-info">
                    <span class="status-label">待审核：</span>
                    <span class="status-value">{{ room.pendingPercentage }}%</span>
                  </div>
                  <el-progress :percentage="room.pendingPercentage" :show-text="false" color="#E6A23C" />
                </div>
                
                <!-- 无预约时显示提示 -->
                <div class="no-reservation" v-if="room.reservationCount === 0">
                  <span class="no-reservation-text">暂无预约记录</span>
                </div>
              </div>
            </div>
            
            <!-- 空状态提示 -->
            <div class="empty-state" v-if="filteredRooms.length === 0">
              <el-empty description="暂无会议室数据" />
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import { OfficeBuilding, Calendar, Clock, User } from '@element-plus/icons-vue'

export default {
  name: 'Dashboard',
  components: {
    OfficeBuilding,
    Calendar, 
    Clock,
    User
  },
  setup() {
    const stats = reactive({
      totalRooms: 0,
      totalReservations: 0,
      pendingReservations: 0,
      totalUsers: 0
    })
    
    const recentReservations = ref([])
    const roomUsage = ref([])
    const selectedRoom = ref('')
    
    // 获取唯一的会议室名称列表
    const uniqueRoomNames = computed(() => {
      const names = roomUsage.value.map(room => room.roomName)
      return [...new Set(names)].sort()
    })
    
    // 添加筛选后的会议室列表计算属性
    const filteredRooms = computed(() => {
      if (!selectedRoom.value) {
        return roomUsage.value
      }
      
      return roomUsage.value.filter(room => room.roomName === selectedRoom.value)
    })
    
    const getStatusType = (status) => {
      const typeMap = {
        0: 'warning',
        1: 'success',
        2: 'danger',
        3: 'info'
      }
      return typeMap[status] || 'info'
    }
    
    const getStatusText = (status) => {
      const textMap = {
        0: '待审核',
        1: '已通过',
        2: '已拒绝',
        3: '已取消'
      }
      return textMap[status] || '未知'
    }
    
    const loadDashboardData = async () => {
      try {
        // 加载统计数据 - 使用 /api/room/all 获取所有会议室
        const [roomsRes, reservationsRes, usersRes] = await Promise.all([
          api.get('/room/all').catch(() => api.get('/room/list')), // 优先使用all接口，失败时回退到list接口
          api.get('/reservation/all'),
          api.get('/user/list')
        ])
        
        stats.totalRooms = roomsRes.data?.length || 0
        stats.totalReservations = reservationsRes.data?.length || 0
        stats.pendingReservations = reservationsRes.data?.filter(r => r.status === 0).length || 0
        stats.totalUsers = usersRes.data?.length || 0
        
        // 加载最近预约
        recentReservations.value = reservationsRes.data?.slice(0, 5) || []
        
        // 修改会议室使用情况的数据处理逻辑
        roomUsage.value = roomsRes.data?.map(room => {
          const roomReservations = reservationsRes.data?.filter(r => r.roomId === room.id) || []
          const reservationCount = roomReservations.length
          
          // 计算不同状态的预约数量
          const approvedCount = roomReservations.filter(r => r.status === 1).length
          const rejectedCount = roomReservations.filter(r => r.status === 2).length
          const cancelledCount = roomReservations.filter(r => r.status === 3).length
          const pendingCount = roomReservations.filter(r => r.status === 0).length
          
          // 计算百分比
          const calculatePercentage = (count) => {
            return reservationCount > 0 ? Math.round((count / reservationCount) * 100) : 0
          }
          
          return {
            id: room.id,
            roomName: room.roomName,
            status: room.status, // 添加会议室状态
            reservationCount: reservationCount,
            approvedPercentage: calculatePercentage(approvedCount),
            rejectedPercentage: calculatePercentage(rejectedCount),
            cancelledPercentage: calculatePercentage(cancelledCount),
            pendingPercentage: calculatePercentage(pendingCount)
          }
        }) || []
        
      } catch (error) {
        ElMessage.error('加载数据失败')
      }
    }
    
    onMounted(() => {
      loadDashboardData()
    })
    
    return {
      stats,
      recentReservations,
      roomUsage,
      selectedRoom,
      uniqueRoomNames,
      filteredRooms,
      getStatusType,
      getStatusText
    }
  }
}
</script>

<style scoped>
.dashboard h2 {
  margin-bottom: 20px;
  color: #333;
}

.stats-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
  transition: all 0.3s;
}

.stat-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.stat-content {
  display: flex;
  align-items: center;
  padding: 10px;
}

.stat-icon {
  margin-right: 15px;
}

.stat-info h3 {
  margin: 0 0 5px 0;
  font-size: 24px;
  color: #333;
}

.stat-info p {
  margin: 0;
  color: #666;
  font-size: 14px;
}

.content-row {
  margin-top: 20px;
}

/* 为最近预约和统计信息之间添加更大的间距 */
.content-row + .content-row {
  margin-top: 30px;
}

/* 添加卡片头部样式 */
.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.filter-container {
  display: flex;
  align-items: center;
}

.room-usage {
  padding: 0;
}

.usage-item {
  padding: 16px;
  margin-bottom: 0;
  border-radius: 0;
  background-color: #ffffff;
  border-bottom: 1px solid #f0f0f0;
}

.usage-item:last-child {
  border-bottom: none;
}

.room-separator {
  height: 1px;
  background: #e0e0e0;
  margin: 12px 0 16px 0;
}

.room-header {
  margin-bottom: 16px;
}

.room-title-container {
  display: flex;
  justify-content: space-between;
  align-items: center;
  flex-wrap: wrap;
  gap: 12px;
}

.room-name-container {
  display: flex;
  align-items: center;
  gap: 8px;
}

.room-name {
  font-weight: 600;
  font-size: 16px;
  color: #333;
}

.room-status-tag {
  font-size: 10px;
  padding: 2px 6px;
  font-weight: 500;
}

.room-stats {
  color: #666;
  font-size: 14px;
  font-weight: 500;
  background-color: #f5f5f5;
  padding: 4px 8px;
  border-radius: 4px;
}

.status-container {
  padding-left: 8px;
}

.status-item {
  margin-bottom: 12px;
  padding: 8px 0;
}

.status-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 6px;
}

.status-label {
  font-size: 13px;
  color: #666;
  font-weight: 500;
}

.status-value {
  font-size: 13px;
  font-weight: 600;
  color: #333;
}

.no-reservation {
  text-align: center;
  padding: 20px 0;
  color: #909399;
  font-size: 14px;
  border: 1px dashed #dcdfe6;
  border-radius: 4px;
  margin-top: 8px;
}

.no-reservation-text {
  font-style: italic;
}

.empty-state {
  padding: 40px 0;
  text-align: center;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .card-header {
    flex-direction: column;
    align-items: flex-start;
    gap: 10px;
  }
  
  .filter-container {
    width: 100%;
  }
  
  .filter-container .el-select {
    width: 100% !important;
  }
  
  .room-title-container {
    flex-direction: column;
    align-items: flex-start;
    gap: 8px;
  }
  
  .room-stats {
    align-self: flex-end;
  }
}
</style>