<template>
  <el-row :gutter="12">
    <el-col :span="14">
      <el-card>
        <div style="font-weight: 600; margin-bottom: 10px">AI政策咨询</div>
        <el-input v-model="question" type="textarea" :rows="4" placeholder="请输入政策咨询问题，例如：特殊岗位待遇核算标准是什么？" />
        <div style="margin-top: 10px; display: flex; gap: 8px">
          <el-button type="primary" :loading="loading" @click="onAsk">提交咨询</el-button>
          <el-button @click="question = ''">清空</el-button>
        </div>
      </el-card>

      <el-card style="margin-top: 12px">
        <div style="font-weight: 600; margin-bottom: 10px">回答</div>
        <el-alert v-if="!answer" title="等待提问" type="info" show-icon :closable="false" />
        <div v-else style="white-space: pre-wrap; line-height: 1.6">
          {{ answer }}
          <div style="margin-top: 10px; color: #666; font-size: 12px">
            <div>命中文档：{{ hitDocCode || '-' }}</div>
            <div>置信度：{{ confidence ?? '-' }}</div>
          </div>
        </div>
      </el-card>
    </el-col>

    <el-col :span="10">
      <el-card>
        <div style="display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px">
          <div style="font-weight: 600">咨询记录</div>
          <el-button link type="primary" @click="loadLogs">刷新</el-button>
        </div>
        <el-table :data="logs" border height="520">
          <el-table-column prop="id" label="ID" width="120" />
          <el-table-column prop="createTime" label="时间" width="170" />
          <el-table-column prop="question" label="问题" />
          <el-table-column label="操作" width="170" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="openLogDetail(row)">详情</el-button>
              <el-button type="warning" link @click="openLogEdit(row)">编辑</el-button>
              <el-button type="danger" link @click="onDeleteLog(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>
        <div style="display: flex; justify-content: flex-end; margin-top: 12px">
          <el-pagination
            v-model:current-page="logQuery.pageNum"
            v-model:page-size="logQuery.pageSize"
            :total="logTotal"
            layout="total, prev, pager, next"
            @current-change="loadLogs"
          />
        </div>
      </el-card>
    </el-col>
  </el-row>

  <el-dialog v-model="logDialog.visible" :title="logDialog.title" width="820px">
    <el-form :model="logForm" label-width="90px">
      <el-form-item label="问题">
        <el-input v-model="logForm.question" type="textarea" :rows="2" :readonly="true" />
      </el-form-item>
      <el-form-item label="回答">
        <el-input v-model="logForm.answer" type="textarea" :rows="8" :readonly="logDialog.mode === 'detail'" />
      </el-form-item>
      <el-row :gutter="12">
        <el-col :span="12">
          <el-form-item label="命中文档">
            <el-input v-model="logForm.hitDocCode" :readonly="logDialog.mode === 'detail'" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="置信度">
            <el-input v-model="logForm.confidence" :readonly="logDialog.mode === 'detail'" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="logDialog.visible = false">关闭</el-button>
      <el-button v-if="logDialog.mode === 'edit'" type="primary" :loading="logDialog.saving" @click="onSaveLog">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ask, pageQaLogs, getQaLog, updateQaLog, deleteQaLog } from '../../api/ai'

const question = ref('')
const answer = ref('')
const hitDocCode = ref('')
const confidence = ref(null)
const loading = ref(false)

const logs = ref([])
const logTotal = ref(0)
const logQuery = reactive({ pageNum: 1, pageSize: 10 })
const logDialog = reactive({ visible: false, title: '', mode: 'detail', saving: false })
const logForm = reactive({ id: null, question: '', answer: '', hitDocCode: '', confidence: '' })

const onAsk = async () => {
  if (!question.value.trim()) {
    ElMessage.error('请输入问题')
    return
  }
  loading.value = true
  try {
    const data = await ask(question.value.trim())
    answer.value = data.answer || ''
    hitDocCode.value = data.hitDocCode || ''
    confidence.value = data.confidence
    await loadLogs()
  } finally {
    loading.value = false
  }
}

const loadLogs = async () => {
  const data = await pageQaLogs(logQuery)
  logs.value = data.records || []
  logTotal.value = data.total || 0
}

const openLogDetail = async (row) => {
  logDialog.mode = 'detail'
  logDialog.title = `咨询详情 #${row.id}`
  logDialog.visible = true
  const data = await getQaLog(row.id)
  Object.assign(logForm, {
    id: data.id,
    question: data.question || '',
    answer: data.answer || '',
    hitDocCode: data.hitDocCode || '',
    confidence: data.confidence == null ? '' : String(data.confidence)
  })
}

const openLogEdit = async (row) => {
  logDialog.mode = 'edit'
  logDialog.title = `编辑咨询记录 #${row.id}`
  logDialog.visible = true
  const data = await getQaLog(row.id)
  Object.assign(logForm, {
    id: data.id,
    question: data.question || '',
    answer: data.answer || '',
    hitDocCode: data.hitDocCode || '',
    confidence: data.confidence == null ? '' : String(data.confidence)
  })
}

const onSaveLog = async () => {
  if (!logForm.id) return
  logDialog.saving = true
  try {
    await updateQaLog(logForm.id, {
      answer: logForm.answer,
      hitDocCode: logForm.hitDocCode,
      confidence: logForm.confidence === '' ? null : Number(logForm.confidence)
    })
    ElMessage.success('保存成功')
    logDialog.visible = false
    await loadLogs()
  } finally {
    logDialog.saving = false
  }
}

const onDeleteLog = async (row) => {
  await ElMessageBox.confirm('确认删除该咨询记录？', '提示', { type: 'warning' })
  await deleteQaLog(row.id)
  ElMessage.success('删除成功')
  await loadLogs()
}

onMounted(loadLogs)
</script>
