<template>
  <div class="home">
    <!-- Hero Section -->
    <div class="hero">
      <div class="hero-content">
        <h1>See Again - 无障碍生活服务平台</h1>
        <p>创造无障碍生活新方式，为视障人士和关爱者提供交流与服务平台</p>
        <div class="hero-buttons">
          <el-button type="success" size="large" class="hero-btn" @click="$router.push('/community')">
            <el-icon><ChatDotSquare /></el-icon> 进入社区
          </el-button>
          <el-button type="primary" size="large" class="hero-btn" plain @click="$router.push('/map')">
            <el-icon><Location /></el-icon> 无障碍地图
          </el-button>
        </div>
        <p class="sub-text">为大众和视障人士提供交流平台，促进相互了解</p>
      </div>
    </div>

    <!-- Feature Cards -->
    <div class="features">
      <el-row :gutter="30" justify="center">
        <el-col :span="6">
          <div class="card" @click="$router.push('/community')">
            <el-icon class="icon" color="#009688"><ChatDotSquare /></el-icon>
            <div class="info">
              <h3>问答社区</h3>
              <p>提出问题并向他人学习</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="card" @click="$router.push('/map')">
            <el-icon class="icon" color="#009688"><Location /></el-icon>
            <div class="info">
              <h3>无障碍地图</h3>
              <p>发现身边友好的场所</p>
            </div>
          </div>
        </el-col>
        <el-col :span="6">
          <div class="card" @click="$router.push('/ask')">
            <el-icon class="icon" color="#009688"><EditPen /></el-icon>
            <div class="info">
              <h3>我要提问</h3>
              <p>分享你的问题和经验</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 热门问题 -->
    <div class="hot-section">
      <div class="section-header">
        <h2>热门问题</h2>
        <el-button text type="primary" @click="$router.push('/community')">查看更多 →</el-button>
      </div>
      <el-row :gutter="20">
        <el-col :span="12" v-for="q in hotQuestions" :key="q.id">
          <div class="hot-item" @click="$router.push(`/qa/detail?id=${q.id}`)">
            <div class="hot-title">{{ q.title }}</div>
            <div class="hot-meta">
              <span>{{ q.author }}</span>
              <span>{{ q.answers }} 回答</span>
              <span>{{ q.views }} 浏览</span>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 推荐地点 -->
    <div class="place-section">
      <div class="section-header">
        <h2>推荐地点</h2>
        <el-button text type="primary" @click="$router.push('/map')">查看更多 →</el-button>
      </div>
      <el-row :gutter="20">
        <el-col :span="6" v-for="place in recommendedPlaces" :key="place.id">
          <el-card class="place-card" shadow="hover" @click="$router.push(`/place/detail?id=${place.id}`)">
            <img :src="place.image" class="place-img" />
            <div class="place-info">
              <h4>{{ place.name }}</h4>
              <p>{{ place.address }}</p>
              <el-rate v-model="place.score" disabled show-score text-color="#ff9900" />
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ChatDotSquare, Location, EditPen } from '@element-plus/icons-vue'
import { getQuestionList } from '@/api/qa'
import { getRecommendedPlaces } from '@/api/place'

const hotQuestions = ref([])
const recommendedPlaces = ref([])

// 获取热门问题
const fetchHotQuestions = async () => {
  try {
    const response = await getQuestionList({ page: 1, size: 4, sort: 'hot' })
    hotQuestions.value = (response.records || []).map(q => ({
      id: q.questionId,
      title: q.title,
      author: q.authorName || '匿名用户',
      answers: q.answers || 0,
      views: q.views || 0
    }))
  } catch (error) {
    console.error('获取热门问题失败:', error)
    // 使用默认数据
    hotQuestions.value = [
      { id: 1, title: '如何使用读屏软件浏览网页？', author: '张小明', answers: 5, views: 120 },
      { id: 2, title: '北京有哪些无障碍设施完善的公园？', author: '李晓华', answers: 8, views: 230 },
      { id: 3, title: '盲文学习有什么好的入门方法？', author: '王志强', answers: 12, views: 450 },
      { id: 4, title: '推荐一些适合视障人士的手机APP', author: '陈美玲', answers: 15, views: 680 }
    ]
  }
}

// 获取推荐地点
const fetchRecommendedPlaces = async () => {
  try {
    const data = await getRecommendedPlaces({ limit: 4 })
    recommendedPlaces.value = (data || []).map(p => ({
      id: p.placeId,
      name: p.name,
      address: p.address,
      image: p.image || 'https://via.placeholder.com/300x200?text=No+Image',
      score: Number(p.score) || 4.5
    }))
  } catch (error) {
    console.error('获取推荐地点失败:', error)
    // 使用默认数据
    recommendedPlaces.value = [
      { id: 1, name: '北京图书馆', address: '北京市海淀区', image: 'https://via.placeholder.com/300x200?text=Library', score: 4.8 },
      { id: 2, name: '奥林匹克公园', address: '北京市朝阳区', image: 'https://via.placeholder.com/300x200?text=Park', score: 4.6 },
      { id: 3, name: '国家博物馆', address: '北京市东城区', image: 'https://via.placeholder.com/300x200?text=Museum', score: 4.9 },
      { id: 4, name: '中关村购物中心', address: '北京市海淀区', image: 'https://via.placeholder.com/300x200?text=Mall', score: 4.5 }
    ]
  }
}

onMounted(() => {
  fetchHotQuestions()
  fetchRecommendedPlaces()
})
</script>

<style scoped lang="scss">
.hero {
  background-color: #0f3d35;
  background-image: linear-gradient(rgba(15, 61, 53, 0.9), rgba(15, 61, 53, 0.9));
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  text-align: center;

  h1 { font-size: 36px; margin-bottom: 20px; }
  p { font-size: 16px; opacity: 0.8; margin-bottom: 30px; }
  .hero-buttons { display: flex; gap: 20px; justify-content: center; }
  .hero-btn { padding: 12px 30px; display: flex; align-items: center; gap: 8px; }
  .sub-text { margin-top: 40px; font-size: 14px; opacity: 0.6; }
}

.features {
  margin-top: -50px;
  padding: 0 100px 50px;

  .card {
    background: #fff;
    padding: 30px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    gap: 20px;
    box-shadow: 0 4px 12px rgba(0,0,0,0.1);
    cursor: pointer;
    transition: transform 0.2s;

    &:hover { transform: translateY(-5px); }
    .icon { font-size: 40px; }
    h3 { margin: 0 0 5px 0; color: #333; }
    p { margin: 0; color: #999; font-size: 14px; }
  }
}

.hot-section, .place-section {
  padding: 40px 100px;
  background: #fff;
  
  .section-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h2 { margin: 0; color: #333; }
  }
}

.hot-item {
  background: #f9f9f9;
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 15px;
  cursor: pointer;
  transition: all 0.2s;
  
  &:hover { background: #e0f2f1; }
  
  .hot-title {
    font-size: 16px;
    color: #333;
    margin-bottom: 10px;
    font-weight: 500;
  }
  
  .hot-meta {
    font-size: 12px;
    color: #999;
    display: flex;
    gap: 15px;
  }
}

.place-section {
  background: #f5f7fa;
}

.place-card {
  cursor: pointer;
  :deep(.el-card__body) { padding: 0; }
  
  .place-img {
    width: 100%;
    height: 150px;
    object-fit: cover;
  }
  
  .place-info {
    padding: 15px;
    
    h4 { margin: 0 0 8px 0; color: #333; }
    p { margin: 0 0 10px 0; color: #999; font-size: 12px; }
  }
}
</style>