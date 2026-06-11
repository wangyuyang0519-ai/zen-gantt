<template>
  <el-container class="layout-container">
    <el-aside width="220px" class="sidebar">
      <div class="logo">
        <el-icon size="28" color="#409EFF"><Calendar /></el-icon>
        <span class="logo-text">禅道可视化</span>
      </div>
      <el-menu
        :default-active="activeMenu"
        router
        class="sidebar-menu"
        background-color="#304156"
        text-color="#bfcbd9"
        active-text-color="#409EFF"
      >
        <el-menu-item index="/dashboard">
          <el-icon><Odometer /></el-icon>
          <span>数据看板</span>
        </el-menu-item>
        <el-menu-item index="/products">
          <el-icon><Goods /></el-icon>
          <span>产品列表</span>
        </el-menu-item>
        <el-menu-item index="/projects">
          <el-icon><FolderOpened /></el-icon>
          <span>项目列表</span>
        </el-menu-item>
        <el-sub-menu index="/stories">
          <template #title>
            <el-icon><Document /></el-icon>
            <span>需求管理</span>
          </template>
          <el-menu-item index="/stories">需求列表</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="/tasks">
          <template #title>
            <el-icon><List /></el-icon>
            <span>任务管理</span>
          </template>
          <el-menu-item index="/tasks">任务列表</el-menu-item>
          <el-menu-item index="/tasks/board">任务看板</el-menu-item>
        </el-sub-menu>
        <el-menu-item index="/gantt">
          <el-icon><Timer /></el-icon>
          <span>甘特图</span>
        </el-menu-item>
        <el-menu-item index="/resources">
          <el-icon><User /></el-icon>
          <span>资源排期</span>
        </el-menu-item>
        <el-sub-menu index="/releases">
          <template #title>
            <el-icon><DocumentChecked /></el-icon>
            <span>发布文档</span>
          </template>
          <el-menu-item index="/releases">发布文档列表</el-menu-item>
          <el-menu-item index="/release-templates">模板管理</el-menu-item>
        </el-sub-menu>
        <el-sub-menu index="/reports">
          <template #title>
            <el-icon><TrendCharts /></el-icon>
            <span>统计报表</span>
          </template>
          <el-menu-item index="/reports/burn-down">燃尽图</el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-title">{{ pageTitle }}</div>
        <div class="header-right">
          <el-tag type="info" size="small">v1.0.0</el-tag>
        </div>
      </el-header>
      <el-main class="main-content">
        <slot />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { computed } from 'vue'
import { useRoute } from 'vue-router'

const route = useRoute()

const activeMenu = computed(() => route.path)
const pageTitle = computed(() => (route.meta.title as string) || '禅道可视化')
</script>

<style scoped lang="scss">
.layout-container {
  height: 100vh;
}

.sidebar {
  background-color: #304156;
  color: #fff;
}

.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 10px;
  border-bottom: 1px solid #1f2d3d;

  .logo-text {
    font-size: 18px;
    font-weight: 600;
    color: #fff;
  }
}

.sidebar-menu {
  border-right: none;
}

.header {
  background-color: #fff;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  z-index: 10;

  .header-title {
    font-size: 18px;
    font-weight: 500;
    color: #303133;
  }
}

.main-content {
  background-color: #f0f2f5;
  padding: 20px;
  overflow-y: auto;
}
</style>
