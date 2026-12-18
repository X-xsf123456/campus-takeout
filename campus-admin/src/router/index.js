import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/store/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('@/layout/index.vue'),
    redirect: '/dashboard',
    children: [
      {
        path: 'dashboard',
        name: 'Dashboard',
        component: () => import('@/views/dashboard/index.vue'),
        meta: { title: '数据概览', roles: [1, 2] }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('@/views/order/index.vue'),
        meta: { title: '订单管理', roles: [1, 2] }
      },
      {
        path: 'messages',
        name: 'Messages',
        component: () => import('@/views/chat/index.vue'),
        meta: { title: '消息中心', roles: [1, 2, 3] }
      },
      {
        path: 'merchants',
        name: 'Merchants',
        component: () => import('@/views/merchant/index.vue'),
        meta: { title: '商家管理', roles: [1] }
      },
      {
        path: 'employees',
        name: 'Employees',
        component: () => import('@/views/employee/index.vue'),
        meta: { title: '员工管理', roles: [1] }
      },
      {
        path: 'users',
        name: 'Users',
        component: () => import('@/views/user/index.vue'),
        meta: { title: '用户管理', roles: [1] }
      },
      {
        path: 'categories',
        name: 'Categories',
        component: () => import('@/views/category/index.vue'),
        meta: { title: '分类管理', roles: [1] }
      },
      {
        path: 'dishes',
        name: 'Dishes',
        component: () => import('@/views/dish/index.vue'),
        meta: { title: '菜品管理', roles: [1, 2] }
      },
      {
        path: 'setmeals',
        name: 'Setmeals',
        component: () => import('@/views/setmeal/index.vue'),
        meta: { title: '套餐管理', roles: [1, 2] }
      },
      {
        path: 'coupons',
        name: 'Coupons',
        component: () => import('@/views/coupon/index.vue'),
        meta: { title: '优惠券管理', roles: [1] }
      },
      {
        path: 'reviews',
        name: 'Reviews',
        component: () => import('@/views/review/index.vue'),
        meta: { title: '评价管理', roles: [1, 2] }
      },
      {
        path: 'stock',
        name: 'Stock',
        component: () => import('@/views/stock/index.vue'),
        meta: { title: '库存预警', roles: [1, 2] }
      },
      {
        path: 'statistics',
        name: 'Statistics',
        component: () => import('@/views/statistics/index.vue'),
        meta: { title: '数据统计', roles: [1] }
      },
      {
        path: 'rider',
        name: 'Rider',
        component: () => import('@/views/rider/index.vue'),
        meta: { title: '配送工作台', roles: [3] }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { title: '个人中心', roles: [1, 2, 3] }
      }
    ]
  },
  {
    path: '/:pathMatch(.*)*',
    name: 'NotFound',
    component: () => import('@/views/404.vue'),
    meta: { public: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const store = useUserStore()
  if (to.meta.public) {
    return true
  }
  if (!store.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  const roles = to.meta.roles
  if (roles && !roles.includes(store.role)) {
    const fallback = store.role === 3 ? '/rider' : '/dashboard'
    return fallback === to.path ? true : fallback
  }
  return true
})

export default router
