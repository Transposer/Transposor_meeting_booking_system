<template>
  <div class="room-management">
    <div class="header">
      <h2>会议室管理</h2>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索会议室名称、位置、设备"
          style="width: 250px; margin-right: 10px;"
          clearable
          @input="handleSearch"
        />
        <el-select v-model="statusFilter" placeholder="状态筛选" style="width: 120px; margin-right: 10px;">
          <el-option label="所有会议室" value="all" />
          <el-option label="仅启用" value="enabled" />
          <el-option label="仅禁用" value="disabled" />
        </el-select>
        <el-button type="primary" @click="showCreateDialog">添加会议室</el-button>
      </div>
    </div>
    
    <el-table :data="filteredRooms" style="width: 100%">
      <el-table-column label="图片" width="100">
        <template #default="scope">
          <div v-if="scope.row.imageUrl" class="room-image">
            <el-image 
              :src="scope.row.imageUrl" 
              :preview-src-list="getAllImageUrls()"
              :initial-index="getImageIndex(scope.row.imageUrl)"
              fit="cover"
              style="width: 60px; height: 45px; border-radius: 4px;"
              :preview-teleported="true"
            >
              <template #error>
                <div class="image-error">
                  <el-icon><Picture /></el-icon>
                </div>
              </template>
            </el-image>
          </div>
          <div v-else class="no-image">
            <el-icon><Picture /></el-icon>
            <span>无图片</span>
          </div>
        </template>
      </el-table-column>
      <el-table-column prop="roomName" label="会议室名称" />
      <el-table-column prop="location" label="位置" />
      <el-table-column prop="capacity" label="容量" />
      <el-table-column prop="equipment" label="设备" />
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button type="primary" size="small" @click="editRoom(scope.row)">
            编辑
          </el-button>
          <el-button type="danger" size="small" @click="deleteRoom(scope.row)">
            删除
          </el-button>
        </template>
      </el-table-column>
    </el-table>
    
    <!-- 添加/编辑对话框 -->
    <el-dialog
      :title="dialogTitle"
      v-model="dialogVisible"
      width="600px"
    >
      <el-form :model="roomForm" :rules="rules" ref="roomFormRef" label-width="100px">
        <el-form-item label="会议室图片">
          <div class="image-upload-section">
            <el-upload
              class="avatar-uploader"
              :action="uploadAction"
              :show-file-list="false"
              :before-upload="beforeUpload"
              :on-success="handleUploadSuccess"
              :on-error="handleUploadError"
              accept=".jpg,.jpeg,.png,.gif"
            >
              <div v-if="roomForm.imageUrl" class="image-preview">
                <el-image 
                  :src="roomForm.imageUrl" 
                  :preview-src-list="[roomForm.imageUrl]"
                  fit="cover"
                  style="width: 200px; height: 150px; border-radius: 4px;"
                  :preview-teleported="true"
                >
                  <template #error>
                    <div class="image-error">
                      <el-icon><Picture /></el-icon>
                    </div>
                  </template>
                </el-image>
                <div class="image-overlay">
                  <el-icon><Plus /></el-icon>
                  <span>更换图片</span>
                </div>
              </div>
              <div v-else class="upload-placeholder">
                <el-icon class="upload-icon"><Plus /></el-icon>
                <div class="upload-text">上传会议室图片</div>
                <div class="upload-hint">支持 JPG、PNG、GIF，小于 5MB</div>
              </div>
            </el-upload>
            <div v-if="roomForm.imageUrl" class="image-actions">
              <el-button type="danger" size="small" @click="removeImage">删除图片</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="会议室名称" prop="roomName">
          <el-input v-model="roomForm.roomName" />
        </el-form-item>
        <el-form-item label="位置" prop="location">
          <el-input v-model="roomForm.location" />
        </el-form-item>
        <el-form-item label="容量" prop="capacity">
          <el-input-number v-model="roomForm.capacity" :min="1" :max="1000" />
        </el-form-item>
        <el-form-item label="设备" prop="equipment">
          <el-input v-model="roomForm.equipment" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-radio-group v-model="roomForm.status">
            <el-radio :label="1">启用</el-radio>
            <el-radio :label="0">禁用</el-radio>
          </el-radio-group>
        </el-form-item>
      </el-form>
      
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">
          确定
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, reactive, onMounted, computed } from 'vue'
import api from '../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Picture, Plus } from '@element-plus/icons-vue'

export default {
  name: 'RoomManagement',
  components: {
    Picture,
    Plus
  },
  setup() {
    const rooms = ref([])
    const searchKeyword = ref('')
    const statusFilter = ref('all') // 默认显示所有会议室
    const dialogVisible = ref(false)
    const loading = ref(false)
    const isEdit = ref(false)
    const roomFormRef = ref()
    
    // 上传配置
    const uploadAction = ref('/api/room/upload-image')
    
    // 计算属性：根据筛选条件过滤会议室
    const filteredRooms = computed(() => {
      let filtered = rooms.value
      
      // 状态筛选
      if (statusFilter.value === 'enabled') {
        filtered = filtered.filter(room => room.status === 1)
      } else if (statusFilter.value === 'disabled') {
        filtered = filtered.filter(room => room.status === 0)
      }
      
      // 搜索关键词筛选
      if (searchKeyword.value) {
        const keyword = searchKeyword.value.toLowerCase()
        filtered = filtered.filter(room => 
          (room.roomName && room.roomName.toLowerCase().includes(keyword)) ||
          (room.location && room.location.toLowerCase().includes(keyword)) ||
          (room.equipment && room.equipment.toLowerCase().includes(keyword))
        )
      }
      
      return filtered
    })
    
    const roomForm = reactive({
      id: null,
      roomName: '',
      location: '',
      capacity: 10,
      equipment: '',
      imageUrl: '',
      status: 1
    })
    
    const rules = {
      roomName: [
        { required: true, message: '请输入会议室名称', trigger: 'blur' }
      ],
      location: [
        { required: true, message: '请输入位置', trigger: 'blur' }
      ],
      capacity: [
        { required: true, message: '请输入容量', trigger: 'blur' }
      ]
    }
    
    const dialogTitle = ref('添加会议室')
    
    const loadRooms = async () => {
      try {
        // 使用新的接口获取所有会议室（包括禁用状态）
        const response = await api.get('/room/all')
        if (response.code === 200) {
          rooms.value = response.data
        } else {
          // 如果新接口失败，尝试使用旧接口
          const fallbackResponse = await api.get('/room/list')
          if (fallbackResponse.code === 200) {
            rooms.value = fallbackResponse.data
          }
        }
      } catch (error) {
        ElMessage.error('加载会议室列表失败')
        // 如果新接口失败，尝试使用旧接口
        try {
          const fallbackResponse = await api.get('/room/list')
          if (fallbackResponse.code === 200) {
            rooms.value = fallbackResponse.data
          }
        } catch (fallbackError) {
          ElMessage.error('备用接口也加载失败')
        }
      }
    }
    
    // 图片上传相关方法
    const beforeUpload = (file) => {
      const isImage = /\.(jpg|jpeg|png|gif)$/i.test(file.name)
      const isLt5M = file.size / 1024 / 1024 < 5

      if (!isImage) {
        ElMessage.error('只能上传图片文件!')
        return false
      }
      if (!isLt5M) {
        ElMessage.error('图片大小不能超过 5MB!')
        return false
      }
      return true
    }
    
    const handleUploadSuccess = (response) => {
      if (response.code === 200) {
        roomForm.imageUrl = response.data
        ElMessage.success('图片上传成功')
      } else {
        ElMessage.error('图片上传失败: ' + response.message)
      }
    }
    
    const handleUploadError = () => {
      ElMessage.error('图片上传失败，请重试')
    }
    
    const removeImage = () => {
      roomForm.imageUrl = ''
    }
    
    const showCreateDialog = () => {
      isEdit.value = false
      dialogTitle.value = '添加会议室'
      resetForm()
      dialogVisible.value = true
    }
    
    const editRoom = (room) => {
      isEdit.value = true
      dialogTitle.value = '编辑会议室'
      Object.assign(roomForm, room)
      dialogVisible.value = true
    }
    
    const deleteRoom = async (room) => {
      try {
        await ElMessageBox.confirm('确定要删除这个会议室吗？', '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        const response = await api.delete(`/room/${room.id}`)
        if (response.code === 200) {
          ElMessage.success('删除成功')
          loadRooms()
        } else {
          ElMessage.error(response.message)
        }
      } catch (error) {
        if (error !== 'cancel') {
          ElMessage.error('删除失败')
        }
      }
    }
    
    const handleSubmit = async () => {
      if (!roomFormRef.value) return
      
      await roomFormRef.value.validate(async (valid) => {
        if (valid) {
          loading.value = true
          try {
            let response
            if (isEdit.value) {
              response = await api.put('/room/update', roomForm)
            } else {
              response = await api.post('/room/create', roomForm)
            }
            
            if (response.code === 200) {
              ElMessage.success(isEdit.value ? '更新成功' : '创建成功')
              dialogVisible.value = false
              loadRooms()
            } else {
              ElMessage.error(response.message)
            }
          } catch (error) {
            ElMessage.error(isEdit.value ? '更新失败' : '创建失败')
          } finally {
            loading.value = false
          }
        }
      })
    }
    
    const handleSearch = () => {
      // 搜索功能在计算属性中自动处理
    }
    
    const resetForm = () => {
      Object.assign(roomForm, {
        id: null,
        roomName: '',
        location: '',
        capacity: 10,
        equipment: '',
        imageUrl: '',
        status: 1
      })
    }
    
    // 获取所有图片URL用于预览
    const getAllImageUrls = () => {
      return rooms.value
        .filter(room => room.imageUrl)
        .map(room => room.imageUrl)
    }
    
    // 获取当前图片在预览列表中的索引
    const getImageIndex = (currentImageUrl) => {
      const imageUrls = getAllImageUrls()
      return imageUrls.indexOf(currentImageUrl)
    }
    
    onMounted(() => {
      loadRooms()
    })
    
    return {
      rooms,
      searchKeyword,
      statusFilter,
      filteredRooms,
      dialogVisible,
      loading,
      isEdit,
      roomFormRef,
      roomForm,
      rules,
      dialogTitle,
      uploadAction,
      beforeUpload,
      handleUploadSuccess,
      handleUploadError,
      removeImage,
      showCreateDialog,
      editRoom,
      deleteRoom,
      handleSubmit,
      handleSearch,
      getAllImageUrls,
      getImageIndex,
    }
  }
}
</script>

<style scoped>
.room-management h2 {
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

/* 图片相关样式 */
.room-image {
  display: flex;
  justify-content: center;
  align-items: center;
}

.no-image {
  display: flex;
  flex-direction: column;
  align-items: center;
  color: #999;
  font-size: 12px;
}

.no-image .el-icon {
  font-size: 24px;
  margin-bottom: 4px;
}

.image-upload-section {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
}

.avatar-uploader {
  border: 1px dashed #d9d9d9;
  border-radius: 6px;
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color 0.3s;
  margin-bottom: 10px;
}

.avatar-uploader:hover {
  border-color: #409eff;
}

.image-preview {
  position: relative;
  width: 200px;
  height: 150px;
}

.image-preview:hover .image-overlay {
  opacity: 1;
}

.image-overlay {
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: white;
  opacity: 0;
  transition: opacity 0.3s;
}

.upload-placeholder {
  width: 200px;
  height: 150px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: #8c939d;
}

.upload-icon {
  font-size: 28px;
  margin-bottom: 8px;
}

.upload-text {
  font-size: 14px;
  margin-bottom: 4px;
}

.upload-hint {
  font-size: 12px;
  color: #c0c4cc;
}

.image-actions {
  margin-top: 10px;
}

.image-error {
  display: flex;
  justify-content: center;
  align-items: center;
  width: 100%;
  height: 100%;
  background: #f5f5f5;
  color: #999;
}

/* 为禁用状态的会议室添加特殊样式 */
.disabled-room {
  color: #999;
  text-decoration: line-through;
}

/* 图片预览样式优化 - 确保完整显示 */
:deep(.el-image-viewer__img) {
  max-width: 90vw !important;
  max-height: 90vh !important;
  object-fit: contain !important;
}

:deep(.el-image-viewer__mask) {
  background: rgba(0, 0, 0, 0.8) !important;
}
</style>