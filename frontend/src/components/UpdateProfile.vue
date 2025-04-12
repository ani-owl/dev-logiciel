<script setup lang="ts">
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../authStore';
import { api } from '../http-api';

const router = useRouter();
const authStore = useAuthStore();

const username = ref(authStore.user.username);
const email = ref(authStore.user.email);
const photo = ref<File | null>(null);
const error = ref('');
const success = ref('');

const handleSubmit = async () => {
  const formData = new FormData();
  if (username.value) formData.append("username", username.value);
  if (email.value) formData.append("email", email.value);
  if (photo.value) formData.append("photo", photo.value);

  try {
    await api.updateUserProfile(formData);
    success.value = "Profil mis à jour avec succès.";
    setTimeout(() => router.push('/profile'), 2000); // Rediriger vers profil
  } catch (err: any) {
    error.value = err.message || "Erreur lors de la mise à jour";
  }
};

const onFileChange = (e: Event) => {
  const target = e.target as HTMLInputElement;
  if (target.files && target.files.length > 0) {
    photo.value = target.files[0];
  }
};
</script>

<template>
  <div class="update-container">
    <h2>Modifier mon profil</h2>
    <form @submit.prevent="handleSubmit">
      <label>Nom d'utilisateur:</label>
      <input v-model="username" type="text" />

      <label>Email:</label>
      <input v-model="email" type="email" />

      <label>Nouvelle photo de profil:</label>
      <input type="file" @change="onFileChange" />

      <button type="submit">Mettre à jour</button>
    </form>
    <p v-if="error" class="error">{{ error }}</p>
    <p v-if="success" class="success">{{ success }}</p>
  </div>
</template>

<style scoped>
.update-container {
  max-width: 500px;
  margin: auto;
  padding: 2rem;
}
input {
  display: block;
  margin-bottom: 1rem;
  width: 100%;
  padding: 0.5rem;
}
button {
  background-color: #007BFF;
  color: white;
  padding: 0.5rem 1rem;
  border: none;
  border-radius: 5px;
}
.error {
  color: red;
}
.success {
  color: green;
}
</style>
