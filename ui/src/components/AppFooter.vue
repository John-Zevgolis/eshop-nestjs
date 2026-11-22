<template>
  <footer
    class="bg-slate-900 text-white text-center py-6 px-3 mt-auto shadow-inner"
  >
    <p class="text-sm text-gray-400">
      &copy; {{ currentYear }} My eShop. All rights reserved.
    </p>
  </footer>
</template>

<script setup lang="ts">
const currentYear = new Date().getFullYear();
</script>
