<template>
  <div class="u-page">
    <el-card shadow="hover" class="u-card">
      <div class="u-toolbar">
        <div class="u-section-title">活动报名</div>
        <div class="u-toolbar-right">
          <el-input v-model="keyword" size="large" placeholder="搜索活动主题/地点" style="width: 240px" clearable @clear="load" />
          <el-button size="large" type="primary" @click="load">查询</el-button>
        </div>
      </div>
      <el-skeleton :loading="loading" animated>
        <div v-if="list.length === 0" class="u-empty">暂无活动</div>
        <div v-for="a in list" :key="a.id" class="u-act">
          <div class="u-act-main" @click="openDetail(a)">
            <div class="u-act-title">{{ a.title }}</div>
            <div class="u-act-sub">{{ a.startTime || '-' }} · {{ a.location || '-' }}</div>
          </div>
          <div class="u-act-actions">
            <el-tag v-if="statusMap[a.id] === 1" type="success" effect="light" size="large">已签到</el-tag>
            <el-tag v-else-if="statusMap[a.id] === 0" type="info" effect="light" size="large">已报名</el-tag>
            <el-tag v-else-if="statusMap[a.id] === 2" type="warning" effect="light" size="large">已取消</el-tag>
            <el-tag v-else type="default" effect="light" size="large">未报名</el-tag>

            <el-button
              v-if="statusMap[a.id] == null || statusMap[a.id] === 2"
              size="large"
              type="success"
              :loading="actingId === a.id"
              @click="onSignup(a)"
            >
              报名
            </el-button>
            <el-button
              v-else
              size="large"
              type="warning"
              :loading="actingId === a.id"
              @click="onCancel(a)"
            >
              取消
            </el-button>
          </div>
        </div>
      </el-skeleton>
    </el-card>

    <el-dialog v-model="detail.visible" :title="detail.title" width="760px">
      <div style="font-size: 16px; line-height: 1.8; white-space: pre-wrap">
        <div style="margin-bottom: 10px; color: #666">
          时间：{{ detail.startTime || '-' }} - {{ detail.endTime || '-' }}
        </div>
        <div style="margin-bottom: 10px; color: #666">地点：{{ detail.location || '-' }}</div>
        <div>{{ detail.content || '-' }}</div>
      </div>
      <template #footer>
        <el-button size="large" @click="detail.visible = false">关闭</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { pageActivities, pageSignups, signup, cancelSignup } from '../../api/activity'

const auth = useAuthStore()

const keyword = ref('')
const loading = ref(false)
const list = ref([])
const statusMap = ref({})
const actingId = ref(null)

const detail = ref({ visible: false, title: '', content: '', startTime: '', endTime: '', location: '' })

const loadStatuses = async (activities) => {
  if (!auth.retireeId) return
  const pairs = await Promise.all(
    activities.map(async (a) => {
      const data = await pageSignups(a.id, { pageNum: 1, pageSize: 1, retireeId: auth.retireeId })
      const rec = (data.records || [])[0]
      return [a.id, rec ? rec.status : null]
    })
  )
  const map = {}
  for (const [id, st] of pairs) map[id] = st
  statusMap.value = map
}

const load = async () => {
  loading.value = true
  try {
    const data = await pageActivities({ pageNum: 1, pageSize: 20, keyword: keyword.value || '', status: 1 })
    list.value = data.records || []
    await loadStatuses(list.value)
  } finally {
    loading.value = false
  }
}

const openDetail = (a) => {
  detail.value = {
    visible: true,
    title: a.title,
    content: a.content || '',
    startTime: a.startTime,
    endTime: a.endTime,
    location: a.location
  }
}

const onSignup = async (a) => {
  if (!auth.retireeId) return
  actingId.value = a.id
  try {
    await signup(a.id, auth.retireeId)
    ElMessage.success('报名成功')
    await load()
  } finally {
    actingId.value = null
  }
}

const onCancel = async (a) => {
  if (!auth.retireeId) return
  actingId.value = a.id
  try {
    await cancelSignup(a.id, auth.retireeId)
    ElMessage.success('已取消报名')
    await load()
  } finally {
    actingId.value = null
  }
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

.u-act {
  display: flex;
  align-items: center;
  justify-content: space-between;
  gap: 12px;
  padding: 12px;
  border-radius: 12px;
  border: 1px solid #eef0f3;
  margin-bottom: 10px;
  background: #fff;
}

.u-act-main {
  flex: 1;
  cursor: pointer;
}

.u-act-title {
  font-size: 18px;
  font-weight: 700;
}

.u-act-sub {
  margin-top: 6px;
  font-size: 14px;
  color: #666;
}

.u-act-actions {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
  justify-content: flex-end;
}
</style>
