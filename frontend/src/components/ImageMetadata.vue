<template>
  <div class="metadata-container">
    <div v-if="!isEditing" class="metadata-display">
      <h3>{{ imageData?.name }} - Métadonnées</h3>
      <div class="metadata-section">
        <div class="metadata-item">
          <span class="label">Format :</span>
          <span>{{ imageData?.type }}</span>
        </div>
        <div class="metadata-item">
          <span class="label">Taille :</span>
          <span>{{ imageData?.size }}</span>
        </div>
        <div class="metadata-item">
          <span class="label">Date d'ajout :</span>
          <span>{{ formatDate(imageData?.createdAt) }}</span>
        </div>
        <div class="metadata-item" v-if="imageData?.shotDate">
          <span class="label">Date de prise de vue :</span>
          <span>{{ formatDate(imageData?.shotDate) }}</span>
        </div>
        <div class="metadata-item" v-if="imageData?.category">
          <span class="label">Catégorie :</span>
          <span>{{ imageData?.category }}</span>
        </div>
        <div class="metadata-item" v-if="imageData?.author">
          <span class="label">Auteur :</span>
          <span>{{ imageData?.author }}</span>
        </div>
      </div>
      
      <div class="metadata-section" v-if="imageData?.tags && imageData.tags.length > 0">
        <div class="metadata-item">
          <span class="label">Tags :</span>
          <div class="tags-container">
            <span 
              v-for="(tag, index) in imageData.tags" 
              :key="index" 
              class="tag"
            >
              {{ tag }}
            </span>
          </div>
        </div>
      </div>
      
      <div class="metadata-section" v-if="imageData?.description">
        <div class="metadata-item">
          <span class="label">Description :</span>
          <p class="description">{{ imageData?.description }}</p>
        </div>
      </div>
      
      <button @click="startEditing" class="edit-button">Modifier les métadonnées</button>
    </div>
    
    <div v-else class="metadata-form">
      <h3>Modifier les métadonnées</h3>
      <form @submit.prevent="saveMetadata">
        <div class="form-group">
          <label for="category">Catégorie</label>
          <select id="category" v-model="formData.category" class="form-control">
            <option value="">-- Sélectionnez une catégorie --</option>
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
          <label for="tags">Tags (séparés par des virgules)</label>
          <input 
            type="text" 
            id="tags" 
            v-model="formData.tagsInput" 
            placeholder="Ex: montagne, ciel, eau" 
            class="form-control"
          />
        </div>
        
        <div class="form-group">
          <label for="shotDate">Date de prise de vue</label>
          <input 
            type="date" 
            id="shotDate" 
            v-model="formData.shotDate" 
            class="form-control"
          />
        </div>
        
        <div class="form-group">
          <label for="author">Auteur</label>
          <input 
            type="text" 
            id="author" 
            v-model="formData.author" 
            class="form-control"
          />
        </div>
        
        <div class="form-group">
          <label for="description">Description</label>
          <textarea 
            id="description" 
            v-model="formData.description" 
            rows="3" 
            class="form-control"
          ></textarea>
        </div>
        
        <div class="form-actions">
          <button type="submit" class="save-button">Enregistrer</button>
          <button type="button" @click="cancelEditing" class="cancel-button">Annuler</button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted } from 'vue';
import { api } from '../http-api';
import type { ImageType } from '../image';

const props = defineProps<{
  imageId: number
}>();

const emit = defineEmits(['metadataUpdated']);

const imageData = ref<ImageType | null>(null);
const isEditing = ref(false);
const formData = ref({
  category: '',
  tagsInput: '',
  shotDate: '',
  author: '',
  description: ''
});

// Charger les données de l'image
const loadImageData = async () => {
  try {
    const images = await api.getImageList();
    imageData.value = images.find(img => img.id === props.imageId) || null;
    
    // Initialiser les données du formulaire
    if (imageData.value) {
      formData.value.category = imageData.value.category || '';
      formData.value.tagsInput = imageData.value.tags ? imageData.value.tags.join(', ') : '';
      formData.value.shotDate = imageData.value.shotDate ? formatDateForInput(imageData.value.shotDate) : '';
      formData.value.author = imageData.value.author || '';
      formData.value.description = imageData.value.description || '';
    }
  } catch (error) {
    console.error('Erreur lors du chargement des données de l\'image:', error);
  }
};

// Formater la date pour l'affichage
const formatDate = (dateString?: string) => {
  if (!dateString) return 'Non spécifiée';
  
  try {
    const date = new Date(dateString);
    return date.toLocaleDateString('fr-FR');
  } catch (e) {
    return dateString;
  }
};

// Formater la date pour l'input type="date"
const formatDateForInput = (dateString: string) => {
  try {
    const date = new Date(dateString);
    return date.toISOString().split('T')[0];
  } catch (e) {
    return '';
  }
};

// Démarrer l'édition
const startEditing = () => {
  isEditing.value = true;
};

// Annuler l'édition
const cancelEditing = () => {
  isEditing.value = false;
  
  // Réinitialiser les données du formulaire aux valeurs actuelles
  if (imageData.value) {
    formData.value.category = imageData.value.category || '';
    formData.value.tagsInput = imageData.value.tags ? imageData.value.tags.join(', ') : '';
    formData.value.shotDate = imageData.value.shotDate ? formatDateForInput(imageData.value.shotDate) : '';
    formData.value.author = imageData.value.author || '';
    formData.value.description = imageData.value.description || '';
  }
};

// Enregistrer les métadonnées
const saveMetadata = async () => {
  try {
    // Préparer les données à envoyer
    const metadataToUpdate = {
      tags: formData.value.tagsInput,
      category: formData.value.category,
      shotDate: formData.value.shotDate,
      description: formData.value.description,
      author: formData.value.author
    };
    
    // Appeler l'API pour mettre à jour les métadonnées
    await api.updateImageMetadata(props.imageId, metadataToUpdate);
    
    // Recharger les données de l'image
    await loadImageData();
    
    // Informer le composant parent que les métadonnées ont été mises à jour
    emit('metadataUpdated');
    
    // Quitter le mode édition
    isEditing.value = false;
  } catch (error) {
    console.error('Erreur lors de la mise à jour des métadonnées:', error);
    alert('Une erreur est survenue lors de la mise à jour des métadonnées.');
  }
};

// Charger les données de l'image au chargement du composant
onMounted(() => {
  loadImageData();
});

// Réagir aux changements d'imageId
watch(() => props.imageId, () => {
  loadImageData();
});
</script>

<style scoped>
.metadata-container {
  background-color: var(--background-color, #f8f9fa);
  border-radius: 8px;
  padding: 20px;
  margin-top: 20px;
  box-shadow: 0 2px 5px rgba(0, 0, 0, 0.1);
  color: var(--text-color, #333);
}

.metadata-section {
  margin-bottom: 20px;
}

.metadata-item {
  margin-bottom: 10px;
}

.label {
  font-weight: bold;
  margin-right: 5px;
  color: var(--primary-color, #4a5568);
}

.description {
  white-space: pre-line;
  background-color: var(--image-background, #edf2f7);
  padding: 10px;
  border-radius: 4px;
  margin-top: 5px;
}

.tags-container {
  display: flex;
  flex-wrap: wrap;
  gap: 5px;
  margin-top: 5px;
}

.tag {
  background-color: var(--accent-color, #3182ce);
  color: white;
  padding: 3px 8px;
  border-radius: 15px;
  font-size: 0.85em;
  display: inline-block;
}

.form-group {
  margin-bottom: 15px;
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

textarea.form-control {
  resize: vertical;
}

.form-actions {
  display: flex;
  gap: 10px;
  margin-top: 20px;
}

.edit-button, .save-button, .cancel-button {
  padding: 8px 16px;
  border-radius: 4px;
  cursor: pointer;
  border: none;
  font-weight: 500;
  transition: background-color 0.3s, transform 0.2s;
}

.edit-button {
  background-color: var(--button-background, #4a5568);
  color: var(--button-text, white);
}

.save-button {
  background-color: var(--button-background, #38a169);
  color: var(--button-text, white);
}

.cancel-button {
  background-color: var(--button-background, #e53e3e);
  color: var(--button-text, white);
}

.edit-button:hover, .save-button:hover, .cancel-button:hover {
  opacity: 0.9;
  transform: translateY(-1px);
}
</style>
