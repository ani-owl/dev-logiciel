<template>
 <nav>
     <button @click="handleLogout" v-if="authStore.user">Se déconnecter</button>
 </nav>
</template>

<script setup>
import { useAuthStore } from '@/stores/authStore';

const authStore = useAuthStore();

const handleLogout = () => {
 authStore.logout();
 window.location.href = "/login"; // Recharge la page pour forcer la mise à jour de l'état
};
</script>
