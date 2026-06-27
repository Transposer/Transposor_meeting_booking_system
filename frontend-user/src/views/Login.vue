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

    <!-- Right Login Panel -->
    <div class="auth-panel">
      <div class="auth-card">
        <div class="auth-card-header">
          <h2 class="auth-card-title">欢迎登录</h2>
          <p class="auth-card-subtitle">请输入您的账号信息</p>
        </div>

        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          class="auth-form"
          @keyup.enter="handleLogin"
        >
          <el-form-item prop="username">
            <el-input
              v-model="form.username"
              placeholder="请输入用户名"
              size="large"
            >
              <template #prefix>
                <el-icon><User /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item prop="password">
            <el-input
              v-model="form.password"
              type="password"
              placeholder="请输入密码"
              size="large"
              show-password
            >
              <template #prefix>
                <el-icon><Lock /></el-icon>
              </template>
            </el-input>
          </el-form-item>

          <el-form-item>
            <el-button
              type="primary"
              size="large"
              class="auth-submit-btn"
              :loading="loading"
              @click="handleLogin"
            >
              {{ loading ? '登录中...' : '登 录' }}
            </el-button>
          </el-form-item>
        </el-form>

        <div class="auth-footer">
          <span>还没有账号？</span>
          <el-link type="primary" :underline="false" @click="$router.push('/register')">立即注册</el-link>
        </div>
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
import { User, Lock } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref()
const loading = ref(false)

const form = reactive({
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
  if (!formRef.value) return
  const valid = await formRef.value.validate().catch(() => false)
  if (!valid) return

  loading.value = true
  try {
    const res = await api.post('/user/login', form)
    userStore.setToken(res.token)
    userStore.setUser(res.user)
    ElMessage.success('登录成功')
    router.push('/home')
  } catch {
    // Error messages handled by API interceptor
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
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

/* ===== Login Panel ===== */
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
  max-width: 420px;
  background: var(--color-bg-white);
  border-radius: var(--radius-xl);
  box-shadow: var(--shadow-lg);
  padding: var(--space-10) var(--space-8);
  animation: fadeInUp 0.6s ease 0.2s both;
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
    min-height: 200px;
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
    width: 36px !important;
    height: 36px !important;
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
    padding-top: var(--space-8);
  }

  .auth-card {
    max-width: 100%;
    padding: var(--space-6) var(--space-5);
    box-shadow: var(--shadow-md);
  }

  .auth-card-title {
    font-size: var(--font-size-xl);
  }
}
</style>
