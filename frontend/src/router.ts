import { createWebHistory, createRouter } from "vue-router";
import type { RouteRecordRaw } from "vue-router";
import Register from "./components/Register.vue";

const routes: Array<RouteRecordRaw> = [
  {
    path: "/",
    name: "home",
    component: () => import("./components/Home.vue"),
    props: true
  },
  {
    path: "/gallery",
    name: "gallery",
    component: () => import("./components/Gallery.vue"),
    props: true
  },
  {
    path: "/image/:id",
    name: "image",
    component: () => import("./components/Image.vue"),
    props: ({ params }) => ({ id: Number(params.id) || 0 })
  },
  {
    path: "/upload",
    name: "upload",
    component: () => import("./components/Upload.vue"),
    props: true
  },
  {
    path: "/similarity",
    name: "similarity",
    component: () => import("./components/Similarity.vue"),
    props: true
  },
  {
    path: "/login",
    name: "login",
    component: () => import("./components/Login.vue"),
    props: true
  },
  { 
    path: '/register', 
    name :"register",
    component: () => import('./components/Register.vue') ,
    props: true
  },

  {
    path: "/profile",
    name: "Profile",
    component: () => import("./components/Profile.vue"),
    props: true
  },

];

const router = createRouter({
  history: createWebHistory(),
  routes,
});

export default router;