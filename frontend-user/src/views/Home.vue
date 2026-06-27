<template>
  <div class="home">
    <!-- Loading skeleton -->
    <template v-if="pageLoading">
      <div class="loading-section">
        <AppLoadingSkeleton variant="stats" :count="3" />
      </div>
      <div class="loading-section">
        <AppLoadingSkeleton variant="card" :count="4" />
      </div>
      <div class="loading-grid">
        <AppLoadingSkeleton variant="list" :count="4" />
        <AppLoadingSkeleton variant="list" :count="4" />
      </div>
    </template>

    <!-- Dashboard content -->
    <template v-else>
      <!-- 1. Welcome banner + stats -->
      <DashboardStats
        :user-name="userName"
        :stats="stats"
      />

      <!-- 2. Quick actions: 4-card horizontal strip -->
      <QuickActions />

      <!-- 3. Reservation cards: side by side -->
      <div class="reservation-grid">
        <TodayReservations
          :reservations="todayReservations"
          :loading="loadingReservations"
        />
        <RecentReservations
          :reservations="recentReservations"
          :loading="loadingReservations"
        />
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '../stores/user'
import api from '../utils/api'
import { RESERVATION_STATUS } from '../utils/constants'
import DashboardStats from '../components/dashboard/DashboardStats.vue'
import QuickActions from '../components/dashboard/QuickActions.vue'
import TodayReservations from '../components/dashboard/TodayReservations.vue'
import RecentReservations from '../components/dashboard/RecentReservations.vue'
import AppLoadingSkeleton from '../components/common/AppLoadingSkeleton.vue'

const userStore = useUserStore()
const reservations = ref([])
const pageLoading = ref(true)
const loadingReservations = ref(false)

const userName = computed(() => {
  return userStore.user?.realName || userStore.user?.username || '用户'
})

const todayReservations = computed(() => {
  const now = new Date()
  const todayStart = new Date(now.getFullYear(), now.getMonth(), now.getDate())
  const todayEnd = new Date(todayStart.getTime() + 86400000)
  return reservations.value.filter((r) => {
    const d = new Date(r.startTime)
    return d >= todayStart && d < todayEnd
  })
})

const recentReservations = computed(() => {
  return [...reservations.value]
    .sort((a, b) => new Date(b.startTime) - new Date(a.startTime))
    .slice(0, 5)
})

const stats = computed(() => ({
  todayReservations: todayReservations.value.length,
  pendingReservations: reservations.value.filter(
    (r) => r.status === RESERVATION_STATUS.PENDING
  ).length,
  totalReservations: reservations.value.length
}))

const loadReservations = async () => {
  try {
    loadingReservations.value = true
    const res = await api.get('/reservation/my', {
      params: { userId: userStore.user?.id }
    })
    if (Array.isArray(res)) {
      reservations.value = res
    } else if (res?.code === 200) {
      reservations.value = res.data || []
    } else if (res?.data && Array.isArray(res.data)) {
      reservations.value = res.data
    } else {
      reservations.value = []
    }
  } catch (error) {
    console.error('加载预约记录失败:', error)
    reservations.value = []
  } finally {
    loadingReservations.value = false
  }
}

onMounted(async () => {
  pageLoading.value = true
  if (!userStore.user) {
    await userStore.loadUser()
  }
  await loadReservations()
  pageLoading.value = false
})
</script>

<style scoped>
.home {
  max-width: var(--content-max-width);
  margin: 0 auto;
  min-height: calc(100vh - var(--header-height, 56px) - var(--space-6));
}

/* Loading skeleton */
.loading-section {
  margin-bottom: var(--space-6);
}

.loading-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-6);
}

/* Reservation cards: side by side on desktop, stacked on tablet/mobile */
.reservation-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: var(--space-6);
  align-items: stretch;
}

@media (max-width: 900px) {
  .reservation-grid {
    grid-template-columns: 1fr;
  }

  .loading-grid {
    grid-template-columns: 1fr;
  }
}
</style>
