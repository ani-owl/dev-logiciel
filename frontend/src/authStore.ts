// authStore.ts
import { defineStore } from 'pinia';

export const useAuthStore = defineStore('auth', {
  state: () => ({
    isAuthenticated: false,
    user: {
      id: null,
      username: '',
      email: '',
      roles: [],
      dateInscription: '',
      profilePicturePath: '',
    },
    accessToken: '',
  }),
  actions: {
    login(userData: any) {
      this.isAuthenticated = true;
      this.user = {
        id: userData.id,
        username: userData.username,
        email: userData.email,
        roles: userData.roles,
        dateInscription: userData.dateInscription,
        profilePicturePath: userData.profilePicturePath,
      };
      this.accessToken = userData.accessToken;

      // Enregistre dans localStorage
      localStorage.setItem("accessToken", userData.accessToken);
      localStorage.setItem("user", JSON.stringify(this.user));
    },
    logout() {
      this.isAuthenticated = false;
      this.accessToken = '';
      this.user = {
        id: null,
        username: '',
        email: '',
        roles: [],
        dateInscription: '',
        profilePicturePath: '',
      };
      localStorage.removeItem('accessToken');
      localStorage.removeItem('user');
    },
    initializeFromStorage() {
      const token = localStorage.getItem('accessToken');
      const user = localStorage.getItem('user');

      if (token && user) {
        this.accessToken = token;
        this.user = JSON.parse(user);
        this.isAuthenticated = true;
      }
    }
  }
});
