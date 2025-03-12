import axios, { type AxiosResponse } from 'axios';
import type { ImageType } from './image';
import type { Profile } from './profile';

const instance = axios.create({
  baseURL: "/",
  timeout: 15000,
});

const responseBody = (response: AxiosResponse) => response.data;

const requests = {
  get: (url: string, param: {}) => instance.get(url, param).then(responseBody),
  post: (url: string, body: {}) => instance.post(url, body, { headers: { "Content-Type": "multipart/form-data" }, }).then(responseBody),
  put: (url: string, body: {}) => instance.put(url, body).then(responseBody),
  delete: (url: string) => instance.delete(url).then(responseBody)
};

export const api = {
  getImageList: (): Promise<ImageType[]> => requests.get('images', {}),
  getImage: (id: number): Promise<Blob> => requests.get(`images/${id}`, { responseType: "blob" }),
  createImage: (form: FormData): Promise<ImageType> => requests.post('images', form),
  deleteImage: (id: number): Promise<void> => requests.delete(`images/${id}`),
  getSimilarImageList: (id: number, n: number, descriptor: string): Promise<ImageType[]> => requests.get(`images/${id}/similar`, { params: { number: n, descriptor } }),
  
  
  // Nouvelles méthodes pour les métadonnées
  updateImageMetadata: (id: number, metadata: {
    tags?: string,
    category?: string,
    shotDate?: string,
    description?: string,
    author?: string
  }): Promise<void> => {
    const params = new URLSearchParams();
    if (metadata.tags !== undefined) params.append('tags', metadata.tags);
    if (metadata.category !== undefined) params.append('category', metadata.category);
    if (metadata.shotDate !== undefined) params.append('shotDate', metadata.shotDate);
    if (metadata.description !== undefined) params.append('description', metadata.description);
    if (metadata.author !== undefined) params.append('author', metadata.author);
    
    return instance.put(`images/${id}/metadata`, null, {
      params: params,
      headers: { 'Content-Type': 'application/x-www-form-urlencoded' }
    }).then(responseBody);
  },
  
  searchImages: (searchParams: {
    tags?: string,
    category?: string,
    author?: string,
    dateFrom?: string,
    dateTo?: string
  }): Promise<ImageType[]> => {
    return requests.get('images/search', { params: searchParams });
  },
  

  getProfile: (token: string): Promise<Profile> => {
    return instance.get('auth/profile', {
      headers: {
        'Authorization': `Bearer ${token}`  // Correction ici avec la bonne syntaxe
      }
    }).then(response => {
      // Assurez-vous que l'URL de l'image est correcte
      if (response.data.profilePicturePath) {
        // Mettre à jour l'URL de l'image
        response.data.profilePicturePath = `/uploads/profile-photos/${response.data.profilePicturePath.split('/').pop()}`;
      }
      return response.data;  // Retourner les données avec le chemin de l'image mis à jour
    });
  },
  register: (formData: FormData) =>
    instance.post('auth/register', formData, {
      headers: {
        'Content-Type': 'multipart/form-data'
      }
  }),


  login: (username: string, password: string) => {
    return instance.post('auth/login', { username, password });
  },

  
  logout: () => { localStorage.removeItem('user'); }

}