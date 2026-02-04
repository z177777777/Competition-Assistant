import { createRouter, createWebHistory } from 'vue-router'



import Home from '../pages/Home.vue'
import Login from '../pages/Login.vue'
import News from '../pages/News.vue'
import Competitions from '../pages/Competitions.vue' 



import TeamBuilding from '../pages/TeamBuilding.vue'



import ProjectCollaboration from '../pages/ProjectCollaboration.vue'



import Profile from '../pages/Profile.vue'



import KnowledgeBase from '../pages/KnowledgeBase.vue'



import AdminDashboard from '../pages/AdminDashboard.vue'







const routes = [
  { path: '/', component: Home },
  { path: '/login', component: Login },
  { path: '/news', component: News },



  { path: '/competitions', component: Competitions },



  { path: '/team-building', component: TeamBuilding },



  { path: '/project-collaboration', component: ProjectCollaboration },



  { path: '/profile', component: Profile },



  { path: '/knowledge-base', component: KnowledgeBase },
  { 
    path: '/admin', 
    component: AdminDashboard,
    meta: { requiresAdmin: true }
  }
]

const router = createRouter({ history: createWebHistory(), routes })

// Navigation Guard
router.beforeEach((to, from, next) => {
  const userStr = localStorage.getItem('user')
  const user = userStr ? JSON.parse(userStr) : null

  if (to.meta.requiresAdmin) {
    if (!user || user.role !== 'admin') {
      next('/') // Redirect non-admins to home
      return
    }
  }
  next()
})

export default router



