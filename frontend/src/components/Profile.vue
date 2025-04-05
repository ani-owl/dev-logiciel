<template>
  <div class="profile">
    <h1>Profil de l'utilisateur</h1>
    <div v-if="profile">
      <div class="profile-info">
        <h2>{{ profile.username }}</h2>
        <img v-if="profile.profilePicturePath" :src="profile.profilePicturePath" alt="Image de profil" class="profile-img" />
        <p v-else>Aucune image de profil</p>
      </div>
    </div>
    <div v-else>
      <p>Chargement...</p>
    </div>
  </div>
</template>

<script lang="ts">
import { defineComponent, ref, onMounted } from 'vue';
import { api } from '../http-api'; 

export default defineComponent({
  name: 'Profile',
  setup() {
    const profile = ref<any>(null);
    const token = localStorage.getItem('token');  
    // Fonction pour récupérer le profil
    const fetchProfile = async () => {
      if (token) {
        try {
          const response = await api.getProfile(token);
          profile.value = response;
        } catch (error) {
          console.error('Erreur lors de la récupération du profil:', error);
        }
      } else {
        console.error('Token non trouvé');
      }
    };

    onMounted(() => {
      fetchProfile();
    });

    return {
      profile
    };
  }
});
</script>

<style scoped>
.profile {
  text-align: center;
}

.profile-img {
  width: 150px;
  height: 150px;
  border-radius: 50%;
  object-fit: cover;
  margin-top: 10px;
}
</style>
