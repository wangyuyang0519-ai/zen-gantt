<template>
  <div class="middleware-editor">
    <div class="toolbar">
      <el-button type="primary" size="small" @click="showAdd = true">+ 添加配置项</el-button>
    </div>
    <el-table :data="filteredConfigs" border size="small" stripe>
      <el-table-column type="index" width="50" />
      <el-table-column label="配置项名称" min-width="200">
        <template #default="{ row }">
          <el-input v-model="row.configName" size="small" @change="updateConfig(row)" />
        </template>
      </el-table-column>
      <el-table-column label="配置值" min-width="200">
        <template #default="{ row }">
          <el-input v-model="row.configValue" size="small" @change="updateConfig(row)" />
        </template>
      </el-table-column>
      <el-table-column label="子类型" width="120">
        <template #default="{ row }">
          <el-input v-model="row.configSubtype" size="small" @change="updateConfig(row)" />
        </template>
      </el-table-column>
      <el-table-column label="目标工厂" width="120">
        <template #default="{ row }">
          <el-input v-model="row.targetFactory" size="small" @change="updateConfig(row)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80" fixed="right">
        <template #default="{ row }">
          <el-button type="danger" size="small" @click="deleteConfig(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showAdd" title="添加配置项" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="配置项名称" required>
          <el-input v-model="form.configName" />
        </el-form-item>
        <el-form-item label="配置值">
          <el-input v-model="form.configValue" type="textarea" :rows="3" />
        </el-form-item>
        <el-form-item label="子类型">
          <el-input v-model="form.configSubtype" placeholder="如：exchange / queue / config" />
        </el-form-item>
        <el-form-item label="目标工厂">
          <el-input v-model="form.targetFactory" placeholder="如：仅越南鹰美执行" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd = false">取消</el-button>
        <el-button type="primary" @click="addConfig">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { middlewareApi } from '@/api/release'
import type { ReleaseMiddlewareConfig } from '@/api/release'

const props = defineProps<{
  docId: number
  configs: ReleaseMiddlewareConfig[]
  configType: string
}>()

const emit = defineEmits<{
  refresh: []
}>()

const showAdd = ref(false)
const form = reactive({
  configName: '',
  configValue: '',
  configSubtype: '',
  targetFactory: ''
})

const filteredConfigs = computed(() => {
  return props.configs.filter(c => c.configType === props.configType)
})

async function addConfig() {
  if (!form.configName) {
    ElMessage.warning('请输入配置项名称')
    return
  }
  try {
    await middlewareApi.add(props.docId, {
      configType: props.configType,
      configName: form.configName,
      configValue: form.configValue,
      configSubtype: form.configSubtype,
      targetFactory: form.targetFactory
    })
    ElMessage.success('添加成功')
    showAdd.value = false
    form.configName = ''
    form.configValue = ''
    form.configSubtype = ''
    form.targetFactory = ''
    emit('refresh')
  } catch (e) {
    console.error(e)
  }
}

async function updateConfig(row: ReleaseMiddlewareConfig) {
  try {
    await middlewareApi.update(props.docId, row.id, row)
  } catch (e) {
    console.error(e)
  }
}

async function deleteConfig(row: ReleaseMiddlewareConfig) {
  try {
    await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
    await middlewareApi.delete(props.docId, row.id)
    ElMessage.success('删除成功')
    emit('refresh')
  } catch (e) {
    // cancel
  }
}
</script>

<style scoped lang="scss">
.middleware-editor {
  .toolbar {
    margin-bottom: 12px;
  }
}
</style>
