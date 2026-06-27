<template>
  <div class="login-page">
    <!-- Left panel: Branding -->
    <div class="login-brand">
      <div class="brand-content">
        <transition name="brand-fade" appear>
          <div class="brand-inner">
            <div class="brand-icon">
              <el-icon :size="48"><Lock /></el-icon>
            </div>
            <h1 class="brand-title">管理后台</h1>
            <p class="brand-subtitle">会议室预约管理系统</p>
          </div>
        </transition>
      </div>
    </div>

    <!-- Right panel: Form -->
    <div class="login-form-panel">
      <div class="form-container">
        <transition name="form-fade" appear>
          <div class="form-inner">
            <h2 class="form-title">管理员登录</h2>
            <p class="form-desc">请输入您的管理员账号和密码</p>

            <el-form
              ref="loginFormRef"
              :model="loginForm"
              :rules="rules"
              class="login-form"
              @keyup.enter="handleLogin"
            >
              <el-form-item prop="username">
                <el-input
                  v-model="loginForm.username"
                  placeholder="请输入管理员用户名"
                  :prefix-icon="'User'"
                  size="large"
                />
              </el-form-item>

              <el-form-item prop="password">
                <el-input
                  v-model="loginForm.password"
                  type="password"
                  placeholder="请输入密码"
                  :prefix-icon="'Lock'"
                  size="large"
                  show-password
                />
              </el-form-item>

              <el-form-item>
                <el-button
                  type="primary"
                  size="large"
                  class="login-btn"
                  :loading="loading"
                  @click="handleLogin"
                >
                  {{ loading ? '登录中...' : '登 录' }}
                </el-button>
              </el-form-item>
            </el-form>

            <div class="form-footer">
              <el-link type="info" :underline="false" @click="goToUserEnd">
                返回用户端
              </el-link>
            </div>
          </div>
        </transition>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { ElMessage } from 'element-plus'

const router = useRouter()
const userStore = useUserStore()

const loginFormRef = ref()
const loading = ref(false)

const loginForm = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

const handleLogin = async () => {
  if (!loginFormRef.value) return

  try {
    await loginFormRef.value.validate()
  } catch {
    return
  }

  loading.value = true
  try {
    const res = await api.post('/user/login', {
      username: loginForm.username,
      password: loginForm.password
    })

    if (res.code === 200) {
      if (res.data.user.userType !== 1) {
        ElMessage.error('只有管理员可以登录管理后台')
        return
      }

      userStore.setToken(res.data.token)
      userStore.setUser(res.data.user)
      ElMessage.success('登录成功')
      router.push('/dashboard')
    } else {
      ElMessage.error(res.message || '登录失败')
    }
  } catch (error) {
    ElMessage.error(error.message || '登录失败，请检查用户名和密码')
  } finally {
    loading.value = false
  }
}

function goToUserEnd() {
  const host = window.location.hostname
  const port = window.location.port
  const targetPort = port === '3001' ? '3000' : '3000'
  window.open(`http://${host}:${targetPort}`, '_blank')
}
</script>

<style scoped>
.login-page {
  display: flex;
  min-height: 100vh;
  background: var(--color-bg-white);
}

/* Left brand panel */
.login-brand {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, var(--color-sidebar-bg) 0%, var(--color-primary) 100%);
  position: relative;
  overflow: hidden;
}

.login-brand::before {
  content: '';
  position: absolute;
  top: -50%;
  left: -50%;
  width: 200%;
  height: 200%;
  background: radial-gradient(circle, rgba(255,255,255,0.03) 0%, transparent 60%);
  animation: brand-pulse 8s ease-in-out infinite;
}

@keyframes brand-pulse {
  0%, 100% { transform: scale(1); }
  50% { transform: scale(1.1); }
}

.brand-content {
  position: relative;
  z-index: 1;
  text-align: center;
  padding: var(--space-10);
}

.brand-inner {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: var(--space-4);
}

.brand-icon {
  width: 96px;
  height: 96px;
  background: rgba(255, 255, 255, 0.12);
  border-radius: var(--radius-xl);
  display: flex;
  align-items: center;
  justify-content: center;
  color: var(--color-text-inverse);
  margin-bottom: var(--space-2);
}

.brand-title {
  font-size: var(--font-size-3xl);
  font-weight: 700;
  color: var(--color-text-inverse);
  margin: 0;
  letter-spacing: 2px;
}

.brand-subtitle {
  font-size: var(--font-size-base);
  color: rgba(255, 255, 255, 0.7);
  margin: 0;
}

/* Right form panel */
.login-form-panel {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--color-bg-white);
}

.form-container {
  width: 100%;
  max-width: 420px;
  padding: var(--space-10);
}

.form-inner {
  display: flex;
  flex-direction: column;
  gap: var(--space-6);
}

.form-title {
  font-size: var(--font-size-2xl);
  font-weight: 700;
  color: var(--color-text-primary);
  margin: 0;
}

.form-desc {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  margin: 0;
  margin-top: calc(-1 * var(--space-4));
}

.login-form {
  width: 100%;
}

.login-btn {
  width: 100%;
  height: 44px;
  font-size: var(--font-size-base);
  font-weight: 600;
  border-radius: var(--radius-md);
}

.form-footer {
  text-align: center;
}

/* Entrance animations */
.brand-fade-enter-active {
  transition: all 0.6s ease-out;
}
.brand-fade-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

.form-fade-enter-active {
  transition: all 0.6s ease-out 0.2s;
}
.form-fade-enter-from {
  opacity: 0;
  transform: translateY(20px);
}

/* Mobile: stacked layout */
@media (max-width: 768px) {
  .login-page {
    flex-direction: column;
  }

  .login-brand {
    padding: var(--space-12) var(--space-6) var(--space-8);
    min-height: 240px;
  }

  .brand-icon {
    width: 64px;
    height: 64px;
  }

  .brand-icon :deep(.el-icon) {
    font-size: 32px !important;
  }

  .brand-title {
    font-size: var(--font-size-2xl);
  }

  .login-form-panel {
    flex: none;
    padding: 0;
  }

  .form-container {
    padding: var(--space-8) var(--space-6);
  }

  .form-title {
    font-size: var(--font-size-xl);
  }
}
</style>
