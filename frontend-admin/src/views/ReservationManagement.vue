<template>
  <div class="reservation-management">
    <div class="header">
      <h2>预约管理</h2>
      <div class="header-actions">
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
          filterable
          clearable
          placeholder="按会议室筛选"
          style="width: 200px; margin-right: 10px;"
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
          placeholder="搜索会议主题、预约人、描述"
          style="width: 250px;"
          clearable
        >
          <template #prefix>
            <el-icon><search /></el-icon>
          </template>
        </el-input>
      </div>
    </div>
    
    <el-table :data="filteredReservations" style="width: 100%">
      <el-table-column prop="title" label="会议主题" />
      <el-table-column prop="roomName" label="会议室" />
      <el-table-column prop="userName" label="预约人" />
      <el-table-column prop="description" label="会议描述" width="200">
        <template #default="scope">
          <span v-if="scope.row.description" :title="scope.row.description" class="description-text">
            {{ scope.row.description.length > 30 ? scope.row.description.substring(0, 30) + '...' : scope.row.description }}
          </span>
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
      <el-table-column prop="auditRemark" label="审核备注" width="200">
        <template #default="scope">
          <span v-if="scope.row.auditRemark" :title="scope.row.auditRemark" class="remark-text">
            {{ scope.row.auditRemark.length > 30 ? scope.row.auditRemark.substring(0, 30) + '...' : scope.row.auditRemark }}
          </span>
          <span v-else style="color: #999;">-</span>
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button
            v-if="scope.row.status === 0"
            type="success"
            size="small"
            @click="auditReservation(scope.row, 1)"
          >
            通过
          </el-button>
          <el-button
            v-if="scope.row.status === 0"
            type="danger"
            size="small"
            @click="auditReservation(scope.row, 2)"
          >
            拒绝
          </el-button>
          <span v-if="scope.row.status !== 0">-</span>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 审核对话框 -->
    <el-dialog
      title="审核预约"
      v-model="auditDialogVisible"
      width="600px"
    >
      <el-form :model="auditForm" ref="auditFormRef" label-width="100px">
        <el-form-item label="会议主题">
          <span>{{ currentReservation?.title }}</span>
        </el-form-item>
        <el-form-item label="会议描述">
          <span v-if="currentReservation?.description" style="color: #666; line-height: 1.5;">
            {{ currentReservation.description }}
          </span>
          <span v-else style="color: #999;">-</span>
        </el-form-item>
        <el-form-item label="预约人">
          <span>{{ currentReservation?.userName }}</span>
        </el-form-item>
        <el-form-item label="会议室">
          <span>{{ currentReservation?.roomName }}</span>
        </el-form-item>
        <el-form-item label="时间">
          <span>{{ formatDateTime(currentReservation?.startTime) }} - {{ formatDateTime(currentReservation?.endTime) }}</span>
        </el-form-item>
        <el-form-item label="参会人数">
          <span>{{ currentReservation?.attendeeCount || 1 }}人</span>
        </el-form-item>
        <el-form-item label="审核结果" prop="status">
          <el-radio-group v-model="auditForm.status">
            <el-radio :label="1">通过</el-radio>
            <el-radio :label="2">拒绝</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="审核备注" prop="remark">
          <el-input
            v-model="auditForm.remark"
            type="textarea"
            :rows="3"
            placeholder="请输入审核备注（可选）"
          />
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="auditDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleAudit" :loading="loading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import { Search } from '@element-plus/icons-vue'

export default {
  name: 'ReservationManagement',
  setup() {
    const reservations = ref([])
    const availableRooms = ref([])
    const roomFilter = ref('')
    const statusFilter = ref('')
    const searchText = ref('')
    const auditDialogVisible = ref(false)
    const loading = ref(false)
    const auditFormRef = ref()
    const currentReservation = ref(null)
    
    const auditForm = reactive({
      status: 1,
      remark: ''
    })
    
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
          (reservation.userName && reservation.userName.toLowerCase().includes(search)) ||
          (reservation.description && reservation.description.toLowerCase().includes(search)) ||
          (reservation.roomName && reservation.roomName.toLowerCase().includes(search))
        )
      }
      
      return filtered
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
    
    const formatDateTime = (dateTime) => {
      return new Date(dateTime).toLocaleString('zh-CN')
    }
    
    const loadReservations = async () => {
      try {
        console.log('正在加载预约列表...') // 调试日志
        const response = await api.get('/reservation/all')
        console.log('预约列表响应:', response) // 调试日志
        
        if (response.code === 200) {
          reservations.value = response.data
          console.log('预约数据:', reservations.value) // 调试日志
          ElMessage.success(`加载了 ${response.data.length} 条预约记录`)
        } else {
          ElMessage.error(response.message || '加载预约列表失败')
        }
      } catch (error) {
        console.error('加载预约列表错误:', error) // 调试日志
        ElMessage.error(error.message || '加载预约列表失败')
      }
    }
    
    const loadAvailableRooms = async () => {
      try {
        const response = await api.get('/room/all')
        if (response.code === 200) {
          availableRooms.value = response.data
          console.log('可用会议室列表:', availableRooms.value) // 调试日志
        }
      } catch (error) {
        console.error('加载会议室列表错误:', error) // 调试日志
        ElMessage.error('加载会议室列表失败')
      }
    }
    
    const auditReservation = (reservation, status) => {
      currentReservation.value = reservation
      auditForm.status = status
      auditForm.remark = reservation.auditRemark || ''
      auditDialogVisible.value = true
    }
    
    const handleAudit = async () => {
      loading.value = true
      try {
        const response = await api.post('/reservation/audit', {
          id: currentReservation.value.id,
          status: auditForm.status,
          remark: auditForm.remark
        })
        
        if (response.code === 200) {
          ElMessage.success('审核完成')
          auditDialogVisible.value = false
          loadReservations()
        } else {
          ElMessage.error(response.message)
        }
      } catch (error) {
        ElMessage.error('审核失败')
      } finally {
        loading.value = false
      }
    }
    
    onMounted(() => {
      loadReservations()
      loadAvailableRooms()
    })
    
    return {
      reservations,
      availableRooms,
      roomFilter,
      statusFilter,
      searchText,
      filteredReservations,
      auditDialogVisible,
      loading,
      auditFormRef,
      currentReservation,
      auditForm,
      getStatusType,
      getStatusText,
      formatDateTime,
      auditReservation,
      handleAudit
    }
  }
}
</script>

<style scoped>
.reservation-management h2 {
  margin-bottom: 20px;
  color: #333;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  align-items: center;
}

.description-text,
.remark-text {
  cursor: help;
  line-height: 1.4;
}
</style>