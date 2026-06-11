<template>
  <div class="section-header">
    <div class="title-row">
      <h3>
        <span class="section-no">{{ section.sectionNo }}</span>
        {{ section.sectionTitle }}
        <el-tag v-if="section.isCustom" size="small" type="warning">自定义</el-tag>
      </h3>
      <div class="actions">
        <el-button v-if="section.isCustom" type="danger" size="small" @click="$emit('delete')">删除章节</el-button>
      </div>
    </div>
    <div class="meta-row">
      <el-form-item label="负责人" class="owner-item">
        <el-input v-model="owner" placeholder="@负责人" size="small" style="width: 160px" @change="handleSave" />
      </el-form-item>
      <el-form-item label="章节标题" class="title-item">
        <el-input v-model="title" size="small" style="width: 240px" @change="handleSave" />
      </el-form-item>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, watch } from 'vue'
import type { ReleaseSection } from '@/api/release'

const props = defineProps<{
  section: ReleaseSection
}>()

const emit = defineEmits<{
  save: [{ sectionTitle: string; owner: string }]
  delete: []
}>()

const title = ref('')
const owner = ref('')

watch(() => props.section, (s) => {
  title.value = s.sectionTitle
  owner.value = s.owner || ''
}, { immediate: true })

function handleSave() {
  emit('save', { sectionTitle: title.value, owner: owner.value })
}
</script>

<style scoped lang="scss">
.section-header {
  margin-bottom: 16px;
  padding-bottom: 12px;
  border-bottom: 1px solid #e4e7ed;

  .title-row {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 8px;

    h3 {
      margin: 0;
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 16px;

      .section-no {
        color: #909399;
        font-weight: normal;
      }
    }
  }

  .meta-row {
    display: flex;
    gap: 16px;

    .owner-item, .title-item {
      margin-bottom: 0;
    }
  }
}
</style>
