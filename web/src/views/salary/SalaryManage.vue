<template>
  <el-card>
    <el-tabs v-model="active">
      <el-tab-pane label="待遇规则" name="rules">
        <div style="display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap">
          <el-input v-model="ruleQuery.keyword" placeholder="规则名称/编码" style="width: 240px" clearable />
          <el-select v-model="ruleQuery.status" placeholder="状态" style="width: 120px" clearable>
            <el-option label="启用" :value="1" />
            <el-option label="停用" :value="0" />
          </el-select>
          <el-button type="primary" @click="loadRules">查询</el-button>
          <el-button type="success" @click="openRuleCreate">新增规则</el-button>
          <el-button @click="onRefreshCache">刷新缓存</el-button>
        </div>

        <el-table :data="ruleList" border>
          <el-table-column prop="ruleCode" label="规则编码" width="160" />
          <el-table-column prop="ruleName" label="规则名称" />
          <el-table-column prop="baseAmount" label="基础金额" width="120" />
          <el-table-column prop="specialPostFlag" label="特殊岗位" width="110">
            <template #default="{ row }">
              <el-tag :type="row.specialPostFlag === 1 ? 'warning' : 'info'">{{ row.specialPostFlag === 1 ? '适用' : '不限定' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="specialCoefficient" label="系数" width="110" />
          <el-table-column label="工龄区间" width="140">
            <template #default="{ row }">{{ row.seniorityYearsMin }} - {{ row.seniorityYearsMax }}</template>
          </el-table-column>
          <el-table-column prop="effectiveDate" label="生效日期" width="120" />
          <el-table-column prop="status" label="状态" width="90">
            <template #default="{ row }">
              <el-tag :type="row.status === 1 ? 'success' : 'info'">{{ row.status === 1 ? '启用' : '停用' }}</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="160" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="openRuleEdit(row)">编辑</el-button>
              <el-button type="danger" link @click="onRuleDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div style="display: flex; justify-content: flex-end; margin-top: 12px">
          <el-pagination
            v-model:current-page="ruleQuery.pageNum"
            v-model:page-size="ruleQuery.pageSize"
            :total="ruleTotal"
            layout="total, prev, pager, next, sizes"
            @current-change="loadRules"
            @size-change="loadRules"
          />
        </div>
      </el-tab-pane>

      <el-tab-pane label="待遇核算" name="calcs">
        <div style="display: flex; gap: 8px; margin-bottom: 12px; flex-wrap: wrap">
          <el-input v-model="calcQuery.retireeId" placeholder="离退休职工ID" style="width: 200px" clearable />
          <el-input v-model="calcQuery.periodYyyymm" placeholder="核算期 YYYYMM" style="width: 200px" clearable />
          <el-button type="primary" @click="loadCalcs">查询</el-button>
          <el-button type="success" @click="openCalcRequest">发起核算</el-button>
          <el-button @click="onCalcExport">导出</el-button>
        </div>

        <el-table :data="calcList" border>
          <el-table-column prop="id" label="记录ID" width="170" />
          <el-table-column prop="retireeId" label="离退休职工ID" width="140" />
          <el-table-column prop="periodYyyymm" label="核算期" width="110" />
          <el-table-column prop="baseAmount" label="基础金额" width="120" />
          <el-table-column prop="specialAmount" label="特殊金额" width="120" />
          <el-table-column prop="totalAmount" label="合计金额" width="120" />
          <el-table-column prop="status" label="状态" width="110">
            <template #default="{ row }">
              <el-tag v-if="row.status === 9" type="warning">处理中</el-tag>
              <el-tag v-else-if="row.status === 0" type="success">已核算</el-tag>
              <el-tag v-else-if="row.status === 1" type="success">已发放</el-tag>
              <el-tag v-else-if="row.status === 2" type="info">已撤销</el-tag>
              <el-tag v-else type="danger">失败</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="260" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click="openCalcDetail(row)">明细</el-button>
              <el-button type="success" link :disabled="row.status !== 0" @click="onCalcSetPaid(row)">发放</el-button>
              <el-button type="warning" link :disabled="row.status !== 0 && row.status !== 1" @click="onCalcRevoke(row)">撤销</el-button>
              <el-button type="danger" link @click="onCalcDelete(row)">删除</el-button>
            </template>
          </el-table-column>
        </el-table>

        <div style="display: flex; justify-content: flex-end; margin-top: 12px">
          <el-pagination
            v-model:current-page="calcQuery.pageNum"
            v-model:page-size="calcQuery.pageSize"
            :total="calcTotal"
            layout="total, prev, pager, next, sizes"
            @current-change="loadCalcs"
            @size-change="loadCalcs"
          />
        </div>
      </el-tab-pane>
    </el-tabs>
  </el-card>

  <el-dialog v-model="ruleDialog.visible" :title="ruleDialog.title" width="680px">
    <el-form :model="ruleForm" label-width="120px">
      <el-row :gutter="12">
        <el-col :span="12">
          <el-form-item label="规则编码" required>
            <el-input v-model="ruleForm.ruleCode" :disabled="ruleDialog.mode === 'edit'" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="规则名称" required>
            <el-input v-model="ruleForm.ruleName" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="基础金额(元)" required>
            <el-input v-model="ruleForm.baseAmount" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="特殊岗位">
            <el-radio-group v-model="ruleForm.specialPostFlag">
              <el-radio :label="0">不限定</el-radio>
              <el-radio :label="1">仅特殊岗位</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="特殊系数">
            <el-input v-model="ruleForm.specialCoefficient" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="生效日期">
            <el-date-picker v-model="ruleForm.effectiveDate" type="date" style="width: 100%" value-format="YYYY-MM-DD" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="工龄下限(年)">
            <el-input v-model="ruleForm.seniorityYearsMin" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="工龄上限(年)">
            <el-input v-model="ruleForm.seniorityYearsMax" />
          </el-form-item>
        </el-col>
        <el-col :span="12">
          <el-form-item label="状态">
            <el-radio-group v-model="ruleForm.status">
              <el-radio :label="1">启用</el-radio>
              <el-radio :label="0">停用</el-radio>
            </el-radio-group>
          </el-form-item>
        </el-col>
        <el-col :span="24">
          <el-form-item label="说明">
            <el-input v-model="ruleForm.remark" type="textarea" :rows="3" />
          </el-form-item>
        </el-col>
      </el-row>
    </el-form>
    <template #footer>
      <el-button @click="ruleDialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="onRuleSave">保存</el-button>
    </template>
  </el-dialog>

  <el-dialog v-model="calcDialog.visible" title="发起待遇核算" width="420px">
    <el-form :model="calcForm" label-width="110px">
      <el-form-item label="离退休职工ID" required>
        <el-input v-model="calcForm.retireeId" />
      </el-form-item>
      <el-form-item label="核算期(YYYYMM)" required>
        <el-input v-model="calcForm.periodYyyymm" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="calcDialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="saving" @click="onCalcRequest">提交</el-button>
    </template>
  </el-dialog>

  <el-drawer v-model="calcDetailDrawer.visible" :title="calcDetailDrawer.title" size="520px">
    <el-skeleton :loading="calcDetailDrawer.loading" animated>
      <el-descriptions :column="1" border>
        <el-descriptions-item label="记录ID">{{ calcDetail?.id }}</el-descriptions-item>
        <el-descriptions-item label="离退休职工ID">{{ calcDetail?.retireeId }}</el-descriptions-item>
        <el-descriptions-item label="核算期">{{ calcDetail?.periodYyyymm }}</el-descriptions-item>
        <el-descriptions-item label="基础金额">{{ calcDetail?.baseAmount }}</el-descriptions-item>
        <el-descriptions-item label="特殊金额">{{ calcDetail?.specialAmount }}</el-descriptions-item>
        <el-descriptions-item label="合计金额">{{ calcDetail?.totalAmount }}</el-descriptions-item>
        <el-descriptions-item label="状态">{{ calcDetail?.status }}</el-descriptions-item>
      </el-descriptions>
      <el-divider />
      <el-input
        :model-value="calcDetail?.calcDetail || ''"
        type="textarea"
        :rows="12"
        readonly
      />
    </el-skeleton>
  </el-drawer>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { pageRules, createRule, updateRule, deleteRule, refreshRuleCache, pageCalcs, requestCalc, exportCalcs, getCalcDetail, updateCalc, deleteCalc } from '../../api/salary'

const active = ref('rules')

const saving = ref(false)

const ruleList = ref([])
const ruleTotal = ref(0)
const ruleQuery = reactive({ pageNum: 1, pageSize: 10, keyword: '', status: undefined })
const ruleDialog = reactive({ visible: false, title: '', mode: 'create', id: null })
const ruleForm = reactive({
  ruleCode: '',
  ruleName: '',
  baseAmount: '0',
  specialPostFlag: 0,
  specialCoefficient: '1.0',
  seniorityYearsMin: 0,
  seniorityYearsMax: 100,
  effectiveDate: '',
  status: 1,
  remark: ''
})

const resetRuleForm = () => {
  Object.assign(ruleForm, {
    ruleCode: '',
    ruleName: '',
    baseAmount: '0',
    specialPostFlag: 0,
    specialCoefficient: '1.0',
    seniorityYearsMin: 0,
    seniorityYearsMax: 100,
    effectiveDate: '',
    status: 1,
    remark: ''
  })
}

const loadRules = async () => {
  const data = await pageRules(ruleQuery)
  ruleList.value = data.records || []
  ruleTotal.value = data.total || 0
}

const openRuleCreate = () => {
  resetRuleForm()
  ruleDialog.mode = 'create'
  ruleDialog.title = '新增规则'
  ruleDialog.visible = true
}

const openRuleEdit = (row) => {
  resetRuleForm()
  ruleDialog.mode = 'edit'
  ruleDialog.id = row.id
  ruleDialog.title = '编辑规则'
  Object.assign(ruleForm, {
    ruleCode: row.ruleCode,
    ruleName: row.ruleName,
    baseAmount: String(row.baseAmount ?? '0'),
    specialPostFlag: row.specialPostFlag ?? 0,
    specialCoefficient: String(row.specialCoefficient ?? '1.0'),
    seniorityYearsMin: row.seniorityYearsMin ?? 0,
    seniorityYearsMax: row.seniorityYearsMax ?? 100,
    effectiveDate: row.effectiveDate,
    status: row.status ?? 1,
    remark: row.remark
  })
  ruleDialog.visible = true
}

const onRuleSave = async () => {
  if (!ruleForm.ruleCode || !ruleForm.ruleName) {
    ElMessage.error('请填写规则编码/规则名称')
    return
  }
  saving.value = true
  try {
    if (ruleDialog.mode === 'create') {
      await createRule({ ...ruleForm })
      ElMessage.success('新增成功')
    } else {
      await updateRule(ruleDialog.id, { ...ruleForm })
      ElMessage.success('修改成功')
    }
    ruleDialog.visible = false
    await loadRules()
  } finally {
    saving.value = false
  }
}

const onRuleDelete = async (row) => {
  await ElMessageBox.confirm(`确认删除规则【${row.ruleName}】？`, '提示', { type: 'warning' })
  await deleteRule(row.id)
  ElMessage.success('删除成功')
  await loadRules()
}

const onRefreshCache = async () => {
  await refreshRuleCache()
  ElMessage.success('刷新成功')
}

const calcList = ref([])
const calcTotal = ref(0)
const calcQuery = reactive({ pageNum: 1, pageSize: 10, retireeId: '', periodYyyymm: '' })
const calcDialog = reactive({ visible: false })
const calcForm = reactive({ retireeId: '', periodYyyymm: '' })
const calcDetailDrawer = reactive({ visible: false, title: '核算明细', loading: false })
const calcDetail = ref(null)

const loadCalcs = async () => {
  const params = {
    pageNum: calcQuery.pageNum,
    pageSize: calcQuery.pageSize,
    retireeId: calcQuery.retireeId ? Number(calcQuery.retireeId) : undefined,
    periodYyyymm: calcQuery.periodYyyymm || undefined
  }
  const data = await pageCalcs(params)
  calcList.value = data.records || []
  calcTotal.value = data.total || 0
}

const openCalcRequest = () => {
  calcForm.retireeId = ''
  calcForm.periodYyyymm = ''
  calcDialog.visible = true
}

const onCalcRequest = async () => {
  if (!calcForm.retireeId || !calcForm.periodYyyymm) {
    ElMessage.error('请填写离退休职工ID与核算期')
    return
  }
  saving.value = true
  try {
    await requestCalc({ retireeId: Number(calcForm.retireeId), periodYyyymm: calcForm.periodYyyymm })
    ElMessage.success('已提交核算任务')
    calcDialog.visible = false
    await loadCalcs()
  } finally {
    saving.value = false
  }
}

const openCalcDetail = async (row) => {
  calcDetailDrawer.visible = true
  calcDetailDrawer.title = `核算明细：${row.periodYyyymm}`
  calcDetailDrawer.loading = true
  try {
    calcDetail.value = await getCalcDetail(row.id)
  } finally {
    calcDetailDrawer.loading = false
  }
}

const onCalcSetPaid = async (row) => {
  await ElMessageBox.confirm('确认将该记录标记为【已发放】？', '提示', { type: 'warning' })
  await updateCalc(row.id, { status: 1 })
  ElMessage.success('操作成功')
  await loadCalcs()
}

const onCalcRevoke = async (row) => {
  await ElMessageBox.confirm('确认将该记录【撤销】？', '提示', { type: 'warning' })
  await updateCalc(row.id, { status: 2 })
  ElMessage.success('操作成功')
  await loadCalcs()
}

const onCalcDelete = async (row) => {
  await ElMessageBox.confirm('确认删除该核算记录？', '提示', { type: 'warning' })
  await deleteCalc(row.id)
  ElMessage.success('删除成功')
  await loadCalcs()
}

const onCalcExport = async () => {
  const blob = await exportCalcs({
    retireeId: calcQuery.retireeId ? Number(calcQuery.retireeId) : undefined,
    periodYyyymm: calcQuery.periodYyyymm || undefined
  })
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = '待遇核算导出.csv'
  a.click()
  window.URL.revokeObjectURL(url)
}

onMounted(async () => {
  await loadRules()
  await loadCalcs()
})
</script>
