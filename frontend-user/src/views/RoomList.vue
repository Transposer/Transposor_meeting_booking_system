<template>
  <div class="room-list-page">
    <AppPageHeader :title="`会议室列表 (${rooms.length})`" />

    <RoomFilterBar
      v-model="searchQuery"
      :room-names="uniqueRoomNames"
      class="room-list-page__filter"
      @filter-change="onFilterChange"
    />

    <!-- Loading -->
    <AppLoadingSkeleton
      v-if="loading"
      variant="card"
      :count="6"
      class="room-list-page__grid"
    />

    <!-- Empty -->
    <AppEmptyState
      v-else-if="filteredRooms.length === 0"
      title="暂无可用会议室"
      description="当前没有符合条件的会议室，请调整筛选条件"
      icon="OfficeBuilding"
    />

    <!-- Grid -->
    <div v-else class="room-list-page__grid">
      <RoomCard
        v-for="room in filteredRooms"
        :key="room.id"
        :room="room"
        @click="goToReservation(room)"
        @reserve="handleReserve"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import api from '../utils/api'
import RoomCard from '../components/rooms/RoomCard.vue'
import RoomFilterBar from '../components/rooms/RoomFilterBar.vue'
import AppPageHeader from '../components/common/AppPageHeader.vue'
import AppLoadingSkeleton from '../components/common/AppLoadingSkeleton.vue'
import AppEmptyState from '../components/common/AppEmptyState.vue'

const router = useRouter()

const rooms = ref([])
const loading = ref(true)
const searchQuery = ref('')
const filterRoomName = ref('')

const uniqueRoomNames = computed(() => {
  const names = rooms.value.map((r) => r.roomName)
  return [...new Set(names)].sort()
})

const filteredRooms = computed(() => {
  let result = rooms.value

  if (filterRoomName.value) {
    result = result.filter((r) => r.roomName === filterRoomName.value)
  }

  if (searchQuery.value) {
    const q = searchQuery.value.toLowerCase()
    result = result.filter(
      (r) =>
        r.roomName.toLowerCase().includes(q) ||
        r.location.toLowerCase().includes(q) ||
        (r.equipment && r.equipment.toLowerCase().includes(q))
    )
  }

  return result
})

function onFilterChange({ search, roomName }) {
  filterRoomName.value = roomName
}

function goToReservation(room) {
  router.push({ path: '/create-reservation', query: { roomId: room.id } })
}

function handleReserve(roomId) {
  router.push({ path: '/create-reservation', query: { roomId } })
}

onMounted(async () => {
  try {
    const data = await api.get('/room/list')
    rooms.value = Array.isArray(data) ? data : []
  } catch (err) {
    console.error('加载会议室列表失败:', err)
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.room-list-page {
  padding: var(--space-6);
  max-width: var(--content-max-width);
  margin: 0 auto;
}

.room-list-page__filter {
  margin-bottom: var(--space-6);
}

.room-list-page__grid {
  display: grid;
  grid-template-columns: 1fr;
  gap: var(--space-5);
}

@media (min-width: 768px) {
  .room-list-page__grid {
    grid-template-columns: repeat(2, 1fr);
  }
}

@media (min-width: 1280px) {
  .room-list-page__grid {
    grid-template-columns: repeat(3, 1fr);
  }
}
</style>
