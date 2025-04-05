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
  
  getProfile: (token: string): Promise<Profile> => {
    return instance.get('auth/profile', {
      headers: {
        'Authorization': `Bearer ${token}`
      }
    }).then(response => {
      // Assurez-vous que l'URL de l'image est correcte
      if (response.data.profilePicturePath) {
        // Si le profil a une image de profil, mettez à jour l'URL pour la rendre relative
        response.data.profilePicturePath = `/uploads/profile-photos/${response.data.profilePicturePath.split('/').pop()}`;
      }
      return response.data;  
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