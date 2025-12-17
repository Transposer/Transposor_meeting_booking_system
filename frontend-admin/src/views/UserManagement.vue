<template>
  <div class="user-management">
    <div class="header">
      <h2>用户管理</h2>
      <div class="header-actions">
        <el-input
          v-model="searchKeyword"
          placeholder="搜索用户名、真实姓名、邮箱、手机号"
          style="width: 250px; margin-right: 10px;"
          clearable
          @input="handleSearch"
        />
        <el-select v-model="statusFilter" placeholder="状态筛选" style="width: 120px; margin-right: 10px;">
          <el-option label="所有用户" value="all" />
          <el-option label="仅启用" value="enabled" />
          <el-option label="仅禁用" value="disabled" />
        </el-select>
        <el-select v-model="userTypeFilter" placeholder="用户类型" style="width: 120px; margin-right: 10px;">
          <el-option label="所有类型" value="all" />
          <el-option label="管理员" value="admin" />
          <el-option label="普通用户" value="user" />
        </el-select>
      </div>
    </div>
    
    <el-table :data="filteredUsers" style="width: 100%">
      <el-table-column prop="username" label="用户名" />
      <el-table-column prop="realName" label="真实姓名" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="phone" label="手机号" />
      <el-table-column prop="userType" label="用户类型">
        <template #default="scope">
          <el-tag :type="scope.row.userType === 1 ? 'danger' : 'primary'">
            {{ scope.row.userType === 1 ? '管理员' : '普通用户' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="status" label="状态">
        <template #default="scope">
          <el-tag :type="scope.row.status === 1 ? 'success' : 'danger'">
            {{ scope.row.status === 1 ? '启用' : '禁用' }}
          </el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="createTime" label="注册时间">
        <template #default="scope">
          {{ formatDateTime(scope.row.createTime) }}
        </template>
      </el-table-column>
      <el-table-column label="操作">
        <template #default="scope">
          <el-button
            :type="scope.row.status === 1 ? 'warning' : 'success'"
            size="small"
            @click="toggleUserStatus(scope.row)"
          >
            {{ scope.row.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
</template>

<script>
import { ref, onMounted, computed } from 'vue'
import api from '../utils/api'
import { ElMessage, ElMessageBox } from 'element-plus'

export default {
  name: 'UserManagement',
  setup() {
    const users = ref([])
    const searchKeyword = ref('')
    const statusFilter = ref('all')
    const userTypeFilter = ref('all')
    
    // 计算属性：根据筛选条件过滤用户
    const filteredUsers = computed(() => {
      let filtered = users.value
      
      // 状态筛选
      if (statusFilter.value === 'enabled') {
        filtered = filtered.filter(user => user.status === 1)
      } else if (statusFilter.value === 'disabled') {
        filtered = filtered.filter(user => user.status === 0)
      }
      
      // 用户类型筛选
      if (userTypeFilter.value === 'admin') {
        filtered = filtered.filter(user => user.userType === 1)
      } else if (userTypeFilter.value === 'user') {
        filtered = filtered.filter(user => user.userType === 0)
      }
      
      // 搜索关键词筛选
      if (searchKeyword.value) {
        const keyword = searchKeyword.value.toLowerCase()
        filtered = filtered.filter(user => 
          (user.username && user.username.toLowerCase().includes(keyword)) ||
          (user.realName && user.realName.toLowerCase().includes(keyword)) ||
          (user.email && user.email.toLowerCase().includes(keyword)) ||
          (user.phone && user.phone.includes(keyword))
        )
      }
      
      return filtered
    })
    
    const formatDateTime = (dateTime) => {
      return new Date(dateTime).toLocaleString('zh-CN')
    }
    
    const loadUsers = async () => {
      try {
        console.log('正在加载用户列表...') // 调试日志
        const response = await api.get('/user/list')
        console.log('用户列表响应:', response) // 调试日志
        
        if (response.code === 200) {
          users.value = response.data
          ElMessage.success(`加载了 ${response.data.length} 个用户`)
        } else {
          ElMessage.error(response.message || '加载用户列表失败')
        }
      } catch (error) {
        console.error('加载用户列表错误:', error) // 调试日志
        ElMessage.error(error.message || '加载用户列表失败')
      }
    }
    
    const toggleUserStatus = async (user) => {
      try {
        const action = user.status === 1 ? '禁用' : '启用'
        await ElMessageBox.confirm(`确定要${action}用户 ${user.realName} 吗？`, '提示', {
          confirmButtonText: '确定',
          cancelButtonText: '取消',
          type: 'warning'
        })
        
        console.log('更新用户状态:', user) // 调试日志
        
        // 调用更新用户状态的API
        const newStatus = user.status === 1 ? 0 : 1
        const response = await api.put('/user/update-status', {
          id: user.id,
          status: newStatus
        })
        
        if (response.code === 200) {
          user.status = newStatus
          ElMessage.success(`${action}成功`)
        } else {
          ElMessage.error(response.message || `${action}失败`)
        }
      } catch (error) {
        if (error !== 'cancel') {
          console.error('更新用户状态错误:', error) // 调试日志
          ElMessage.error(error.message || '操作失败')
        }
      }
    }
    
    const handleSearch = () => {
      // 搜索功能在计算属性中自动处理
    }
    
    onMounted(() => {
      loadUsers()
    })
    
    return {
      users,
      searchKeyword,
      statusFilter,
      userTypeFilter,
      filteredUsers,
      formatDateTime,
      toggleUserStatus,
      handleSearch
    }
  }
}
</script>

<style scoped>
.user-management h2 {
  margin-bottom: 20px;
  color: #333;
}

.header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-actions {
  display: flex;
  align-items: center;
}
</style>