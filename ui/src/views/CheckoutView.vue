<template>
  <div class="max-w-7xl mx-auto px-6 py-8 flex-1 w-full">
    <h2 class="text-2xl font-bold text-gray-800 mb-6">Checkout</h2>

    <div
      v-if="statusMessage"
      :class="
        isSuccess
          ? 'mb-6 p-4 rounded-md text-sm font-medium bg-green-100 text-green-800 border border-green-200'
          : 'mb-6 p-4 rounded-md text-sm font-medium bg-red-100 text-red-800 border border-red-200'
      "
    >
      {{ statusMessage }}
    </div>

    <div
      v-if="cartItems.length > 0 || isSuccess"
      class="grid grid-cols-1 md:grid-cols-2 gap-8 items-start"
    >
      <div class="bg-white p-6 rounded-lg shadow-md">
        <h3
          class="text-lg font-bold text-gray-800 mb-4 border-b border-gray-200 pb-2"
        >
          Payment & Shipping Details
        </h3>

        <form @submit.prevent="handleSubmit" class="space-y-4">
          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">
              Cardholder Name
            </label>
            <input
              v-model="cardName"
              type="text"
              placeholder="e.g. John Doe"
              class="w-full p-2 border border-gray-200 rounded-md text-sm focus:ring-2 focus:ring-slate-900"
            />
            <span
              v-if="errors.cardName"
              class="text-xs text-red-600 mt-1 block"
            >
              {{ errors.cardName }}
            </span>
          </div>

          <div>
            <label class="block text-sm font-medium text-gray-700 mb-1">
              Card Number (Mock)
            </label>
            <input
              :value="cardNumber"
              @input="handleCardNumberInput"
              type="text"
              placeholder="xxxx xxxx xxxx xxxx"
              maxlength="19"
              inputmode="numeric"
              class="w-full p-2 border border-gray-200 rounded-md text-sm focus:ring-2 focus:ring-slate-900"
            />
            <span
              v-if="errors.cardNumber"
              class="text-xs text-red-600 mt-1 block"
            >
              {{ errors.cardNumber }}
            </span>
          </div>

          <div class="grid grid-cols-2 gap-4">
            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">
                Expiration Date
              </label>
              <input
                :value="cardExpiry"
                @input="handleCardExpiryInput"
                type="text"
                placeholder="MM/YY"
                maxlength="5"
                inputmode="numeric"
                class="w-full p-2 border border-gray-200 rounded-md text-sm"
              />
              <span
                v-if="errors.cardExpiry"
                class="text-xs text-red-600 mt-1 block"
              >
                {{ errors.cardExpiry }}
              </span>
            </div>

            <div>
              <label class="block text-sm font-medium text-gray-700 mb-1">
                CVV
              </label>
              <input
                v-model="cardCvv"
                type="password"
                placeholder="123"
                maxlength="3"
                inputmode="numeric"
                class="w-full p-2 border border-gray-200 rounded-md text-sm"
              />
              <span
                v-if="errors.cardCvv"
                class="text-xs text-red-600 mt-1 block"
              >
                {{ errors.cardCvv }}
              </span>
            </div>
          </div>

          <div class="pt-4">
            <button
              type="submit"
              :disabled="isSubmitting || isSuccess"
              :class="
                isSubmitting || isSuccess
                  ? 'w-full text-white p-3 rounded-md font-bold transition shadow-md text-sm sm:text-base md:text-sm lg:text-base bg-gray-400 cursor-not-allowed'
                  : 'w-full text-white p-3 rounded-md font-bold transition shadow-md text-sm sm:text-base md:text-sm lg:text-base bg-green-600 hover:bg-green-700 cursor-pointer'
              "
            >
              {{
                isSubmitting
                  ? 'Processing Order...'
                  : `Complete Order (${total.toFixed(2)} €)`
              }}
            </button>
          </div>
        </form>
      </div>

      <div class="bg-white p-6 rounded-lg shadow-md">
        <h3
          class="text-lg font-bold text-gray-800 mb-4 border-b border-gray-200 pb-2"
        >
          Your Order
        </h3>

        <div class="space-y-4 mb-6 max-h-64 overflow-y-auto pr-2">
          <div
            v-for="item in cartItems"
            :key="item.id"
            class="flex justify-between items-center text-sm border-b border-gray-200 pb-2"
          >
            <div class="flex items-center space-x-3">
              <span
                class="bg-gray-100 text-gray-800 px-2 py-1 rounded text-xs font-bold border border-gray-200"
              >
                {{ item.quantity }}x
              </span>
              <span class="text-gray-800 font-medium">
                {{ item.title }}
              </span>
            </div>
            <span class="font-semibold">
              {{ (item.price * item.quantity).toFixed(2) }} €
            </span>
          </div>
        </div>

        <div
          class="space-y-2 text-sm border-t border-gray-200 pt-4 text-gray-600"
        >
          <div class="flex justify-between">
            <span>Subtotal:</span>
            <span class="font-medium text-gray-800">
              {{ subtotal.toFixed(2) }} €
            </span>
          </div>
          <div class="flex justify-between">
            <span>Shipping:</span>
            <span class="font-medium text-gray-800">
              {{ shipping.toFixed(2) }} €
            </span>
          </div>
          <div
            class="flex justify-between text-lg font-bold text-gray-900 border-t border-gray-200 pt-2 mt-2"
          >
            <span>Total:</span>
            <span class="text-green-600"> {{ total.toFixed(2) }} € </span>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { storeToRefs } from 'pinia';
import { useShopStore } from '@/stores/shop';

interface CheckoutErrors {
  cardName?: string;
  cardNumber?: string;
  cardExpiry?: string;
  cardCvv?: string;
}

interface CheckoutResponse {
  status: 'success' | 'error';
  errors?: CheckoutErrors;
  message?: string;
  redirect?: string;
}

const SHIPPING_FEE = 5.0;

const router = useRouter();
const shopStore = useShopStore();
const { cartItems, currentUser, token, isAuthenticated, subtotal } =
  storeToRefs(shopStore);
const { clearCart, clearAuth } = shopStore;

const cardName = ref('');
const cardNumber = ref('');
const cardExpiry = ref('');
const cardCvv = ref('');

const errors = ref<CheckoutErrors>({});
const statusMessage = ref('');
const isSuccess = ref(false);
const isSubmitting = ref(false);

const shipping = computed(() =>
  cartItems.value.length > 0 ? SHIPPING_FEE : 0,
);
const total = computed(() => subtotal.value + shipping.value);

const handleCardNumberInput = (e: Event) => {
  const target = e.target as HTMLInputElement;
  const digits = target.value.replace(/\D/g, '').slice(0, 16);
  const parts: string[] = [];
  for (let i = 0; i < digits.length; i += 4) {
    parts.push(digits.slice(i, i + 4));
  }
  cardNumber.value = parts.join(' ');
};

const handleCardExpiryInput = (e: Event) => {
  const target = e.target as HTMLInputElement;
  const digits = target.value.replace(/\D/g, '').slice(0, 4);
  if (digits.length >= 2) {
    cardExpiry.value = `${digits.slice(0, 2)}/${digits.slice(2, 4)}`;
  } else {
    cardExpiry.value = digits;
  }
};

const handleSubmit = async () => {
  errors.value = {};
  statusMessage.value = '';
  isSuccess.value = false;

  if (!isAuthenticated.value || !token.value || !currentUser.value) {
    clearAuth();
    router.push('/login');
    return;
  }

  if (cartItems.value.length === 0) {
    router.push('/cart');
    return;
  }

  isSubmitting.value = true;

  try {
    const res = await fetch('/api/orders', {
      method: 'POST',
      headers: {
        'Content-Type': 'application/json',
        Authorization: `Bearer ${token.value}`,
      },
      body: JSON.stringify({
        userId: currentUser.value.id,
        cardName: cardName.value.trim(),
        cardNumber: cardNumber.value.replace(/\s+/g, ''),
        cardExpiry: cardExpiry.value.trim(),
        cardCvv: cardCvv.value.trim(),
        items: cartItems.value.map((item) => ({
          productId: item.id,
          quantity: item.quantity,
        })),
      }),
    });

    if (res.status === 401) {
      clearAuth();
      router.push('/login');
      return;
    }

    const data: CheckoutResponse = await res.json();

    if (res.ok && data.status === 'success') {
      isSuccess.value = true;
      statusMessage.value =
        data.message ||
        'Your order has been placed successfully! Redirecting...';
      clearCart();

      setTimeout(() => {
        router.push(data.redirect || '/');
      }, 3000);
    } else {
      isSuccess.value = false;
      errors.value = data.errors || {};
      statusMessage.value =
        data.message ||
        (data.errors ? '' : 'An error occurred. Please try again.');
    }
  } catch {
    isSuccess.value = false;
    statusMessage.value = 'Connection error with the server.';
  } finally {
    if (!isSuccess.value) {
      isSubmitting.value = false;
    }
  }
};
</script>
