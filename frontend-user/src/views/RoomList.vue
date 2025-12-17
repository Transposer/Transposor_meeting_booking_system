<template>
  <div class="room-list">
    <div class="page-header">
      <h2>会议室列表</h2>
      <el-button type="primary" @click="goHome">返回主页</el-button>
    </div>
    
    <!-- 筛选区域 -->
    <div class="filter-section">
      <el-row :gutter="20" align="middle">
        <el-col :span="6">
          <el-input
            v-model="searchQuery"
            placeholder="搜索会议室名称、位置、设备"
            clearable
            @input="handleSearch"
            style="width: 100%"
          >
            <template #prefix>
              <el-icon><Search /></el-icon>
            </template>
          </el-input>
        </el-col>
        <el-col :span="4">
          <el-select
            v-model="roomNameFilter"
            placeholder="按会议室筛选"
            clearable
            filterable
            style="width: 100%"
            @change="handleRoomNameFilterChange"
          >
            <el-option label="所有会议室" value="" />
            <el-option
              v-for="room in uniqueRoomNames"
              :key="room"
              :label="room"
              :value="room"
            />
          </el-select>
        </el-col>
      </el-row>
    </div>
    
    <el-row :gutter="20">
      <el-col :span="8" v-for="room in filteredRooms" :key="room.id">
        <el-card class="room-card" @click="goToReservation(room)">
          <div class="room-content">
            <!-- 会议室图片 -->
            <div class="room-image-section">
              <div v-if="room.imageUrl" class="room-image">
                <el-image 
                  :src="room.imageUrl" 
                  :preview-src-list="[room.imageUrl]"
                  fit="cover"
                  style="width: 100%; height: 180px; border-radius: 4px;"
                >
                  <template #error>
                    <div class="image-error">
                      <el-icon><Picture /></el-icon>
                      <span>图片加载失败</span>
                    </div>
                  </template>
                </el-image>
              </div>
              <div v-else class="no-image">
                <el-icon><Picture /></el-icon>
                <span>暂无图片</span>
              </div>
            </div>
            
            <div class="room-info">
              <h3>{{ room.roomName }}</h3>
              <p class="location">{{ room.location }}</p>
              <p class="capacity">容量: {{ room.capacity }}人</p>
              <p class="equipment">{{ room.equipment }}</p>
              <el-tag 
                :type="room.status === 1 ? 'success' : 'danger'" 
                size="small"
                class="status-tag"
              >
                {{ room.status === 1 ? '启用' : '禁用' }}
              </el-tag>
              <el-button type="primary" size="small" class="reserve-btn">预约</el-button>
            </div>
          </div>
        </el-card>
      </el-col>
    </el-row>
    
    <!-- 无数据提示 -->
    <div v-if="filteredRooms.length === 0" class="no-data">
      <el-empty description="暂无符合条件的会议室" />
    </div>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import { Search, Picture } from '@element-plus/icons-vue'

export default {
  name: 'RoomList',
  components: {
    Search,
    Picture
  },
  setup() {
    const router = useRouter()
    const rooms = ref([])
    const searchQuery = ref('')
    const roomNameFilter = ref('')
    
    // 获取唯一的会议室名称列表
    const uniqueRoomNames = computed(() => {
      const names = rooms.value.map(room => room.roomName)
      return [...new Set(names)].sort()
    })
    
    const filteredRooms = computed(() => {
      let filtered = rooms.value
      
      // 会议室名称筛选
      if (roomNameFilter.value) {
        filtered = filtered.filter(room => room.roomName === roomNameFilter.value)
      }
      
      // 搜索筛选
      if (searchQuery.value) {
        const query = searchQuery.value.toLowerCase()
        filtered = filtered.filter(room => 
          room.roomName.toLowerCase().includes(query) ||
          room.location.toLowerCase().includes(query) ||
          (room.equipment && room.equipment.toLowerCase().includes(query))
        )
      }
      
      return filtered
    })
    
    const goHome = () => {
      router.push('/')
    }
    
    const loadRooms = async () => {
      try {
        console.log('开始加载会议室列表...')
        const response = await api.get('/room/list')
        console.log('API响应:', response)
        
        if (response.code === 200) {
          // 确保数据是数组格式
          rooms.value = Array.isArray(response.data) ? response.data : []
          console.log('会议室列表数据:', rooms.value)
          
          if (rooms.value.length === 0) {
            ElMessage.warning('暂无可用会议室')
          }
        } else {
          ElMessage.error(response.message || '加载会议室列表失败')
        }
      } catch (error) {
        console.error('加载会议室列表错误:', error)
        ElMessage.error('加载会议室列表失败: ' + (error.message || '网络错误'))
      }
    }
    
    const goToReservation = (room) => {
      router.push({
        path: '/create-reservation',
        query: { roomId: room.id }
      })
    }
    
    const handleSearch = () => {
      // 搜索功能实时响应，无需额外处理
    }
    
    const handleRoomNameFilterChange = () => {
      // 会议室名称筛选功能实时响应，无需额外处理
    }
    
    // 添加调试信息
    onMounted(() => {
      console.log('RoomList组件已挂载')
      loadRooms()
    })
    
    return {
      rooms,
      searchQuery,
      roomNameFilter,
      uniqueRoomNames,
      filteredRooms,
      goToReservation,
      goHome,
      handleSearch,
      handleRoomNameFilterChange
    }
  }
}
</script>

<style scoped>
.room-list {
  padding-top: 30px;
  padding-left: 20px;
  padding-right: 20px;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 30px;
}

.filter-section {
  margin-bottom: 30px;
  padding: 20px;
  background-color: #f8f9fa;
  border-radius: 8px;
}

.room-list h2 {
  margin-bottom: 0;
  color: #333;
}

.room-card {
  cursor: pointer;
  transition: all 0.3s;
  margin-bottom: 20px;
  height: 100%;
}

.room-card:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.room-content {
  display: flex;
  flex-direction: column;
  height: 100%;
}

.room-image-section {
  margin-bottom: 15px;
}

.room-image {
  width: 100%;
  height: 180px;
  border-radius: 4px;
  overflow: hidden;
}

.no-image {
  width: 100%;
  height: 180px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #f5f5f5;
  border-radius: 4px;
  color: #999;
  font-size: 14px;
}

.no-image .el-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.image-error {
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  color: #999;
}

.image-error .el-icon {
  font-size: 48px;
  margin-bottom: 8px;
}

.room-info {
  flex: 1;
  position: relative;
  padding-bottom: 40px;
}

.room-info h3 {
  margin: 0 0 10px 0;
  color: #409EFF;
  font-size: 18px;
}

.room-info p {
  margin: 5px 0;
  color: #666;
  font-size: 14px;
}

.location {
  font-weight: 500;
  color: #333;
}

.capacity {
  color: #67C23A;
}

.equipment {
  line-height: 1.4;
  max-height: 42px;
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
}

.status-tag {
  position: absolute;
  top: 0;
  right: 0;
}

.reserve-btn {
  position: absolute;
  bottom: 0;
  right: 0;
}

.no-data {
  text-align: center;
  padding: 60px 0;
}
</style>