<template>
  <el-container style="height: 100vh">
    <el-aside width="240px" class="sys-aside">
      <div class="logo-box">
        <el-icon :size="24" color="#fff" style="margin-right: 10px"><UserFilled /></el-icon>
        <span>离退休管理系统</span>
      </div>
      <el-menu 
        :default-active="active" 
        router
        background-color="#001529"
        text-color="rgba(255, 255, 255, 0.65)"
        active-text-color="#fff"
        class="sys-menu"
      >
        <el-menu-item index="/dashboard">
          <el-icon><DataBoard /></el-icon>
          <span>首页 Dashboard</span>
        </el-menu-item>
        <el-menu-item v-if="has('sys:user:query')" index="/system/users">
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </el-menu-item>
        <el-menu-item index="/archive/retirees">
          <el-icon><Document /></el-icon>
          <span>档案管理</span>
        </el-menu-item>
        <el-menu-item index="/archive/families">
          <el-icon><Connection /></el-icon>
          <span>家属管理</span>
        </el-menu-item>
        <el-menu-item index="/salary/manage">
          <el-icon><Money /></el-icon>
          <span>待遇核算管理</span>
        </el-menu-item>
        <el-menu-item index="/activity/manage">
          <el-icon><Flag /></el-icon>
          <span>活动管理</span>
        </el-menu-item>
        <el-sub-menu index="ai">
          <template #title>
            <el-icon><Service /></el-icon>
            <span>AI政策咨询</span>
          </template>
          <el-menu-item index="/ai/policy">
            <el-icon><Reading /></el-icon>
            <span>政策知识库</span>
          </el-menu-item>
          <el-menu-item index="/ai/consult">
            <el-icon><ChatDotRound /></el-icon>
            <span>智能问答</span>
          </el-menu-item>
          <el-menu-item index="/ai/assistant">
            <el-icon><Monitor /></el-icon>
            <span>智能助手</span>
          </el-menu-item>
        </el-sub-menu>
      </el-menu>
    </el-aside>
    <el-container>
      <el-header class="sys-header">
        <div class="header-left">
          <el-breadcrumb separator="/">
            <el-breadcrumb-item :to="{ path: '/' }">首页</el-breadcrumb-item>
            <el-breadcrumb-item>{{ currentRouteName }}</el-breadcrumb-item>
          </el-breadcrumb>
        </div>
        <div class="header-right">
          <el-dropdown trigger="click">
            <span class="user-dropdown">
              <el-avatar :size="32" class="user-avatar">{{ auth.username.charAt(0).toUpperCase() }}</el-avatar>
              <span class="username">{{ auth.username }}</span>
              <el-icon><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="onLogout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main class="sys-main">
        <router-view :key="route.fullPath" />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useAuthStore } from '../../stores/auth'
import { 
  DataBoard, User, Document, Connection, Money, Flag, Service, 
  Reading, ChatDotRound, Monitor, UserFilled, ArrowDown 
} from '@element-plus/icons-vue'

const route = useRoute()
const router = useRouter()
const auth = useAuthStore()

const active = computed(() => route.path)

const currentRouteName = computed(() => {
  const map = {
    '/dashboard': 'Dashboard',
    '/system/users': '用户管理',
    '/archive/retirees': '档案管理',
    '/archive/families': '家属管理',
    '/salary/manage': '待遇核算管理',
    '/activity/manage': '活动管理',
    '/ai/policy': '政策知识库',
    '/ai/consult': '智能问答',
    '/ai/assistant': '智能助手'
  }
  return map[route.path] || ''
})

const has = (perm) => auth.hasPerm(perm)

const onLogout = () => {
  auth.logout()
  router.replace('/login')
}
</script>

<style scoped>
.sys-aside {
  background-color: #001529;
  box-shadow: 2px 0 6px rgba(0,21,41,.35);
  z-index: 10;
  display: flex;
  flex-direction: column;
}

.logo-box {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  font-size: 18px;
  font-weight: 600;
  background-color: #002140;
}

.sys-menu {
  border-right: none;
  flex: 1;
}

.sys-menu :deep(.el-menu-item.is-active) {
  background-color: #1890ff !important;
}

.sys-header {
  height: 60px;
  background: #fff;
  box-shadow: 0 1px 4px rgba(0,21,41,.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 0 20px;
  z-index: 9;
}

.user-dropdown {
  display: flex;
  align-items: center;
  cursor: pointer;
  padding: 0 10px;
  height: 60px;
  transition: background 0.3s;
}

.user-dropdown:hover {
  background: #f5f5f5;
}

.user-avatar {
  background: #1890ff;
  color: #fff;
  margin-right: 8px;
}

.username {
  font-size: 14px;
  color: #333;
  margin-right: 4px;
}

.sys-main {
  background: #f0f2f5;
  padding: 20px;
}

/* 页面切换动画 */
.fade-transform-leave-active,
.fade-transform-enter-active {
  transition: all 0.3s;
}
.fade-transform-enter-from {
  opacity: 0;
  transform: translateX(-20px);
}
.fade-transform-leave-to {
  opacity: 0;
  transform: translateX(20px);
}
</style>
