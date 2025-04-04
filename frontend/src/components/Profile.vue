<template>
 <div class="profile">
   <h1>Mon Profil</h1>
   <div v-if="user">
     <img v-if="user.profilePhoto" :src="user.profilePhoto" alt="Photo de profil" class="profile-photo"/>
     <p><strong>Nom d'utilisateur :</strong> {{ user.username }}</p>
     <p><strong>Membre depuis :</strong> {{ user.membreDepuis }}</p>
     <p><strong>Date d'inscription :</strong> {{ formatDate(user.dateDinscription) }}</p>
   </div>
   <div v-else>
     <p>Chargement des informations...</p>
   </div>
 </div>
</template>

<script setup>
import { ref, onMounted } from "vue";
import { api } from '../http-api';

const user = ref(null);

const formatDate = (date) => new Date(date).toLocaleDateString("fr-FR");

onMounted(async () => {
 try {
   const response = await api.getProfile();
   user.value = response;
 } catch (error) {
   console.error("Erreur lors de la récupération du profil :", error);
 }
});
</script>


<style scoped>
.profile {
 max-width: 500px;
 margin: auto;
 text-align: center;
}

.profile-photo {
 width: 150px;
 height: 150px;
 border-radius: 50%;
 object-fit: cover;
 margin-bottom: 10px;
}
</style>
