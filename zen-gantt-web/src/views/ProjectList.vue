<template>
  <Layout>
    <div class="project-list">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>项目列表</span>
            <div>
              <el-select v-model="filterType" placeholder="类型" clearable style="width: 120px; margin-right: 10px" @change="loadData">
                <el-option label="项目" value="project" />
                <el-option label="迭代" value="execution" />
                <el-option label="项目集" value="program" />
              </el-select>
              <el-button type="primary" :icon="Refresh" @click="loadData">刷新</el-button>
            </div>
          </div>
        </template>

        <el-table :data="projectList" v-loading="loading" stripe>
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="name" label="项目名称" min-width="200">
            <template #default="{ row }">
              <el-link type="primary">{{ row.name }}</el-link>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="类型" width="90">
            <template #default="{ row }">
              <el-tag size="small">{{ formatType(row.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <StatusTag :status="row.status" />
            </template>
          </el-table-column>
          <el-table-column prop="begin" label="开始日期" width="120" />
          <el-table-column prop="end" label="结束日期" width="120" />
          <el-table-column prop="pm" label="项目经理" width="120" />
          <el-table-column label="进度" width="150">
            <template #default="{ row }">
              <el-progress :percentage="calculateProgress(row)" :status="row.status === 'closed' ? 'success' : ''" />
            </template>
          </el-table-column>
        </el-table>
      </el-card>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import Layout from '@/components/common/Layout.vue'
import StatusTag from '@/components/common/StatusTag.vue'
import { getProjectList } from '@/api/project'
import type { Project } from '@/types/project'
import { Refresh } from '@element-plus/icons-vue'

const loading = ref(false)
const projectList = ref<Project[]>([])
const filterType = ref('')

const loadData = async () => {
  loading.value = true
  try {
    projectList.value = await getProjectList({
      type: filterType.value || undefined
    })
  } catch (error) {
    console.error('加载项目列表失败', error)
  } finally {
    loading.value = false
  }
}

const formatType = (type: string) => {
  const map: Record<string, string> = {
    project: '项目',
    execution: '迭代',
    program: '项目集'
  }
  return map[type] || type
}

const calculateProgress = (row: Project) => {
  // 简化计算：根据状态返回固定进度
  const map: Record<string, number> = {
    wait: 0,
    doing: 50,
    suspended: 30,
    closed: 100,
    delay: 40
  }
  return map[row.status] || 0
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.project-list {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
}
</style>
