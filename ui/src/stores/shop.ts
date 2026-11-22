import { ref, computed, watch } from 'vue';
import { defineStore } from 'pinia';
import router from '@/router';

export interface Category {
  id: number;
  name: string;
}

export interface CartItem {
  id: number;
  title: string;
  price: number;
  quantity: number;
  image?: string | null;
}

export interface AuthUser {
  id: number;
  username: string;
}

const STORAGE_CART_KEY = 'eshop_cart';
const STORAGE_USER_KEY = 'eshop_user';
const STORAGE_TOKEN_KEY = 'eshop_token';

const loadCart = (): CartItem[] => {
  try {
    const raw = localStorage.getItem(STORAGE_CART_KEY);
    return raw ? JSON.parse(raw) : [];
  } catch {
    return [];
  }
};

const loadUser = (): AuthUser | null => {
  try {
    const raw = localStorage.getItem(STORAGE_USER_KEY);
    return raw ? JSON.parse(raw) : null;
  } catch {
    return null;
  }
};

const loadToken = (): string | null => {
  try {
    return localStorage.getItem(STORAGE_TOKEN_KEY);
  } catch {
    return null;
  }
};

export const useShopStore = defineStore('shop', () => {
  const cartItems = ref<CartItem[]>(loadCart());
  const isCartOpen = ref(false);
  const currentUser = ref<AuthUser | null>(loadUser());
  const token = ref<string | null>(loadToken());

  const isAuthenticated = computed(() =>
    Boolean(token.value && currentUser.value),
  );

  const totalQty = computed(() =>
    cartItems.value.reduce((sum, item) => sum + item.quantity, 0),
  );

  const subtotal = computed(() =>
    cartItems.value.reduce((sum, item) => sum + item.price * item.quantity, 0),
  );

  const toggleCartDrawer = (force?: boolean) => {
    isCartOpen.value = typeof force === 'boolean' ? force : !isCartOpen.value;
  };

  const addToCart = (
    product: {
      id: number;
      title: string;
      price: number;
      image?: string | null;
    },
    qty = 1,
  ) => {
    const existing = cartItems.value.find((i) => i.id === product.id);
    if (existing) {
      existing.quantity += qty;
    } else {
      cartItems.value.push({
        id: product.id,
        title: product.title,
        price: product.price,
        quantity: qty,
        image: product.image ?? null,
      });
    }
  };

  const updateQty = (productId: number, newQty: number) => {
    if (newQty < 1) return;
    const item = cartItems.value.find((i) => i.id === productId);
    if (item) {
      item.quantity = newQty;
    }
  };

  const removeFromCart = (productId: number) => {
    cartItems.value = cartItems.value.filter((i) => i.id !== productId);
  };

  const clearCart = () => {
    cartItems.value = [];
  };

  const setAuth = (user: AuthUser, jwtToken: string) => {
    currentUser.value = user;
    token.value = jwtToken;
  };

  const clearAuth = () => {
    currentUser.value = null;
    token.value = null;
  };

  const logout = () => {
    clearAuth();
    if (router.currentRoute.value.meta.requiresAuth) {
      router.push('/login');
    }
  };

  watch(
    cartItems,
    (val) => {
      localStorage.setItem(STORAGE_CART_KEY, JSON.stringify(val));
    },
    { deep: true },
  );

  watch(currentUser, (val) => {
    if (val) {
      localStorage.setItem(STORAGE_USER_KEY, JSON.stringify(val));
    } else {
      localStorage.removeItem(STORAGE_USER_KEY);
    }
  });

  watch(token, (val) => {
    if (val) {
      localStorage.setItem(STORAGE_TOKEN_KEY, val);
    } else {
      localStorage.removeItem(STORAGE_TOKEN_KEY);
    }
  });

  return {
    cartItems,
    isCartOpen,
    currentUser,
    token,
    isAuthenticated,
    totalQty,
    subtotal,
    toggleCartDrawer,
    addToCart,
    updateQty,
    removeFromCart,
    clearCart,
    setAuth,
    clearAuth,
    logout,
  };
});
