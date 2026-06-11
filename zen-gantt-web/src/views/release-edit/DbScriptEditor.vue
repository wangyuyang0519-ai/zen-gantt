<template>
  <div class="db-script-editor">
    <div class="toolbar">
      <el-button type="primary" size="small" @click="showAdd = true">+ 添加{{ scriptType }}脚本</el-button>
      <el-tag v-if="scriptType === 'DDL'" type="info">按数据库分组管理</el-tag>
    </div>

    <div v-for="db in dbList" :key="db" class="db-group">
      <div class="db-header">
        <el-tag type="primary" size="large">{{ db }}</el-tag>
        <span class="db-env">{{ getDbEnv(db) }}</span>
      </div>
      <div v-for="script in groupedScripts[db]" :key="script.id" class="script-card">
        <div class="script-header">
          <el-tag :type="script.validateStatus === 'valid' ? 'success' : script.validateStatus === 'invalid' ? 'danger' : 'info'" size="small">
            {{ script.validateStatus === 'valid' ? '✓ 已校验' : script.validateStatus === 'invalid' ? '✗ 校验失败' : '未校验' }}
          </el-tag>
          <div class="script-actions">
            <el-button type="primary" size="small" @click="validateScript(script)">🔍 校验</el-button>
            <el-button type="danger" size="small" @click="deleteScript(script)">删除</el-button>
          </div>
        </div>
        <el-input
          v-model="script.scriptContent"
          type="textarea"
          :rows="8"
          class="code-editor"
          @change="onScriptChange(script)"
        />
        <div v-if="script.validateMessage" class="validate-msg" :class="{ error: script.validateStatus === 'invalid' }">
          {{ script.validateMessage }}
        </div>
      </div>
    </div>

    <el-empty v-if="dbList.length === 0" description="暂无脚本，请点击上方按钮添加" />

    <el-dialog v-model="showAdd" :title="`添加${scriptType}脚本`" width="600px">
      <el-form :model="form" label-width="100px">
        <el-form-item label="数据库" required>
          <el-select v-model="form.dbName" placeholder="选择数据库" style="width: 100%">
            <el-option label="mysql.db.config" value="config" />
            <el-option label="mysql.db.ims" value="ims" />
            <el-option label="mysql.db.mes" value="mes" />
            <el-option label="mysql.db.wms" value="wms" />
            <el-option label="mysql.db.sus" value="sus" />
            <el-option label="mysql.db.cnc2" value="cnc2" />
          </el-select>
        </el-form-item>
        <el-form-item label="环境变量">
          <el-input v-model="form.dbEnv" :placeholder="`如：\${mysql.db.\${form.dbName}}`" />
        </el-form-item>
        <el-form-item label="SQL脚本" required>
          <el-input v-model="form.scriptContent" type="textarea" :rows="12" placeholder="请输入SQL脚本，多条语句用分号分隔..." />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="showAdd = false">取消</el-button>
        <el-button type="primary" @click="addScript">添加</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { dbScriptApi } from '@/api/release'
import type { ReleaseDbScript } from '@/api/release'

const props = defineProps<{
  docId: number
  scripts: ReleaseDbScript[]
  scriptType: string
}>()

const emit = defineEmits<{
  refresh: []
}>()

const showAdd = ref(false)
const form = reactive({
  dbName: '',
  dbEnv: '',
  scriptContent: ''
})

const filteredScripts = computed(() => {
  return props.scripts.filter(s => s.scriptType === props.scriptType)
})

const groupedScripts = computed(() => {
  const groups: Record<string, ReleaseDbScript[]> = {}
  for (const s of filteredScripts.value) {
    if (!groups[s.dbName]) groups[s.dbName] = []
    groups[s.dbName].push(s)
  }
  return groups
})

const dbList = computed(() => Object.keys(groupedScripts.value).sort())

function getDbEnv(dbName: string): string {
  const script = filteredScripts.value.find(s => s.dbName === dbName)
  return script?.dbEnv || `\${mysql.db.${dbName}}`
}

async function addScript() {
  if (!form.dbName || !form.scriptContent) {
    ElMessage.warning('请填写数据库和SQL脚本')
    return
  }
  try {
    await dbScriptApi.add(props.docId, {
      scriptType: props.scriptType,
      dbName: form.dbName,
      dbEnv: form.dbEnv || `\${mysql.db.${form.dbName}}`,
      scriptContent: form.scriptContent,
      sortOrder: 0
    })
    ElMessage.success('添加成功')
    showAdd.value = false
    form.dbName = ''
    form.dbEnv = ''
    form.scriptContent = ''
    emit('refresh')
  } catch (e) {
    console.error(e)
  }
}

async function onScriptChange(script: ReleaseDbScript) {
  try {
    await dbScriptApi.update(props.docId, script.id, {
      scriptContent: script.scriptContent
    })
  } catch (e) {
    console.error(e)
  }
}

async function validateScript(script: ReleaseDbScript) {
  try {
    const res: any = await dbScriptApi.validate(props.docId, script.id)
    ElMessage({
      message: res.message,
      type: res.valid ? 'success' : 'error'
    })
    emit('refresh')
  } catch (e) {
    console.error(e)
  }
}

async function deleteScript(script: ReleaseDbScript) {
  try {
    await ElMessageBox.confirm('确认删除该脚本？', '提示', { type: 'warning' })
    await dbScriptApi.delete(props.docId, script.id)
    ElMessage.success('删除成功')
    emit('refresh')
  } catch (e) {
    // cancel
  }
}
</script>

<style scoped lang="scss">
.db-script-editor {
  .toolbar {
    margin-bottom: 12px;
    display: flex;
    gap: 12px;
    align-items: center;
  }

  .db-group {
    margin-bottom: 20px;
    border: 1px solid #e4e7ed;
    border-radius: 8px;
    padding: 12px;

    .db-header {
      display: flex;
      align-items: center;
      gap: 12px;
      margin-bottom: 12px;
      padding-bottom: 8px;
      border-bottom: 1px solid #e4e7ed;

      .db-env {
        color: #909399;
        font-size: 13px;
      }
    }

    .script-card {
      margin-bottom: 12px;
      padding: 12px;
      background: #f5f7fa;
      border-radius: 6px;

      .script-header {
        display: flex;
        justify-content: space-between;
        align-items: center;
        margin-bottom: 8px;

        .script-actions {
          display: flex;
          gap: 8px;
        }
      }

      .code-editor {
        font-family: 'Courier New', monospace;
        font-size: 13px;
      }

      .validate-msg {
        margin-top: 8px;
        padding: 6px 10px;
        border-radius: 4px;
        font-size: 13px;
        background: #f0f9ff;
        color: #409eff;

        &.error {
          background: #fef0f0;
          color: #f56c6c;
        }
      }
    }
  }
}
</style>
