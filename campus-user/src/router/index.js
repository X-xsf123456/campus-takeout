import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const routes = [
  {
    path: '/login',
    name: 'Login',
    component: () => import('@/views/login/index.vue'),
    meta: { public: true }
  },
  {
    path: '/register',
    name: 'Register',
    component: () => import('@/views/register/index.vue'),
    meta: { public: true }
  },
  {
    path: '/forgot',
    name: 'ForgotPassword',
    component: () => import('@/views/forgot/index.vue'),
    meta: { public: true }
  },
  {
    path: '/',
    component: () => import('@/components/TabLayout.vue'),
    redirect: '/home',
    children: [
      {
        path: 'home',
        name: 'Home',
        component: () => import('@/views/home/index.vue'),
        meta: { public: true, title: '首页' }
      },
      {
        path: 'orders',
        name: 'Orders',
        component: () => import('@/views/orders/index.vue'),
        meta: { auth: true, title: '订单' }
      },
      {
        path: 'coupons',
        name: 'Coupons',
        component: () => import('@/views/coupons/index.vue'),
        meta: { auth: true, title: '优惠券' }
      },
      {
        path: 'messages',
        name: 'Messages',
        component: () => import('@/views/messages/index.vue'),
        meta: { auth: true, title: '消息' }
      },
      {
        path: 'profile',
        name: 'Profile',
        component: () => import('@/views/profile/index.vue'),
        meta: { public: true, title: '我的' }
      }
    ]
  },
  {
    path: '/merchant/:id',
    name: 'Merchant',
    component: () => import('@/views/merchant/index.vue'),
    meta: { public: true }
  },
  {
    path: '/cart',
    name: 'Cart',
    component: () => import('@/views/cart/index.vue'),
    meta: { auth: true }
  },
  {
    path: '/checkout',
    name: 'Checkout',
    component: () => import('@/views/checkout/index.vue'),
    meta: { auth: true }
  },
  {
    path: '/order/:id',
    name: 'OrderDetail',
    component: () => import('@/views/orderDetail/index.vue'),
    meta: { auth: true }
  },
  {
    path: '/chat/:orderId',
    name: 'Chat',
    component: () => import('@/views/chat/index.vue'),
    meta: { auth: true }
  },
  {
    path: '/review/:orderId',
    name: 'Review',
    component: () => import('@/views/review/index.vue'),
    meta: { auth: true }
  },
  {
    path: '/address',
    name: 'Address',
    component: () => import('@/views/address/index.vue'),
    meta: { auth: true }
  },
  {
    path: '/address/edit',
    name: 'AddressEdit',
    component: () => import('@/views/address/edit.vue'),
    meta: { auth: true }
  }
]

const router = createRouter({
  history: createWebHistory(),
  routes,
  scrollBehavior: () => ({ top: 0 })
})

router.beforeEach((to) => {
  const store = useUserStore()
  if (to.meta.auth && !store.token) {
    return { path: '/login', query: { redirect: to.fullPath } }
  }
  if ((to.path === '/login' || to.path === '/register') && store.token) {
    return '/home'
  }
  return true
})

export default router
