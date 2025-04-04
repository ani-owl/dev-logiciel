<template>
  <div class="login-container">
    <h2>Inscription</h2>
    <form @submit.prevent="handleRegister">
      <div class="input-group">
        <label for="username">Nom d'utilisateur</label>
        <input type="text" v-model="username" id="username" required />
      </div>
      <div class="input-group">
        <label for="password">Mot de passe</label>
        <input type="password" v-model="password" id="password" required />
      </div>
      <div class="input-group">
        <label for="confirmPassword">Confirmer le mot de passe</label>
        <input type="password" v-model="confirmPassword" id="confirmPassword" required />
      </div>
      <div class="input-group">
        <label for="profilePicture">Photo de profil</label>
        <input type="file" @change="handleFileChange" id="profilePicture" />
      </div>
      <button type="submit">S'inscrire</button>
      <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
      <div v-if="successMessage" class="success-message">{{ successMessage }}</div>
    </form>

    <p>Vous avez déjà un compte ? <router-link to="/login">Connectez-vous ici</router-link>.</p>
  </div>
</template>

<script>
import { ref } from 'vue';
import { api } from '../http-api'; 

export default {
  name: 'Register',
  setup() {
    const username = ref('');
    const password = ref('');
    const confirmPassword = ref('');
    const profilePicture = ref(null);
    const errorMessage = ref('');
    const successMessage = ref('');

    const handleFileChange = (event) => {
      profilePicture.value = event.target.files[0];
    };

    const handleRegister = async () => {
      if (password.value !== confirmPassword.value) {
        errorMessage.value = "Les mots de passe ne correspondent pas";
        successMessage.value = '';
        return;
      }

      const formData = new FormData();
      formData.append('username', username.value);
      formData.append('password', password.value);
      formData.append('confirmPassword', confirmPassword.value);
      if (profilePicture.value) {
        formData.append('profilePicture', profilePicture.value);
      }

      try {
        const response = await api.register(formData);
        // Affichage du message de succès
        successMessage.value = 'Inscription réussie ! Vous pouvez maintenant vous connecter.';
        errorMessage.value = '';
        // Rediriger vers la page de connexion après une inscription réussie
        setTimeout(() => {
          window.location.href = '/login';
        }, 2000); // Attendre 2 secondes avant de rediriger
      } catch (error) {
        errorMessage.value = 'Erreur lors de l\'inscription. Veuillez réessayer.';
        successMessage.value = '';
      }
    };

    return {
      username,
      password,
      confirmPassword,
      profilePicture,
      errorMessage,
      successMessage,
      handleRegister,
      handleFileChange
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

.success-message {
  color: green;
  margin-top: 10px;
}
</style>
