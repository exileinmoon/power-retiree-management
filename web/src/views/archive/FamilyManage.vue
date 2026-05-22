<template>
  <el-card>
    <div style="display: flex; gap: 8px; margin-bottom: 12px; align-items: center; flex-wrap: wrap">
      <el-input v-model="retireeId" placeholder="请输入离退休职工ID" style="width: 240px" />
      <el-button type="primary" @click="load">查询家属</el-button>
      <el-button type="success" :disabled="!retireeId" @click="openCreate">新增家属</el-button>
    </div>

    <el-table :data="list" border style="width: 100%">
      <el-table-column prop="name" label="姓名" width="140" />
      <el-table-column prop="relation" label="关系" width="120" />
      <el-table-column prop="idCard" label="身份证号" width="200" />
      <el-table-column prop="phone" label="联系电话" width="160" />
      <el-table-column prop="isDependant" label="供养亲属" width="110">
        <template #default="{ row }">
          <el-tag :type="row.isDependant === 1 ? 'success' : 'info'">{{ row.isDependant === 1 ? '是' : '否' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column prop="remark" label="备注" />
      <el-table-column label="操作" width="160" fixed="right">
        <template #default="{ row }">
          <el-button type="primary" link @click="openEdit(row)">编辑</el-button>
          <el-button type="danger" link @click="onDelete(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
  </el-card>

  <el-dialog v-model="dialog.visible" :title="dialog.title" width="520px">
    <el-form :model="form" label-width="90px">
      <el-form-item label="姓名" required>
        <el-input v-model="form.name" />
      </el-form-item>
      <el-form-item label="关系" required>
        <el-select v-model="form.relation" style="width: 100%">
          <el-option label="配偶" value="配偶" />
          <el-option label="子女" value="子女" />
          <el-option label="父母" value="父母" />
          <el-option label="其他" value="其他" />
        </el-select>
      </el-form-item>
      <el-form-item label="身份证号">
        <el-input v-model="form.idCard" />
      </el-form-item>
      <el-form-item label="联系电话">
        <el-input v-model="form.phone" />
      </el-form-item>
      <el-form-item label="供养亲属">
        <el-radio-group v-model="form.isDependant">
          <el-radio :label="0">否</el-radio>
          <el-radio :label="1">是</el-radio>
        </el-radio-group>
      </el-form-item>
      <el-form-item label="备注">
        <el-input v-model="form.remark" type="textarea" :rows="3" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { listFamilies, addFamily, updateFamily, deleteFamily } from '../../api/archive'

const retireeId = ref('')
const list = ref([])
const saving = ref(false)

const dialog = reactive({
  visible: false,
  title: '',
  mode: 'create',
  familyId: null
})

const form = reactive({
  name: '',
  relation: '配偶',
  idCard: '',
  phone: '',
  isDependant: 0,
  remark: ''
})

const resetForm = () => {
  form.name = ''
  form.relation = '配偶'
  form.idCard = ''
  form.phone = ''
  form.isDependant = 0
  form.remark = ''
}

const load = async () => {
  if (!retireeId.value) {
    ElMessage.error('请输入离退休职工ID')
    return
  }
  list.value = await listFamilies(retireeId.value)
}

const openCreate = () => {
  resetForm()
  dialog.mode = 'create'
  dialog.title = '新增家属'
  dialog.visible = true
}

const openEdit = (row) => {
  resetForm()
  dialog.mode = 'edit'
  dialog.familyId = row.id
  dialog.title = '编辑家属'
  Object.assign(form, {
    name: row.name,
    relation: row.relation,
    idCard: row.idCard,
    phone: row.phone,
    isDependant: row.isDependant ?? 0,
    remark: row.remark
  })
  dialog.visible = true
}

const onSave = async () => {
  if (!retireeId.value) return
  if (!form.name || !form.relation) {
    ElMessage.error('请填写必填字段：姓名/关系')
    return
  }
  saving.value = true
  try {
    if (dialog.mode === 'create') {
      await addFamily(retireeId.value, { ...form })
      ElMessage.success('新增成功')
    } else {
      await updateFamily(retireeId.value, dialog.familyId, { ...form })
      ElMessage.success('修改成功')
    }
    dialog.visible = false
    await load()
  } finally {
    saving.value = false
  }
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除家属【${row.name}】？`, '提示', { type: 'warning' })
  await deleteFamily(retireeId.value, row.id)
  ElMessage.success('删除成功')
  await load()
}
</script>

