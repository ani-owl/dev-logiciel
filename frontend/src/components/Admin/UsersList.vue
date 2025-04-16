<template>
 <div>
   <h1>Liste des utilisateurs</h1>
   <table>
     <thead>
       <tr>
         <th>ID</th>
         <th>Nom</th>
         <th>Email</th>
         <th>Rôle</th>
       </tr>
     </thead>
     <tbody>
       <tr v-for="user in users" :key="user.username">
         <td>{{ user.username }}</td>
         <td>{{ user.email }}</td>
         <td>{{ user.role.join(', ') }}</td>
       </tr>
     </tbody>
   </table>
 </div>
</template>

<script lang="ts">
import { defineComponent, ref, onMounted } from 'vue';
import { api } from '../../http-api'; 

export default defineComponent({
 name: 'UsersList',
 setup() {
   const users = ref<any[]>([]);

   // Fonction pour récupérer les utilisateurs
   const fetchUsers = async () => {
     try {
       const response = await api.getAllUsersForAdmin();  // Appel à l'API pour récupérer les utilisateurs
       users.value = response;
     } catch (error) {
       console.error("Erreur lors de la récupération des utilisateurs", error);
     }
   };

   // Au montage du composant, on récupère les utilisateurs
   onMounted(() => {
     fetchUsers();
   });

   return {
     users
   };
 }
});
</script>

<style scoped>
table {
 width: 100%;
 border-collapse: collapse;
}

th, td {
 padding: 10px;
 text-align: left;
}

th {
 background-color: #f2f2f2;
}
</style>