<template>
  <Layout>
    <div class="gantt-view">
      <div class="gantt-toolbar">
        <div class="toolbar-left">
          <span class="title">📊 甘特图</span>
          <el-select
            v-model="selectedProjectId"
            placeholder="选择项目"
            style="width: 220px; margin-left: 12px"
            filterable
            clearable
            @change="onProjectChange"
          >
            <el-option
              v-for="p in projectList"
              :key="p.id"
              :label="p.name"
              :value="p.id"
            />
          </el-select>
        </div>
        <div class="toolbar-center">
          <el-select
            v-model="selectedStoryAssignees"
            placeholder="需求负责人"
            clearable
            multiple
            collapse-tags
            collapse-tags-tooltip
            filterable
            style="width: 200px"
            @change="onFilterChange"
          >
            <el-option
              v-for="user in userList"
              :key="user.account"
              :label="user.realname ? `${user.realname} (${user.account})` : user.account"
              :value="user.account"
            />
          </el-select>
          <el-select
            v-model="selectedTaskAssignees"
            placeholder="任务负责人"
            clearable
            multiple
            collapse-tags
            collapse-tags-tooltip
            filterable
            style="width: 200px; margin-left: 8px"
            @change="onFilterChange"
          >
            <el-option
              v-for="user in userList"
              :key="user.account"
              :label="user.realname ? `${user.realname} (${user.account})` : user.account"
              :value="user.account"
            />
          </el-select>
        </div>
        <div class="toolbar-right">
          <el-tag v-if="hasCachedFilters" type="success" size="small" effect="light">
            <el-icon><Check /></el-icon> 已加载上次筛选
          </el-tag>
          <el-radio-group v-model="scaleMode" size="small" @change="onScaleChange">
            <el-radio-button label="day">日视图</el-radio-button>
            <el-radio-button label="week">周视图</el-radio-button>
            <el-radio-button label="month">月视图</el-radio-button>
          </el-radio-group>
          <el-button size="small" :icon="Refresh" @click="loadGanttData">刷新</el-button>
          <el-button size="small" type="danger" plain :icon="Delete" @click="clearCache">清除缓存</el-button>
        </div>
      </div>

      <div v-loading="loading" class="gantt-wrapper">
        <div ref="ganttRef" class="gantt-chart"></div>
        <el-empty v-if="!loading && ganttData.nodes.length === 0" description="请选择项目查看甘特图" />
      </div>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import Layout from '@/components/common/Layout.vue'
import { getProjectList } from '@/api/project'
import { getUserList } from '@/api/user'
import { getProjectGantt } from '@/api/gantt'
import type { Project } from '@/types/project'
import type { User } from '@/api/user'
import type { GanttData, GanttNode } from '@/api/gantt'
import { Refresh, Delete, Check } from '@element-plus/icons-vue'
import dayjs from 'dayjs'
import 'dhtmlx-gantt/codebase/dhtmlxgantt.css'
import { gantt } from 'dhtmlx-gantt'

const CACHE_KEY = 'zen-gantt-filters'

interface FilterCache {
  projectId?: number
  storyAssignees: string[]
  taskAssignees: string[]
  scaleMode: string
}

const loading = ref(false)
const projectList = ref<Project[]>([])
const userList = ref<User[]>([])
const selectedProjectId = ref<number | undefined>()
const selectedStoryAssignees = ref<string[]>([])
const selectedTaskAssignees = ref<string[]>([])
const scaleMode = ref('day')
const ganttRef = ref<HTMLElement>()

const hasCachedFilters = ref(false)

const ganttData = ref<GanttData>({
  project: { id: 0, name: '', begin: '', end: '' },
  timeRange: { start: '', end: '' },
  nodes: []
})

// ---------- localStorage 缓存 ----------

const loadCache = (): FilterCache | null => {
  try {
    const raw = localStorage.getItem(CACHE_KEY)
    if (raw) {
      return JSON.parse(raw) as FilterCache
    }
  } catch (e) {
    console.warn('读取筛选缓存失败', e)
  }
  return null
}

const saveCache = () => {
  const cache: FilterCache = {
    projectId: selectedProjectId.value,
    storyAssignees: selectedStoryAssignees.value,
    taskAssignees: selectedTaskAssignees.value,
    scaleMode: scaleMode.value
  }
  localStorage.setItem(CACHE_KEY, JSON.stringify(cache))
}

const clearCache = () => {
  localStorage.removeItem(CACHE_KEY)
  hasCachedFilters.value = false
  selectedProjectId.value = undefined
  selectedStoryAssignees.value = []
  selectedTaskAssignees.value = []
  scaleMode.value = 'day'
  setScale('day')
  gantt.clearAll()
  ganttData.value = { project: { id: 0, name: '', begin: '', end: '' }, timeRange: { start: '', end: '' }, nodes: [] }
}

// ---------- 事件处理 ----------

const onProjectChange = () => {
  saveCache()
  loadGanttData()
}

const onFilterChange = () => {
  saveCache()
  loadGanttData()
}

const onScaleChange = () => {
  saveCache()
  setScale(scaleMode.value)
}

// ---------- 类型/状态映射 ----------

const getTaskTypeClass = (taskType: string | undefined): string => {
  switch (taskType) {
    case 'develui': return 'gantt-type-frontend'
    case 'devel': return 'gantt-type-backend'
    case 'test': return 'gantt-type-test'
    default: return 'gantt-type-other'
  }
}

const getTaskTypeLabel = (taskType: string | undefined): string => {
  switch (taskType) {
    case 'develui': return '前端'
    case 'devel': return '后端'
    case 'test': return '测试'
    case 'design': return '设计'
    case 'study': return '研究'
    case 'discuss': return '讨论'
    case 'ui': return 'UI'
    case 'affair': return '事务'
    case 'misc': return '其他'
    case 'op': return '运维'
    default: return taskType || '-'
  }
}

const getStatusLabel = (status: string | undefined): string => {
  switch (status) {
    case 'wait': return '未开始'
    case 'doing': return '进行中'
    case 'done': return '已完成'
    case 'pause': return '已暂停'
    case 'cancel': return '已取消'
    case 'closed': return '已关闭'
    default: return status || '-'
  }
}

const formatHours = (val: number | undefined): string => {
  if (val === undefined || val === null || isNaN(Number(val))) return '-'
  const n = Number(val)
  return Number.isInteger(n) ? String(n) : n.toFixed(1)
}

// ---------- gantt 初始化 ----------

const initGantt = () => {
  if (!ganttRef.value) return

  gantt.config.date_format = '%Y-%m-%d'
  gantt.config.xml_date = '%Y-%m-%d'
  gantt.config.scale_height = 50
  gantt.config.row_height = 44
  gantt.config.bar_height = 22
  gantt.config.min_column_width = 40
  gantt.config.show_progress = true
  gantt.config.drag_progress = false
  gantt.config.drag_links = false
  gantt.config.drag_move = false
  gantt.config.drag_resize = false
  gantt.config.select_task = false
  gantt.config.details_on_dblclick = false
  gantt.config.fit_tasks = true
  gantt.config.scroll_on_click = false

  gantt.config.columns = [
    { name: 'text', label: '任务名称', tree: true, width: 280, resize: true, template: (task: any) => `<div class="gantt-cell-text-wrap">${task.text || ''}</div>` },
    { name: 'start_date', label: '开始日期', align: 'center', width: 90 },
    { name: 'duration', label: '天数', align: 'center', width: 50 },
    { name: 'progress', label: '进度', align: 'center', width: 55, template: (task: any) => `${Math.round((task.progress || 0) * 100)}%` },
    { name: 'taskTypeLabel', label: '类型', align: 'center', width: 55, template: (task: any) => getTaskTypeLabel(task.taskType) },
    { name: 'statusLabel', label: '状态', align: 'center', width: 55, template: (task: any) => getStatusLabel(task.status) },
    { name: 'estimate', label: '预计(h)', align: 'center', width: 60, template: (task: any) => formatHours(task.estimate) },
    { name: 'consumed', label: '消耗(h)', align: 'center', width: 60, template: (task: any) => formatHours(task.consumed) },
    { name: 'left', label: '剩余(h)', align: 'center', width: 60, template: (task: any) => formatHours(task.left) },
    { name: 'owner', label: '负责人', align: 'center', width: 80 }
  ]

  setScale(scaleMode.value)

  gantt.templates.task_class = (start: Date, end: Date, task: any) => {
    if (task.$level === 0) return 'gantt-story-bar'
    return getTaskTypeClass(task.taskType)
  }

  gantt.templates.task_text = (start: Date, end: Date, task: any) => {
    return `<span style="font-size:11px">${Math.round((task.progress || 0) * 100)}%</span>`
  }

  gantt.templates.grid_row_class = (start: Date, end: Date, task: any) => {
    return task.$level === 0 ? 'gantt-story-row' : ''
  }

  gantt.templates.scale_cell_class = (date: Date) => {
    const day = date.getDay()
    if (day === 0 || day === 6) return 'gantt-weekend'
    return ''
  }

  gantt.templates.timeline_cell_class = (task: any, date: Date) => {
    const day = date.getDay()
    if (day === 0 || day === 6) return 'gantt-weekend'
    return ''
  }

  gantt.init(ganttRef.value)
}

const setScale = (mode: string) => {
  if (mode === 'day') {
    gantt.config.scales = [
      { unit: 'month', step: 1, format: '%Y年%m月' },
      { unit: 'day', step: 1, format: '%d日' }
    ]
  } else if (mode === 'week') {
    gantt.config.scales = [
      { unit: 'month', step: 1, format: '%Y年%m月' },
      { unit: 'week', step: 1, format: '第%W周' }
    ]
  } else if (mode === 'month') {
    gantt.config.scales = [
      { unit: 'year', step: 1, format: '%Y年' },
      { unit: 'month', step: 1, format: '%m月' }
    ]
  }
  gantt.render()
}

// ---------- 数据加载 ----------

const loadUsers = async () => {
  try {
    userList.value = await getUserList()
  } catch (error) {
    console.error('加载用户列表失败', error)
  }
}

const loadProjects = async () => {
  try {
    const list = await getProjectList({ type: 'project' })
    projectList.value = list

    // 尝试恢复缓存
    const cache = loadCache()
    if (cache) {
      hasCachedFilters.value = true
      if (cache.projectId && list.some(p => p.id === cache.projectId)) {
        selectedProjectId.value = cache.projectId
      } else if (list.length > 0) {
        selectedProjectId.value = list[0].id
      }
      if (cache.storyAssignees) {
        selectedStoryAssignees.value = cache.storyAssignees
      }
      if (cache.taskAssignees) {
        selectedTaskAssignees.value = cache.taskAssignees
      }
      if (cache.scaleMode) {
        scaleMode.value = cache.scaleMode
      }
    } else if (list.length > 0) {
      selectedProjectId.value = list[0].id
    }

    loadGanttData()
  } catch (error) {
    console.error('加载项目列表失败', error)
  }
}

const loadGanttData = async () => {
  if (!selectedProjectId.value) {
    gantt.clearAll()
    ganttData.value = { project: { id: 0, name: '', begin: '', end: '' }, timeRange: { start: '', end: '' }, nodes: [] }
    return
  }
  loading.value = true
  try {
    const storyAssignees = selectedStoryAssignees.value.length > 0 ? selectedStoryAssignees.value : undefined
    const taskAssignees = selectedTaskAssignees.value.length > 0 ? selectedTaskAssignees.value : undefined
    const data = await getProjectGantt(selectedProjectId.value, storyAssignees, taskAssignees)
    ganttData.value = data

    const tasks: any[] = []
    const links: any[] = []

    data.nodes.forEach((story: GanttNode) => {
      const storyStart = story.start || dayjs().format('YYYY-MM-DD')
      const storyEnd = story.end || dayjs().format('YYYY-MM-DD')
      const storyDuration = dayjs(storyEnd).diff(dayjs(storyStart), 'day') + 1

      tasks.push({
        id: story.id,
        text: story.name,
        start_date: storyStart,
        duration: storyDuration,
        progress: (story.progress || 0) / 100,
        type: 'project',
        status: story.status,
        owner: story.assignedTo || '-',
        estimate: story.estimate,
        consumed: story.consumed,
        left: story.left,
        open: true
      })

      if (story.children) {
        story.children.forEach((task: GanttNode, idx: number) => {
          const taskStart = task.start || storyStart
          const taskEnd = task.end || taskStart
          const taskDuration = dayjs(taskEnd).diff(dayjs(taskStart), 'day') + 1

          tasks.push({
            id: task.id,
            text: task.name,
            start_date: taskStart,
            duration: taskDuration,
            progress: (task.progress || 0) / 100,
            parent: story.id,
            status: task.status,
            owner: task.assignedTo || '-',
            type: 'task',
            taskType: task.taskType,
            estimate: task.estimate,
            consumed: task.consumed,
            left: task.left
          })

          if (task.dependencies) {
            task.dependencies.forEach((depId: string, dIdx: number) => {
              links.push({
                id: `${task.id}_dep_${dIdx}`,
                source: depId,
                target: task.id,
                type: '0'
              })
            })
          }
        })
      }
    })

    gantt.clearAll()
    gantt.parse({ data: tasks, links })
  } catch (error) {
    console.error('加载甘特图数据失败', error)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  initGantt()
  loadUsers()
  loadProjects()
})
</script>

<style scoped lang="scss">
.gantt-view {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 40px);
  padding: 16px;
  background: #f5f7fa;

  .gantt-toolbar {
    display: flex;
    align-items: center;
    justify-content: space-between;
    padding: 12px 16px;
    background: #fff;
    border-radius: 8px;
    margin-bottom: 12px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);

    .toolbar-left {
      display: flex;
      align-items: center;
      flex-shrink: 0;

      .title {
        font-size: 16px;
        font-weight: 600;
        color: #303133;
      }
    }

    .toolbar-center {
      display: flex;
      align-items: center;
      flex: 1;
      justify-content: center;
      gap: 8px;
    }

    .toolbar-right {
      display: flex;
      gap: 8px;
      align-items: center;
      flex-shrink: 0;
    }
  }

  .gantt-wrapper {
    flex: 1;
    background: #fff;
    border-radius: 8px;
    box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
    overflow: hidden;
    position: relative;

    .gantt-chart {
      width: 100%;
      height: 100%;
    }
  }
}
</style>

<style lang="scss">
/* 需求汇总行 */
.gantt-story-bar .gantt_task_line {
  background-color: #409EFF;
  border-color: #3a8ee6;
}
.gantt-story-bar .gantt_task_progress {
  background-color: #337ecc;
}
.gantt-story-bar .gantt_task_content {
  color: #fff;
  font-weight: 600;
}

/* 前端任务 - 蓝色系 */
.gantt_task_line.gantt-type-frontend {
  background-color: #409EFF;
  border-color: #3a8ee6;
}
.gantt_task_line.gantt-type-frontend .gantt_task_progress {
  background-color: #337ecc;
}

/* 后端任务 - 绿色系 */
.gantt_task_line.gantt-type-backend {
  background-color: #67C23A;
  border-color: #5daf34;
}
.gantt_task_line.gantt-type-backend .gantt_task_progress {
  background-color: #529b2e;
}

/* 测试任务 - 橙色系 */
.gantt_task_line.gantt-type-test {
  background-color: #E6A23C;
  border-color: #cf9236;
}
.gantt_task_line.gantt-type-test .gantt_task_progress {
  background-color: #b8822f;
}

/* 其他任务 - 灰色系 */
.gantt_task_line.gantt-type-other {
  background-color: #909399;
  border-color: #82848a;
}
.gantt_task_line.gantt-type-other .gantt_task_progress {
  background-color: #737478;
}

.gantt-story-row {
  background-color: #f5f7fa !important;
}

.gantt-story-row .gantt_cell {
  font-weight: 600;
  color: #303133;
}

.gantt_container {
  font-family: 'Helvetica Neue', Helvetica, 'PingFang SC', 'Hiragino Sans GB', 'Microsoft YaHei', Arial, sans-serif;
}

.gantt_grid_scale,
.gantt_task_scale {
  background-color: #fafafa;
  border-bottom: 1px solid #e4e7ed;
}

.gantt_grid_scale .gantt_grid_head_cell,
.gantt_task_scale .gantt_scale_cell {
  color: #606266;
  font-weight: 500;
  font-size: 12px;
}

.gantt_task_line {
  border-radius: 4px;
}

.gantt_task_link .gantt_link_line {
  border-color: #909399;
}

.gantt_grid_data .gantt_cell {
  color: #606266;
  font-size: 13px;
}

.gantt_grid_data .gantt_row:hover {
  background-color: #ecf5ff;
}

/* 让 grid cell 支持换行（tree 列默认有 white-space: nowrap） */
.gantt_grid_data .gantt_cell {
  white-space: normal !important;
}

.gantt_tree_content {
  white-space: normal !important;
}

/* 任务名称列：最多两行，超出省略号 */
.gantt-cell-text-wrap {
  overflow: hidden;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  font-size: 12px;
  line-height: 1.35;
  word-break: break-all;
}

/* 周末时间轴单元格背景色 */
.gantt_task_cell.gantt-weekend {
  background-color: #faf2f0;
}

.gantt_task_row .gantt_task_cell.gantt-weekend {
  background-color: #faf2f0;
}
</style>
