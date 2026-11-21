<template>
  <main>
    <h1>E-Shop</h1>

    <p v-if="loading">Φόρτωση προϊόντων...</p>
    <p v-else-if="errorMessage">{{ errorMessage }}</p>

    <ul v-else>
      <li v-for="product in products" :key="product.id">
        {{ product.title }} - {{ product.price }} €
      </li>
    </ul>
  </main>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import axios from 'axios';

interface Product {
  id: number;
  title: string;
  price: number;
}

const products = ref<Product[]>([]);
const errorMessage = ref('');
const loading = ref(true);

onMounted(async () => {
  try {
    const response = await axios.get('/api/products');
    products.value = response.data;
  } catch (err) {
    errorMessage.value = 'Αποτυχία σύνδεσης με το API';
  } finally {
    loading.value = false;
  }
});
</script>
