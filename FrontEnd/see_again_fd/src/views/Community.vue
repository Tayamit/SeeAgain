<template>
  <div class="community-container">
    <div class="community-layout">
      <!-- 左侧：板块与操作 -->
      <div class="sidebar">
        <!-- 发布操作区 -->
        <el-card class="action-card" shadow="hover">
          <el-button type="success" class="full-btn mb-10" @click="$router.push('/ask')">
            <el-icon class="mr-5"><QuestionFilled /></el-icon> 我要提问
          </el-button>
          <el-button type="primary" class="full-btn" plain>
          <el-icon class="mr-5"><EditPen /></el-icon> 发布动态
          </el-button>
        </el-card>

        <!-- 板块导航 -->
        <el-card class="menu-card" shadow="never">
          <div class="menu-title">讨论板块</div>
          <div
              v-for="item in categories"
              :key="item.id"
              class="menu-item"
              :class="{ active: activeCategory === item.id }"
              @click="filterPosts(item.id)"
          >
            <el-icon class="menu-icon"><component :is="item.icon" /></el-icon>
            {{ item.name }}
          </div>
        </el-card>
      </div>

      <!-- 右侧：混合列表 -->
      <div class="main-list">
        <!-- 顶部筛选 -->
        <div class="list-header">
          <span :class="{ active: sortType === 'new' }" @click="handleSortChange('new')">最新发布</span>
          <span class="divider">|</span>
          <span :class="{ active: sortType === 'hot' }" @click="handleSortChange('hot')">热门回复</span>
          <span class="divider">|</span>
          <span :class="{ active: sortType === 'unanswered' }" @click="handleSortChange('unanswered')">等待回答</span>
        </div>

        <el-card shadow="hover" v-for="post in filteredPosts" :key="post.id" class="post-card" @click="$router.push(`/qa/detail?id=${post.id}`)">
          <div class="post-body">
            <!-- 如果是问答类型，显示回答数统计块 -->
            <div v-if="post.type === 'qa'" class="qa-stats">
              <div class="count-box" :class="{ solved: post.isSolved }">
                <span class="num">{{ post.answerCount }}</span>
                <span class="txt">{{ post.isSolved ? '已解决' : '回答' }}</span>
              </div>
            </div>

            <!-- 内容主体 -->
            <div class="content-area">
              <div class="post-header">
                <el-tag v-if="post.type === 'qa'" size="small" effect="dark" color="#009688" style="border:none">问答</el-tag>
                <el-tag v-else size="small" type="info" effect="plain">讨论</el-tag>
                <h3 class="title">{{ post.title }}</h3>
              </div>

              <p class="desc">{{ post.desc }}</p>

              <div class="meta-row">
                <div class="left-meta">
                  <el-tag v-for="tag in post.tags" :key="tag" size="small" class="tag-item">{{ tag }}</el-tag>
                  <span class="author">{{ post.author }}</span>
                  <span class="time">{{ post.time }}</span>
                </div>
                <div class="right-actions">
                  <span><el-icon><View /></el-icon> {{ post.views }}</span>
                  <span><el-icon><Star /></el-icon> {{ post.likes }}</span>
                </div>
              </div>
            </div>
          </div>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { EditPen, QuestionFilled, View, Star, Monitor, ChatLineSquare, Coffee, Trophy } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'
import { getQuestionList, getCategoryList } from '@/api/qa'

const activeCategory = ref(0) // 0 代表全部
const sortType = ref('new')
const loading = ref(false)

// 板块定义
const categories = ref([
  { id: 0, name: '综合推荐', icon: 'Monitor' }
])

// 获取分类列表
const fetchCategories = async () => {
  try {
    const data = await getCategoryList()
    // 添加"综合推荐"选项
    categories.value = [
      { id: 0, name: '综合推荐', icon: 'Monitor' },
      ...data.map(c => ({ id: c.categoryId, name: c.name, icon: c.icon || 'QuestionFilled' }))
    ]
  } catch (error) {
    console.error('获取分类失败:', error)
  }
}

// 混合数据源（包含问答和普通帖子）
const allPosts = ref([])

// 解析标签JSON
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
    
    // 转换数据格式
    allPosts.value = records.map(q => ({
      id: q.questionId,
      type: 'qa',
      title: q.title,
      desc: q.content?.substring(0, 100) || '',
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

// 监听排序类型变化
const handleSortChange = (type) => {
  sortType.value = type
  fetchPosts()
}

// 页面加载时获取数据
onMounted(() => {
  fetchCategories()
  fetchPosts()
})
</script>

<style scoped lang="scss">
.community-container { background: #f5f7fa; min-height: 100vh; padding: 20px 0; }
.community-layout { width: 1100px; margin: 0 auto; display: flex; gap: 20px; }

/* 左侧样式 */
.sidebar { width: 260px; }
.action-card { margin-bottom: 20px; border: none; }
.full-btn { width: 100%; justify-content: center; }
.full-btn + .full-btn {
  margin-left: 0 !important;
}
.mb-10 { margin-bottom: 10px; }
.mr-5 { margin-right: 5px; }

.menu-card { border: none; }
.menu-title { font-weight: bold; margin-bottom: 15px; color: #333; padding-left: 10px; }
.menu-item {
  padding: 12px 10px; cursor: pointer; color: #666;
  display: flex; align-items: center; gap: 10px;
  border-radius: 4px; transition: all 0.2s;
}
.menu-item:hover, .menu-item.active { background-color: #e0f2f1; color: #009688; font-weight: 600; }

/* 右侧列表样式 */
.main-list { flex: 1; }
.list-header {
  background: #fff; padding: 15px 20px; border-radius: 4px 4px 0 0; border-bottom: 1px solid #eee;
  margin-bottom: 2px; font-size: 14px; color: #666;
}
.list-header span { cursor: pointer; margin: 0 5px; }
.list-header span.active { color: #009688; font-weight: bold; }
.divider { color: #eee; cursor: default !important; }

.post-card { margin-bottom: 10px; border: none; cursor: pointer; }
.post-body { display: flex; align-items: flex-start; gap: 20px; }

/* 问答特有的统计块 */
.qa-stats {
  .count-box {
    border: 1px solid #e0e0e0; border-radius: 4px; width: 60px; height: 60px;
    display: flex; flex-direction: column; align-items: center; justify-content: center;
    color: #666;

    &.solved { border-color: #009688; color: #009688; background: #e0f2f1; }
    .num { font-size: 20px; font-weight: bold; line-height: 1.2; }
    .txt { font-size: 12px; }
  }
}

.content-area { flex: 1; }
.post-header { display: flex; align-items: center; gap: 10px; margin-bottom: 8px; }
.title { margin: 0; font-size: 16px; color: #333; font-weight: 600; line-height: 1.4; }
.title:hover { color: #009688; }
.desc { color: #888; font-size: 13px; margin-bottom: 12px; display: -webkit-box; -webkit-line-clamp: 1; -webkit-box-orient: vertical; overflow: hidden; }

.meta-row { display: flex; justify-content: space-between; align-items: center; font-size: 12px; color: #999; }
.left-meta { display: flex; align-items: center; gap: 10px; }
.tag-item { background: #f0f2f5; border: none; color: #666; }
.author { color: #333; font-weight: 500; }
.right-actions { display: flex; gap: 15px; }
.right-actions span { display: flex; align-items: center; gap: 4px; }
</style>