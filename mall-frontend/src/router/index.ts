import { createRouter, createWebHistory } from 'vue-router';
import HomeView from '../views/HomeView.vue';
import LoginView from '../views/LoginView.vue';
import ProductDetailView from '../views/ProductDetailView.vue';
import ForgotPasswordView from '../views/ForgotPasswordView.vue';
import UserCenterView from '../views/UserCenterView.vue';
import CheckoutView from '../views/CheckoutView.vue';
import CouponCenterView from '../views/CouponCenterView.vue';
import CategoryView from '../views/CategoryView.vue';
import ThemeView from '../views/ThemeView.vue';
import RegisterView from '../views/RegisterView.vue';
import AllProductsView from '../views/AllProductsView.vue';
import MyOrdersView from '../views/MyOrdersView.vue';
import MyFavoritesView from '../views/MyFavoritesView.vue';
import AddressManageView from '../views/AddressManageView.vue';
import { getToken, userApi } from '../api';
const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', name: 'home', component: HomeView },
    { path: '/category', name: 'category', component: CategoryView },
    { path: '/all-products', name: 'allProducts', component: AllProductsView },
    { path: '/theme', name: 'theme', component: ThemeView },
    { path: '/checkout', name: 'checkout', component: CheckoutView },
    { path: '/login', name: 'login', component: LoginView },
    { path: '/register', name: 'register', component: RegisterView },
    { path: '/forgot-password', name: 'forgotPassword', component: ForgotPasswordView },
    { path: '/user-center', name: 'userCenter', component: UserCenterView },
    { path: '/detail/:id', name: 'productDetail', component: ProductDetailView },
    { path: '/coupon-center', name: 'couponCenter', component: CouponCenterView },
    { path: '/my-orders', name: 'myOrders', component: MyOrdersView },
    { path: '/my-favorites', name: 'myFavorites', component: MyFavoritesView },
    { path: '/address-manage', name: 'addressManage', component: AddressManageView },
    { path: '/:pathMatch(.*)*', redirect: '/' }
  ]
});

const publicName = new Set<string>([
  'home',
  'category',
  'allProducts',
  'theme',
  'login',
  'register',
  'forgotPassword',
  'productDetail',
  'couponCenter'
]);

/** 需登录：结算、个人中心、订单、地址、收藏（与后端受保护能力一致，收藏暂无接口则仅作路由） */
const authRequired = new Set<string>(['checkout', 'userCenter', 'myOrders', 'myFavorites', 'addressManage']);

router.beforeEach(async (to) => {
  if (!to.name) {
    return;
  }
  if (publicName.has(to.name as string)) {
    return true;
  }
  if (!authRequired.has(to.name as string)) {
    return true;
  }
  if (!getToken()) {
    return { path: '/login', query: { redirect: to.fullPath } };
  }
  try {
    const ok = await userApi.status();
    if (ok === true) {
      return true;
    }
  } catch {
    /* 未带合法 token */
  }
  return { path: '/login', query: { redirect: to.fullPath } };
});

export default router;
