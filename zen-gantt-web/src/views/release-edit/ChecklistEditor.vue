<template>
  <div class="checklist-editor">
    <div class="toolbar">
      <el-button type="primary" size="small" @click="addItem">+ 添加检查项</el-button>
    </div>
    <div class="checklist">
      <div v-for="(item, idx) in items" :key="idx" class="checklist-item">
        <el-checkbox v-model="item.checked" size="large" />
        <el-input v-model="item.text" placeholder="检查项内容" style="flex: 1" @change="autoSave" />
        <el-button type="danger" size="small" @click="removeItem(idx)">删除</el-button>
      </div>
    </div>
    <div class="actions">
      <el-button type="primary" @click="handleSave">💾 保存</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import type { ReleaseSection } from '@/api/release'

const props = defineProps<{
  section: ReleaseSection
}>()

const emit = defineEmits<{
  save: [string]
}>()

const items = ref<{ checked: boolean; text: string }[]>([])

watch(() => props.section, (s) => {
  try {
    const json = JSON.parse(s.contentJson || '{}')
    items.value = json.items || []
  } catch {
    items.value = []
  }
}, { immediate: true })

function addItem() {
  items.value.push({ checked: false, text: '' })
}

function removeItem(idx: number) {
  items.value.splice(idx, 1)
}

function autoSave() {
  // 可选：自动保存
}

function handleSave() {
  const json = JSON.stringify({ items: items.value })
  emit('save', json)
  ElMessage.success('Checklist 已保存')
}
</script>

<style scoped lang="scss">
.checklist-editor {
  .toolbar {
    margin-bottom: 12px;
  }
  .checklist {
    .checklist-item {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 10px;
      padding: 8px;
      background: #f5f7fa;
      border-radius: 6px;
    }
  }
  .actions {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
