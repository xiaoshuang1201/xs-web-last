import { createRouter, createWebHistory } from 'vue-router';

const router = createRouter({
  history: createWebHistory('/admin/'),
  routes: [
    {
      path: '/login',
      name: 'Login',
      component: () => import('../pages/Login.vue'),
    },
    {
      path: '/',
      component: () => import('../layouts/AdminLayout.vue'),
      meta: { requiresAuth: true },
      children: [
        {
          path: '',
          name: 'Dashboard',
          component: () => import('../pages/Dashboard.vue'),
        },
        {
          path: 'products',
          name: 'Products',
          component: () => import('../pages/products/ProductList.vue'),
        },
        {
          path: 'news',
          name: 'News',
          component: () => import('../pages/news/NewsList.vue'),
        },
        {
          path: 'agent/faq',
          name: 'FaqManage',
          component: () => import('../pages/agent/FaqManage.vue'),
        },
        {
          path: 'agent/prompt',
          name: 'PromptEditor',
          component: () => import('../pages/agent/PromptEditor.vue'),
        },
        {
          path: 'inquiries',
          name: 'Inquiries',
          component: () => import('../pages/InquiryList.vue'),
        },
        {
          path: 'repairs',
          name: 'Repairs',
          component: () => import('../pages/RepairList.vue'),
        },
      ],
    },
  ],
});

router.beforeEach((to, _from, next) => {
  const token = localStorage.getItem('admin_token');
  if (to.meta.requiresAuth && !token) {
    next('/login');
  } else if (to.path === '/login' && token) {
    next('/');
  } else {
    next();
  }
});

export default router;
