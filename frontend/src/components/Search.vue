<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import { api } from '../http-api';
import type { ImageType } from '../image';

const props = defineProps<{ imageList: ImageType[] }>();
const emit = defineEmits(['filtered-images-updated', 'search-by-description']);

// Search state
const searchQuery = ref('');
const searchType = ref('name'); // 'name' ou 'description'

// Computed filtered images pour la recherche locale
const filteredImages = computed(() => {
  if (!searchQuery.value) return props.imageList;
  
  const query = searchQuery.value.toLowerCase();
  return props.imageList.filter(image => {
    if (searchType.value === 'name') {
      return image.name.toLowerCase().includes(query);
    } else if (searchType.value === 'description') {
      return image.description?.toLowerCase().includes(query) || false;
    }
    return false;
  });
});

// Watch pour les recherches locales
watch(filteredImages, (newFilteredImages) => {
  emit('filtered-images-updated', newFilteredImages);
});

// Fonction pour rechercher par API (utile pour les grandes collections)
const searchByDescription = () => {
  if (searchType.value === 'description' && searchQuery.value) {
    emit('search-by-description', searchQuery.value);
  }
};
</script>

<template>
  <section class="hero">
    <div class="hero-content">
      <h1>Explore Beautiful Free Photos</h1>
      <div class="search-bar">
        <select v-model="searchType">
          <option value="name">Nom</option>
          <option value="description">Description</option>
        </select>
        <input
          v-model="searchQuery"
          type="text"
          :placeholder="searchType === 'name' ? 'Rechercher par nom' : 'Rechercher par description'"
          @keyup.enter="searchByDescription"
        />
        <button @click="searchByDescription">🔍</button>
      </div>
    </div>
  </section>
</template>

<style scoped>
.hero {
  background-image: url('/public/sakura.jpg');
  background-size: cover;
  background-position: center;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 150px 20px;
  color: white;
  text-align: center;
}

.hero-content {
  max-width: 800px;
  width: 100%;
}

.hero h1 {
  font-size: 36px;
  margin-bottom: 20px;
  text-shadow: 0 2px 6px rgba(0, 0, 0, 0.4);
}

.search-bar {
  display: flex;
  background: rgba(255, 255, 255, 0.9);
  border-radius: 10px;
  overflow: hidden;
  max-width: 600px;
  margin: 0 auto;
}

.search-bar select,
.search-bar input,
.search-bar button {
  padding: 12px 16px;
  border: none;
  font-size: 16px;
}

.search-bar input {
  flex-grow: 1;
}

.search-bar button {
  cursor: pointer;
  background-color: #72cdfc;
  color: white;
}
</style>