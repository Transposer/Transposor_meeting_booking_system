<template>
  <div class="my-reservations">
    <div class="page-header">
      <h2>我的预约</h2>
      <el-button type="primary" @click="goHome">返回主页</el-button>
    </div>
    
    <!-- 筛选区域 -->
    <div class="filter-section">
      <!-- 状态筛选 -->
      <el-select
        v-model="statusFilter"
        placeholder="按状态筛选"
        style="width: 120px; margin-right: 10px;"
        clearable
      >
        <el-option label="所有状态" value="" />
        <el-option label="待审核" :value="0" />
        <el-option label="已通过" :value="1" />
        <el-option label="已拒绝" :value="2" />
        <el-option label="已取消" :value="3" />
      </el-select>
      
      <!-- 会议室筛选 -->
      <el-select
        v-model="roomFilter"
        placeholder="按会议室筛选"
        style="width: 180px; margin-right: 10px;"
        clearable
        filterable
      >
        <el-option label="所有会议室" value="" />
        <el-option
          v-for="room in availableRooms"
          :key="room.id"
          :label="room.roomName"
          :value="room.id"
        />
      </el-select>
      
      <!-- 搜索框 -->
      <el-input
        v-model="searchText"
        placeholder="搜索会议主题、描述"
        style="width: 250px;"
        clearable
      >
        <template #prefix>
          <el-icon><search /></el-icon>
        </template>
      </el-input>
    </div>
    
    <el-table :data="filteredReservations" style="width: 100%">
      <el-table-column prop="title" label="会议主题" />
      <el-table-column prop="roomName" label="会议室" />
      <el-table-column prop="description" label="会议描述" width="200">
        <template #default="scope">
          <span v-if="scope.row.description">{{ scope.row.description }}</span>
          <span v-else style="color: #999;">-</span>
        </template>
      </el-table-column>
      <el-table-column prop="startTime" label="开始时间">
        <template #default="scope">
          {{ formatDateTime(scope.row.startTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="endTime" label="结束时间">
        <template #default="scope">
          {{ formatDateTime(scope.row.endTime) }}
        </template>
      </el-table-column>
      <el-table-column prop="attendeeCount" label="参会人数" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="getStatusType(scope.row.status)">
            {{ getStatusText(scope.row.status) }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="auditRemark" label="审核备注">
        <template #default="scope">
          <span v-if="scope.row.auditRemark">{{ scope.row.auditRemark }}</span>
          <span v-else style="color: #999;">-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === 0"
            type="danger"
            size="small"
            @click="cancelReservation(scope.row)"
          >
            取消
          </el-button>
          <span v-else>-</span>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

export default {
  name: 'MyReservations',
  setup() {
    const router = useRouter()
    const userStore = useUserStore()
    const reservations = ref([])
    const availableRooms = ref([])
    const statusFilter = ref('')
    const roomFilter = ref('')
    const searchText = ref('')
    
    // 计算属性：综合筛选预约
    const filteredReservations = computed(() => {
      let filtered = reservations.value
      
      // 状态筛选
      if (statusFilter.value !== '') {
        filtered = filtered.filter(reservation => 
          reservation.status === statusFilter.value
        )
      }
      
      // 会议室筛选
      if (roomFilter.value) {
        filtered = filtered.filter(reservation => 
          reservation.roomId === roomFilter.value
        )
      }
      
      // 搜索筛选
      if (searchText.value) {
        const search = searchText.value.toLowerCase()
        filtered = filtered.filter(reservation => 
          (reservation.title && reservation.title.toLowerCase().includes(search)) ||
          (reservation.description && reservation.description.toLowerCase().includes(search))
        )
      }
      
      return filtered
    })
    
    const goHome = () => {
      router.push('/')
    }
    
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
    
    const formatDateTime = (dateTime) => {
      return new Date(dateTime).toLocaleString('zh-CN')
    }
    
    const loadReservations = async () => {
      try {
        console.log('正在加载我的预约列表...') // 调试日志
        const response = await api.get('/reservation/my', {
          params: { userId: userStore.user.id }
        })
        console.log('我的预约响应:', response) // 调试日志
        
        if (response.code === 200) {
          reservations.value = response.data
          console.log('我的预约数据:', reservations.value) // 调试日志
        }
      } catch (error) {
        ElMessage.error('加载预约记录失败')
        console.error('Error loading reservations:', error)
      }
    }
    
    const loadAvailableRooms = async () => {
      try {
        const response = await api.get('/room/all')
        if (response.code === 200) {
          availableRooms.value = response.data
          console.log('可用会议室列表:', availableRooms.value)
        }
      } catch (error) {
        console.error('加载会议室列表错误:', error)
        ElMessage.error('加载会议室列表失败')
      }
    }
    
    const cancelReservation = async (reservation) => {
      try {
        await ElMessageBox.confirm('确定要取消这个预约吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await api.post('/reservation/cancel', {
          id: reservation.id,
          userId: userStore.user.id
        })
        
        if (response.code === 200) {
          ElMessage.success('预约已取消')
          loadReservations()
        } else {
          ElMessage.error(response.message)
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('取消预约失败')
        }
      }
    }
    
    onMounted(() => {
      loadReservations()
      loadAvailableRooms()
    })
    
    return {
      reservations,
      availableRooms,
      statusFilter,
      roomFilter,
      searchText,
      filteredReservations,
      getStatusType,
      getStatusText,
      formatDateTime,
      cancelReservation,
      goHome
    }
  }
}
</script>

<style scoped>
.my-reservations {
  padding-top: 30px;
  padding-left: 30px;
  padding-right: 30px;
}

.my-reservations h2 {
  margin-bottom: 0;
  color: #333;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.filter-section {
  display: flex;
  align-items: center;
  margin-bottom: 20px;
}
</style>