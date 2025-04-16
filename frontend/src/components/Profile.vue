<script setup lang="ts">
import { computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../authStore';
import { api } from '../http-api';

const router = useRouter();
const authStore = useAuthStore();

if (!authStore.isAuthenticated) {
  authStore.initializeFromStorage();
  if (!authStore.isAuthenticated) {
    router.push('/login');
  }
}

const userProfile = computed(() => authStore.user);

// Calcule le temps depuis l'inscription sous forme lisible
const inscriptionDepuis = computed(() => {
  if (!userProfile.value.dateInscription) return '';
  const dateInscription = new Date(userProfile.value.dateInscription);
  const now = new Date();
  const diff = now.getTime() - dateInscription.getTime();

  const minutes = Math.floor(diff / 60000);
  const hours = Math.floor(diff / 3600000);
  const days = Math.floor(diff / 86400000);
  const months = Math.floor(days / 30);
  const years = Math.floor(months / 12);

  if (minutes < 1) return 'Utilisateur depuis moins d’une minute';
  if (minutes === 1) return 'Utilisateur depuis 1 minute';
  if (minutes < 60) return `Utilisateur depuis ${minutes} minutes`;
  if (hours === 1) return 'Utilisateur depuis 1 heure';
  if (hours < 24) return `Utilisateur depuis ${hours} heures`;
  if (days === 1) return 'Utilisateur depuis 1 jour';
  if (days < 30) return `Utilisateur depuis ${days} jours`;
  if (months === 1) return 'Utilisateur depuis 1 mois';
  if (months < 12) return `Utilisateur depuis ${months} mois`;
  if (years === 1) return 'Utilisateur depuis 1 an';
  return `Utilisateur depuis ${years} ans`;
});

const logout = () => {
  if (window.confirm("Êtes-vous sûr de vouloir vous déconnecter ?")) {
    authStore.logout();
    router.push('/login');
  }
};

const fetchUserProfile = async () => {
  try {
    if (!userProfile.value || !userProfile.value.username) {
      const profileData = await api.getUserProfile();
      authStore.setUser(profileData);
    }
  } catch (error) {
    console.error("Erreur lors de la récupération du profil :", error);
    router.push('/login');
  }
};

onMounted(() => {
  fetchUserProfile();
});

const getImageUrl = (imagePath: string) => {
  return imagePath ? `upload/photo_profile/${imagePath}` : '../assets/default-profile.png';
};

const onImageError = (event: Event) => {
  (event.target as HTMLImageElement).src = '/default-profile.png';
};

</script>

<template>
  <div v-if="userProfile" class="profile-container">
    <div class="profile-header">
      <!-- Bouton Accueil intégré en haut à gauche -->
      <button @click="router.push('/')" class="header-home-button">
        <i class="fa fa-home"></i> Accueil
      </button>

      <img
        :src="getImageUrl(userProfile.profilePicturePath)"
        alt="Photo de profil"
        class="profile-picture"
        @error="onImageError"
      />
    </div>

    <div class="profile-content">
      <h2>{{ userProfile.username }}</h2>
      <p>{{ userProfile.email }}</p>
      <p>{{ inscriptionDepuis }}</p>
    </div>

    <!-- Modifier le profil en bas gauche -->
    <button @click="router.push('/update-profile')" class="bottom-left">
      <i class="fa fa-pencil-alt"></i> Modifier le profil
    </button>

    <!-- Déconnexion en bas droite -->
    <button @click="logout" class="bottom-right">
      <i class="fa fa-sign-out-alt"></i> Déconnexion
    </button>
  </div>

  <div v-else class="loading">Chargement du profil...</div>
</template>

<style scoped>
.profile-container {
  position: relative;
  max-width: 600px;
  margin: 4rem auto;
  background-color: #fff;
  border-radius: 20px;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
  overflow: hidden;
  font-family: 'Segoe UI', sans-serif;
  padding-bottom: 4rem;
}

.profile-header {
  background: linear-gradient(135deg, #d3cce3, #e9e4f0);
  height: 160px;
  border-bottom-left-radius: 100% 50%;
  border-bottom-right-radius: 100% 50%;
  display: flex;
  justify-content: center;
  align-items: center;
  position: relative;
  z-index: 1;
}

/* Bouton Accueil dans le header */
.header-home-button {
  position: absolute;
  top: 15px;
  left: 20px;
  background: none;
  border: none;
  color: #333;
  font-size: 0.95rem;
  cursor: pointer;
  display: flex;
  align-items: center;
  gap: 0.4rem;
}

.header-home-button:hover {
  color: #007BFF;
}

.profile-picture {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  object-fit: cover;
  border: 5px solid #fff;
  background-color: #f0f0f0;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.2);
  position: absolute;
  bottom: -60px;
  z-index: 2;
}

.profile-content {
  padding: 5rem 2rem 2rem;
  text-align: center;
}

h2 {
  font-size: 1.8rem;
  color: #333;
  font-weight: bold;
}

.profile-content p {
  margin: 0.3rem 0;
  color: #666;
  font-size: 1rem;
}

/* Boutons bas */
button {
  background: none;
  color: #333;
  border: none;
  font-size: 0.95rem;
  cursor: pointer;
  display: inline-flex;
  align-items: center;
  gap: 0.5rem;
  transition: color 0.3s ease;
  padding: 8px;
}

button:hover {
  color: #007BFF;
}

.bottom-left {
  position: absolute;
  bottom: 10px;
  left: 20px;
}

.bottom-right {
  position: absolute;
  bottom: 10px;
  right: 20px;
}

.loading {
  text-align: center;
  margin-top: 50px;
  font-size: 1.2rem;
  color: #555;
}
</style>
