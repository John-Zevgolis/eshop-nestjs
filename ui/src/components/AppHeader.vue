<template>
  <header class="bg-slate-900 text-white shadow-md sticky top-0 z-40">
    <div class="max-w-7xl mx-auto px-6 py-4 flex justify-between items-center">
      <h1 class="text-2xl font-bold tracking-tight">
        <RouterLink to="/" class="hover:text-blue-400 transition">
          My eShop
        </RouterLink>
      </h1>

      <nav class="hidden lg:flex items-center gap-6 text-sm font-medium">
        <RouterLink
          to="/catalog"
          :class="
            isCatalogActive()
              ? 'text-blue-400 font-bold border-b-2 border-blue-400 pb-0.5'
              : 'text-gray-300 hover:text-blue-400 transition'
          "
        >
          Catalog
        </RouterLink>

        <RouterLink
          v-for="cat in categories"
          :key="cat.id"
          :to="{ path: '/catalog', query: { category_id: cat.id } }"
          :class="
            isCategoryActive(cat.id)
              ? 'text-blue-400 font-bold border-b-2 border-blue-400 pb-0.5'
              : 'text-gray-300 hover:text-blue-400 transition'
          "
        >
          {{ cat.name }}
        </RouterLink>

        <div class="flex items-center gap-4">
          <template v-if="isAuthenticated && currentUser">
            <span class="text-sm font-medium text-gray-300">
              Hi, {{ currentUser.username }}
            </span>
            <button
              type="button"
              @click="handleLogout"
              class="text-sm text-red-400 hover:text-red-300 transition cursor-pointer"
            >
              Log out
            </button>
          </template>
          <template v-else>
            <RouterLink
              to="/login"
              class="text-sm text-gray-300 hover:text-white transition font-medium"
            >
              Log in
            </RouterLink>
            <RouterLink
              to="/signup"
              class="text-sm bg-blue-600 text-white px-3 py-1.5 rounded-md hover:bg-blue-700 transition"
            >
              Sign up
            </RouterLink>
          </template>
        </div>

        <button
          type="button"
          @click="toggleCartDrawer()"
          class="relative bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 transition flex items-center gap-2 cursor-pointer"
        >
          <svg
            class="w-5 h-5"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"
            />
          </svg>
          <span
            id="cart-badge"
            class="bg-red-500 text-white text-xs font-bold px-2 py-0.5 rounded-full"
          >
            {{ totalQty }}
          </span>
        </button>
      </nav>

      <div class="flex items-center gap-3 lg:hidden">
        <button
          type="button"
          @click="toggleCartDrawer()"
          class="relative bg-blue-600 text-white px-3 py-2 rounded-md text-sm flex items-center gap-1 cursor-pointer"
        >
          <svg
            class="w-5 h-5"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M3 3h2l.4 2M7 13h10l4-8H5.4M7 13L5.4 5M7 13l-2.293 2.293c-.63.63-.184 1.707.707 1.707H17m0 0a2 2 0 100 4 2 2 0 000-4zm-8 2a2 2 0 11-4 0 2 2 0 014 0z"
            />
          </svg>
          <span
            id="cart-badge-mobile"
            class="bg-red-500 text-white text-xs font-bold px-1.5 py-0.5 rounded-full"
          >
            {{ totalQty }}
          </span>
        </button>

        <button
          type="button"
          @click="isMobileMenuOpen = !isMobileMenuOpen"
          class="text-gray-300 hover:text-white focus:outline-none p-1 cursor-pointer"
          aria-label="Toggle menu"
        >
          <svg
            class="w-7 h-7"
            fill="none"
            stroke="currentColor"
            viewBox="0 0 24 24"
          >
            <path
              stroke-linecap="round"
              stroke-linejoin="round"
              stroke-width="2"
              d="M4 6h16M4 12h16M4 18h16"
            />
          </svg>
        </button>
      </div>
    </div>

    <div
      :class="
        isMobileMenuOpen
          ? 'max-h-screen opacity-100'
          : 'max-h-0 opacity-0 pointer-events-none'
      "
      class="overflow-hidden transition-all duration-300 ease-in-out lg:hidden bg-slate-800 border-t border-slate-700 absolute w-full"
    >
      <div class="max-h-[calc(100vh-68px)] overflow-y-auto px-6 py-4 space-y-4">
        <div class="flex flex-col space-y-3 font-medium text-sm">
          <RouterLink
            to="/catalog"
            class="text-gray-300 hover:text-blue-400 transition"
          >
            Catalog
          </RouterLink>

          <RouterLink
            v-for="cat in categories"
            :key="cat.id"
            :to="{ path: '/catalog', query: { category_id: cat.id } }"
            class="text-gray-300 hover:text-blue-400 transition pl-2"
          >
            - {{ cat.name }}
          </RouterLink>
        </div>

        <hr class="border-slate-700" />

        <div class="flex flex-col space-y-3">
          <template v-if="isAuthenticated && currentUser">
            <span class="text-sm font-medium text-gray-300">
              Hi, {{ currentUser.username }}
            </span>
            <button
              type="button"
              @click="handleLogout"
              class="text-left text-sm text-red-400 hover:text-red-300 transition cursor-pointer"
            >
              Log out
            </button>
          </template>
          <template v-else>
            <div class="flex items-center justify-between">
              <RouterLink
                to="/login"
                class="text-sm text-gray-300 hover:text-white transition font-medium"
              >
                Log in
              </RouterLink>
              <RouterLink
                to="/signup"
                class="text-sm bg-blue-600 text-white px-4 py-2 rounded-md hover:bg-blue-700 transition text-center"
              >
                Sign up
              </RouterLink>
            </div>
          </template>
        </div>
      </div>
    </div>
  </header>
</template>

<script setup lang="ts">
import { ref, onMounted, watch } from 'vue';
import { useRoute } from 'vue-router';
import { storeToRefs } from 'pinia';
import { useShopStore, type Category } from '@/stores/shop';

const route = useRoute();
const shopStore = useShopStore();
const { currentUser, isAuthenticated, totalQty } = storeToRefs(shopStore);
const { toggleCartDrawer, logout } = shopStore;

const categories = ref<Category[]>([]);
const isMobileMenuOpen = ref(false);

const currentCategoryId = () => Number(route.query.category_id || 0);

const isCatalogActive = () =>
  route.path === '/catalog' && currentCategoryId() === 0;

const isCategoryActive = (catId: number) =>
  route.path === '/catalog' && currentCategoryId() === catId;

const handleLogout = () => {
  logout();
  isMobileMenuOpen.value = false;
};

watch(
  () => route.fullPath,
  () => {
    isMobileMenuOpen.value = false;
  },
);

onMounted(async () => {
  try {
    const res = await fetch('/api/categories');
    if (res.ok) {
      categories.value = await res.json();
    }
  } catch {
    categories.value = [];
  }
});
</script>
