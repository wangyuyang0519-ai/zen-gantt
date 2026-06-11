<template>
  <div class="merge-editor">
    <div class="toolbar">
      <el-button type="primary" size="small" @click="showAdd = true">+ 添加{{ mergeType === 'backend' ? '微服务' : '前端项目' }}</el-button>
    </div>
    <el-table :data="filteredMerges" border size="small" stripe>
      <el-table-column type="index" width="50" />
      <el-table-column label="应用名称" min-width="150">
        <template #default="{ row }">
          <el-input v-model="row.appName" size="small" @change="updateMerge(row)" />
        </template>
      </el-table-column>
      <el-table-column label="合并负责人" width="120">
        <template #default="{ row }">
          <el-input v-model="row.mergeOwner" size="small" @change="updateMerge(row)" />
        </template>
      </el-table-column>
      <el-table-column label="合并进度" width="120">
        <template #default="{ row }">
          <el-select v-model="row.mergeStatus" size="small" @change="updateMerge(row)">
            <el-option label="待合并" value="pending" />
            <el-option label="合并中" value="merging" />
            <el-option label="已合并" value="merged" />
            <el-option label="冲突" value="conflict" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="API打包" width="120">
        <template #default="{ row }">
          <el-select v-model="row.apiPackStatus" size="small" @change="updateMerge(row)">
            <el-option label="待打包" value="pending" />
            <el-option label="打包中" value="packing" />
            <el-option label="已打包" value="packed" />
          </el-select>
        </template>
      </el-table-column>
      <el-table-column label="Git分支" width="160">
        <template #default="{ row }">
          <el-input v-model="row.gitBranch" size="small" @change="updateMerge(row)" />
        </template>
      </el-table-column>
      <el-table-column label="Git Commit" width="120">
        <template #default="{ row }">
          <el-input v-model="row.gitCommit" size="small" @change="updateMerge(row)" />
        </template>
      </el-table-column>
      <el-table-column label="备注" min-width="120">
        <template #default="{ row }">
          <el-input v-model="row.remark" size="small" @change="updateMerge(row)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="80" fixed="right">
        <template #default="{ row }">
          <el-button type="danger" size="small" @click="deleteMerge(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="showAdd" :title="`添加${mergeType === 'backend' ? '微服务' : '前端项目'}`" width="500px">
      <el-form :model="form" label-width="100px">
        <el-form-item :label="mergeType === 'backend' ? '微服务名' : '项目名'" required>
          <el-input v-model="form.appName" />
        </el-form-item>
        <el-form-item label="合并负责人">
          <el-input v-model="form.mergeOwner" />
        </el-form-item>
        <el-form-item label="Git分支">
          <el-input v-model="form.gitBranch" placeholder="如：release/V3.2.27" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd = false">取消</el-button>
        <el-button type="primary" @click="addMerge">确认</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { mergeApi } from '@/api/release'
import type { ReleaseCodeMerge } from '@/api/release'

const props = defineProps<{
  docId: number
  merges: ReleaseCodeMerge[]
  mergeType: string
}>()

const emit = defineEmits<{
  refresh: []
}>()

const showAdd = ref(false)
const form = reactive({
  appName: '',
  mergeOwner: '',
  gitBranch: ''
})

const filteredMerges = computed(() => {
  return props.merges.filter(m => m.mergeType === props.mergeType)
})

async function addMerge() {
  if (!form.appName) {
    ElMessage.warning('请输入名称')
    return
  }
  try {
    await mergeApi.add(props.docId, {
      mergeType: props.mergeType,
      appName: form.appName,
      mergeOwner: form.mergeOwner,
      gitBranch: form.gitBranch
    })
    ElMessage.success('添加成功')
    showAdd.value = false
    form.appName = ''
    form.mergeOwner = ''
    form.gitBranch = ''
    emit('refresh')
  } catch (e) {
    console.error(e)
  }
}

async function updateMerge(row: ReleaseCodeMerge) {
  try {
    await mergeApi.update(props.docId, row.id, row)
  } catch (e) {
    console.error(e)
  }
}

async function deleteMerge(row: ReleaseCodeMerge) {
  try {
    await ElMessageBox.confirm('确认删除？', '提示', { type: 'warning' })
    await mergeApi.delete(props.docId, row.id)
    ElMessage.success('删除成功')
    emit('refresh')
  } catch (e) {
    // cancel
  }
}
</script>

<style scoped lang="scss">
.merge-editor {
  .toolbar {
    margin-bottom: 12px;
  }
}
</style>
