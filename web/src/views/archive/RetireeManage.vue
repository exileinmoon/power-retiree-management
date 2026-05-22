<template>
  <el-card>
    <div style="display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap">
      <el-input v-model="query.keyword" placeholder="姓名/职工编号/身份证号" style="width: 260px" clearable />
      <el-select v-model="query.archiveStatus" placeholder="档案状态" style="width: 140px" clearable>
        <el-option label="在管" :value="0" />
        <el-option label="已归档" :value="1" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openCreate">新增</el-button>
      <el-button @click="onExport">导出</el-button>
    </div>

    <el-table :data="list" border style="width: 100%">
      <el-table-column prop="empNo" label="职工编号" width="150" />
      <el-table-column prop="name" label="姓名" width="120" />
      <el-table-column prop="gender" label="性别" width="90">
        <template #default="{ row }">
          <span>{{ genderText(row.gender) }}</span>
        </template>
      </el-table-column>
      <el-table-column prop="idCard" label="身份证号" width="200" />
      <el-table-column prop="phone" label="联系电话" width="140" />
      <el-table-column prop="retireType" label="退休类型" width="120" />
      <el-table-column prop="retireDate" label="退休日期" width="120" />
      <el-table-column prop="specialPostFlag" label="特殊岗位" width="100">
        <template #default="{ row }">
          <el-tag :type="row.specialPostFlag === 1 ? 'warning' : 'info'">{{ row.specialPostFlag === 1 ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="archiveStatus" label="档案状态" width="110">
        <template #default="{ row }">
          <el-tag :type="row.archiveStatus === 1 ? 'success' : 'info'">{{ row.archiveStatus === 1 ? '已归档' : '在管' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
          <el-button type="warning" link :disabled="row.archiveStatus === 1" @click="onArchive(row)">归档</el-button>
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

  <el-dialog v-model="dialog.visible" :title="dialog.title" width="720px">
    <el-form ref="formRef" :model="form" label-width="110px">
      <el-row :gutter="12">
        <el-col :span="12">
          <el-form-item label="职工编号" required>
            <el-input v-model="form.empNo" :disabled="dialog.mode === 'edit'" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="姓名" required>
            <el-input v-model="form.name" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="性别">
            <el-select v-model="form.gender" style="width: 100%">
              <el-option label="未知" :value="0" />
              <el-option label="男" :value="1" />
              <el-option label="女" :value="2" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="身份证号" required>
            <el-input v-model="form.idCard" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="联系电话">
            <el-input v-model="form.phone" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="退休类型">
            <el-select v-model="form.retireType" style="width: 100%">
              <el-option label="正常退休" :value="1" />
              <el-option label="病退" :value="2" />
              <el-option label="内退" :value="3" />
              <el-option label="退职" :value="4" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="退休日期">
            <el-date-picker v-model="form.retireDate" type="date" style="width: 100%" value-format="YYYY-MM-DD" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="原工作单位">
            <el-input v-model="form.workUnit" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="岗位类型">
            <el-select v-model="form.postType" style="width: 100%">
              <el-option label="管理" :value="1" />
              <el-option label="生产运行" :value="2" />
              <el-option label="检修" :value="3" />
              <el-option label="营销" :value="4" />
              <el-option label="调度" :value="5" />
              <el-option label="其他" :value="6" />
            </el-select>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="特殊岗位">
            <el-radio-group v-model="form.specialPostFlag">
              <el-radio :label="0">否</el-radio>
              <el-radio :label="1">是</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="现居住地址">
            <el-input v-model="form.address" />
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="备注">
            <el-input v-model="form.remark" type="textarea" :rows="3" />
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
import { pageRetirees, createRetiree, updateRetiree, archiveRetiree, exportRetirees } from '../../api/archive'
import request from '../../api/request'

const list = ref([])
const total = ref(0)
const saving = ref(false)
const formRef = ref()

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: '',
  archiveStatus: undefined
})

const dialog = reactive({
  visible: false,
  title: '',
  mode: 'create',
  id: null
})

const form = reactive({
  empNo: '',
  name: '',
  gender: 0,
  idCard: '',
  phone: '',
  address: '',
  retireType: 1,
  retireDate: '',
  workUnit: '',
  postType: 6,
  specialPostFlag: 0,
  remark: ''
})

const resetForm = () => {
  form.empNo = ''
  form.name = ''
  form.gender = 0
  form.idCard = ''
  form.phone = ''
  form.address = ''
  form.retireType = 1
  form.retireDate = ''
  form.workUnit = ''
  form.postType = 6
  form.specialPostFlag = 0
  form.remark = ''
}

const genderText = (v) => {
  if (v === 1) return '男'
  if (v === 2) return '女'
  return '未知'
}

const load = async () => {
  const data = await pageRetirees(query)
  list.value = data.records || []
  total.value = data.total || 0
}

const openCreate = () => {
  resetForm()
  dialog.mode = 'create'
  dialog.title = '新增离退休职工档案'
  dialog.visible = true
}

const openEdit = (row) => {
  resetForm()
  dialog.mode = 'edit'
  dialog.id = row.id
  dialog.title = '编辑离退休职工档案'
  Object.assign(form, {
    empNo: row.empNo,
    name: row.name,
    gender: row.gender ?? 0,
    idCard: row.idCard,
    phone: row.phone,
    address: row.address,
    retireType: row.retireType ?? 1,
    retireDate: row.retireDate,
    workUnit: row.workUnit,
    postType: row.postType ?? 6,
    specialPostFlag: row.specialPostFlag ?? 0,
    remark: row.remark
  })
  dialog.visible = true
}

const onSave = async () => {
  if (!form.empNo || !form.name || !form.idCard) {
    ElMessage.error('请填写必填字段：职工编号/姓名/身份证号')
    return
  }
  saving.value = true
  try {
    if (dialog.mode === 'create') {
      await createRetiree({ ...form })
      ElMessage.success('新增成功')
    } else {
      await updateRetiree(dialog.id, { ...form })
      ElMessage.success('修改成功')
    }
    dialog.visible = false
    await load()
  } finally {
    saving.value = false
  }
}

const onArchive = async (row) => {
  const { value } = await ElMessageBox.prompt('请输入归档原因', '归档', {
    confirmButtonText: '确认',
    cancelButtonText: '取消',
    inputValue: '材料齐全，已归档'
  })
  await archiveRetiree(row.id, value)
  ElMessage.success('归档成功')
  await load()
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除档案【${row.name}】？`, '提示', { type: 'warning' })
  await request.delete(`/archive/retirees/${row.id}`)
  ElMessage.success('删除成功')
  await load()
}

const onExport = async () => {
  const blob = await exportRetirees({ keyword: query.keyword, archiveStatus: query.archiveStatus })
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = '离退休职工档案导出.csv'
  a.click()
  window.URL.revokeObjectURL(url)
}

onMounted(load)
</script>

