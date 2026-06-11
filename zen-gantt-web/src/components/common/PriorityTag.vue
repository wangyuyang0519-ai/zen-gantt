<template>
  <el-tag :type="tagType" size="small">{{ label }}</el-tag>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  priority: number
}>()

const tagType = computed(() => {
  switch (props.priority) {
    case 1: return 'danger'
    case 2: return 'warning'
    case 3: return 'primary'
    case 4: return 'info'
    default: return 'info'
  }
})

const label = computed(() => {
  switch (props.priority) {
    case 1: return '紧急'
    case 2: return '高'
    case 3: return '中'
    case 4: return '低'
    default: return '中'
  }
})
</script>
