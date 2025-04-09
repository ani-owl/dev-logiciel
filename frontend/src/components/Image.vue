<template>
  <img :src="imageSrc" :alt="`Image ${id}`" class="image"/>
</template>

<script setup lang="ts">
import { ref, watch, onMounted } from 'vue';
import { api } from '../http-api';

const props = defineProps<{ id: number }>();
const imageSrc = ref('');

// Function to load the image
const loadImage = () => {
  api.getImage(props.id)
    .then((data: Blob) => {
      const url = URL.createObjectURL(data);
      console.log("Image BLOB:", data);
      console.log("Image URL:", url);
      imageSrc.value = url;
    })
    .catch(e => {
      console.log("Erreur lors du chargement de l'image :", e.message);
    });
};

// Load the image when the component is mounted
onMounted(() => {
  loadImage();
});

// Watch for changes in the `id` prop and reload the image
watch(() => props.id, () => {
  loadImage();
});
</script>

<style scoped>
.image {
  width: 100%;
  height: 100%;
  object-fit: cover; /* Ensure the image fills the thumbnail completely */
  object-position: center;
  border-radius: 8px;
}
</style>
