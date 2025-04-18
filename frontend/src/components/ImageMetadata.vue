<template>
  <div class="image-metadata">
    <div v-if="loading" class="loading">
      Chargement des métadonnées...
    </div>
    <div v-else-if="error" class="error">
      {{ error }}
    </div>
    <div v-else class="metadata-form">
      <h3>Métadonnées de l'image</h3>
      
      <div class="form-group">
        <label for="description">Description:</label>
        <textarea 
          id="description" 
          v-model="metadata.description" 
          class="form-control"
          :readonly="!isEditing"
          rows="3"
        ></textarea>
      </div>
      
      <div class="form-group">
        <label for="tags">Tags (séparés par des virgules):</label>
        <input 
          type="text" 
          id="tags" 
          v-model="metadata.tags" 
          class="form-control"
          :readonly="!isEditing"
        />
      </div>
      
      <div class="form-group">
        <label for="category">Catégorie:</label>
        <input 
          type="text" 
          id="category" 
          v-model="metadata.category" 
          class="form-control"
          :readonly="!isEditing"
        />
      </div>
      
      <div class="actions">
        <button v-if="!isEditing" @click="startEditing" class="btn btn-primary">
          Modifier
        </button>
        <template v-else>
          <button @click="saveMetadata" class="btn btn-success" :disabled="saving">
            {{ saving ? 'Enregistrement...' : 'Enregistrer' }}
          </button>
          <button @click="cancelEditing" class="btn btn-secondary" :disabled="saving">
            Annuler
          </button>
        </template>
      </div>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref, reactive, onMounted, watch } from 'vue';
import { api } from '../http-api';

export default defineComponent({
  name: 'ImageMetadata',
  props: {
    imageId: {
      type: Number,
      required: true
    }
  },
  setup(props) {
    const loading = ref(true);
    const error = ref<string | null>(null);
    const isEditing = ref(false);
    const saving = ref(false);
    
    const metadata = reactive({
      description: '',
      tags: '',
      category: ''
    });
    
    const originalMetadata = reactive({
      description: '',
      tags: '',
      category: ''
    });
    
    const fetchMetadata = async () => {
      loading.value = true;
      error.value = null;
      
      try {
        const response = await api.getImageMetadata(props.imageId);
        metadata.description = response.description || '';
        metadata.tags = response.tags || '';
        metadata.category = response.category || '';
        
        // Sauvegarder une copie des données originales
        originalMetadata.description = metadata.description;
        originalMetadata.tags = metadata.tags;
        originalMetadata.category = metadata.category;
        
      } catch (err) {
        console.error("Erreur lors du chargement des métadonnées:", err);
        error.value = "Impossible de charger les métadonnées de l'image.";
      } finally {
        loading.value = false;
      }
    };
    
    const startEditing = () => {
      isEditing.value = true;
    };
    
    const cancelEditing = () => {
      // Restaurer les valeurs originales
      metadata.description = originalMetadata.description;
      metadata.tags = originalMetadata.tags;
      metadata.category = originalMetadata.category;
      isEditing.value = false;
    };
    
    const saveMetadata = async () => {
      saving.value = true;
      error.value = null;
      
      try {
        await api.updateImageMetadata(props.imageId, {
          description: metadata.description,
          tags: metadata.tags,
          category: metadata.category
        });
        
        // Mettre à jour les valeurs originales après la sauvegarde
        originalMetadata.description = metadata.description;
        originalMetadata.tags = metadata.tags;
        originalMetadata.category = metadata.category;
        
        isEditing.value = false;
      } catch (err) {
        console.error("Erreur lors de la mise à jour des métadonnées:", err);
        error.value = "Impossible de sauvegarder les modifications.";
      } finally {
        saving.value = false;
      }
    };
    
    // Charger les métadonnées lorsque le composant est monté
    onMounted(fetchMetadata);
    
    // Recharger les métadonnées si l'ID de l'image change
    watch(() => props.imageId, () => {
      fetchMetadata();
    });
    
    return {
      loading,
      error,
      metadata,
      isEditing,
      saving,
      startEditing,
      cancelEditing,
      saveMetadata
    };
  }
});
</script>

<style scoped>
.image-metadata {
  margin: 20px 0;
  padding: 15px;
  border: 1px solid #ddd;
  border-radius: 5px;
  background-color: #f9f9f9;
}

.form-group {
  margin-bottom: 15px;
}

.form-group label {
  display: block;
  margin-bottom: 5px;
  font-weight: bold;
}

.form-control {
  width: 100%;
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

.actions {
  margin-top: 20px;
}

.btn {
  padding: 8px 15px;
  border: none;
  border-radius: 4px;
  cursor: pointer;
  margin-right: 10px;
}

.btn-primary {
  background-color: #007bff;
  color: white;
}

.btn-success {
  background-color: #28a745;
  color: white;
}

.btn-secondary {
  background-color: #6c757d;
  color: white;
}

.loading, .error {
  padding: 10px;
  text-align: center;
}

.error {
  color: #721c24;
  background-color: #f8d7da;
  border: 1px solid #f5c6cb;
  border-radius: 4px;
}
</style> 