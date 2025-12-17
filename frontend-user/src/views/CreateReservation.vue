<template>
  <div class="create-reservation">
    <h2>预约会议室</h2>
    
    <el-card>
      <el-form :model="reservationForm" :rules="rules" ref="reservationFormRef" label-width="100px">
        <el-form-item label="会议室" prop="roomId">
          <el-select 
            v-model="reservationForm.roomId" 
            placeholder="请选择会议室" 
            style="width: 100%" 
            @change="onRoomChange"
            filterable
            :filter-method="filterRooms"
          >
            <el-option
              v-for="room in filteredRooms"
              :key="room.id"
              :label="`${room.roomName} (容量: ${room.capacity}人)`"
              :value="room.id"
            />
          </el-select>
        </el-form-item>
        
        <el-form-item label="会议主题" prop="title">
          <el-input v-model="reservationForm.title" placeholder="请输入会议主题" />
        </el-form-item>
        
        <el-form-item label="会议描述" prop="description">
          <el-input
            v-model="reservationForm.description"
            type="textarea"
            :rows="3"
            placeholder="请输入会议描述"
          />
        </el-form-item>
        
        <el-form-item label="开始时间" prop="startTime">
          <el-date-picker
            v-model="reservationForm.startTime"
            type="datetime"
            placeholder="选择开始时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="结束时间" prop="endTime">
          <el-date-picker
            v-model="reservationForm.endTime"
            type="datetime"
            placeholder="选择结束时间"
            style="width: 100%"
          />
        </el-form-item>
        
        <el-form-item label="参会人数" prop="attendeeCount">
          <el-input-number
            v-model="reservationForm.attendeeCount"
            :min="1"
            :max="10000"
            style="width: 100%"
            @change="onAttendeeCountChange"
          />
          <div v-if="showCapacityWarning" style="color: #e6a23c; font-size: 12px; margin-top: 5px;">
            <el-icon><Warning /></el-icon>
            注意：选择的参会人数超过会议室容量限制（最大容量：{{ selectedRoomCapacity }}人）
          </div>
        </el-form-item>
        
        <el-form-item>
          <el-button type="primary" @click="handleSubmit" :loading="loading">
            提交预约
          </el-button>
          <el-button @click="goBack">返回</el-button>
        </el-form-item>
      </el-form>
    </el-card>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import { Warning } from '@element-plus/icons-vue'

export default {
  name: 'CreateReservation',
  setup() {
    const router = useRouter()
    const route = useRoute()
    const userStore = useUserStore()
    const reservationFormRef = ref()
    const loading = ref(false)
    const rooms = ref([])
    const selectedRoomCapacity = ref(null)
    const searchQuery = ref('')
    
    const reservationForm = reactive({
      roomId: null,
      title: '',
      description: '',
      startTime: null,
      endTime: null,
      attendeeCount: 1
    })
    
    const filteredRooms = computed(() => {
      if (!searchQuery.value) {
        return rooms.value
      }
      const query = searchQuery.value.toLowerCase()
      return rooms.value.filter(room => 
        room.roomName.toLowerCase().includes(query)
      )
    })
    
    const filterRooms = (query) => {
      searchQuery.value = query
    }
    
    const showCapacityWarning = computed(() => {
      // 确保会议室已选择且参会人数超过容量
      return selectedRoomCapacity.value !== null && 
             reservationForm.attendeeCount > selectedRoomCapacity.value
    })
    
    const rules = {
      roomId: [
        { required: true, message: '请选择会议室', trigger: 'change' }
      ],
      title: [
        { required: true, message: '请输入会议主题', trigger: 'blur' }
      ],
      startTime: [
        { required: true, message: '请选择开始时间', trigger: 'change' }
      ],
      endTime: [
        { required: true, message: '请选择结束时间', trigger: 'change' }
      ],
      attendeeCount: [
        { required: true, message: '请输入参会人数', trigger: 'blur' },
        { 
          validator: (rule, value, callback) => {
            if (selectedRoomCapacity.value && value > selectedRoomCapacity.value) {
              callback(new Error(`参会人数不能超过会议室容量限制（${selectedRoomCapacity.value}人）`))
            } else {
              callback()
            }
          },
          trigger: 'change'
        }
      ]
    }
    
    const onRoomChange = (roomId) => {
      console.log('会议室选择变化 - 房间ID:', roomId) // 调试日志
      console.log('当前会议室列表:', rooms.value) // 调试日志
      
      const selectedRoom = rooms.value.find(room => room.id === roomId)
      console.log('找到的会议室:', selectedRoom) // 调试日志
      
      if (selectedRoom) {
        selectedRoomCapacity.value = selectedRoom.capacity
        console.log('会议室容量设置:', selectedRoomCapacity.value) // 调试日志
        
        // 如果当前参会人数超过新选择的会议室容量，仅显示警告，不自动调整
        if (reservationForm.attendeeCount > selectedRoomCapacity.value) {
          ElMessage.warning(`当前参会人数（${reservationForm.attendeeCount}人）超过会议室容量（${selectedRoomCapacity.value}人），请手动调整`)
        }
      } else {
        selectedRoomCapacity.value = null
        console.log('未找到会议室，容量设置为null') // 调试日志
      }
    }
    
    const onAttendeeCountChange = (value) => {
      console.log('参会人数变化:', { value, capacity: selectedRoomCapacity.value }) // 调试日志
      
      if (selectedRoomCapacity.value && value > selectedRoomCapacity.value) {
        ElMessage.warning(`注意：参会人数超过会议室容量限制（最大容量：${selectedRoomCapacity.value}人）`)
      }
    }
    
    const loadRooms = async () => {
      try {
        const response = await api.get('/room/list')
        console.log('会议室列表响应:', response) // 调试日志
        if (response.code === 200) {
          rooms.value = response.data
          console.log('加载的会议室列表:', rooms.value) // 调试日志
          
          // 会议室列表加载完成后，再处理URL参数
          if (route.query.roomId) {
            const roomId = parseInt(route.query.roomId)
            reservationForm.roomId = roomId
            // 触发会议室选择事件
            onRoomChange(roomId)
          }
        } else {
          ElMessage.error('加载会议室列表失败: ' + response.message)
        }
      } catch (error) {
        console.error('加载会议室列表错误:', error) // 调试日志
        ElMessage.error('加载会议室列表失败')
      }
    }
    
    onMounted(() => {
      loadRooms()
    })
    
    const handleSubmit = async () => {
      if (!reservationFormRef.value) return
      
      // 检查用户是否登录
      if (!userStore.user || !userStore.user.id) {
        ElMessage.error('请先登录')
        router.push('/login')
        return
      }
      
      // 严格检查：必须先选择会议室
      if (!reservationForm.roomId) {
        ElMessage.error('请先选择会议室')
        return
      }
      
      // 重新获取当前选择的会议室信息，确保容量数据是最新的
      const currentSelectedRoom = rooms.value.find(room => room.id === reservationForm.roomId)
      const currentCapacity = currentSelectedRoom ? currentSelectedRoom.capacity : null
      
      console.log('提交前容量检查:', {
        roomId: reservationForm.roomId,
        attendeeCount: reservationForm.attendeeCount,
        currentCapacity: currentCapacity,
        selectedRoomCapacity: selectedRoomCapacity.value
      }) // 调试日志
      
      // 严格检查：参会人数是否超过容量限制
      if (currentCapacity !== null && reservationForm.attendeeCount > currentCapacity) {
        ElMessage.error(`参会人数超过会议室容量限制（最大容量：${currentCapacity}人），无法提交预约`)
        return
      }
      
      // 双重检查：使用之前设置的容量值
      if (selectedRoomCapacity.value !== null && reservationForm.attendeeCount > selectedRoomCapacity.value) {
        ElMessage.error(`参会人数超过会议室容量限制（最大容量：${selectedRoomCapacity.value}人），无法提交预约`)
        return
      }
      
      await reservationFormRef.value.validate(async (valid) => {
        if (valid) {
          loading.value = true
          try {
            // 修复时区问题：将时间加上8小时
            const adjustTimezone = (date) => {
              if (!date) return null
              // 加上8小时（8 * 60 * 60 * 1000 毫秒）
              const adjustedDate = new Date(date.getTime() + 8 * 60 * 60 * 1000)
              return adjustedDate.toISOString()
            }
            
            const formData = {
              ...reservationForm,
              userId: userStore.user.id,
              startTime: adjustTimezone(reservationForm.startTime),
              endTime: adjustTimezone(reservationForm.endTime)
            }
            
            console.log('提交预约数据:', formData) // 调试日志
            
            const response = await api.post('/reservation/create', formData)
            console.log('预约响应:', response) // 调试日志
            
            if (response.code === 200) {
              ElMessage.success('预约提交成功，等待审核')
              router.push('/my-reservations')
            } else {
              ElMessage.error(response.message || '预约提交失败')
            }
          } catch (error) {
            console.error('预约提交错误:', error) // 调试日志
            ElMessage.error(error.message || '预约提交失败')
          } finally {
            loading.value = false
          }
        }
      })
    }
    
    const goBack = () => {
      router.back()
    }
    
    onMounted(() => {
      loadRooms()
    })
    
    return {
      reservationFormRef,
      loading,
      rooms,
      reservationForm,
      rules,
      selectedRoomCapacity,
      showCapacityWarning,
      filteredRooms,
      filterRooms,
      onRoomChange,
      onAttendeeCountChange,
      handleSubmit,
      goBack
    }
  }
}
</script>

<style scoped>
.create-reservation {
  padding-top: 30px;
  padding-left: 30px;
  padding-right: 30px;
}

.create-reservation h2 {
  margin-bottom: 0;
  color: #333;
}

.create-reservation .el-card {
  margin-top: 20px;
}
</style>