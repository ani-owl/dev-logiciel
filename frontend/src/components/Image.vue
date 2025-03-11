<template>
  <img :src="imageSrc" :alt="`Image ${id}`" class="image"/>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { api } from '../http-api';

const props = defineProps<{ id: number }>();
const imageSrc = ref('');

onMounted(() => {
  api.getImage(props.id)
    .then((data: Blob) => {
      imageSrc.value = URL.createObjectURL(data);
    })
    .catch(e => {
      console.log(e.message);
    });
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