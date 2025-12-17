<template>
  <div class="home-container" @click="handleOutsideClick">
    <el-container>
      <!-- 头部 -->
      <el-header class="header">
        <div class="header-left">
          <h1>会议预约系统</h1>
        </div>
        <div class="header-right" @click.stop>
          <!-- 可点击的欢迎文本 -->
          <span 
            class="welcome-text" 
            @click="toggleUserInfo"
            :class="{ active: showUserInfo }"
          >
            欢迎，{{ userStore.user?.realName || userStore.user?.username }}
          </span>
          
          <!-- 用户信息卡片 -->
          <div v-if="showUserInfo" class="user-info-card">
            <div class="user-info-header">
              <h3>用户信息</h3>
              <el-icon @click="toggleUserInfo" class="close-icon"><Close /></el-icon>
            </div>
            <div class="user-info-content">
              <div class="info-item">
                <span class="label">用户名：</span>
                <span class="value">{{ userStore.user?.username }}</span>
              </div>
              <div class="info-item" v-if="userStore.user?.realName">
                <span class="label">真实姓名：</span>
                <span class="value">{{ userStore.user?.realName }}</span>
              </div>
              <div class="info-item">
                <span class="label">邮箱：</span>
                <span class="value">{{ userStore.user?.email || '未设置' }}</span>
              </div>
              <div class="info-item" v-if="userStore.user?.phone">
                <span class="label">手机号：</span>
                <span class="value">{{ userStore.user?.phone }}</span>
              </div>
              <div class="info-item">
                <span class="label">角色：</span>
                <span class="value">{{ userStore.user?.userType === 1 ? '管理员' : '普通用户' }}</span>
              </div>
              <div class="info-item">
                <span class="label">注册时间：</span>
                <span class="value">{{ formatDate(userStore.user?.createTime) }}</span>
              </div>
              
              <!-- 操作按钮区域 -->
              <div class="action-buttons">
                <el-button type="primary" @click="showUserInfoDialog = true" size="small">
                  查看/修改信息
                </el-button>
                <el-button type="warning" @click="showChangePasswordDialog = true" size="small">
                  修改密码
                </el-button>
                <el-button type="danger" @click="handleLogout" size="small">
                  退出登录
                </el-button>
              </div>
            </div>
          </div>
        </div>
      </el-header>
      
      <!-- 主体内容 -->
      <el-main class="main">
        <!-- 欢迎区域 -->
        <div class="welcome-section">
          <div class="welcome-content">
            <h2>欢迎使用会议预约系统</h2>
            <p>今天是 {{ currentDate }}，祝您工作愉快！</p>
          </div>
        </div>
        
        <!-- 预约信息区域 -->
        <div class="reservation-section">
          <el-row :gutter="20">
            <!-- 今日预约 -->
            <el-col :span="12">
              <el-card class="reservation-card today-card">
                <template #header>
                  <div class="card-header">
                    <el-icon><Calendar /></el-icon>
                    <span>今日预约</span>
                    <el-tag type="primary" size="small">{{ todayReservations.length }} 个</el-tag>
                  </div>
                </template>
                <div class="reservation-list">
                  <div v-if="todayReservations.length === 0" class="empty-state">
                    <el-icon size="40" color="#C0C4CC"><Calendar /></el-icon>
                    <p>今日暂无预约</p>
                    <el-button type="primary" @click="$router.push('/create-reservation')" size="small">
                      立即预约
                    </el-button>
                  </div>
                  <div v-else>
                    <div v-for="reservation in todayReservations" :key="reservation.id" class="reservation-item">
                      <div class="reservation-info">
                        <div class="reservation-title">{{ reservation.title }}</div>
                        <div class="reservation-detail">
                          <span class="room-name">{{ reservation.roomName }}</span>
                          <span class="time">{{ formatTime(reservation.startTime) }} - {{ formatTime(reservation.endTime) }}</span>
                        </div>
                      </div>
                      <el-tag :type="getStatusType(reservation.status)" size="small">
                        {{ getStatusText(reservation.status) }}
                      </el-tag>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>
            
            <!-- 最近预约 -->
            <el-col :span="12">
              <el-card class="reservation-card recent-card">
                <template #header>
                  <div class="card-header">
                    <el-icon><Clock /></el-icon>
                    <span>最近预约</span>
                  </div>
                </template>
                <div class="reservation-list">
                  <div v-if="recentReservations.length === 0" class="empty-state">
                    <el-icon size="40" color="#C0C4CC"><Clock /></el-icon>
                    <p>暂无预约记录</p>
                    <el-button type="primary" @click="$router.push('/create-reservation')" size="small">
                      立即预约
                    </el-button>
                  </div>
                  <div v-else>
                    <div v-for="reservation in recentReservations.slice(0, 5)" :key="reservation.id" class="reservation-item">
                      <div class="reservation-info">
                        <div class="reservation-title">{{ reservation.title }}</div>
<div class="reservation-detail">
                          <span class="room-name">{{ reservation.roomName }}</span>
                          <span class="date">{{ formatDate(reservation.startTime) }}</span>
                        </div>
                      </div>
                      <el-tag :type="getStatusType(reservation.status)" size="small">
                        {{ getStatusText(reservation.status) }}
                      </el-tag>
                    </div>
                  </div>
                </div>
              </el-card>
            </el-col>
          </el-row>
        </div>
        
        <!-- 功能快捷卡片 -->
        <div class="action-section">
          <h3 class="section-title">快捷功能</h3>
          <el-row :gutter="20">
            <el-col :span="6">
              <el-card class="action-card" @click="$router.push('/rooms')" shadow="hover">
                <div class="card-content">
                  <div class="card-icon building">
                    <el-icon size="32"><OfficeBuilding /></el-icon>
                  </div>
                  <h3>会议室列表</h3>
                  <p>查看所有可用会议室</p>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="action-card" @click="$router.push('/create-reservation')" shadow="hover">
                <div class="card-content">
                  <div class="card-icon calendar">
                    <el-icon size="32"><Calendar /></el-icon>
                  </div>
                  <h3>预约会议室</h3>
                  <p>创建新的会议预约</p>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="action-card" @click="$router.push('/my-reservations')" shadow="hover">
                <div class="card-content">
                  <div class="card-icon list">
                    <el-icon size="32"><List /></el-icon>
                  </div>
                  <h3>我的预约</h3>
                  <p>查看我的预约记录</p>
                </div>
              </el-card>
            </el-col>
            <el-col :span="6">
              <el-card class="action-card" @click="handleQuickReservation" shadow="hover">
                <div class="card-content">
                  <div class="card-icon lightning">
                    <el-icon size="32"><Lightning /></el-icon>
                  </div>
                  <h3>快速预约</h3>
                  <p>一键快速预约会议室</p>
                </div>
              </el-card>
            </el-col>
          </el-row>
          
          <!-- 管理员专属功能卡片 -->
          <div v-if="userStore.isAdmin" class="admin-section">
            <h3 class="section-title">管理员功能</h3>
            <el-row :gutter="20">
              <el-col :span="6">
                <el-card class="action-card admin-card" @click="goToAdminPanel" shadow="hover">
                  <div class="card-content">
                    <div class="card-icon user">
                      <el-icon size="32"><User /></el-icon>
                    </div>
                    <h3>用户管理</h3>
                    <p>管理系统用户</p>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card admin-card" @click="goToRoomManagement" shadow="hover">
                  <div class="card-content">
                    <div class="card-icon setting">
                      <el-icon size="32"><Setting /></el-icon>
                    </div>
                    <h3>会议室管理</h3>
                    <p>管理会议室信息</p>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card admin-card" @click="goToReservationManagement" shadow="hover">
                  <div class="card-content">
                    <div class="card-icon document">
                      <el-icon size="32"><Document /></el-icon>
                    </div>
                    <h3>预约管理</h3>
                    <p>管理所有预约</p>
                  </div>
                </el-card>
              </el-col>
              <el-col :span="6">
                <el-card class="action-card admin-card" @click="goToStatistics" shadow="hover">
                  <div class="card-content">
                    <div class="card-icon data-analysis">
                      <el-icon size="32"><DataAnalysis /></el-icon>
                    </div>
                    <h3>数据统计</h3>
                    <p>查看系统数据仪表盘</p>
                  </div>
                </el-card>
              </el-col>
            </el-row>
          </div>
        </div>
      </el-main>
    </el-container>

    <!-- 用户信息编辑对话框 -->
    <el-dialog
      v-model="showUserInfoDialog"
      title="修改个人信息"
      width="500px"
      :before-close="handleCloseUserInfoDialog"
    >
      <el-form :model="userForm" label-width="80px">
        <el-form-item label="用户名">
          <el-input v-model="userForm.username" disabled />
        </el-form-item>
        <el-form-item label="真实姓名">
          <el-input v-model="userForm.realName" placeholder="请输入真实姓名" />
        </el-form-item>
        <el-form-item label="邮箱">
          <el-input v-model="userForm.email" placeholder="请输入邮箱地址" />
        </el-form-item>
        <el-form-item label="手机号">
          <el-input v-model="userForm.phone" placeholder="请输入手机号" />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleCloseUserInfoDialog">取消</el-button>
          <el-button type="primary" @click="updateUserInfo" :loading="updatingUserInfo">
            保存
          </el-button>
        </span>
      </template>
    </el-dialog>

    <!-- 修改密码对话框 -->
    <el-dialog
      v-model="showChangePasswordDialog"
      title="修改密码"
      width="500px"
      :before-close="handleClosePasswordDialog"
    >
      <el-form :model="passwordForm" label-width="100px" :rules="passwordRules" ref="passwordFormRef">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input v-model="passwordForm.oldPassword" type="password" placeholder="请输入原密码" show-password />
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input v-model="passwordForm.newPassword" type="password" placeholder="请输入新密码" show-password />
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input v-model="passwordForm.confirmPassword" type="password" placeholder="请再次输入新密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <span class="dialog-footer">
          <el-button @click="handleClosePasswordDialog">取消</el-button>
          <el-button type="primary" @click="changePassword" :loading="changingPassword">
            确认修改
          </el-button>
        </span>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { useRouter } from 'vue-router'
import { useUserStore } from '../stores/user'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ref, onMounted, onUnmounted, reactive, computed } from 'vue'
import { 
  Close, User, Setting, Document, OfficeBuilding, Calendar, List, 
  Clock, Lightning, DataAnalysis 
} from '@element-plus/icons-vue'
import api from '../utils/api'

export default {
  name: 'Home',
  components: {
    Close,
    User,
    Setting,
    Document,
    OfficeBuilding,
    Calendar,
    List,
    Clock,
    Lightning,
    DataAnalysis
  },
  setup() {
    const router = useRouter()
    const userStore = useUserStore()
    const showUserInfo = ref(false)
    const showUserInfoDialog = ref(false)
    const showChangePasswordDialog = ref(false)
    const updatingUserInfo = ref(false)
    const changingPassword = ref(false)
    const passwordFormRef = ref()
    const reservations = ref([])
    const loadingReservations = ref(false)
const userForm = reactive({
      username: '',
      realName: '',
      email: '',
      phone: ''
    })
    
    const passwordForm = reactive({
      oldPassword: '',
      newPassword: '',
      confirmPassword: ''
    })
    
    const passwordRules = {
      oldPassword: [
        { required: true, message: '请输入原密码', trigger: 'blur' }
      ],
      newPassword: [
        { required: true, message: '请输入新密码', trigger: 'blur' },
        { min: 6, message: '密码长度至少6位', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请确认新密码', trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
if (value !== passwordForm.newPassword) {
              callback(new Error('两次输入的密码不一致'))
            } else {
              callback()
            }
          },
          trigger: 'blur'
        }
      ]
    }
    
    // 计算属性
    const currentDate = computed(() => {
      const now = new Date()
      return now.toLocaleDateString('zh-CN', {
        year: 'numeric',
        month: 'long',
        day: 'numeric',
        weekday: 'long'
      })
    })
    
    const todayReservations = computed(() => {
      const today = new Date().toISOString().split('T')[0]
      return reservations.value.filter(reservation => {
        const reservationDate = new Date(reservation.startTime).toISOString().split('T')[0]
        return reservationDate === today
      })
    })
    
    const recentReservations = computed(() => {
      return reservations.value.slice(0, 10) // 显示最近的10条记录
    })
    
    // 方法
    const toggleUserInfo = () => {
      showUserInfo.value = !showUserInfo.value
    }
    
    const handleOutsideClick = (event) => {
if (showUserInfo.value) {
        showUserInfo.value = false
      }
    }
    
    const formatDate = (dateString) => {
      if (!dateString) return '未知'
      try {
        const date = new Date(dateString)
        return date.toLocaleDateString('zh-CN')
      } catch {
        return dateString
      }
    }
    
    const formatTime = (dateString) => {
      if (!dateString) return '未知'
      try {
        const date = new Date(dateString)
        return date.toLocaleTimeString('zh-CN', {
          hour: '2-digit',
          minute: '2-digit'
        })
      } catch {
        return dateString
      }
    }
    
    const getStatusType = (status) => {
      const statusMap = {
        0: 'info',    // 待审核
        1: 'success', // 已通过
        2: 'danger',  // 已拒绝
        3: 'warning'  // 已取消
      }
      return statusMap[status] || 'info'
    }
    
    const getStatusText = (status) => {
      const statusMap = {
        0: '待审核',
        1: '已通过',
        2: '已拒绝',
        3: '已取消'
      }
      return statusMap[status] || '未知'
    }
    
    const handleCloseUserInfoDialog = () => {
      showUserInfoDialog.value = false
      resetUserForm()
    }
    
    const handleClosePasswordDialog = () => {
      showChangePasswordDialog.value = false
      resetPasswordForm()
    }
    
    const resetUserForm = () => {
      if (userStore.user) {
        userForm.username = userStore.user.username || ''
        userForm.realName = userStore.user.realName || ''
        userForm.email = userStore.user.email || ''
        userForm.phone = userStore.user.phone || ''
      }
    }
    
    const resetPasswordForm = () => {
      passwordForm.oldPassword = ''
      passwordForm.newPassword = ''
      passwordForm.confirmPassword = ''
      if (passwordFormRef.value) {
        passwordFormRef.value.clearValidate()
      }
    }
    
    const updateUserInfo = async () => {
      try {
        updatingUserInfo.value = true
        
        const response = await api.put('/user/update-info', userForm)
        if (response.code === 200) {
          // 更新本地存储的用户信息
          const updatedUser = { ...userStore.user, ...userForm }
          userStore.setUser(updatedUser)
          
          ElMessage.success('个人信息更新成功')
          showUserInfoDialog.value = false
        } else {
          ElMessage.error(response.message || '更新失败')
        }
      } catch (error) {
        ElMessage.error(error.message || '更新失败')
      } finally {
        updatingUserInfo.value = false
      }
    }
    
    const changePassword = async () => {
      try {
        if (!passwordFormRef.value) return
        
        await passwordFormRef.value.validate()
        
        if (passwordForm.newPassword !== passwordForm.confirmPassword) {
          ElMessage.error('两次输入的密码不一致')
          return
        }
        
        changingPassword.value = true
        
        const response = await api.put('/user/change-password', {
          oldPassword: passwordForm.oldPassword,
          newPassword: passwordForm.newPassword
        })
        
        if (response.code === 200) {
          ElMessage.success('密码修改成功')
          showChangePasswordDialog.value = false
          resetPasswordForm()
        } else {
          ElMessage.error(response.message || '密码修改失败')
        }
      } catch (error) {
        if (error.errors) {
          // 表单验证错误
          return
        }
        ElMessage.error(error.message || '密码修改失败')
      } finally {
        changingPassword.value = false
      }
    }
    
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
        // 用户取消
      }
    }
    
    const handleQuickReservation = () => {
      ElMessage.info('快速预约功能开发中...')
    }
    
    const loadReservations = async () => {
      try {
        loadingReservations.value = true
        const response = await api.get('/reservation/my', {
          params: { userId: userStore.user?.id }
        })
        if (response.code === 200) {
          reservations.value = response.data || []
        } else {
          ElMessage.error(response.message || '获取预约记录失败')
        }
      } catch (error) {
        ElMessage.error('获取预约记录失败')
      } finally {
        loadingReservations.value = false
      }
    }
    
    // 管理员功能导航
    const getCurrentIP = () => {
      const currentHost = window.location.hostname;
      // 如果是本地开发环境，使用当前主机名
      if (currentHost === 'localhost' || currentHost === '127.0.0.1') {
        return currentHost;
      }
      return currentHost;
    }

    const openAdminPage = (path) => {
      try {
        const currentIP = getCurrentIP();
        const adminUrl = `http://${currentIP}:3001${path}`;
        
        console.log('尝试打开管理员页面:', adminUrl);
        
        // 检查浏览器是否阻止弹出窗口
        const newWindow = window.open(adminUrl, '_blank');
        
        if (!newWindow || newWindow.closed || typeof newWindow.closed === 'undefined') {
          // 弹出窗口被阻止，提供手动打开方式
          ElMessageBox.confirm(
            `管理员页面打开失败，可能是浏览器阻止了弹出窗口。\n\n请手动访问：${adminUrl}`,
            '提示',
            {
              confirmButtonText: '复制链接',
              cancelButtonText: '取消',
              type: 'warning'
            }
          ).then(() => {
            // 复制链接到剪贴板
            navigator.clipboard.writeText(adminUrl).then(() => {
              ElMessage.success('链接已复制到剪贴板');
            }).catch(() => {
              ElMessage.info(`请手动复制链接：${adminUrl}`);
            });
          });
        } else {
          // 成功打开新窗口
          ElMessage.info('正在打开管理员页面...');
        }
      } catch (error) {
        console.error('打开管理员页面失败:', error);
        ElMessage.error(`无法打开管理员页面：${error.message}`);
      }
    }

    const goToAdminPanel = () => {
      openAdminPage('/users');
    }

    const goToRoomManagement = () => {
      openAdminPage('/rooms');
    }

    const goToReservationManagement = () => {
      openAdminPage('/reservations');
    }

    const goToStatistics = () => {
      openAdminPage('/dashboard');
    }
    
    // 初始化
    onMounted(async () => {
      await userStore.loadUser()
      resetUserForm()
      await loadReservations()
    })
    
    return {
      userStore,
      showUserInfo,
      showUserInfoDialog,
      showChangePasswordDialog,
      updatingUserInfo,
      changingPassword,
      userForm,
      passwordForm,
      passwordRules,
      passwordFormRef,
      reservations,
      currentDate,
      todayReservations,
      recentReservations,
      toggleUserInfo,
      handleOutsideClick,
      formatDate,
formatTime,
      getStatusType,
      getStatusText,
      handleCloseUserInfoDialog,
      handleClosePasswordDialog,
      updateUserInfo,
      changePassword,
      handleLogout,
      handleQuickReservation,
      goToAdminPanel,
      goToRoomManagement,
      goToReservationManagement,
      goToStatistics
    }
  }
}
</script>

<style scoped>
.home-container {
  height: 100vh;
  background: linear-gradient(135deg, #e3f2fd 0%, #bbdefb 100%);
}

.header {
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
  border-bottom: 1px solid rgba(255, 255, 255, 0.2);
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 0 30px;
  position: relative;
  box-shadow: 0 2px 20px rgba(0, 0, 0, 0.1);
  z-index: 1001; /* 添加z-index确保头部在顶层 */
}

.header-right {
  position: relative; /* 添加相对定位 */
  z-index: 1002; /* 设置更高的z-index确保用户信息卡片不被遮挡 */
}
.header-left h1 {
  color: #1976d2;
  margin: 0;
  font-size: 24px;
  font-weight: 600;
}

.welcome-text {
  cursor: pointer;
  padding: 10px 16px;
  border-radius: 8px;
  transition: all 0.3s;
  color: #666;
  font-weight: 500;
  background: rgba(25, 118, 210, 0.1);
}

.welcome-text:hover {
  background: rgba(25, 118, 210, 0.2);
  color: #1976d2;
  transform: translateY(-1px);
}

.welcome-text.active {
  background: #1976d2;
  color: white;
}

.welcome-section {
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.welcome-content h2 {
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #333;
  text-shadow: none;
}

.welcome-content p {
  font-size: 18px;
  color: #666;
  opacity: 1;
}

.section-title {
  color: #333;
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  text-shadow: none;
}

.room-name {
  color: #1976d2;
}

.building { background: linear-gradient(135deg, #1976d2, #42a5f5); color: white; }
.calendar { background: linear-gradient(135deg, #388e3c, #66bb6a); color: white; }
.list { background: linear-gradient(135deg, #f57c00, #ffb74d); color: white; }
.lightning { background: linear-gradient(135deg, #d32f2f, #f44336); color: white; }
.user { background: linear-gradient(135deg, #d32f2f, #f44336); color: white; }
.setting { background: linear-gradient(135deg, #616161, #9e9e9e); color: white; }
.document { background: linear-gradient(135deg, #f57c00, #ffb74d); color: white; }
.data-analysis { background: linear-gradient(135deg, #1976d2, #42a5f5); color: white; }

.user-info-card {
  position: absolute;
  top: 100%;
  right: 0;
  width: 350px;
  background: white;
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  margin-top: 10px;
}

.user-info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e4e7ed;
  background: #fafafa;
  border-radius: 12px 12px 0 0;
}

.user-info-header h3 {
  margin: 0;
  color: #333;
  font-size: 16px;
  font-weight: 600;
}

.close-icon {
  cursor: pointer;
  color: #999;
  transition: color 0.3s;
}

.close-icon:hover {
  color: #409EFF;
}

.user-info-content {
  padding: 20px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 8px 0;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-item .label {
  color: #666;
  font-weight: 500;
  min-width: 80px;
  text-align: left;
}

.info-item .value {
  color: #333;
  text-align: right;
  flex: 1;
  margin-left: 10px;
}

.action-buttons {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.action-buttons .el-button {
  width: 100% !important;
  height: 40px !important;
  font-size: 14px !important;
  font-weight: 500 !important;
  border-radius: 8px !important;
  border: none !important;
  transition: all 0.3s !important;
  display: flex !important;
  justify-content: center !important;
  align-items: center !important;
  padding: 0 !important;
  margin: 0 !important;
  min-width: auto !important;
}

.action-buttons .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.main {
  background: transparent;
  padding: 30px;
  overflow-y: auto;
}

.welcome-section {
  text-align: center;
  margin-bottom: 40px;
  color: #333;
}

.welcome-content h2 {
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 10px;
  color: #333;
  text-shadow: none;
}

.welcome-content p {
  font-size: 18px;
  color: #666;
  opacity: 1;
}

.section-title {
  color: #333;
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  text-shadow: none;
}

.room-name {
  color: #1976d2;
}

.building { background: linear-gradient(135deg, #1976d2, #42a5f5); color: white; }
.calendar { background: linear-gradient(135deg, #388e3c, #66bb6a); color: white; }
.list { background: linear-gradient(135deg, #f57c00, #ffb74d); color: white; }
.lightning { background: linear-gradient(135deg, #d32f2f, #f44336); color: white; }
.user { background: linear-gradient(135deg, #d32f2f, #f44336); color: white; }
.setting { background: linear-gradient(135deg, #616161, #9e9e9e); color: white; }
.document { background: linear-gradient(135deg, #f57c00, #ffb74d); color: white; }
.data-analysis { background: linear-gradient(135deg, #1976d2, #42a5f5); color: white; }

.user-info-card {
  position: absolute;
  top: 100%;
  right: 0;
  width: 350px;
  background: white;
  border: 1px solid #e4e7ed;
  border-radius: 12px;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.15);
  z-index: 1000;
  margin-top: 10px;
}

.user-info-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 20px;
  border-bottom: 1px solid #e4e7ed;
  background: #fafafa;
  border-radius: 12px 12px 0 0;
}

.user-info-header h3 {
  margin: 0;
  color: #333;
  font-size: 16px;
  font-weight: 600;
}

.close-icon {
  cursor: pointer;
  color: #999;
  transition: color 0.3s;
}

.close-icon:hover {
  color: #409EFF;
}

.user-info-content {
  padding: 20px;
}

.info-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  padding: 8px 0;
}

.info-item:last-child {
  margin-bottom: 0;
}

.info-item .label {
  color: #666;
  font-weight: 500;
  min-width: 80px;
  text-align: left;
}

.info-item .value {
  color: #333;
  text-align: right;
  flex: 1;
  margin-left: 10px;
}

.action-buttons {
  margin-top: 20px;
  padding-top: 20px;
  border-top: 1px solid #e4e7ed;
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.action-buttons .el-button {
  width: 100% !important;
  height: 40px !important;
  font-size: 14px !important;
  font-weight: 500 !important;
  border-radius: 8px !important;
  border: none !important;
  transition: all 0.3s !important;
  display: flex !important;
  justify-content: center !important;
  align-items: center !important;
  padding: 0 !important;
  margin: 0 !important;
  min-width: auto !important;
}

.action-buttons .el-button:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
}

.main {
  background: transparent;
  padding: 30px;
  overflow-y: auto;
}

.welcome-section {
  text-align: center;
  margin-bottom: 40px;
  color: white;
}

.welcome-content h2 {
  font-size: 32px;
  font-weight: 600;
  margin-bottom: 10px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.welcome-content p {
  font-size: 18px;
  opacity: 0.9;
}

.reservation-section {
  margin-bottom: 40px;
}

.reservation-card {
  border-radius: 16px;
  border: none;
  box-shadow: 0 8px 32px rgba(0, 0, 0, 0.1);
  transition: all 0.3s;
  height: 320px;
}

.reservation-card:hover {
  transform: translateY(-5px);
  box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
  font-weight: 600;
  color: #333;
}

.reservation-list {
  height: 240px;
  overflow-y: auto;
}

.reservation-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 12px 0;
  border-bottom: 1px solid #f0f0f0;
}

.reservation-item:last-child {
  border-bottom: none;
}

.reservation-info {
  flex: 1;
}

.reservation-title {
  font-weight: 500;
  color: #333;
  margin-bottom: 4px;
}

.reservation-detail {
  display: flex;
  gap: 15px;
  font-size: 12px;
  color: #666;
}

.room-name {
  color: #409EFF;
}

.empty-state {
  text-align: center;
  padding: 40px 20px;
  color: #999;
}

.empty-state p {
  margin: 10px 0 15px;
}

.action-section {
  margin-bottom: 30px;
}

.section-title {
  color: white;
  font-size: 24px;
  font-weight: 600;
  margin-bottom: 20px;
  text-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
}

.action-card {
  border-radius: 16px;
  border: none;
  cursor: pointer;
  transition: all 0.3s;
  height: 140px;
  background: rgba(255, 255, 255, 0.95);
  backdrop-filter: blur(10px);
}

.action-card:hover {
  transform: translateY(-8px);
  box-shadow: 0 16px 40px rgba(0, 0, 0, 0.2);
}

.card-content {
  text-align: center;
  padding: 20px;
}

.card-icon {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 15px;
  transition: all 0.3s;
}

.building { background: linear-gradient(135deg, #409EFF, #66b3ff); color: white; }
.calendar { background: linear-gradient(135deg, #67C23A, #85ce61); color: white; }
.list { background: linear-gradient(135deg, #E6A23C, #ebb563); color: white; }
.lightning { background: linear-gradient(135deg, #F56C6C, #f78989); color: white; }
.user { background: linear-gradient(135deg, #F56C6C, #f78989); color: white; }
.setting { background: linear-gradient(135deg, #909399, #a6a9ad); color: white; }
.document { background: linear-gradient(135deg, #E6A23C, #ebb563); color: white; }
.data-analysis { background: linear-gradient(135deg, #409EFF, #66b3ff); color: white; }

.card-content h3 {
  margin: 0 0 8px;
  color: #333;
  font-size: 16px;
  font-weight: 600;
}

.card-content p {
  color: #666;
  margin: 0;
  font-size: 12px;
  line-height: 1.4;
}

.admin-section {
  margin-top: 30px;
}

.admin-card {
  border-left: 4px solid #F56C6C;
}
.dialog-footer {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

/* 滚动条样式 */
.reservation-list::-webkit-scrollbar {
  width: 4px;
}

.reservation-list::-webkit-scrollbar-track {
  background: #f1f1f1;
  border-radius: 2px;
}

.reservation-list::-webkit-scrollbar-thumb {
  background: #c1c1c1;
  border-radius: 2px;
}

.reservation-list::-webkit-scrollbar-thumb:hover {
  background: #a8a8a8;
}
</style>