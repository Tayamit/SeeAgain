import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Profile from '../views/Profile.vue'
import Ask from '../views/Ask.vue'
import Community from '../views/Community.vue'
import Map from '../views/Map.vue'
import Learn from '../views/Learn.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', component: Home },
    { path: '/learn', component: Learn },           // 学习中心
    { path: '/community', component: Community },   // 社区
    { path: '/qa/detail', component: () => import('../views/QADetail.vue') },
    { path: '/ask', component: Ask },               // 提问
    { path: '/map', component: Map },               // 无障碍地图
    { path: '/login', component: Login },
    { path: '/profile', component: Profile },
  ]
})

export default router