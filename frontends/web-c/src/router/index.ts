import { createRouter, createWebHistory, RouteRecordRaw } from 'vue-router'

const routes: RouteRecordRaw[] = [
  { path: '/', redirect: '/home' },
  { path: '/login', component: () => import('@/views/Login.vue'), meta: { public: true } },
  { path: '/home', component: () => import('@/views/Home.vue'), meta: { public: true } },
  { path: '/contests', component: () => import('@/views/ContestList.vue'), meta: { public: true } },
  { path: '/contests/:id', component: () => import('@/views/ContestDetail.vue'), meta: { public: true } },
  { path: '/register/:contestId', component: () => import('@/views/Register.vue') },
  { path: '/team/create', component: () => import('@/views/CreateTeam.vue') },
  { path: '/project/upload', component: () => import('@/views/UploadProject.vue') },
  { path: '/submissions', component: () => import('@/views/MySubmissions.vue') },
  { path: '/leaderboard', component: () => import('@/views/Leaderboard.vue'), meta: { public: true } },
  { path: '/judging', component: () => import('@/views/Judging.vue') },
  { path: '/user/profile', component: () => import('@/views/Profile.vue') },
  { path: '/:pathMatch(.*)*', component: () => import('@/views/NotFound.vue'), meta: { public: true } }
]

const router = createRouter({ history: createWebHistory(), routes })

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('token')
  if (to.meta.public) return next()
  if (!token) return next({ path: '/login', query: { redirect: to.fullPath } })
  next()
})

export default router
