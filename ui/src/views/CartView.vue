<template>
  <div class="max-w-7xl mx-auto px-6 py-8 flex-1 w-full">
    <h2 class="text-3xl font-bold tracking-tight text-gray-900 mb-6">
      My Cart
    </h2>

    <div v-if="cartItems.length === 0">
      <p class="text-gray-500">Your cart is empty.</p>
      <div class="mt-4">
        <RouterLink
          to="/catalog"
          class="inline-block bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 transition"
        >
          Continue shopping
        </RouterLink>
      </div>
    </div>

    <div v-else class="grid grid-cols-1 lg:grid-cols-3 gap-8">
      <div class="lg:col-span-2 space-y-4">
        <div
          v-for="item in cartItems"
          :key="item.id"
          class="bg-white p-4 rounded-lg shadow flex flex-col sm:flex-row items-center sm:items-center justify-between gap-4"
        >
          <div class="flex items-center gap-4 w-full sm:w-auto flex-1 min-w-0">
            <img
              :src="getImageUrl(item.image)"
              :alt="item.title"
              class="w-16 h-16 sm:w-20 sm:h-20 object-cover rounded flex-shrink-0"
            />
            <div class="min-w-0 flex-1">
              <h3 class="font-bold text-gray-900 text-sm sm:text-base truncate">
                {{ item.title }}
              </h3>
              <p class="text-gray-600 text-xs sm:text-sm">
                {{ Number(item.price).toFixed(2) }} € / item
              </p>
            </div>
          </div>

          <div
            class="flex items-center justify-between sm:justify-end w-full sm:w-auto gap-4 border-t sm:border-t-0 pt-3 sm:pt-0 border-gray-100"
          >
            <div
              class="flex items-center border border-gray-200 rounded-lg overflow-hidden bg-gray-50 shadow-sm"
            >
              <button
                type="button"
                @click="updateQty(item.id, item.quantity - 1)"
                :disabled="item.quantity <= 1"
                class="bg-gray-100 hover:bg-gray-200 disabled:opacity-40 px-3 py-1 text-gray-700 font-bold transition select-none cursor-pointer"
              >
                -
              </button>

              <input
                type="text"
                readonly
                :value="item.quantity"
                class="w-10 py-1 text-center bg-white text-sm font-semibold text-gray-800 focus:outline-none"
              />

              <button
                type="button"
                @click="updateQty(item.id, item.quantity + 1)"
                class="bg-gray-100 hover:bg-gray-200 px-3 py-1 text-gray-700 font-bold transition select-none cursor-pointer"
              >
                +
              </button>
            </div>

            <button
              type="button"
              @click="removeFromCart(item.id)"
              title="Remove"
              class="text-red-500 hover:text-red-700 p-1 transition cursor-pointer"
            >
              <svg
                xmlns="http://www.w3.org/2000/svg"
                class="h-5 w-5"
                fill="none"
                viewBox="0 0 24 24"
                stroke="currentColor"
              >
                <path
                  stroke-linecap="round"
                  stroke-linejoin="round"
                  stroke-width="2"
                  d="M19 7l-.867 12.142A2 2 0 0116.138 21H7.862a2 2 0 01-1.995-1.858L5 7m5 4v6m4-6v6m1-10V4a1 1 0 00-1-1h-4a1 1 0 00-1 1v3M4 7h16"
                />
              </svg>
            </button>
          </div>
        </div>
      </div>

      <div class="bg-white p-6 rounded-lg shadow h-fit">
        <h3 class="text-xl font-bold mb-4">Cart Summary</h3>
        <div class="flex justify-between mb-6 text-lg font-semibold">
          <span>Subtotal:</span>
          <span>{{ subtotal.toFixed(2) }} €</span>
        </div>

        <RouterLink
          v-if="isAuthenticated"
          to="/checkout"
          class="block w-full text-center bg-gray-900 text-white p-3 rounded-md font-bold hover:bg-black transition"
        >
          Proceed to Checkout
        </RouterLink>
        <div
          v-else
          class="bg-blue-50 border border-blue-200 p-4 rounded-md text-center space-y-3"
        >
          <p class="text-sm text-blue-800">
            You must log in to proceed with your purchase.
          </p>
          <RouterLink
            to="/login"
            class="block w-full bg-blue-600 text-white p-2.5 rounded-md font-bold hover:bg-blue-700 transition text-center"
          >
            Log in
          </RouterLink>
          <p class="text-xs text-gray-600">
            Don't have an account?
            <RouterLink
              to="/signup"
              class="text-blue-600 font-semibold hover:underline"
            >
              Sign up
            </RouterLink>
          </p>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { storeToRefs } from 'pinia';
import { useShopStore } from '@/stores/shop';

const shopStore = useShopStore();
const { cartItems, isAuthenticated, subtotal } = storeToRefs(shopStore);
const { updateQty, removeFromCart } = shopStore;

const getImageUrl = (image?: string | null) => {
  return image ? `/uploads/${image}` : '/uploads/default.jpg';
};
</script>
