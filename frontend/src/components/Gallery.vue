<script setup lang="ts">
import { ref } from 'vue'
import { api } from '../http-api';
import type { ImageType } from '../image';
import Image from './Image.vue';

const imageList = ref<ImageType[]>([]);

api.getImageList()
  .then((data) => {
    imageList.value = data;
  })
  .catch(e => {
    console.log(e.message);
  });

const deleteImage = (id: number) => {
  api.deleteImage(id)
    .then(() => {
      imageList.value = imageList.value.filter(image => image.id !== id);
    })
    .catch(e => {
      console.log(e.message);
    });
};

const downloadImage = (id: number) => {
  api.getImage(id)
    .then((data: Blob) => {
      const url = window.URL.createObjectURL(data);
      const a = document.createElement('a');
      a.href = url;
      a.download = `image${id}.jpg`; // Nom du fichier téléchargé
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a); // Nettoyer après le clic
      window.URL.revokeObjectURL(url); // Libérer l'URL blob
    })
    .catch(e => {
      console.log(e.message);
    });
};

</script>

<template>
  <h3>Gallery</h3>
  <div class="gallery">
    <figure v-for="image in imageList" :key="image.id">
      <Image :id="image.id" class="gallery-item"/>
      <figcaption class="legend">
        <button type="button" @click="downloadImage(image.id)" class="download">
          ⬇️
        </button>
        <button type="button" @click="deleteImage(image.id)" class="delete">
          🗑️
        </button>
      </figcaption>
    </figure>
  </div>
</template>

<style scoped>

.gallery {
  display: flex;
  flex-wrap: wrap;
  gap: 10px;
  margin-top: 20px;
  margin-left: 20%;
  margin-right: 20%;
  justify-content: center;
}

</style>
