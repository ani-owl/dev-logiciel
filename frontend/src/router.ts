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
    props:true 
    
  },
  {
    path: '/update-profile',
    name: 'UpdateProfile',
    component: () => import('./components/UpdateProfile.vue')
  },

  {
    path: '/dashboard/users',
    name: 'UsersList',
    component:() => import('./components/Admin/UsersList.vue'),
  },
];
const router = createRouter({
  history: createWebHistory(),
  routes,
});


router.beforeEach((to, from, next) => {
  const authStore = useAuthStore();
  authStore.initializeFromStorage(); 

  if (to.path === '/profile' && !authStore.isAuthenticated) {
    next('/login');
  } else {
    next();
  }
});
export default router;