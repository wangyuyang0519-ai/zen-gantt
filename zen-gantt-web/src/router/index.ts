import { createRouter, createWebHistory } from 'vue-router'
import type { RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  {
    path: '/',
    redirect: '/dashboard'
  },
  {
    path: '/dashboard',
    name: 'Dashboard',
    component: () => import('@/views/Dashboard.vue'),
    meta: { title: '数据看板' }
  },
  {
    path: '/products',
    name: 'ProductList',
    component: () => import('@/views/ProductList.vue'),
    meta: { title: '产品列表' }
  },
  {
    path: '/projects',
    name: 'ProjectList',
    component: () => import('@/views/ProjectList.vue'),
    meta: { title: '项目列表' }
  },
  {
    path: '/stories',
    name: 'StoryList',
    component: () => import('@/views/StoryList.vue'),
    meta: { title: '需求列表' }
  },
  {
    path: '/tasks',
    name: 'TaskList',
    component: () => import('@/views/TaskList.vue'),
    meta: { title: '任务列表' }
  },
  {
    path: '/tasks/board',
    name: 'TaskBoard',
    component: () => import('@/views/TaskBoard.vue'),
    meta: { title: '任务看板' }
  },
  {
    path: '/gantt',
    name: 'GanttView',
    component: () => import('@/views/GanttView.vue'),
    meta: { title: '甘特图' }
  },
  {
    path: '/resources',
    name: 'ResourceOverview',
    component: () => import('@/views/ResourceOverview.vue'),
    meta: { title: '资源概览' }
  },
  {
    path: '/releases',
    name: 'ReleaseList',
    component: () => import('@/views/ReleaseList.vue'),
    meta: { title: '发布文档' }
  },
  {
    path: '/releases/create',
    name: 'ReleaseCreate',
    component: () => import('@/views/ReleaseCreate.vue'),
    meta: { title: '创建发布文档' }
  },
  {
    path: '/releases/:id',
    name: 'ReleaseEdit',
    component: () => import('@/views/ReleaseEdit.vue'),
    meta: { title: '编辑发布文档' }
  },
  {
    path: '/release-templates',
    name: 'ReleaseTemplate',
    component: () => import('@/views/ReleaseTemplate.vue'),
    meta: { title: '发布文档模板' }
  },
  {
    path: '/reports/burn-down',
    name: 'ReportBurnDown',
    component: () => import('@/views/ReportBurnDown.vue'),
    meta: { title: '燃尽图' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to) => {
  document.title = to.meta.title ? `${to.meta.title} - 禅道可视化` : '禅道需求可视化管理系统'
})

export default router
