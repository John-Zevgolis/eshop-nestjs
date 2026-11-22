<template>
  <div
    class="bg-gray-100 flex items-center justify-center min-h-screen px-6 py-8"
  >
    <div class="bg-white p-8 rounded-lg shadow-md w-96">
      <h2 class="text-2xl font-bold mb-6 text-center text-gray-800">Log in</h2>

      <div
        v-if="generalMessage"
        :class="
          isSuccess
            ? 'mb-4 text-sm p-2 rounded bg-green-100 text-green-700'
            : 'mb-4 text-sm p-2 rounded bg-red-100 text-red-700'
        "
      >
        {{ generalMessage }}
      </div>

      <form @submit.prevent="handleSubmit" class="space-y-4">
        <div>
          <label class="block text-sm font-medium text-gray-700"> Email </label>
          <input
            v-model="email"
            type="text"
            class="mt-1 w-full p-2 border border-gray-200 rounded-md focus:ring focus:ring-blue-300"
          />
          <span v-if="errors.email" class="text-xs text-red-600 mt-1 block">
            {{ errors.email }}
          </span>
        </div>

        <div>
          <label class="block text-sm font-medium text-gray-700">
            Password
          </label>
          <input
            v-model="password"
            type="password"
            class="mt-1 w-full p-2 border border-gray-200 rounded-md focus:ring focus:ring-blue-300"
          />
          <span v-if="errors.password" class="text-xs text-red-600 mt-1 block">
            {{ errors.password }}
          </span>
        </div>

        <button
          type="submit"
          :disabled="isSubmitting"
          :class="
            isSubmitting
              ? 'w-full text-white py-2 rounded-md transition bg-gray-400 cursor-not-allowed'
              : 'w-full text-white py-2 rounded-md transition bg-blue-600 hover:bg-blue-700 cursor-pointer'
          "
        >
          Log in
        </button>
      </form>

      <p class="mt-4 text-sm text-center text-gray-600">
        Don't have an account?
        <RouterLink to="/signup" class="text-blue-600 hover:underline">
          Sign up
        </RouterLink>
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useShopStore } from '@/stores/shop';

interface LoginErrors {
  email?: string;
  password?: string;
}

interface LoginResponse {
  success: boolean;
  errors?: LoginErrors;
  message?: string;
  token?: string;
  user?: {
    id: number;
    username: string;
  };
  redirect?: string;
}

const router = useRouter();
const shopStore = useShopStore();

const email = ref('');
const password = ref('');
const errors = ref<LoginErrors>({});
const generalMessage = ref('');
const isSuccess = ref(false);
const isSubmitting = ref(false);

const handleSubmit = async () => {
  errors.value = {};
  generalMessage.value = '';
  isSuccess.value = false;
  isSubmitting.value = true;

  try {
    const res = await fetch('/api/auth/login', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        email: email.value.trim(),
        password: password.value,
      }),
    });

    const data: LoginResponse = await res.json();

    if (res.ok && data.success && data.user && data.token) {
      isSuccess.value = true;
      generalMessage.value = data.message || 'Login successful!';

      shopStore.setAuth(
        {
          id: data.user.id,
          username: data.user.username,
        },
        data.token,
      );

      router.push(data.redirect || '/catalog');
    } else if (res.ok && data.success) {
      isSuccess.value = false;
      generalMessage.value = 'Missing authentication token from server.';
    } else {
      errors.value = data.errors || {};
      generalMessage.value = data.message || '';
    }
  } catch {
    isSuccess.value = false;
    generalMessage.value = 'Connection error. Please try again.';
  } finally {
    isSubmitting.value = false;
  }
};
</script>
