<template>
  <div class="max-w-7xl mx-auto px-6 py-8 flex-1 w-full">
    <div class="mb-6 flex justify-between items-center">
      <h2 class="text-3xl font-bold tracking-tight text-gray-900">
        {{ activeCategoryName }}
      </h2>

      <RouterLink
        v-if="categoryId > 0"
        to="/catalog"
        class="text-sm text-blue-600 hover:underline flex items-center gap-1 font-medium"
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
        View all
      </RouterLink>
    </div>

    <p v-if="isLoading" class="text-gray-500">Loading products...</p>

    <p v-else-if="errorMessage" class="text-red-600">
      {{ errorMessage }}
    </p>

    <p v-else-if="products.length === 0" class="text-gray-500 col-span-full">
      No products found.
    </p>

    <div
      v-else
      class="grid grid-cols-1 sm:grid-cols-2 md:grid-cols-3 lg:grid-cols-4 gap-6"
    >
      <RouterLink
        v-for="product in products"
        :key="product.id"
        :to="`/product/${product.id}`"
        class="bg-white rounded-lg shadow-md overflow-hidden flex flex-col hover:shadow-lg transition group"
      >
        <div
          class="w-full aspect-[4/3] bg-gray-100 overflow-hidden rounded-t-lg"
        >
          <img
            :src="getImageUrl(product.image)"
            :alt="product.title"
            loading="lazy"
            class="w-full h-full object-cover group-hover:scale-105 transition duration-300"
          />
        </div>

        <div class="p-5 flex flex-col flex-1 justify-between">
          <div>
            <span
              class="text-xs font-semibold text-blue-600 uppercase tracking-wider"
            >
              {{ product.categoryName || 'Uncategorized' }}
            </span>
            <h3
              class="text-lg font-bold text-gray-900 mt-1 mb-2 group-hover:text-blue-600 transition"
            >
              {{ product.title }}
            </h3>
            <p class="text-gray-600 text-sm line-clamp-2 mb-4">
              {{ product.description }}
            </p>
          </div>

          <div>
            <div class="text-xl font-bold text-gray-900 mb-4">
              {{ Number(product.price).toFixed(2) }} €
            </div>
            <button
              type="button"
              :disabled="isInCart(product.id)"
              @click.prevent.stop="handleAddToCart(product)"
              :class="
                isInCart(product.id)
                  ? 'w-full text-white py-2 px-4 rounded-md font-medium transition bg-gray-400 cursor-not-allowed'
                  : 'w-full text-white py-2 px-4 rounded-md font-medium transition bg-blue-600 hover:bg-blue-700 cursor-pointer'
              "
            >
              Add to cart
            </button>
          </div>
        </div>
      </RouterLink>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import { useRoute } from 'vue-router';
import { storeToRefs } from 'pinia';
import { useShopStore, type Category } from '@/stores/shop';

interface ProductItem {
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

const products = ref<ProductItem[]>([]);
const currentCategory = ref<Category | null>(null);
const isLoading = ref(false);
const errorMessage = ref('');

const categoryId = computed(() => {
  const raw = Number(route.query.category_id || 0);
  return Number.isFinite(raw) && raw > 0 ? raw : 0;
});

const activeCategoryName = computed(() => {
  if (categoryId.value > 0) {
    return currentCategory.value?.name || 'Category';
  }
  return 'All Products';
});

const getImageUrl = (image?: string | null) => {
  return image ? `/uploads/${image}` : '/uploads/default.jpg';
};

const isInCart = (productId: number) => {
  return cartItems.value.some((item) => item.id === productId);
};

const handleAddToCart = (product: ProductItem) => {
  if (isInCart(product.id)) return;
  addToCart({
    id: product.id,
    title: product.title,
    price: Number(product.price),
    image: product.image,
  });
  toggleCartDrawer(true);
};

const loadCatalog = async () => {
  isLoading.value = true;
  errorMessage.value = '';
  currentCategory.value = null;

  try {
    const id = categoryId.value;
    const productsUrl =
      id > 0 ? `/api/products?category_id=${id}` : '/api/products';

    const requests: Promise<Response>[] = [fetch(productsUrl)];
    if (id > 0) {
      requests.push(fetch(`/api/categories/${id}`));
    }

    const responses = await Promise.all(requests);
    const productsRes = responses[0];
    const categoryRes = responses[1];

    if (!productsRes.ok) {
      throw new Error('Failed to load products');
    }

    products.value = await productsRes.json();

    if (categoryRes && categoryRes.ok) {
      currentCategory.value = await categoryRes.json();
    }
  } catch {
    errorMessage.value = 'Failed to load catalog.';
    products.value = [];
  } finally {
    isLoading.value = false;
  }
};

watch(
  categoryId,
  () => {
    loadCatalog();
  },
  { immediate: true },
);
</script>
