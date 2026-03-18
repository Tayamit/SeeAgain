<template>
  <div class="learn-container">
    <!-- 页面头部 -->
    <div class="learn-header">
      <h1>盲文学习中心</h1>
      <p>系统学习盲文知识，掌握无障碍技能</p>
    </div>

    <!-- 学习模块 -->
    <div class="learn-content">
      <el-row :gutter="30">
        <!-- 基础入门 -->
        <el-col :span="8">
          <el-card class="learn-card" shadow="hover">
            <div class="card-icon">
              <el-icon size="48" color="#009688"><Reading /></el-icon>
            </div>
            <h3>基础入门</h3>
            <p>了解盲文的基本概念、历史发展和使用场景</p>
            <ul class="course-list">
              <li>盲文简介与历史</li>
              <li>盲文的基本结构</li>
              <li>盲文点位认识</li>
            </ul>
            <el-button type="primary" @click="startLearn('basic')">开始学习</el-button>
          </el-card>
        </el-col>

        <!-- 字母数字 -->
        <el-col :span="8">
          <el-card class="learn-card" shadow="hover">
            <div class="card-icon">
              <el-icon size="48" color="#009688"><EditPen /></el-icon>
            </div>
            <h3>字母与数字</h3>
            <p>学习盲文字母表和数字的表示方法</p>
            <ul class="course-list">
              <li>英文字母盲文</li>
              <li>数字盲文表示</li>
              <li>标点符号盲文</li>
            </ul>
            <el-button type="primary" @click="startLearn('alphabet')">开始学习</el-button>
          </el-card>
        </el-col>

        <!-- 汉语盲文 -->
        <el-col :span="8">
          <el-card class="learn-card" shadow="hover">
            <div class="card-icon">
              <el-icon size="48" color="#009688"><Document /></el-icon>
            </div>
            <h3>汉语盲文</h3>
            <p>学习中文盲文的拼写规则和常用词汇</p>
            <ul class="course-list">
              <li>声母韵母盲文</li>
              <li>声调表示方法</li>
              <li>常用词汇练习</li>
            </ul>
            <el-button type="primary" @click="startLearn('chinese')">开始学习</el-button>
          </el-card>
        </el-col>
      </el-row>

      <!-- 练习区域 -->
      <div class="practice-section">
        <h2>互动练习</h2>
        <el-row :gutter="20">
          <el-col :span="12">
            <el-card class="practice-card">
              <h4><el-icon><Aim /></el-icon> 盲文识别练习</h4>
              <p>看盲文点位，选择对应的字母或汉字</p>
              <el-button @click="startPractice('recognize')">开始练习</el-button>
            </el-card>
          </el-col>
          <el-col :span="12">
            <el-card class="practice-card">
              <h4><el-icon><Edit /></el-icon> 盲文键盘基础练习</h4>
              <p>听从语音指引，选择正确的按钮，快速熟悉键盘</p>
              <el-button @click="startPractice('write')">开始练习</el-button>
            </el-card>
          </el-col>
        </el-row>
      </div>

      <!-- 学习资源 -->
      <div class="resource-section">
        <h2>学习资源</h2>
        <el-row :gutter="20">
          <el-col :span="6" v-for="resource in resources" :key="resource.id">
            <el-card class="resource-card" shadow="hover">
              <el-icon size="32" :color="resource.color"><component :is="resource.icon" /></el-icon>
              <h4>{{ resource.title }}</h4>
              <p>{{ resource.desc }}</p>
            </el-card>
          </el-col>
        </el-row>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Reading, EditPen, Document, Aim, Edit, VideoCamera, Headset, Download, Link } from '@element-plus/icons-vue'

const router = useRouter()

const resources = ref([
  { id: 1, title: '视频教程', desc: '专业讲师录制的盲文教学视频', icon: 'VideoCamera', color: '#e74c3c' },
  { id: 2, title: '音频课程', desc: '适合视障人士的音频学习材料', icon: 'Headset', color: '#3498db' },
  { id: 3, title: '资料下载', desc: '盲文学习PDF、练习册等资料', icon: 'Download', color: '#2ecc71' },
  { id: 4, title: '外部链接', desc: '优质的盲文学习网站推荐', icon: 'Link', color: '#9b59b6' }
])

const startLearn = (type) => {
  if (type === 'alphabet') {
    router.push('/learn/alphabet')
    return
  }
  if (type === 'basic') {
    router.push('/learn/basic')
    return
  }
  ElMessage.info('课程内容开发中，敬请期待...')
}

const startPractice = (type) => {
  if (type === 'write') {
    router.push('/learn/keyboard')
    return
  }
  if (type === 'recognize') {
    ElMessage.info('识别练习开发中...')
    return
  }
  ElMessage.info('练习功能开发中...')
}
</script>

<style scoped lang="scss">
.learn-container {
  min-height: calc(100vh - 60px);
  background: #f5f7fa;
}

.learn-header {
  background: linear-gradient(135deg, #0f3d35 0%, #009688 100%);
  color: #fff;
  text-align: center;
  padding: 60px 20px;
  
  h1 { font-size: 36px; margin-bottom: 15px; }
  p { font-size: 16px; opacity: 0.8; }
}

.learn-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px;
}

.learn-card {
  text-align: center;
  padding: 20px;
  height: 100%;
  
  .card-icon { margin-bottom: 20px; }
  h3 { color: #333; margin-bottom: 10px; }
  p { color: #666; font-size: 14px; margin-bottom: 15px; }
  
  .course-list {
    text-align: left;
    padding-left: 20px;
    margin-bottom: 20px;
    
    li {
      color: #666;
      font-size: 14px;
      margin-bottom: 8px;
    }
  }
}

.practice-section, .resource-section {
  margin-top: 50px;
  
  h2 {
    color: #333;
    margin-bottom: 20px;
    padding-bottom: 10px;
    border-bottom: 2px solid #009688;
    display: inline-block;
  }
}

.practice-card {
  text-align: center;
  padding: 30px;
  
  h4 {
    display: flex;
    align-items: center;
    justify-content: center;
    gap: 8px;
    color: #333;
    margin-bottom: 10px;
  }
  
  p { color: #666; margin-bottom: 20px; }
}

.resource-card {
  text-align: center;
  padding: 25px;
  cursor: pointer;
  transition: all 0.3s;
  
  &:hover { transform: translateY(-5px); }
  
  h4 { color: #333; margin: 15px 0 10px; }
  p { color: #999; font-size: 12px; margin: 0; }
}
</style>
