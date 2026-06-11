<template>
  <div class="factory-editor">
    <div class="toolbar">
      <el-button type="primary" size="small" @click="showAdd = true">+ 添加工厂</el-button>
    </div>
    <el-table :data="factories" border size="small" stripe>
      <el-table-column type="index" width="50" />
      <el-table-column label="工厂名称" min-width="150">
        <template #default="{ row }">
          <el-input v-model="row.factoryName" size="small" @change="updateFactory(row)" />
        </template>
      </el-table-column>
      <el-table-column label="当前版本" width="120">
        <template #default="{ row }">
          <el-input v-model="row.currentVersion" size="small" @change="updateFactory(row)" />
        </template>
      </el-table-column>
      <el-table-column label="发布状态" width="120">
        <template #default="{ row }">
          <el-select v-model="row.publishStatus" size="small" @change="updateFactory(row)">
            <el-option label="待发布" value="pending" />
            <el-option label="发布中" value="publishing" />
            <el-option label="成功" value="success" />
            <el-option label="失败" value="failed" />
            <el-option label="跳过" value="skipped" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="计划发布时间" width="160">
        <template #default="{ row }">
          <el-date-picker v-model="row.planPublishTime" type="datetime" size="small" style="width: 150px" @change="updateFactory(row)" />
        </template>
      </el-table-column>
      <el-table-column label="实际发布时间" width="160">
        <template #default="{ row }">
          <el-date-picker v-model="row.actualPublishTime" type="datetime" size="small" style="width: 150px" @change="updateFactory(row)" />
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="150">
        <template #default="{ row }">
          <el-input v-model="row.remark" size="small" @change="updateFactory(row)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80" fixed="right">
        <template #default="{ row }">
          <el-button type="danger" size="small" @click="deleteFactory(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showAdd" title="添加工厂" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="工厂名称" required>
          <el-input v-model="form.factoryName" placeholder="如：鹰美荆门" />
        </el-form-item>
        <el-form-item label="当前版本">
          <el-input v-model="form.currentVersion" placeholder="如：V3.2.25" />
        </el-form-item>
        <el-form-item label="备注">
          <el-input v-model="form.remark" type="textarea" :rows="2" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd = false">取消</el-button>
        <el-button type="primary" @click="addFactory">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { factoryApi } from '@/api/release'
import type { ReleaseFactory } from '@/api/release'

const props = defineProps<{
  docId: number
  factories: ReleaseFactory[]
}>()

const emit = defineEmits<{
  refresh: []
}>()

const showAdd = ref(false)
const form = reactive({
  factoryName: '',
  currentVersion: '',
  remark: ''
})

async function addFactory() {
  if (!form.factoryName) {
    ElMessage.warning('请输入工厂名称')
    return
  }
  try {
    await factoryApi.add(props.docId, {
      factoryName: form.factoryName,
      currentVersion: form.currentVersion,
      remark: form.remark
    })
    ElMessage.success('添加成功')
    showAdd.value = false
    form.factoryName = ''
    form.currentVersion = ''
    form.remark = ''
    emit('refresh')
  } catch (e) {
    console.error(e)
  }
}

async function updateFactory(row: ReleaseFactory) {
  try {
    await factoryApi.update(props.docId, row.id, row)
  } catch (e) {
    console.error(e)
  }
}

async function deleteFactory(row: ReleaseFactory) {
  try {
    await ElMessageBox.confirm('确认删除该工厂？', '提示', { type: 'warning' })
    await factoryApi.delete(props.docId, row.id)
    ElMessage.success('删除成功')
    emit('refresh')
  } catch (e) {
    // cancel
  }
}
</script>

<style scoped lang="scss">
.factory-editor {
  .toolbar {
    margin-bottom: 12px;
  }
}
</style>
