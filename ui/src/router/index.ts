import { createRouter, createWebHistory } from 'vue-router';
import { useShopStore } from '@/stores/shop';
import HomeView from '@/views/HomeView.vue';
import CatalogView from '@/views/CatalogView.vue';
import ProductView from '@/views/ProductView.vue';
import CartView from '@/views/CartView.vue';
import SignupView from '@/views/SignupView.vue';
import LoginView from '@/views/LoginView.vue';
import CheckoutView from '@/views/CheckoutView.vue';

declare module 'vue-router' {
  interface RouteMeta {
    hideLayout?: boolean;
    checkoutHeader?: boolean;
    requiresAuth?: boolean;
  }
}

const router = createRouter({
  history: createWebHistory(),
  routes: [
    { path: '/', component: HomeView },
    { path: '/catalog', component: CatalogView },
    { path: '/product/:id', component: ProductView },
    { path: '/cart', component: CartView },
    {
      path: '/checkout',
      component: CheckoutView,
      meta: { checkoutHeader: true, requiresAuth: true },
      beforeEnter: () => {
        const shopStore = useShopStore();

        if (!shopStore.isAuthenticated) {
          shopStore.clearAuth();
          return '/login';
        }

        if (shopStore.cartItems.length === 0) {
          return '/cart';
        }

        return true;
      },
    },
    { path: '/login', component: LoginView, meta: { hideLayout: true } },
    { path: '/signup', component: SignupView, meta: { hideLayout: true } },
    {
      path: '/:pathMatch(.*)*',
      redirect: '/',
    },
  ],
});

export default router;
