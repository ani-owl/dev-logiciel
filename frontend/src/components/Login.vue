<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';
import { useRouter } from 'vue-router';
import { useAuthStore } from '../authStore';
import clientImage from '../assets/client02.png';

const router = useRouter();
const authStore = useAuthStore();

const username = ref('');
const password = ref('');
const error = ref('');
const success = ref('');

const handleLogin = async () => {
  try {
    const res = await api.login({ username: username.value, password: password.value });
    
    console.log("Token reçu :", res.accessToken);

     

    localStorage.setItem("accessToken", res.accessToken);
    authStore.login(res);

    //authStore.login(username.value); // Update the auth store
    success.value = "Connexion réussie ! Redirection...";
    error.value = '';

    setTimeout(() => {
      router.push('/profile'); // Redirect to the main page
    }, 1000); // Small delay to show the success message
  } catch (err) {
    error.value = "Échec de la connexion : nom d'utilisateur ou mot de passe invalide.";
    success.value = '';
  }
};
</script>

<template>
  <main class="main-login">
    <section class="section">
      <div class="row justify-content-center align-items-center" style="margin-top: 50px;">
        <div class="col-lg-8">
          <div class="shadow p-3 mb-5 bg-white rounded" style="padding: 20px;">
            <div class="row">
              <div class="col-lg-6 d-flex justify-content-center align-items-center">
                <div class="form form-content">
            <form @submit.prevent="handleLogin">
              <h1 class="login-title">Connexion</h1>

              <div v-if="error" class="alert alert-danger">
                {{ error }}
              </div>
              <div v-if="success" class="alert alert-success">
                {{ success }}
              </div>

              <div class="field input-field">
                <input v-model="username" type="text" placeholder="Nom d'utilisateur" class="input" required autofocus />
              </div>

              <div class="field input-field">
                <input v-model="password" type="password" placeholder="Mot de passe" class="password" required />
              </div>

              <div class="field button-field">
                <button type="submit" class="btn btn-primary">Se connecter</button>
              </div>
            </form>

                  <div class="form-link mt-2 text-center">
                    <span>Vous n'avez pas de compte ? 
                      <a href="/register" class="link signup-link">S'inscrire</a>
                    </span>
                  </div>
                </div>
              </div>

              <div class="col-lg-6 mt-3">
                <img :src="clientImage" alt="Client Image" class="img-fluid" />
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </main>
</template>

<style scoped>
/* Style de la section principale */
.main-login {
  background-color: #f4f6f9;
  padding: 50px 0;
}

/* Style du formulaire */
.form-content {
  max-width: 400px;
  width: 100%;
}

.login-title {
  font-size: 2.5rem;
  font-weight: 600;
  color: #380244; 
  margin-bottom: 20px;
  text-align: center;
}

.field {
  margin-bottom: 20px;
}

.input-field input {
  width: 100%; /* Assurer la largeur de 100% */
  padding: 12px; /* Augmenter la taille pour correspondre à celle du bouton */
  font-size: 1rem;
  border: 1px solid #ccc;
  border-radius: 5px;
}

.input-field input:focus {
  outline: none;
  border-color: #380244;
}

.button-field button {
  width: 100%;  /* Assurer que le bouton occupe toute la largeur disponible */
  padding: 12px; /* Faire correspondre la taille avec les champs */
  background-color: #380244;
  color: white;
  border: none;
  border-radius: 5px;
  font-size: 1rem;
  font-weight: bold;
}

.button-field button:hover {
  background-color: #5c2b8d; /* Légèrement plus foncé au survol */
}

.form-link {
  text-align: center;
  margin-top: 15px;
}

.signup-link {
  color: #380244;
  text-decoration: none;
}

.signup-link:hover {
  text-decoration: underline;
}

/* Style pour l'alerte d'erreur */
.alert-danger {
  background-color: #f8d7da;
  border-color: #f5c6cb;
  color: #380244;
  padding: 10px;
  border-radius: 5px;
}

/* Style pour la section contenant le formulaire et l'image */
.row {
  display: flex;
  justify-content: center;
  align-items: center;
}

/* Style spécifique pour l'image */
.col-lg-6 img {
  width: 100%;
  max-height: 300px;  /* Limite la hauteur de l'image */
  object-fit: contain;  /* Garde les proportions de l'image */
  margin-top: 0;
  margin-left: 20px;  /* Un peu de marge à gauche pour espacer de la colonne de texte */
}

/* Ajustement pour l'alignement vertical */
.col-lg-6 {
  display: flex;
  justify-content: center;
  align-items: center;
}
</style>
