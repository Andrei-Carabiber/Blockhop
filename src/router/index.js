import { createRouter, createWebHistory } from 'vue-router'
import LogInView from '../views/LogInView.vue'
import HomeView from '../views/HomeView.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    {
      path: '/login',
      name: 'Log in',
      component: () => import('../views/LogInView.vue'),
    },
    // Published Levels & Play
    {
      path: '/',
      name: 'home',
      // Page displaying published levels list
      component: HomeView,
    },
    {
      // Repurposed as level details page
      path: '/about',
      name: 'about',
      // route level code-splitting
      // this generates a separate chunk (About.[hash].js) for this route
      // which is lazy-loaded when the route is visited.
      component: () => import('../views/AboutView.vue'),
    },
    {
      // Page hosting the playable level
       path: '/play',
       name: 'play',
       component: () => import('../views/LevelPlayerView.vue'),
    },
    // Creator Dashbaord
    {
      path: '/dashboard',
      name: 'dashboard',
      component: () => import('../views/CreatorDashboardView.vue')
    },
    {
      // Page for editing level metadata
      path: '/edit_metadata',
      name: 'edit_metadata',
      component: () => import('../views/LevelMetadataEditorView.vue')
    },
    // Level Editor
    {
      path: '/editor',
      name: 'editor',
      component: () => import('../views/LevelEditorView.vue')
    },
    
    // TO DELETE
    // {
    //   path: '/users',
    //   name: 'users',
    //   component: () => import('../views/UserListView.vue'),
    // }
  ],
})

export default router
