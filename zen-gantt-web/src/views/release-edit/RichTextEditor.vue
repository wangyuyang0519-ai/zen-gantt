<template>
  <div class="rich-text-editor">
    <el-input
      v-model="content"
      type="textarea"
      :rows="24"
      placeholder="请输入内容...支持 Markdown 格式"
    />
    <div class="actions">
      <el-button type="primary" @click="handleSave">💾 保存内容</el-button>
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

const content = ref('')

watch(() => props.section, (s) => {
  try {
    const json = JSON.parse(s.contentJson || '{}')
    content.value = json.content || ''
  } catch {
    content.value = s.contentJson || ''
  }
}, { immediate: true })

function handleSave() {
  const json = JSON.stringify({ content: content.value })
  emit('save', json)
  ElMessage.success('内容已保存')
}
</script>

<style scoped lang="scss">
.rich-text-editor {
  .actions {
    margin-top: 12px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
