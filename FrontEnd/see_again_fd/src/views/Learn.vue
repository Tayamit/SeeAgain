<template>
  <div class="learn-container">
    <!-- 页面头部 -->
    <div class="learn-header">
      <h1>盲文学习中心</h1>
      <p>系统学习盲文知识，掌握无障碍技能</p>
    </div>

    <!-- 学习模块 -->
    <div class="learn-content">
      <!-- 步骤指示器 -->
      <div class="step-indicator">
        <div class="step-item" :class="{ completed: isCompleted.basic }">
          <div class="step-dot">
            <el-icon v-if="isCompleted.basic"><Check /></el-icon>
            <span v-else>1</span>
          </div>
          <span class="step-label">基础入门</span>
        </div>
        <div class="step-line" :class="{ completed: isCompleted.basic }"></div>
        <div class="step-item" :class="{ completed: isCompleted.alphabet && isCompleted.number }">
          <div class="step-dot">
            <el-icon v-if="isCompleted.alphabet && isCompleted.number"><Check /></el-icon>
            <span v-else>2</span>
          </div>
          <span class="step-label">英文字母与数字</span>
        </div>
        <div class="step-line" :class="{ completed: isCompleted.alphabet && isCompleted.number }"></div>
        <div class="step-item" :class="{ completed: isCompleted.chinese && isCompleted.tone }">
          <div class="step-dot">
            <el-icon v-if="isCompleted.chinese && isCompleted.tone"><Check /></el-icon>
            <span v-else>3</span>
          </div>
          <span class="step-label">汉语盲文</span>
        </div>
      </div>

      <!-- 综合复习入口 -->
      <div class="smart-review-banner" @click="startComprehensiveReview">
        <div class="banner-icon">🎯</div>
        <div class="banner-content">
          <h3>综合复习</h3>
          <p v-if="reviewStats.needReview > 0">
            错题复习: <strong>{{ reviewStats.needReview }}</strong> 道待复习 | 
            错题总数: {{ reviewStats.total }} 道
          </p>
          <p v-else-if="reviewStats.total > 0">错题复习 · 综合测试 · 模块练习</p>
          <p v-else>错题复习 · 综合测试 · 模块练习</p>
        </div>
        <el-button type="primary" class="banner-btn" @click.stop="startComprehensiveReview">
          <el-icon><DArrowRight /></el-icon> 进入综合复习
        </el-button>
      </div>

      <el-row :gutter="30">
        <!-- 基础入门模块 -->
        <el-col :span="8">
          <el-card class="module-card basic-module" :class="{ 'module-completed': isCompleted.basic && isCompleted.keyboard }" shadow="hover">
            <div class="module-header">
              <div class="module-icon">
                <el-icon size="32" color="#fff"><Reading /></el-icon>
              </div>
              <div class="module-title">
                <h3>基础入门</h3>
                <p>了解盲文的基本概念</p>
              </div>
            </div>
            <div class="module-divider"></div>
            <div class="module-content">
              <ul class="content-list">
                <li>
                  <span>盲文简介与历史</span>
                  <span class="progress-badge" :class="progress.basic">{{ progressText.basic }}</span>
                </li>
                <li>
                  <span>盲文的基本结构</span>
                  <span class="progress-badge" :class="progress.basic">{{ progressText.basic }}</span>
                </li>
                <li>
                  <span>盲文点位认识</span>
                  <span class="progress-badge" :class="progress.basic">{{ progressText.basic }}</span>
                </li>
                <li>
                  <span>盲文键盘练习</span>
                  <span class="progress-badge" :class="progress.keyboard">{{ progressText.keyboard }}</span>
                </li>
              </ul>
            </div>
            <div class="module-actions">
              <el-button type="primary" class="action-btn" @click="startLearn('basic')">
                <el-icon><DArrowRight /></el-icon> 开始学习
              </el-button>
              <el-button type="warning" class="action-btn" @click="startPractice('write')">
                <el-icon><DArrowRight /></el-icon> 键盘练习
              </el-button>
            </div>
          </el-card>
        </el-col>

        <!-- 英文字母与数字模块 -->
        <el-col :span="8">
          <el-card class="module-card english-module" :class="{ 'module-completed': isCompleted.alphabet && isCompleted.number }" shadow="hover">
            <div class="module-header">
              <div class="module-icon">
                <el-icon size="32" color="#fff"><EditPen /></el-icon>
              </div>
              <div class="module-title">
                <h3>英文字母与数字</h3>
                <p>学习 A-Z 和 0-9 的盲文</p>
              </div>
            </div>
            <div class="module-divider"></div>
            <div class="module-content">
              <ul class="content-list">
                <li>
                  <span>英文字母盲文</span>
                  <span class="progress-badge" :class="progress.alphabet">{{ progressText.alphabet }}</span>
                </li>
                <li>
                  <span>数字盲文</span>
                  <span class="progress-badge" :class="progress.number">{{ progressText.number }}</span>
                </li>
                <li>
                  <span>单元测试</span>
                  <span class="progress-badge" :class="progress.test">{{ progressText.test }}</span>
                </li>
              </ul>
            </div>
            <div class="module-actions">
              <el-button type="primary" class="action-btn" @click="startLearn('alphabet')">
                <el-icon><DArrowRight /></el-icon> 字母学习
              </el-button>
              <el-button type="success" class="action-btn" @click="startLearn('number')">
                <el-icon><DArrowRight /></el-icon> 数字学习
              </el-button>
              <el-button type="warning" class="action-btn" @click="startLearn('test')">
                <el-icon><EditPen /></el-icon> 单元测试
              </el-button>
            </div>
          </el-card>
        </el-col>

        <!-- 汉语盲文模块 -->
        <el-col :span="8">
          <el-card class="module-card chinese-module" :class="{ 'module-completed': isCompleted.chinese && isCompleted.tone }" shadow="hover">
            <div class="module-header">
              <div class="module-icon">
                <el-icon size="32" color="#fff"><Document /></el-icon>
              </div>
              <div class="module-title">
                <h3>汉语盲文</h3>
                <p>学习声母、韵母和声调</p>
              </div>
            </div>
            <div class="module-divider"></div>
            <div class="module-content">
              <ul class="content-list">
                <li>
                  <span>声母韵母盲文</span>
                  <span class="progress-badge" :class="progress.chinese">{{ progressText.chinese }}</span>
                </li>
                <li>
                  <span>声调表示方法</span>
                  <span class="progress-badge" :class="progress.tone">{{ progressText.tone }}</span>
                </li>
                <li>
                  <span>单元测试</span>
                  <span class="progress-badge" :class="progress.chineseTest">{{ progressText.chineseTest }}</span>
                </li>
              </ul>
            </div>
            <div class="module-actions">
              <el-button type="primary" class="action-btn" @click="startLearn('chinese')">
                <el-icon><DArrowRight /></el-icon> 声母韵母
              </el-button>
              <el-button type="success" class="action-btn" @click="startLearn('tone')">
                <el-icon><DArrowRight /></el-icon> 声调学习
              </el-button>
              <el-button type="warning" class="action-btn" @click="startLearn('chineseTest')">
                <el-icon><EditPen /></el-icon> 单元测试
              </el-button>
            </div>
          </el-card>
        </el-col>
      </el-row>

      <!-- 学习资源 -->
      <div class="resource-section">
        <h2 class="section-title">学习资源</h2>
        <el-row :gutter="20">
          <el-col :span="12" v-for="resource in resources" :key="resource.id">
            <el-card class="resource-card" shadow="hover" @click="openResource(resource)">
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
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Reading, EditPen, Document, VideoCamera, Headset, DArrowRight, Check } from '@element-plus/icons-vue'
import { useWrongBook } from '../hooks/useWrongBook'

const router = useRouter()

// 错题本
const { getStats } = useWrongBook()

// 复习统计
const reviewStats = computed(() => getStats())

// 存储键
const STORAGE_KEYS = {
  basic: 'see_again_basic_completed',
  keyboard: 'see_again_keyboard_completed',
  alphabet: 'see_again_braille_index',
  number: 'see_again_number_index',
  chinese: 'see_again_chinese_braille_index',
  chineseTest: 'see_again_chinese_test_completed',
  tone: 'see_again_tone_index',
  test: 'see_again_test_completed'
}

// 总数
const TOTAL_COUNT = {
  basic: 1,
  keyboard: 1,
  alphabet: 26,
  number: 10,
  chinese: 51,
  chineseTest: 1,
  tone: 5,
  test: 1
}

const progress = ref({
  basic: '',
  keyboard: '',
  alphabet: '',
  number: '',
  chinese: '',
  chineseTest: '',
  tone: '',
  test: ''
})

const progressText = computed(() => ({
  basic: progress.value.basic === 'completed' ? '已完成' : '未完成',
  keyboard: progress.value.keyboard === 'completed' ? '已完成' : '未完成',
  alphabet: progress.value.alphabet === 'completed' ? '已完成' : '未完成',
  number: progress.value.number === 'completed' ? '已完成' : '未完成',
  chinese: progress.value.chinese === 'completed' ? '已完成' : '未完成',
  chineseTest: progress.value.chineseTest === 'completed' ? '已完成' : '未完成',
  tone: progress.value.tone === 'completed' ? '已完成' : '未完成',
  test: progress.value.test === 'completed' ? '已完成' : '未完成'
}))

const isCompleted = computed(() => ({
  basic: progress.value.basic === 'completed',
  keyboard: progress.value.keyboard === 'completed',
  alphabet: progress.value.alphabet === 'completed',
  number: progress.value.number === 'completed',
  chinese: progress.value.chinese === 'completed',
  chineseTest: progress.value.chineseTest === 'completed',
  tone: progress.value.tone === 'completed',
  test: progress.value.test === 'completed'
}))

function loadProgress() {
  // 基础入门 - 简单标记
  const basicCompleted = localStorage.getItem(STORAGE_KEYS.basic)
  progress.value.basic = basicCompleted === 'true' ? 'completed' : 'incomplete'

  // 键盘练习 - 简单标记
  const keyboardCompleted = localStorage.getItem(STORAGE_KEYS.keyboard)
  progress.value.keyboard = keyboardCompleted === 'true' ? 'completed' : 'incomplete'

  // 英文字母 - 检查进度是否完成
  const alphabetIndex = localStorage.getItem(STORAGE_KEYS.alphabet)
  if (alphabetIndex !== null) {
    const idx = parseInt(alphabetIndex, 10)
    progress.value.alphabet = idx >= TOTAL_COUNT.alphabet - 1 ? 'completed' : 'incomplete'
  } else {
    progress.value.alphabet = 'incomplete'
  }

  // 数字 - 检查进度是否完成
  const numberIndex = localStorage.getItem(STORAGE_KEYS.number)
  if (numberIndex !== null) {
    const idx = parseInt(numberIndex, 10)
    progress.value.number = idx >= TOTAL_COUNT.number - 1 ? 'completed' : 'incomplete'
  } else {
    progress.value.number = 'incomplete'
  }

  // 汉语盲文 - 检查进度是否完成
  const chineseIndex = localStorage.getItem(STORAGE_KEYS.chinese)
  if (chineseIndex !== null) {
    const idx = parseInt(chineseIndex, 10)
    progress.value.chinese = idx >= TOTAL_COUNT.chinese - 1 ? 'completed' : 'incomplete'
  } else {
    progress.value.chinese = 'incomplete'
  }

  // 声调 - 检查进度是否完成
  const toneIndex = localStorage.getItem(STORAGE_KEYS.tone)
  if (toneIndex !== null) {
    const idx = parseInt(toneIndex, 10)
    progress.value.tone = idx >= TOTAL_COUNT.tone - 1 ? 'completed' : 'incomplete'
  } else {
    progress.value.tone = 'incomplete'
  }

  // 汉语盲文测试 - 完成一次即为完成
  const chineseTestCompleted = localStorage.getItem(STORAGE_KEYS.chineseTest)
  progress.value.chineseTest = chineseTestCompleted === 'true' ? 'completed' : 'incomplete'

  // 单元测试 - 完成一次测试即为完成
  const testCompleted = localStorage.getItem(STORAGE_KEYS.test)
  progress.value.test = testCompleted === 'true' ? 'completed' : 'incomplete'
}

const resources = ref([
  { id: 1, title: '视频教程', desc: '专业讲师录制的盲文教学视频', icon: 'VideoCamera', color: '#e74c3c', type: 'video' },
  { id: 2, title: '音频课程', desc: '适合视障人士的音频学习材料', icon: 'Headset', color: '#3498db', type: 'audio' }
])

const openResource = (resource) => {
  if (resource.type === 'video') {
    router.push('/learn/video')
    return
  }
  if (resource.type === 'audio') {
    router.push('/learn/audio')
    return
  }
}

const startLearn = (type) => {
  if (type === 'alphabet') {
    router.push('/learn/alphabet')
    return
  }
  if (type === 'number') {
    router.push('/learn/number')
    return
  }
  if (type === 'basic') {
    router.push('/learn/basic')
    return
  }
  if (type === 'chinese') {
    router.push('/learn/chinese')
    return
  }
  if (type === 'tone') {
    router.push('/learn/tone')
    return
  }
  if (type === 'test') {
    router.push('/learn/test')
    return
  }
  if (type === 'chineseTest') {
    router.push('/learn/chinese/test')
    return
  }
  ElMessage.info('课程内容开发中，敬请期待...')
}

// 开始综合复习
const startComprehensiveReview = () => {
  router.push('/learn/comprehensive-review')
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

onMounted(() => {
  loadProgress()
})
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

// 步骤指示器
.step-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 40px;
  padding: 20px;
  background: #fff;
  border-radius: 16px;
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.05);
}

// 智能复习横幅
.smart-review-banner {
  display: flex;
  align-items: center;
  gap: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 16px;
  padding: 24px 32px;
  margin-bottom: 30px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 8px 24px rgba(102, 126, 234, 0.3);

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 12px 32px rgba(102, 126, 234, 0.4);
  }

  .banner-icon {
    font-size: 48px;
    flex-shrink: 0;
  }

  .banner-content {
    flex: 1;
    color: #fff;

    h3 {
      font-size: 20px;
      margin: 0 0 8px 0;
      font-weight: 700;
    }

    p {
      margin: 0;
      font-size: 14px;
      opacity: 0.9;

      strong {
        font-size: 24px;
        font-weight: 700;
      }
    }
  }

  .banner-btn {
    flex-shrink: 0;
    background: rgba(255, 255, 255, 0.2);
    border: 2px solid rgba(255, 255, 255, 0.5);
    color: #fff;
    font-weight: 600;
    padding: 12px 24px;
    border-radius: 999px;
    transition: all 0.3s;

    &:hover {
      background: rgba(255, 255, 255, 0.3);
      border-color: #fff;
    }
  }
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;

  .step-dot {
    width: 48px;
    height: 48px;
    border-radius: 50%;
    background: #e0e0e0;
    color: #888;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
    font-weight: 700;
    transition: all 0.3s;
  }

  .step-label {
    font-size: 14px;
    color: #888;
    font-weight: 500;
    transition: color 0.3s;
  }

  &.completed {
    .step-dot {
      background: linear-gradient(135deg, #2e7d32, #388e3c);
      color: #fff;
    }
    .step-label {
      color: #2e7d32;
    }
  }
}

.step-line {
  width: 80px;
  height: 3px;
  background: #ddd;
  margin: 0 20px;
  margin-bottom: 28px;
  transition: all 0.3s;
  border-radius: 2px;

  &.completed {
    background: linear-gradient(90deg, #2e7d32, #388e3c);
  }
}

// 模块卡片通用样式
.module-card {
  height: 100%;
  border-radius: 16px;
  overflow: hidden;
  transition: all 0.3s ease;

  &:hover {
    transform: translateY(-8px);
    box-shadow: 0 12px 40px rgba(0, 0, 0, 0.15);
  }

  &.module-completed {
    border: 2px solid #2e7d32;

    .module-header {
      background: linear-gradient(135deg, #e8f5e9, #c8e6c9);
      margin: -20px -20px 16px -20px;
      padding: 20px;
      border-radius: 16px 16px 0 0;
    }

    .module-icon {
      background: linear-gradient(135deg, #2e7d32, #388e3c) !important;
    }

    .module-title h3 {
      color: #2e7d32;
    }
  }
}

.module-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 16px;
}

.module-icon {
  width: 56px;
  height: 56px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.basic-module .module-icon {
  background: linear-gradient(135deg, #009688, #00796b);
}

.english-module .module-icon {
  background: linear-gradient(135deg, #3498db, #2980b9);
}

.chinese-module .module-icon {
  background: linear-gradient(135deg, #e74c3c, #c0392b);
}

.module-title {
  h3 {
    margin: 0 0 4px 0;
    font-size: 18px;
    color: #333;
  }
  p {
    margin: 0;
    font-size: 13px;
    color: #888;
  }
}

.module-divider {
  height: 1px;
  background: linear-gradient(to right, transparent, #eee, transparent);
  margin: 16px 0;
}

.module-content {
  margin-bottom: 20px;
}

.content-list {
  list-style: none;
  padding: 0;
  margin: 0;
  
  li {
    color: #555;
    font-size: 14px;
    padding: 10px 0;
    display: flex;
    align-items: center;
    justify-content: space-between;
    
    &:not(:last-child) {
      border-bottom: 1px dashed #eee;
    }
  }
}

.progress-badge {
  font-size: 12px;
  padding: 2px 10px;
  border-radius: 10px;
  font-weight: 500;
  
  &.completed {
    background: #e8f5e9;
    color: #2e7d32;
  }
  
  &.incomplete {
    background: #fff3e0;
    color: #f57c00;
  }
}

.module-actions {
  display: flex;
  flex-direction: column;
  gap: 10px;
  padding-left: 0;
}

.action-btn {
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 6px;
  margin-left: 0;
}

// 学习资源
.section-title {
  color: #333;
  margin-bottom: 30px;
  padding-bottom: 10px;
  border-bottom: 2px solid #009688;
  display: inline-block;
  font-size: 20px;
}

.resource-section {
  margin-top: 50px;
}

.resource-card {
  text-align: center;
  padding: 25px;
  cursor: pointer;
  transition: all 0.3s;
  border-radius: 12px;
  
  &:hover {
    transform: translateY(-5px);
  }
  
  h4 {
    color: #333;
    margin: 15px 0 10px;
    font-size: 15px;
  }
  p {
    color: #999;
    font-size: 12px;
    margin: 0;
  }
}

@media (max-width: 768px) {
  .step-indicator {
    flex-direction: column;
    gap: 12px;
    padding: 16px;
  }

  .step-line {
    width: 3px;
    height: 30px;
    margin: 0;
  }

  .step-item {
    flex-direction: row;
    gap: 12px;

    .step-dot {
      margin-bottom: 0;
    }
  }
}
</style>
