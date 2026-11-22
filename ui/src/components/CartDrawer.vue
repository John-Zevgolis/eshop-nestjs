<template>
  <div
    id="cart-drawer"
    :class="
      isCartOpen
        ? 'opacity-100 pointer-events-auto'
        : 'opacity-0 pointer-events-none'
    "
    class="fixed inset-0 z-50 transition-opacity duration-300"
  >
    <div
      class="absolute inset-0 bg-black/50"
      @click="toggleCartDrawer(false)"
    />

    <div class="absolute inset-y-0 right-0 max-w-full flex sm:pl-10">
      <div
        id="cart-panel"
        :class="isCartOpen ? 'translate-x-0' : 'translate-x-full'"
        class="w-screen max-w-md bg-white shadow-xl flex flex-col transform transition-transform duration-300 ease-in-out"
      >
        <div
          class="p-6 bg-slate-900 text-white flex items-center justify-between"
        >
          <h3 class="text-lg font-bold">Your Cart</h3>
          <button
            type="button"
            @click="toggleCartDrawer(false)"
            class="text-gray-300 hover:text-white text-2xl font-bold leading-none cursor-pointer"
          >
            &times;
          </button>
        </div>

        <div
          id="cart-items-container"
          class="flex-1 overflow-y-auto p-6 space-y-4"
        >
          <p
            v-if="cartItems.length === 0"
            class="text-gray-500 text-center py-8"
          >
            Your cart is empty.
          </p>

          <div
            v-for="item in cartItems"
            :key="item.id"
            class="flex flex-col sm:flex-row items-start sm:items-center justify-between gap-3 py-3 border-b border-gray-200"
          >
            <div
              class="flex items-center gap-3 w-full sm:w-auto flex-1 min-w-0"
            >
              <img
                :src="`/uploads/${item.image || 'default.jpg'}`"
                :alt="item.title"
                class="w-14 h-14 object-cover rounded flex-shrink-0"
              />
              <div class="min-w-0 flex-1">
                <h4 class="font-bold text-sm text-gray-900 truncate">
                  {{ item.title }}
                </h4>
                <p class="text-xs text-gray-500">
                  {{ item.price.toFixed(2) }} € / item
                </p>
              </div>
              <button
                type="button"
                @click="removeFromCart(item.id)"
                class="text-red-500 hover:text-red-700 p-1 sm:hidden cursor-pointer"
              >
                &times;
              </button>
            </div>

            <div
              class="flex items-center justify-between sm:justify-end w-full sm:w-auto gap-4 pt-2 sm:pt-0 border-t sm:border-t-0 border-gray-100"
            >
              <div
                class="flex items-center border border-gray-200 rounded-lg overflow-hidden bg-gray-50 shadow-sm"
              >
                <button
                  type="button"
                  @click="updateQty(item.id, item.quantity - 1)"
                  :disabled="item.quantity <= 1"
                  class="bg-gray-100 hover:bg-gray-200 disabled:opacity-40 px-2.5 py-1 text-gray-700 font-bold transition select-none cursor-pointer"
                >
                  -
                </button>
                <input
                  type="text"
                  readonly
                  :value="item.quantity"
                  class="w-8 py-1 text-center bg-white text-xs font-semibold text-gray-800 focus:outline-none"
                />
                <button
                  type="button"
                  @click="updateQty(item.id, item.quantity + 1)"
                  class="bg-gray-100 hover:bg-gray-200 px-2.5 py-1 text-gray-700 font-bold transition select-none cursor-pointer"
                >
                  +
                </button>
              </div>

              <div
                class="font-bold text-sm text-gray-900 min-w-[60px] text-right"
              >
                {{ (item.price * item.quantity).toFixed(2) }} €
              </div>

              <button
                type="button"
                @click="removeFromCart(item.id)"
                title="Remove"
                class="hidden sm:block text-red-500 hover:text-red-700 p-1 transition cursor-pointer"
              >
                &times;
              </button>
            </div>
          </div>
        </div>

        <div
          v-if="cartItems.length > 0"
          id="cart-footer"
          class="p-6 border-t border-gray-200 bg-gray-50"
        >
          <div class="flex justify-between text-lg font-bold mb-4">
            <span>Subtotal:</span>
            <span id="cart-subtotal">{{ subtotal.toFixed(2) }} €</span>
          </div>

          <RouterLink
            v-if="isAuthenticated"
            to="/cart"
            @click="toggleCartDrawer(false)"
            class="block text-center bg-green-600 text-white py-3 rounded-md font-bold hover:bg-green-700 transition"
          >
            View Cart
          </RouterLink>
          <RouterLink
            v-else
            to="/login"
            @click="toggleCartDrawer(false)"
            class="block text-center bg-blue-600 text-white p-3 rounded-md font-bold hover:bg-blue-700 transition text-sm sm:text-base"
          >
            Log in to proceed to checkout
          </RouterLink>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { watch } from 'vue';
import { storeToRefs } from 'pinia';
import { useShopStore } from '@/stores/shop';

const shopStore = useShopStore();
const { cartItems, isCartOpen, isAuthenticated, subtotal } =
  storeToRefs(shopStore);
const { toggleCartDrawer, updateQty, removeFromCart } = shopStore;

watch(
  () => cartItems.value.length,
  (newLength) => {
    if (newLength === 0 && isCartOpen.value) {
      toggleCartDrawer(false);
    }
  },
);
</script>
