import { createRouter, createWebHistory } from 'vue-router'
import HomeView from '../views/HomeView.vue'
import { useUsersStore } from "@/stores/users";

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
      path: '/lists',
      name: 'lists',
      component: () => import('../views/ListsView.vue')
    },
    {
      // Repurposed as level details page
      path: '/about/:id',
      name: 'about',
      // route level code-splitting
      // this generates a separate chunk (About.[hash].js) for this route
      // which is lazy-loaded when the route is visited.
      component: () => import('../views/AboutView.vue'),
    },
    {
      // Page hosting the playable level
       path: '/play/:id',
       name: 'play',
       component: () => import('../views/LevelPlayerView.vue'),
    },
    // Creator Dashbaord
    {
      path: '/dashboard',
      name: 'dashboard',
      component: () => import('../views/CreatorDashboardView.vue'),
    },
    // Page for editing level metadata
    {
      path: '/edit_metadata/:id',
      name: 'editMetadata',
      component: () => import('../views/LevelMetadataEditorView.vue'),
    },
    // Level Editor
    {
      path: '/editor/:levelId',
      name: 'editor',
      component: () => import('../views/LevelEditorView.vue'),
    },
    // Level Search Results
    {
      path: '/search',
      name: 'search',
      component: () => import('../views/SearchResultsView.vue'),
    }
  ],
})


router.beforeEach(async (to, from, next) => {
  
  const store = useUsersStore();
  // fetch user authentication state and fill store before each route
  await store.initAuth();
  
  console.log("isAuthenticated =", store.isAuthenticated);

  // protect routes
 //check if route is not login (protected) and redirect to login if user is not authenticated
  if (!store.isAuthenticated ) {
    if (to.path !== '/login') {
      return next('/login');
    }
    return next();
  }


  // avoid login access when authenticated
  // check if route is login and redirect to home if user is authenticated
  if (store.isAuthenticated && to.path === '/login') {
    return next('/');
  }

  next();
});

export default router
