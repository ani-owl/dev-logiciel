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
          <th>Actions</th>
        </tr>
      </thead>
      <tbody>
        <tr v-for="user in users" :key="user.id">
          <td>{{ user.id }}</td>
          <td>{{ user.username }}</td>
          <td>{{ user.email }}</td>
          <td>{{ user.role.join(', ') }}</td>
          <td>
            <button @click="deleteUser(user.id)">Supprimer</button>
          </td>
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

    const fetchUsers = async () => {
      try {
        const response = await api.getAllUsersForAdmin();
        users.value = response;
      } catch (error) {
        console.error("Erreur lors de la récupération des utilisateurs", error);
      }
    };

    const deleteUser = async (id: number) => {
      if (confirm("Voulez-vous vraiment supprimer cet utilisateur ?")) {
        try {
          await api.deleteUserById(id);
          await fetchUsers();
        } catch (error) {
          console.error("Erreur lors de la suppression", error);
        }
      }
    };

    onMounted(() => {
      fetchUsers();
    });

    return {
      users,
      deleteUser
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

button {
  background-color: #e74c3c;
  color: white;
  border: none;
  padding: 6px 10px;
  border-radius: 4px;
  cursor: pointer;
}

button:hover {
  background-color: #c0392b;
}
</style>
