<template>
  <Layout>
    <div class="dashboard">
      <el-row :gutter="20">
        <el-col :span="6">
          <el-card shadow="hover">
            <template #header>
              <div class="card-header">
                <span>活跃项目</span>
                <el-icon color="#409EFF" :size="20"><FolderOpened /></el-icon>
              </div>
            </template>
            <div class="card-value">{{ stats.activeProjects }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <template #header>
              <div class="card-header">
                <span>进行中需求</span>
                <el-icon color="#67C23A" :size="20"><Document /></el-icon>
              </div>
            </template>
            <div class="card-value" style="color: #67C23A">{{ stats.activeStories }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <template #header>
              <div class="card-header">
                <span>待处理任务</span>
                <el-icon color="#E6A23C" :size="20"><List /></el-icon>
              </div>
            </template>
            <div class="card-value" style="color: #E6A23C">{{ stats.pendingTasks }}</div>
          </el-card>
        </el-col>
        <el-col :span="6">
          <el-card shadow="hover">
            <template #header>
              <div class="card-header">
                <span>延期预警</span>
                <el-icon color="#F56C6C" :size="20"><Warning /></el-icon>
              </div>
            </template>
            <div class="card-value" style="color: #F56C6C">{{ stats.delayWarnings }}</div>
          </el-card>
        </el-col>
      </el-row>

      <el-row :gutter="20" style="margin-top: 20px">
        <el-col :span="16">
          <el-card shadow="hover">
            <template #header>项目进度概览</template>
            <div class="project-list-mini">
              <div v-for="p in projectProgress" :key="p.id" class="progress-item">
                <div class="progress-info">
                  <span class="project-name">{{ p.name }}</span>
                  <span class="project-percent">{{ p.progress }}%</span>
                </div>
                <el-progress :percentage="p.progress" :status="p.status === 'closed' ? 'success' : ''" :stroke-width="10" />
              </div>
            </div>
          </el-card>
        </el-col>
        <el-col :span="8">
          <el-card shadow="hover">
            <template #header>快捷入口</template>
            <div class="quick-links">
              <el-button type="primary" plain @click="$router.push('/stories')">
                <el-icon><Document /></el-icon> 需求列表
              </el-button>
              <el-button type="success" plain @click="$router.push('/tasks')">
                <el-icon><List /></el-icon> 任务列表
              </el-button>
              <el-button type="warning" plain @click="$router.push('/tasks/board')">
                <el-icon><Grid /></el-icon> 任务看板
              </el-button>
              <el-button type="info" plain @click="$router.push('/gantt')">
                <el-icon><Timer /></el-icon> 甘特图
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { reactive } from 'vue'
import Layout from '@/components/common/Layout.vue'

const stats = reactive({
  activeProjects: 5,
  activeStories: 42,
  pendingTasks: 128,
  delayWarnings: 3
})

const projectProgress = [
  { id: 1, name: '电商平台 V2.0', progress: 75, status: 'doing' },
  { id: 2, name: '移动端适配', progress: 40, status: 'doing' },
  { id: 3, name: '支付系统升级', progress: 90, status: 'doing' },
  { id: 4, name: '数据中台建设', progress: 20, status: 'wait' },
  { id: 5, name: '用户中心重构', progress: 100, status: 'closed' }
]
</script>

<style scoped lang="scss">
.dashboard {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-size: 14px;
    color: #606266;
  }

  .card-value {
    font-size: 32px;
    font-weight: 600;
    color: #303133;
    text-align: center;
    padding: 10px 0;
  }

  .project-list-mini {
    .progress-item {
      margin-bottom: 16px;

      .progress-info {
        display: flex;
        justify-content: space-between;
        margin-bottom: 6px;

        .project-name {
          font-size: 14px;
          color: #303133;
        }

        .project-percent {
          font-size: 14px;
          color: #606266;
        }
      }
    }
  }

  .quick-links {
    display: flex;
    flex-direction: column;
    gap: 10px;

    .el-button {
      justify-content: flex-start;
      padding-left: 20px;
    }
  }
}
</style>
