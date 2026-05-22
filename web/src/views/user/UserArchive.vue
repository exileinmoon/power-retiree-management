<template>
  <div class="u-page">
    <el-card shadow="hover" class="u-card">
      <div class="u-section-title">我的档案</div>
      <el-skeleton :loading="loading" animated>
        <el-descriptions :column="2" border size="large">
          <el-descriptions-item label="姓名">{{ profile.name || '-' }}</el-descriptions-item>
          <el-descriptions-item label="性别">{{ genderText(profile.gender) }}</el-descriptions-item>
          <el-descriptions-item label="职工编号">{{ profile.empNo || '-' }}</el-descriptions-item>
          <el-descriptions-item label="身份证号">{{ profile.idCard || '-' }}</el-descriptions-item>
          <el-descriptions-item label="联系电话">{{ profile.phone || '-' }}</el-descriptions-item>
          <el-descriptions-item label="退休日期">{{ profile.retireDate || '-' }}</el-descriptions-item>
          <el-descriptions-item label="原工作单位">{{ profile.workUnit || '-' }}</el-descriptions-item>
          <el-descriptions-item label="岗位类型">{{ postTypeText(profile.postType) }}</el-descriptions-item>
          <el-descriptions-item label="居住地址" :span="2">{{ profile.address || '-' }}</el-descriptions-item>
          <el-descriptions-item label="备注" :span="2">{{ profile.remark || '-' }}</el-descriptions-item>
        </el-descriptions>
      </el-skeleton>
    </el-card>

    <el-card shadow="hover" class="u-card">
      <div class="u-section-title">家属信息</div>
      <el-skeleton :loading="loadingFamily" animated>
        <div v-if="families.length === 0" class="u-empty">暂无家属信息</div>
        <el-table v-else :data="families" border size="large">
          <el-table-column prop="name" label="姓名" width="140" />
          <el-table-column prop="relation" label="关系" width="120" />
          <el-table-column prop="phone" label="联系电话" width="160" />
          <el-table-column prop="isDependant" label="供养亲属" width="120">
            <template #default="{ row }">
              <el-tag :type="row.isDependant === 1 ? 'success' : 'info'" effect="light" size="large">
                {{ row.isDependant === 1 ? '是' : '否' }}
              </el-tag>
            </template>
          </el-table-column>
          <el-table-column prop="remark" label="备注" />
        </el-table>
      </el-skeleton>
    </el-card>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useAuthStore } from '../../stores/auth'
import { getRetiree, listFamilies } from '../../api/archive'

const auth = useAuthStore()
const profile = ref({})
const families = ref([])
const loading = ref(false)
const loadingFamily = ref(false)

const genderText = (v) => {
  if (v === 1) return '男'
  if (v === 2) return '女'
  return '未知'
}

const postTypeText = (v) => {
  const map = { 1: '管理', 2: '生产运行', 3: '检修', 4: '营销', 5: '调度', 6: '其他' }
  return map[v] || '-'
}

const load = async () => {
  if (!auth.retireeId) return
  loading.value = true
  try {
    profile.value = await getRetiree(auth.retireeId)
  } finally {
    loading.value = false
  }
}

const loadFamily = async () => {
  if (!auth.retireeId) return
  loadingFamily.value = true
  try {
    families.value = await listFamilies(auth.retireeId)
  } finally {
    loadingFamily.value = false
  }
}

onMounted(async () => {
  await load()
  await loadFamily()
})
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

.u-section-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 10px;
}

.u-empty {
  color: #999;
  font-size: 14px;
}
</style>
