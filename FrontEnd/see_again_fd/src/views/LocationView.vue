<script setup>
import { ref } from 'vue'

const locations = ref([
  {
    id: 1,
    name: '阳光盲人按摩中心',
    address: '朝阳区建国路88号',
    description: '这里环境非常安静，技师手法专业，门口有盲道直达，非常方便。',
    rating: 5
  },
  {
    id: 2,
    name: '市图书馆视障阅览室',
    address: '海淀区中关村南大街33号',
    description: '配备了最新的读屏软件和点字显示器，还有大量的有声读物。',
    rating: 4.8
  },
  {
    id: 3,
    name: '地铁10号线-国贸站',
    address: '朝阳区国贸',
    description: '该站点的无障碍电梯位置很好找，工作人员服务态度特别好，会主动引导。',
    rating: 4.5
  }
])
</script>

<template>
  <div class="container">
    <h1 class="page-title">无障碍地点</h1>
    
    <div class="actions">
      <button class="btn">推荐新地点</button>
    </div>

    <div class="location-list">
      <div v-for="loc in locations" :key="loc.id" class="card location-card">
        <h2 class="location-name">{{ loc.name }}</h2>
        <p class="location-address">📍 {{ loc.address }}</p>
        <p class="location-desc">{{ loc.description }}</p>
        <div class="location-rating">
          推荐指数: <span class="stars">{{ '★'.repeat(Math.floor(loc.rating)) }}</span> {{ loc.rating }}
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped>
.page-title {
  font-size: var(--font-size-xl);
  color: var(--color-primary);
  border-bottom: 2px solid var(--color-primary);
  padding-bottom: 10px;
  margin-bottom: 20px;
}

.location-name {
  color: var(--color-primary);
  font-size: var(--font-size-lg);
  margin-bottom: 5px;
}

.location-address {
  color: var(--color-accent);
  font-weight: bold;
  margin-bottom: 10px;
}

.location-rating {
  margin-top: 10px;
  font-weight: bold;
  color: var(--color-secondary);
}

.stars {
  color: var(--color-primary);
}
</style>
