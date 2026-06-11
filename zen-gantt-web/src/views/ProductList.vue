<template>
  <Layout>
    <div class="product-list">
      <el-card>
        <template #header>
          <div class="card-header">
            <span>产品列表</span>
            <el-button type="primary" :icon="Refresh" @click="loadData">刷新</el-button>
          </div>
        </template>

        <el-table :data="productList" v-loading="loading" stripe>
          <el-table-column prop="id" label="ID" width="80" />
          <el-table-column prop="name" label="产品名称" min-width="200">
            <template #default="{ row }">
              <el-link type="primary">{{ row.name }}</el-link>
            </template>
          </el-table-column>
          <el-table-column prop="code" label="代号" width="120" />
          <el-table-column prop="status" label="状态" width="100">
            <template #default="{ row }">
              <el-tag v-if="row.status === 'normal'" type="success">正常</el-tag>
              <el-tag v-else type="info">{{ row.status }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="po" label="产品经理" width="120" />
          <el-table-column prop="createdDate" label="创建时间" width="170">
            <template #default="{ row }">
              {{ formatDate(row.createdDate) }}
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
import { getProductList } from '@/api/product'
import type { Product } from '@/types/project'
import { Refresh } from '@element-plus/icons-vue'
import dayjs from 'dayjs'

const loading = ref(false)
const productList = ref<Product[]>([])

const loadData = async () => {
  loading.value = true
  try {
    productList.value = await getProductList()
  } catch (error) {
    console.error('加载产品列表失败', error)
  } finally {
    loading.value = false
  }
}

const formatDate = (date: string) => {
  return date ? dayjs(date).format('YYYY-MM-DD HH:mm') : '-'
}

onMounted(loadData)
</script>

<style scoped lang="scss">
.product-list {
  .card-header {
    display: flex;
    align-items: center;
    justify-content: space-between;
  }
}
</style>
