<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';
import router from '../router';
import type { ImageType } from '../image';

const selectedId = ref(-1);
const imageList = ref<ImageType[]>([]);
getImageList();

function getImageList() {
  api.getImageList().then((data) => {
    imageList.value = data;
  }).catch(e => {
    console.log(e.message);
  });
}

function showImage() {
  router.push({ name: 'image', params: { id: selectedId.value } })
}
</script>

<template>
  <div class="home-container">
    <h1>Welcome to the Image Gallery</h1>
    <p>Select an image to view its details or find similar images.</p>
    
    <div class="form-group">
      <label for="imageSelect">Choose an image:</label>
      <select id="imageSelect" v-model="selectedId" @change="showImage" class="form-control">
        <option v-for="image in imageList" :value="image.id" :key="image.id">{{ image.name }}</option>
      </select>
    </div>
  </div>
</template>

<style scoped>
@import url("https://fonts.googleapis.com/css2?family=Poppins:wght@100;200;300;400;500;600;700;800;900&display=swap");

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
  font-family: "Poppins", sans-serif;
}

.home-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 20px;
  background: #252432;
  border-radius: 10px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  color: #fff;
  max-width: 800px;
  margin: auto;
}

h1 {
  margin-bottom: 10px;
  font-size: 32px;
  font-weight: bold;
}

p {
  margin-bottom: 20px;
  font-size: 18px;
  text-align: center;
}

.form-group {
  margin-bottom: 20px;
  width: 100%;
}

.form-control {
  width: 100%;
  padding: 10px;
  border: 2px solid #fff;
  border-radius: 30px;
  background: #000;
  color: #fff;
  outline: none;
  font-size: 1em;
}
</style>