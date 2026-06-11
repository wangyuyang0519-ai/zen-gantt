<template>
  <Layout>
    <div class="release-edit" v-loading="loading">
      <!-- 顶部工具栏 -->
      <div class="edit-header">
        <div class="title-area">
          <h2>{{ doc?.title }}</h2>
          <el-tag :type="statusType(doc?.publishStatus)">{{ statusLabel(doc?.publishStatus) }}</el-tag>
          <span class="version">{{ doc?.version }}</span>
        </div>
        <div class="actions">
          <el-button @click="router.back()">返回列表</el-button>
        </div>
      </div>

      <div class="edit-body">
        <!-- 左侧大纲 -->
        <div class="outline-panel">
          <div class="outline-header">
            <span>📋 文档大纲</span>
            <el-button type="primary" size="small" @click="showAddSection = true">+ 自定义</el-button>
          </div>
          <div class="outline-tree">
            <div
              v-for="section in flatSections"
              :key="section.sectionNo"
              class="outline-item"
              :class="{ active: currentSection?.sectionNo === section.sectionNo, custom: section.isCustom }"
              :style="{ paddingLeft: (section.level * 18 + 8) + 'px' }"
              @click="selectSection(section)"
            >
              <span class="section-no">{{ section.sectionNo }}</span>
              <span class="section-title" :title="section.sectionTitle">{{ section.sectionTitle }}</span>
              <el-tag v-if="section.isCustom" size="small" type="warning" class="tag">自定义</el-tag>
              <el-tag v-if="section.owner" size="small" type="info" class="tag">@{{ section.owner }}</el-tag>
            </div>
          </div>
        </div>

        <!-- 右侧编辑区 -->
        <div class="content-panel" v-if="currentSection">
          <!-- ========== 1.2 发布工厂列表 ========== -->
          <template v-if="editorType === 'factory-list'">
            <SectionHeader :section="currentSection" @save="saveSectionMeta" @delete="deleteCustomSection" />
            <FactoryEditor :doc-id="docId" :factories="doc?.factories || []" @refresh="loadData" />
          </template>

          <!-- ========== 2.1 / 2.2 代码合并 ========== -->
          <template v-else-if="editorType === 'merge-list'">
            <SectionHeader :section="currentSection" @save="saveSectionMeta" @delete="deleteCustomSection" />
            <MergeEditor :doc-id="docId" :merges="doc?.merges || []" :merge-type="currentSection.sectionNo === '2.1' ? 'backend' : 'frontend'" @refresh="loadData" />
          </template>

          <!-- ========== 3.1.1 / 3.1.2 数据库脚本 ========== -->
          <template v-else-if="editorType === 'db-script'">
            <SectionHeader :section="currentSection" @save="saveSectionMeta" @delete="deleteCustomSection" />
            <DbScriptEditor :doc-id="docId" :scripts="doc?.dbScripts || []" :script-type="currentSection.sectionNo === '3.1.1' ? 'DDL' : 'DML'" @refresh="loadData" />
          </template>

          <!-- ========== 3.2.x 中间件配置 ========== -->
          <template v-else-if="editorType === 'middleware-config'">
            <SectionHeader :section="currentSection" @save="saveSectionMeta" @delete="deleteCustomSection" />
            <MiddlewareEditor :doc-id="docId" :configs="doc?.middlewareConfigs || []" :config-type="getMiddlewareType(currentSection.sectionNo)" @refresh="loadData" />
          </template>

          <!-- ========== Checklist ========== -->
          <template v-else-if="editorType === 'checklist'">
            <SectionHeader :section="currentSection" @save="saveSectionMeta" @delete="deleteCustomSection" />
            <ChecklistEditor :section="currentSection" @save="saveSectionContent" />
          </template>

          <!-- ========== 代码编辑器 ========== -->
          <template v-else-if="editorType === 'code'">
            <SectionHeader :section="currentSection" @save="saveSectionMeta" @delete="deleteCustomSection" />
            <CodeEditor :section="currentSection" @save="saveSectionContent" />
          </template>

          <!-- ========== 脚本编辑器（自定义章节） ========== -->
          <template v-else-if="editorType === 'script'">
            <SectionHeader :section="currentSection" @save="saveSectionMeta" @delete="deleteCustomSection" />
            <ScriptEditor :section="currentSection" @save="saveSectionContent" />
          </template>

          <!-- ========== 表格编辑器 ========== -->
          <template v-else-if="editorType === 'table'">
            <SectionHeader :section="currentSection" @save="saveSectionMeta" @delete="deleteCustomSection" />
            <TableEditor :section="currentSection" @save="saveSectionContent" />
          </template>

          <!-- ========== 默认：富文本 ========== -->
          <template v-else>
            <SectionHeader :section="currentSection" @save="saveSectionMeta" @delete="deleteCustomSection" />
            <RichTextEditor :section="currentSection" @save="saveSectionContent" />
          </template>
        </div>

        <div class="content-panel empty" v-else>
          <el-empty description="请从左侧大纲选择一个章节进行编辑" />
        </div>
      </div>

      <!-- 添加自定义章节弹窗 -->
      <el-dialog v-model="showAddSection" title="添加自定义章节" width="500px">
        <el-form :model="newSection" label-width="100px">
          <el-form-item label="章节名称" required>
            <el-input v-model="newSection.sectionTitle" placeholder="如：线外报工重新分配" />
          </el-form-item>
          <el-form-item label="父章节">
            <el-select v-model="newSection.parentSectionNo" placeholder="选择父章节（可选）" clearable style="width: 100%">
              <el-option
                v-for="s in flatSections.filter(x => !x.isCustom)"
                :key="s.sectionNo"
                :label="`${s.sectionNo} ${s.sectionTitle}`"
                :value="s.sectionNo"
              />
            </el-select>
          </el-form-item>
          <el-form-item label="负责人">
            <el-input v-model="newSection.owner" placeholder="@负责人" />
          </el-form-item>
          <el-form-item label="内容类型">
            <el-select v-model="newSection.contentType" style="width: 100%">
              <el-option label="脚本（Shell/SQL/Curl）" value="script" />
              <el-option label="富文本" value="richtext" />
              <el-option label="表格" value="table" />
              <el-option label="Checklist" value="checklist" />
              <el-option label="代码块" value="code" />
            </el-select>
          </el-form-item>
        </el-form>
        <template #footer>
          <el-button @click="showAddSection = false">取消</el-button>
          <el-button type="primary" @click="handleAddSection">确认添加</el-button>
        </template>
      </el-dialog>
    </div>
  </Layout>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import Layout from '@/components/common/Layout.vue'
import { releaseApi, sectionApi } from '@/api/release'
import type { ReleaseDocDetail, ReleaseSection } from '@/api/release'

// 子编辑器组件
import SectionHeader from './release-edit/SectionHeader.vue'
import RichTextEditor from './release-edit/RichTextEditor.vue'
import FactoryEditor from './release-edit/FactoryEditor.vue'
import MergeEditor from './release-edit/MergeEditor.vue'
import DbScriptEditor from './release-edit/DbScriptEditor.vue'
import MiddlewareEditor from './release-edit/MiddlewareEditor.vue'
import ChecklistEditor from './release-edit/ChecklistEditor.vue'
import CodeEditor from './release-edit/CodeEditor.vue'
import ScriptEditor from './release-edit/ScriptEditor.vue'
import TableEditor from './release-edit/TableEditor.vue'

const route = useRoute()
const router = useRouter()
const docId = computed(() => Number(route.params.id))

const loading = ref(false)
const doc = ref<ReleaseDocDetail | null>(null)
const sections = ref<ReleaseSection[]>([])
const currentSection = ref<ReleaseSection | null>(null)
const showAddSection = ref(false)

const newSection = ref({
  sectionTitle: '',
  parentSectionNo: '',
  owner: '',
  contentType: 'script'
})

// 构建带层级的扁平列表
const flatSections = computed(() => {
  const result: (ReleaseSection & { level: number })[] = []
  const map: Record<string, ReleaseSection & { level: number }> = {}

  // 先创建所有节点
  for (const s of sections.value) {
    const level = s.sectionNo.split('.').length - 1
    const node = { ...s, level }
    map[s.sectionNo] = node
  }

  // 按层级排序输出
  const sorted = Object.values(map).sort((a, b) => {
    const aParts = a.sectionNo.split('.').map(Number)
    const bParts = b.sectionNo.split('.').map(Number)
    for (let i = 0; i < Math.max(aParts.length, bParts.length); i++) {
      const av = aParts[i] || 0
      const bv = bParts[i] || 0
      if (av !== bv) return av - bv
    }
    return 0
  })

  return sorted
})

// 根据章节编号判断编辑器类型
const editorType = computed(() => {
  if (!currentSection.value) return 'richtext'
  const no = currentSection.value.sectionNo

  // 特定章节映射
  if (no === '1.2') return 'factory-list'
  if (no === '2.1' || no === '2.2') return 'merge-list'
  if (no === '3.1.1' || no === '3.1.2') return 'db-script'
  if (no.startsWith('3.2')) return 'middleware-config'
  if (no === '3.3' || no === '3.4.1' || no === '3.5') return 'checklist'
  if (no === '3.1.3') return 'code'

  // 自定义章节按 contentType
  if (currentSection.value.isCustom) {
    return currentSection.value.contentType || 'richtext'
  }

  return 'richtext'
})

function getMiddlewareType(sectionNo: string): string {
  if (sectionNo === '3.2.1') return 'nacos'
  if (sectionNo.startsWith('3.2.2')) return 'rabbitmq'
  return 'other'
}

const statusMap: Record<string, { label: string; type: any }> = {
  draft: { label: '草稿', type: 'info' },
  ready: { label: '待发布', type: 'warning' },
  publishing: { label: '发布中', type: 'primary' },
  published: { label: '已发布', type: 'success' },
  rolled_back: { label: '已回滚', type: 'danger' },
  aborted: { label: '已中止', type: 'danger' }
}

function statusLabel(status?: string) {
  return statusMap[status || '']?.label || status || '-'
}

function statusType(status?: string) {
  return statusMap[status || '']?.type || 'info'
}

async function loadData() {
  loading.value = true
  try {
    const res: any = await releaseApi.detail(docId.value)
    doc.value = res
    sections.value = res.sections || []
    if (sections.value.length > 0 && !currentSection.value) {
      selectSection(sections.value[0])
    }
  } catch (e) {
    console.error(e)
  } finally {
    loading.value = false
  }
}

function selectSection(section: ReleaseSection) {
  currentSection.value = section
}

// 保存章节元数据（标题、负责人）
async function saveSectionMeta(meta: { sectionTitle: string; owner: string }) {
  if (!currentSection.value) return
  try {
    await sectionApi.update(docId.value, currentSection.value.sectionNo, {
      sectionTitle: meta.sectionTitle,
      owner: meta.owner
    })
    ElMessage.success('章节信息已保存')
    // 更新本地数据
    currentSection.value.sectionTitle = meta.sectionTitle
    currentSection.value.owner = meta.owner
  } catch (e) {
    console.error(e)
  }
}

// 保存章节内容
async function saveSectionContent(contentJson: string) {
  if (!currentSection.value) return
  try {
    await sectionApi.update(docId.value, currentSection.value.sectionNo, {
      contentJson
    })
    ElMessage.success('内容已保存')
    currentSection.value.contentJson = contentJson
  } catch (e) {
    console.error(e)
  }
}

// 添加自定义章节
async function handleAddSection() {
  if (!newSection.value.sectionTitle) {
    ElMessage.warning('请输入章节名称')
    return
  }
  try {
    await sectionApi.add(docId.value, {
      sectionTitle: newSection.value.sectionTitle,
      parentSectionNo: newSection.value.parentSectionNo || null,
      owner: newSection.value.owner,
      contentType: newSection.value.contentType,
      contentJson: '{}',
      scriptContent: '',
      scriptType: newSection.value.contentType === 'script' ? 'shell' : null,
      remark: ''
    })
    ElMessage.success('自定义章节添加成功')
    showAddSection.value = false
    newSection.value = { sectionTitle: '', parentSectionNo: '', owner: '', contentType: 'script' }
    loadData()
  } catch (e) {
    console.error(e)
  }
}

// 删除自定义章节
async function deleteCustomSection() {
  if (!currentSection.value || !currentSection.value.isCustom) return
  try {
    await ElMessageBox.confirm(`确认删除自定义章节「${currentSection.value.sectionTitle}」？`, '提示', { type: 'warning' })
    await sectionApi.delete(docId.value, currentSection.value.sectionNo)
    ElMessage.success('删除成功')
    currentSection.value = null
    loadData()
  } catch (e) {
    // cancel
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped lang="scss">
.release-edit {
  display: flex;
  flex-direction: column;
  height: calc(100vh - 60px);

  .edit-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    padding: 10px 20px;
    background: #fff;
    border-bottom: 1px solid #e4e7ed;
    flex-shrink: 0;

    .title-area {
      display: flex;
      align-items: center;
      gap: 12px;

      h2 {
        margin: 0;
        font-size: 18px;
      }
      .version {
        color: #909399;
        font-size: 14px;
      }
    }
  }

  .edit-body {
    display: flex;
    flex: 1;
    overflow: hidden;

    .outline-panel {
      width: 260px;
      border-right: 1px solid #e4e7ed;
      background: #f5f7fa;
      display: flex;
      flex-direction: column;
      flex-shrink: 0;

      .outline-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        padding: 10px 12px;
        border-bottom: 1px solid #e4e7ed;
        font-weight: bold;
        font-size: 14px;
        flex-shrink: 0;
      }

      .outline-tree {
        flex: 1;
        overflow-y: auto;
        padding: 4px 0;

        .outline-item {
          padding: 6px 8px;
          cursor: pointer;
          display: flex;
          align-items: center;
          gap: 4px;
          font-size: 13px;
          border-radius: 4px;
          margin: 1px 4px;
          min-height: 32px;

          &:hover {
            background: #e4e7ed;
          }

          &.active {
            background: #409eff;
            color: #fff;

            .section-no {
              color: #fff;
            }
          }

          &.custom {
            .section-title {
              color: #e6a23c;
            }
            &.active .section-title {
              color: #fff;
            }
          }

          .section-no {
            color: #909399;
            font-weight: bold;
            min-width: 36px;
            flex-shrink: 0;
          }

          .section-title {
            flex: 1;
            overflow: hidden;
            text-overflow: ellipsis;
            white-space: nowrap;
          }

          .tag {
            flex-shrink: 0;
          }
        }
      }
    }

    .content-panel {
      flex: 1;
      padding: 16px 20px;
      overflow-y: auto;
      background: #fff;

      &.empty {
        display: flex;
        align-items: center;
        justify-content: center;
      }
    }
  }
}
</style>
