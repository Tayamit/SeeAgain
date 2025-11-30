<template>
  <div class="map-container">
    <div class="search-bar">
      <div class="search-inner">
        <h2>无障碍地点推荐</h2>
        <p>发现身边设施友好的场所，共建无障碍地图</p>
        <div class="inputs">
          <el-select v-model="city" placeholder="选择城市" style="width: 150px" @change="fetchPlaces">
            <el-option label="北京" value="beijing" />
            <el-option label="上海" value="shanghai" />
          </el-select>
          <el-input 
            v-model="keyword" 
            placeholder="搜索图书馆、公园、地铁站..." 
            style="width: 300px"
            @keyup.enter="fetchPlaces"
          >
            <template #append><el-button :icon="Search" @click="fetchPlaces" /></template>
          </el-input>
          <el-button type="success" style="margin-left: auto" @click="handleRecommendPlace">推荐新地点</el-button>
        </div>
      </div>
    </div>

    <div class="places-grid">
      <el-row :gutter="20">
        <el-col :span="8" v-for="place in places" :key="place.placeId">
          <el-card class="place-card" shadow="hover" @click="handleViewDetail(place.placeId)">
            <img :src="place.image" class="place-img" />
            <div class="place-info">
              <div class="header">
                <h3>{{ place.name }}</h3>
                <el-tag type="success" effect="dark" size="small">{{ place.score }}分</el-tag>
              </div>
              <div class="address"><el-icon><Location /></el-icon> {{ place.address }}</div>

              <div class="tags">
                <el-tag v-for="tag in parseTags(place.tags)" :key="tag" size="small" effect="plain">{{ tag }}</el-tag>
              </div>

              <div class="accessibility-detail">
                <span>无障碍通道: {{ place.hasRamp ? '✅' : '❌' }}</span>
                <span>盲文标识: {{ place.hasBraille ? '✅' : '❌' }}</span>
                <span>升降梯: {{ place.hasElevator ? '✅' : '❌' }}</span>
                <span>语音导航: {{ place.hasVoiceNavigation ? '✅' : '❌' }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
      
      <!-- 加载更多 -->
      <div class="load-more" v-if="hasMore">
        <el-button @click="loadMore" :loading="loading">加载更多</el-button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { Search, Location } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getPlaceList } from '@/api/place'
import { useRouter } from 'vue-router'

const router = useRouter()
const city = ref('beijing')
const keyword = ref('')
const places = ref([])
const loading = ref(false)
const currentPage = ref(1)
const pageSize = ref(12)
const hasMore = ref(true)

// 获取地点列表
const fetchPlaces = async (reset = true) => {
  if (reset) {
    currentPage.value = 1
    places.value = []
    hasMore.value = true
  }
  
  loading.value = true
  try {
    const params = {
      page: currentPage.value,
      size: pageSize.value,
      city: city.value,
      keyword: keyword.value
    }
    
    const response = await getPlaceList(params)
    const newPlaces = response.records || []
    
    if (reset) {
      places.value = newPlaces
    } else {
      places.value.push(...newPlaces)
    }
    
    // 判断是否还有更多数据
    hasMore.value = newPlaces.length === pageSize.value
    
  } catch (error) {
    ElMessage.error('获取地点列表失败')
    console.error('获取地点列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 加载更多
const loadMore = () => {
  currentPage.value++
  fetchPlaces(false)
}

// 查看详情
const handleViewDetail = (placeId) => {
  router.push(`/place/detail?id=${placeId}`)
}

// 推荐新地点
const handleRecommendPlace = () => {
  ElMessage.info('推荐功能开发中')
}

// 解析标签JSON
const parseTags = (tagsJson) => {
  if (!tagsJson) return []
  try {
    return JSON.parse(tagsJson)
  } catch (error) {
    console.error('标签解析失败:', error)
    return []
  }
}

// 页面加载时获取数据
onMounted(() => {
  fetchPlaces()
})
</script>

<style scoped lang="scss">
.map-container { min-height: 100vh; background: #f0f2f5; }
.search-bar {
  background: #fff;
  padding: 40px 0;
  text-align: center;
  margin-bottom: 30px;

  .search-inner { width: 800px; margin: 0 auto; }
  h2 { color: #009688; margin-bottom: 10px; }
  p { color: #666; margin-bottom: 20px; }
  .inputs { display: flex; gap: 10px; justify-content: center; }
}

.places-grid { width: 1200px; margin: 0 auto; padding-bottom: 40px; }
.place-card {
  margin-bottom: 20px;
  border: none;
  :deep(.el-card__body) { padding: 0; }

  .place-img { width: 100%; height: 150px; object-fit: cover; }
  .place-info { padding: 15px; }
  .header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 10px; }
  h3 { margin: 0; font-size: 16px; }
  .address { font-size: 12px; color: #999; margin-bottom: 10px; display: flex; align-items: center; gap: 5px; }
  .tags .el-tag { margin-right: 5px; margin-bottom: 5px; }
  .accessibility-detail { margin-top: 15px; padding-top: 10px; border-top: 1px solid #eee; font-size: 12px; color: #666; display: flex; gap: 15px; }
}

.load-more {
  text-align: center;
  margin-top: 30px;
  padding: 20px 0;
}
</style>