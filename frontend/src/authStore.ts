// authStore.ts
import { defineStore } from 'pinia';

interface User {
  id: number | null;
  username: string;
  email: string;
  roles: string[];
  dateInscription: string;
  profilePicturePath: string;
}

interface AuthState {
  isAuthenticated: boolean;
  user: User;
  accessToken: string;
}

export const useAuthStore = defineStore('auth', {
  state: (): AuthState => ({
    isAuthenticated: false,
    user: {
      id: null,
      username: '',
      email: '',
      roles: [], // maintenant TS comprend que c’est un string[]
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
  },

  // ✅ AJOUTE CETTE MÉTHODE :
  setUser(userData: Partial<User>) {
    this.user = {
      ...this.user,
      ...userData,
    };
    this.isAuthenticated = true;
    localStorage.setItem("user", JSON.stringify(this.user));
  }
}

})