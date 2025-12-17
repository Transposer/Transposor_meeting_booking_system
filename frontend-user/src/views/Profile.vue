<template>
  <div class="profile-container">
    <div class="profile-header">
      <h2>个人中心</h2>
      <p>管理您的个人信息和账户设置</p>
    </div>
    
    <div class="profile-content">
      <el-card class="profile-card">
        <template #header>
          <div class="card-header">
            <span>基本信息</span>
          </div>
        </template>
        
        <div class="user-info">
          <div class="avatar-section">
            <el-avatar :size="80" :src="userInfo.avatar" :alt="userInfo.realName">
              {{ userInfo.realName ? userInfo.realName.charAt(0) : 'U' }}
            </el-avatar>
            <div class="avatar-info">
              <h3>{{ userInfo.realName || userInfo.username }}</h3>
              <p>{{ userInfo.email || '未设置邮箱' }}</p>
            </div>
          </div>
          
          <el-form :model="userInfo" label-width="100px" class="info-form">
            <el-form-item label="用户名">
              <el-input v-model="userInfo.username" placeholder="请输入用户名" disabled></el-input>
              <span class="form-tip">用户名不可修改</span>
            </el-form-item>
            <el-form-item label="真实姓名">
              <el-input v-model="userInfo.realName" placeholder="请输入真实姓名"></el-input>
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="userInfo.email" placeholder="请输入邮箱"></el-input>
            </el-form-item>
            <el-form-item label="手机号">
              <el-input v-model="userInfo.phone" placeholder="请输入手机号"></el-input>
            </el-form-item>
            <el-form-item label="角色">
              <el-input v-model="userInfo.role" placeholder="请输入角色" disabled></el-input>
              <span class="form-tip">角色不可修改</span>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="saveProfile">保存修改</el-button>
              <el-button @click="resetForm">重置</el-button>
            </el-form-item>
          </el-form>
        </div>
      </el-card>
      
      <el-card class="profile-card">
        <template #header>
          <div class="card-header">
            <span>账户安全</span>
          </div>
        </template>
        
        <div class="security-options">
          <div class="security-item">
            <span class="security-label">修改密码</span>
            <el-button type="text" @click="showChangePassword = true">修改</el-button>
          </div>
        </div>
      </el-card>
    </div>
    
    <!-- 修改密码对话框 -->
    <el-dialog v-model="showChangePassword" title="修改密码" width="400px">
      <el-form :model="passwordForm" :rules="passwordRules" ref="passwordFormRef" label-width="80px">
        <el-form-item label="原密码" prop="oldPassword">
          <el-input type="password" v-model="passwordForm.oldPassword" placeholder="请输入原密码"></el-input>
        </el-form-item>
        <el-form-item label="新密码" prop="newPassword">
          <el-input type="password" v-model="passwordForm.newPassword" placeholder="请输入新密码"></el-input>
        </el-form-item>
        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input type="password" v-model="passwordForm.confirmPassword" placeholder="请再次输入新密码"></el-input>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showChangePassword = false">取消</el-button>
        <el-button type="primary" @click="changePassword">确认修改</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script>
import { ref, onMounted, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { useUserStore } from '../stores/user'
import api from '../utils/api'

export default {
  name: 'Profile',
  setup() {
    const userStore = useUserStore()
    
    // 使用响应式对象创建可编辑的用户信息表单
    const userInfo = reactive({
      username: '',
      realName: '',
      email: '',
      phone: '',
      role: '',
      avatar: ''
    })
    
    const showChangePassword = ref(false)
    const passwordForm = ref({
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
        { min: 6, message: '密码长度不能少于6位', trigger: 'blur' }
      ],
      confirmPassword: [
        { required: true, message: '请确认密码', trigger: 'blur' },
        {
          validator: (rule, value, callback) => {
            if (value !== passwordForm.value.newPassword) {
              callback(new Error('两次输入密码不一致'))
            } else {
              callback()
            }
          },
          trigger: 'blur'
        }
      ]
    }
    
    // 加载用户信息到表单
    const loadUserInfo = () => {
      if (userStore.user) {
        userInfo.username = userStore.user.username || ''
        userInfo.realName = userStore.user.realName || ''
        userInfo.email = userStore.user.email || ''
        userInfo.phone = userStore.user.phone || ''
        // 根据用户类型设置角色显示
        userInfo.role = userStore.user?.userType === 1 ? '管理员' : '普通用户'
        userInfo.avatar = userStore.user.avatar || ''
      }
    }
    
    // 保存个人信息到后端
    const saveProfile = async () => {
      try {
        const updateData = {
          realName: userInfo.realName,
          email: userInfo.email,
          phone: userInfo.phone
        }
        
        const response = await api.put('/user/update-info', updateData)
        if (response.code === 200) {
          // 更新本地存储的用户信息
          const updatedUser = { ...userStore.user, ...updateData }
          userStore.setUser(updatedUser)
          
          ElMessage.success('个人信息保存成功')
        } else {
          ElMessage.error(response.message || '保存失败')
        }
      } catch (error) {
        ElMessage.error('保存失败: ' + (error.message || '网络错误'))
      }
    }
    
    // 重置表单
    const resetForm = () => {
      // 重新加载用户信息
      loadUserInfo()
    }
    
    // 修改密码
    const changePassword = async () => {
      try {
        const response = await api.put('/user/change-password', {
          oldPassword: passwordForm.value.oldPassword,
          newPassword: passwordForm.value.newPassword
        })
        
        if (response.code === 200) {
          ElMessage.success('密码修改成功')
          showChangePassword.value = false
          passwordForm.value = {
            oldPassword: '',
            newPassword: '',
            confirmPassword: ''
          }
        } else {
          ElMessage.error(response.message || '密码修改失败')
        }
      } catch (error) {
        ElMessage.error('密码修改失败: ' + (error.message || '网络错误'))
      }
    }
    
    onMounted(() => {
      // 确保用户信息是最新的
      userStore.loadUser().then(() => {
        // 加载用户信息到表单
        loadUserInfo()
      })
    })
    
    return {
      userInfo,
      showChangePassword,
      passwordForm,
      passwordRules,
      saveProfile,
      resetForm,
      changePassword
    }
  }
}
</script>

<style scoped>
.profile-container {
  max-width: 800px;
  margin: 0 auto;
}

.profile-header {
  text-align: center;
  margin-bottom: 30px;
}

.profile-header h2 {
  color: #303133;
  margin-bottom: 10px;
}

.profile-header p {
  color: #909399;
}

.profile-content {
  display: grid;
  gap: 20px;
}

.profile-card {
  margin-bottom: 20px;
}

.card-header {
  font-size: 16px;
  font-weight: bold;
}

.user-info {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.avatar-section {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 8px;
}

.avatar-info h3 {
  margin: 0 0 5px 0;
  color: #303133;
}

.avatar-info p {
  margin: 0;
  color: #909399;
}

.info-form {
  margin-top: 20px;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-left: 10px;
}

.security-options {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.security-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid #ebeef5;
}

.security-label {
  font-weight: 500;
}

.security-item:last-child {
  border-bottom: none;
}

@media (max-width: 768px) {
  .profile-container {
    padding: 0 10px;
  }
  
  .avatar-section {
    flex-direction: column;
    text-align: center;
  }
}
</style>