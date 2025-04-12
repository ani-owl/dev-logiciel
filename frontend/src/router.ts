import { createWebHistory, createRouter } from "vue-router";
import type { RouteRecordRaw } from "vue-router";
import Register from "./components/Register.vue";

import { useAuthStore } from './authStore';

const routes: Array<RouteRecordRaw> = [
  {
    path: "/",
    name: "user",
    component: () => import("./components/User.vue"),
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
    component: () => import('@/components/Register.vue') ,
    props: true
  },
  {
    path: "/profile",
    name: "profile",
    component: () => import("./components/Profile.vue"),
    props:true // Use the main layout
  },
  {
    path: '/update-profile',
    name: 'UpdateProfile',
    component: () => import('./components/UpdateProfile.vue')
  },
];
const router = createRouter({
  history: createWebHistory(),
  routes,
});


router.beforeEach((to, from, next) => {
  const authStore = useAuthStore();
  authStore.initializeFromStorage(); // important si F5

  if (to.path === '/profile' && !authStore.isAuthenticated) {
    next('/login');
  } else {
    next();
  }
});
export default router;