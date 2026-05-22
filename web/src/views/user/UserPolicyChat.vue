<template>
  <div class="u-chat">
    <div class="u-left">
      <el-card shadow="hover" class="u-left-card">
        <div class="u-left-title">常见问题</div>
        <div class="u-faq">
          <div v-for="q in faqs" :key="q" class="u-faq-item" @click="quickAsk(q)">
            {{ q }}
          </div>
        </div>
      </el-card>

      <el-card shadow="hover" class="u-left-card" style="margin-top: 12px">
        <div class="u-left-title">历史咨询</div>
        <el-skeleton :loading="loadingLogs" animated>
          <div v-if="logs.length === 0" class="u-empty">暂无记录</div>
          <div v-for="l in logs" :key="l.id" class="u-log-item" @click="quickAsk(l.question)">
            <div class="u-log-q">{{ l.question }}</div>
            <div class="u-log-t">{{ l.createTime || '-' }}</div>
          </div>
        </el-skeleton>
      </el-card>
    </div>

    <div class="u-right">
      <el-card shadow="hover" class="u-right-card">
        <div class="u-right-header">
          <div class="u-right-title">政策智能咨询</div>
          <el-button size="large" @click="reloadLogs">刷新历史</el-button>
        </div>

        <div ref="scrollRef" class="u-msgs">
          <div v-for="(m, idx) in messages" :key="idx" class="u-msg" :class="{ me: m.role === 'user' }">
            <div class="u-bubble">
              <div class="u-text">{{ m.content }}</div>
              <div v-if="m.meta" class="u-meta">
                <div>命中文档：{{ m.meta.hitDocCode || '-' }}</div>
                <div>置信度：{{ m.meta.confidence ?? '-' }}</div>
              </div>
            </div>
          </div>
        </div>

        <div class="u-input">
          <el-input
            v-model="input"
            size="large"
            type="textarea"
            :rows="2"
            placeholder="请输入政策咨询问题，例如：医疗报销比例怎么调整？"
            @keyup.enter="onEnter"
          />
          <el-button size="large" type="primary" :loading="asking" @click="send">发送</el-button>
        </div>
      </el-card>
    </div>
  </div>
</template>

<script setup>
import { nextTick, onMounted, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '../../stores/auth'
import { ask, pageQaLogs } from '../../api/ai'

const auth = useAuthStore()

const faqs = ref([
  '特殊工种提前退休政策是什么？',
  '离退休人员医疗报销比例怎么调整？',
  '高龄津贴有哪些标准？',
  '活动报名后如何签到？'
])

const input = ref('')
const asking = ref(false)
const messages = ref([
  { role: 'ai', content: '你好！我可以为你解读离退休相关政策。你可以直接问我问题。' }
])

const logs = ref([])
const loadingLogs = ref(false)
const scrollRef = ref(null)

const scrollToBottom = async () => {
  await nextTick()
  if (!scrollRef.value) return
  scrollRef.value.scrollTop = scrollRef.value.scrollHeight
}

const reloadLogs = async () => {
  loadingLogs.value = true
  try {
    const data = await pageQaLogs({ pageNum: 1, pageSize: 10, userId: auth.userId })
    logs.value = data.records || []
  } finally {
    loadingLogs.value = false
  }
}

const quickAsk = (q) => {
  input.value = q
  send()
}

const send = async () => {
  const q = input.value.trim()
  if (!q) {
    ElMessage.error('请输入问题')
    return
  }
  input.value = ''
  messages.value.push({ role: 'user', content: q })
  asking.value = true
  try {
    const data = await ask(q)
    messages.value.push({
      role: 'ai',
      content: data.answer || '未获取到回答',
      meta: { hitDocCode: data.hitDocCode, confidence: data.confidence }
    })
    await reloadLogs()
  } finally {
    asking.value = false
    await scrollToBottom()
  }
}

const onEnter = (e) => {
  if (e.shiftKey) return
  e.preventDefault()
  send()
}

onMounted(async () => {
  await reloadLogs()
  await scrollToBottom()
})
</script>

<style scoped>
.u-chat {
  display: grid;
  grid-template-columns: 320px 1fr;
  gap: 12px;
}

.u-left-card :deep(.el-card__body),
.u-right-card :deep(.el-card__body) {
  padding: 14px 14px;
}

.u-left-title {
  font-size: 18px;
  font-weight: 700;
  margin-bottom: 10px;
}

.u-faq {
  display: flex;
  flex-direction: column;
  gap: 10px;
}

.u-faq-item {
  background: #f5f7fb;
  border: 1px solid #eef0f3;
  border-radius: 12px;
  padding: 12px;
  cursor: pointer;
  font-size: 16px;
  line-height: 1.6;
}

.u-log-item {
  padding: 10px 8px;
  border-radius: 12px;
  cursor: pointer;
}

.u-log-item:hover {
  background: #f5f7fb;
}

.u-log-q {
  font-size: 15px;
  font-weight: 600;
  line-height: 1.6;
  color: #333;
}

.u-log-t {
  margin-top: 4px;
  color: #666;
  font-size: 12px;
}

.u-right-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 10px;
  gap: 10px;
}

.u-right-title {
  font-size: 18px;
  font-weight: 700;
}

.u-msgs {
  height: calc(100vh - 64px - 92px - 90px);
  overflow: auto;
  padding: 8px 6px;
  background: #fafbfe;
  border: 1px solid #eef0f3;
  border-radius: 12px;
}

.u-msg {
  display: flex;
  margin: 10px 0;
}

.u-msg.me {
  justify-content: flex-end;
}

.u-bubble {
  max-width: 78%;
  padding: 12px 14px;
  border-radius: 14px;
  background: #fff;
  border: 1px solid #eef0f3;
  font-size: 16px;
  line-height: 1.8;
}

.u-msg.me .u-bubble {
  background: rgba(24, 144, 255, 0.1);
  border-color: rgba(24, 144, 255, 0.25);
}

.u-meta {
  margin-top: 8px;
  font-size: 13px;
  color: #666;
  line-height: 1.6;
}

.u-input {
  margin-top: 10px;
  display: grid;
  grid-template-columns: 1fr 120px;
  gap: 10px;
  align-items: center;
}

.u-empty {
  color: #999;
  font-size: 14px;
}

@media (max-width: 960px) {
  .u-chat {
    grid-template-columns: 1fr;
  }
  .u-msgs {
    height: 420px;
  }
}
</style>
