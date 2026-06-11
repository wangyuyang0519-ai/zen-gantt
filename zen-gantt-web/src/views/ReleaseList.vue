<template>
  <Layout>
    <div class="release-list">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>发布文档</span>
            <div>
              <el-button type="primary" @click="handleCreate">新建发布文档</el-button>
            </div>
          </div>
        </template>

        <!-- 筛选栏 -->
        <el-form :model="query" inline class="filter-form">
          <el-form-item label="版本号">
            <el-input v-model="query.version" placeholder="输入版本号" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="query.publishStatus" placeholder="全部状态" clearable style="width: 140px">
              <el-option label="草稿" value="draft" />
              <el-option label="待发布" value="ready" />
              <el-option label="发布中" value="publishing" />
              <el-option label="已发布" value="published" />
              <el-option label="已回滚" value="rolled_back" />
              <el-option label="已中止" value="aborted" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>

        <el-divider />

        <!-- 列表 -->
        <el-table :data="list" v-loading="loading" stripe>
          <el-table-column prop="docNo" label="文档编号" width="180" />
          <el-table-column prop="title" label="标题" min-width="200" show-overflow-tooltip />
          <el-table-column prop="version" label="版本号" width="100" />
          <el-table-column prop="publishStatus" label="状态" width="100">
            <template #default="{ row }">
              <el-tag :type="statusType(row.publishStatus)">{{ statusLabel(row.publishStatus) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="planPublishDate" label="计划发布日期" width="130" />
          <el-table-column prop="actualPublishDate" label="实际发布日期" width="130" />
          <el-table-column prop="publisher" label="发布负责人" width="100" />
          <el-table-column prop="creator" label="创建人" width="100" />
          <el-table-column label="操作" width="200" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
              <el-button
                v-if="row.publishStatus === 'draft' || row.publishStatus === 'ready'"
                type="success"
                size="small"
                @click="handlePublish(row)"
              >发布</el-button>
              <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <!-- 分页 -->
        <el-pagination
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50]"
          layout="total, sizes, prev, pager, next"
          class="pagination"
          @size-change="handleSearch"
          @current-change="handleSearch"
        />
      </el-card>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import Layout from '@/components/common/Layout.vue'
import { releaseApi } from '@/api/release'
import type { ReleaseDoc } from '@/api/release'

const router = useRouter()
const loading = ref(false)
const list = ref<ReleaseDoc[]>([])
const total = ref(0)

const query = reactive({
  page: 1,
  size: 20,
  version: '',
  publishStatus: ''
})

const statusMap: Record<string, { label: string; type: any }> = {
  draft: { label: '草稿', type: 'info' },
  ready: { label: '待发布', type: 'warning' },
  publishing: { label: '发布中', type: 'primary' },
  published: { label: '已发布', type: 'success' },
  rolled_back: { label: '已回滚', type: 'danger' },
  aborted: { label: '已中止', type: 'danger' }
}

function statusLabel(status: string) {
  return statusMap[status]?.label || status
}

function statusType(status: string) {
  return statusMap[status]?.type || 'info'
}

async function loadData() {
  loading.value = true
  try {
    const res: any = await releaseApi.list(query)
    list.value = res.records || []
    total.value = res.total || 0
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function handleSearch() {
  query.page = 1
  loadData()
}

function handleReset() {
  query.version = ''
  query.publishStatus = ''
  query.page = 1
  loadData()
}

function handleCreate() {
  router.push('/releases/create')
}

function handleEdit(row: ReleaseDoc) {
  router.push(`/releases/${row.id}`)
}

async function handlePublish(row: ReleaseDoc) {
  try {
    await ElMessageBox.confirm('确认标记为已发布？', '提示', { type: 'warning' })
    await releaseApi.publish(row.id)
    ElMessage.success('发布成功')
    loadData()
  } catch (e) {
    // cancel
  }
}

async function handleDelete(row: ReleaseDoc) {
  try {
    await ElMessageBox.confirm('确认删除该发布文档？', '提示', { type: 'warning' })
    await releaseApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (e) {
    // cancel
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.release-list {
  .card-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
  }
  .filter-form {
    margin-bottom: 8px;
  }
  .pagination {
    margin-top: 16px;
    justify-content: flex-end;
  }
}
</style>
