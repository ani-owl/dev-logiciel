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
    <figure v-for="image in imageList" :key="image.id" class="gallery-item">
      <Image :id="image.id" class="gallery-image"/>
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
  gap: 20px; 
  justify-content: center; 
  padding: 20px;
}

.gallery-item {
  width: 250px; 
  height: 300px; 
  overflow: hidden;
  display: flex;
  flex-direction: column;
  justify-content: center;
  align-items: center;
  background-color: #f8f8f8;
  border-radius: 8px;
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s ease-in-out;
  position: relative;
}

.gallery-item:hover {
  transform: scale(1.05); 
}

.gallery-image {
  width: 100%; 
  height: 100%;
  object-fit: cover; 
  border-radius: 8px;
}

.legend {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 10px;
}

.download, .delete {
  background-color: rgba(0, 0, 0, 0.5);
  color: white;
  border: none;
  padding: 5px 10px;
  cursor: pointer;
  border-radius: 5px;
}

.download:hover, .delete:hover {
  background-color: rgba(0, 0, 0, 0.8); 
}

.download {
  font-size: 1.2rem;
}

.delete {
  font-size: 1.2rem;
}
</style>
