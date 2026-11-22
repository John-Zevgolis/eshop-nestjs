<template>
  <div class="w-full h-[calc(100vh-136px)]">
    <div id="home-carousel" class="swiper w-full h-full">
      <div class="swiper-wrapper h-full">
        <div
          v-for="slide in slides"
          :key="slide.title"
          class="swiper-slide bg-white flex flex-col items-center justify-center h-full"
        >
          <div class="w-full h-full relative flex items-center justify-center">
            <img
              :src="slide.image"
              :alt="slide.alt"
              class="w-full h-full object-cover"
            />
            <div class="absolute inset-0 bg-black/30 pointer-events-none" />
            <div class="absolute text-white text-center z-10">
              <h3
                data-swiper-parallax="-200"
                class="font-medium text-2xl md:text-3xl mb-1"
              >
                {{ slide.title }}
              </h3>
              <span data-swiper-parallax="-100" class="block text-lg">
                {{ slide.price }}
              </span>
            </div>
          </div>
        </div>
      </div>

      <div class="swiper-pagination" />
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted, onBeforeUnmount } from 'vue';
import Swiper from 'swiper';
import { EffectFade, Parallax, Pagination } from 'swiper/modules';
import 'swiper/css';
import 'swiper/css/effect-fade';
import 'swiper/css/parallax';
import 'swiper/css/pagination';

interface SlideItem {
  title: string;
  price: string;
  image: string;
  alt: string;
}

const slides: SlideItem[] = [
  {
    title: 'Minimal Hoodie',
    price: '€45.00',
    image: '/uploads/hoodie.jpg',
    alt: 'Hoodie',
  },
  {
    title: 'Leather Sneakers',
    price: '€79.99',
    image: '/uploads/shoes.jpg',
    alt: 'Sneakers',
  },
  {
    title: 'Coffee Dripper Kit',
    price: '€60.00',
    image: '/uploads/coffee.jpg',
    alt: 'Coffee Kit',
  },
];

let swiperInstance: Swiper | null = null;

onMounted(() => {
  swiperInstance = new Swiper('#home-carousel', {
    modules: [EffectFade, Parallax, Pagination],
    slidesPerView: 1,
    effect: 'fade',
    fadeEffect: {
      crossFade: true,
    },
    parallax: true,
    speed: 800,
    grabCursor: true,
    pagination: {
      el: '.swiper-pagination',
      clickable: true,
    },
  });
});

onBeforeUnmount(() => {
  swiperInstance?.destroy();
  swiperInstance = null;
});
</script>
