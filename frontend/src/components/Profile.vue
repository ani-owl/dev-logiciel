<script setup lang="ts">
import { onMounted, ref, computed } from 'vue';
import { useRouter } from 'vue-router';
import { api } from '../http-api';

const userProfile = ref<null | {
  username: string;
  email: string;
  profilePicturePath: string;
  dateInscription: string;
  role: string[];
}>(null);

const router = useRouter();

const fetchUserProfile = async () => {
  try {
    // Vérifie que le token est présent dans le localStorage
    const token = localStorage.getItem("accessToken");
  if (!token) {
    throw new Error("Token absent");
  }
    // Envoi du token dans l'en-tête de la requête
    userProfile.value = await api.getUserProfile();
  } catch (error: any) {
    if (error.response?.status === 401) {
      // L'utilisateur n'est pas authentifié, rediriger vers login
      router.push('/login');
    } else {
      console.error("Erreur lors de la récupération du profil :", error);
    }
  }
};


onMounted(fetchUserProfile);

const formattedDate = computed(() => {
  if (!userProfile.value) return '';
  const date = new Date(userProfile.value.dateInscription);
  return date.toLocaleDateString('fr-FR');
});
</script>

<template>
  <div v-if="userProfile" class="profile-container">
    <div class="profile-content">
      <img
        v-if="userProfile.profilePicturePath"
        :src="`http://localhost:8082/${userProfile.profilePicturePath}`"
        alt="Photo de profil"
        class="profile-picture"
      />
      <h2>{{ userProfile.username }}</h2>
      <p>Email : {{ userProfile.email }}</p>
      <p>Inscrit le : {{ formattedDate }}</p>
      <p>Rôles : {{ userProfile.role.join(', ') }}</p>
    </div>
  </div>

  <div v-else class="loading">Chargement du profil...</div>
</template>


<style scoped>
.profile-container {
  max-width: 600px;
  margin: auto;
  padding: 2rem;
  background: #f9f9f9;
  border-radius: 12px;
  box-shadow: 0 0 10px rgba(0, 0, 0, 0.1);
}

.profile-content {
  text-align: center;
}

.profile-picture {
  width: 150px;
  height: 150px;
  border-radius: 100px;
  object-fit: cover;
  margin-bottom: 1rem;
}

.loading {
  text-align: center;
  margin-top: 50px;
  font-size: 1.2rem;
}
</style>
