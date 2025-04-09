<script setup lang="ts">
import { ref, computed } from 'vue'
import { api } from '../http-api';
import type { ImageType } from '../image';
import Image from './Image.vue';
import ImageMetadata from './ImageMetadata.vue';
import ImageSearch from './ImageSearch.vue';
import { Carousel, Slide, Pagination } from 'vue3-carousel';
import 'vue3-carousel/dist/carousel.css';

const imageList = ref<ImageType[]>([]);
const selectedImageIndex = ref(0);
const showMetadata = ref(false);
const showSearch = ref(false);
const viewMode = ref('gallery'); // 'gallery' ou 'search'

// L'ID de l'image actuellement sélectionnée
const selectedImageId = computed(() => {
  if (imageList.value.length === 0 || selectedImageIndex.value < 0 || selectedImageIndex.value >= imageList.value.length) {
    return -1;
  }
  return imageList.value[selectedImageIndex.value].id;
});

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
      if (selectedImageIndex.value >= imageList.value.length) {
        selectedImageIndex.value = Math.max(0, imageList.value.length - 1);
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

const selectImage = (index: number) => {
  if (index < 0) {
    selectedImageIndex.value = 0;
  } else if (index >= imageList.value.length) {
    selectedImageIndex.value = imageList.value.length - 1;
  } else {
    selectedImageIndex.value = index;
  }
};

const uploadImage = () => {
  // Pour rediriger vers la page d'upload, par exemple :
  window.location.href = '/upload';  // Assure-toi que la route "/upload" existe dans ton projet
};

const toggleMetadata = () => {
  showMetadata.value = !showMetadata.value;
  // Si on montre les métadonnées, on cache la recherche
  if (showMetadata.value) {
    showSearch.value = false;
  }
};

const toggleSearch = () => {
  showSearch.value = !showSearch.value;
  // Si on montre la recherche, on cache les métadonnées
  if (showSearch.value) {
    showMetadata.value = false;
  }
};

const handleMetadataUpdated = async () => {
  // Rafraîchir la liste des images après la mise à jour des métadonnées
  try {
    const updatedImageList = await api.getImageList();
    imageList.value = updatedImageList;
  } catch (e) {
    console.error('Erreur lors du rafraîchissement de la liste des images:', e);
  }
};

const handleImageSelected = (imageId: number) => {
  // Trouver l'index de l'image sélectionnée
  const index = imageList.value.findIndex(img => img.id === imageId);
  if (index !== -1) {
    selectImage(index);
    showSearch.value = false;
  }
};

</script>

<template>
  <section>
    <div class="container">
      <div class="gallery-header">
        <h2>Galerie d'images</h2>
        <div class="gallery-actions">
          <button @click="toggleMetadata" class="action-btn" :class="{ active: showMetadata }">
            <span class="icon">📋</span> Métadonnées
          </button>
          <button @click="toggleSearch" class="action-btn" :class="{ active: showSearch }">
            <span class="icon">🔍</span> Recherche
          </button>
          <button class="action-btn upload-btn" @click="uploadImage">
            <span class="icon">📤</span> Ajouter
          </button>
        </div>
      </div>

      <ImageSearch 
        v-if="showSearch" 
        @image-selected="handleImageSelected" 
      />
      
      <div class="carousel" v-show="!showSearch">
        <carousel 
          :items-to-show="1" 
          :wrap-around="false" 
          v-model="selectedImageIndex"
          class="carousel__slides"
        >
          <slide v-for="(image, index) in imageList" :key="image.id" class="carousel__slide">
            <div class="image-container">
              <button type="button" @click="deleteImage(image.id)" class="delete-btn">
                ✖
              </button>
              <Image :id="image.id" class="carousel__image" />
              <button type="button" @click="downloadImage(image.id)" class="download-btn">
                ⬇
              </button>
            </div>
          </slide>
        </carousel>

        <!-- Barre fixe avec images défilantes -->
        <ul class="carousel__thumbnails">
          <li v-for="(image, index) in imageList" :key="image.id">
            <label @click="selectImage(index)">
              <Image 
                :id="image.id" 
                class="thumbnail-image"
                :class="{ 'selected-thumbnail': selectedImageIndex === index }"
              />
            </label>
          </li>
        </ul>
        
        <!-- Affichage des métadonnées -->
        <ImageMetadata 
          v-if="showMetadata && selectedImageId !== -1" 
          :image-id="selectedImageId"
          @metadata-updated="handleMetadataUpdated"
        />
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

/* ⬇️ Bouton de téléchargement (en bas à droite) */
.download-btn {
  position: absolute;
  bottom: 10px;
  right: 10px;
  background: rgba(0, 0, 0, 0.6);
  color: white;
  border: none;
  padding: 5px 10px;
  border-radius: 50%;
  font-size: 18px;
  cursor: pointer;
  transition: 0.3s;
}

.download-btn:hover {
  background: black;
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
  border-radius: 5px;
}

.thumbnail-image:hover {
  border-color: blue;
}

.selected-thumbnail {
  border: 3px solid blue;
  transform: scale(1.1);
}

/* 📤 Bouton d'upload */
.upload-btn {
  margin-top: 20px;
  background: #333;
  color: white;
  border: none;
  padding: 12px 20px;
  font-size: 16px;
  border-radius: 8px;
  cursor: pointer;
  transition: 0.3s;
}

.upload-btn:hover {
  background: #555;
}

.gallery-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding: 0 10px;
}

.gallery-header h2 {
  margin: 0;
  color: var(--primary-color, #333);
  font-size: 1.8rem;
}

.gallery-actions {
  display: flex;
  gap: 10px;
}

.action-btn {
  display: flex;
  align-items: center;
  gap: 5px;
  padding: 8px 12px;
  border: none;
  border-radius: 6px;
  background-color: var(--button-background, #333);
  color: var(--button-text, white);
  cursor: pointer;
  transition: all 0.3s ease;
}

.action-btn:hover {
  transform: translateY(-2px);
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.1);
}

.action-btn.active {
  background-color: var(--accent-color, #0056b3);
}

.icon {
  font-size: 1.2em;
}
</style>
