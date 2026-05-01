import { createRouter, createWebHistory } from 'vue-router';
import LoginView from '../views/LoginView.vue';
import DashboardView from '../views/DashboardView.vue';
import ModuleCrudView from '../views/ModuleCrudView.vue';
import { useAdminStore } from '../stores/admin';
import { moduleConfigMap } from '../config/modules';

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/login', name: 'login', component: LoginView },
    { path: '/', name: 'dashboard', component: DashboardView },
    {
      path: '/modules/:moduleKey',
      name: 'moduleCrud',
      component: ModuleCrudView
    },
    { path: '/products', redirect: '/modules/product' },
    { path: '/orders', redirect: '/modules/order' },
    { path: '/users', redirect: '/modules/user-info' }
  ]
});

router.beforeEach((to) => {
  const admin = useAdminStore();
  if (to.path === '/login') {
    return true;
  }
  if (!admin.loggedIn) {
    return '/login';
  }
  if (to.path.startsWith('/modules/')) {
    const moduleKey = to.params.moduleKey as string;
    if (!moduleConfigMap[moduleKey]) {
      return '/';
    }
  }
  return true;
});

export default router;
