
<template>
  <main id="main" class="main-login">
    <section class="section">
      <div class="row d-flex justify-content-center align-items-center" style="margin-top: 50px;">
        <div class="col-lg-8">
          <div class="shadow p-3 mb-5 bg-white rounded" style="padding: 20px;">
            <div class="row">
              <div class="col-lg-6 d-flex justify-content-center align-items-center">
                <div class="form form-content">
                  <form @submit.prevent="handleRegister">
                    <h1 class="login-title">Créer un nouveau compte</h1>

                    <!-- Affichage des erreurs -->
                    <div v-if="error" class="alert alert-danger">
                      {{ error }}
                    </div>

                    <!-- Champ nom d'utilisateur -->
                    <div class="field input-field">
                      <input v-model="username" type="text" placeholder="Nom d'utilisateur" class="input" required autofocus />
                    </div>

                    <!-- Champ email -->
                    <div class="field input-field">
                      <input v-model="email" type="email" placeholder="Email" class="input" required />
                    </div>

                    <!-- Champ mot de passe -->
                    <div class="field input-field position-relative">
                      <input 
                        v-model="password" 
                        :type="passwordVisible ? 'text' : 'password'" 
                        placeholder="Mot de passe" 
                        class="password" 
                        required 
                      />
                      <!-- Bouton pour afficher/masquer le mot de passe -->
                      <button type="button" @click="togglePasswordVisibility" class="password-toggle-btn">
                        <span v-if="passwordVisible">👁️</span>
                        <span v-else>🙈</span>
                      </button>
                    </div>

                    <!-- Champ photo -->
                    <div class="field input-field">
                      <input type="file" @change="handleFileChange" class="input" />
                    </div>

                    <!-- Bouton d'inscription -->
                    <div class="field button-field">
                      <button type="submit" class="btn btn-primary">S'inscrire</button>
                    </div>
                  </form>

                  <div class="form-link">
                    <span>Vous avez déjà un compte? 
                      <a href="/login" class="link signup-link">Se connecter</a>
                    </span>
                  </div>
                </div>
              </div>

              <div class="col-lg-6 mt-3">
                <img :src="clientImage" alt="Client Image" style="width: 100%; height: auto;">
              </div>
            </div>
          </div>
        </div>
      </div>
    </section>
  </main>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { api } from '../http-api';
import { useRouter } from 'vue-router';
import clientImage from '../assets/client02.png';  

const router = useRouter();
const username = ref('');
const email = ref('');
const password = ref('');
const photo = ref<File | null>(null);
const error = ref(''); 
const passwordVisible = ref(false);  

// Fonction pour basculer la visibilité du mot de passe
const togglePasswordVisibility = () => {
  passwordVisible.value = !passwordVisible.value;
};

const handleFileChange = (event: Event) => {
  const input = event.target as HTMLInputElement;
  if (input.files && input.files[0]) {
    photo.value = input.files[0];
  }
};

// Fonction de validation du mot de passe
const validatePassword = (password: string) => {
  const minLengthValid = password.length >= 8;
  const containsLetter = /[a-zA-Z]/.test(password);
  const containsNumber = /[0-9]/.test(password);
  
  return minLengthValid && containsLetter && containsNumber;
};

const handleRegister = async () => {
  // Validation du mot de passe
  if (!validatePassword(password.value)) {
    error.value = "Le mot de passe doit contenir au moins 8 caractères, avec des lettres et des chiffres.";
    return;  // Ne pas soumettre si la validation échoue
  }

  try {
    const formData = new FormData();
    formData.append('username', username.value);
    formData.append('email', email.value);
    formData.append('password', password.value);
    if (photo.value) {
      formData.append('photo', photo.value);
    }

    const response = await api.register(formData);
    alert('Inscription réussie!');
    router.push('/login');  
  } catch (err) {
    error.value = "Erreur lors de l'inscription, veuillez réessayer."; 
  }
};
</script>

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

/* Style pour le bouton d'affichage du mot de passe */
.password-toggle-btn {
  background: none;
  border: none;
  font-size: 1.5rem;
  cursor: pointer;
  color: #380244;
  position: absolute;
  right: 10px;  /* Vous pouvez ajuster cette valeur si nécessaire */
  top: 12px;    /* Ajuste cette valeur pour centrer le bouton avec le champ */
  z-index: 10;  /* Assure que le bouton soit au-dessus du champ de texte */
}

</style>
