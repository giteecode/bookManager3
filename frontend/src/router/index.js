import { createRouter, createWebHistory } from 'vue-router'
import { useUserStore } from '@/stores/user'

const router = createRouter({
  history: createWebHistory(),
  routes: [
    {
      path: '/',
      redirect: '/user/home',
    },
    {
      path: '/login',
      name: 'Login',
      component: () => import('@/views/Login.vue'),
    },
    {
      path: '/register',
      name: 'Register',
      component: () => import('@/views/Register.vue'),
    },
    {
      path: '/user',
      component: () => import('@/layouts/UserLayout.vue'),
      children: [
        {
          path: 'home',
          name: 'UserHome',
          component: () => import('@/views/user/Home.vue'),
        },
        {
          path: 'books',
          name: 'BookList',
          component: () => import('@/views/user/BookList.vue'),
        },
        {
          path: 'books/:id',
          name: 'BookDetail',
          component: () => import('@/views/user/BookDetail.vue'),
        },
        {
          path: 'profile',
          name: 'UserProfile',
          component: () => import('@/views/user/Profile.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'borrows',
          name: 'MyBorrows',
          component: () => import('@/views/user/MyBorrows.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'reservations',
          name: 'MyReservations',
          component: () => import('@/views/user/MyReservations.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'ai-chat',
          name: 'AiChat',
          component: () => import('@/views/user/AiChat.vue'),
          meta: { requiresAuth: true },
        },
        {
          path: 'notification',
          name: 'Notification',
          component: () => import('@/views/user/Notification.vue'),
          meta: { requiresAuth: true },
        },
      ],
    },
    {
      path: '/admin',
      component: () => import('@/layouts/AdminLayout.vue'),
      meta: { requiresAuth: true, requiresAdmin: true },
      children: [
        {
          path: 'dashboard',
          name: 'Dashboard',
          component: () => import('@/views/admin/Dashboard.vue'),
        },
        {
          path: 'users',
          name: 'UserManagement',
          component: () => import('@/views/admin/UserManagement.vue'),
        },
        {
          path: 'books',
          name: 'BookManagement',
          component: () => import('@/views/admin/BookManagement.vue'),
        },
        {
          path: 'categories',
          name: 'CategoryManagement',
          component: () => import('@/views/admin/CategoryManagement.vue'),
        },
        {
          path: 'borrows',
          name: 'BorrowManagement',
          component: () => import('@/views/admin/BorrowManagement.vue'),
        },
        {
          path: 'reservations',
          name: 'ReservationManagement',
          component: () => import('@/views/admin/ReservationManagement.vue'),
        },
        {
          path: 'comments',
          name: 'CommentManagement',
          component: () => import('@/views/admin/CommentManagement.vue'),
        },
      ],
    },
  ],
})

router.beforeEach((to, from, next) => {
  const userStore = useUserStore()

  if (to.meta.requiresAuth && !userStore.token) {
    next('/login')
  } else if (to.meta.requiresAdmin && !userStore.isAdmin()) {
    next('/user/home')
  } else {
    next()
  }
})

export default router
