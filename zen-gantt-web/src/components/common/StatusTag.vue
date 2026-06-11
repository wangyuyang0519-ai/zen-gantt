<template>
  <el-tag :type="tagType" size="small">{{ label }}</el-tag>
</template>

<script setup lang="ts">
import { computed } from 'vue'

const props = defineProps<{
  status: string
}>()

const tagType = computed(() => {
  const map: Record<string, string> = {
    active: 'success',
    closed: 'info',
    draft: 'warning',
    changed: 'danger',
    wait: 'info',
    doing: 'primary',
    done: 'success',
    pause: 'warning',
    cancel: 'danger'
  }
  return map[props.status] || 'info'
})

const label = computed(() => {
  const map: Record<string, string> = {
    active: '激活',
    closed: '已关闭',
    draft: '草稿',
    changed: '已变更',
    wait: '未开始',
    doing: '进行中',
    done: '已完成',
    pause: '已暂停',
    cancel: '已取消'
  }
  return map[props.status] || props.status
})
</script>
