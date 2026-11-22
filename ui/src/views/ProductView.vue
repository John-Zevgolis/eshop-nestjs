<template>
  <div class="max-w-7xl mx-auto px-6 py-8 flex-1 w-full">
    <div class="mb-6">
      <RouterLink
        to="/catalog"
        class="text-blue-600 hover:underline flex items-center gap-1 text-sm font-medium w-fit"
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
        Back to products
      </RouterLink>
    </div>

    <p v-if="isLoading" class="text-gray-500 py-12">Loading product...</p>

    <div v-else-if="notFound" class="text-center py-12">
      <h2 class="text-2xl font-bold text-gray-800 mb-4">Product not found.</h2>
      <RouterLink
        to="/"
        class="inline-block bg-blue-600 text-white px-6 py-2 rounded-md hover:bg-blue-700 transition"
      >
        Back to home
      </RouterLink>
    </div>

    <p v-else-if="errorMessage" class="text-red-600 py-12">
      {{ errorMessage }}
    </p>

    <div
      v-else-if="product"
      class="bg-white rounded-xl shadow-md overflow-hidden p-6 md:p-8 flex flex-col md:flex-row gap-8"
    >
      <div class="w-full md:w-1/2">
        <img
          :src="getImageUrl(product.image)"
          :alt="product.title"
          class="w-full h-80 md:h-[450px] object-cover rounded-lg shadow-sm"
        />
      </div>

      <div class="w-full md:w-1/2 flex flex-col justify-between">
        <div>
          <span
            class="text-xs font-semibold text-blue-600 uppercase tracking-wider bg-blue-50 px-3 py-1 rounded-full"
          >
            {{ product.categoryName || 'Uncategorized' }}
          </span>
          <h2 class="text-3xl font-extrabold text-gray-900 mt-3 mb-4">
            {{ product.title }}
          </h2>
          <div class="text-2xl font-bold text-gray-900 mb-6">
            {{ Number(product.price).toFixed(2) }} €
          </div>
          <p class="text-gray-600 leading-relaxed whitespace-pre-line">
            {{ product.description }}
          </p>
        </div>

        <div class="mt-8 pt-6 border-t border-gray-100">
          <button
            type="button"
            :disabled="isInCart"
            @click="handleAddToCart"
            :class="
              isInCart
                ? 'w-full md:w-auto text-white px-8 py-3 rounded-md font-medium transition shadow-md bg-gray-400 cursor-not-allowed'
                : 'w-full md:w-auto text-white px-8 py-3 rounded-md font-medium transition shadow-md bg-blue-600 hover:bg-blue-700 cursor-pointer'
            "
          >
            Add to cart
          </button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import { useRoute } from 'vue-router';
import { storeToRefs } from 'pinia';
import { useShopStore } from '@/stores/shop';

interface ProductDetail {
  id: number;
  title: string;
  description: string;
  price: number;
  image?: string | null;
  categoryId?: number | null;
  categoryName?: string | null;
}

const route = useRoute();
const shopStore = useShopStore();
const { cartItems } = storeToRefs(shopStore);
const { addToCart, toggleCartDrawer } = shopStore;

const product = ref<ProductDetail | null>(null);
const isLoading = ref(false);
const notFound = ref(false);
const errorMessage = ref('');

const productId = computed(() => {
  const raw = Number(route.params.id || 0);
  return Number.isFinite(raw) && raw > 0 ? raw : 0;
});

const isInCart = computed(() => {
  if (!product.value) return false;
  return cartItems.value.some((item) => item.id === product.value!.id);
});

const getImageUrl = (image?: string | null) => {
  return image ? `/uploads/${image}` : '/uploads/default.jpg';
};

const handleAddToCart = () => {
  if (!product.value || isInCart.value) return;
  addToCart({
    id: product.value.id,
    title: product.value.title,
    price: Number(product.value.price),
    image: product.value.image,
  });
  toggleCartDrawer(true);
};

const loadProduct = async () => {
  isLoading.value = true;
  notFound.value = false;
  errorMessage.value = '';
  product.value = null;

  if (productId.value <= 0) {
    notFound.value = true;
    isLoading.value = false;
    return;
  }

  try {
    const res = await fetch(`/api/products/${productId.value}`);
    if (res.status === 404) {
      notFound.value = true;
      return;
    }
    if (!res.ok) {
      throw new Error('Failed to load product');
    }
    product.value = await res.json();
  } catch {
    errorMessage.value = 'Failed to load product details.';
  } finally {
    isLoading.value = false;
  }
};

watch(
  productId,
  () => {
    loadProduct();
  },
  { immediate: true },
);
</script>
