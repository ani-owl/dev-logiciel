<script setup lang="ts">
import { ref } from 'vue'
import { api } from '../http-api';
import type { ImageType } from '../image';
import Image from './Image.vue';

const selectedId = ref(-1);
const selectedDesc = ref<string>('');
const imageList = ref<ImageType[]>([]);
const similarImages = ref<ImageType[]>([]);


api.getImageList()
  .then((data) => {
    imageList.value = data;
  })
  .catch(e => {
    console.log(e.message);
  });

const inputValue = ref(null);
const submittedValue = ref(null);

const submitValue = () => {
    submittedValue.value = inputValue.value;
    if (selectedId.value !== -1 && submittedValue.value !== null) {
        getSimilarImageList();
    }
};

function getSimilarImageList() {
  const numberOfImages = submittedValue.value ?? 0;
  api.getSimilarImageList(selectedId.value, numberOfImages, selectedDesc.value).then((data) => {
    console.log("Données reçues :", data);
    similarImages.value = data;
    console.log("similarImages mis à jour :", similarImages.value);
  }).catch(e => {
    console.log("Erreur API :", e.message);
  });
}

</script>

<template>
  <h3>Similarity</h3>
  <h4>Choose an image :</h4>
  <div class = "selector">
    <select v-model="selectedId">
        <option v-for="image in imageList" :value="image.id" :key="image.id">{{ image.name }}</option>
    </select>
  </div>
  <h4>Select hs or rgb :</h4>
  <div class = "selector2">
    <select v-model="selectedDesc">
      <option value="hs">hs</option>
      <option value="rgb">rgb</option>
    </select>
  </div>
  <h4>enter how much similar images you want :</h4>
  <div class="container">
    <input v-model.number="inputValue" type="number" placeholder="Enter a number"/>
    <button @click="submitValue">Submit</button>
  </div>
  <div class="gallery">
    <div v-if="similarImages.length > 0">
      <div v-for="image in similarImages" :key="image.id">
        <Image :id="image.id"/>
      </div>
    </div>
    <div v-else>
      <p>No similar images found.</p>
    </div>
  </div>
</template>

<style scoped>

.gallery {
  display: flex;
  gap: 10px;
  margin-top: 20px;
  justify-content: center;
}

.container {
  display: flex;
  align-items: center;
  flex-direction: column;
  gap: 10px;
}
input {
  padding: 5px;
  border: 1px solid #ccc;
  border-radius: 5px;
}
</style>

