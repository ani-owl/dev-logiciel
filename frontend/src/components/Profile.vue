<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../authStore';
import { api } from '../http-api';  // Importer l'API pour les requêtes

const router = useRouter();
const authStore = useAuthStore();

// Si pas de token/user en localStorage, redirige vers /login
if (!authStore.isAuthenticated) {
  authStore.initializeFromStorage(); // pour être sûr
  if (!authStore.isAuthenticated) {
    router.push('/login');
  }
}

const userProfile = computed(() => authStore.user);

const formattedDate = computed(() => {
  if (!userProfile.value.dateInscription) return '';
  const date = new Date(userProfile.value.dateInscription);
  return date.toLocaleDateString('fr-FR');
});

// Fonction pour gérer la déconnexion
const logout = () => {
  if (window.confirm("Êtes-vous sûr de vouloir vous déconnecter ?")) {
    authStore.logout();
    router.push('/login');
  }
};

// Cette fonction va récupérer les infos utilisateur depuis l'API si elles ne sont pas déjà dans le store
const fetchUserProfile = async () => {
  try {
    if (!userProfile.value || !userProfile.value.username) {
      const profileData = await api.getUserProfile();
      authStore.setUser(profileData); // Met à jour le store avec les données
    }
  } catch (error) {
    console.error("Erreur lors de la récupération du profil :", error);
    router.push('/login'); // Redirige vers /login si l'API échoue
  }
};

// On appelle la fonction au montage du composant
onMounted(() => {
  fetchUserProfile();
});

const getImageUrl = (imagePath: string) => {
  const url = `http://localhost:8084/upload/photo_profile/${imagePath}`;
  console.log("URL générée pour l'image :", url);
  return url;
};

const onImageError = (event: Event) => {
  console.error("Erreur lors du chargement de l'image :", event);
};
</script>


<template>
  <div v-if="userProfile" class="profile-container">
    <div class="profile-content">

      <p v-if="userProfile.profilePicturePath">
        Chemin de l'image : {{ getImageUrl(userProfile.profilePicturePath) }}
      </p>
      
      <img v-if="userProfile.profilePicturePath"
        :src="(userProfile.profilePicturePath)"  
        alt="Photo de profil"
        class="profile-picture"
        @error="onImageError"

      />
      <h2>{{ userProfile.username }}</h2>
      <p>Email : {{ userProfile.email }}</p>
      <p>Inscrit le : {{ formattedDate }}</p>

      <!-- Affichage de l'id -->
      <p>ID Utilisateur : {{ userProfile.id }}</p>

      <!-- Affichage des rôles -->
      <p>Rôles : 
        <span v-for="(role, index) in userProfile.roles" :key="index">
          {{ role }}<span v-if="index !== userProfile.roles.length - 1">, </span>
        </span>
      </p>

      <!-- Bouton vers l'accueil -->
<button @click="router.push('/')" class="home-button">
  <i class="fa fa-home"></i> Accueil
</button>

<!-- Bouton pour aller à la page de mise à jour -->
<button @click="router.push('/update-profile')" class="edit-profile-button">
  <i class="fa fa-edit"></i> Modifier le profil
</button>



      <!-- Bouton de déconnexion avec une icône -->
      <button @click="logout" class="logout-button">
        <i class="fa fa-sign-out"></i> Déconnexion
      </button>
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

/* Style du bouton de déconnexion */
.logout-button {
  margin-top: 20px;
  padding: 10px 20px;
  background-color: #ff4f5a;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
  display: flex;
  align-items: center;
}

.logout-button:hover {
  background-color: #ff1f30;
}

.logout-button i {
  margin-right: 8px;
}

.home-button {
  margin-top: 10px;
  padding: 10px 20px;
  background-color: #4CAF50;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}
.home-button:hover {
  background-color: #45a049;
}

.edit-profile-button {
  margin-top: 10px;
  padding: 10px 20px;
  background-color: #007BFF;
  color: white;
  border: none;
  border-radius: 5px;
  cursor: pointer;
}
.edit-profile-button:hover {
  background-color: #0056b3;
}


</style>
