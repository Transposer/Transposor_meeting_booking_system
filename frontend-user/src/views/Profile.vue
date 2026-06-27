<template>
  <div class="profile-page">
    <AppPageHeader title="个人中心" subtitle="管理您的个人信息和账户设置" />

    <div class="profile-content">
      <!-- ===== Profile Info Card ===== -->
      <AppCard>
        <template #header>
          <span>基本信息</span>
        </template>

        <!-- Avatar Section -->
        <div class="profile-avatar-section">
          <div class="avatar-wrapper">
            <el-avatar :size="80" shape="circle" class="profile-avatar">
              {{ avatarLetter }}
            </el-avatar>
            <div class="avatar-overlay" @click="onAvatarClick">
              <el-icon :size="20"><Camera /></el-icon>
            </div>
          </div>
          <div class="avatar-info">
            <h3 class="avatar-name">{{ userStore.user?.realName || userStore.user?.username }}</h3>
            <el-tag
              :type="userTypeInfo?.type || 'info'"
              size="small"
              effect="plain"
            >
              {{ userTypeInfo?.text || '未知' }}
            </el-tag>
          </div>
        </div>

        <!-- Info Form -->
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="80px"
          class="info-form"
        >
          <el-form-item label="用户名">
            <el-input v-model="form.username" disabled />
            <span class="form-hint">用户名不可修改</span>
          </el-form-item>

          <el-form-item label="姓名" prop="realName">
            <el-input v-model="form.realName" placeholder="请输入真实姓名" />
          </el-form-item>

          <el-form-item label="邮箱" prop="email">
            <el-input v-model="form.email" placeholder="请输入邮箱地址" />
          </el-form-item>

          <el-form-item label="手机" prop="phone">
            <el-input v-model="form.phone" placeholder="请输入手机号码" />
          </el-form-item>

          <el-form-item>
            <div class="form-actions">
              <el-button type="primary" :loading="saving" @click="handleSave">
                {{ saving ? '保存中...' : '保存修改' }}
              </el-button>
              <el-button @click="handleReset">重置</el-button>
            </div>
          </el-form-item>
        </el-form>
      </AppCard>

      <!-- ===== Account Security Card ===== -->
      <AppCard>
        <template #header>
          <span>账户安全</span>
        </template>

        <div class="security-items">
          <div class="security-item">
            <div class="security-item-left">
              <el-icon class="security-icon"><Lock /></el-icon>
              <div>
                <span class="security-label">登录密码</span>
                <p class="security-desc">定期更换密码可以提高账户安全性</p>
              </div>
            </div>
            <el-button type="primary" plain size="small" @click="openPasswordDialog">
              修改密码
            </el-button>
          </div>
        </div>
      </AppCard>
    </div>

    <!-- Password Change Dialog -->
    <PasswordChangeDialog ref="passwordDialogRef" @success="onPasswordChanged" />
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { USER_TYPE_MAP } from '../utils/constants'
import { Camera, Lock } from '@element-plus/icons-vue'
import AppPageHeader from '../components/common/AppPageHeader.vue'
import AppCard from '../components/common/AppCard.vue'
import PasswordChangeDialog from '../components/common/PasswordChangeDialog.vue'

const userStore = useUserStore()

const formRef = ref()
const saving = ref(false)
const passwordDialogRef = ref()

/* ===== Form State ===== */
const form = reactive({
  username: '',
  realName: '',
  email: '',
  phone: ''
})

const rules = {
  realName: [
    { required: true, message: '请输入真实姓名', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  phone: [
    { required: true, message: '请输入手机号', trigger: 'blur' },
    { pattern: /^1[3-9]\d{9}$/, message: '请输入正确的手机号', trigger: 'blur' }
  ]
}

/* ===== Computed ===== */
const avatarLetter = computed(() => {
  const name = userStore.user?.realName || userStore.user?.username || ''
  return name ? name.charAt(0).toUpperCase() : 'U'
})

const userTypeInfo = computed(() => {
  const ut = userStore.user?.userType
  return ut !== undefined ? (USER_TYPE_MAP[ut] || null) : null
})

/* ===== Load User Data ===== */
const loadUserInfo = () => {
  const u = userStore.user
  if (!u) return
  form.username = u.username || ''
  form.realName = u.realName || ''
  form.email = u.email || ''
  form.phone = u.phone || ''
}

/* ===== Save Profile ===== */
const handleSave = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  saving.value = true
  try {
    const updateData = {
      realName: form.realName,
      email: form.email,
      phone: form.phone
    }
    await api.put('/user/update-info', updateData)
    const updatedUser = { ...userStore.user, ...updateData }
    userStore.setUser(updatedUser)
    ElMessage.success('个人信息保存成功')
  } catch {
    // Error messages handled by API interceptor
  } finally {
    saving.value = false
  }
}

/* ===== Reset Form ===== */
const handleReset = () => {
  loadUserInfo()
  formRef.value?.clearValidate()
}

/* ===== Password Change ===== */
const openPasswordDialog = () => {
  passwordDialogRef.value?.open()
}

const onPasswordChanged = () => {
  ElMessage.success('密码修改成功')
}

/* ===== Avatar Upload Placeholder ===== */
const onAvatarClick = () => {
  ElMessage.info('头像上传功能开发中')
}

/* ===== Mount ===== */
onMounted(async () => {
  try {
    await userStore.loadUser()
  } catch {
    // Silent fail — store already handles errors
  }
  loadUserInfo()
})
</script>

<style scoped>
.profile-page {
  max-width: 720px;
  margin: 0 auto;
}

.profile-content {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
}

/* ===== Avatar Section ===== */
.profile-avatar-section {
  display: flex;
  align-items: center;
  gap: var(--space-6);
  padding-bottom: var(--space-6);
  margin-bottom: var(--space-4);
  border-bottom: 1px solid var(--color-border-light);
}

.avatar-wrapper {
  position: relative;
  flex-shrink: 0;
}

.profile-avatar {
  background: var(--color-primary-light);
  color: var(--color-primary);
  font-weight: 700;
  font-size: var(--font-size-2xl);
}

.avatar-overlay {
  position: absolute;
  inset: 0;
  border-radius: var(--radius-full);
  background: rgba(0, 0, 0, 0.5);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-inverse);
  cursor: pointer;
  opacity: 0;
  transition: opacity var(--transition-fast);
}

.avatar-wrapper:hover .avatar-overlay {
  opacity: 1;
}

.avatar-info {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
}

.avatar-name {
  font-size: var(--font-size-lg);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

/* ===== Form ===== */
.info-form {
  width: 100%;
}

.form-hint {
  font-size: var(--font-size-xs);
  color: var(--color-text-placeholder);
  margin-left: var(--space-2);
}

.form-actions {
  display: flex;
  gap: var(--space-3);
  padding-top: var(--space-2);
}

/* ===== Security Section ===== */
.security-items {
  display: flex;
  flex-direction: column;
}

.security-item {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: var(--space-4) 0;
}

.security-item-left {
  display: flex;
  align-items: center;
  gap: var(--space-4);
}

.security-icon {
  font-size: var(--font-size-xl);
  color: var(--color-text-secondary);
  background: var(--color-info-light);
  padding: var(--space-2);
  border-radius: var(--radius-md);
}

.security-label {
  font-size: var(--font-size-sm);
  font-weight: 600;
  color: var(--color-text-primary);
  display: block;
}

.security-desc {
  font-size: var(--font-size-xs);
  color: var(--color-text-secondary);
  margin: var(--space-1) 0 0;
}

/* ===== Mobile Responsive ===== */
@media (max-width: 640px) {
  .profile-page {
    padding: 0 var(--space-4);
  }

  .profile-avatar-section {
    flex-direction: column;
    text-align: center;
  }

  .avatar-info {
    align-items: center;
  }

  .security-item {
    flex-direction: column;
    align-items: flex-start;
    gap: var(--space-3);
  }

  .security-item-left {
    width: 100%;
  }

  .form-hint {
    display: none;
  }
}
</style>
