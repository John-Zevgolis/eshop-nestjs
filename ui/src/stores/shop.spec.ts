import { describe, it, expect, beforeEach } from 'vitest';
import { setActivePinia, createPinia } from 'pinia';
import { useShopStore } from './shop';

describe('useShopStore', () => {
  beforeEach(() => {
    localStorage.clear();
    setActivePinia(createPinia());
  });

  it('calculates subtotal and manages cart items properly', () => {
    const store = useShopStore();

    store.addToCart({ id: 1, title: 'Keyboard', price: 50, image: null });
    store.addToCart({ id: 2, title: 'Mouse', price: 25, image: 'm.jpg' });
    store.updateQty(1, 2);

    expect(store.subtotal).toBe(125);
    expect(store.cartItems).toHaveLength(2);
  });

  it('updates and clears JWT auth state', () => {
    const store = useShopStore();

    expect(store.isAuthenticated).toBe(false);

    store.setAuth({ id: 7, username: 'alex' }, 'jwt-token-123');
    expect(store.isAuthenticated).toBe(true);
    expect(store.token).toBe('jwt-token-123');
    expect(store.currentUser?.username).toBe('alex');

    store.clearAuth();
    expect(store.isAuthenticated).toBe(false);
    expect(store.token).toBeNull();
    expect(store.currentUser).toBeNull();
  });
});
