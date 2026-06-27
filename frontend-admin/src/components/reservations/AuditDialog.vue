<template>
  <el-dialog
    title="审核预约"
    :model-value="visible"
    @update:model-value="$emit('update:visible', $event)"
    @close="handleClose"
    width="580px"
    :close-on-click-modal="false"
    destroy-on-close
    class="audit-dialog"
  >
    <div class="audit-content">
      <!-- Read-only reservation info section -->
      <div class="info-section">
        <h4 class="info-section-title">预约信息</h4>
        <el-descriptions :column="2" border size="small" class="info-descriptions">
          <el-descriptions-item label="会议主题" :span="2">
            {{ reservation?.title || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="会议描述" :span="2">
            <span v-if="reservation?.description" class="description-text">
              {{ reservation.description }}
            </span>
            <span v-else class="empty-value">-</span>
          </el-descriptions-item>
          <el-descriptions-item label="预约人">
            {{ reservation?.userName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="会议室">
            {{ reservation?.roomName || '-' }}
          </el-descriptions-item>
          <el-descriptions-item label="时间范围" :span="2">
            <span v-if="reservation?.startTime">
              {{ formatDateTime(reservation.startTime) }} ~ {{ formatDateTime(reservation.endTime) }}
            </span>
            <span v-else class="empty-value">-</span>
          </el-descriptions-item>
          <el-descriptions-item label="参会人数">
            {{ reservation?.attendeeCount || '-' }}人
          </el-descriptions-item>
        </el-descriptions>
      </div>

      <!-- Audit form section -->
      <div class="audit-form-section">
        <h4 class="info-section-title">审核操作</h4>
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="90px"
          label-position="top"
        >
          <el-form-item label="审核结果" prop="status">
            <el-radio-group v-model="form.status" class="audit-radio-group">
              <el-radio :value="1" class="audit-radio">
                <span class="audit-label approved">通过</span>
              </el-radio>
              <el-radio :value="2" class="audit-radio">
                <span class="audit-label rejected">拒绝</span>
              </el-radio>
            </el-radio-group>
          </el-form-item>

          <el-form-item label="审核备注" prop="remark">
            <el-input
              v-model="form.remark"
              type="textarea"
              :rows="3"
              placeholder="请输入审核备注（可选）"
              maxlength="200"
              show-word-limit
            />
          </el-form-item>
        </el-form>
      </div>
    </div>

    <template #footer>
      <div class="dialog-footer">
        <el-button @click="handleCancel" :disabled="submitting">取消</el-button>
        <el-button
          type="primary"
          :loading="submitting"
          @click="handleSubmit"
        >
          确认审核
        </el-button>
      </div>
    </template>
  </el-dialog>
</template>

<script setup>
import { ref, reactive, watch } from 'vue'
import { ElMessage } from 'element-plus'
import api from '../../utils/api'
import { formatDateTime } from '../../utils/helpers'

const props = defineProps({
  visible: {
    type: Boolean,
    default: false
  },
  reservation: {
    type: Object,
    default: null
  }
})

const emit = defineEmits(['update:visible', 'audited'])

const formRef = ref(null)
const submitting = ref(false)

const form = reactive({
  status: 1,
  remark: ''
})

const rules = {
  status: [
    { required: true, message: '请选择审核结果', trigger: 'change' }
  ]
}

// Reset form when dialog opens
watch(
  () => props.visible,
  (val) => {
    if (val) {
      resetForm()
    }
  }
)

const resetForm = () => {
  form.status = 1
  form.remark = ''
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

const handleSubmit = async () => {
  if (!formRef.value) return

  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return
  if (!props.reservation?.id) {
    ElMessage.error('预约数据异常，请刷新后重试')
    return
  }

  submitting.value = true
  try {
    const response = await api.post('/reservation/audit', {
      id: props.reservation.id,
      status: form.status,
      remark: form.remark
    })

    if (response.code === 200) {
      const statusText = form.status === 1 ? '已通过' : '已拒绝'
      ElMessage.success(`审核完成：${statusText}`)
      emit('audited')
      emit('update:visible', false)
      resetForm()
    } else {
      ElMessage.error(response.message || '审核操作失败')
    }
  } catch (error) {
    ElMessage.error(error.message || '审核操作失败')
  } finally {
    submitting.value = false
  }
}
</script>

<style scoped>
.audit-dialog {
  --dialog-radius: var(--radius-lg, 12px);
}

.audit-dialog :deep(.el-dialog__header) {
  padding: var(--space-5) var(--space-6);
  margin: 0;
  border-bottom: 1px solid var(--color-border, #E5E7EB);
}

.audit-dialog :deep(.el-dialog__title) {
  font-size: var(--font-size-lg, 18px);
  font-weight: 600;
  color: var(--color-text-primary, #111827);
}

.audit-dialog :deep(.el-dialog__body) {
  padding: 0;
}

.audit-dialog :deep(.el-dialog__footer) {
  padding: var(--space-4) var(--space-6);
  border-top: 1px solid var(--color-border, #E5E7EB);
}

.audit-content {
  padding: var(--space-6);
}

.info-section {
  margin-bottom: var(--space-6);
}

.info-section-title {
  font-size: var(--font-size-sm, 14px);
  font-weight: 600;
  color: var(--color-text-primary, #111827);
  margin: 0 0 var(--space-3);
  padding-left: var(--space-2);
  border-left: 3px solid var(--color-primary, #2563EB);
}

.info-descriptions {
  width: 100%;
}

.info-descriptions :deep(.el-descriptions__label) {
  color: var(--color-text-secondary, #6B7280);
  font-weight: 500;
  white-space: nowrap;
}

.description-text {
  color: var(--color-text-primary, #111827);
  line-height: 1.5;
  font-size: var(--font-size-sm, 14px);
  white-space: pre-wrap;
  word-break: break-word;
}

.empty-value {
  color: var(--color-text-placeholder, #9CA3AF);
}

/* Audit form */
.audit-form-section {
  padding-top: var(--space-4);
  border-top: 1px solid var(--color-border-light, #F3F4F6);
}

.audit-radio-group {
  display: flex;
  gap: var(--space-4);
}

.audit-radio {
  margin-right: 0;
}

.audit-label.approved {
  color: var(--color-success, #10B981);
  font-weight: 500;
}

.audit-label.rejected {
  color: var(--color-danger, #EF4444);
  font-weight: 500;
}

.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: var(--space-3);
}
</style>
