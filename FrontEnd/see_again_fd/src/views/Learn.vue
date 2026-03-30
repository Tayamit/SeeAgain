<template>
  <div class="learn-container">
    <!-- 页面头部 -->
    <div class="learn-header">
      <div class="header-deco" aria-hidden="true"></div>
      <div class="header-inner">
        <div class="header-eyebrow">Braille Learning Center</div>
        <h1>盲文学习中心</h1>
        <p>系统学习盲文知识，掌握无障碍技能</p>
      </div>
    </div>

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

      <!-- 综合复习横幅 -->
      <div class="smart-review-banner" @click="startComprehensiveReview">
        <div class="banner-icon">
          <svg width="40" height="40" viewBox="0 0 40 40" fill="none">
            <circle cx="20" cy="20" r="18" stroke="rgba(255,255,255,0.4)" stroke-width="1.5"/>
            <circle cx="20" cy="20" r="12" stroke="rgba(255,255,255,0.6)" stroke-width="1.5"/>
            <path d="M20 10l2.4 5.2 5.6.8-4 3.9 1 5.6L20 23l-5 2.5 1-5.6-4-3.9 5.6-.8z" fill="rgba(255,255,255,0.8)"/>
          </svg>
        </div>
        <div class="banner-content">
          <h3>综合复习</h3>
          <p v-if="reviewStats.needReview > 0">
            错题复习: <strong>{{ reviewStats.needReview }}</strong> 道待复习 ·
            错题总数: {{ reviewStats.total }} 道
          </p>
          <p v-else-if="reviewStats.total > 0">错题复习 · 综合测试 · 模块练习</p>
          <p v-else>错题复习 · 综合测试 · 模块练习</p>
        </div>
        <el-button class="banner-btn" @click.stop="startComprehensiveReview">
          进入综合复习
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" style="margin-left:6px">
            <path d="M5 12h14M14 6l6 6-6 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </el-button>
      </div>

      <el-row :gutter="28">
        <!-- 基础入门模块 -->
        <el-col :span="8">
          <div class="module-card basic-module" :class="{ 'module-completed': isCompleted.basic && isCompleted.keyboard }">
            <div class="module-header">
              <div class="module-icon">
                <el-icon size="28" color="#fff"><Reading /></el-icon>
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
              <el-button class="action-btn primary" @click="startLearn('basic')">开始学习</el-button>
              <el-button class="action-btn secondary" @click="startPractice('write')">键盘练习</el-button>
            </div>
          </div>
        </el-col>

        <!-- 英文字母与数字模块 -->
        <el-col :span="8">
          <div class="module-card english-module" :class="{ 'module-completed': isCompleted.alphabet && isCompleted.number }">
            <div class="module-header">
              <div class="module-icon">
                <el-icon size="28" color="#fff"><EditPen /></el-icon>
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
              <el-button class="action-btn primary" @click="startLearn('alphabet')">字母学习</el-button>
              <el-button class="action-btn secondary" @click="startLearn('number')">数字学习</el-button>
              <el-button class="action-btn tertiary" @click="startLearn('test')">单元测试</el-button>
            </div>
          </div>
        </el-col>

        <!-- 汉语盲文模块 -->
        <el-col :span="8">
          <div class="module-card chinese-module" :class="{ 'module-completed': isCompleted.chinese && isCompleted.tone }">
            <div class="module-header">
              <div class="module-icon">
                <el-icon size="28" color="#fff"><Document /></el-icon>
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
              <el-button class="action-btn primary" @click="startLearn('chinese')">声母韵母</el-button>
              <el-button class="action-btn secondary" @click="startLearn('tone')">声调学习</el-button>
              <el-button class="action-btn tertiary" @click="startLearn('chineseTest')">单元测试</el-button>
            </div>
          </div>
        </el-col>
      </el-row>

      <!-- 学习资源 -->
      <div class="resource-section">
        <div class="section-title-group">
          <div class="section-eyebrow">Resources</div>
          <h2 class="section-title">学习资源</h2>
        </div>
        <el-row :gutter="20">
          <el-col :span="12">
            <div class="resource-card" @click="openResource(resources[0])">
              <div class="resource-icon-wrap">
                <svg width="28" height="28" viewBox="0 0 24 24" fill="none">
                  <rect x="2" y="4" width="20" height="16" rx="3" stroke="currentColor" stroke-width="1.5"/>
                  <path d="M10 9l5 3-5 3V9z" fill="currentColor" opacity="0.6"/>
                </svg>
              </div>
              <div class="resource-text">
                <h4>视频教程</h4>
                <p>专业讲师录制的盲文教学视频</p>
              </div>
              <div class="resource-arrow">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                  <path d="M5 12h14M14 6l6 6-6 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
            </div>
          </el-col>
          <el-col :span="12">
            <div class="resource-card" @click="openResource(resources[1])">
              <div class="resource-icon-wrap">
                <svg width="28" height="28" viewBox="0 0 24 24" fill="none">
                  <path d="M3 18v-6a9 9 0 0118 0v6" stroke="currentColor" stroke-width="1.5" stroke-linecap="round"/>
                  <path d="M21 19a2 2 0 01-2 2h-1a2 2 0 01-2-2v-3a2 2 0 012-2h3v5zM3 19a2 2 0 002 2h1a2 2 0 002-2v-3a2 2 0 00-2-2H3v5z" stroke="currentColor" stroke-width="1.5" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
              <div class="resource-text">
                <h4>音频课程</h4>
                <p>适合视障人士的音频学习材料</p>
              </div>
              <div class="resource-arrow">
                <svg width="18" height="18" viewBox="0 0 24 24" fill="none">
                  <path d="M5 12h14M14 6l6 6-6 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
                </svg>
              </div>
            </div>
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
import { Reading, EditPen, Document, Check } from '@element-plus/icons-vue'
import { useWrongBook } from '../hooks/useWrongBook'

const router = useRouter()
const { getStats } = useWrongBook()
const reviewStats = computed(() => getStats())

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
  basic: '', keyboard: '', alphabet: '', number: '',
  chinese: '', chineseTest: '', tone: '', test: ''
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
  const basicCompleted = localStorage.getItem(STORAGE_KEYS.basic)
  progress.value.basic = basicCompleted === 'true' ? 'completed' : 'incomplete'
  const keyboardCompleted = localStorage.getItem(STORAGE_KEYS.keyboard)
  progress.value.keyboard = keyboardCompleted === 'true' ? 'completed' : 'incomplete'
  const alphabetIndex = localStorage.getItem(STORAGE_KEYS.alphabet)
  progress.value.alphabet = alphabetIndex !== null && parseInt(alphabetIndex, 10) >= TOTAL_COUNT.alphabet - 1 ? 'completed' : 'incomplete'
  const numberIndex = localStorage.getItem(STORAGE_KEYS.number)
  progress.value.number = numberIndex !== null && parseInt(numberIndex, 10) >= TOTAL_COUNT.number - 1 ? 'completed' : 'incomplete'
  const chineseIndex = localStorage.getItem(STORAGE_KEYS.chinese)
  progress.value.chinese = chineseIndex !== null && parseInt(chineseIndex, 10) >= TOTAL_COUNT.chinese - 1 ? 'completed' : 'incomplete'
  const toneIndex = localStorage.getItem(STORAGE_KEYS.tone)
  progress.value.tone = toneIndex !== null && parseInt(toneIndex, 10) >= TOTAL_COUNT.tone - 1 ? 'completed' : 'incomplete'
  const chineseTestCompleted = localStorage.getItem(STORAGE_KEYS.chineseTest)
  progress.value.chineseTest = chineseTestCompleted === 'true' ? 'completed' : 'incomplete'
  const testCompleted = localStorage.getItem(STORAGE_KEYS.test)
  progress.value.test = testCompleted === 'true' ? 'completed' : 'incomplete'
}

const resources = ref([
  { id: 1, title: '视频教程', desc: '专业讲师录制的盲文教学视频', type: 'video' },
  { id: 2, title: '音频课程', desc: '适合视障人士的音频学习材料', type: 'audio' }
])

const openResource = (resource) => {
  if (resource.type === 'video') { router.push('/learn/video'); return }
  if (resource.type === 'audio') { router.push('/learn/audio'); return }
}

const startLearn = (type) => {
  const routes = {
    alphabet: '/learn/alphabet',
    number: '/learn/number',
    basic: '/learn/basic',
    chinese: '/learn/chinese',
    tone: '/learn/tone',
    test: '/learn/test',
    chineseTest: '/learn/chinese/test'
  }
  if (routes[type]) { router.push(routes[type]); return }
  ElMessage.info('课程内容开发中，敬请期待...')
}

const startComprehensiveReview = () => { router.push('/learn/comprehensive-review') }

const startPractice = (type) => {
  if (type === 'write') { router.push('/learn/keyboard'); return }
  ElMessage.info('练习功能开发中...')
}

onMounted(() => { loadProgress() })
</script>

<style scoped lang="scss">
// === 温暖纸艺主题 ===
$bg-page: #fdf6ec;
$bg-surface: #ffffff;
$bg-elevated: #fefcf8;
$bg-hover: #faf3e8;
$border: #e8dccf;
$border-light: #f0e6d8;
$accent-green: #5a8a5e;
$accent-green-dim: rgba(90, 138, 94, 0.1);
$accent-amber: #c07a2e;
$accent-amber-dim: rgba(192, 122, 46, 0.1);
$accent-terra: #b05438;
$text-primary: #3d2b1f;
$text-secondary: #8b6f52;
$text-muted: #b89e7a;
$font-display: 'Georgia', 'Noto Serif SC', 'SimSun', serif;
$font-body: 'Georgia', 'Noto Sans SC', serif;

.learn-container {
  min-height: calc(100vh - 60px);
  background: $bg-page;
  background-image:
    radial-gradient(ellipse at 15% 0%, rgba(192, 122, 46, 0.06) 0%, transparent 50%),
    radial-gradient(ellipse at 85% 100%, rgba(90, 138, 94, 0.05) 0%, transparent 50%);
}

// === 页面头部 ===
.learn-header {
  position: relative;
  background: linear-gradient(160deg, #fdf6ec 0%, #f0e2c8 100%);
  overflow: hidden;
  padding: 64px 20px 56px;
}

.header-deco {
  position: absolute;
  inset: 0;
  background-image:
    radial-gradient(circle, rgba(192, 122, 46, 0.06) 1px, transparent 1px);
  background-size: 28px 28px;
  pointer-events: none;
}

.header-inner {
  max-width: 1200px;
  margin: 0 auto;
  text-align: center;
  position: relative;
  z-index: 1;

  .header-eyebrow {
    font-size: 11px;
    font-weight: 600;
    color: $accent-amber;
    letter-spacing: 0.25em;
    text-transform: uppercase;
    margin-bottom: 12px;
    font-family: $font-body;
  }

  h1 {
    font-family: $font-display;
    font-size: 42px;
    font-weight: 600;
    color: $text-primary;
    margin: 0 0 14px;
    letter-spacing: 0.05em;
  }

  p {
    font-size: 16px;
    color: $text-secondary;
    margin: 0;
    font-family: $font-body;
  }
}

// === 内容区 ===
.learn-content {
  max-width: 1200px;
  margin: 0 auto;
  padding: 40px 20px 60px;
}

// === 步骤指示器 ===
.step-indicator {
  display: flex;
  align-items: center;
  justify-content: center;
  margin-bottom: 40px;
  padding: 28px 36px;
  background: $bg-surface;
  border-radius: 16px;
  border: 1px solid $border-light;
  box-shadow: 0 2px 12px rgba(61, 43, 31, 0.05);
}

.step-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;

  .step-dot {
    width: 50px;
    height: 50px;
    border-radius: 50%;
    background: $bg-hover;
    border: 2px solid $border;
    color: $text-muted;
    display: flex;
    align-items: center;
    justify-content: center;
    font-size: 18px;
    font-weight: 700;
    font-family: $font-display;
    transition: all 0.3s;
  }

  .step-label {
    font-size: 13px;
    color: $text-muted;
    font-weight: 500;
    font-family: $font-body;
    transition: color 0.3s;
    white-space: nowrap;
  }

  &.completed {
    .step-dot {
      background: $accent-green;
      border-color: $accent-green;
      color: #fff;
      box-shadow: 0 4px 16px rgba(90, 138, 94, 0.3);
    }
    .step-label { color: $accent-green; font-weight: 600; }
  }
}

.step-line {
  width: 80px;
  height: 3px;
  background: $border;
  margin: 0 16px;
  margin-bottom: 28px;
  transition: all 0.3s;
  border-radius: 2px;

  &.completed { background: $accent-green; }
}

// === 综合复习横幅 ===
.smart-review-banner {
  display: flex;
  align-items: center;
  gap: 20px;
  background: linear-gradient(135deg, $accent-amber 0%, darken($accent-amber, 12%) 100%);
  border-radius: 16px;
  padding: 24px 32px;
  margin-bottom: 36px;
  cursor: pointer;
  transition: all 0.3s ease;
  box-shadow: 0 6px 24px rgba(192, 122, 46, 0.3);
  position: relative;
  overflow: hidden;

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    background: radial-gradient(ellipse at 30% 50%, rgba(255,255,255,0.1) 0%, transparent 70%);
    pointer-events: none;
  }

  &:hover {
    transform: translateY(-3px);
    box-shadow: 0 12px 36px rgba(192, 122, 46, 0.4);
  }

  .banner-icon { flex-shrink: 0; }

  .banner-content {
    flex: 1;
    color: #fff;

    h3 {
      font-family: $font-display;
      font-size: 20px;
      margin: 0 0 6px;
      font-weight: 600;
    }

    p {
      margin: 0;
      font-size: 14px;
      opacity: 0.9;
      font-family: $font-body;

      strong {
        font-size: 22px;
        font-weight: 700;
      }
    }
  }

  .banner-btn {
    flex-shrink: 0;
    background: rgba(255, 255, 255, 0.2);
    border: 1.5px solid rgba(255, 255, 255, 0.5);
    color: #fff;
    font-weight: 600;
    padding: 10px 22px;
    border-radius: 999px;
    font-family: $font-body;
    font-size: 14px;
    display: flex;
    align-items: center;
    transition: all 0.2s;

    &:hover {
      background: rgba(255, 255, 255, 0.3);
      border-color: #fff;
    }
  }
}

// === 模块卡片 ===
.module-card {
  height: 100%;
  border-radius: 16px;
  border: 1px solid $border-light;
  overflow: hidden;
  transition: all 0.3s ease;
  background: $bg-surface;
  box-shadow: 0 2px 12px rgba(61, 43, 31, 0.05);
  margin-bottom: 16px;

  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 12px 36px rgba(61, 43, 31, 0.1);
  }

  &.module-completed {
    border: 2px solid $accent-green;

    .module-header { background: rgba($accent-green, 0.05); }
    .module-icon { background: linear-gradient(135deg, $accent-green, darken($accent-green, 8%)) !important; }
    .module-title h3 { color: $accent-green; }
  }
}

.module-header {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 24px 24px 20px;
  transition: background 0.3s;
}

.module-icon {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.basic-module .module-icon { background: linear-gradient(135deg, $accent-green, darken($accent-green, 8%)); }
.english-module .module-icon { background: linear-gradient(135deg, #5a7aaa, #4a6a9a); }
.chinese-module .module-icon { background: linear-gradient(135deg, $accent-terra, darken($accent-terra, 8%)); }

.module-title {
  h3 {
    font-family: $font-display;
    margin: 0 0 4px;
    font-size: 18px;
    color: $text-primary;
    font-weight: 600;
  }
  p {
    margin: 0;
    font-size: 13px;
    color: $text-secondary;
    font-family: $font-body;
  }
}

.module-divider {
  height: 1px;
  background: linear-gradient(to right, transparent, $border-light, transparent);
  margin: 0 24px;
}

.module-content { padding: 16px 24px; }

.content-list {
  list-style: none;
  padding: 0;
  margin: 0;

  li {
    color: $text-secondary;
    font-size: 14px;
    padding: 11px 0;
    display: flex;
    align-items: center;
    justify-content: space-between;
    font-family: $font-body;

    &:not(:last-child) { border-bottom: 1px dashed $border-light; }
  }
}

.progress-badge {
  font-size: 11px;
  padding: 3px 10px;
  border-radius: 999px;
  font-weight: 500;
  font-family: $font-body;

  &.completed { background: rgba($accent-green, 0.1); color: $accent-green; }
  &.incomplete { background: rgba($accent-amber, 0.1); color: $accent-amber; }
}

.module-actions {
  display: flex;
  flex-direction: column;
  gap: 8px;
  padding: 0 24px 20px;
}

.action-btn {
  width: 100%;
  border-radius: 8px;
  font-family: $font-body;
  font-size: 14px;
  font-weight: 500;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 10px;

  &.primary {
    background: $accent-green;
    border-color: $accent-green;
    color: #fff;
    &:hover { background: darken($accent-green, 6%); border-color: darken($accent-green, 6%); }
  }

  &.secondary {
    background: $bg-surface;
    border: 1.5px solid $border;
    color: $text-primary;
    &:hover { border-color: $accent-amber; color: $accent-amber; background: $accent-amber-dim; }
  }

  &.tertiary {
    background: $bg-hover;
    border: 1.5px solid $border-light;
    color: $text-secondary;
    &:hover { border-color: $accent-terra; color: $accent-terra; background: rgba($accent-terra, 0.05); }
  }
}

// === 学习资源 ===
.resource-section { margin-top: 48px; }

.section-title-group {
  margin-bottom: 28px;

  .section-eyebrow {
    font-size: 11px;
    font-weight: 600;
    color: $accent-amber;
    letter-spacing: 0.2em;
    text-transform: uppercase;
    margin-bottom: 6px;
    font-family: $font-body;
  }
}

.section-title {
  font-family: $font-display;
  font-size: 24px;
  color: $text-primary;
  font-weight: 600;
  margin: 0;
  display: inline-block;
  padding-bottom: 10px;
  border-bottom: 2px solid $accent-amber;
}

.resource-card {
  display: flex;
  align-items: center;
  gap: 20px;
  background: $bg-surface;
  border-radius: 14px;
  border: 1px solid $border-light;
  padding: 24px;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 1px 6px rgba(61, 43, 31, 0.04);
  margin-bottom: 16px;

  &:hover {
    transform: translateY(-4px);
    box-shadow: 0 8px 28px rgba(61, 43, 31, 0.1);
    border-color: rgba($accent-amber, 0.3);

    .resource-arrow { color: $accent-amber; transform: translateX(4px); }
  }
}

.resource-icon-wrap {
  width: 56px;
  height: 56px;
  border-radius: 14px;
  background: $accent-amber-dim;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  color: $accent-amber;
}

.resource-text {
  flex: 1;

  h4 {
    font-family: $font-display;
    font-size: 16px;
    color: $text-primary;
    margin: 0 0 4px;
    font-weight: 600;
  }

  p {
    font-size: 13px;
    color: $text-secondary;
    margin: 0;
    font-family: $font-body;
  }
}

.resource-arrow {
  color: $text-muted;
  transition: all 0.2s;
  flex-shrink: 0;
}

// === 响应式 ===
@media (max-width: 768px) {
  .step-indicator {
    flex-direction: column;
    gap: 12px;
    padding: 20px;
  }

  .step-line {
    width: 3px;
    height: 24px;
    margin: 0;
  }

  .step-item {
    flex-direction: row;
    gap: 12px;

    .step-dot { margin-bottom: 0; }
  }

  .smart-review-banner {
    flex-direction: column;
    text-align: center;
    padding: 20px;
  }
}
</style>
