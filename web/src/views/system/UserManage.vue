<template>
  <el-card>
    <div style="display: flex; gap: 8px; margin-bottom: 12px">
      <el-input v-model="query.keyword" placeholder="账号/姓名/手机号" style="width: 260px" clearable @clear="load" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openCreate">新增</el-button>
    </div>

    <el-table :data="list" border style="width: 100%">
      <el-table-column prop="username" label="账号" width="160" />
      <el-table-column prop="realName" label="姓名" width="140" />
      <el-table-column prop="phone" label="手机号" width="160" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="status" label="状态" width="90">
        <template #default="{ row }">
          <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="200" fixed="right">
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

  <el-dialog v-model="dialog.visible" :title="dialog.title" width="520px">
    <el-form ref="formRef" :model="form" :rules="rules" label-width="90px">
      <el-form-item label="账号" prop="username" v-if="dialog.mode === 'create'">
        <el-input v-model="form.username" />
      </el-form-item>
      <el-form-item label="密码" prop="password" v-if="dialog.mode === 'create'">
        <el-input v-model="form.password" type="password" show-password />
      </el-form-item>
      <el-form-item label="姓名" prop="realName">
        <el-input v-model="form.realName" />
      </el-form-item>
      <el-form-item label="手机号" prop="phone">
        <el-input v-model="form.phone" />
      </el-form-item>
      <el-form-item label="邮箱" prop="email">
        <el-input v-model="form.email" />
      </el-form-item>
      <el-form-item label="状态" prop="status">
        <el-radio-group v-model="form.status">
          <el-radio :label="1">启用</el-radio>
          <el-radio :label="0">停用</el-radio>
        </el-radio-group>
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="dialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="onSave">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessageBox, ElMessage } from 'element-plus'
import { pageUsers, createUser, updateUser, deleteUser } from '../../api/system'

const list = ref([])
const total = ref(0)
const saving = ref(false)
const formRef = ref()

const query = reactive({
  pageNum: 1,
  pageSize: 10,
  keyword: ''
})

const dialog = reactive({
  visible: false,
  title: '',
  mode: 'create',
  id: null
})

const form = reactive({
  username: '',
  password: '',
  realName: '',
  phone: '',
  email: '',
  status: 1
})

const rules = {
  username: [{ required: true, message: '请输入账号', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const resetForm = () => {
  form.username = ''
  form.password = ''
  form.realName = ''
  form.phone = ''
  form.email = ''
  form.status = 1
}

const load = async () => {
  const data = await pageUsers(query)
  list.value = data.records || []
  total.value = data.total || 0
}

const openCreate = () => {
  resetForm()
  dialog.mode = 'create'
  dialog.title = '新增用户'
  dialog.visible = true
}

const openEdit = (row) => {
  resetForm()
  dialog.mode = 'edit'
  dialog.id = row.id
  dialog.title = '编辑用户'
  form.realName = row.realName || ''
  form.phone = row.phone || ''
  form.email = row.email || ''
  form.status = row.status ?? 1
  dialog.visible = true
}

const onSave = async () => {
  if (dialog.mode === 'create') {
    await formRef.value.validate()
  }
  saving.value = true
  try {
    if (dialog.mode === 'create') {
      await createUser({ ...form })
      ElMessage.success('新增成功')
    } else {
      await updateUser(dialog.id, {
        realName: form.realName,
        phone: form.phone,
        email: form.email,
        status: form.status
      })
      ElMessage.success('修改成功')
    }
    dialog.visible = false
    await load()
  } finally {
    saving.value = false
  }
}

const onDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除用户【${row.username}】？`, '提示', { type: 'warning' })
  await deleteUser(row.id)
  ElMessage.success('删除成功')
  await load()
}

onMounted(load)
</script>

