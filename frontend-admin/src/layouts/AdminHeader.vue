<template>
  <header class="admin-header">
    <div class="header-left">
      <el-button
        class="toggle-btn"
        :icon="sidebarOpen ? 'Close' : 'Menu'"
        text
        @click="$emit('toggle-sidebar')"
      />
      <el-breadcrumb separator="/" class="header-breadcrumb">
        <el-breadcrumb-item :to="{ path: '/dashboard' }">首页</el-breadcrumb-item>
        <el-breadcrumb-item>{{ pageTitle }}</el-breadcrumb-item>
      </el-breadcrumb>
    </div>

    <div class="header-right">
      <span class="welcome-text">
        欢迎，{{ userStore.user?.realName || userStore.user?.username || '管理员' }}
      </span>
      <el-tooltip content="退出登录" placement="bottom">
        <el-button
          class="logout-btn"
          icon="SwitchButton"
          text
          @click="handleLogout"
        />
      </el-tooltip>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessageBox, ElMessage } from 'element-plus'

defineProps({
  sidebarOpen: { type: Boolean, default: false }
})

defineEmits(['toggle-sidebar'])

const route = useRoute()
const router = useRouter()
const userStore = useUserStore()

const titleMap = {
  '/dashboard': '仪表盘',
  '/rooms': '会议室管理',
  '/reservations': '预约管理',
  '/users': '用户管理'
}

const pageTitle = computed(() => {
  return titleMap[route.path] || '未知页面'
})

const handleLogout = async () => {
  try {
    await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })
    userStore.logout()
    ElMessage.success('已退出登录')
    router.push('/login')
  } catch {
    // User cancelled
  }
}
</script>

<style scoped>
.admin-header {
  height: var(--color-header-height);
  background: var(--color-header-bg);
  border-bottom: 1px solid var(--color-header-border);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 var(--space-5);
  flex-shrink: 0;
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  min-width: 0;
}

.toggle-btn {
  font-size: var(--font-size-lg);
  padding: var(--space-1);
  flex-shrink: 0;
}

.header-breadcrumb {
  white-space: nowrap;
}

.header-right {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  flex-shrink: 0;
}

.welcome-text {
  font-size: var(--font-size-sm);
  color: var(--color-text-secondary);
  white-space: nowrap;
}

.logout-btn {
  font-size: var(--font-size-lg);
  color: var(--color-text-secondary);
}
.logout-btn:hover {
  color: var(--color-danger);
}

@media (max-width: 768px) {
  .admin-header {
    padding: 0 var(--space-3);
  }

  .welcome-text {
    display: none;
  }

  .header-breadcrumb :deep(.el-breadcrumb__separator) {
    margin: 0 var(--space-1);
  }
}
</style>
