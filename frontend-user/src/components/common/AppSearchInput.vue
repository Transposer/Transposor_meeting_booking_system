<template>
  <el-input
    :model-value="modelValue"
    :placeholder="placeholder"
    :size="size"
    prefix-icon="Search"
    clearable
    class="app-search-input"
    @input="onInput"
    @clear="$emit('update:modelValue', '')"
  />
</template>

<script setup>
import { debounce } from '../../utils/helpers'

const props = defineProps({
  modelValue: { type: String, default: '' },
  placeholder: { type: String, default: '搜索...' },
  size: { type: String, default: 'default' },
  debounceDelay: { type: Number, default: 300 }
})

const emit = defineEmits(['update:modelValue'])

const onInput = debounce((value) => {
  emit('update:modelValue', value)
}, props.debounceDelay)
</script>

<style scoped>
.app-search-input {
  max-width: 320px;
}

@media (max-width: 640px) {
  .app-search-input {
    max-width: 100%;
  }
}
</style>
