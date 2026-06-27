<template>
  <el-dialog
    :title="isEdit ? '编辑会议室' : '添加会议室'"
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    @close="handleClose"
    width="600px"
    :close-on-click-modal="false"
    destroy-on-close
    class="room-form-dialog"
  >
    <el-form
      ref="formRef"
      :model="form"
      :rules="rules"
      label-width="110px"
      label-position="top"
      class="room-form"
    >
      <!-- Image Upload -->
      <el-form-item label="会议室图片">
        <div class="image-upload-section">
          <el-upload
            ref="uploadRef"
            action="/api/room/upload-image"
            :show-file-list="false"
            :before-upload="beforeUpload"
            :on-success="handleUploadSuccess"
            :on-error="handleUploadError"
            accept=".jpg,.jpeg,.png,.gif"
            class="uploader"
          >
            <div v-if="form.imageUrl" class="image-preview-wrapper">
              <el-image
                :src="form.imageUrl"
                fit="cover"
                class="image-preview"
                :preview-src-list="[form.imageUrl]"
                preview-teleported
              />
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
          <el-button
            v-if="form.imageUrl"
            type="danger"
            size="small"
            :icon="Delete"
            @click="removeImage"
          >
            删除图片
          </el-button>
        </div>
      </el-form-item>

      <!-- Room Name -->
      <el-form-item label="会议室名称" prop="roomName">
        <el-input
          v-model="form.roomName"
          placeholder="请输入会议室名称"
          maxlength="50"
          show-word-limit
        />
      </el-form-item>

      <!-- Location -->
      <el-form-item label="位置" prop="location">
        <el-input
          v-model="form.location"
          placeholder="请输入会议室位置"
          maxlength="100"
          show-word-limit
        />
      </el-form-item>

      <!-- Capacity -->
      <el-form-item label="容量" prop="capacity">
        <el-input-number
          v-model="form.capacity"
          :min="1"
          :max="1000"
          :step="10"
        />
        <span class="form-item-suffix">人</span>
      </el-form-item>

      <!-- Equipment -->
      <el-form-item label="设备" prop="equipment">
        <el-input
          v-model="form.equipment"
          type="textarea"
          :rows="3"
          placeholder="请输入会议室设备信息，多个设备请用逗号分隔"
          maxlength="500"
          show-word-limit
        />
      </el-form-item>

      <!-- Status -->
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :value="1" class="status-radio">
            <span class="status-label enabled">启用</span>
          </el-radio>
          <el-radio :value="0" class="status-radio">
            <span class="status-label disabled">禁用</span>
          </el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel" :disabled="submitting">取消</el-button>
        <el-button
          type="primary"
          :loading="submitting"
          @click="handleSubmit"
        >
          {{ isEdit ? '保存修改' : '确认创建' }}
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch, computed } from 'vue'
import { ElMessage } from 'element-plus'
import { Plus, Delete } from '@element-plus/icons-vue'
import api from '../../utils/api'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  room: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'saved'])

const formRef = ref(null)
const uploadRef = ref(null)
const submitting = ref(false)

const isEdit = computed(() => !!props.room)

const form = reactive({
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
    { required: true, message: '请输入会议室名称', trigger: 'blur' },
    { max: 50, message: '会议室名称不能超过50个字符', trigger: 'blur' }
  ],
  location: [
    { required: true, message: '请输入会议室位置', trigger: 'blur' },
    { max: 100, message: '位置不能超过100个字符', trigger: 'blur' }
  ],
  capacity: [
    { required: true, message: '请输入容量', trigger: 'blur' },
    { type: 'number', min: 1, max: 1000, message: '容量范围1-1000', trigger: 'blur' }
  ]
}

// Watch room prop changes to populate form
watch(
  () => props.room,
  (val) => {
    if (val) {
      form.id = val.id || null
      form.roomName = val.roomName || ''
      form.location = val.location || ''
      form.capacity = val.capacity || 10
      form.equipment = val.equipment || ''
      form.imageUrl = val.imageUrl || ''
      form.status = val.status !== undefined ? val.status : 1
    }
  },
  { immediate: true }
)

// Reset form when dialog opens
watch(
  () => props.visible,
  (val) => {
    if (val && !props.room) {
      resetForm()
    }
  }
)

const resetForm = () => {
  form.id = null
  form.roomName = ''
  form.location = ''
  form.capacity = 10
  form.equipment = ''
  form.imageUrl = ''
  form.status = 1
  formRef.value?.clearValidate()
}

const handleClose = () => {
  resetForm()
  emit('update:visible', false)
}

const handleCancel = () => {
  resetForm()
  emit('update:visible', false)
}

// Image upload
const beforeUpload = (file) => {
  const isValidType = /\.(jpg|jpeg|png|gif)$/i.test(file.name)
  const isLt5M = file.size / 1024 / 1024 < 5

  if (!isValidType) {
    ElMessage.error('只能上传 JPG/PNG/GIF 格式的图片')
    return false
  }
  if (!isLt5M) {
    ElMessage.error('图片大小不能超过 5MB')
    return false
  }
  return true
}

const handleUploadSuccess = (response) => {
  if (response.code === 200) {
    form.imageUrl = response.data
    ElMessage.success('图片上传成功')
  } else {
    ElMessage.error(response.message || '图片上传失败')
  }
}

const handleUploadError = () => {
  ElMessage.error('图片上传失败，请重试')
}

const removeImage = () => {
  form.imageUrl = ''
}

// Submit
const handleSubmit = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  submitting.value = true
  try {
    const payload = { ...form }
    if (!payload.id) delete payload.id

    let response
    if (isEdit.value) {
      response = await api.put('/room/update', payload)
    } else {
      response = await api.post('/room/create', payload)
    }

    if (response.code === 200) {
      ElMessage.success(isEdit.value ? '会议室更新成功' : '会议室创建成功')
      emit('saved')
      emit('update:visible', false)
      resetForm()
    } else {
      ElMessage.error(response.message || '操作失败')
    }
  } catch (error) {
    ElMessage.error(error.message || (isEdit.value ? '更新失败' : '创建失败'))
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.room-form-dialog {
  --dialog-radius: var(--radius-lg, 12px);
}

.room-form-dialog :deep(.el-dialog__header) {
  padding: var(--space-5) var(--space-6);
  margin: 0;
  border-bottom: 1px solid var(--color-border, #E5E7EB);
}

.room-form-dialog :deep(.el-dialog__title) {
  font-size: var(--font-size-lg, 18px);
  font-weight: 600;
  color: var(--color-text-primary, #111827);
}

.room-form-dialog :deep(.el-dialog__body) {
  padding: var(--space-6);
}

.room-form-dialog :deep(.el-dialog__footer) {
  padding: var(--space-4) var(--space-6);
  border-top: 1px solid var(--color-border, #E5E7EB);
}

.room-form {
  max-width: 100%;
}

.form-item-suffix {
  margin-left: var(--space-2);
  color: var(--color-text-secondary, #6B7280);
  font-size: var(--font-size-sm, 14px);
}

/* Image upload */
.image-upload-section {
  display: flex;
  flex-direction: column;
  align-items: flex-start;
  gap: var(--space-3);
}

.uploader {
  border: 1px dashed var(--color-border, #E5E7EB);
  border-radius: var(--radius-md, 8px);
  cursor: pointer;
  position: relative;
  overflow: hidden;
  transition: border-color var(--transition-fast, 150ms ease);
}

.uploader:hover {
  border-color: var(--color-primary, #2563EB);
}

.image-preview-wrapper {
  position: relative;
  width: 240px;
  height: 160px;
}

.image-preview {
  width: 240px;
  height: 160px;
  border-radius: var(--radius-sm, 6px);
  display: block;
}

.image-preview-wrapper:hover .image-overlay {
  opacity: 1;
}

.image-overlay {
  position: absolute;
  inset: 0;
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--color-text-inverse, #FFFFFF);
  font-size: var(--font-size-sm, 14px);
  gap: var(--space-1);
  opacity: 0;
  transition: opacity var(--transition-normal, 250ms ease);
  border-radius: var(--radius-sm, 6px);
}

.upload-placeholder {
  width: 240px;
  height: 160px;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  color: var(--color-text-placeholder, #9CA3AF);
  gap: var(--space-1);
}

.upload-icon {
  font-size: 32px;
}

.upload-text {
  font-size: var(--font-size-sm, 14px);
  color: var(--color-text-secondary, #6B7280);
}

.upload-hint {
  font-size: var(--font-size-xs, 12px);
  color: var(--color-text-placeholder, #9CA3AF);
}

/* Status radio */
.status-radio {
  margin-right: var(--space-4);
}

.status-label.enabled {
  color: var(--color-success, #10B981);
  font-weight: 500;
}

.status-label.disabled {
  color: var(--color-danger, #EF4444);
  font-weight: 500;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-3);
}
</style>
