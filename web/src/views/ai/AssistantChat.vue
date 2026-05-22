<template>
  <div style="height: calc(100vh - 120px); display: flex; gap: 12px">
    <el-card style="flex: 1; display: flex; flex-direction: column">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <div style="font-weight: 600">智能助手</div>
          <div style="display: flex; gap: 8px">
            <el-button link type="primary" @click="clear">清空</el-button>
          </div>
        </div>
      </template>

      <el-scrollbar ref="scrollRef" style="flex: 1; padding-right: 6px">
        <div style="display: flex; flex-direction: column; gap: 10px; padding: 6px">
          <div v-for="m in messages" :key="m.id" :style="rowStyle(m.role)">
            <div :style="bubbleStyle(m.role)">
              <div style="white-space: pre-wrap; line-height: 1.7">{{ m.content }}</div>
              <div style="margin-top: 6px; font-size: 12px; color: rgba(0,0,0,0.45)">{{ m.time }}</div>
            </div>
          </div>
          <div v-if="loading" style="display: flex; justify-content: flex-start">
            <div :style="bubbleStyle('assistant')">
              <el-skeleton :rows="2" animated />
            </div>
          </div>
        </div>
      </el-scrollbar>

      <div style="margin-top: 12px; display: flex; gap: 8px">
        <el-input
          v-model="input"
          type="textarea"
          :rows="2"
          placeholder="输入消息：支持档案查询（姓名/职工编号/身份证号）或普通咨询"
          @keydown.enter.exact.prevent="send"
        />
        <el-button type="primary" :loading="loading" style="width: 120px" @click="send">发送</el-button>
      </div>
    </el-card>

    <el-card style="width: 360px">
      <template #header>
        <div style="display: flex; justify-content: space-between; align-items: center">
          <div style="font-weight: 600">配置</div>
          <el-button link type="primary" @click="loadConfig">刷新</el-button>
        </div>
      </template>
      <el-descriptions :column="1" size="small" border>
        <el-descriptions-item label="Base URL">{{ config.baseUrl || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Path">{{ config.chatPath || '-' }}</el-descriptions-item>
        <el-descriptions-item label="Model">{{ config.model || '-' }}</el-descriptions-item>
        <el-descriptions-item label="API Key">{{ config.apiKeyPresent ? '已配置' : '未配置' }}</el-descriptions-item>
        <el-descriptions-item label="Key Tail4">{{ config.apiKeyTail4 || '-' }}</el-descriptions-item>
      </el-descriptions>
      <div style="margin-top: 10px; display: flex; gap: 8px">
        <el-button type="primary" plain @click="openConfig">设置Key/模型</el-button>
      </div>

      <el-divider />
      <div style="display: flex; flex-direction: column; gap: 10px">
        <el-tag>查询档案 张三</el-tag>
        <el-tag>查询档案 110101199001011234</el-tag>
        <el-tag>特殊岗位待遇核算规则怎么设置？</el-tag>
        <el-tag>如何进行活动报名与签到？</el-tag>
      </div>
      <div style="margin-top: 14px; font-size: 12px; color: #666; line-height: 1.6">
        档案查询会直接从数据库返回匹配结果；其他问题会调用配置的大模型接口。
      </div>
    </el-card>
  </div>

  <el-dialog v-model="cfgDialog.visible" title="智能助手配置" width="560px">
    <el-form :model="cfgForm" label-width="120px">
      <el-form-item label="API Key">
        <el-input v-model="cfgForm.apiKey" placeholder="火山方舟/大模型API Key" show-password />
      </el-form-item>
      <el-form-item label="Model">
        <el-input v-model="cfgForm.model" placeholder="例如 ep-xxxx 或 doubao-xxx" />
      </el-form-item>
    </el-form>
    <template #footer>
      <el-button @click="cfgDialog.visible = false">取消</el-button>
      <el-button type="primary" :loading="cfgDialog.saving" @click="saveConfig">保存</el-button>
    </template>
  </el-dialog>
</template>

<script setup>
import { nextTick, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { assistantChat, getAssistantConfig, setAssistantApiKey, setAssistantModel } from '../../api/ai'

const input = ref('')
const loading = ref(false)
const scrollRef = ref()
const messages = ref([])
const config = reactive({
  baseUrl: '',
  chatPath: '',
  model: '',
  apiKeyPresent: false,
  apiKeyTail4: ''
})
const cfgDialog = reactive({ visible: false, saving: false })
const cfgForm = reactive({ apiKey: '', model: '' })

const nowText = () => {
  const d = new Date()
  const pad = (n) => String(n).padStart(2, '0')
  return `${d.getFullYear()}-${pad(d.getMonth() + 1)}-${pad(d.getDate())} ${pad(d.getHours())}:${pad(d.getMinutes())}:${pad(d.getSeconds())}`
}

const rowStyle = (role) => ({
  display: 'flex',
  justifyContent: role === 'user' ? 'flex-end' : 'flex-start'
})

const bubbleStyle = (role) => ({
  maxWidth: '76%',
  padding: '10px 12px',
  borderRadius: '10px',
  background: role === 'user' ? '#409EFF' : '#FFFFFF',
  color: role === 'user' ? '#FFFFFF' : '#222222',
  boxShadow: '0 2px 10px rgba(0,0,0,0.06)',
  border: role === 'user' ? '1px solid rgba(64,158,255,0.35)' : '1px solid rgba(0,0,0,0.06)'
})

const scrollToBottom = async () => {
  await nextTick()
  const el = scrollRef.value?.wrapRef
  if (el) el.scrollTop = el.scrollHeight
}

const pushMsg = (role, content) => {
  messages.value.push({
    id: `${Date.now()}_${Math.random()}`,
    role,
    content,
    time: nowText()
  })
}

const send = async () => {
  const text = (input.value || '').trim()
  if (!text) {
    ElMessage.warning('请输入消息')
    return
  }
  pushMsg('user', text)
  input.value = ''
  await scrollToBottom()

  loading.value = true
  try {
    const data = await assistantChat(text)
    pushMsg('assistant', data?.reply || '')
    await scrollToBottom()
  } finally {
    loading.value = false
  }
}

const clear = () => {
  messages.value = []
}

const loadConfig = async () => {
  const data = await getAssistantConfig()
  config.baseUrl = data?.baseUrl || ''
  config.chatPath = data?.chatPath || ''
  config.model = data?.model || ''
  config.apiKeyPresent = !!data?.apiKeyPresent
  config.apiKeyTail4 = data?.apiKeyTail4 || ''
}

const openConfig = () => {
  cfgForm.apiKey = ''
  cfgForm.model = config.model || ''
  cfgDialog.visible = true
}

const saveConfig = async () => {
  cfgDialog.saving = true
  try {
    if (cfgForm.apiKey && cfgForm.apiKey.trim()) {
      await setAssistantApiKey(cfgForm.apiKey.trim())
    }
    if (cfgForm.model && cfgForm.model.trim()) {
      await setAssistantModel(cfgForm.model.trim())
    }
    ElMessage.success('已保存')
    cfgDialog.visible = false
    await loadConfig()
  } finally {
    cfgDialog.saving = false
  }
}

onMounted(() => {
  pushMsg('assistant', '你好，我是智能助手。你可以直接输入“查询档案 + 姓名/职工编号/身份证号”，或者提问政策/系统使用问题。')
  loadConfig()
})
</script>
