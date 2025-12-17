<template>
  <div id="app">
    <!-- 侧边栏布局 -->
    <div class="layout-container" v-if="showSidebar">
      <!-- 侧边栏 -->
      <div class="sidebar" :class="{ 'hidden': sidebarHidden }">
        <div class="sidebar-header">
          <h2 class="logo">会议预约系统</h2>
          <el-button
            type="text"
            @click="toggleSidebar"
            class="sidebar-toggle-btn"
            :title="sidebarHidden ? '展开侧边栏' : '关闭侧边栏'"
          >
            <el-icon><Menu v-if="sidebarHidden" /><Close v-else /></el-icon>
          </el-button>
        </div>
        
        <!-- 自定义菜单 -->
        <div class="custom-menu" v-show="!sidebarHidden">
          <div 
            class="menu-item" 
            :class="{ 'active': activeMenu === '/' }"
            @click="navigateTo('/')"
          >
            <el-icon><House /></el-icon>
            <span>主页</span>
          </div>
          <div 
            class="menu-item" 
            :class="{ 'active': activeMenu === '/room-list' }"
            @click="navigateTo('/room-list')"
          >
            <el-icon><OfficeBuilding /></el-icon>
            <span>会议室列表</span>
          </div>
          <div 
            class="menu-item" 
            :class="{ 'active': activeMenu === '/my-reservations' }"
            @click="navigateTo('/my-reservations')"
          >
            <el-icon><Document /></el-icon>
            <span>我的预约</span>
          </div>
          <div 
            class="menu-item" 
            :class="{ 'active': activeMenu === '/create-reservation' }"
            @click="navigateTo('/create-reservation')"
          >
            <el-icon><Plus /></el-icon>
            <span>新建预约</span>
          </div>
          <div 
            class="menu-item" 
            :class="{ 'active': activeMenu === '/profile' }"
            @click="navigateTo('/profile')"
          >
            <el-icon><User /></el-icon>
            <span>个人中心</span>
          </div>
        </div>
      </div>
      
      <!-- 主内容区域 -->
      <div class="main-content" :class="{ 'full-width': sidebarHidden }">
        <div class="header">
          <div class="header-left">
            <!-- 侧边栏控制按钮 -->
            <el-button
              type="text"
              @click="toggleSidebar"
              class="sidebar-control-btn"
              :title="sidebarHidden ? '展开侧边栏' : '关闭侧边栏'"
            >
              <el-icon><Menu v-if="sidebarHidden" /><Close v-else /></el-icon>
            </el-button>
            <span class="page-title">{{ currentPageTitle }}</span>
          </div>
          <div class="header-right">
            <el-dropdown @command="handleCommand">
              <span class="user-info">
                <el-icon><User /></el-icon>
                {{ userName }}
                <el-icon><ArrowDown /></el-icon>
              </span>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">个人中心</el-dropdown-item>
                  <el-dropdown-item command="toggleSidebar">侧边栏设置</el-dropdown-item>
                  <el-dropdown-item command="logout">退出登录</el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
        
        <div class="content-wrapper">
          <router-view />
        </div>
      </div>
    </div>
    
    <!-- 无侧边栏布局（登录页等） -->
    <router-view v-else />
  </div>
</template>

<script>
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { 
  House, 
  OfficeBuilding, 
  Document, 
  Plus, 
  User, 
  ArrowDown,
  Close,
  Menu
} from '@element-plus/icons-vue'

export default {
  name: 'App',
  components: {
    House,
    OfficeBuilding,
    Document,
    Plus,
    User,
    ArrowDown,
    Close,
    Menu
  },
  setup() {
    const router = useRouter()
    const route = useRoute()
    
    const sidebarHidden = ref(false)
    const userName = ref('普通用户')
    
    // 需要显示侧边栏的路由
    const showSidebar = computed(() => {
      const hideSidebarRoutes = ['/login', '/register']
      return !hideSidebarRoutes.includes(route.path)
    })
    
    // 当前激活的菜单项
    const activeMenu = computed(() => {
      return route.path
    })
    
    // 当前页面标题
    const currentPageTitle = computed(() => {
      const titles = {
        '/': '主页',
        '/room-list': '会议室列表',
        '/my-reservations': '我的预约',
        '/create-reservation': '新建预约',
        '/profile': '个人中心'
      }
      return titles[route.path] || '会议预约系统'
    })
    
    // 切换侧边栏显示/隐藏状态
    const toggleSidebar = () => {
      sidebarHidden.value = !sidebarHidden.value
      // 保存状态到localStorage
      localStorage.setItem('sidebarHidden', JSON.stringify(sidebarHidden.value))
    }
    
    // 处理下拉菜单命令
    const handleCommand = (command) => {
      if (command === 'profile') {
        router.push('/profile')
      } else if (command === 'toggleSidebar') {
        toggleSidebar()
      } else if (command === 'logout') {
        // 退出登录逻辑
        localStorage.removeItem('token')
        router.push('/login')
      }
    }
    
    // 自定义菜单导航
    const navigateTo = (path) => {
      router.push(path)
    }
    
    onMounted(() => {
      // 从localStorage获取用户信息
      const userInfo = localStorage.getItem('userInfo')
      if (userInfo) {
        try {
          const user = JSON.parse(userInfo)
          userName.value = user.name || '普通用户'
        } catch (error) {
          console.error('解析用户信息失败:', error)
        }
      }
      
      // 从localStorage获取侧边栏状态设置
      const savedSidebarHidden = localStorage.getItem('sidebarHidden')
      if (savedSidebarHidden !== null) {
        sidebarHidden.value = JSON.parse(savedSidebarHidden)
      }
    })
    
    return {
      sidebarHidden,
      userName,
      showSidebar,
      activeMenu,
      currentPageTitle,
      toggleSidebar,
      handleCommand,
      navigateTo
    }
  }
}
</script>

<style>
#app {
  font-family: Avenir, Helvetica, Arial, sans-serif;
  -webkit-font-smoothing: antialiased;
  -moz-osx-font-smoothing: grayscale;
  color: #2c3e50;
}

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

body {
  background-color: #f5f5f5;
}

/* 侧边栏布局样式 */
.layout-container {
  display: flex;
  height: 100vh;
}

.sidebar {
  width: 180px;
  background-color: #f8e1e7;
  transition: width 0.3s;
  overflow: hidden;
  border-right: 1px solid #f0c6d0;
}

.sidebar.hidden {
  width: 0;
}

.sidebar-header {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 15px;
  border-bottom: 1px solid #f0c6d0;
  background-color: #f5d5de;
}

.logo {
  color: #8a4b76;
  font-size: 16px;
  font-weight: bold;
}

.sidebar-toggle-btn {
  color: #8a4b76;
  font-size: 14px;
}

.sidebar-toggle-btn:hover {
  color: #d81b60;
}

.custom-menu {
  height: calc(100vh - 60px);
  overflow-y: auto;
}

.menu-item {
  height: 50px;
  line-height: 50px;
  padding: 0 15px;
  display: flex;
  align-items: center;
  cursor: pointer;
  border-bottom: 1px solid #f0c6d0;
  color: #8a4b76;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.3s;
}

.menu-item:hover {
  background-color: #f5d5de;
  color: #d81b60;
}

.menu-item.active {
  background-color: #f0c6d0;
  color: #d81b60;
}

.menu-item .el-icon {
  margin-right: 8px;
  font-size: 16px;
}

.menu-item span {
  display: inline-block;
  opacity: 1;
  visibility: visible;
}

.main-content {
  flex: 1;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  transition: margin-left 0.3s;
}

.main-content.full-width {
  margin-left: 0;
}

.header {
  height: 60px;
  background-color: #fff;
  border-bottom: 1px solid #e6e6e6;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.1);
}

.header-left {
  display: flex;
  align-items: center;
}

.sidebar-control-btn {
  font-size: 18px;
  margin-right: 20px;
  color: #8a4b76;
}

.sidebar-control-btn:hover {
  color: #d81b60;
}

.page-title {
  font-size: 18px;
  font-weight: bold;
  color: #303133;
}

.header-right {
  display: flex;
  align-items: center;
}

.user-info {
  display: flex;
  align-items: center;
  cursor: pointer;
  color: #606266;
  font-size: 14px;
}

.user-info .el-icon {
  margin-right: 5px;
}

.content-wrapper {
  flex: 1;
  padding: 20px;
  overflow-y: auto;
  background-color: #fafafa;
}

/* 响应式设计 */
@media (max-width: 768px) {
  .sidebar {
    width: 180px;
  }
  
  .sidebar.hidden {
    width: 0;
  }
}
</style>