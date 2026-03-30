<template>
  <div class="home">
    <!-- Hero Section -->
    <div class="hero">
      <div class="hero-bg-pattern"></div>
      <div class="hero-content">
        <div class="hero-eyebrow">无障碍 · 包容 · 看见</div>
        <h1>See Again</h1>
        <p class="hero-sub">无障碍生活服务平台<br>为视障人士与关爱者打造温暖的交流空间</p>
        <div class="hero-buttons">
          <el-button type="primary" size="large" class="hero-btn primary" @click="$router.push('/community')">
            进入社区
          </el-button>
          <el-button size="large" class="hero-btn secondary" @click="$router.push('/image')">
            体验盲文识别
          </el-button>
        </div>
      </div>
      <div class="hero-visual">
        <div class="braille-pattern" aria-hidden="true">
          <span v-for="i in 24" :key="i" class="braille-dot"></span>
        </div>
      </div>
    </div>

    <!-- Feature Cards -->
    <div class="features">
      <el-row :gutter="30" justify="center">
        <el-col :xs="24" :sm="12" :md="8">
          <div class="card card-green" @click="$router.push('/community')">
            <div class="card-icon-wrap">
              <el-icon class="card-icon"><ChatDotSquare /></el-icon>
            </div>
            <div class="info">
              <h3>问答社区</h3>
              <p>提出问题，向他人学习<br>分享经验，互相帮助</p>
            </div>
            <div class="card-arrow">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                <path d="M5 12h14M14 6l6 6-6 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8">
          <div class="card card-amber" @click="$router.push('/ask')">
            <div class="card-icon-wrap">
              <el-icon class="card-icon"><EditPen /></el-icon>
            </div>
            <div class="info">
              <h3>我要提问</h3>
              <p>分享你的问题和经验<br>让更多人看到并回应</p>
            </div>
            <div class="card-arrow">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                <path d="M5 12h14M14 6l6 6-6 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </div>
          </div>
        </el-col>
        <el-col :xs="24" :sm="12" :md="8">
          <div class="card card-terra" @click="$router.push('/image')">
            <div class="card-icon-wrap">
              <el-icon class="card-icon"><MagicStick /></el-icon>
            </div>
            <div class="info">
              <h3>盲文识别</h3>
              <p>上传图片，自动识别<br>文字与盲文对照学习</p>
            </div>
            <div class="card-arrow">
              <svg width="20" height="20" viewBox="0 0 24 24" fill="none">
                <path d="M5 12h14M14 6l6 6-6 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
              </svg>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>

    <!-- 热门问题 -->
    <div class="hot-section">
      <div class="section-header">
        <div class="section-title-group">
          <div class="section-eyebrow">Community</div>
          <h2>热门问题</h2>
        </div>
        <el-button text type="primary" class="see-more" @click="$router.push('/community')">
          查看更多
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" style="margin-left:4px">
            <path d="M5 12h14M14 6l6 6-6 6" stroke="currentColor" stroke-width="2" stroke-linecap="round" stroke-linejoin="round"/>
          </svg>
        </el-button>
      </div>
      <el-row :gutter="16">
        <el-col :xs="24" :sm="12" v-for="(q, idx) in hotQuestions" :key="q.id">
          <div
            class="hot-item"
            :class="`hot-item-${idx}`"
            @click="$router.push(`/qa/detail?id=${q.id}`)"
          >
            <div class="hot-index">{{ String(idx + 1).padStart(2, '0') }}</div>
            <div class="hot-body">
              <div class="hot-title">{{ q.title }}</div>
              <div class="hot-meta">
                <span class="meta-author">{{ q.author }}</span>
                <span class="meta-sep">·</span>
                <span>{{ q.answers }} 回答</span>
                <span class="meta-sep">·</span>
                <span>{{ q.views }} 浏览</span>
              </div>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { ChatDotSquare, EditPen, MagicStick } from '@element-plus/icons-vue'
import { getQuestionList } from '@/api/qa'

const hotQuestions = ref([])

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

onMounted(() => {
  fetchHotQuestions()
})
</script>

<style scoped lang="scss">
// === 温暖纸艺主题 ===
$bg-page: #fdf6ec;
$bg-surface: #ffffff;
$bg-elevated: #fefcf8;
$border: #e8dccf;
$border-light: #f0e6d8;
$accent-green: #5a8a5e;
$accent-green-dim: rgba(90, 138, 94, 0.1);
$accent-green-warm: rgba(90, 138, 94, 0.18);
$accent-amber: #c07a2e;
$accent-amber-dim: rgba(192, 122, 46, 0.1);
$accent-terra: #b05438;
$accent-terra-dim: rgba(176, 84, 56, 0.1);
$text-primary: #3d2b1f;
$text-secondary: #8b6f52;
$text-muted: #b89e7a;
$font-display: 'Georgia', 'Noto Serif SC', 'SimSun', serif;
$font-body: 'Georgia', 'Noto Sans SC', serif;

// === Hero ===
.hero {
  position: relative;
  background: linear-gradient(160deg, #fdf6ec 0%, #f8eedf 40%, #f5e4cc 100%);
  min-height: 460px;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  padding: 60px 20px;

  &::before {
    content: '';
    position: absolute;
    inset: 0;
    background-image:
      radial-gradient(ellipse at 10% 20%, rgba(192, 122, 46, 0.06) 0%, transparent 50%),
      radial-gradient(ellipse at 90% 80%, rgba(90, 138, 94, 0.06) 0%, transparent 50%);
    pointer-events: none;
  }
}

.hero-bg-pattern {
  position: absolute;
  inset: 0;
  background-image: radial-gradient(circle, rgba(192, 122, 46, 0.04) 1px, transparent 1px);
  background-size: 32px 32px;
  pointer-events: none;
}

.hero-content {
  text-align: center;
  position: relative;
  z-index: 2;
  animation: fadeSlideUp 0.8s cubic-bezier(0.22, 1, 0.36, 1) both;

  h1 {
    font-family: $font-display;
    font-size: clamp(52px, 8vw, 88px);
    font-weight: 400;
    color: $text-primary;
    margin: 0 0 24px;
    letter-spacing: 0.08em;
    line-height: 1;
  }
}

.hero-eyebrow {
  font-size: 12px;
  font-weight: 600;
  color: $accent-amber;
  letter-spacing: 0.25em;
  text-transform: uppercase;
  margin-bottom: 16px;
  font-family: $font-body;
}

.hero-sub {
  font-size: 17px;
  color: $text-secondary;
  line-height: 1.8;
  margin-bottom: 40px;
  font-family: $font-body;
}

.hero-buttons {
  display: flex;
  gap: 16px;
  justify-content: center;
  flex-wrap: wrap;
}

.hero-btn {
  padding: 14px 36px;
  border-radius: 999px;
  font-size: 15px;
  font-weight: 600;
  font-family: $font-body;
  letter-spacing: 0.03em;
  transition: all 0.25s;
  border: none;

  &.primary {
    background: $accent-green;
    color: #fff;
    box-shadow: 0 4px 16px rgba(90, 138, 94, 0.35);

    &:hover {
      background: #4a7a4e;
      box-shadow: 0 6px 24px rgba(90, 138, 94, 0.45);
      transform: translateY(-2px);
    }
  }

  &.secondary {
    background: $bg-surface;
    color: $text-primary;
    border: 1.5px solid $border;

    &:hover {
      border-color: $accent-amber;
      color: $accent-amber;
      transform: translateY(-2px);
      box-shadow: 0 4px 16px rgba(192, 122, 46, 0.12);
    }
  }
}

.hero-visual {
  position: absolute;
  right: -20px;
  top: 50%;
  transform: translateY(-50%);
  opacity: 0.06;
  pointer-events: none;

  @media (max-width: 768px) { display: none; }
}

.braille-pattern {
  display: grid;
  grid-template-columns: repeat(6, 20px);
  gap: 16px;
}

.braille-dot {
  width: 10px;
  height: 10px;
  border-radius: 50%;
  background: $text-primary;
}

@keyframes fadeSlideUp {
  from { opacity: 0; transform: translateY(30px); }
  to { opacity: 1; transform: translateY(0); }
}

// === Features ===
.features {
  margin-top: -60px;
  padding: 0 100px 60px;
  position: relative;
  z-index: 3;

  @media (max-width: 768px) { padding: 0 20px 40px; }
}

.card {
  background: $bg-surface;
  padding: 32px 28px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  gap: 20px;
  box-shadow: 0 4px 20px rgba(61, 43, 31, 0.08), 0 1px 4px rgba(61, 43, 31, 0.04);
  border: 1px solid $border-light;
  cursor: pointer;
  transition: all 0.3s cubic-bezier(0.22, 1, 0.36, 1);
  position: relative;
  overflow: hidden;

  &:hover {
    transform: translateY(-6px);
    box-shadow: 0 12px 40px rgba(61, 43, 31, 0.12), 0 2px 8px rgba(61, 43, 31, 0.06);
    border-color: transparent;
  }

  &.card-green {
    border-top: 3px solid $accent-green;
    &:hover { border-top-color: $accent-green; }
  }
  &.card-amber {
    border-top: 3px solid $accent-amber;
    &:hover { border-top-color: $accent-amber; }
  }
  &.card-terra {
    border-top: 3px solid $accent-terra;
    &:hover { border-top-color: $accent-terra; }
  }
}

.card-icon-wrap {
  width: 52px;
  height: 52px;
  border-radius: 14px;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
}

.card-green .card-icon-wrap { background: $accent-green-dim; }
.card-amber .card-icon-wrap { background: $accent-amber-dim; }
.card-terra .card-icon-wrap { background: $accent-terra-dim; }

.card-icon {
  font-size: 26px;
}

.card-green .card-icon { color: $accent-green; }
.card-amber .card-icon { color: $accent-amber; }
.card-terra .card-icon { color: $accent-terra; }

.info {
  flex: 1;

  h3 {
    font-family: $font-display;
    margin: 0 0 8px;
    font-size: 19px;
    color: $text-primary;
    font-weight: 600;
  }

  p {
    font-size: 13.5px;
    color: $text-secondary;
    line-height: 1.7;
    margin: 0;
    font-family: $font-body;
  }
}

.card-arrow {
  color: $text-muted;
  transition: all 0.2s;
  align-self: flex-end;

  .card:hover & {
    color: $accent-amber;
    transform: translateX(4px);
  }
}

// === 热门问题 ===
.hot-section {
  padding: 20px 100px 60px;
  background: $bg-page;

  @media (max-width: 768px) { padding: 20px 20px 40px; }
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  margin-bottom: 24px;
}

.section-title-group {
  .section-eyebrow {
    font-size: 11px;
    font-weight: 600;
    color: $accent-amber;
    letter-spacing: 0.2em;
    text-transform: uppercase;
    margin-bottom: 4px;
    font-family: $font-body;
  }

  h2 {
    font-family: $font-display;
    margin: 0;
    font-size: 26px;
    color: $text-primary;
    font-weight: 600;
    letter-spacing: 0.02em;
  }
}

.see-more {
  color: $accent-green;
  font-family: $font-body;
  font-size: 14px;
  display: flex;
  align-items: center;
  padding: 8px 0;

  &:hover { color: #4a7a4e; }
}

.hot-item {
  display: flex;
  align-items: flex-start;
  gap: 16px;
  padding: 20px 24px;
  background: $bg-surface;
  border-radius: 12px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.25s;
  border: 1px solid transparent;
  box-shadow: 0 1px 4px rgba(61, 43, 31, 0.05);

  &:hover {
    transform: translateX(4px);
    box-shadow: 0 4px 16px rgba(61, 43, 31, 0.09);
  }

  &-0:hover { border-color: $accent-green-dim; background: rgba(90, 138, 94, 0.03); }
  &-1:hover { border-color: $accent-amber-dim; background: rgba(192, 122, 46, 0.03); }
  &-2:hover { border-color: $accent-terra-dim; background: rgba(176, 84, 56, 0.03); }
  &-3:hover { border-color: rgba(90, 138, 94, 0.15); background: rgba(90, 138, 94, 0.02); }
}

.hot-index {
  font-family: $font-display;
  font-size: 22px;
  font-weight: 400;
  color: $border;
  line-height: 1;
  flex-shrink: 0;
  padding-top: 2px;
  transition: color 0.2s;

  .hot-item:hover & { color: $accent-amber; }
}

.hot-body { flex: 1; min-width: 0; }

.hot-title {
  font-size: 15px;
  color: $text-primary;
  margin-bottom: 8px;
  font-weight: 500;
  font-family: $font-body;
  line-height: 1.5;
}

.hot-meta {
  font-size: 12px;
  color: $text-muted;
  display: flex;
  align-items: center;
  gap: 6px;
  font-family: $font-body;
}

.meta-author { color: $text-secondary; font-weight: 500; }
.meta-sep { color: $border; }
</style>