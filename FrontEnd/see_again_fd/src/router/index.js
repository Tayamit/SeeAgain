import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import QAList from '../views/QAList.vue'
import Login from '../views/Login.vue'
import Profile from '../views/Profile.vue'
import Ask from '../views/Ask.vue'
// 引入新页面
import Community from '../views/Community.vue'
import Map from '../views/Map.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', component: Home },
    { path: '/community', component: Community }, // 社区（包含问答）

    { path: '/qa/detail', component: () => import('../views/QADetail.vue') },

    // 提问/发帖页
    { path: '/ask', component: Ask },

    { path: '/map', component: Map },
    { path: '/login', component: Login },
    { path: '/profile', component: Profile },
  ]
})

export default router