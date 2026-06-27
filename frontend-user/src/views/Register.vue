<template>
  <div class="auth-page">
    <!-- Left Brand Panel -->
    <div class="auth-brand">
      <div class="brand-content">
        <div class="brand-icon">
          <el-icon :size="48"><Calendar /></el-icon>
        </div>
        <h1 class="brand-title">会议预约系统</h1>
        <p class="brand-tagline">高效便捷的会议室预约管理平台</p>
      </div>
    </div>

    <!-- Right Register Panel -->
    <div class="auth-panel">
      <div class="auth-card">
        <div class="auth-card-header">
          <h2 class="auth-card-title">创建账号</h2>
          <p class="auth-card-subtitle">填写以下信息完成注册</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          class="auth-form"
          @keyup.enter="handleRegister"
        >
          <!-- Username -->
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="用户名（3-20个字符）"
              size="large"
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <!-- Password -->
          <el-form-item prop="password" class="password-item">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="密码（6-20个字符）"
              size="large"
              show-password
              @input="onPasswordInput"
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
            <!-- Password Strength Indicator -->
            <div v-if="form.password" class="password-strength">
              <div class="strength-bar">
                <div
                  class="strength-bar-fill"
                  :style="{ width: strength.width, background: strength.color }"
                />
              </div>
              <span class="strength-label" :style="{ color: strength.color }">
                {{ strength.text }}
              </span>
            </div>
          </el-form-item>

          <!-- Confirm Password -->
          <el-form-item prop="confirmPassword">
            <el-input
              v-model="form.confirmPassword"
              type="password"
              placeholder="请确认密码"
              size="large"
              show-password
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <!-- Real Name -->
          <el-form-item prop="realName">
            <el-input
              v-model="form.realName"
              placeholder="真实姓名"
              size="large"
            >
              <template #prefix>
                <el-icon><UserFilled /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <!-- Email -->
          <el-form-item prop="email">
            <el-input
              v-model="form.email"
              placeholder="邮箱地址"
              size="large"
            >
              <template #prefix>
                <el-icon><Message /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <!-- Phone -->
          <el-form-item prop="phone">
            <el-input
              v-model="form.phone"
              placeholder="手机号码"
              size="large"
            >
              <template #prefix>
                <el-icon><Iphone /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <!-- Submit -->
          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="auth-submit-btn"
              :loading="loading"
              @click="handleRegister"
            >
              {{ loading ? '注册中...' : '注 册' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="auth-footer">
          <span>已有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/login')">立即登录</el-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed } from 'vue'
import { useRouter } from 'vue-router'
import api from '../utils/api'
import { ElMessage } from 'element-plus'
import { User, Lock, UserFilled, Message, Iphone } from '@element-plus/icons-vue'

const router = useRouter()

const formRef = ref()
const loading = ref(false)

const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  realName: '',
  email: '',
  phone: ''
})

/* ===== Password Strength ===== */
const passwordStrength = computed(() => {
  const pwd = form.password
  if (!pwd) return { level: 0, text: '', color: 'transparent', width: '0%' }

  let score = 0
  if (pwd.length >= 6) score++
  if (pwd.length >= 8) score++
  if (/[a-z]/.test(pwd)) score++
  if (/[A-Z]/.test(pwd)) score++
  if (/\d/.test(pwd)) score++
  if (/[^a-zA-Z\d]/.test(pwd)) score++

  if (score <= 2) return { level: 1, text: '弱', color: 'var(--color-danger)', width: '33.3%' }
  if (score <= 4) return { level: 2, text: '中', color: 'var(--color-warning)', width: '66.6%' }
  return { level: 3, text: '强', color: 'var(--color-success)', width: '100%' }
})

const strength = passwordStrength

const onPasswordInput = () => {
  // Trigger reactivity for computed
}

/* ===== Validation Rules ===== */
const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度在 3 到 20 个字符', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, max: 20, message: '密码长度在 6 到 20 个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ],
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

/* ===== Register ===== */
const handleRegister = async () => {
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const { confirmPassword, ...submitData } = form
    await api.post('/user/register', submitData)
    ElMessage.success('注册成功，请登录')
    router.push('/login')
  } catch {
    // Error messages handled by API interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
/* Share auth-page, auth-brand, brand-content, auth-panel, auth-card,
   auth-card-header, auth-card-title, auth-card-subtitle, auth-form,
   auth-submit-btn, auth-footer styles with Login.vue.
   Scoped styles are duplicated here for encapsulation. */

.auth-page {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg);
}

/* ===== Brand Panel ===== */
.auth-brand {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-primary) 0%, #7C3AED 100%);
  position: relative;
  overflow: hidden;
}

.auth-brand::before {
  content: '';
  position: absolute;
  top: -50%;
  right: -50%;
  width: 100%;
  height: 100%;
  background: radial-gradient(circle, rgba(255,255,255,0.08) 0%, transparent 70%);
  pointer-events: none;
}

.brand-content {
  text-align: center;
  color: var(--color-text-inverse);
  padding: var(--space-8);
  animation: fadeInUp 0.8s ease;
}

.brand-icon {
  margin-bottom: var(--space-6);
  opacity: 0.9;
}

.brand-title {
  font-size: var(--font-size-3xl);
  font-weight: 700;
  margin: 0 0 var(--space-3);
  letter-spacing: 2px;
}

.brand-tagline {
  font-size: var(--font-size-base);
  opacity: 0.85;
  margin: 0;
  font-weight: 400;
}

/* ===== Register Panel ===== */
.auth-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: var(--space-6);
  background: var(--color-bg);
}

.auth-card {
  width: 100%;
  max-width: 440px;
  background: var(--color-bg-white);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-lg);
  padding: var(--space-10) var(--space-8);
  animation: fadeInUp 0.6s ease 0.2s both;
  max-height: 90vh;
  overflow-y: auto;
}

.auth-card-header {
  text-align: center;
  margin-bottom: var(--space-8);
}

.auth-card-title {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0 0 var(--space-2);
}

.auth-card-subtitle {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin: 0;
}

.auth-form {
  width: 100%;
}

.auth-form .el-form-item:last-child {
  margin-bottom: 0;
}

.auth-submit-btn {
  width: 100%;
  height: 44px;
  font-size: var(--font-size-base);
  font-weight: 600;
  letter-spacing: 2px;
  border-radius: var(--radius-md);
}

.auth-footer {
  text-align: center;
  margin-top: var(--space-6);
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
}

.auth-footer .el-link {
  font-size: var(--font-size-sm);
  margin-left: var(--space-1);
}

/* ===== Password Strength Indicator ===== */
.password-strength {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  margin-top: var(--space-2);
}

.strength-bar {
  flex: 1;
  height: 4px;
  background: var(--color-border);
  border-radius: var(--radius-full);
  overflow: hidden;
}

.strength-bar-fill {
  height: 100%;
  border-radius: var(--radius-full);
  transition: all var(--transition-normal);
}

.strength-label {
  font-size: var(--font-size-xs);
  font-weight: 500;
  min-width: 20px;
  text-align: right;
}

/* ===== Animations ===== */
@keyframes fadeInUp {
  from {
    opacity: 0;
    transform: translateY(20px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}

/* ===== Mobile Responsive ===== */
@media (max-width: 767px) {
  .auth-page {
    flex-direction: column;
  }

  .auth-brand {
    min-height: 160px;
    padding: var(--space-6);
    align-items: flex-end;
  }

  .brand-content {
    padding: 0;
  }

  .brand-icon {
    margin-bottom: var(--space-4);
  }

  .brand-icon :deep(.el-icon) {
    width: 32px !important;
    height: 32px !important;
  }

  .brand-title {
    font-size: var(--font-size-2xl);
  }

  .brand-tagline {
    font-size: var(--font-size-sm);
  }

  .auth-panel {
    padding: var(--space-4);
    align-items: flex-start;
    padding-top: var(--space-6);
  }

  .auth-card {
    max-width: 100%;
    padding: var(--space-6) var(--space-5);
    box-shadow: var(--shadow-md);
    max-height: none;
    overflow-y: visible;
  }

  .auth-card-title {
    font-size: var(--font-size-xl);
  }
}
</style>
