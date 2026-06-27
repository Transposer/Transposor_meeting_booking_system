<template>
  <header class="user-header">
    <div class="header-left">
      <button class="menu-toggle" @click="$emit('toggle-sidebar')" aria-label="切换菜单">
        <el-icon :size="22"><component :is="sidebarOpen ? 'Close' : 'Menu'" /></el-icon>
      </button>
      <h2 class="page-title">{{ title }}</h2>
    </div>

    <div class="header-right">
      <el-dropdown trigger="click" @command="handleCommand">
        <span class="user-trigger">
          <span class="user-name">{{ userName }}</span>
          <el-icon :size="14"><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item command="profile">
              <el-icon><User /></el-icon>个人中心
            </el-dropdown-item>
            <el-dropdown-item command="logout" divided>
              <el-icon><SwitchButton /></el-icon>退出登录
            </el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>
  </header>
</template>

<script setup>
import { computed } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessageBox } from 'element-plus'

defineProps({
  sidebarOpen: { type: Boolean, default: false }
})
defineEmits(['toggle-sidebar'])

const router = useRouter()
const userStore = useUserStore()

const title = computed(() => {
  const titles = {
    '/home': '首页',
    '/room-list': '会议室列表',
    '/rooms': '会议室列表',
    '/my-reservations': '我的预约',
    '/create-reservation': '预约会议室',
    '/profile': '个人中心'
  }
  return titles[router.currentRoute.value.path] || '会议预约系统'
})

const userName = computed(() => {
  return userStore.user?.realName || userStore.user?.username || '用户'
})

const handleCommand = async (cmd) => {
  if (cmd === 'profile') {
    router.push('/profile')
  } else if (cmd === 'logout') {
    try {
      await ElMessageBox.confirm('确定要退出登录吗？', '提示', {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      })
      userStore.logout()
      router.push('/login')
    } catch {}
  }
}
</script>

<style scoped>
.user-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: var(--color-header-height);
  padding: 0 var(--space-6);
  background: var(--color-header-bg);
  border-bottom: 1px solid var(--color-header-border);
  position: sticky;
  top: 0;
  z-index: 100;
}

.header-left {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.menu-toggle {
  display: none;
  background: none;
  border: none;
  cursor: pointer;
  color: var(--color-text-primary);
  padding: var(--space-2);
  border-radius: var(--radius-md);
  transition: background var(--transition-fast);
}
.menu-toggle:hover {
  background: var(--color-border-light);
}

.page-title {
  font-size: var(--font-size-lg);
  font-weight: 600;
  color: var(--color-text-primary);
  margin: 0;
}

.header-right {
  display: flex;
  align-items: center;
  gap: var(--space-3);
}

.user-trigger {
  display: flex;
  align-items: center;
  gap: var(--space-2);
  cursor: pointer;
  padding: var(--space-2) var(--space-3);
  border-radius: var(--radius-md);
  transition: background var(--transition-fast);
  font-size: var(--font-size-sm);
  color: var(--color-text-primary);
}
.user-trigger:hover {
  background: var(--color-border-light);
}

@media (max-width: 1023px) {
  .menu-toggle {
    display: flex;
  }
  .page-title {
    font-size: var(--font-size-base);
  }
}

@media (max-width: 640px) {
  .user-header {
    padding: 0 var(--space-4);
  }
}
</style>
