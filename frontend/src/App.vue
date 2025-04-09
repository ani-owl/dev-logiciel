<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import Search from './components/Search.vue';
import User from './components/User.vue';
import { api } from './http-api';
import type { ImageType } from './image';

const imageList = ref<ImageType[]>([]);

api.getImageList()
  .then(data => imageList.value = data)
  .catch(e => console.error('Error loading images:', e.message));

const filteredImages = ref<ImageType[]>([]);
function updateFilteredImages(newFilteredImages: ImageType[]) {
  filteredImages.value = newFilteredImages;
}
const router = useRouter();
const searchRef = ref();


// Login dropdown logic
const showDropdown = ref(false);
function toggleDropdown() {
  showDropdown.value = !showDropdown.value;
}
function goTo(route: string) {
  showDropdown.value = false;
  router.push(route);
}
</script>

<template>
  <div id="app">
    <!-- Logo -->
    <div class="logo">v2g</div>

    <!-- Login Dropdown -->
    <div class="top-right">
      <button class="login-button" @click="toggleDropdown">Login</button>
      <div v-if="showDropdown" class="dropdown-menu">
        <button @click="goTo('/login')">Connexion</button>
        <button @click="goTo('/register')">Inscription</button>
      </div>
    </div>

    <!-- Search Section -->
    <Search
      :image-list="imageList"
      @filtered-images-updated="updateFilteredImages"
    />

    <!-- Main Content -->
    <div class="main-container">
      <div class="content">
        <router-view />
        <User :filtered-images="filteredImages" />
      </div>
    </div>
  </div>
</template>

<style scoped>
@font-face {
  font-family: 'Galada';
  src: url('/public/Galada-Regular.ttf') format('truetype');
}
#app {
  font-family: Arial, Helvetica, sans-serif;
  color: #2c3e50;
  overflow: hidden;
}
.logo {
  position: absolute;
  top: 10px;
  left: 20px;
  font-size: 36px;
  font-weight: bold;
  color: #ffffff;
  font-family: 'Galada', cursive;
  cursor: default;
  user-select: none;
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.4);
}

.top-right {
  position: absolute;
  top: 20px;
  right: 20px;
}

.login-button {
  background-color: #72cdfc;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 5px;
  cursor: pointer;
  font-size: 16px;
  font-weight: bold;
  transition: background-color 0.3s ease;
}

.login-button:hover {
  background-color: #5bb0e4;
}

.dropdown-menu {
  position: absolute;
  top: 50px;
  right: 0;
  background-color: white;
  border: 1px solid #ccc;
  border-radius: 5px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  z-index: 1000;
  display: flex;
  flex-direction: column;
  padding: 10px;
}

.dropdown-menu button {
  background: none;
  border: none;
  padding: 10px;
  text-align: left;
  cursor: pointer;
  font-size: 14px;
  color: #333;
  transition: background-color 0.2s ease;
}

.dropdown-menu button:hover {
  background-color: #f0f0f0;
}

.main-container {
  display: flex;
  padding: 40px 20px;
}

.content {
  flex: 1;
  padding: 40px;
  overflow-y: auto;
}
</style>
