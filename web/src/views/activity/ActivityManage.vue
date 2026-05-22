<template>
  <el-card>
    <div style="display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap">
      <el-input v-model="query.keyword" placeholder="标题/类型/地点" style="width: 240px" clearable />
      <el-select v-model="query.status" placeholder="状态" style="width: 130px" clearable>
        <el-option label="草稿" :value="0" />
        <el-option label="发布" :value="1" />
        <el-option label="结束" :value="2" />
        <el-option label="取消" :value="3" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openCreate">新增</el-button>
      <el-button @click="onExport">导出</el-button>
    </div>

    <el-table :data="list" border>
      <el-table-column prop="title" label="标题" min-width="180" />
      <el-table-column prop="type" label="类型" width="140" />
      <el-table-column prop="location" label="地点" width="160" />
      <el-table-column prop="startTime" label="开始时间" width="170" />
      <el-table-column prop="endTime" label="结束时间" width="170" />
      <el-table-column prop="capacity" label="人数上限" width="100" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="info">草稿</el-tag>
          <el-tag v-else-if="row.status === 1" type="success">发布</el-tag>
          <el-tag v-else-if="row.status === 2" type="warning">结束</el-tag>
          <el-tag v-else type="danger">取消</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
          <el-button type="success" link :disabled="row.status === 1" @click="onPublish(row)">发布</el-button>
          <el-button type="primary" link @click="openSignups(row)">报名/签到</el-button>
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

  <el-dialog v-model="dialog.visible" :title="dialog.title" width="760px">
    <el-form :model="form" label-width="100px">
      <el-row :gutter="12">
        <el-col :span="12">
          <el-form-item label="标题" required>
            <el-input v-model="form.title" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="类型" required>
            <el-input v-model="form.type" placeholder="支部活动/老年大学/走访慰问/节日活动等" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="地点">
            <el-input v-model="form.location" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="人数上限">
            <el-input v-model="form.capacity" placeholder="0表示不限" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="开始时间" required>
            <el-date-picker v-model="form.startTime" type="datetime" style="width: 100%" value-format="YYYY-MM-DDTHH:mm:ss" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="结束时间">
            <el-date-picker v-model="form.endTime" type="datetime" style="width: 100%" value-format="YYYY-MM-DDTHH:mm:ss" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="内容">
            <el-input v-model="form.content" type="textarea" :rows="4" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
    </template>
  </el-dialog>

  <el-drawer v-model="signupDrawer.visible" :title="signupDrawer.title" size="720px">
    <div style="display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap">
      <el-input v-model="signupForm.retireeId" placeholder="离退休职工ID" style="width: 220px" />
      <el-button type="success" @click="onSignup">报名</el-button>
      <el-button type="primary" @click="onCheckin">签到</el-button>
      <el-button @click="onExportSignups">导出报名</el-button>
    </div>

    <el-table :data="signupList" border>
      <el-table-column prop="id" label="报名ID" width="170" />
      <el-table-column prop="retireeId" label="离退休职工ID" width="150" />
      <el-table-column prop="status" label="状态" width="110">
        <template #default="{ row }">
          <el-tag v-if="row.status === 0" type="info">报名</el-tag>
          <el-tag v-else-if="row.status === 1" type="success">签到</el-tag>
          <el-tag v-else type="warning">取消</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" />
      <el-table-column prop="createTime" label="报名时间" width="180" />
      <el-table-column label="操作" width="200" fixed="right">
        <template #default="{ row }">
          <el-button type="warning" link :disabled="row.status === 2" @click="onCancelSignup(row)">取消</el-button>
          <el-button type="primary" link @click="onEditSignupRemark(row)">备注</el-button>
          <el-button type="danger" link @click="onDeleteSignup(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <div style="display: flex; justify-content: flex-end; margin-top: 12px">
      <el-pagination
        v-model:current-page="signupQuery.pageNum"
        v-model:page-size="signupQuery.pageSize"
        :total="signupTotal"
        layout="total, prev, pager, next, sizes"
        @current-change="loadSignups"
        @size-change="loadSignups"
      />
    </div>
  </el-drawer>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageActivities, createActivity, updateActivity, deleteActivity, publishActivity, exportActivities, pageSignups, signup, checkin, cancelSignup, updateSignup, deleteSignup, exportSignups } from '../../api/activity'

const list = ref([])
const total = ref(0)
const saving = ref(false)

const query = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: undefined })

const dialog = reactive({ visible: false, title: '', mode: 'create', id: null })
const form = reactive({
  title: '',
  type: '',
  location: '',
  startTime: '',
  endTime: '',
  capacity: 0,
  content: ''
})

const resetForm = () => {
  Object.assign(form, { title: '', type: '', location: '', startTime: '', endTime: '', capacity: 0, content: '' })
}

const load = async () => {
  const data = await pageActivities(query)
  list.value = data.records || []
  total.value = data.total || 0
}

const openCreate = () => {
  resetForm()
  dialog.mode = 'create'
  dialog.title = '新增活动'
  dialog.visible = true
}

const openEdit = (row) => {
  resetForm()
  dialog.mode = 'edit'
  dialog.id = row.id
  dialog.title = '编辑活动'
  Object.assign(form, {
    title: row.title,
    type: row.type,
    location: row.location,
    startTime: row.startTime,
    endTime: row.endTime,
    capacity: row.capacity ?? 0,
    content: row.content
  })
  dialog.visible = true
}

const onSave = async () => {
  if (!form.title || !form.type || !form.startTime) {
    ElMessage.error('请填写必填字段：标题/类型/开始时间')
    return
  }
  saving.value = true
  try {
    if (dialog.mode === 'create') {
      await createActivity({ ...form, capacity: Number(form.capacity || 0) })
      ElMessage.success('新增成功')
    } else {
      await updateActivity(dialog.id, { ...form, capacity: Number(form.capacity || 0) })
      ElMessage.success('修改成功')
    }
    dialog.visible = false
    await load()
  } finally {
    saving.value = false
  }
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除活动【${row.title}】？`, '提示', { type: 'warning' })
  await deleteActivity(row.id)
  ElMessage.success('删除成功')
  await load()
}

const onPublish = async (row) => {
  await publishActivity(row.id)
  ElMessage.success('发布成功')
  await load()
}

const onExport = async () => {
  const blob = await exportActivities({ keyword: query.keyword, status: query.status })
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = '活动管理导出.csv'
  a.click()
  window.URL.revokeObjectURL(url)
}

const signupDrawer = reactive({ visible: false, title: '', activityId: null })
const signupList = ref([])
const signupTotal = ref(0)
const signupQuery = reactive({ pageNum: 1, pageSize: 10, status: undefined })
const signupForm = reactive({ retireeId: '' })

const openSignups = async (row) => {
  signupDrawer.activityId = row.id
  signupDrawer.title = `报名/签到：${row.title}`
  signupDrawer.visible = true
  signupQuery.pageNum = 1
  await loadSignups()
}

const loadSignups = async () => {
  if (!signupDrawer.activityId) return
  const data = await pageSignups(signupDrawer.activityId, signupQuery)
  signupList.value = data.records || []
  signupTotal.value = data.total || 0
}

const onSignup = async () => {
  if (!signupForm.retireeId) {
    ElMessage.error('请输入离退休职工ID')
    return
  }
  await signup(signupDrawer.activityId, Number(signupForm.retireeId))
  ElMessage.success('报名成功')
  await loadSignups()
}

const onCheckin = async () => {
  if (!signupForm.retireeId) {
    ElMessage.error('请输入离退休职工ID')
    return
  }
  await checkin(signupDrawer.activityId, Number(signupForm.retireeId))
  ElMessage.success('签到成功')
  await loadSignups()
}

const onCancelSignup = async (row) => {
  await ElMessageBox.confirm('确认取消该人员报名？', '提示', { type: 'warning' })
  await cancelSignup(signupDrawer.activityId, row.retireeId)
  ElMessage.success('取消成功')
  await loadSignups()
}

const onEditSignupRemark = async (row) => {
  const { value } = await ElMessageBox.prompt('请输入备注', '备注', {
    confirmButtonText: '保存',
    cancelButtonText: '取消',
    inputValue: row.remark || ''
  })
  await updateSignup(signupDrawer.activityId, row.id, { remark: value })
  ElMessage.success('保存成功')
  await loadSignups()
}

const onDeleteSignup = async (row) => {
  await ElMessageBox.confirm('确认删除该报名记录？', '提示', { type: 'warning' })
  await deleteSignup(signupDrawer.activityId, row.id)
  ElMessage.success('删除成功')
  await loadSignups()
}

const onExportSignups = async () => {
  const blob = await exportSignups(signupDrawer.activityId, { status: signupQuery.status })
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = '活动报名导出.csv'
  a.click()
  window.URL.revokeObjectURL(url)
}

onMounted(load)
</script>
