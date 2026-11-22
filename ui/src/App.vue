<script setup lang="ts">
import { RouterView, useRoute } from 'vue-router';
import AppHeader from './components/AppHeader.vue';
import CartDrawer from './components/CartDrawer.vue';
import AppFooter from './components/AppFooter.vue';

const route = useRoute();
</script>

<template>
  <div class="bg-gray-100 text-gray-900 min-h-screen flex flex-col font-sans">
    <template v-if="!route.meta.hideLayout">
      <header
        v-if="route.meta.checkoutHeader"
        class="bg-slate-900 text-white shadow-md sticky top-0 z-40"
      >
        <div
          class="max-w-7xl mx-auto px-6 py-4 flex justify-between items-center"
        >
          <h1 class="text-2xl font-bold tracking-tight">
            <RouterLink to="/" class="hover:text-blue-400 transition">
              My eShop
            </RouterLink>
          </h1>
          <RouterLink
            to="/cart"
            class="flex items-center gap-1 text-sm text-gray-300 hover:text-white transition"
          >
            <svg
              xmlns="http://www.w3.org/2000/svg"
              class="w-4 h-4"
              fill="none"
              viewBox="0 0 24 24"
              stroke="currentColor"
              stroke-width="2"
            >
              <path
                stroke-linecap="round"
                stroke-linejoin="round"
                d="M10 19l-7-7m0 0l7-7m-7 7h18"
              />
            </svg>
            Back to Cart
          </RouterLink>
        </div>
      </header>

      <AppHeader v-else />
    </template>

    <main class="flex-1 flex flex-col">
      <RouterView />
    </main>

    <AppFooter v-if="!route.meta.hideLayout" />
    <CartDrawer v-if="!route.meta.hideLayout && !route.meta.checkoutHeader" />
  </div>
</template>
