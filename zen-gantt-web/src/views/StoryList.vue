<template>
  <Layout>
    <div class="story-list">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>需求列表</span>
            <el-button type="primary" :icon="Refresh" @click="loadData">刷新</el-button>
          </div>
        </template>

        <!-- 筛选栏 -->
        <el-form :model="query" inline class="filter-form">
          <el-form-item label="关键词">
            <el-input v-model="query.keyword" placeholder="输入标题搜索" clearable @keyup.enter="handleSearch" />
          </el-form-item>
          <el-form-item label="状态">
            <el-select v-model="query.status" placeholder="全部状态" clearable style="width: 120px">
              <el-option label="草稿" value="draft" />
              <el-option label="激活" value="active" />
              <el-option label="已关闭" value="closed" />
              <el-option label="已变更" value="changed" />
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
          <el-form-item label="指派人">
            <el-select
              v-model="query.assignedTo"
              placeholder="选择指派人"
              clearable
              filterable
              style="width: 160px"
            >
              <el-option
                v-for="user in userList"
                :key="user.account"
                :label="user.realname ? `${user.realname} (${user.account})` : user.account"
                :value="user.account"
              />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">查询</el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>

        <el-divider />

        <!-- 统计卡片 -->
        <el-row :gutter="16" class="stats-row">
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">总需求</div>
              <div class="stat-value">{{ total }}</div>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">激活</div>
              <div class="stat-value" style="color: #67C23A">{{ statusCount.active }}</div>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">草稿</div>
              <div class="stat-value" style="color: #E6A23C">{{ statusCount.draft }}</div>
            </div>
          </el-col>
          <el-col :span="4">
            <div class="stat-item">
              <div class="stat-label">已关闭</div>
              <div class="stat-value" style="color: #909399">{{ statusCount.closed }}</div>
            </div>
          </el-col>
        </el-row>

        <el-divider />

        <!-- 数据表格 -->
        <el-table :data="storyList" v-loading="loading" stripe>
          <el-table-column prop="id" label="ID" width="70" />
          <el-table-column prop="title" label="标题" min-width="220" show-overflow-tooltip>
            <template #default="{ row }">
              <el-link type="primary" @click="handleViewDetail(row)">{{ row.title }}</el-link>
            </template>
          </el-table-column>
          <el-table-column prop="type" label="类型" width="90">
            <template #default="{ row }">
              <el-tag v-if="row.type === 'story'" type="primary" size="small">研发需求</el-tag>
              <el-tag v-else type="warning" size="small">用户需求</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <StatusTag :status="row.status" />
            </template>
          </el-table-column>
          <el-table-column prop="stage" label="阶段" width="100">
            <template #default="{ row }">
              <el-tag size="small" effect="plain">{{ formatStage(row.stage) }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="pri" label="优先级" width="80">
            <template #default="{ row }">
              <PriorityTag :priority="row.pri" />
            </template>
          </el-table-column>
          <el-table-column prop="estimate" label="预计工时" width="90" align="right">
            <template #default="{ row }">
              {{ row.estimate || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="product" label="产品" width="140">
            <template #default="{ row }">
              {{ row.product?.name || '-' }}
            </template>
          </el-table-column>
          <el-table-column prop="assignedTo" label="指派人" width="120">
            <template #default="{ row }">
              <el-tag v-if="row.assignedTo" size="small" type="info">{{ formatAssignee(row.assignedTo) }}</el-tag>
              <span v-else>-</span>
            </template>
          </el-table-column>
          <el-table-column prop="openedDate" label="创建时间" width="170">
            <template #default="{ row }">
              {{ formatDate(row.openedDate) }}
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
      <el-dialog v-model="detailVisible" title="需求详情" width="600px">
        <el-descriptions :column="2" border v-if="currentStory">
          <el-descriptions-item label="ID">{{ currentStory.id }}</el-descriptions-item>
          <el-descriptions-item label="标题">{{ currentStory.title }}</el-descriptions-item>
          <el-descriptions-item label="类型">{{ currentStory.type }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ currentStory.status }}</el-descriptions-item>
          <el-descriptions-item label="优先级">{{ currentStory.pri }}</el-descriptions-item>
          <el-descriptions-item label="预计工时">{{ currentStory.estimate }}</el-descriptions-item>
          <el-descriptions-item label="指派人">{{ formatAssignee(currentStory.assignedTo) || '-' }}</el-descriptions-item>
          <el-descriptions-item label="创建人">{{ currentStory.openedBy }}</el-descriptions-item>
          <el-descriptions-item label="创建时间" :span="2">{{ currentStory.openedDate }}</el-descriptions-item>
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
import { getStoryList } from '@/api/story'
import { getUserList } from '@/api/user'
import type { Story } from '@/types/story'
import type { User } from '@/api/user'
import { Refresh } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const loading = ref(false)
const storyList = ref<Story[]>([])
const total = ref(0)
const userList = ref<User[]>([])

const query = reactive({
  page: 1,
  size: 20,
  keyword: '',
  status: '',
  pri: undefined as number | undefined,
  assignedTo: ''
})

const statusCount = computed(() => {
  const counts = { active: 0, draft: 0, closed: 0, changed: 0, total: 0 }
  storyList.value.forEach(s => {
    counts.total++
    if (s.status === 'active') counts.active++
    else if (s.status === 'draft') counts.draft++
    else if (s.status === 'closed') counts.closed++
    else if (s.status === 'changed') counts.changed++
  })
  return counts
})

const loadUsers = async () => {
  try {
    userList.value = await getUserList()
  } catch (error) {
    console.error('加载用户列表失败', error)
  }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await getStoryList({
      page: query.page,
      size: query.size,
      keyword: query.keyword || undefined,
      status: query.status || undefined,
      pri: query.pri,
      assignedTo: query.assignedTo || undefined
    })
    storyList.value = res.records || []
    total.value = res.total || 0
  } catch (error) {
    console.error('加载需求列表失败', error)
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
  query.pri = undefined
  query.assignedTo = ''
  loadData()
}

const formatDate = (date: string) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

const formatStage = (stage: string) => {
  const map: Record<string, string> = {
    wait: '等待',
    planned: '已计划',
    projected: '已立项',
    developing: '研发中',
    developed: '研发完毕',
    testing: '测试中',
    tested: '测试完毕',
    verified: '已验收',
    released: '已发布',
    closed: '已关闭'
  }
  return map[stage] || stage
}

const formatAssignee = (account: string) => {
  const user = userList.value.find(u => u.account === account)
  return user?.realname ? `${user.realname} (${account})` : account
}

const detailVisible = ref(false)
const currentStory = ref<Story | null>(null)

const handleViewDetail = (row: Story) => {
  currentStory.value = row
  detailVisible.value = true
}

onMounted(() => {
  loadUsers()
  loadData()
})
</script>

<style scoped lang="scss">
.story-list {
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

  .pagination {
    margin-top: 20px;
    justify-content: flex-end;
  }
}
</style>
