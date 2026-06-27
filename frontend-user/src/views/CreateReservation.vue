<template>
  <div class="create-reservation-page">
    <AppPageHeader title="预约会议室">
      <template #actions>
        <el-button @click="goBack">返回</el-button>
      </template>
    </AppPageHeader>

    <div class="create-reservation-page__layout">
      <!-- Form -->
      <div class="create-reservation-page__form-col">
        <AppCard>
          <el-form
            ref="formRef"
            :model="form"
            :rules="rules"
            label-width="0"
            class="create-form"
          >
            <!-- Room selector -->
            <div class="create-form__section">
              <label class="create-form__label">选择会议室</label>
              <el-select
                v-model="form.roomId"
                placeholder="请选择会议室"
                filterable
                class="create-form__select"
                @change="onRoomChange"
              >
                <el-option
                  v-for="room in rooms"
                  :key="room.id"
                  :label="`${room.roomName} (容量: ${room.capacity}人)`"
                  :value="room.id"
                />
              </el-select>
            </div>

            <!-- Room info card -->
            <AppCard
              v-if="selectedRoom"
              hoverable
              class="create-form__room-info"
            >
              <div class="room-info-card">
                <h4 class="room-info-card__name">{{ selectedRoom.roomName }}</h4>
                <div class="room-info-card__details">
                  <span class="room-info-card__detail">
                    <el-icon><Location /></el-icon>
                    {{ selectedRoom.location }}
                  </span>
                  <span class="room-info-card__detail">
                    <el-icon><User /></el-icon>
                    {{ selectedRoom.capacity }}人
                  </span>
                </div>
                <p v-if="selectedRoom.equipment" class="room-info-card__equipment">
                  {{ selectedRoom.equipment }}
                </p>
              </div>
            </AppCard>

            <!-- Title -->
            <div class="create-form__section">
              <label class="create-form__label">会议主题</label>
              <el-input
                v-model="form.title"
                placeholder="请输入会议主题"
                maxlength="100"
                show-word-limit
              />
            </div>

            <!-- Description -->
            <div class="create-form__section">
              <label class="create-form__label">会议描述</label>
              <el-input
                v-model="form.description"
                type="textarea"
                :rows="3"
                placeholder="请输入会议描述（选填）"
              />
            </div>

            <!-- Time -->
            <div class="create-form__section">
              <label class="create-form__label">开始时间</label>
              <el-date-picker
                v-model="form.startTime"
                type="datetime"
                placeholder="选择开始时间"
                class="create-form__datepicker"
                value-format=""
                @change="onStartTimeChange"
              />
            </div>

            <div class="create-form__section">
              <label class="create-form__label">结束时间</label>
              <el-date-picker
                v-model="form.endTime"
                type="datetime"
                placeholder="选择结束时间"
                class="create-form__datepicker"
                :disabled-date="disabledEndDate"
              />
              <div class="create-form__quick-times">
                <el-button size="small" @click="quickAddTime(30)">+30分钟</el-button>
                <el-button size="small" @click="quickAddTime(60)">+1小时</el-button>
                <el-button size="small" @click="quickAddTime(120)">+2小时</el-button>
              </div>
            </div>

            <!-- Attendee count -->
            <div class="create-form__section">
              <label class="create-form__label">参会人数</label>
              <el-input-number
                v-model="form.attendeeCount"
                :min="1"
                :max="10000"
                class="create-form__attendee-input"
              />
              <el-alert
                v-if="showCapacityWarning"
                type="warning"
                :closable="false"
                show-icon
                class="create-form__capacity-warning"
              >
                <template #title>
                  参会人数（{{ form.attendeeCount }}人）超过会议室容量（{{ selectedRoomCapacity }}人），建议调整
                </template>
              </el-alert>
            </div>

            <!-- Submit -->
            <div class="create-form__actions">
              <el-button
                type="primary"
                size="large"
                :loading="submitting"
                @click="handleSubmit"
                class="create-form__submit"
              >
                提交预约
              </el-button>
            </div>
          </el-form>
        </AppCard>
      </div>

      <!-- Sidebar info (desktop) -->
      <div class="create-reservation-page__sidebar-col">
        <AppCard title="预约须知">
          <ul class="notice-list">
            <li>请如实填写会议主题和描述</li>
            <li>参会人数不应超过会议室容量</li>
            <li>提交后需等待管理员审核</li>
            <li>可在"我的预约"中查看审核状态</li>
          </ul>
        </AppCard>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import { Location, User } from '@element-plus/icons-vue'
import AppPageHeader from '../components/common/AppPageHeader.vue'
import AppCard from '../components/common/AppCard.vue'

const router = useRouter()
const route = useRoute()
const userStore = useUserStore()

const formRef = ref()
const rooms = ref([])
const selectedRoom = ref(null)
const selectedRoomCapacity = ref(null)
const submitting = ref(false)

const form = reactive({
  roomId: null,
  title: '',
  description: '',
  startTime: null,
  endTime: null,
  attendeeCount: 1
})

const showCapacityWarning = computed(() => {
  return selectedRoomCapacity.value !== null && form.attendeeCount > selectedRoomCapacity.value
})

const rules = {
  roomId: [{ required: true, message: '请选择会议室', trigger: 'change' }],
  title: [{ required: true, message: '请输入会议主题', trigger: 'blur' }],
  startTime: [{ required: true, message: '请选择开始时间', trigger: 'change' }],
  endTime: [{ required: true, message: '请选择结束时间', trigger: 'change' }]
}

function disabledEndDate(time) {
  if (!form.startTime) return false
  const start = new Date(form.startTime)
  return time.getTime() <= start.getTime()
}

function onRoomChange(roomId) {
  const room = rooms.value.find((r) => r.id === roomId)
  if (room) {
    selectedRoom.value = room
    selectedRoomCapacity.value = room.capacity
  } else {
    selectedRoom.value = null
    selectedRoomCapacity.value = null
  }
}

function onStartTimeChange() {
  // Clear end time when start time changes
  form.endTime = null
}

function quickAddTime(minutes) {
  if (!form.startTime) {
    ElMessage.warning('请先选择开始时间')
    return
  }
  const start = new Date(form.startTime)
  const end = new Date(start.getTime() + minutes * 60 * 1000)
  form.endTime = end
}

function adjustTimezone(date) {
  if (!date) return null
  // Add 8 hours to compensate for timezone offset
  const adjusted = new Date(date.getTime() + 8 * 60 * 60 * 1000)
  return adjusted.toISOString()
}

function goBack() {
  router.push('/room-list')
}

async function handleSubmit() {
  if (!formRef.value) return

  if (!userStore.user || !userStore.user.id) {
    ElMessage.error('请先登录')
    router.push('/login')
    return
  }

  await formRef.value.validate(async (valid) => {
    if (!valid) return

    submitting.value = true
    try {
      await api.post('/reservation/create', {
        roomId: form.roomId,
        userId: userStore.user.id,
        title: form.title,
        description: form.description,
        startTime: adjustTimezone(form.startTime),
        endTime: adjustTimezone(form.endTime),
        attendeeCount: form.attendeeCount
      })

      ElMessage.success('预约提交成功，等待审核')
      router.push('/my-reservations')
    } catch (err) {
      console.error('预约提交失败:', err)
    } finally {
      submitting.value = false
    }
  })
}

onMounted(async () => {
  try {
    const data = await api.get('/room/list')
    rooms.value = Array.isArray(data) ? data : []

    // Auto-select room from query param
    if (route.query.roomId) {
      const roomId = parseInt(route.query.roomId, 10)
      form.roomId = roomId
      onRoomChange(roomId)
    }
  } catch (err) {
    console.error('加载会议室列表失败:', err)
  }
})
</script>

<style scoped>
.create-reservation-page {
  padding: var(--space-6);
  max-width: var(--content-max-width);
  margin: 0 auto;
}

.create-reservation-page__layout {
  display: grid;
  grid-template-columns: 1fr;
  gap: var(--space-6);
  align-items: start;
}

@media (min-width: 1024px) {
  .create-reservation-page__layout {
    grid-template-columns: 1fr 320px;
  }
}

/* Form */
.create-form {
  display: flex;
  flex-direction: column;
  gap: var(--space-5);
}

.create-form__section {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.create-form__label {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-primary);
}

.create-form__select {
  width: 100%;
}

/* Room info card */
.create-form__room-info {
  margin-top: var(--space-2);
}

.room-info-card {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.room-info-card__name {
  font-size: var(--font-size-lg);
  font-weight: 600;
  color: var(--color-primary);
  margin: 0;
}

.room-info-card__details {
  display: flex;
  flex-wrap: wrap;
  gap: var(--space-4);
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.room-info-card__detail {
  display: inline-flex;
  align-items: center;
  gap: 4px;
}

.room-info-card__equipment {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin: 0;
  line-height: 1.5;
}

/* Datepicker */
.create-form__datepicker {
  width: 100%;
}

.create-form__quick-times {
  display: flex;
  gap: var(--space-2);
  margin-top: var(--space-2);
}

/* Attendee */
.create-form__attendee-input {
  width: 100%;
}

.create-form__capacity-warning {
  margin-top: var(--space-2);
}

/* Submit */
.create-form__actions {
  padding-top: var(--space-3);
}

.create-form__submit {
  width: 100%;
}

/* Notice sidebar */
.notice-list {
  list-style: none;
  padding: 0;
  margin: 0;
  display: flex;
  flex-direction: column;
  gap: var(--space-3);
}

.notice-list li {
  position: relative;
  padding-left: var(--space-4);
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  line-height: 1.5;
}

.notice-list li::before {
  content: '';
  position: absolute;
  left: 0;
  top: 8px;
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--color-primary);
}
</style>
