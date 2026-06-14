import Vue from 'vue'
import VueRouter from 'vue-router'

Vue.use(VueRouter)

import Layout from '@/layout/Layout.vue'

export const constantRoutes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/Login.vue'),
    hidden: true
  },
  {
    path: '/404',
    component: () => import('@/views/error/404.vue'),
    hidden: true
  },
  {
    path: '/',
    component: Layout,
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/Dashboard.vue'),
        meta: { title: '首页', icon: 'el-icon-s-home' }
      }
    ]
  }
]

export const asyncRoutes = [
  {
    path: '/client',
    component: Layout,
    redirect: '/client/dashboard',
    name: 'Client',
    meta: { title: '客户中心', icon: 'el-icon-user', roles: ['CLIENT'] },
    children: [
      {
        path: 'dashboard',
        name: 'ClientDashboard',
        component: () => import('@/views/client/Dashboard.vue'),
        meta: { title: '客户概览', icon: 'el-icon-s-data', roles: ['CLIENT'] }
      },
      {
        path: 'projects',
        name: 'ClientProjects',
        component: () => import('@/views/client/ProjectList.vue'),
        meta: { title: '项目管理', icon: 'el-icon-folder', roles: ['CLIENT'] }
      },
      {
        path: 'datasets',
        name: 'ClientDatasets',
        component: () => import('@/views/client/DatasetList.vue'),
        meta: { title: '数据集管理', icon: 'el-icon-document', roles: ['CLIENT'] }
      },
      {
        path: 'reports',
        name: 'ClientReports',
        component: () => import('@/views/client/Reports.vue'),
        meta: { title: '数据报告', icon: 'el-icon-s-marketing', roles: ['CLIENT'] }
      }
    ]
  },
  {
    path: '/admin',
    component: Layout,
    redirect: '/admin/dashboard',
    name: 'Admin',
    meta: { title: '管理中心', icon: 'el-icon-s-custom', roles: ['ADMIN'] },
    children: [
      {
        path: 'dashboard',
        name: 'AdminDashboard',
        component: () => import('@/views/admin/Dashboard.vue'),
        meta: { title: '平台概览', icon: 'el-icon-s-data', roles: ['ADMIN'] }
      },
      {
        path: 'users',
        name: 'AdminUsers',
        component: () => import('@/views/admin/UserManagement.vue'),
        meta: { title: '用户管理', icon: 'el-icon-user', roles: ['ADMIN'] }
      },
      {
        path: 'projects',
        name: 'AdminProjects',
        component: () => import('@/views/admin/ProjectManagement.vue'),
        meta: { title: '项目管理', icon: 'el-icon-folder', roles: ['ADMIN'] }
      },
      {
        path: 'tasks',
        name: 'AdminTasks',
        component: () => import('@/views/admin/TaskManagement.vue'),
        meta: { title: '任务分配', icon: 'el-icon-s-order', roles: ['ADMIN'] }
      },
      {
        path: 'statistics',
        name: 'AdminStatistics',
        component: () => import('@/views/admin/Statistics.vue'),
        meta: { title: '统计分析', icon: 'el-icon-pie-chart', roles: ['ADMIN'] }
      }
    ]
  },
  {
    path: '/annotator',
    component: Layout,
    redirect: '/annotator/dashboard',
    name: 'Annotator',
    meta: { title: '标注中心', icon: 'el-icon-edit-outline', roles: ['ANNOTATOR'] },
    children: [
      {
        path: 'dashboard',
        name: 'AnnotatorDashboard',
        component: () => import('@/views/annotator/Dashboard.vue'),
        meta: { title: '工作台', icon: 'el-icon-s-data', roles: ['ANNOTATOR'] }
      },
      {
        path: 'tasks',
        name: 'AnnotatorTasks',
        component: () => import('@/views/annotator/TaskList.vue'),
        meta: { title: '我的任务', icon: 'el-icon-s-order', roles: ['ANNOTATOR'] }
      },
      {
        path: 'workspace',
        name: 'AnnotatorWorkspace',
        component: () => import('@/views/annotator/Workspace.vue'),
        meta: { title: '标注工作台', icon: 'el-icon-edit', roles: ['ANNOTATOR'] }
      },
      {
        path: 'records',
        name: 'AnnotatorRecords',
        component: () => import('@/views/annotator/Records.vue'),
        meta: { title: '标注记录', icon: 'el-icon-notebook-2', roles: ['ANNOTATOR'] }
      }
    ]
  },
  {
    path: '/auditor',
    component: Layout,
    redirect: '/auditor/dashboard',
    name: 'Auditor',
    meta: { title: '审核中心', icon: 'el-icon-view', roles: ['AUDITOR'] },
    children: [
      {
        path: 'dashboard',
        name: 'AuditorDashboard',
        component: () => import('@/views/auditor/Dashboard.vue'),
        meta: { title: '审核概览', icon: 'el-icon-s-data', roles: ['AUDITOR'] }
      },
      {
        path: 'tasks',
        name: 'AuditorTasks',
        component: () => import('@/views/auditor/TaskList.vue'),
        meta: { title: '待审核任务', icon: 'el-icon-s-order', roles: ['AUDITOR'] }
      },
      {
        path: 'review',
        name: 'AuditorReview',
        component: () => import('@/views/auditor/Review.vue'),
        meta: { title: '审核工作台', icon: 'el-icon-check', roles: ['AUDITOR'] }
      },
      {
        path: 'records',
        name: 'AuditorRecords',
        component: () => import('@/views/auditor/Records.vue'),
        meta: { title: '审核记录', icon: 'el-icon-notebook-2', roles: ['AUDITOR'] }
      }
    ]
  },
  { path: '*', redirect: '/404', hidden: true }
]

const createRouter = () => new VueRouter({
  mode: 'history',
  scrollBehavior: () => ({ y: 0 }),
  routes: constantRoutes
})

const router = createRouter()

export function resetRouter() {
  const newRouter = createRouter()
  router.matcher = newRouter.matcher
}

export default router
