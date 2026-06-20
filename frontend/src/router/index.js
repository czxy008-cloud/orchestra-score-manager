import { createRouter, createWebHistory } from 'vue-router'

const routes = [
  {
    path: '/',
    redirect: '/scores'
  },
  {
    path: '/scores',
    name: 'ScoreList',
    component: () => import('@/views/score/ScoreList.vue'),
    meta: { title: '乐谱管理' }
  },
  {
    path: '/scores/:id',
    name: 'ScoreDetail',
    component: () => import('@/views/score/ScoreDetail.vue'),
    meta: { title: '乐谱详情' }
  },
  {
    path: '/schedules',
    name: 'ScheduleList',
    component: () => import('@/views/schedule/ScheduleList.vue'),
    meta: { title: '排练日程' }
  },
  {
    path: '/viewer',
    name: 'ScoreViewer',
    component: () => import('@/views/viewer/ScoreViewer.vue'),
    meta: { title: '乐谱阅览' }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  document.title = (to.meta?.title ? to.meta.title + ' - ' : '') + '交响乐团乐谱管理系统'
  next()
})

export default router
