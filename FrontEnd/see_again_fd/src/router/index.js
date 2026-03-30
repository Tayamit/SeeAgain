import { createRouter, createWebHistory } from 'vue-router'
import Home from '../views/Home.vue'
import Login from '../views/Login.vue'
import Profile from '../views/Profile.vue'
import Ask from '../views/Ask.vue'
import Community from '../views/Community.vue'
import Learn from '../views/Learn.vue'
import LearnAlphabet from '../views/LearnAlphabet.vue'
import LearnBasic from '../views/LearnBasic.vue'
import LearnKeyboard from '../views/LearnKeyboard.vue'
import LearnNumber from '../views/LearnNumber.vue'
import LearnChinese from '../views/LearnChinese.vue'
import LearnTest from '../views/LearnTest.vue'
import LearnTone from '../views/LearnTone.vue'
import LearnChineseTest from '../views/LearnChineseTest.vue'
import ComprehensiveReview from '../views/ComprehensiveReview.vue'
import SmartReviewPlan from '../views/SmartReviewPlan.vue'
import VideoResources from '../views/VideoResources.vue'
import AudioResources from '../views/AudioResources.vue'
import ImageToBraille from '../views/ImageToBraille.vue'

const router = createRouter({
  history: createWebHistory(import.meta.env.BASE_URL),
  routes: [
    { path: '/', component: Home },
    { path: '/learn', component: Learn },           // 学习中心
    { path: '/learn/alphabet', component: LearnAlphabet }, // 字母盲文教学
    { path: '/learn/number', component: LearnNumber },   // 数字盲文教学
    { path: '/learn/basic', component: LearnBasic }, // 基础入门
    { path: '/learn/keyboard', component: LearnKeyboard }, // 键盘练习
    { path: '/learn/chinese', component: LearnChinese }, // 汉语盲文教学
    { path: '/learn/test', component: LearnTest }, // 字母与数字测试
    { path: '/learn/tone', component: LearnTone }, // 声调学习
    { path: '/learn/chinese/test', component: LearnChineseTest }, // 汉语盲文测试
    { path: '/learn/comprehensive-review', component: ComprehensiveReview }, // 综合复习
    { path: '/learn/smart-review-plan', component: SmartReviewPlan }, // 智能复习计划
    { path: '/learn/video', component: VideoResources }, // 视频教程
    { path: '/learn/audio', component: AudioResources }, // 音频课程
    { path: '/community', component: Community },   // 社区
    { path: '/qa/detail', component: () => import('../views/QADetail.vue') },
    { path: '/ask', component: Ask },               // 提问
    { path: '/image', component: ImageToBraille }, // 盲文识别
    { path: '/login', component: Login },
    { path: '/profile', component: Profile },
  ]
})

export default router