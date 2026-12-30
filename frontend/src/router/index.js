import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'
import MainLayout from '@/layout/MainLayout.vue'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true, title: '登录' }
  },
  {
    path: '/',
    component: MainLayout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '数据看板', roles: ['ADMIN'], group: '教学运行' }
      },
      {
        path: 'base/colleges',
        name: 'CollegeList',
        component: () => import('@/views/admin/CollegeList.vue'),
        meta: { title: '学院管理', roles: ['ADMIN'], group: '基础数据' }
      },
      {
        path: 'base/majors',
        name: 'MajorList',
        component: () => import('@/views/admin/MajorList.vue'),
        meta: { title: '专业管理', roles: ['ADMIN'], group: '基础数据' }
      },
      {
        path: 'base/classes',
        name: 'ClassList',
        component: () => import('@/views/admin/ClassList.vue'),
        meta: { title: '班级管理', roles: ['ADMIN'], group: '基础数据' }
      },
      {
        path: 'base/students',
        name: 'StudentList',
        component: () => import('@/views/admin/StudentList.vue'),
        meta: { title: '学生管理', roles: ['ADMIN'], group: '基础数据' }
      },
      {
        path: 'base/teachers',
        name: 'TeacherList',
        component: () => import('@/views/admin/TeacherList.vue'),
        meta: { title: '教师管理', roles: ['ADMIN'], group: '基础数据' }
      },
      {
        path: 'base/courses',
        name: 'CourseList',
        component: () => import('@/views/admin/CourseList.vue'),
        meta: { title: '课程管理', roles: ['ADMIN'], group: '基础数据' }
      },
      {
        path: 'base/semesters',
        name: 'SemesterList',
        component: () => import('@/views/admin/SemesterList.vue'),
        meta: { title: '学期管理', roles: ['ADMIN'], group: '基础数据' }
      },
      {
        path: 'teaching/classes',
        name: 'TeachingClassList',
        component: () => import('@/views/admin/TeachingClassList.vue'),
        meta: { title: '开课管理', roles: ['ADMIN'], group: '教学运行' }
      },
      {
        path: 'teaching/audit',
        name: 'ScoreAudit',
        component: () => import('@/views/admin/ScoreAudit.vue'),
        meta: { title: '成绩审核', roles: ['ADMIN'], group: '教学运行' }
      },
      {
        path: 'stats',
        name: 'StatAnalysis',
        component: () => import('@/views/admin/StatAnalysis.vue'),
        meta: { title: '统计分析', roles: ['ADMIN'], group: '教学运行' }
      },
      {
        path: 'teacher/home',
        name: 'TeacherHome',
        component: () => import('@/views/teacher/TeacherHome.vue'),
        meta: { title: '教学首页', roles: ['TEACHER'] }
      },
      {
        path: 'teacher/scores',
        name: 'ScoreEntry',
        component: () => import('@/views/teacher/ScoreEntry.vue'),
        meta: { title: '成绩录入', roles: ['TEACHER'] }
      },
      {
        path: 'teacher/stat',
        name: 'ClassStat',
        component: () => import('@/views/teacher/ClassStat.vue'),
        meta: { title: '成绩统计', roles: ['TEACHER'] }
      },
      {
        path: 'student/scores',
        name: 'MyScores',
        component: () => import('@/views/student/MyScores.vue'),
        meta: { title: '我的成绩', roles: ['STUDENT'] }
      },
      {
        path: 'student/transcript',
        name: 'Transcript',
        component: () => import('@/views/student/Transcript.vue'),
        meta: { title: '成绩单', roles: ['STUDENT'] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心' }
      }
    ]
  },
  { path: '/:pathMatch(.*)*', redirect: '/' }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

export function homeOf(role) {
  if (role === 'ADMIN') return '/dashboard'
  if (role === 'TEACHER') return '/teacher/home'
  return '/student/scores'
}

router.beforeEach((to) => {
  const userStore = useUserStore()
  document.title = to.meta.title ? `${to.meta.title} - 大学成绩管理系统` : '大学成绩管理系统'

  if (to.meta.public) {
    if (userStore.token && to.path === '/login') return homeOf(userStore.role)
    return true
  }
  if (!userStore.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if (to.meta.roles && !to.meta.roles.includes(userStore.role)) {
    return homeOf(userStore.role)
  }
  return true
})

export default router
