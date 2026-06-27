<template>
  <el-tag :type="config.type" size="small" effect="light">
    {{ config.text }}
  </el-tag>
</template>

<script setup>
import { computed } from 'vue'
import { RESERVATION_STATUS_MAP } from '../../utils/constants'

const props = defineProps({
  status: { type: Number, required: true }
})

const config = computed(() => {
  return RESERVATION_STATUS_MAP[props.status] || { text: '未知', type: 'info' }
})
</script>
