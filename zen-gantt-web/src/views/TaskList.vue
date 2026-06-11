<template>
  <Layout>
    <div class="task-list">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>任务列表</span>
            <div>
              <el-button :type="viewMode === 'table' ? 'primary' : 'default'" @click="viewMode = 'table'">表格</el-button>
              <el-button :type="viewMode === 'board' ? 'primary' : 'default'" @click="$router.push('/tasks/board')">看板</el-button>
              <el-button type="primary" :icon="Refresh" @click="loadData">刷新</el-button>
            </div>
          </div>
        </template>

        <!-- 筛选栏 -->
        <el-form :model="query" inline class="filter-form">
          <el-form-item label="关键词">
            <el-input v-model="query.keyword" placeholder="输入名称搜索" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px">
              <el-option label="未开始" value="wait" />
              <el-option label="进行中" value="doing" />
              <el-option label="已完成" value="done" />
              <el-option label="已暂停" value="pause" />
              <el-option label="已取消" value="cancel" />
              <el-option label="已关闭" value="closed" />
            </el-select>
          </el-form-item>
          <el-form-item label="类型">
            <el-select v-model="query.type" placeholder="全部类型" clearable style="width: 120px">
              <el-option label="设计" value="design" />
              <el-option label="开发" value="devel" />
              <el-option label="测试" value="test" />
              <el-option label="其他" value="misc" />
            </el-select>
          </el-form-item>
          <el-form-item label="优先级">
            <el-select v-model="query.pri" placeholder="全部" clearable style="width: 100px">
              <el-option label="紧急" :value="1" />
              <el-option label="高" :value="2" />
              <el-option label="中" :value="3" />
              <el-option label="低" :value="4" />
            </el-select>
          </el-form-item>
          <el-form-item label="负责人">
            <el-input v-model="query.assignedTo" placeholder="负责人账号" clearable style="width: 140px" />
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>

        <el-divider />

        <!-- 工时统计 -->
        <el-row :gutter="16" class="stats-row">
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">总任务</div>
              <div class="stat-value">{{ total }}</div>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">预计总工时</div>
              <div class="stat-value" style="color: #409EFF">{{ totalEstimate }}</div>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">已消耗工时</div>
              <div class="stat-value" style="color: #67C23A">{{ totalConsumed }}</div>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">剩余工时</div>
              <div class="stat-value" style="color: #E6A23C">{{ totalLeft }}</div>
            </div>
          </el-col>
        </el-row>

        <el-divider />

        <!-- 数据表格 -->
        <el-table :data="taskList" v-loading="loading" stripe>
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="name" label="名称" min-width="200" show-overflow-tooltip>
            <template #default="{ row }">
              <el-link type="primary" @click="handleViewDetail(row)">{{ row.name }}</el-link>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="类型" width="90">
            <template #default="{ row }">
              <el-tag size="small" effect="plain">{{ formatTaskType(row.type) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <StatusTag :status="row.status" />
            </template>
          </el-table-column>
          <el-table-column prop="pri" label="优先级" width="80">
            <template #default="{ row }">
              <PriorityTag :priority="row.pri" />
            </template>
          </el-table-column>
          <el-table-column prop="estimate" label="预计" width="80" align="right" />
          <el-table-column prop="consumed" label="已消耗" width="80" align="right" />
          <el-table-column prop="left" label="剩余" width="80" align="right" />
          <el-table-column label="进度" width="120">
            <template #default="{ row }">
              <el-progress
                :percentage="calculateProgress(row)"
                :status="row.status === 'done' ? 'success' : ''"
                :stroke-width="8"
              />
            </template>
          </el-table-column>
          <el-table-column prop="story" label="关联需求" min-width="160">
            <template #default="{ row }">
              <el-link v-if="row.story" type="info" size="small">{{ row.story.title || row.story }}</el-link>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="assignedTo" label="负责人" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.assignedTo" size="small" type="info">{{ row.assignedTo }}</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="deadline" label="截止日期" width="120">
            <template #default="{ row }">
              <span :class="{ 'text-danger': isOverdue(row) }">{{ row.deadline || '-' }}</span>
            </template>
          </el-table-column>
        </el-table>

        <el-pagination
          class="pagination"
          v-model:current-page="query.page"
          v-model:page-size="query.size"
          :total="total"
          :page-sizes="[10, 20, 50, 100]"
          layout="total, sizes, prev, pager, next"
          @change="loadData"
        />
      </el-card>

      <!-- 详情弹窗 -->
      <el-dialog v-model="detailVisible" title="任务详情" width="600px">
        <el-descriptions :column="2" border v-if="currentTask">
          <el-descriptions-item label="ID">{{ currentTask.id }}</el-descriptions-item>
          <el-descriptions-item label="名称">{{ currentTask.name }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ currentTask.type }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ currentTask.status }}</el-descriptions-item>
          <el-descriptions-item label="预计工时">{{ currentTask.estimate }}</el-descriptions-item>
          <el-descriptions-item label="已消耗">{{ currentTask.consumed }}</el-descriptions-item>
          <el-descriptions-item label="剩余">{{ currentTask.left }}</el-descriptions-item>
          <el-descriptions-item label="负责人">{{ currentTask.assignedTo || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-dialog>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed } from 'vue'
import Layout from '@/components/common/Layout.vue'
import StatusTag from '@/components/common/StatusTag.vue'
import PriorityTag from '@/components/common/PriorityTag.vue'
import { getTaskList } from '@/api/task'
import type { Task } from '@/types/task'
import { Refresh } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const loading = ref(false)
const taskList = ref<Task[]>([])
const total = ref(0)
const viewMode = ref('table')

const query = reactive({
  page: 1,
  size: 20,
  keyword: '',
  status: '',
  type: '',
  pri: undefined as number | undefined,
  assignedTo: ''
})

const totalEstimate = computed(() => taskList.value.reduce((sum, t) => sum + (t.estimate || 0), 0).toFixed(1))
const totalConsumed = computed(() => taskList.value.reduce((sum, t) => sum + (t.consumed || 0), 0).toFixed(1))
const totalLeft = computed(() => taskList.value.reduce((sum, t) => sum + (t.left || 0), 0).toFixed(1))

const loadData = async () => {
  loading.value = true
  try {
    const res = await getTaskList({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      status: query.status || undefined,
      type: query.type || undefined,
      pri: query.pri,
      assignedTo: query.assignedTo || undefined
    })
    taskList.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error('加载任务列表失败', error)
  } finally {
    loading.value = false
  }
}

const handleSearch = () => {
  query.page = 1
  loadData()
}

const handleReset = () => {
  query.page = 1
  query.keyword = ''
  query.status = ''
  query.type = ''
  query.pri = undefined
  query.assignedTo = ''
  loadData()
}

const calculateProgress = (row: Task) => {
  if (!row.estimate || row.estimate === 0) return 0
  const consumed = row.consumed || 0
  const left = row.left || 0
  if (consumed + left === 0) return 0
  return Math.round((consumed / (consumed + left)) * 100)
}

const formatTaskType = (type: string) => {
  const map: Record<string, string> = {
    design: '设计',
    devel: '开发',
    test: '测试',
    study: '研究',
    discuss: '讨论',
    ui: 'UI',
    ai: 'AI',
    affair: '事务',
    misc: '其他'
  }
  return map[type] || type
}

const isOverdue = (row: Task) => {
  if (!row.deadline || row.status === 'done' || row.status === 'closed') return false
  return dayjs(row.deadline).isBefore(dayjs(), 'day')
}

// 详情弹窗
const detailVisible = ref(false)
const currentTask = ref<Task | null>(null)

const handleViewDetail = (row: Task) => {
  currentTask.value = row
  detailVisible.value = true
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.task-list {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .filter-form {
    margin-bottom: 8px;
  }

  .stats-row {
    margin-bottom: 8px;

    .stat-item {
      text-align: center;
      padding: 12px;
      background: #f5f7fa;
      border-radius: 4px;

      .stat-label {
        font-size: 12px;
        color: #909399;
        margin-bottom: 4px;
      }

      .stat-value {
        font-size: 20px;
        font-weight: 600;
        color: #303133;
      }
    }
  }

  .text-danger {
    color: #F56C6C;
    font-weight: 500;
  }

  .pagination {
    margin-top: 20px;
    justify-content: flex-end;
  }
}
</style>
