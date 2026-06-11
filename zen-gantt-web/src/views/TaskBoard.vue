<template>
  <Layout>
    <div class="task-board">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>任务看板</span>
            <div>
              <el-button @click="$router.push('/tasks')">返回列表</el-button>
              <el-button type="primary" :icon="Refresh" @click="loadBoard">刷新</el-button>
            </div>
          </div>
        </template>

        <!-- 筛选 -->
        <el-form inline class="filter-form">
          <el-form-item label="项目">
            <el-select v-model="projectId" placeholder="全部项目" clearable style="width: 200px" @change="loadBoard">
              <el-option v-for="p in projectList" :key="p.id" :label="p.name" :value="p.id" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button @click="projectId = undefined; loadBoard()">重置</el-button>
          </el-form-item>
        </el-form>

        <el-divider />

        <!-- 看板 -->
        <div class="board-container">
          <div v-for="column in columns" :key="column.key" class="board-column">
            <div class="column-header" :style="{ backgroundColor: column.color }">
              <span>{{ column.label }}</span>
              <el-tag size="small" type="info">{{ boardData[column.key]?.length || 0 }}</el-tag>
            </div>
            <div class="column-body">
              <el-card
                v-for="task in boardData[column.key]"
                :key="task.id"
                shadow="hover"
                class="task-card"
                :body-style="{ padding: '12px' }"
              >
                <div class="task-title">{{ task.name }}</div>
                <div class="task-meta">
                  <PriorityTag :priority="task.pri" />
                  <el-tag v-if="task.assignedTo" size="small" type="info">{{ task.assignedTo }}</el-tag>
                </div>
                <div v-if="task.story" class="task-story">
                  <el-link type="info" size="small">{{ task.story.title || task.story }}</el-link>
                </div>
                <div class="task-time">
                  <span v-if="task.deadline" :class="{ 'text-danger': isOverdue(task) }">
                    <el-icon><Calendar /></el-icon> {{ task.deadline }}
                  </span>
                  <span v-if="task.estimate">
                    <el-icon><Timer /></el-icon> {{ task.estimate }}h
                  </span>
                </div>
              </el-card>
              <el-empty v-if="!boardData[column.key]?.length" description="无任务" :image-size="60" />
            </div>
          </div>
        </div>
      </el-card>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import Layout from '@/components/common/Layout.vue'
import PriorityTag from '@/components/common/PriorityTag.vue'
import { getTaskBoard } from '@/api/task'
import { getProjectList } from '@/api/project'
import type { Task } from '@/types/task'
import type { Project } from '@/types/project'
import { Refresh } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const loading = ref(false)
const projectId = ref<number | undefined>()
const projectList = ref<Project[]>([])

interface BoardData {
  wait: Task[]
  doing: Task[]
  done: Task[]
  pause: Task[]
  cancel: Task[]
  closed: Task[]
}

const boardData = reactive<BoardData>({
  wait: [],
  doing: [],
  done: [],
  pause: [],
  cancel: [],
  closed: []
})

const columns = [
  { key: 'wait', label: '未开始', color: '#E4E7ED' },
  { key: 'doing', label: '进行中', color: '#409EFF' },
  { key: 'done', label: '已完成', color: '#67C23A' },
  { key: 'pause', label: '已暂停', color: '#E6A23C' },
  { key: 'cancel', label: '已取消', color: '#F56C6C' },
  { key: 'closed', label: '已关闭', color: '#909399' }
]

const loadProjects = async () => {
  try {
    projectList.value = await getProjectList({ type: 'project' })
  } catch (error) {
    console.error('加载项目列表失败', error)
  }
}

const loadBoard = async () => {
  loading.value = true
  try {
    const data = await getTaskBoard(projectId.value)
    Object.assign(boardData, data)
  } catch (error) {
    console.error('加载看板失败', error)
  } finally {
    loading.value = false
  }
}

const isOverdue = (task: Task) => {
  if (!task.deadline || task.status === 'done' || task.status === 'closed') return false
  return dayjs(task.deadline).isBefore(dayjs(), 'day')
}

onMounted(() => {
  loadProjects()
  loadBoard()
})
</script>

<style scoped lang="scss">
.task-board {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }

  .filter-form {
    margin-bottom: 8px;
  }

  .board-container {
    display: flex;
    gap: 16px;
    overflow-x: auto;
    padding-bottom: 8px;

    .board-column {
      flex: 0 0 280px;
      min-height: 500px;
      background: #f5f7fa;
      border-radius: 8px;
      display: flex;
      flex-direction: column;

      .column-header {
        padding: 12px 16px;
        border-radius: 8px 8px 0 0;
        color: #fff;
        font-weight: 500;
        display: flex;
        align-items: center;
        justify-content: space-between;
      }

      .column-body {
        flex: 1;
        padding: 12px;
        overflow-y: auto;
        max-height: calc(100vh - 300px);

        .task-card {
          margin-bottom: 10px;
          cursor: pointer;
          transition: transform 0.2s;

          &:hover {
            transform: translateY(-2px);
          }

          .task-title {
            font-size: 14px;
            font-weight: 500;
            color: #303133;
            margin-bottom: 8px;
            line-height: 1.4;
          }

          .task-meta {
            display: flex;
            gap: 8px;
            margin-bottom: 6px;
          }

          .task-story {
            font-size: 12px;
            color: #909399;
            margin-bottom: 6px;
          }

          .task-time {
            display: flex;
            gap: 12px;
            font-size: 12px;
            color: #909399;

            .text-danger {
              color: #F56C6C;
            }
          }
        }
      }
    }
  }
}
</style>
