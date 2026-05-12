import { createRouter, createWebHistory } from 'vue-router'
import { getToken, getUserInfo } from '@/utils/auth'
import NProgress from 'nprogress'
import 'nprogress/nprogress.css'

NProgress.configure({ showSpinner: false })

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/Login.vue'),
    meta: { public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/Register.vue'),
    meta: { public: true }
  },
  {
    path: '/share/:token',
    name: 'ShareAccess',
    component: () => import('@/views/ShareAccess.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('@/components/Layout.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/Dashboard.vue'),
        meta: { title: '系统首页' }
      },
      {
        path: 'workspace',
        name: 'Workspace',
        component: () => import('@/views/Workspace.vue'),
        meta: { title: '部门工作区' }
      },
      {
        path: 'file/send',
        name: 'FileSend',
        component: () => import('@/views/FileSend.vue'),
        meta: { title: '发送文件' }
      },
      {
        path: 'file/sent',
        name: 'FileSent',
        component: () => import('@/views/FileSent.vue'),
        meta: { title: '我的发送' }
      },
      {
        path: 'file/received',
        name: 'FileReceived',
        component: () => import('@/views/FileReceived.vue'),
        meta: { title: '我的接收' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/Profile.vue'),
        meta: { title: '个人中心' }
      },
      {
        path: 'admin/users',
        name: 'UserManage',
        component: () => import('@/views/UserManage.vue'),
        meta: { title: '员工管理', roles: ['BOSS'] }
      },
      {
        path: 'admin/departments',
        name: 'DepartmentManage',
        component: () => import('@/views/DepartmentManage.vue'),
        meta: { title: '部门管理', roles: ['BOSS'] }
      },
      {
        path: 'admin/transfer-monitor',
        name: 'TransferMonitor',
        component: () => import('@/views/TransferMonitor.vue'),
        meta: { title: '文件流转监控', roles: ['BOSS'] }
      },
      {
        path: 'admin/operation-logs',
        name: 'OperationLog',
        component: () => import('@/views/OperationLog.vue'),
        meta: { title: '操作日志', roles: ['BOSS'] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/NotFound.vue'),
    meta: { public: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes
})

router.beforeEach((to, from, next) => {
  NProgress.start()
  if (to.meta.public) {
    if (getToken() && (to.name === 'Login' || to.name === 'Register')) {
      next('/dashboard')
    } else {
      next()
    }
    return
  }

  if (!getToken()) {
    next('/login')
    return
  }

  const userInfo = getUserInfo()
  if (to.meta.roles && !to.meta.roles.includes(userInfo?.role)) {
    next('/dashboard')
    return
  }

  next()
})

router.afterEach(() => {
  NProgress.done()
})

export default router
