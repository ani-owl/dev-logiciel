import axios, { type AxiosResponse } from 'axios';
import type { ImageType } from './image';
import { useAuthStore } from './authStore';  

const instance = axios.create({
  baseURL: "http://localhost:8084",  // L'URL de base
  timeout: 30000,
});

const responseBody = (response: AxiosResponse) => response.data;

const requests = {
  get: (url: string, config: any = {}) => instance.get(url, config).then(responseBody),
  post: (url: string, body: {}, config: any = {}) => instance.post(url, body, config).then(responseBody),
  put: (url: string, body: {}, config: any = {}) => instance.put(url, body, config).then(responseBody),
  delete: (url: string) => instance.delete(url).then(responseBody)
};

export const api = {
  getImageList: (): Promise<ImageType[]> => requests.get('images', {}),
  getImage: (id: number): Promise<Blob> => requests.get(`images/${id}`, { responseType: "blob" }),
  createImage: (form: FormData): Promise<ImageType> => requests.post('images', form),
  deleteImage: (id: number): Promise<void> => requests.delete(`images/${id}`),
  getSimilarImageList: (id: number, n: number, descriptor: string): Promise<ImageType[]> => requests.get(`images/${id}/similar`, { params: { number: n, descriptor } }),

  // Auth endpoints
  login: (credentials: { username: string, password: string }) => requests.post('/login', credentials),
  register: (formData: FormData) => requests.post('/register', formData, { headers: { "Content-Type": "multipart/form-data" } }),

  // Profile endpoints
  getUserProfile: (): Promise<{ 
  username: string;
  email: string;
  profilePicturePath: string;
  dateInscription: string;
  role: string[];
}> => {
  const authStore = useAuthStore();  // Utiliser le store Pinia
  const token = authStore.accessToken;  // Récupérer le token directement depuis le store

  console.log("Token from store:", token);  // Vérifier si le token est récupéré correctement

  if (token) {
    // Ajouter le token dans l'en-tête Authorization
    return requests.get('/profile', {
      headers: {
        'Content-Type': 'multipart/form-data',
        Authorization: `Bearer ${token}`  // Assurer l'envoi du token dans l'en-tête
      }
    });
  } else {
    return Promise.reject("No token found in store");
  }
},

updateUserProfile: (formData: FormData) => {
  const authStore = useAuthStore();
  const token = authStore.accessToken;

  if (token) {
    return requests.put('/profile/update', formData, {
      headers: {
        'Content-Type': 'multipart/form-data',
        Authorization: `Bearer ${token}`,
      },
    });
  } else {
    return Promise.reject("No token found in store");
  }
},


  logout: () => requests.post('logout', {}),
};
