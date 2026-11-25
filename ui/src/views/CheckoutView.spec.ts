import { describe, it, expect, vi, beforeEach } from 'vitest';
import { mount, flushPromises } from '@vue/test-utils';
import { createPinia, setActivePinia } from 'pinia';
import { createRouter, createMemoryHistory } from 'vue-router';
import CheckoutView from './CheckoutView.vue';
import { useShopStore } from '@/stores/shop';

const makeRouter = () =>
  createRouter({
    history: createMemoryHistory(),
    routes: [
      { path: '/', component: { template: '<div>Home</div>' } },
      { path: '/login', component: { template: '<div>Login</div>' } },
      { path: '/cart', component: { template: '<div>Cart</div>' } },
      { path: '/checkout', component: CheckoutView },
    ],
  });

describe('CheckoutView', () => {
  let pinia: ReturnType<typeof createPinia>;

  beforeEach(() => {
    vi.restoreAllMocks();
    localStorage.clear();
    pinia = createPinia();
    setActivePinia(pinia);
  });

  it('sends Bearer token when placing an order and clears cart on success', async () => {
    const router = makeRouter();
    await router.push('/checkout');
    await router.isReady();

    localStorage.setItem(
      'eshop_cart_user_1',
      JSON.stringify([
        { id: 10, title: 'Book', price: 20, quantity: 1, image: null },
      ]),
    );

    const store = useShopStore();
    store.setAuth({ id: 1, username: 'john' }, 'test-jwt-token');
    await flushPromises();

    const fetchMock = vi.spyOn(globalThis, 'fetch').mockResolvedValue({
      ok: true,
      status: 201,
      json: async () => ({
        status: 'success',
        message: 'Order placed!',
        redirect: '/',
      }),
    } as Response);

    const wrapper = mount(CheckoutView, {
      global: {
        plugins: [pinia, router],
      },
    });

    await wrapper
      .find('input[placeholder="e.g. John Doe"]')
      .setValue('John Doe');
    await wrapper.find('input[placeholder="MM/YY"]').setValue('12/28');
    await wrapper.find('input[placeholder="123"]').setValue('123');
    await wrapper.find('form').trigger('submit.prevent');
    await flushPromises();

    expect(fetchMock).toHaveBeenCalledTimes(1);
    const [url, init] = fetchMock.mock.calls[0];
    expect(url).toBe('/api/orders');
    expect((init?.headers as Record<string, string>)?.Authorization).toBe(
      'Bearer test-jwt-token',
    );
    expect(store.cartItems).toHaveLength(0);
  });
});
