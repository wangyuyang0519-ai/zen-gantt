<template>
  <Layout>
    <div class="release-template">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>发布文档模板</span>
            <el-button type="primary" @click="showCreate = true">新建模板</el-button>
          </div>
        </template>

        <el-table :data="templates" v-loading="loading" stripe>
          <el-table-column prop="templateName" label="模板名称" min-width="200" />
          <el-table-column prop="templateVersion" label="版本" width="100" />
          <el-table-column label="默认" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.isDefault" type="success">是</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column label="系统" width="80">
            <template #default="{ row }">
              <el-tag v-if="row.isSystem" type="info">是</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="createdBy" label="创建人" width="100" />
          <el-table-column prop="createdAt" label="创建时间" width="180" />
          <el-table-column label="操作" width="200">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
              <el-button v-if="!row.isSystem" type="danger" size="small" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-card>

      <!-- 创建/编辑弹窗 -->
      <el-dialog v-model="showCreate" :title="editingId ? '编辑模板' : '新建模板'" width="600px">
        <el-form :model="form" label-width="100px">
          <el-form-item label="模板名称" required>
            <el-input v-model="form.templateName" />
          </el-form-item>
          <el-form-item label="版本" required>
            <el-input v-model="form.templateVersion" />
          </el-form-item>
          <el-form-item label="章节结构">
            <el-input
              v-model="form.sectionsJson"
              type="textarea"
              :rows="10"
              placeholder="JSON格式的章节结构"
            />
          </el-form-item>
          <el-form-item label="设为默认">
            <el-switch v-model="form.isDefault" :active-value="1" :inactive-value="0" />
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showCreate = false">取消</el-button>
          <el-button type="primary" @click="handleSubmit">保存</el-button>
        </template>
      </el-dialog>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import Layout from '@/components/common/Layout.vue'
import { templateApi } from '@/api/release'

const loading = ref(false)
const templates = ref<any[]>([])
const showCreate = ref(false)
const editingId = ref<number | null>(null)

const form = reactive({
  templateName: '',
  templateVersion: '1.0',
  sectionsJson: '{}',
  isDefault: 0
})

async function loadData() {
  loading.value = true
  try {
    const res: any = await templateApi.list()
    templates.value = res || []
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function handleEdit(row: any) {
  editingId.value = row.id
  form.templateName = row.templateName
  form.templateVersion = row.templateVersion
  form.sectionsJson = row.sectionsJson
  form.isDefault = row.isDefault
  showCreate.value = true
}

async function handleDelete(row: any) {
  try {
    await ElMessageBox.confirm('确认删除该模板？', '提示', { type: 'warning' })
    await templateApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // cancel
  }
}

async function handleSubmit() {
  try {
    if (editingId.value) {
      await templateApi.update(editingId.value, form)
    } else {
      await templateApi.create(form)
    }
    ElMessage.success('保存成功')
    showCreate.value = false
    editingId.value = null
    form.templateName = ''
    form.templateVersion = '1.0'
    form.sectionsJson = '{}'
    form.isDefault = 0
    loadData()
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.release-template {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
}
</style>
