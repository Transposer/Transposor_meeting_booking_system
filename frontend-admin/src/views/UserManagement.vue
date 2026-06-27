<template>
  <div class="user-management">
    <!-- Page Header -->
    <div class="page-header">
      <AppPageHeader title="用户管理" />
    </div>

    <!-- Filter Bar -->
    <div class="filter-bar">
      <AppSearchInput
        v-model="searchKeyword"
        placeholder="搜索用户名、真实姓名、邮箱、手机号"
        class="search-input"
      />
      <el-select
        v-model="statusFilter"
        placeholder="状态筛选"
        class="filter-select"
      >
        <el-option label="全部" value="all" />
        <el-option label="启用" value="enabled" />
        <el-option label="禁用" value="disabled" />
      </el-select>
      <el-select
        v-model="userTypeFilter"
        placeholder="用户类型"
        class="filter-select"
      >
        <el-option label="全部" value="all" />
        <el-option label="管理员" value="admin" />
        <el-option label="普通用户" value="user" />
      </el-select>
    </div>

    <!-- Loading State -->
    <AppLoadingSkeleton
      v-if="loading"
      variant="table"
    />

    <!-- Empty State -->
    <AppEmptyState
      v-else-if="filteredUsers.length === 0"
      description="暂无用户数据"
    />

    <!-- Desktop Table -->
    <div v-else-if="isDesktop" class="table-wrapper">
      <el-table
        :data="filteredUsers"
        stripe
        style="width: 100%"
        row-key="id"
        class="user-table"
      >
        <el-table-column prop="username" label="用户名" min-width="120" show-overflow-tooltip />
        <el-table-column prop="realName" label="真实姓名" width="120" show-overflow-tooltip />
        <el-table-column prop="email" label="邮箱" min-width="180" show-overflow-tooltip />
        <el-table-column prop="phone" label="手机号" width="130" />
        <el-table-column label="用户类型" width="100" align="center">
          <template #default="{ row }">
            <el-tag
              :type="USER_TYPE_MAP[row.userType]?.type || 'info'"
              size="small"
              effect="plain"
            >
              {{ USER_TYPE_MAP[row.userType]?.text || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80" align="center">
          <template #default="{ row }">
            <el-tag
              :type="USER_STATUS_MAP[row.status]?.type || 'info'"
              size="small"
              effect="plain"
            >
              {{ USER_STATUS_MAP[row.status]?.text || '未知' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="注册时间" width="160">
          <template #default="{ row }">
            {{ formatDateTime(row.createTime) }}
          </template>
        </el-table-column>
        <el-table-column label="操作" width="100" align="center" fixed="right">
          <template #default="{ row }">
            <el-button
              :type="row.status === 1 ? 'warning' : 'success'"
              link
              size="small"
              @click="toggleUserStatus(row)"
            >
              {{ row.status === 1 ? '禁用' : '启用' }}
            </el-button>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <!-- Mobile Cards -->
    <div v-else class="mobile-list">
      <div
        v-for="user in filteredUsers"
        :key="user.id"
        class="mobile-card"
      >
        <div class="mobile-card-header">
          <span class="mobile-card-name">{{ user.realName || user.username }}</span>
          <span class="mobile-card-username">@{{ user.username }}</span>
        </div>
        <div class="mobile-card-body">
          <div class="mobile-card-row">
            <span class="mobile-label">邮箱：</span>
            <span>{{ user.email || '-' }}</span>
          </div>
          <div class="mobile-card-row">
            <span class="mobile-label">手机：</span>
            <span>{{ user.phone || '-' }}</span>
          </div>
          <div class="mobile-card-row">
            <span class="mobile-label">类型：</span>
            <el-tag
              :type="USER_TYPE_MAP[user.userType]?.type || 'info'"
              size="small"
              effect="plain"
            >
              {{ USER_TYPE_MAP[user.userType]?.text || '未知' }}
            </el-tag>
          </div>
          <div class="mobile-card-row">
            <span class="mobile-label">状态：</span>
            <el-tag
              :type="USER_STATUS_MAP[user.status]?.type || 'info'"
              size="small"
              effect="plain"
            >
              {{ USER_STATUS_MAP[user.status]?.text || '未知' }}
            </el-tag>
          </div>
          <div class="mobile-card-row">
            <span class="mobile-label">注册时间：</span>
            <span>{{ formatDateTime(user.createTime) }}</span>
          </div>
        </div>
        <div class="mobile-card-actions">
          <el-button
            :type="user.status === 1 ? 'warning' : 'success'"
            link
            size="small"
            @click="toggleUserStatus(user)"
          >
            {{ user.status === 1 ? '禁用' : '启用' }}
          </el-button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import api from '../utils/api'
import { USER_TYPE_MAP, USER_STATUS_MAP } from '../utils/constants'
import { formatDateTime } from '../utils/helpers'
import AppPageHeader from '../components/common/AppPageHeader.vue'
import AppCard from '../components/common/AppCard.vue'
import AppSearchInput from '../components/common/AppSearchInput.vue'
import AppLoadingSkeleton from '../components/common/AppLoadingSkeleton.vue'
import AppEmptyState from '../components/common/AppEmptyState.vue'

const users = ref([])
const loading = ref(true)
const searchKeyword = ref('')
const statusFilter = ref('all')
const userTypeFilter = ref('all')

// Responsive
const windowWidth = ref(window.innerWidth)
const isDesktop = computed(() => windowWidth.value >= 768)

const onResize = () => {
  windowWidth.value = window.innerWidth
}

// Filtered users
const filteredUsers = computed(() => {
  let result = users.value

  // Status filter
  if (statusFilter.value === 'enabled') {
    result = result.filter(u => u.status === 1)
  } else if (statusFilter.value === 'disabled') {
    result = result.filter(u => u.status === 0)
  }

  // User type filter
  if (userTypeFilter.value === 'admin') {
    result = result.filter(u => u.userType === 1)
  } else if (userTypeFilter.value === 'user') {
    result = result.filter(u => u.userType === 0)
  }

  // Text search
  if (searchKeyword.value) {
    const kw = searchKeyword.value.toLowerCase()
    result = result.filter(u =>
      (u.username && u.username.toLowerCase().includes(kw)) ||
      (u.realName && u.realName.toLowerCase().includes(kw)) ||
      (u.email && u.email.toLowerCase().includes(kw)) ||
      (u.phone && u.phone.includes(kw))
    )
  }

  return result
})

// Load users
const loadUsers = async () => {
  loading.value = true
  try {
    const res = await api.get('/user/list')
    if (res.code === 200) {
      users.value = res.data
    } else {
      ElMessage.error(res.message || '加载用户列表失败')
    }
  } catch (err) {
    ElMessage.error(err.message || '加载用户列表失败')
  } finally {
    loading.value = false
  }
}

// Toggle user status
const toggleUserStatus = async (user) => {
  const newStatus = user.status === 1 ? 0 : 1
  const actionText = user.status === 1 ? '禁用' : '启用'

  try {
    await ElMessageBox.confirm(
      `确定要${actionText}用户「${user.realName || user.username}」吗？`,
      '操作确认',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const res = await api.put('/user/update-status', {
      id: user.id,
      status: newStatus
    })

    if (res.code === 200) {
      user.status = newStatus
      ElMessage.success(`${actionText}成功`)
    } else {
      ElMessage.error(res.message || `${actionText}失败`)
    }
  } catch (err) {
    if (err !== 'cancel') {
      ElMessage.error(err.message || `${actionText}失败`)
    }
  }
}

onMounted(() => {
  window.addEventListener('resize', onResize)
  loadUsers()
})

onUnmounted(() => {
  window.removeEventListener('resize', onResize)
})
</script>

<style scoped>
.user-management {
  padding: var(--space-6);
  max-width: var(--content-max-width, 1400px);
  margin: 0 auto;
}

.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: var(--space-5);
}

/* Filter bar */
.filter-bar {
  display: flex;
  align-items: center;
  gap: var(--space-3);
  margin-bottom: var(--space-5);
  flex-wrap: wrap;
}

.search-input {
  width: 300px;
}

.filter-select {
  width: 130px;
}

/* Table */
.table-wrapper {
  background: var(--color-bg-card, #FFFFFF);
  border-radius: var(--radius-lg, 12px);
  box-shadow: var(--shadow-sm, 0 1px 2px rgba(0,0,0,0.05));
  overflow: hidden;
}

.user-table :deep(.el-table__header th) {
  background: var(--color-bg, #F1F5F9);
  color: var(--color-text-secondary, #6B7280);
  font-weight: 600;
  font-size: var(--font-size-sm, 14px);
}

/* Mobile cards */
.mobile-list {
  display: flex;
  flex-direction: column;
  gap: var(--space-4);
}

.mobile-card {
  background: var(--color-bg-card, #FFFFFF);
  border-radius: var(--radius-lg, 12px);
  box-shadow: var(--shadow-sm, 0 1px 2px rgba(0,0,0,0.05));
  padding: var(--space-4);
}

.mobile-card-header {
  display: flex;
  align-items: baseline;
  gap: var(--space-2);
  margin-bottom: var(--space-3);
}

.mobile-card-name {
  font-size: var(--font-size-base, 16px);
  font-weight: 600;
  color: var(--color-text-primary, #111827);
}

.mobile-card-username {
  font-size: var(--font-size-sm, 14px);
  color: var(--color-text-secondary, #6B7280);
}

.mobile-card-body {
  display: flex;
  flex-direction: column;
  gap: var(--space-2);
  font-size: var(--font-size-sm, 14px);
  color: var(--color-text-primary, #111827);
}

.mobile-card-row {
  display: flex;
  align-items: center;
  gap: var(--space-1);
}

.mobile-label {
  color: var(--color-text-secondary, #6B7280);
  white-space: nowrap;
  flex-shrink: 0;
}

.mobile-card-actions {
  margin-top: var(--space-3);
  padding-top: var(--space-3);
  border-top: 1px solid var(--color-border-light, #F3F4F6);
  display: flex;
  gap: var(--space-2);
}
</style>
