<template>
  <el-card>
    <div style="display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap">
      <el-input v-model="query.keyword" placeholder="标题/编号/正文关键词" style="width: 280px" clearable />
      <el-input v-model="query.category" placeholder="分类(待遇/医疗/活动等)" style="width: 200px" clearable />
      <el-select v-model="query.status" placeholder="状态" style="width: 120px" clearable>
        <el-option label="启用" :value="1" />
        <el-option label="停用" :value="0" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openCreate">新增</el-button>
      <el-button @click="onExport">导出</el-button>
    </div>

    <el-table :data="list" border>
      <el-table-column prop="docCode" label="政策编号" width="160" />
      <el-table-column prop="title" label="标题" min-width="220" />
      <el-table-column prop="category" label="分类" width="140" />
      <el-table-column prop="publishOrg" label="发布单位" width="160" />
      <el-table-column prop="publishDate" label="发布日期" width="120" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="180" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div style="display: flex; justify-content: flex-end; margin-top: 12px">
      <el-pagination
        v-model:current-page="query.pageNum"
        v-model:page-size="query.pageSize"
        :total="total"
        layout="total, prev, pager, next, sizes"
        @current-change="load"
        @size-change="load"
      />
    </div>
  </el-card>

  <el-dialog v-model="dialog.visible" :title="dialog.title" width="880px">
    <el-form :model="form" label-width="110px">
      <el-row :gutter="12">
        <el-col :span="12">
          <el-form-item label="政策编号" required>
            <el-input v-model="form.docCode" :disabled="dialog.mode === 'edit'" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="分类" required>
            <el-input v-model="form.category" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="标题" required>
            <el-input v-model="form.title" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="发布单位">
            <el-input v-model="form.publishOrg" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="发布日期">
            <el-date-picker v-model="form.publishDate" type="date" style="width: 100%" value-format="YYYY-MM-DD" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态">
            <el-radio-group v-model="form.status">
              <el-radio :label="1">启用</el-radio>
              <el-radio :label="0">停用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="政策正文" required>
            <el-input v-model="form.content" type="textarea" :rows="10" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pagePolicies, createPolicy, updatePolicy, deletePolicy, exportPolicies } from '../../api/ai'

const list = ref([])
const total = ref(0)
const saving = ref(false)

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', category: '', status: undefined })

const dialog = reactive({ visible: false, title: '', mode: 'create', id: null })
const form = reactive({
  docCode: '',
  title: '',
  category: '',
  publishOrg: '',
  publishDate: '',
  content: '',
  status: 1
})

const resetForm = () => {
  Object.assign(form, {
    docCode: '',
    title: '',
    category: '',
    publishOrg: '',
    publishDate: '',
    content: '',
    status: 1
  })
}

const load = async () => {
  const data = await pagePolicies(query)
  list.value = data.records || []
  total.value = data.total || 0
}

const openCreate = () => {
  resetForm()
  dialog.mode = 'create'
  dialog.title = '新增政策'
  dialog.visible = true
}

const openEdit = (row) => {
  resetForm()
  dialog.mode = 'edit'
  dialog.id = row.id
  dialog.title = '编辑政策'
  Object.assign(form, {
    docCode: row.docCode,
    title: row.title,
    category: row.category,
    publishOrg: row.publishOrg,
    publishDate: row.publishDate,
    content: row.content,
    status: row.status ?? 1
  })
  dialog.visible = true
}

const onSave = async () => {
  if (!form.docCode || !form.title || !form.category || !form.content) {
    ElMessage.error('请填写必填字段：编号/标题/分类/正文')
    return
  }
  saving.value = true
  try {
    if (dialog.mode === 'create') {
      await createPolicy({ ...form })
      ElMessage.success('新增成功')
    } else {
      await updatePolicy(dialog.id, { ...form })
      ElMessage.success('修改成功')
    }
    dialog.visible = false
    await load()
  } finally {
    saving.value = false
  }
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除政策【${row.title}】？`, '提示', { type: 'warning' })
  await deletePolicy(row.id)
  ElMessage.success('删除成功')
  await load()
}

const onExport = async () => {
  const blob = await exportPolicies({ keyword: query.keyword, category: query.category, status: query.status })
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = '政策知识库导出.csv'
  a.click()
  window.URL.revokeObjectURL(url)
}

onMounted(load)
</script>

