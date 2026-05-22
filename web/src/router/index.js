import { createRouter, createWebHistory } from 'vue-router'
import { useAuthStore } from '../stores/auth'

import Layout from '../views/layout/Layout.vue'

const routes = [
  { path: '/login', name: 'Login', component: () => import('../views/Login.vue') },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', meta: { title: '首页Dashboard' }, component: () => import('../views/Dashboard.vue') },
      { path: 'system/users', name: 'UserManage', meta: { title: '用户管理', perm: 'sys:user:query' }, component: () => import('../views/system/UserManage.vue') },
      { path: 'archive/retirees', name: 'RetireeManage', meta: { title: '档案管理' }, component: () => import('../views/archive/RetireeManage.vue') },
      { path: 'archive/families', name: 'FamilyManage', meta: { title: '家属管理' }, component: () => import('../views/archive/FamilyManage.vue') },
      { path: 'salary/manage', name: 'SalaryManage', meta: { title: '待遇核算管理' }, component: () => import('../views/salary/SalaryManage.vue') },
      { path: 'activity/manage', name: 'ActivityManage', meta: { title: '活动管理' }, component: () => import('../views/activity/ActivityManage.vue') },
      { path: 'ai/policy', name: 'PolicyManage', meta: { title: '政策知识库' }, component: () => import('../views/ai/PolicyManage.vue') },
      { path: 'ai/consult', name: 'AiConsult', meta: { title: 'AI政策咨询' }, component: () => import('../views/ai/AiConsult.vue') },
      { path: 'ai/assistant', name: 'AiAssistant', meta: { title: '智能助手' }, component: () => import('../views/ai/AssistantChat.vue') },
      { path: '403', name: 'Forbidden', meta: { title: '无权限' }, component: () => import('../views/Forbidden.vue') }
    ]
  },
  {
    path: '/u',
    component: () => import('../views/user/UserLayout.vue'),
    redirect: '/u/home',
    children: [
      { path: 'home', name: 'UserHome', meta: { title: '用户端首页' }, component: () => import('../views/user/UserHome.vue') },
      { path: 'archive', name: 'UserArchive', meta: { title: '我的档案' }, component: () => import('../views/user/UserArchive.vue') },
      { path: 'benefits', name: 'UserBenefits', meta: { title: '我的待遇' }, component: () => import('../views/user/UserBenefits.vue') },
      { path: 'activities', name: 'UserActivities', meta: { title: '活动报名' }, component: () => import('../views/user/UserActivities.vue') },
      { path: 'policy', name: 'UserPolicy', meta: { title: '政策咨询' }, component: () => import('../views/user/UserPolicyChat.vue') }
    ]
  },
  { path: '/:pathMatch(.*)*', name: 'NotFound', component: () => import('../views/NotFound.vue') }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach(async (to) => {
  const auth = useAuthStore()
  if (to.path === '/login') {
    if (auth.token) {
      const isUserOnly = auth.roles?.includes('USER') && !auth.roles?.includes('ADMIN')
      return isUserOnly ? '/u/home' : '/'
    }
    return true
  }
  if (!auth.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (!auth.loaded) {
    try {
      await auth.fetchMe()
    } catch (e) {
      auth.logout()
      return { path: '/login' }
    }
  }
  const perm = to.meta?.perm
  if (perm && !auth.hasPerm(perm)) {
    return { path: '/403' }
  }

  const isUserOnly = auth.roles?.includes('USER') && !auth.roles?.includes('ADMIN')
  if (isUserOnly && !to.path.startsWith('/u')) {
    return { path: '/u/home' }
  }
  return true
})

export default router
