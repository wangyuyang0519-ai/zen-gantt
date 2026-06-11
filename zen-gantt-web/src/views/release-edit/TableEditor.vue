<template>
  <div class="table-editor">
    <div class="toolbar">
      <el-button size="small" @click="addColumn">+ 添加列</el-button>
      <el-button size="small" @click="addRow">+ 添加行</el-button>
    </div>
    <el-table :data="rows" border size="small">
      <el-table-column v-for="(col, idx) in columns" :key="idx" :label="col">
        <template #header>
          <el-input v-model="columns[idx]" size="small" @change="autoSave" />
        </template>
        <template #default="{ row }">
          <el-input v-model="row[idx]" size="small" @change="autoSave" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80">
        <template #default="{ $index }">
          <el-button type="danger" size="small" @click="removeRow($index)">删</el-button>
        </template>
      </el-table-column>
    </el-table>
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

const columns = ref<string[]>(['列1', '列2', '列3'])
const rows = ref<Record<string, string>[]>([])

watch(() => props.section, (s) => {
  try {
    const json = JSON.parse(s.contentJson || '{}')
    columns.value = json.columns || ['列1', '列2', '列3']
    rows.value = (json.rows || []).map((r: any) => {
      if (Array.isArray(r)) {
        const obj: Record<string, string> = {}
        r.forEach((v, i) => { obj[i] = v })
        return obj
      }
      return r
    })
  } catch {
    columns.value = ['列1', '列2', '列3']
    rows.value = []
  }
}, { immediate: true })

function addColumn() {
  columns.value.push(`列${columns.value.length + 1}`)
  rows.value.forEach(row => {
    row[columns.value.length - 1] = ''
  })
}

function addRow() {
  const row: Record<string, string> = {}
  columns.value.forEach((_, idx) => { row[idx] = '' })
  rows.value.push(row)
}

function removeRow(idx: number) {
  rows.value.splice(idx, 1)
}

function autoSave() {
  // 可选自动保存
}

function handleSave() {
  const json = JSON.stringify({
    columns: columns.value,
    rows: rows.value
  })
  emit('save', json)
  ElMessage.success('表格已保存')
}
</script>

<style scoped lang="scss">
.table-editor {
  .toolbar {
    margin-bottom: 12px;
  }
  .actions {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
