import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/dashboard' },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    children: [
      { path: 'dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '仪表盘' } },
      { path: 'contests', component: () => import('@/views/Contests.vue'), meta: { title: '竞赛管理' } },
      { path: 'teams', component: () => import('@/views/Teams.vue'), meta: { title: '队伍管理' } },
      { path: 'projects', component: () => import('@/views/Projects.vue'), meta: { title: '作品管理' } },
      { path: 'submissions', component: () => import('@/views/Submissions.vue'), meta: { title: '提交管理' } },
      { path: 'judging', component: () => import('@/views/Judging.vue'), meta: { title: '评审' } },
      { path: 'judges', component: () => import('@/views/Judges.vue'), meta: { title: '评委管理' } },
      { path: 'leaderboard', component: () => import('@/views/LeaderboardAdmin.vue'), meta: { title: '排行榜 BI' } },
      { path: 'audit', component: () => import('@/views/AuditLog.vue'), meta: { title: '审计日志' } },
      { path: 'settings', component: () => import('@/views/Settings.vue'), meta: { title: '系统设置' } }
    ]
  }
]

const router = createRouter({ history: createWebHistory(), routes })
export default router
