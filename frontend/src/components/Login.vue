<template>
  <div class="login-container">
    <h2>Login</h2>
    <form @submit.prevent="handleLogin">
      <div class="input-group">
        <label for="username">Username</label>
        <input type="text" v-model="username" id="username" required />
      </div>
      <div class="input-group">
        <label for="password">Password</label>
        <input type="password" v-model="password" id="password" required />
      </div>
      <button type="submit">Login</button>
      <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
    </form>
    
    <p>Si vous n'êtes pas inscrit, <router-link to="/register">inscrivez-vous ici</router-link>.</p> <!-- Lien vers la page d'inscription -->
  </div>
</template>

<script>
import { ref } from 'vue';
import { api } from '../http-api'; // Assure-toi d'importer correctement ton fichier API

export default {
  name: 'Login',
  setup() {
    const username = ref('');
    const password = ref('');
    const errorMessage = ref('');

    const handleLogin = async () => {
      try {
        // Appel à l'API de connexion
        const response = await api.login(username.value, password.value);

        // Si la connexion réussie, sauvegarder le token dans le localStorage
        localStorage.setItem('authToken', response.token);

        // Rediriger l'utilisateur vers la page du profil après une connexion réussie
        window.location.href = '/profile'; // Redirection vers le profil
      } catch (error) {
        // Si l'erreur, afficher un message
        errorMessage.value = 'Nom d\'utilisateur ou mot de passe invalide';
      }
    };

    return {
      username,
      password,
      errorMessage,
      handleLogin
    };
  }
};
</script>

<style scoped>
.login-container {
  max-width: 300px;
  margin: 50px auto;
  padding: 20px;
  border: 1px solid #ddd;
  border-radius: 5px;
  text-align: center;
  background-color: #f9f9f9;
}

.input-group {
  margin-bottom: 15px;
  text-align: left;
}

.input-group label {
  display: block;
  font-weight: bold;
  margin-bottom: 5px;
}

.input-group input {
  width: 100%;
  padding: 8px;
  border: 1px solid #ccc;
  border-radius: 4px;
}

button {
  width: 100%;
  padding: 10px;
  background-color: #007bff;
  color: white;
  border: none;
  border-radius: 4px;
  cursor: pointer;
}

button:hover {
  background-color: #0056b3;
}

.error-message {
  color: red;
  margin-top: 10px;
}
</style>
