import axios, { type AxiosResponse } from 'axios';
import type { ImageType } from './image';
import { useAuthStore } from './authStore';  

const instance = axios.create({
  baseURL: "/", 
  timeout: 30000,
});


instance.interceptors.request.use(
  (config) => {
    const authStore = useAuthStore();
    const token = authStore.accessToken;

    if (token) {
      config.headers = config.headers || {};
      config.headers['Authorization'] = `Bearer ${token}`;
    }

    // 🪵 Log complet façon "curl"
    console.log("📤 Requête envoyée :");
    console.log("➡️ Méthode :", config.method?.toUpperCase());
    console.log("➡️ URL :", (config.baseURL ?? '') + (config.url ?? ''));
    console.log("➡️ Headers :", config.headers);
    if (config.data) {
      console.log("➡️ Body :", config.data);
    }

    return config;
  },
  (error) => Promise.reject(error)
);


const responseBody = (response: AxiosResponse) => response.data;

const requests = {
  get: (url: string, config: any = {}) => {
    config.headers = config.headers || {};
    config.headers['Content-Type'] = 'application/json'; 
    return instance.get(url, config).then(responseBody);
  },
    post: (url: string, body: {}, config: any = {}) => instance.post(url, body, config).then(responseBody),
  put: (url: string, body: {}, config: any = {}) => instance.put(url, body, config).then(responseBody),
  delete: (url: string) => instance.delete(url).then(responseBody)
};

export const api = {
  getImageList: (description?: string): Promise<ImageType[]> => {
    const params: any = {};
    if (description) {
      params.description = description;
    }
    return requests.get('images', { params });
  },
  getImage: (id: number): Promise<Blob> => requests.get(`images/${id}`, { responseType: "blob" }),
  createImage: (form: FormData): Promise<ImageType> => requests.post('images', form),
  deleteImage: (id: number): Promise<void> => requests.delete(`images/${id}`),
  getSimilarImageList: (id: number, n: number, descriptor: string): Promise<ImageType[]> => requests.get(`images/${id}/similar`, { params: { number: n, descriptor } }),
  
  // Nouvelles méthodes pour gérer les métadonnées
  getImageMetadata: (id: number): Promise<any> => requests.get(`images/${id}/metadata`),
  updateImageMetadata: (id: number, metadata: { description?: string, tags?: string, category?: string }): Promise<any> => 
    requests.put(`images/${id}/metadata`, metadata),
  
  // Auth endpoints
  login: (credentials: { username: string, password: string }) => 
    requests.post('login', credentials, {
      headers: {
        "Content-Type": "application/json" 
      }
    }),
    
    register: (formData: FormData) => requests.post('register', formData, { headers: { "Content-Type": "multipart/form-data" } }),

  // Profile endpoints
  getUserProfile: (): Promise<{ 
  username: string;
  email: string;
  profilePicturePath: string;
  dateInscription: string;
  role: string[];
}> => {
  const authStore = useAuthStore();  
  const token = authStore.accessToken;  

  console.log("Token depuis le store:", token);  
  if (!token) {
    console.error("❌ Aucun token trouvé dans le store");
    return Promise.reject("No token");
  }

  return axios.get('profile', {
    headers: {
      "Authorization": `Bearer ${token}`,
    }
  });
  
},

updateUserProfile: (formData: FormData) => {
  const authStore = useAuthStore();
  const token = authStore.accessToken;

  if (token) {
    return requests.put('profile/update', formData, {
      headers: {
        'Content-Type': 'application/json',
        'Authorization': `Bearer ${token}`,
      },
    });
  } else {
    return Promise.reject("No token found in store");
  }
},


  logout: () => requests.post('logout', {}),


  getAllUsersForAdmin: () => {
    const authStore = useAuthStore();
    const token = authStore.accessToken;

    if (token) {
      return requests.get('admin/users', {
        headers: {
          Authorization: `Bearer ${token}`,  
        },
      });
    } else {
      return Promise.reject("No token found");
    }
  },

  deleteUserById: (id: number): Promise<void> => 
    requests.delete(`admin/users/${id}`), 
};
