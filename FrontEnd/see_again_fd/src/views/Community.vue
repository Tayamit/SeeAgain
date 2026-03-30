<template>
  <div class="community-container">
    <!-- 页面头部 -->
    <div class="page-header">
      <div class="header-inner">
        <div class="header-text">
          <div class="header-eyebrow">Community</div>
          <h1>问答社区</h1>
          <p>提出问题，分享经验，看见彼此</p>
        </div>
        <el-button type="primary" class="ask-btn" @click="$router.push('/ask')">
          <svg width="16" height="16" viewBox="0 0 24 24" fill="none" style="margin-right:6px">
            <path d="M12 5v14M5 12h14" stroke="currentColor" stroke-width="2.5" stroke-linecap="round"/>
          </svg>
          我要提问
        </el-button>
      </div>
    </div>

    <div class="community-layout">
      <!-- 左侧：板块导航 -->
      <div class="sidebar">
        <div class="sidebar-section">
          <div class="sidebar-title">讨论板块</div>
          <div
            v-for="item in categories"
            :key="item.id"
            class="menu-item"
            :class="{ active: activeCategory === item.id }"
            @click="filterPosts(item.id)"
          >
            <el-icon class="menu-icon"><component :is="item.icon" /></el-icon>
            <span>{{ item.name }}</span>
          </div>
        </div>
      </div>

      <!-- 右侧：帖子列表 -->
      <div class="main-list">
        <!-- 排序控制条 -->
        <div class="list-toolbar">
          <div class="sort-tabs">
            <button
              v-for="tab in sortOptions"
              :key="tab.value"
              class="sort-tab"
              :class="{ active: sortType === tab.value }"
              @click="handleSortChange(tab.value)"
            >
              {{ tab.label }}
            </button>
          </div>
          <div class="result-count" v-if="!loading">
            共 {{ filteredPosts.length }} 条内容
          </div>
        </div>

        <!-- 加载中 -->
        <div v-if="loading" class="loading-state">
          <div v-for="i in 3" :key="i" class="skeleton-card"></div>
        </div>

        <!-- 空状态 -->
        <div v-else-if="filteredPosts.length === 0" class="empty-state">
          <svg width="48" height="48" viewBox="0 0 48 48" fill="none">
            <circle cx="24" cy="24" r="20" stroke="#e8dccf" stroke-width="1.5" stroke-dasharray="5 4"/>
            <path d="M16 24h16M24 16v16" stroke="#e8dccf" stroke-width="1.5" stroke-linecap="round"/>
          </svg>
          <p>暂无内容</p>
          <el-button size="small" @click="$router.push('/ask')">发布第一个问题</el-button>
        </div>

        <!-- 帖子列表 -->
        <div v-else class="post-list">
          <div
            v-for="post in filteredPosts"
            :key="post.id"
            class="post-card"
            @click="$router.push(`/qa/detail?id=${post.id}`)"
          >
            <!-- 左侧统计 -->
            <div class="post-stats">
              <div class="stat-item" :class="{ solved: post.isSolved }">
                <span class="stat-num">{{ post.answerCount }}</span>
                <span class="stat-label">{{ post.isSolved ? '已解决' : '回答' }}</span>
              </div>
            </div>

            <!-- 内容主体 -->
            <div class="post-content">
              <div class="post-header">
                <el-tag v-if="post.type === 'qa'" size="small" effect="dark" class="tag-qa">问答</el-tag>
                <el-tag v-else size="small" type="info" effect="plain" class="tag-discuss">讨论</el-tag>
                <h3 class="post-title">{{ post.title }}</h3>
              </div>

              <p class="post-desc">{{ post.desc }}</p>

              <div class="post-footer">
                <div class="post-tags">
                  <el-tag v-for="tag in post.tags" :key="tag" size="small" class="tag-chip">{{ tag }}</el-tag>
                </div>
                <div class="post-meta">
                  <span class="meta-author">
                    <svg width="12" height="12" viewBox="0 0 24 24" fill="none" style="margin-right:3px">
                      <circle cx="12" cy="8" r="4" stroke="currentColor" stroke-width="2"/>
                      <path d="M4 20c0-4 3.6-7 8-7s8 3 8 7" stroke="currentColor" stroke-width="2" stroke-linecap="round"/>
                    </svg>
                    {{ post.author }}
                  </span>
                  <span class="meta-time">{{ post.time }}</span>
                  <span class="meta-sep">·</span>
                  <span class="meta-views">
                    <svg width="12" height="12" viewBox="0 0 24 24" fill="none" style="margin-right:3px">
                      <path d="M1 12s4-8 11-8 11 8 11 8-4 8-11 8-11-8-11-8z" stroke="currentColor" stroke-width="2"/>
                      <circle cx="12" cy="12" r="3" stroke="currentColor" stroke-width="2"/>
                    </svg>
                    {{ post.views }}
                  </span>
                  <span class="meta-sep">·</span>
                  <span class="meta-likes">
                    <svg width="12" height="12" viewBox="0 0 24 24" fill="none" style="margin-right:3px">
                      <path d="M20.84 4.61a5.5 5.5 0 00-7.78 0L12 5.67l-1.06-1.06a5.5 5.5 0 00-7.78 7.78l1.06 1.06L12 21.23l7.78-7.78 1.06-1.06a5.5 5.5 0 000-7.78z" stroke="currentColor" stroke-width="2"/>
                    </svg>
                    {{ post.likes }}
                  </span>
                </div>
              </div>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { QuestionFilled, Monitor, ChatLineSquare, Trophy } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getQuestionList, getCategoryList } from '@/api/qa'

const activeCategory = ref(0)
const sortType = ref('new')
const loading = ref(false)

const sortOptions = [
  { value: 'new', label: '最新发布' },
  { value: 'hot', label: '热门回复' },
  { value: 'unanswered', label: '等待回答' }
]

// 板块定义
const categories = ref([
  { id: 0, name: '全部', icon: 'QuestionFilled' }
])

// 获取分类列表
const fetchCategories = async () => {
  try {
    const data = await getCategoryList()
    categories.value = [
      { id: 0, name: '全部', icon: 'QuestionFilled' },
      ...data.map(c => ({ id: c.categoryId, name: c.name, icon: c.icon || 'QuestionFilled' }))
    ]
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

// 混合数据源
const allPosts = ref([])

const parseTags = (tagsJson) => {
  if (!tagsJson) return []
  if (Array.isArray(tagsJson)) return tagsJson
  try {
    return JSON.parse(tagsJson)
  } catch (error) {
    return []
  }
}

// 获取帖子列表
const fetchPosts = async () => {
  loading.value = true
  try {
    const params = {
      page: 1,
      size: 20,
      categoryId: activeCategory.value === 0 ? undefined : activeCategory.value,
      sort: sortType.value
    }

    const response = await getQuestionList(params)
    const records = response.records || []

    allPosts.value = records.map(q => ({
      id: q.questionId,
      type: 'qa',
      title: q.title,
      desc: q.content?.substring(0, 120) || '',
      tags: parseTags(q.tags),
      author: q.authorName || '匿名用户',
      time: q.createTimeStr || q.createTime,
      views: q.views || 0,
      likes: q.likes || 0,
      answerCount: q.answers || 0,
      isSolved: q.isSolved === 1,
      categoryId: q.categoryId
    }))
  } catch (error) {
    ElMessage.error('获取帖子列表失败')
    console.error('获取帖子列表失败:', error)
  } finally {
    loading.value = false
  }
}

// 筛选逻辑
const filteredPosts = computed(() => {
  if (activeCategory.value === 0) return allPosts.value
  return allPosts.value.filter(p => p.categoryId === activeCategory.value)
})

const filterPosts = (id) => {
  activeCategory.value = id
  fetchPosts()
}

const handleSortChange = (type) => {
  sortType.value = type
  fetchPosts()
}

onMounted(() => {
  fetchCategories()
  fetchPosts()
})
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
$accent-amber: #c07a2e;
$text-primary: #3d2b1f;
$text-secondary: #8b6f52;
$text-muted: #b89e7a;
$font-display: 'Georgia', 'Noto Serif SC', 'SimSun', serif;
$font-body: 'Georgia', 'Noto Sans SC', serif;

.community-container {
  min-height: 100vh;
  background: $bg-page;
  background-image:
    radial-gradient(ellipse at 5% 0%, rgba(192, 122, 46, 0.05) 0%, transparent 50%),
    radial-gradient(ellipse at 95% 100%, rgba(90, 138, 94, 0.05) 0%, transparent 50%);
}

// === 页面头部 ===
.page-header {
  background: linear-gradient(160deg, #fdf6ec 0%, #f5e8d0 100%);
  border-bottom: 1px solid $border;
  padding: 48px 0 36px;
}

.header-inner {
  max-width: 1100px;
  margin: 0 auto;
  padding: 0 40px;
  display: flex;
  align-items: flex-end;
  justify-content: space-between;

  @media (max-width: 768px) {
    flex-direction: column;
    align-items: flex-start;
    gap: 20px;
    padding: 0 20px;
  }
}

.header-text {
  .header-eyebrow {
    font-size: 11px;
    font-weight: 600;
    color: $accent-amber;
    letter-spacing: 0.2em;
    text-transform: uppercase;
    margin-bottom: 8px;
    font-family: $font-body;
  }

  h1 {
    font-family: $font-display;
    font-size: 36px;
    font-weight: 600;
    color: $text-primary;
    margin: 0 0 8px;
    letter-spacing: 0.03em;
  }

  p {
    font-size: 15px;
    color: $text-secondary;
    margin: 0;
    font-family: $font-body;
  }
}

.ask-btn {
  background: $accent-green;
  border: none;
  color: #fff;
  border-radius: 999px;
  padding: 12px 28px;
  font-family: $font-body;
  font-weight: 600;
  font-size: 14px;
  display: flex;
  align-items: center;
  box-shadow: 0 4px 16px rgba(90, 138, 94, 0.3);
  transition: all 0.2s;
  flex-shrink: 0;

  &:hover {
    background: #4a7a4e;
    box-shadow: 0 6px 24px rgba(90, 138, 94, 0.4);
    transform: translateY(-1px);
  }
}

// === 布局 ===
.community-layout {
  max-width: 1100px;
  margin: 0 auto;
  display: flex;
  gap: 28px;
  padding: 32px 40px 48px;

  @media (max-width: 768px) {
    flex-direction: column;
    padding: 20px 20px 40px;
  }
}

// === 左侧边栏 ===
.sidebar {
  width: 220px;
  flex-shrink: 0;

  @media (max-width: 768px) { width: 100%; }
}

.sidebar-section {
  background: $bg-surface;
  border-radius: 14px;
  border: 1px solid $border-light;
  padding: 20px;
  box-shadow: 0 2px 8px rgba(61, 43, 31, 0.04);
  position: sticky;
  top: 76px;
}

.sidebar-title {
  font-family: $font-display;
  font-size: 12px;
  font-weight: 700;
  color: $text-muted;
  letter-spacing: 0.1em;
  text-transform: uppercase;
  margin-bottom: 12px;
  padding: 0 8px;
}

.menu-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 12px;
  border-radius: 8px;
  cursor: pointer;
  color: $text-secondary;
  font-size: 14px;
  font-family: $font-body;
  transition: all 0.2s;
  margin-bottom: 2px;

  .menu-icon { font-size: 16px; flex-shrink: 0; }

  &:hover {
    background: $bg-hover;
    color: $text-primary;
  }

  &.active {
    background: rgba($accent-green, 0.1);
    color: $accent-green;
    font-weight: 600;
  }
}

// === 右侧主列表 ===
.main-list { flex: 1; min-width: 0; }

.list-toolbar {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
  padding: 0 4px;
}

.sort-tabs {
  display: flex;
  gap: 4px;
}

.sort-tab {
  padding: 7px 18px;
  border-radius: 999px;
  border: 1.5px solid transparent;
  background: none;
  cursor: pointer;
  font-size: 13.5px;
  color: $text-secondary;
  font-family: $font-body;
  transition: all 0.2s;
  font-weight: 500;

  &:hover { background: $bg-hover; color: $text-primary; }

  &.active {
    background: $bg-surface;
    border-color: $border;
    color: $accent-green;
    font-weight: 600;
    box-shadow: 0 1px 4px rgba(61, 43, 31, 0.06);
  }
}

.result-count {
  font-size: 12px;
  color: $text-muted;
  font-family: $font-body;
}

// === 加载骨架 ===
.loading-state {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.skeleton-card {
  height: 120px;
  background: linear-gradient(90deg, $bg-surface 25%, $bg-elevated 50%, $bg-surface 75%);
  background-size: 200% 100%;
  animation: shimmer 1.4s infinite;
  border-radius: 14px;
  border: 1px solid $border-light;
}

@keyframes shimmer {
  0% { background-position: 200% 0; }
  100% { background-position: -200% 0; }
}

// === 空状态 ===
.empty-state {
  text-align: center;
  padding: 64px 40px;
  background: $bg-surface;
  border-radius: 14px;
  border: 1px dashed $border;

  svg { margin-bottom: 16px; }
  p { color: $text-muted; font-size: 14px; margin-bottom: 16px; font-family: $font-body; }
}

// === 帖子列表 ===
.post-list { display: flex; flex-direction: column; gap: 10px; }

.post-card {
  background: $bg-surface;
  border-radius: 14px;
  border: 1px solid $border-light;
  padding: 20px 22px;
  display: flex;
  align-items: flex-start;
  gap: 20px;
  cursor: pointer;
  transition: all 0.25s;
  box-shadow: 0 1px 4px rgba(61, 43, 31, 0.04);

  &:hover {
    transform: translateX(4px);
    border-color: rgba($accent-green, 0.25);
    box-shadow: 0 4px 16px rgba(61, 43, 31, 0.08);
  }

  @media (max-width: 480px) { flex-direction: column; }
}

// 左侧统计
.post-stats {
  flex-shrink: 0;
  padding-top: 4px;
}

.stat-item {
  border: 1.5px solid $border;
  border-radius: 8px;
  width: 58px;
  height: 58px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  transition: all 0.2s;

  &.solved {
    border-color: $accent-green;
    background: rgba($accent-green, 0.06);
  }

  .stat-num {
    font-size: 20px;
    font-weight: 700;
    color: $text-primary;
    line-height: 1.2;
    font-family: $font-display;
  }

  .stat-label {
    font-size: 11px;
    color: $text-muted;
    font-family: $font-body;
  }

  &.solved .stat-label { color: $accent-green; }
}

// 内容
.post-content { flex: 1; min-width: 0; }

.post-header {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 8px;
  flex-wrap: wrap;
}

.tag-qa {
  background: $accent-green !important;
  border-color: $accent-green !important;
  font-size: 11px;
  font-family: $font-body;
}

.tag-discuss {
  background: $bg-hover !important;
  border-color: $border !important;
  color: $text-secondary !important;
  font-size: 11px;
  font-family: $font-body;
}

.post-title {
  font-family: $font-body;
  font-size: 16px;
  color: $text-primary;
  margin: 0;
  font-weight: 600;
  line-height: 1.4;
  flex: 1;
  transition: color 0.15s;

  .post-card:hover & { color: $accent-amber; }
}

.post-desc {
  font-size: 13.5px;
  color: $text-muted;
  margin: 0 0 12px;
  line-height: 1.6;
  font-family: $font-body;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
}

.post-footer {
  display: flex;
  align-items: center;
  justify-content: space-between;
  flex-wrap: wrap;
  gap: 8px;
}

.post-tags { display: flex; flex-wrap: wrap; gap: 6px; }

.tag-chip {
  background: $bg-hover !important;
  border-color: $border !important;
  color: $text-secondary !important;
  font-size: 11px;
  font-family: $font-body;
  border-radius: 6px !important;
}

.post-meta {
  display: flex;
  align-items: center;
  gap: 6px;
  font-size: 12px;
  color: $text-muted;
  font-family: $font-body;
  flex-wrap: wrap;
}

.meta-author {
  color: $text-secondary;
  font-weight: 500;
  display: flex;
  align-items: center;
}
.meta-sep { color: $border; }
.meta-views, .meta-likes { display: flex; align-items: center; }
</style>