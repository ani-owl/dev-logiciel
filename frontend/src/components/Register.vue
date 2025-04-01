<template>
 <div class="register-container">
   <h2>Register</h2>
   <form @submit.prevent="handleRegister">
     <div class="input-group">
       <label for="username">Username</label>
       <input type="text" v-model="username" id="username" required />
     </div>
     <div class="input-group">
       <label for="password">Password</label>
       <input type="password" v-model="password" id="password" required />
     </div>
     <div class="input-group">
       <label for="confirmPassword">Confirm Password</label>
       <input type="password" v-model="confirmPassword" id="confirmPassword" required />
     </div>
     <button type="submit">Register</button>
     <div v-if="errorMessage" class="error-message">{{ errorMessage }}</div>
   </form>

   <p>Si vous avez déjà un compte, <router-link to="/login">connectez-vous ici</router-link>.</p>  <!-- Lien vers la page de connexion -->
 </div>
</template>


<script>
import { ref } from 'vue';
import { useRouter } from 'vue-router';
import { api } from '../http-api';

export default {
 name: 'Register',
 setup() {
   const username = ref('');
   const password = ref('');
   const confirmPassword = ref('');
   const errorMessage = ref('');
   const router = useRouter();

   const handleRegister = async () => {
     if (password.value !== confirmPassword.value) {
       errorMessage.value = 'Les mots de passe ne correspondent pas';
       return;
     }

     try {
       await api.register(username.value, password.value, confirmPassword.value);
       router.push({ name: 'login' });
     } catch (error) {
       errorMessage.value = error.response?.data || "Erreur lors de l'inscription";
       console.error('Registration error:', error);
     }
   };

   return {
     username,
     password,
     confirmPassword,
     errorMessage,
     handleRegister
   };
 }
};
</script>

<style scoped>
.register-container {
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