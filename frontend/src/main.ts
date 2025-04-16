import { createApp } from 'vue';
import App from './App.vue';
import router from './router';
import { createPinia } from 'pinia';
import { useAuthStore } from './authStore';  // 👈 IMPORTER ton store

const app = createApp(App);
const pinia = createPinia();
app.use(pinia);
app.use(router);

app.mount('#app');

const authStore = useAuthStore();
authStore.initializeFromStorage();