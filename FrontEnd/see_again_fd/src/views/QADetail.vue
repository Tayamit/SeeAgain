<template>
  <div class="qa-detail-container">
    <div class="qa-detail-layout">
      <!-- 问题详情 -->
      <div class="question-section">
        <el-card class="question-card">
          <div class="question-header">
            <el-tag type="success" size="small">问答</el-tag>
            <h1 class="question-title">{{ question.title }}</h1>
            <div class="question-meta">
              <el-avatar :size="32" :src="question.authorAvatar" />
              <div class="author-info">
                <span class="author">{{ question.author }}</span>
                <span class="time">{{ question.createTime }}</span>
              </div>
              <div class="question-actions">
                <el-button 
                  size="small" 
                  :type="question.isLiked ? 'primary' : 'default'"
                  @click="handleLikeQuestion"
                >
                  <el-icon><Star /></el-icon> {{ question.likes }}
                </el-button>
                <el-button 
                  size="small"
                  :type="question.isCollected ? 'warning' : 'default'"
                  @click="handleCollect"
                >
                  <el-icon><Collection /></el-icon> {{ question.isCollected ? '已收藏' : '收藏' }}
                </el-button>
              </div>
            </div>
          </div>
          
          <div class="question-content">
            <div v-html="question.content"></div>
          </div>
          
          <div class="question-tags">
            <el-tag v-for="tag in question.tags" :key="tag" size="small" class="tag-item">
              {{ tag }}
            </el-tag>
          </div>
        </el-card>
      </div>

      <!-- 回答列表 -->
      <div class="answers-section">
        <div class="answers-header">
          <h3>{{ answers.length }} 个回答</h3>
          <el-select v-model="sortOrder" size="small" @change="sortAnswers">
            <el-option label="默认排序" value="default" />
            <el-option label="最新回答" value="newest" />
            <el-option label="最多点赞" value="likes" />
          </el-select>
        </div>

        <!-- 回答项 -->
        <el-card v-for="answer in sortedAnswers" :key="answer.id" class="answer-card">
          <div class="answer-header">
            <el-avatar :size="32" :src="answer.authorAvatar" />
            <div class="author-info">
              <span class="author">{{ answer.author }}</span>
              <span class="time">{{ answer.createTime }}</span>
            </div>
            <div class="answer-actions">
              <el-button 
                size="small" 
                :type="answer.isLiked ? 'primary' : 'default'"
                @click="handleLikeAnswer(answer.id)"
              >
                <el-icon><Star /></el-icon> {{ answer.likes }}
              </el-button>
              <el-button 
                v-if="isQuestionAuthor && !question.isSolved" 
                size="small" 
                type="success"
                @click="handleAcceptAnswer(answer.id)"
              >
                <el-icon><Check /></el-icon> 采纳
              </el-button>
              <el-tag v-else-if="answer.isAccepted" type="success" size="small">
                <el-icon><Check /></el-icon> 已采纳
              </el-tag>
            </div>
          </div>
          
          <div class="answer-content">
            <div v-html="answer.content"></div>
          </div>
        </el-card>

        <!-- 写回答 -->
        <el-card class="write-answer-card">
          <h4>写回答</h4>
          <el-form :model="answerForm" :rules="answerRules" ref="answerFormRef">
            <el-form-item prop="content">
              <el-input 
                v-model="answerForm.content"
                type="textarea"
                :rows="6"
                placeholder="写下你的回答..."
              />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="submitting" @click="submitAnswer">
                发布回答
              </el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { Star, Collection, Check } from '@element-plus/icons-vue'
import { getQuestionDetail, getAnswerList, createAnswer, likeQuestion, likeAnswer, acceptAnswer, collectQuestion, uncollectQuestion, checkQuestionCollected, checkQuestionLiked } from '@/api/qa'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const { userInfo, isLoggedIn } = useUserStore()

const question = ref({
  id: null,
  title: '',
  content: '',
  author: '',
  authorAvatar: '',
  authorId: '',
  createTime: '',
  tags: [],
  likes: 0,
  isLiked: false,
  isCollected: false,
  isSolved: false
})

const answers = ref([])
const sortOrder = ref('default')
const submitting = ref(false)
const answerFormRef = ref()

const answerForm = reactive({
  content: ''
})

const answerRules = {
  content: [
    { required: true, message: '请输入回答内容', trigger: 'blur' },
    { min: 10, message: '回答内容至少10个字符', trigger: 'blur' }
  ]
}

// 判断是否是问题作者
const isQuestionAuthor = computed(() => {
  return userInfo.userId === question.value.authorId
})

// 排序后的回答
const sortedAnswers = computed(() => {
  const sorted = [...answers.value]
  switch (sortOrder.value) {
    case 'newest':
      return sorted.sort((a, b) => new Date(b.createTime) - new Date(a.createTime))
    case 'likes':
      return sorted.sort((a, b) => b.likes - a.likes)
    default:
      return sorted
  }
})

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

// 获取问题详情
const fetchQuestionDetail = async () => {
  const questionId = route.query.id || route.params.id
  if (!questionId) {
    ElMessage.error('问题ID不存在')
    router.push('/community')
    return
  }

  try {
    // 获取问题详情
    const questionData = await getQuestionDetail(questionId)
    question.value = {
      id: questionData.questionId,
      title: questionData.title,
      content: questionData.content,
      author: questionData.authorName || '匿名用户',
      authorAvatar: questionData.authorAvatar || '',
      authorId: questionData.authorId,
      createTime: questionData.createTimeStr || questionData.createTime,
      tags: parseTags(questionData.tags),
      likes: questionData.likes || 0,
      isLiked: questionData.isLiked || false,
      isSolved: questionData.isSolved === 1
    }

    // 检查是否已收藏
    if (userInfo.userId) {
      try {
        console.log('检查收藏状态:', { questionId: Number(questionId), userId: Number(userInfo.userId) })
        const collected = await checkQuestionCollected(Number(questionId), Number(userInfo.userId))
        console.log('收藏状态结果:', collected)
        question.value.isCollected = collected
      } catch (error) {
        console.error('检查收藏状态失败:', error)
        question.value.isCollected = false
      }
    } else {
      console.log('userId为空，无法检查收藏状态')
      question.value.isCollected = false
    }

    // 检查是否已点赞
    if (userInfo.userId) {
      try {
        console.log('检查点赞状态:', { questionId: Number(questionId), userId: Number(userInfo.userId) })
        const liked = await checkQuestionLiked(Number(questionId), Number(userInfo.userId))
        console.log('点赞状态结果:', liked)
        question.value.isLiked = liked
      } catch (error) {
        console.error('检查点赞状态失败:', error)
        question.value.isLiked = false
      }
    } else {
      console.log('userId为空，无法检查点赞状态')
      question.value.isLiked = false
    }

    // 获取回答列表
    const answerData = await getAnswerList(questionId)
    answers.value = (answerData || []).map(a => ({
      id: a.answerId,
      questionId: a.questionId,
      author: a.authorName || '匿名用户',
      authorAvatar: a.authorAvatar || '',
      authorId: a.authorId,
      content: a.content,
      createTime: a.createTimeStr || a.createTime,
      likes: a.likes || 0,
      isLiked: a.isLiked || false,
      isAccepted: a.isAccepted === 1
    }))
  } catch (error) {
    ElMessage.error('获取问题详情失败')
    console.error('获取问题详情失败:', error)
  }
}

// 提交回答
const submitAnswer = async () => {
  if (!isLoggedIn) {
    ElMessage.warning('请先登录')
    router.push('/login')
    return
  }

  try {
    await answerFormRef.value.validate()
    submitting.value = true
    
    await createAnswer({
      questionId: question.value.id,
      content: answerForm.content,
      authorId: userInfo.userId
    })
    
    ElMessage.success('回答发布成功')
    answerForm.content = ''
    await fetchQuestionDetail() // 重新获取数据
  } catch (error) {
    ElMessage.error(error.message || '发布回答失败')
  } finally {
    submitting.value = false
  }
}

// 点赞问题
const handleLikeQuestion = async () => {
  if (!userInfo.userId) {
    ElMessage.warning('请先登录')
    return
  }

  const questionId = Number(question.value.id)
  const userId = Number(userInfo.userId)
  console.log('点赞操作开始:', { isLiked: question.value.isLiked, userId, questionId })

  // 乐观更新
  const wasLiked = question.value.isLiked
  question.value.isLiked = !wasLiked
  question.value.likes += wasLiked ? -1 : 1  // 同步更新点赞数

  try {
    if (wasLiked) {
      console.log('调用取消点赞API:', { questionId, userId })
      await likeQuestion(questionId, userId)
      ElMessage.success('已取消点赞')
    } else {
      console.log('调用点赞API:', { questionId, userId })
      await likeQuestion(questionId, userId)
      ElMessage.success('点赞成功')
    }
  } catch (error) {
    // 如果请求失败，恢复之前的状态
    question.value.isLiked = wasLiked
    question.value.likes += wasLiked ? 1 : -1  // 恢复点赞数
    ElMessage.error('操作失败')
    console.error('点赞操作失败:', error)
  }
}

// 点赞回答
const handleLikeAnswer = async (answerId) => {
  if (!isLoggedIn) {
    ElMessage.warning('请先登录')
    return
  }

  try {
    await likeAnswer(answerId, userInfo.userId)
    const answer = answers.value.find(a => a.id === answerId)
    if (answer) {
      answer.isLiked = !answer.isLiked
      answer.likes += answer.isLiked ? 1 : -1
    }
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 采纳回答
const handleAcceptAnswer = async (answerId) => {
  try {
    await acceptAnswer(answerId, userInfo.userId)
    ElMessage.success('已采纳该回答')
    question.value.isSolved = true
    answers.value.forEach(answer => {
      answer.isAccepted = answer.id === answerId
    })
  } catch (error) {
    ElMessage.error('操作失败')
  }
}

// 收藏问题
const handleCollect = async () => {
  if (!userInfo.userId) {
    ElMessage.warning('请先登录')
    return
  }

  const questionId = Number(question.value.id)
  const userId = Number(userInfo.userId)
  console.log('收藏操作开始:', { isCollected: question.value.isCollected, userId, questionId })

  // 乐观更新：立即切换状态，提供即时反馈
  const wasCollected = question.value.isCollected
  question.value.isCollected = !wasCollected

  try {
    if (wasCollected) {
      console.log('调用取消收藏API:', { questionId, userId })
      await uncollectQuestion(questionId, userId)
      ElMessage.success('已取消收藏')
    } else {
      console.log('调用收藏API:', { questionId, userId })
      await collectQuestion(questionId, userId)
      ElMessage.success('收藏成功')
    }
  } catch (error) {
    // 如果请求失败，恢复之前的状态
    question.value.isCollected = wasCollected
    ElMessage.error('操作失败')
    console.error('收藏操作失败:', error)
  }
}

// 排序回答
const sortAnswers = () => {
  // 排序逻辑已在computed中处理
}

onMounted(() => {
  fetchQuestionDetail()
})
</script>

<style scoped lang="scss">
.qa-detail-container {
  max-width: 1000px;
  margin: 20px auto;
  background: #f5f7fa;
  min-height: 80vh;
  padding: 20px;
}

.qa-detail-layout {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.question-card {
  .question-header {
    margin-bottom: 20px;
    
    .question-title {
      margin: 10px 0;
      font-size: 24px;
      color: #333;
      line-height: 1.4;
    }
    
    .question-meta {
      display: flex;
      align-items: center;
      gap: 15px;
      
      .author-info {
        flex: 1;
        display: flex;
        flex-direction: column;
        
        .author { font-weight: 500; color: #333; }
        .time { font-size: 12px; color: #999; }
      }
      
      .question-actions {
        display: flex;
        gap: 10px;
      }
    }
  }
  
  .question-content {
    margin-bottom: 20px;
    line-height: 1.6;
    font-size: 16px;
    color: #333;
  }
  
  .question-tags {
    .tag-item {
      margin-right: 8px;
    }
  }
}

.answers-section {
  .answers-header {
    display: flex;
    justify-content: space-between;
    align-items: center;
    margin-bottom: 20px;
    
    h3 {
      margin: 0;
      color: #333;
    }
  }
}

.answer-card {
  margin-bottom: 15px;
  
  .answer-header {
    display: flex;
    align-items: center;
    gap: 15px;
    margin-bottom: 15px;
    
    .author-info {
      flex: 1;
      display: flex;
      flex-direction: column;
      
      .author { font-weight: 500; color: #333; }
      .time { font-size: 12px; color: #999; }
    }
    
    .answer-actions {
      display: flex;
      gap: 10px;
      align-items: center;
    }
  }
  
  .answer-content {
    line-height: 1.6;
    color: #333;
  }
}

.write-answer-card {
  h4 {
    margin-bottom: 20px;
    color: #333;
  }
}
</style>