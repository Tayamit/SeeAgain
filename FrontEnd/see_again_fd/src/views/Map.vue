<template>
  <div class="map-container">
    <div class="search-bar">
      <div class="search-inner">
        <h2>无障碍地点推荐</h2>
        <p>发现身边设施友好的场所，共建无障碍地图</p>
        <div class="inputs">
          <el-select v-model="city" placeholder="选择城市" style="width: 150px">
            <el-option label="北京" value="beijing" />
            <el-option label="上海" value="shanghai" />
          </el-select>
          <el-input v-model="keyword" placeholder="搜索图书馆、公园、地铁站..." style="width: 300px">
            <template #append><el-button :icon="Search" /></template>
          </el-input>
          <el-button type="success" style="margin-left: auto">推荐新地点</el-button>
        </div>
      </div>
    </div>

    <div class="places-grid">
      <el-row :gutter="20">
        <el-col :span="8" v-for="place in places" :key="place.id">
          <el-card class="place-card" shadow="hover">
            <img :src="place.image" class="place-img" />
            <div class="place-info">
              <div class="header">
                <h3>{{ place.name }}</h3>
                <el-tag type="success" effect="dark" size="small">{{ place.score }}分</el-tag>
              </div>
              <div class="address"><el-icon><Location /></el-icon> {{ place.address }}</div>

              <div class="tags">
                <el-tag v-for="tag in place.tags" :key="tag" size="small" effect="plain">{{ tag }}</el-tag>
              </div>

              <div class="accessibility-detail">
                <span>无障碍通道: {{ place.hasRamp ? '✅' : '❌' }}</span>
                <span>盲文标识: {{ place.hasBraille ? '✅' : '❌' }}</span>
              </div>
            </div>
          </el-card>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { Search, Location } from '@element-plus/icons-vue'

const city = ref('beijing')
const keyword = ref('')

// 模拟数据
const places = ref([
  {
    id: 1,
    name: '朝阳区图书馆',
    address: '北京市朝阳区广渠路66号',
    score: 4.9,
    tags: ['听书区', '盲文阅览室'],
    hasRamp: true,
    hasBraille: true,
    image: 'https://images.unsplash.com/photo-1521587760476-6c12a4b040da?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60'
  },
  {
    id: 2,
    name: '奥林匹克森林公园',
    address: '北京市朝阳区科荟路33号',
    score: 4.5,
    tags: ['塑胶跑道', '语音导航'],
    hasRamp: true,
    hasBraille: false,
    image: 'https://images.unsplash.com/photo-1496070242169-b672c576566b?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60'
  },
  {
    id: 3,
    name: '星巴克(手语店)',
    address: '北京市西城区西单大悦城',
    score: 5.0,
    tags: ['手语服务', '无障碍洗手间'],
    hasRamp: true,
    hasBraille: true,
    image: 'https://images.unsplash.com/photo-1509042239860-f550ce710b93?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60'
  },
  {
    id: 4,
    name: '地铁10号线-海淀黄庄',
    address: '海淀区知春路',
    score: 3.2,
    tags: ['升降梯', '语音报站'],
    hasRamp: true,
    hasBraille: false,
    image: 'https://images.unsplash.com/photo-1516724562728-afc824a36e84?ixlib=rb-1.2.1&auto=format&fit=crop&w=500&q=60'
  },
])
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
</style>