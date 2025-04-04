<template>
  <div class="search-container">
    <h3>Recherche d'images</h3>
    
    <div class="search-form">
      <div class="form-group">
        <label for="tagSearch">Recherche par tags</label>
        <input 
          type="text" 
          id="tagSearch" 
          v-model="searchParams.tags" 
          placeholder="Ex: montagne, ciel, eau" 
          class="form-control"
        />
      </div>
      
      <div class="form-group">
        <label for="categorySearch">Catégorie</label>
        <select id="categorySearch" v-model="searchParams.category" class="form-control">
          <option value="">Toutes les catégories</option>
          <option value="paysage">Paysage</option>
          <option value="portrait">Portrait</option>
          <option value="animal">Animal</option>
          <option value="architecture">Architecture</option>
          <option value="nature">Nature</option>
          <option value="urbain">Urbain</option>
          <option value="autre">Autre</option>
        </select>
      </div>
      
      <div class="form-group">
        <label for="authorSearch">Auteur</label>
        <input 
          type="text" 
          id="authorSearch" 
          v-model="searchParams.author" 
          placeholder="Nom de l'auteur" 
          class="form-control"
        />
      </div>
      
      <div class="form-row">
        <div class="form-group half">
          <label for="dateFrom">Date de début</label>
          <input 
            type="date" 
            id="dateFrom" 
            v-model="searchParams.dateFrom" 
            class="form-control"
          />
        </div>
        
        <div class="form-group half">
          <label for="dateTo">Date de fin</label>
          <input 
            type="date" 
            id="dateTo" 
            v-model="searchParams.dateTo" 
            class="form-control"
          />
        </div>
      </div>
      
      <div class="search-actions">
        <button @click="searchImages" class="search-button">Rechercher</button>
        <button @click="resetSearch" class="reset-button">Réinitialiser</button>
      </div>
    </div>
    
    <div v-if="searchPerformed" class="search-results">
      <div v-if="loading" class="loading">
        Recherche en cours...
      </div>
      
      <div v-else>
        <h4>Résultats de recherche ({{ searchResults.length }} trouvés)</h4>
        
        <div v-if="searchResults.length === 0" class="no-results">
          Aucune image ne correspond à vos critères de recherche.
        </div>
        
        <div v-else class="results-grid">
          <div 
            v-for="image in searchResults" 
            :key="image.id" 
            class="result-item"
            @click="selectImage(image.id)"
          >
            <div class="image-container">
              <img :src="`/images/${image.id}`" alt="Image" class="result-image" />
            </div>
            <div class="image-info">
              <div class="image-name">{{ image.name }}</div>
              <div v-if="image.category" class="image-category">{{ image.category }}</div>
              <div class="image-tags">
                <span 
                  v-for="(tag, index) in image.tags" 
                  :key="index" 
                  class="image-tag"
                >
                  {{ tag }}
                </span>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue';
import { api } from '../http-api';
import type { ImageType } from '../image';

const emit = defineEmits(['imageSelected']);

const searchParams = reactive({
  tags: '',
  category: '',
  author: '',
  dateFrom: '',
  dateTo: ''
});

const searchResults = ref<ImageType[]>([]);
const loading = ref(false);
const searchPerformed = ref(false);

const searchImages = async () => {
  loading.value = true;
  searchPerformed.value = true;
  
  try {
    // Préparer les paramètres de recherche
    const params: Record<string, string> = {};
    
    if (searchParams.tags.trim()) {
      params.tags = searchParams.tags.trim();
    }
    
    if (searchParams.category) {
      params.category = searchParams.category;
    }
    
    if (searchParams.author.trim()) {
      params.author = searchParams.author.trim();
    }
    
    if (searchParams.dateFrom) {
      params.dateFrom = searchParams.dateFrom;
    }
    
    if (searchParams.dateTo) {
      params.dateTo = searchParams.dateTo;
    }
    
    // Effectuer la recherche
    const results = await api.searchImages(params);
    searchResults.value = results;
  } catch (error) {
    console.error('Erreur lors de la recherche d\'images:', error);
    searchResults.value = [];
  } finally {
    loading.value = false;
  }
};

const resetSearch = () => {
  // Réinitialiser les paramètres de recherche
  searchParams.tags = '';
  searchParams.category = '';
  searchParams.author = '';
  searchParams.dateFrom = '';
  searchParams.dateTo = '';
  
  // Réinitialiser les résultats
  searchResults.value = [];
  searchPerformed.value = false;
};

const selectImage = (imageId: number) => {
  emit('imageSelected', imageId);
};
</script>

<style scoped>
.search-container {
  background-color: var(--background-color, #f8f9fa);
  border-radius: 8px;
  padding: 20px;
  margin-bottom: 20px;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
  color: var(--text-color, #333);
}

h3, h4 {
  color: var(--primary-color, #4a5568);
  margin-top: 0;
  margin-bottom: 15px;
}

.search-form {
  margin-bottom: 20px;
}

.form-group {
  margin-bottom: 15px;
}

.form-row {
  display: flex;
  gap: 10px;
}

.half {
  flex: 1;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: 500;
  color: var(--primary-color, #4a5568);
}

.form-control {
  width: 100%;
  padding: 8px 12px;
  border: 1px solid var(--secondary-color, #cbd5e0);
  border-radius: 4px;
  font-size: 14px;
  background-color: var(--background-color, white);
  color: var(--text-color, #333);
}

.search-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.search-button, .reset-button {
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  border: none;
  font-weight: 500;
  transition: background-color 0.3s, transform 0.2s;
}

.search-button {
  background-color: var(--button-background, #4a5568);
  color: var(--button-text, white);
}

.reset-button {
  background-color: var(--secondary-color, #cbd5e0);
  color: var(--text-color, #333);
}

.search-button:hover, .reset-button:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}

.loading {
  text-align: center;
  margin: 20px 0;
  font-style: italic;
  color: var(--secondary-color, #718096);
}

.no-results {
  text-align: center;
  margin: 20px 0;
  color: var(--secondary-color, #718096);
}

.results-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(200px, 1fr));
  gap: 15px;
  margin-top: 20px;
}

.result-item {
  border-radius: 8px;
  overflow: hidden;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
  transition: transform 0.3s;
  cursor: pointer;
  background-color: var(--image-background, white);
}

.result-item:hover {
  transform: translateY(-5px);
  box-shadow: 0 5px 15px rgba(0, 0, 0, 0.1);
}

.image-container {
  height: 150px;
  overflow: hidden;
}

.result-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.image-info {
  padding: 10px;
}

.image-name {
  font-weight: 600;
  margin-bottom: 5px;
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
}

.image-category {
  font-size: 0.9em;
  color: var(--secondary-color, #718096);
  margin-bottom: 5px;
}

.image-tags {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 5px;
}

.image-tag {
  background-color: var(--accent-color, #3182ce);
  color: white;
  padding: 2px 6px;
  border-radius: 10px;
  font-size: 0.75em;
  display: inline-block;
}
</style>
