<script setup lang="ts">
import { ref, reactive } from 'vue'
import { api } from '../http-api';
import type { ImageType } from '../image';
import Image from './Image.vue';
import ImageMetadata from './ImageMetadata.vue';
import { Carousel, Slide, Pagination } from 'vue3-carousel';
import 'vue3-carousel/dist/carousel.css';

const imageList = ref<ImageType[]>([]);
const filteredImageList = ref<ImageType[]>([]);
const selectedImageIndex = ref(0);
const showMetadata = ref(false);

// Charger toutes les images au démarrage
const loadImages = (description?: string) => {
  api.getImageList(description)
    .then((data) => {
      imageList.value = data;
      filteredImageList.value = data;
    })
    .catch(e => {
      console.log(e.message);
    });
};

// Charger les images au chargement du composant
loadImages();

const deleteImage = (id: number) => {
  api.deleteImage(id)
    .then(() => {
      imageList.value = imageList.value.filter(image => image.id !== id);
      filteredImageList.value = filteredImageList.value.filter(image => image.id !== id);
      if (selectedImageIndex.value >= filteredImageList.value.length) {
        selectedImageIndex.value = Math.max(0, filteredImageList.value.length - 1);
      }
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
      a.download = `image${id}.jpg`;
      document.body.appendChild(a);
      a.click();
      document.body.removeChild(a);
      window.URL.revokeObjectURL(url);
    })
    .catch(e => {
      console.log(e.message);
    });
};

const toggleMetadata = () => {
  showMetadata.value = !showMetadata.value;
};

const selectImage = (index: number) => {
  if (index < 0) {
    selectedImageIndex.value = 0;
  } else if (index >= filteredImageList.value.length) {
    selectedImageIndex.value = filteredImageList.value.length - 1;
  } else {
    selectedImageIndex.value = index;
    // Fermer les métadonnées lors du changement d'image
    showMetadata.value = false;
  }
};

const uploadImage = () => {
  window.location.href = '/upload';
};

const updateFilteredImages = (images: ImageType[]) => {
  filteredImageList.value = images;
  selectedImageIndex.value = 0;
};

const searchByDescription = (description: string) => {
  loadImages(description);
};
</script>

<template>
  <section>
    <div class="container">
      <div class="carousel">
        <carousel 
          :items-to-show="1" 
          :wrap-around="false" 
          v-model="selectedImageIndex"
          class="carousel__slides"
        >
          <slide v-for="(image, index) in filteredImageList" :key="image.id" class="carousel__slide">
            <div class="image-container">
              <button type="button" @click="deleteImage(image.id)" class="delete-btn">
                ✖
              </button>
              <Image :id="image.id" class="carousel__image" />
              <div class="image-action-buttons">
                <button type="button" @click="downloadImage(image.id)" class="action-btn download-btn" title="Télécharger">
                  ⬇
                </button>
                <button type="button" @click="toggleMetadata" class="action-btn metadata-btn" title="Voir/Modifier les métadonnées">
                  ℹ️
                </button>
              </div>
            </div>
            
            <!-- Bouton séparé plus visible pour les métadonnées -->
            <div class="metadata-button-container">
              <button @click="toggleMetadata" class="metadata-big-btn">
                {{ showMetadata ? 'Masquer les métadonnées' : 'Afficher/Modifier les métadonnées' }}
              </button>
            </div>
          </slide>
        </carousel>

        <!-- Affichage des métadonnées -->
        <div v-if="showMetadata && filteredImageList.length > 0" class="metadata-container">
          <ImageMetadata :imageId="filteredImageList[selectedImageIndex].id" />
        </div>

        <!-- Barre fixe avec images défilantes -->
        <ul class="carousel__thumbnails">
          <li v-for="(image, index) in filteredImageList" :key="image.id">
            <label @click="selectImage(index)">
              <Image 
                :id="image.id" 
                class="thumbnail-image"
                :class="{ 'selected-thumbnail': selectedImageIndex === index }"
              />
            </label>
          </li>
        </ul>

        <!-- Bouton d'upload -->
        <button class="upload-btn" @click="uploadImage">
          📤 Ajouter une image
        </button>
      </div>
    </div>
  </section>
</template>

<style scoped>
/* Ajustement de la taille du carrousel */
.carousel {
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  margin-bottom: 22px;
}

.carousel__slides {
  display: flex;
  overflow: hidden;
  white-space: nowrap;
}

/* Conteneur pour fixer une taille et centrer l'image */
.image-container {
  width: 600px; /* Taille fixe */
  height: 350px; /* Hauteur fixe */
  position: relative;
  display: flex;
  justify-content: center;
  align-items: center;
  background: #ddd;
  border-radius: 10px;
  overflow: hidden;
}

.carousel__image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.delete-btn {
  position: absolute;
  top: 10px;
  right: 10px;
  background: rgba(255, 0, 0, 0.8);
  color: white;
  border: none;
  padding: 5px 10px;
  border-radius: 50%;
  font-size: 18px;
  cursor: pointer;
  transition: 0.3s;
}

.delete-btn:hover {
  background: red;
}

/* Groupe de boutons en bas à droite */
.image-action-buttons {
  position: absolute;
  bottom: 10px;
  right: 10px;
  display: flex;
  gap: 10px;
  z-index: 10;
}

.action-btn {
  background: rgba(0, 0, 0, 0.7);
  color: white;
  border: none;
  padding: 8px 12px;
  border-radius: 50%;
  font-size: 18px;
  cursor: pointer;
  transition: 0.3s;
}

.action-btn:hover {
  background: black;
  transform: scale(1.1);
}

.metadata-btn {
  background: rgba(0, 100, 200, 0.8);
  font-size: 20px;
}

.metadata-btn:hover {
  background: rgb(0, 100, 200);
}

/* Conteneur pour les métadonnées */
.metadata-container {
  width: 100%;
  max-width: 600px;
  margin-top: 20px;
  border: 2px solid #007bff;
  border-radius: 8px;
  padding: 15px;
  background-color: #f8f9fa;
}

/* Bouton supplémentaire pour les métadonnées */
.metadata-button-container {
  display: flex;
  justify-content: center;
  margin-top: 15px;
}

.metadata-big-btn {
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 5px;
  padding: 10px 20px;
  font-size: 16px;
  cursor: pointer;
  transition: background-color 0.3s;
  font-weight: bold;
}

.metadata-big-btn:hover {
  background-color: #0056b3;
}

/* Miniatures avec défilement horizontal */
.carousel__thumbnails {
  display: flex;
  justify-content: flex-start;
  gap: 10px;
  padding-top: 20px;
  overflow-x: auto;  /* Permet le défilement horizontal */
  width: 100%;
  max-width: 900px;  /* Fixe la largeur pour un affichage optimal */
}

.thumbnail-image {
  width: 80px;
  height: 80px;
  object-fit: cover;
  cursor: pointer;
  transition: all 300ms ease-in-out;
  border: 2px solid transparent;
}

.selected-thumbnail {
  border: 2px solid #007bff;
  transform: scale(1.1);
}

.upload-btn {
  margin-top: 20px;
  background-color: #007bff;
  color: white;
  border: none;
  padding: 10px 20px;
  border-radius: 4px;
  cursor: pointer;
  font-size: 16px;
  transition: 0.3s;
}

.upload-btn:hover {
  background-color: #0056b3;
}
</style>
