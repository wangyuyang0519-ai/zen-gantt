<template>
  <div class="script-editor">
    <el-form label-width="100px">
      <el-form-item label="脚本类型">
        <el-select v-model="scriptType" style="width: 150px">
          <el-option label="Shell" value="shell" />
          <el-option label="SQL" value="sql" />
          <el-option label="Curl" value="curl" />
          <el-option label="其他" value="other" />
        </el-select>
      </el-form-item>
    </el-form>
    <el-input
      v-model="scriptContent"
      type="textarea"
      :rows="14"
      placeholder="请输入执行脚本..."
      class="code-area"
    />
    <el-form-item label="备注" class="mt-2">
      <el-input v-model="remark" type="textarea" :rows="4" placeholder="备注说明..." />
    </el-form-item>
    <el-form-item label="执行状态">
      <el-select v-model="execStatus" style="width: 150px">
        <el-option label="待执行" value="pending" />
        <el-option label="已执行" value="executed" />
        <el-option label="执行失败" value="failed" />
        <el-option label="跳过" value="skipped" />
      </el-select>
      <el-button v-if="execStatus === 'executed'" type="success" size="small" class="ml-2">✓ 已执行</el-button>
    </el-form-item>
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

const scriptType = ref('shell')
const scriptContent = ref('')
const remark = ref('')
const execStatus = ref('pending')

watch(() => props.section, (s) => {
  scriptType.value = s.scriptType || 'shell'
  scriptContent.value = s.scriptContent || ''
  remark.value = s.remark || ''
  execStatus.value = s.execStatus || 'pending'
}, { immediate: true })

function handleSave() {
  const json = JSON.stringify({
    scriptType: scriptType.value,
    scriptContent: scriptContent.value,
    remark: remark.value,
    execStatus: execStatus.value
  })
  emit('save', json)
  ElMessage.success('脚本已保存')
}
</script>

<style scoped lang="scss">
.script-editor {
  .code-area {
    font-family: 'Courier New', monospace;
    font-size: 13px;
  }
  .mt-2 {
    margin-top: 12px;
  }
  .ml-2 {
    margin-left: 12px;
  }
  .actions {
    margin-top: 16px;
    display: flex;
    justify-content: flex-end;
  }
}
</style>
