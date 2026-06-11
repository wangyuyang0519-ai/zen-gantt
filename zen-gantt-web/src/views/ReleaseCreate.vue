<template>
  <Layout>
    <div class="release-create">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>创建发布文档</span>
          </div>
        </template>

        <el-form :model="form" label-width="120px" class="create-form">
          <el-form-item label="文档标题" required>
            <el-input v-model="form.title" placeholder="如：IMS-3.0发布文档V3.2.26" />
          </el-form-item>
          <el-form-item label="版本号" required>
            <el-input v-model="form.version" placeholder="如：V3.2.26" />
          </el-form-item>
          <el-form-item label="选择模板" required>
            <el-select v-model="form.templateId" placeholder="选择发布文档模板" style="width: 300px">
              <el-option
                v-for="t in templates"
                :key="t.id"
                :label="t.templateName"
                :value="t.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="禅道项目">
            <el-select
              v-model="form.zentaoProjectId"
              placeholder="选择禅道项目（可选）"
              clearable
              filterable
              style="width: 300px"
            >
              <el-option
                v-for="p in projects"
                :key="p.id"
                :label="p.name"
                :value="p.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="禅道迭代">
            <el-select
              v-model="form.zentaoExecutionId"
              placeholder="选择禅道迭代（可选）"
              clearable
              filterable
              style="width: 300px"
            >
              <el-option
                v-for="e in executions"
                :key="e.id"
                :label="e.name"
                :value="e.id"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="发布类型">
            <el-radio-group v-model="form.publishType">
              <el-radio label="standard">标准发布</el-radio>
              <el-radio label="hotfix">热修复</el-radio>
            </el-radio-group>
          </el-form-item>
          <el-form-item label="计划发布日期">
            <el-date-picker v-model="form.planPublishDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
          </el-form-item>
          <el-form-item label="发布负责人">
            <el-input v-model="form.publisher" placeholder="发布负责人姓名" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">创建</el-button>
            <el-button @click="handleCancel">取消</el-button>
          </el-form-item>
        </el-form>
      </el-card>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import Layout from '@/components/common/Layout.vue'
import { releaseApi, templateApi } from '@/api/release'
import { getProjectList } from '@/api/project'

const router = useRouter()
const submitting = ref(false)
const templates = ref<any[]>([])
const projects = ref<any[]>([])
const executions = ref<any[]>([])

const form = reactive({
  title: '',
  version: '',
  templateId: null as number | null,
  zentaoProjectId: null as number | null,
  zentaoExecutionId: null as number | null,
  publishType: 'standard',
  planPublishDate: '',
  publisher: ''
})

async function loadTemplates() {
  try {
    const res: any = await templateApi.list()
    templates.value = res || []
    if (templates.value.length > 0) {
      form.templateId = templates.value[0].id
    }
  } catch (e) {
    console.error(e)
  }
}

async function loadProjects() {
  try {
    const res: any = await getProjectList()
    projects.value = res || []
  } catch (e) {
    console.error(e)
  }
}

async function handleSubmit() {
  if (!form.title || !form.version || !form.templateId) {
    ElMessage.warning('请填写必填项')
    return
  }
  submitting.value = true
  try {
    const res: any = await releaseApi.create(form)
    ElMessage.success('创建成功')
    router.push(`/releases/${res.id}`)
  } catch (e) {
    console.error(e)
  } finally {
    submitting.value = false
  }
}

function handleCancel() {
  router.back()
}

onMounted(() => {
  loadTemplates()
  loadProjects()
})
</script>

<style scoped lang="scss">
.release-create {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .create-form {
    max-width: 600px;
  }
}
</style>
