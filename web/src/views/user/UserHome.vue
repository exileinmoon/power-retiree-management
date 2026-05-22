<template>
  <div class="u-page">
    <el-card shadow="hover" class="u-card">
      <div class="u-info">
        <div class="u-info-left">
          <div class="u-hello">欢迎使用</div>
          <div class="u-name">{{ profile.name || auth.realName || auth.username }}</div>
          <div class="u-meta">
            <span>职工编号：{{ profile.empNo || '-' }}</span>
            <span style="margin-left: 14px">退休日期：{{ profile.retireDate || '-' }}</span>
          </div>
        </div>
        <div class="u-info-right">
          <el-tag type="success" size="large" effect="light">已登录</el-tag>
        </div>
      </div>
    </el-card>

    <div class="u-grid">
      <div class="u-entry" @click="go('/u/archive')">
        <div class="u-entry-icon blue">
          <el-icon :size="26"><Document /></el-icon>
        </div>
        <div class="u-entry-title">我的档案</div>
        <div class="u-entry-sub">查看个人档案与家属信息</div>
      </div>
      <div class="u-entry" @click="go('/u/benefits')">
        <div class="u-entry-icon orange">
          <el-icon :size="26"><Money /></el-icon>
        </div>
        <div class="u-entry-title">我的待遇</div>
        <div class="u-entry-sub">按月查询待遇核算与明细</div>
      </div>
      <div class="u-entry" @click="go('/u/activities')">
        <div class="u-entry-icon green">
          <el-icon :size="26"><Flag /></el-icon>
        </div>
        <div class="u-entry-title">活动报名</div>
        <div class="u-entry-sub">查看活动并在线报名</div>
      </div>
      <div class="u-entry" @click="go('/u/policy')">
        <div class="u-entry-icon purple">
          <el-icon :size="26"><ChatDotRound /></el-icon>
        </div>
        <div class="u-entry-title">政策咨询</div>
        <div class="u-entry-sub">智能对话解读政策</div>
      </div>
    </div>

    <el-row :gutter="12">
      <el-col :span="12">
        <el-card shadow="hover" class="u-card">
          <div class="u-section-title">最新政策公告</div>
          <el-skeleton :loading="loadingPolicy" animated>
            <div v-if="policies.length === 0" class="u-empty">暂无数据</div>
            <div v-for="p in policies" :key="p.id" class="u-list-item" @click="openPolicy(p)">
              <div class="u-list-title">{{ p.title }}</div>
              <div class="u-list-sub">{{ p.publishDate || '-' }} · {{ p.category || '-' }}</div>
            </div>
          </el-skeleton>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="hover" class="u-card">
          <div class="u-section-title">活动通知</div>
          <el-skeleton :loading="loadingActivity" animated>
            <div v-if="activities.length === 0" class="u-empty">暂无数据</div>
            <div v-for="a in activities" :key="a.id" class="u-list-item" @click="openActivity(a)">
              <div class="u-list-title">{{ a.title }}</div>
              <div class="u-list-sub">{{ a.startTime || '-' }} · {{ a.location || '-' }}</div>
            </div>
          </el-skeleton>
        </el-card>
      </el-col>
    </el-row>

    <el-dialog v-model="policyDialog.visible" :title="policyDialog.title" width="900px">
      <div style="white-space: pre-wrap; font-size: 16px; line-height: 1.8">
        {{ policyDialog.content }}
      </div>
      <template #footer>
        <el-button type="primary" @click="policyDialog.visible = false">我知道了</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="activityDialog.visible" :title="activityDialog.title" width="760px">
      <div style="font-size: 16px; line-height: 1.8; white-space: pre-wrap">
        <div style="margin-bottom: 10px; color: #666">
          时间：{{ activityDialog.startTime || '-' }} - {{ activityDialog.endTime || '-' }}
        </div>
        <div style="margin-bottom: 10px; color: #666">地点：{{ activityDialog.location || '-' }}</div>
        <div>{{ activityDialog.content || '-' }}</div>
      </div>
      <template #footer>
        <el-button type="primary" @click="activityDialog.visible = false">我知道了</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { Document, Money, Flag, ChatDotRound } from '@element-plus/icons-vue'
import { useAuthStore } from '../../stores/auth'
import { getRetiree } from '../../api/archive'
import { pagePolicies } from '../../api/ai'
import { pageActivities } from '../../api/activity'

const router = useRouter()
const auth = useAuthStore()

const profile = ref({})
const policies = ref([])
const activities = ref([])
const loadingPolicy = ref(false)
const loadingActivity = ref(false)

const policyDialog = ref({ visible: false, title: '', content: '' })
const activityDialog = ref({ visible: false, title: '', content: '', startTime: '', endTime: '', location: '' })

const go = (path) => router.push(path)

const loadProfile = async () => {
  if (!auth.retireeId) return
  profile.value = await getRetiree(auth.retireeId)
}

const loadPolicies = async () => {
  loadingPolicy.value = true
  try {
    const data = await pagePolicies({ pageNum: 1, pageSize: 5, keyword: '', category: '', status: 1 })
    policies.value = data.records || []
  } finally {
    loadingPolicy.value = false
  }
}

const loadActivities = async () => {
  loadingActivity.value = true
  try {
    const data = await pageActivities({ pageNum: 1, pageSize: 5, keyword: '', status: 1 })
    activities.value = data.records || []
  } finally {
    loadingActivity.value = false
  }
}

const openPolicy = (p) => {
  policyDialog.value = { visible: true, title: p.title, content: p.content || '' }
}

const openActivity = (a) => {
  activityDialog.value = {
    visible: true,
    title: a.title,
    content: a.content || '',
    startTime: a.startTime,
    endTime: a.endTime,
    location: a.location
  }
}

onMounted(async () => {
  await loadProfile()
  await loadPolicies()
  await loadActivities()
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

.u-info {
  display: flex;
  justify-content: space-between;
  align-items: center;
  gap: 12px;
}

.u-hello {
  font-size: 16px;
  color: #666;
}

.u-name {
  font-size: 22px;
  font-weight: 700;
  margin-top: 6px;
}

.u-meta {
  margin-top: 8px;
  font-size: 14px;
  color: #666;
}

.u-grid {
  display: grid;
  grid-template-columns: repeat(2, minmax(0, 1fr));
  gap: 12px;
}

.u-entry {
  background: #fff;
  border-radius: 12px;
  padding: 16px;
  box-shadow: 0 4px 14px rgba(0, 0, 0, 0.06);
  cursor: pointer;
}

.u-entry-title {
  font-size: 18px;
  font-weight: 700;
  margin-top: 10px;
}

.u-entry-sub {
  font-size: 14px;
  color: #666;
  margin-top: 6px;
  line-height: 1.6;
}

.u-entry-icon {
  width: 46px;
  height: 46px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
}

.u-entry-icon.blue { background: linear-gradient(135deg, #1890ff 0%, #096dd9 100%); }
.u-entry-icon.orange { background: linear-gradient(135deg, #fa8c16 0%, #d46b08 100%); }
.u-entry-icon.green { background: linear-gradient(135deg, #52c41a 0%, #389e0d 100%); }
.u-entry-icon.purple { background: linear-gradient(135deg, #722ed1 0%, #531dab 100%); }

.u-section-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 10px;
}

.u-list-item {
  padding: 10px 8px;
  border-radius: 10px;
  cursor: pointer;
}

.u-list-item:hover {
  background: #f5f7fb;
}

.u-list-title {
  font-size: 16px;
  font-weight: 600;
  color: #333;
  line-height: 1.5;
}

.u-list-sub {
  margin-top: 4px;
  font-size: 14px;
  color: #666;
}

.u-empty {
  color: #999;
  font-size: 14px;
}
</style>
