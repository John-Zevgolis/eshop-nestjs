<template>
  <div
    class="bg-gray-100 flex items-center justify-center min-h-screen px-6 py-8"
  >
    <div class="bg-white p-8 rounded-lg shadow-md w-96">
      <h2 class="text-2xl font-bold mb-6 text-center text-gray-800">Sign up</h2>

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
          <label class="block text-sm font-medium text-gray-700">
            Username
          </label>
          <input
            v-model="username"
            type="text"
            class="mt-1 w-full p-2 border border-gray-200 rounded-md focus:ring focus:ring-blue-300"
          />
          <span v-if="errors.username" class="text-xs text-red-600 mt-1 block">
            {{ errors.username }}
          </span>
        </div>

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
          Sign up
        </button>
      </form>

      <p class="mt-4 text-sm text-center text-gray-600">
        Already have an account?
        <RouterLink to="/login" class="text-blue-600 hover:underline">
          Log in
        </RouterLink>
      </p>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useShopStore } from '@/stores/shop';

interface SignupErrors {
  username?: string;
  email?: string;
  password?: string;
}

interface SignupResponse {
  success: boolean;
  errors?: SignupErrors;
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

const username = ref('');
const email = ref('');
const password = ref('');
const errors = ref<SignupErrors>({});
const generalMessage = ref('');
const isSuccess = ref(false);
const isSubmitting = ref(false);

const handleSubmit = async () => {
  errors.value = {};
  generalMessage.value = '';
  isSuccess.value = false;
  isSubmitting.value = true;

  try {
    const res = await fetch('/api/auth/signup', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
      },
      body: JSON.stringify({
        username: username.value.trim(),
        email: email.value.trim(),
        password: password.value,
      }),
    });

    const data: SignupResponse = await res.json();

    if (res.ok && data.success && data.user && data.token) {
      isSuccess.value = true;
      generalMessage.value = data.message || 'Registration successful!';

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
