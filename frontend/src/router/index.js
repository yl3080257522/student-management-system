import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('@/layouts/MainLayout.vue'),
    redirect: '/dashboard',
    children: [
      { path: 'dashboard', name: 'Dashboard', component: () => import('@/views/Dashboard.vue'), meta: { title: '数据概览' } },
      { path: 'universities', name: 'Universities', component: () => import('@/views/Universities.vue'), meta: { title: '院校管理', roles: ['ADMIN'] } },
      { path: 'colleges', name: 'Colleges', component: () => import('@/views/Colleges.vue'), meta: { title: '学院管理', roles: ['ADMIN'] } },
      { path: 'colleges/:id', name: 'CollegeDetail', component: () => import('@/views/CollegeDetail.vue'), meta: { title: '学院详情', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'majors', name: 'Majors', component: () => import('@/views/Majors.vue'), meta: { title: '专业管理', roles: ['ADMIN'] } },
      { path: 'classes', name: 'Classes', component: () => import('@/views/Classes.vue'), meta: { title: '班级管理', roles: ['ADMIN'] } },
      { path: 'students', name: 'Students', component: () => import('@/views/Students.vue'), meta: { title: '学生管理', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'teachers', name: 'Teachers', component: () => import('@/views/Teachers.vue'), meta: { title: '教师管理', roles: ['ADMIN'] } },
      { path: 'courses', name: 'Courses', component: () => import('@/views/Courses.vue'), meta: { title: '课程管理', roles: ['ADMIN', 'TEACHER'] } },
      { path: 'scores', name: 'Scores', component: () => import('@/views/Scores.vue'), meta: { title: '成绩管理', roles: ['ADMIN', 'TEACHER', 'STUDENT'] } },
      { path: 'rankings', name: 'Rankings', component: () => import('@/views/Rankings.vue'), meta: { title: '成绩排名', roles: ['ADMIN', 'TEACHER', 'STUDENT'] } },
      { path: 'notices', name: 'Notices', component: () => import('@/views/Notices.vue'), meta: { title: '教务通知', roles: ['ADMIN', 'TEACHER', 'STUDENT'] } },
      { path: 'profile', name: 'Profile', component: () => import('@/views/Profile.vue'), meta: { title: '个人中心', roles: ['STUDENT'] } }
    ]
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  const user = useUserStore()
  if (to.meta.public) {
    if (user.isLogin && to.path === '/login') {
      next('/dashboard')
    } else {
      next()
    }
    return
  }
  if (!user.isLogin) {
    next('/login')
    return
  }
  const roles = to.meta.roles
  if (roles && !roles.includes(user.role)) {
    next('/dashboard')
    return
  }
  next()
})

export default router
