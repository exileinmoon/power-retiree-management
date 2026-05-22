<template>
  <div class="u-container">
    <div class="u-header">
      <div class="u-header-left">
        <div class="u-title">离退休职工服务</div>
        <div class="u-subtitle">你好，{{ auth.realName || auth.username }}</div>
      </div>
      <el-dropdown trigger="click">
        <span class="u-user">
          <el-avatar :size="36" class="u-avatar">{{ (auth.realName || auth.username || 'U').charAt(0).toUpperCase() }}</el-avatar>
          <el-icon><ArrowDown /></el-icon>
        </span>
        <template #dropdown>
          <el-dropdown-menu>
            <el-dropdown-item @click="onLogout">退出登录</el-dropdown-item>
          </el-dropdown-menu>
        </template>
      </el-dropdown>
    </div>

    <div class="u-main">
      <router-view />
    </div>

    <div class="u-tabbar">
      <div class="u-tab" :class="{ active: isActive('/u/home') }" @click="go('/u/home')">
        <el-icon :size="22"><House /></el-icon>
        <div>首页</div>
      </div>
      <div class="u-tab" :class="{ active: isActive('/u/archive') }" @click="go('/u/archive')">
        <el-icon :size="22"><Document /></el-icon>
        <div>我的档案</div>
      </div>
      <div class="u-tab" :class="{ active: isActive('/u/benefits') }" @click="go('/u/benefits')">
        <el-icon :size="22"><Money /></el-icon>
        <div>我的待遇</div>
      </div>
      <div class="u-tab" :class="{ active: isActive('/u/activities') }" @click="go('/u/activities')">
        <el-icon :size="22"><Flag /></el-icon>
        <div>活动报名</div>
      </div>
      <div class="u-tab" :class="{ active: isActive('/u/policy') }" @click="go('/u/policy')">
        <el-icon :size="22"><ChatDotRound /></el-icon>
        <div>政策咨询</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { ArrowDown, House, Document, Money, Flag, ChatDotRound } from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const isActive = (path) => route.path === path

const go = (path) => {
  if (route.path === path) return
  router.push(path)
}

const onLogout = () => {
  auth.logout()
  router.replace('/login')
}
</script>

<style scoped>
.u-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
  background: #f5f7fb;
}

.u-header {
  height: 64px;
  background: linear-gradient(135deg, #1890ff 0%, #36cfc9 100%);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 16px;
  box-shadow: 0 2px 10px rgba(24, 144, 255, 0.25);
}

.u-title {
  font-size: 18px;
  font-weight: 600;
  line-height: 20px;
}

.u-subtitle {
  font-size: 14px;
  opacity: 0.95;
  margin-top: 4px;
}

.u-user {
  display: flex;
  align-items: center;
  gap: 8px;
  cursor: pointer;
  user-select: none;
}

.u-avatar {
  background: rgba(255, 255, 255, 0.25);
  color: #fff;
  border: 1px solid rgba(255, 255, 255, 0.35);
}

.u-main {
  flex: 1;
  overflow: auto;
  padding: 16px;
  padding-bottom: 92px;
}

.u-tabbar {
  height: 76px;
  background: #fff;
  border-top: 1px solid #eef0f3;
  display: flex;
  justify-content: space-around;
  align-items: center;
  position: fixed;
  left: 0;
  right: 0;
  bottom: 0;
  z-index: 100;
}

.u-tab {
  width: 20%;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  gap: 6px;
  font-size: 14px;
  color: #666;
}

.u-tab.active {
  color: #1890ff;
  font-weight: 600;
}
</style>
