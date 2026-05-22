<template>
  <div class="u-page">
    <el-card shadow="hover" class="u-card">
      <div class="u-toolbar">
        <div class="u-section-title">我的待遇</div>
        <div class="u-toolbar-right">
          <el-select v-model="year" size="large" style="width: 140px" @change="load">
            <el-option v-for="y in years" :key="y" :label="`${y}年`" :value="y" />
          </el-select>
          <el-button size="large" @click="onExport">导出</el-button>
          <el-button size="large" type="primary" @click="onPrint">打印</el-button>
        </div>
      </div>
      <el-skeleton :loading="loading" animated>
        <div v-if="records.length === 0" class="u-empty">暂无待遇记录</div>
        <el-table v-else :data="records" border size="large" @row-click="openDetail">
          <el-table-column prop="periodYyyymm" label="月份" width="120">
            <template #default="{ row }">{{ formatMonth(row.periodYyyymm) }}</template>
          </el-table-column>
          <el-table-column prop="baseAmount" label="基本养老金" width="150" />
          <el-table-column prop="specialAmount" label="补贴/加成" width="150" />
          <el-table-column prop="totalAmount" label="实发金额" width="150" />
          <el-table-column prop="status" label="状态" width="120">
            <template #default="{ row }">
              <el-tag v-if="row.status === 9" type="warning" effect="light" size="large">处理中</el-tag>
              <el-tag v-else-if="row.status === 0" type="success" effect="light" size="large">已核算</el-tag>
              <el-tag v-else-if="row.status === 1" type="success" effect="light" size="large">已发放</el-tag>
              <el-tag v-else-if="row.status === 2" type="info" effect="light" size="large">已撤销</el-tag>
              <el-tag v-else type="danger" effect="light" size="large">失败</el-tag>
            </template>
          </el-table-column>
          <el-table-column label="操作" width="120" fixed="right">
            <template #default="{ row }">
              <el-button type="primary" link @click.stop="openDetail(row)">明细</el-button>
            </template>
          </el-table-column>
        </el-table>
      </el-skeleton>
    </el-card>

    <el-drawer v-model="detailDrawer.visible" :title="detailDrawer.title" size="520px">
      <el-skeleton :loading="detailDrawer.loading" animated>
        <el-descriptions :column="1" border size="large">
          <el-descriptions-item label="核算期">{{ detail?.periodYyyymm }}</el-descriptions-item>
          <el-descriptions-item label="基本养老金">{{ detail?.baseAmount }}</el-descriptions-item>
          <el-descriptions-item label="补贴/加成">{{ detail?.specialAmount }}</el-descriptions-item>
          <el-descriptions-item label="实发金额">{{ detail?.totalAmount }}</el-descriptions-item>
          <el-descriptions-item label="状态">{{ statusText(detail?.status) }}</el-descriptions-item>
        </el-descriptions>
        <el-divider />
        <el-input :model-value="prettyJson(detail?.calcDetail)" type="textarea" :rows="14" readonly />
      </el-skeleton>
    </el-drawer>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { pageCalcs, exportCalcs, getCalcDetail } from '../../api/salary'

const auth = useAuthStore()
const loading = ref(false)
const records = ref([])

const year = ref(new Date().getFullYear())
const years = ref([year.value, year.value - 1, year.value - 2, year.value - 3])

const detail = ref(null)
const detailDrawer = ref({ visible: false, title: '待遇明细', loading: false })

const formatMonth = (yyyymm) => {
  if (!yyyymm || String(yyyymm).length !== 6) return yyyymm || '-'
  return `${String(yyyymm).slice(0, 4)}-${String(yyyymm).slice(4, 6)}`
}

const statusText = (v) => {
  if (v === 9) return '处理中'
  if (v === 0) return '已核算'
  if (v === 1) return '已发放'
  if (v === 2) return '已撤销'
  return '失败'
}

const prettyJson = (v) => {
  if (!v) return ''
  try {
    const obj = typeof v === 'string' ? JSON.parse(v) : v
    return JSON.stringify(obj, null, 2)
  } catch (e) {
    return String(v)
  }
}

const load = async () => {
  if (!auth.retireeId) {
    records.value = []
    return
  }
  loading.value = true
  try {
    const data = await pageCalcs({
      pageNum: 1,
      pageSize: 1000,
      retireeId: auth.retireeId,
      periodPrefix: String(year.value)
    })
    records.value = data.records || []
  } finally {
    loading.value = false
  }
}

const openDetail = async (row) => {
  detailDrawer.value.visible = true
  detailDrawer.value.title = `待遇明细：${formatMonth(row.periodYyyymm)}`
  detailDrawer.value.loading = true
  try {
    detail.value = await getCalcDetail(row.id)
  } finally {
    detailDrawer.value.loading = false
  }
}

const onExport = async () => {
  if (!auth.retireeId) return
  const blob = await exportCalcs({ retireeId: auth.retireeId, periodPrefix: String(year.value) })
  const url = window.URL.createObjectURL(blob)
  const a = document.createElement('a')
  a.href = url
  a.download = `待遇查询_${year.value}.csv`
  a.click()
  window.URL.revokeObjectURL(url)
  ElMessage.success('已导出')
}

const onPrint = () => {
  window.print()
}

onMounted(load)
</script>

<style scoped>
.u-page {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.u-card :deep(.el-card__body) {
  padding: 14px 14px;
}

.u-toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
  margin-bottom: 10px;
  flex-wrap: wrap;
}

.u-toolbar-right {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}

.u-section-title {
  font-size: 18px;
  font-weight: 700;
}

.u-empty {
  color: #999;
  font-size: 14px;
}
</style>
