import axios, { type AxiosResponse } from 'axios';
import type { ImageType } from './image';

const instance = axios.create({
  baseURL: "http://localhost:8081",
  timeout: 30000,
});

const responseBody = (response: AxiosResponse) => response.data;

instance.interceptors.request.use(config => {
  const token = localStorage.getItem("accessToken");
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  } else {
    delete config.headers.Authorization;
  }
  return config;
}, error => {
  return Promise.reject(error);
});

const requests = {
  get: (url: string, config: any = {}) => instance.get(url, config).then(responseBody),
  post: (url: string, body: {}, config: any = {}) => instance.post(url, body, config).then(responseBody),
  put: (url: string, body: {}) => instance.put(url, body).then(responseBody),
  delete: (url: string) => instance.delete(url).then(responseBody)
};

export const api = {
  // Image endpoints
  getImageList: (): Promise<ImageType[]> => requests.get('images'),
  getImage: (id: number): Promise<Blob> => requests.get(`images/${id}`, { responseType: "blob" }),
  createImage: (form: FormData): Promise<ImageType> => requests.post('images', form, { headers: { "Content-Type": "multipart/form-data" } }),
  deleteImage: (id: number): Promise<void> => requests.delete(`images/${id}`),
  getSimilarImageList: (id: number, n: number, descriptor: string): Promise<ImageType[]> => requests.get(`images/${id}/similar`, { params: { number: n, descriptor } }),

  // Auth endpoints
  login: (credentials: { username: string, password: string }) => requests.post('login', credentials),
    register: (formData: FormData) => requests.post('register', formData, { headers: { "Content-Type": "multipart/form-data" } }),

   // Profile endpoints
  getUserProfile: (): Promise<{ 
    username: string;
    email: string;
    profilePicturePath: string;
    dateInscription: string;
    role: string[];
  }> => requests.get('profile'),

  logout: () => requests.post('logout', {}),
};
