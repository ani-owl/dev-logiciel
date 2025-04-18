<script setup lang="ts">
import { ref, computed } from 'vue';
import { api } from '../http-api';
import type { ImageType } from '../image';
import Image from './Image.vue';
import ImageMetadata from './ImageMetadata.vue';

// État
const imageList = ref<ImageType[]>([]);
const selectedImage = ref<ImageType | null>(null);
const similarImages = ref<ImageType[]>([]);
const props = defineProps<{ filteredImages: ImageType[] }>();
// Nouveaux états pour le descripteur et le nombre d'images similaires
const similarityDescriptor = ref('hue'); // Par défaut : hue
const similarityCount = ref(5); // Par défaut : 5
const showMetadata = ref(false); // Pour afficher/masquer les métadonnées

// Sélection d'une image
const selectImage = async (image: ImageType) => {
  selectedImage.value = image; // Update the selected image
  showMetadata.value = false; // Réinitialiser l'état des métadonnées
  try {
    await loadSimilarImages(); // Load similar images
  } catch (e) {
    console.error("Failed to load similar images:", e);
  }
};

// Toggle pour afficher/masquer les métadonnées
const toggleMetadata = () => {
  showMetadata.value = !showMetadata.value;
};

// Charger les images similaires
const loadSimilarImages = async () => {
  if (!selectedImage.value) return;

  try {
    similarImages.value = await api.getSimilarImageList(
      selectedImage.value.id,
      similarityCount.value, // Utilise le nombre d'images spécifié
      similarityDescriptor.value // Utilise le descripteur sélectionné
    );
  } catch (e) {
    if (e instanceof Error) {
      console.error("Erreur chargement images similaires :", e.message);
    } else {
      console.error("Erreur inconnue lors du chargement des images similaires.");
    }
    similarImages.value = []; // Réinitialiser la liste en cas d'erreur
  }
};

// Navigation entre les images
const navigateImage = (direction: 'prev' | 'next') => {
  if (!selectedImage.value) {
    console.error("No image is currently selected.");
    return;
  }

  // Find the index of the currently selected image in filteredImages
  const currentIndex = props.filteredImages.findIndex(image => image.id === selectedImage.value?.id);

  if (currentIndex === -1) {
    console.error("Selected image not found in the filtered images.");
    return;
  }

  // Calculate the new index
  let newIndex = direction === 'prev' ? currentIndex - 1 : currentIndex + 1;

  // Handle wrap-around
  if (newIndex < 0) {
    newIndex = props.filteredImages.length - 1; // Go to the last image
  } else if (newIndex >= props.filteredImages.length) {
    newIndex = 0; // Go to the first image
  }

  console.log(`Navigating to ${direction} image:`, props.filteredImages[newIndex]);

  // Update the selected image
  selectImage(props.filteredImages[newIndex]);
};
const downloadImage = async (id: number, name: string) => {
  try {
    const imageBlob = await api.getImage(id);
    const url = URL.createObjectURL(imageBlob);

    // Create a temporary link element to trigger the download
    const link = document.createElement('a');
    link.href = url;
    link.download = name;
    document.body.appendChild(link);
    link.click();
    document.body.removeChild(link);

    // Revoke the object URL to free up memory
    URL.revokeObjectURL(url);
  } catch (e) {
    if (e instanceof Error) {
      console.error('Failed to download image:', e.message);
    } else {
      console.error('Failed to download image: Unknown error');
    }
  }
};
const deleteImage = async () => {
  if (!selectedImage.value) return;

  try {
    await api.deleteImage(selectedImage.value.id);

    // Supprimer de la liste
    imageList.value = imageList.value.filter(
      img => img.id !== selectedImage.value?.id
    );

    // Fermer la modale
    selectedImage.value = null;
  } catch (e) {
    if (e instanceof Error) {
      console.error('Erreur lors de la suppression:', e.message);
    } else {
      console.error('Erreur inconnue lors de la suppression.');
    }
  }
};

</script>

<template>
  
    <!--<h1>🔍 Rechercher une Image</h1>-->


    <!-- Liste des images -->
    <div class="image-wall">
      <div
        v-for="image in filteredImages"
        :key="image.id"
        class="image-item"
        @click="selectImage(image)"
      >
        <Image :id="image.id" />
        <button
          class="download-button"
          @click.stop="downloadImage(image.id, image.name)"
        >
          ⭳
        </button>
      </div>
    </div>

    <!-- Détail de l'image sélectionnée dans une modale -->
    <div v-if="selectedImage" class="overlay" @click.self="selectedImage = null">
      
      <button @click="selectedImage = null" class="close-cross">X</button>
      <div class="modal-content">
        <!-- Buttons for actions -->
        <div class="action-buttons">
          <!-- Delete button -->
          <button @click="deleteImage" class="action-button delete-button">Delete</button>

          

          <!-- Static download button -->
          <button
            class="action-button download-button-static"
            @click="downloadImage(selectedImage.id, selectedImage.name)"
          >
          ⭳ Download
          </button>
        </div>

        <!-- Navigation arrows -->
        <button class="arrow left-arrow" @click="navigateImage('prev')">❮</button>
        <button class="arrow right-arrow" @click="navigateImage('next')">❯</button>
        <br>
        <!--<h2>{{ selectedImage.name }}</h2>-->
        <Image :id="selectedImage.id" class="modal-image" />
        
        <!-- Metadata button -->
        <button @click="toggleMetadata" class="action-button metadata-button">
            {{ showMetadata ? 'Masquer métadonnées' : 'Vue/modify metadata' }}
          </button>

        <!-- Affichage des métadonnées -->
        <div v-if="showMetadata && selectedImage" class="metadata-container">
          <ImageMetadata :imageId="selectedImage?.id ?? 0" />
        </div>

        <!-- Dropdown menu for descriptor -->
        <div class="filter-menu">
          <select
            id="descriptor"
            v-model="similarityDescriptor"
            @change="loadSimilarImages"
            class="filter-dropdown"
          >
            <option value="hue">HueSat</option>
            <option value="rgb">RGB</option>
          </select>
        </div>

        <!-- Liste des images similaires -->
        <h3>More like this</h3>
        <div class="similar-thumbs">
          <div
            v-for="image in similarImages"
            :key="image.id"
            class="image-item"
            @click="selectImage(image)"
          >
            <Image :id="image.id" />
            <!--<p class="image-name">{{ image.name }}</p>-->
          </div>
        </div>

      </div>
    </div>
      <!-- Nouvelle boîte flottante pour les métadonnées -->
  <div v-if="showMetadata" class="metadata-overlay" @click.self="toggleMetadata">
    <div class="metadata-modal">
      <button @click="toggleMetadata" class="close-cross">X</button>
      <h3>Image Metadata</h3>
      <ImageMetadata :imageId="selectedImage?.id ?? 0" />
    </div>
  </div>
</template>
<style scoped>
/*.user-page {
  max-width: 1000px;
  margin: auto;
  text-align: center;
  padding: 40px 20px;
  position: relative;
}*/

h1 {
  font-size: 28px;
  margin-bottom: 20px;
  color: #333;
}



/* Styles pour le menu dans la boîte flottante */
.filter-menu {
  display: flex;
  flex-direction: column;
  align-items: end;
  margin-bottom: 20px;
  gap: 10px;
}

.filter-dropdown {
  padding: 10px;
  font-size: 16px;
  border-radius: 8px;
  border: 1px solid #ccc;
  width: 200px;
}

.image-wall {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 20px;
  z-index: 1;
}

.image-item {
  background: #f5f5f5;
  padding: 10px;
  border-radius: 12px;
  box-shadow: 0 1px 4px rgba(0,0,0,0.1);
  transition: transform 0.2s ease;
  cursor: pointer;
}

.image-item:hover {
  transform: scale(1.02);
}

/*.image-name {
  margin-top: 10px;
  font-size: 14px;
  color: #555;
}*/

/* MODALE : overlay de l'image sélectionnée */
.overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  backdrop-filter: blur(5px);
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 10;
  display: flex;
  justify-content: center;
  align-items: center;
}

.modal-content {
  background: white;
  padding: 20px;
  border-radius: 16px;
  width: 800px;
  height: 90%;
  overflow-y: auto;
  box-shadow: 0 0 20px rgba(0,0,0,0.3);
  z-index: 11;
  text-align: center;
  position: relative;
}

.modal-image {
  max-width: 100%;
  max-height: 70vh; /* or adjust to fit within modal */
  height: auto;
  width: auto;
  display: block;
  margin: 0 auto 20px;
  border-radius: 0px;
  box-shadow: 0 2px 10px rgba(0,0,0,0.3);
  object-fit: contain;
}


/* Navigation arrows */
.arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  background-color: rgba(0, 0, 0, 0.5);
  color: white;
  border: none;
  border-radius: 50%;
  width: 40px;
  height: 40px;
  font-size: 20px;
  cursor: pointer;
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 12;
}

.left-arrow {
  left: 10px;
}

.right-arrow {
  right: 10px;
}

.arrow:hover {
  background-color: rgba(0, 0, 0, 0.8);
}

.similar-thumbs {
  display: flex;
  flex-wrap: wrap;
  justify-content: center;
  gap: 16px;
}

.similar-thumbs .image-item {
  width: 140px;
  cursor: pointer;
}

.similar-thumbs .image-item img {
  width: 100%;
  border-radius: 10px;
}

/* Croix pour fermer la boîte flottante */
/* Croix pour fermer la boîte flottante */
.close-cross {
  position: absolute;
  top: 10px; /* au lieu de -20px */
  right: 150px; /* au lieu de left: -20px */
  background-color: transparent;
  color: white;
  border: none;
  font-size: 24px;
  font-weight: bold;
  cursor: pointer;
  z-index: 12;
  transition: color 0.3s ease;
}



/* Download button for images in the image wall */
.download-button {
  position: absolute;
  bottom: 10px;
  right: 10px;
  padding: 8px 16px;
  background-color:transparent; /* Green background */
  color: white;
  border: none; /* Optional: Add a white border for better visibility */
  border-radius: 5px; /* Rounded corners */
  font-size: 25px;
  font-weight: bold;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px; /* Space between icon and text */
  opacity: 0; /* Hidden by default */
  transition: opacity 0.3s ease, background-color 0.3s ease;
}

.image-item:hover .download-button {
  opacity: 1; /* Show on hover */
}

.download-button:hover {
  color: #f0f0f0; /* Slightly lighter white on hover */
  border-color: #f0f0f0;  /* Darker green on hover */
}

.download-button:active {
  color: #e0e0e0; /* Slightly darker white when clicked */
  border-color: #e0e0e0; /* Even darker green when clicked */
}

/* Static download button in the modal */
.download-button-static {
  position: absolute;
  top: 10px; /* Position at the top-right corner of the modal */
  right: 10px;
  padding: 10px 15px;
  background-color:rgb(113, 217, 252) ;/* Transparent background */
  color: white; /* White text */
  border: 2px solid rgb(130, 213, 248); /* Optional: Add a white border for better visibility */
  border-radius: 5px; /* Rounded corners */
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 8px; /* Space between icon and text */
  transition: color 0.3s ease, border-color 0.3s ease;
}

.download-button-static:hover {
  color: #f0f0f0; /* Slightly lighter white on hover */
  border-color: #f0f0f0; /* Change border color on hover */
}

.download-button-static:active {
  color: #e0e0e0; /* Slightly darker white when clicked */
  border-color: #e0e0e0; /* Change border color when clicked */
}
.delete-button {
  position: absolute;
  top: 10px;
  left: 10px;
  background-color: rgb(113, 217, 252);
  color: rgb(255, 255, 255);
  border: none;
  border-radius: 5px;
  padding: 10px 15px;
  font-size: 16px;
  font-weight: bold;
  cursor: pointer;
  transition: background-color 0.3s ease;
}

.action-buttons {
  display: flex;
  justify-content: space-between;
  width: 100%;
  margin-bottom: 15px;
}

.action-button {
  padding: 8px 15px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  font-weight: bold;
  transition: background-color 0.3s;
}

.metadata-button {
  background-color: rgb(113, 217, 252);
  color: white;
}

.metadata-button:hover {
  background-color: #9dc2ea;
}

.metadata-container {
  width: 100%;
  margin: 20px 0;
  border: 2px solid #007bff;
  border-radius: 8px;
  padding: 15px;
  background-color: #e1ecf8;
}
/* Nouvelle boîte flottante pour les métadonnées */
.metadata-overlay {
  position: fixed;
  top: 0;
  left: 0;
  width: 100vw;
  height: 100vh;
  backdrop-filter: blur(5px);
  background-color: rgba(0, 0, 0, 0.5);
  z-index: 20;
  display: flex;
  justify-content: center;
  align-items: center;
}

.metadata-modal {
  background: white;
  padding: 20px;
  border-radius: 16px;
  width: 400px;
  height: auto;
  box-shadow: 0 0 20px rgba(0, 0, 0, 0.3);
  text-align: center;
  position: relative;
}

.metadata-modal h3 {
  margin-bottom: 20px;
}

.metadata-modal .close-cross {
  position: absolute;
  top: 10px;
  right: 10px;
  background-color: transparent;
  color: black;
  border: none;
  font-size: 24px;
  font-weight: bold;
  cursor: pointer;
}

</style>