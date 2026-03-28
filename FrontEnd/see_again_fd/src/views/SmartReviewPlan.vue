<template>
  <div class="smart-review-plan-page">
    <div class="container">
      <!-- 标题 -->
      <div class="title">智能复习计划</div>

      <!-- 学习概览 -->
      <div class="overview-section">
        <div class="overview-icon">📊</div>
        <div class="overview-title">学习情况分析</div>
        <div class="overview-stats">
          <div class="stat-card">
            <span class="stat-value">{{ stats.total }}</span>
            <span class="stat-label">错题总数</span>
          </div>
          <div class="stat-card">
            <span class="stat-value">{{ stats.needReview }}</span>
            <span class="stat-label">待复习</span>
          </div>
          <div class="stat-card">
            <span class="stat-value">{{ stats.learning }}</span>
            <span class="stat-label">学习中</span>
          </div>
          <div class="stat-card success">
            <span class="stat-value">{{ stats.mastered }}</span>
            <span class="stat-label">已掌握</span>
          </div>
        </div>
      </div>

      <!-- AI 分析和建议 -->
      <div class="ai-analysis" :class="{ loading: isLoading }">
        <div class="ai-header">
          <span class="ai-icon">🤖</span>
          <span class="ai-title">智能分析</span>
          <span v-if="analysisSource === 'deepseek'" class="ai-badge">AI</span>
          <span v-else-if="analysisSource === 'local'" class="ai-badge local">本地</span>
        </div>

        <!-- 艾宾浩斯遗忘曲线可视化 -->
        <div class="ebbinghaus-curve" v-if="stats.total > 0">
          <div class="curve-title">艾宾浩斯遗忘曲线</div>
          <div class="curve-bars">
            <div class="curve-bar">
              <div class="bar-label">遗忘点</div>
              <div class="bar-track">
                <div class="bar-fill level0" :style="{ width: (ebbinghausData.level0 / Math.max(stats.total, 1) * 100) + '%' }"></div>
              </div>
              <div class="bar-value">{{ ebbinghausData.level0 }}</div>
            </div>
            <div class="curve-bar">
              <div class="bar-label">学习阶段</div>
              <div class="bar-track">
                <div class="bar-fill level1-3" :style="{ width: (ebbinghausData.level1_3 / Math.max(stats.total, 1) * 100) + '%' }"></div>
              </div>
              <div class="bar-value">{{ ebbinghausData.level1_3 }}</div>
            </div>
            <div class="curve-bar">
              <div class="bar-label">已掌握</div>
              <div class="bar-track">
                <div class="bar-fill level4-6" :style="{ width: (ebbinghausData.level4_6 / Math.max(stats.total, 1) * 100) + '%' }"></div>
              </div>
              <div class="bar-value">{{ ebbinghausData.level4_6 }}</div>
            </div>
          </div>
          <div class="curve-legend">
            <span class="legend-item"><span class="dot level0"></span>遗忘点(立即复习)</span>
            <span class="legend-item"><span class="dot level1-3"></span>学习阶段(5分钟-12小时)</span>
            <span class="legend-item"><span class="dot level4-6"></span>已掌握(1-7天)</span>
          </div>
        </div>

        <div class="ai-content">
          <div v-if="isLoading" class="ai-loading">
            <span class="loading-spinner"></span>
            <span>AI 分析中...</span>
          </div>
          <div v-else class="ai-message">{{ aiAnalysisDisplay }}</div>
        </div>
      </div>

      <!-- AI 个性化建议 -->
      <div v-if="!isLoading && aiSuggestions" class="ai-suggestions">
        <div class="suggestion-header">
          <span class="suggestion-icon">💡</span>
          <span class="suggestion-title">AI 个性化建议</span>
        </div>
        <div class="suggestion-content">{{ aiSuggestions }}</div>
      </div>

      <!-- 今日任务 -->
      <div class="today-tasks">
        <div class="task-header">
          <span class="task-icon">📅</span>
          <span class="task-title">今日复习任务</span>
        </div>

        <div v-if="todayTasks.length > 0" class="task-list">
          <div
            v-for="(task, index) in todayTasks"
            :key="index"
            class="task-item"
            :class="{ completed: task.completed }"
          >
            <div class="task-number">{{ index + 1 }}</div>
            <div class="task-info">
              <div class="task-name">{{ task.name }}</div>
              <div class="task-detail">{{ task.detail }}</div>
            </div>
            <div class="task-action">
              <el-button
                v-if="!task.completed"
                :type="task.type"
                size="small"
                @click="executeTask(task)"
              >
                {{ task.buttonText }}
              </el-button>
              <span v-else class="task-done">已完成 ✓</span>
            </div>
          </div>
        </div>

        <div v-else class="task-empty">
          <span class="empty-icon">🎉</span>
          <span class="empty-text">太棒了！今日任务已全部完成</span>
        </div>
      </div>

      <!-- 学习建议 -->
      <div class="suggestions">
        <div class="suggestion-header">
          <span class="suggestion-icon">💡</span>
          <span class="suggestion-title">学习建议</span>
        </div>
        <div class="suggestion-list">
          <div
            v-for="(suggestion, index) in suggestions"
            :key="index"
            class="suggestion-item"
          >
            <span class="suggestion-icon-text">{{ suggestion.icon }}</span>
            <span class="suggestion-text">{{ suggestion.text }}</span>
          </div>
        </div>
      </div>

      <!-- 操作按钮 -->
      <div class="actions">
        <el-button type="primary" size="large" @click="startReview">
          <span class="btn-icon">📚</span>
          {{ nextAction.text }}
        </el-button>
        <el-button size="large" @click="goBack">
          返回学习中心
        </el-button>
      </div>

      <div class="exit-hint">按 8 返回学习中心</div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useWrongBook } from '../hooks/useWrongBook'
import { useSpeech } from '../hooks/useSpeech'
import { getAIAnalysis, getTodaySuggestions } from '../api/deepseek'

const router = useRouter()

// 错题本
const {
  getStats,
  getReviewableQuestions,
  getQuestionsByModule
} = useWrongBook()

// 语音播报
const speechStore = useSpeech()

// 统计数据
const stats = computed(() => getStats())
const questionsByModule = computed(() => getQuestionsByModule())
const reviewableQuestions = computed(() => getReviewableQuestions())

// AI 分析相关
const aiAnalysis = ref('')
const aiSuggestions = ref('')
const isLoading = ref(true)
const analysisSource = ref('local') // 'deepseek' 或 'local'

// 是否活跃
const isActive = ref(true)

// 艾宾浩斯遗忘曲线分析数据
const ebbinghausData = computed(() => {
  const data = {
    level0: 0,   // 遗忘点（需要立即复习）
    level1_3: 0, // 学习阶段
    level4_6: 0, // 已掌握
    urgentCount: 0, // 紧急需要复习的数量
    modules: {}
  }

  const allQuestions = Object.values(questionsByModule.value).flat()
  const now = Date.now()

  allQuestions.forEach(q => {
    if (q.level === 0) {
      data.level0++
    } else if (q.level >= 1 && q.level <= 3) {
      data.level1_3++
    } else if (q.level >= 4) {
      data.level4_6++
    }

    // 检查是否紧急
    if (q.nextReviewTime <= now) {
      data.urgentCount++
    }
  })

  // 按模块统计
  const moduleNames = {
    alphabet: '英文字母',
    number: '数字盲文',
    chinese: '汉语盲文',
    tone: '声调盲文'
  }

  Object.entries(questionsByModule.value).forEach(([module, questions]) => {
    if (questions.length > 0) {
      data.modules[moduleNames[module]] = {
        total: questions.length,
        learning: questions.filter(q => q.level < 4).length,
        mastered: questions.filter(q => q.level >= 4).length,
        urgent: questions.filter(q => q.nextReviewTime <= now).length
      }
    }
  })

  return data
})

// 获取艾宾浩斯阶段描述
const getEbbinghausLevelName = (level) => {
  const names = {
    0: '遗忘点',
    1: '5分钟',
    2: '30分钟',
    3: '12小时',
    4: '1天',
    5: '3天',
    6: '7天'
  }
  return names[level] || '未知'
}

// 获取艾宾浩斯间隔描述
const getEbbinghausInterval = (level) => {
  const intervals = {
    0: '立即复习',
    1: '5分钟后',
    2: '30分钟后',
    3: '12小时后',
    4: '1天后',
    5: '3天后',
    6: '7天后'
  }
  return intervals[level] || '未知'
}

// 初始化 AI 分析
async function initAIAnalysis() {
  isLoading.value = true

  try {
    // 调用 DeepSeek API 获取分析
    const result = await getAIAnalysis(stats.value, questionsByModule.value)

    if (result.success && result.analysis) {
      aiAnalysis.value = result.analysis
      analysisSource.value = result.source
    } else {
      // 使用本地分析
      aiAnalysis.value = getLocalAnalysis()
      analysisSource.value = 'local'
    }

    // 获取今日建议
    const suggestionResult = await getTodaySuggestions(stats.value, questionsByModule.value)
    if (suggestionResult.success && suggestionResult.suggestions) {
      aiSuggestions.value = suggestionResult.suggestions
    }
  } catch (error) {
    console.error('AI 分析失败:', error)
    aiAnalysis.value = getLocalAnalysis()
    analysisSource.value = 'local'
  } finally {
    isLoading.value = false
  }
}

// 本地分析（降级方案）
function getLocalAnalysis() {
  const { total, needReview, mastered, learning } = stats.value
  const ebData = ebbinghausData.value

  if (total === 0) {
    return '您还没有错题记录！这说明您的学习掌握得非常扎实。建议您进行综合测试来检验学习成果，继续保持这个良好的学习状态。'
  }

  let analysis = ''

  if (needReview > 0) {
    analysis += `根据艾宾浩斯遗忘曲线，您有 ${needReview} 道错题需要复习。`
    if (ebData.level0 > 0) {
      analysis += `其中 ${ebData.level0} 道处于遗忘点，需要立即复习。`
    }
    analysis += '及时复习是巩固记忆的关键，建议您先完成这些复习任务。'
  } else {
    analysis += '太棒了！您没有需要立即复习的错题，说明您之前的复习做得很到位。'
  }

  if (learning > 0) {
    analysis += `还有 ${learning} 道错题正在学习中，连续答对2次就能升级到下一个阶段。`
  }

  if (mastered > 0) {
    analysis += `您已经掌握了 ${mastered} 道错题，学习效果很好！`
  }

  return analysis
}

// AI 分析文本（用于显示）
const aiAnalysisDisplay = computed(() => {
  if (isLoading.value) return ''
  return aiAnalysis.value
})

// 今日任务
const todayTasks = computed(() => {
  const tasks = []
  const { needReview, total, learning } = stats.value
  const byModule = questionsByModule.value

  // 任务1：错题复习（如果有待复习的题目）
  if (needReview > 0) {
    tasks.push({
      name: '错题复习',
      detail: `${needReview} 道错题等待复习`,
      type: 'primary',
      buttonText: '开始复习',
      action: 'wrong',
      completed: false
    })

    // 按模块分析待复习的题目
    const moduleNames = {
      alphabet: '英文字母',
      number: '数字盲文',
      chinese: '汉语盲文',
      tone: '声调盲文'
    }

    Object.entries(byModule).forEach(([module, questions]) => {
      const reviewable = questions.filter(q => Date.now() >= q.nextReviewTime)
      if (reviewable.length > 0) {
        tasks.push({
          name: `复习${moduleNames[module]}`,
          detail: `${reviewable.length} 道题目待复习`,
          type: 'info',
          buttonText: '开始',
          action: 'module',
          module: module,
          completed: false
        })
      }
    })
  }

  // 任务2：综合测试
  if (needReview === 0 && total > 0) {
    tasks.push({
      name: '综合测试',
      detail: '检验学习成果，巩固知识点',
      type: 'success',
      buttonText: '开始测试',
      action: 'comprehensive',
      completed: false
    })
  }

  // 任务3：继续学习
  if (learning > 0) {
    tasks.push({
      name: '巩固练习',
      detail: '继续复习正在学习中的题目',
      type: 'warning',
      buttonText: '继续',
      action: 'wrong',
      completed: false
    })
  }

  return tasks
})

// 学习建议
const suggestions = computed(() => {
  const { total, needReview, mastered, learning } = stats.value
  const suggestions = []

  if (total === 0) {
    suggestions.push({
      icon: '🌟',
      text: '建议每天进行一次综合测试，保持学习状态'
    })
    suggestions.push({
      icon: '📝',
      text: '学习新模块时注意记录盲文点位的规律'
    })
  } else if (needReview > 0) {
    suggestions.push({
      icon: '⏰',
      text: '根据艾宾浩斯遗忘曲线，及时复习能有效巩固记忆'
    })
    suggestions.push({
      icon: '🎯',
      text: '建议先完成错题复习，再学习新内容'
    })
  } else {
    suggestions.push({
      icon: '🏆',
      text: '继续保持！定期复习能让您记得更牢固'
    })
    suggestions.push({
      icon: '📈',
      text: '掌握后可尝试增加复习间隔，减少复习频率'
    })
  }

  // 添加模块分布建议
  const byModule = questionsByModule.value
  Object.entries(byModule).forEach(([module, questions]) => {
    if (questions.length > 0) {
      const moduleNames = {
        alphabet: '英文字母',
        number: '数字盲文',
        chinese: '汉语盲文',
        tone: '声调盲文'
      }
      suggestions.push({
        icon: '📚',
        text: `${moduleNames[module]}模块有 ${questions.length} 道错题待复习`
      })
    }
  })

  return suggestions
})

// 下一个推荐操作
const nextAction = computed(() => {
  const { needReview, total } = stats.value

  if (needReview > 0) {
    return {
      text: '开始错题复习',
      action: 'wrong'
    }
  }

  if (total > 0) {
    return {
      text: '进行综合测试',
      action: 'comprehensive'
    }
  }

  return {
    text: '进行综合测试',
    action: 'comprehensive'
  }
})

// 执行任务
function executeTask(task) {
  task.completed = true
  stopSpeaking()

  if (task.action === 'wrong') {
    router.push('/learn/comprehensive-review')
  } else if (task.action === 'comprehensive') {
    router.push('/learn/comprehensive-review')
  } else if (task.action === 'module') {
    router.push('/learn/comprehensive-review')
  }
}

// 开始复习
function startReview() {
  stopSpeaking()
  router.push('/learn/comprehensive-review')
}

// 返回
function goBack() {
  isActive.value = false
  stopSpeaking()
  router.push('/learn')
}

// 停止语音
function stopSpeaking() {
  speechStore.stopSpeaking()
}

// 播报页面内容
async function playPageContent() {
  await speechStore.speak(aiAnalysisDisplay.value)

  if (aiSuggestions.value) {
    await speechStore.speak('AI 个性化建议：' + aiSuggestions.value)
  }

  if (todayTasks.value.length > 0) {
    await speechStore.speak('今日复习任务如下：')
    for (let i = 0; i < todayTasks.value.length; i++) {
      const task = todayTasks.value[i]
      await speechStore.speak(`第${i + 1}项：${task.name}，${task.detail}`)
    }
  } else {
    await speechStore.speak('太棒了！今日任务已全部完成。')
  }

  await speechStore.speak(`按 1 ${nextAction.value.text}。按 8 返回学习中心。`)
}

// 键盘处理
function handleKeyDown(e) {
  if (e.key === '1') {
    e.preventDefault()
    startReview()
    return
  }

  if (e.key === '8') {
    e.preventDefault()
    goBack()
    return
  }
}

function handleKeyUp(e) {
  // no-op
}

// 生命周期
onMounted(async () => {
  window.addEventListener('keydown', handleKeyDown)
  window.addEventListener('keyup', handleKeyUp)

  // 初始化 AI 分析
  await initAIAnalysis()

  await speechStore.waitForSpeechReady()
  await new Promise(r => setTimeout(r, 500))
  await playPageContent()
})

onBeforeUnmount(() => {
  isActive.value = false
  window.removeEventListener('keydown', handleKeyDown)
  window.removeEventListener('keyup', handleKeyUp)
  stopSpeaking()
})
</script>

<style scoped lang="scss">
.smart-review-plan-page {
  min-height: calc(100vh - 60px);
  background: #0f3d35;
  display: flex;
  align-items: flex-start;
  justify-content: center;
  padding: 24px 12px;
}

.container {
  background: #ffffff;
  color: #333;
  width: 960px;
  max-width: 100%;
  border-radius: 16px;
  padding: 32px 40px 40px;
  box-shadow: 0 20px 40px rgba(0, 0, 0, 0.35);
}

.title {
  font-size: 28px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 24px;
  color: #0f3d35;
}

// 学习概览
.overview-section {
  text-align: center;
  margin-bottom: 24px;

  .overview-icon {
    font-size: 48px;
    margin-bottom: 8px;
  }

  .overview-title {
    font-size: 16px;
    color: #666;
    margin-bottom: 16px;
  }

  .overview-stats {
    display: flex;
    justify-content: center;
    gap: 16px;
    flex-wrap: wrap;
  }

  .stat-card {
    background: #f5f7fa;
    border-radius: 12px;
    padding: 16px 24px;
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;
    min-width: 100px;

    &.success {
      background: #e8f5e9;
    }

    .stat-value {
      font-size: 32px;
      font-weight: 700;
      color: #0f3d35;
    }

    .stat-label {
      font-size: 12px;
      color: #888;
    }
  }
}

// AI 分析
.ai-analysis {
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  padding: 20px 24px;
  margin-bottom: 24px;
  color: #fff;

  .ai-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;

    .ai-icon {
      font-size: 24px;
    }

    .ai-title {
      font-size: 16px;
      font-weight: 600;
    }
  }

  .ai-content {
    .ai-message {
      font-size: 15px;
      line-height: 1.6;
    }

    .ai-loading {
      display: flex;
      align-items: center;
      gap: 8px;
      font-size: 14px;
      opacity: 0.9;

      .loading-spinner {
        width: 16px;
        height: 16px;
        border: 2px solid rgba(255, 255, 255, 0.3);
        border-top-color: #fff;
        border-radius: 50%;
        animation: spin 0.8s linear infinite;
      }
    }
  }

  .ai-badge {
    padding: 2px 8px;
    border-radius: 999px;
    font-size: 11px;
    font-weight: 600;
    background: rgba(255, 255, 255, 0.2);
    color: #fff;

    &.local {
      background: rgba(255, 255, 255, 0.3);
    }
  }

  &.loading {
    opacity: 0.9;
  }
}

// 艾宾浩斯遗忘曲线可视化
.ebbinghaus-curve {
  background: rgba(255, 255, 255, 0.15);
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 16px;

  .curve-title {
    font-size: 13px;
    font-weight: 600;
    margin-bottom: 12px;
    opacity: 0.9;
  }

  .curve-bars {
    display: flex;
    flex-direction: column;
    gap: 10px;
  }

  .curve-bar {
    display: flex;
    align-items: center;
    gap: 12px;

    .bar-label {
      width: 60px;
      font-size: 12px;
      opacity: 0.9;
    }

    .bar-track {
      flex: 1;
      height: 8px;
      background: rgba(255, 255, 255, 0.2);
      border-radius: 4px;
      overflow: hidden;
    }

    .bar-fill {
      height: 100%;
      border-radius: 4px;
      transition: width 0.5s ease;

      &.level0 {
        background: #ff6b6b;
      }

      &.level1-3 {
        background: #feca57;
      }

      &.level4-6 {
        background: #48dbfb;
      }
    }

    .bar-value {
      width: 24px;
      font-size: 13px;
      font-weight: 600;
      text-align: right;
    }
  }

  .curve-legend {
    display: flex;
    gap: 16px;
    margin-top: 12px;
    font-size: 11px;
    opacity: 0.8;

    .legend-item {
      display: flex;
      align-items: center;
      gap: 4px;

      .dot {
        width: 8px;
        height: 8px;
        border-radius: 50%;

        &.level0 { background: #ff6b6b; }
        &.level1-3 { background: #feca57; }
        &.level4-6 { background: #48dbfb; }
      }
    }
  }
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

// AI 个性化建议
.ai-suggestions {
  background: #fff3e0;
  border-radius: 12px;
  padding: 16px 20px;
  margin-bottom: 24px;

  .suggestion-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 12px;

    .suggestion-icon {
      font-size: 20px;
    }

    .suggestion-title {
      font-size: 16px;
      font-weight: 600;
      color: #333;
    }
  }

  .suggestion-content {
    font-size: 14px;
    color: #555;
    line-height: 1.7;
  }
}

// 今日任务
.today-tasks {
  margin-bottom: 24px;

  .task-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 16px;

    .task-icon {
      font-size: 24px;
    }

    .task-title {
      font-size: 18px;
      font-weight: 600;
      color: #333;
    }
  }

  .task-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .task-item {
    display: flex;
    align-items: center;
    gap: 16px;
    padding: 16px;
    background: #f8f9fa;
    border-radius: 12px;
    transition: all 0.3s;

    &:hover {
      background: #f0f4f8;
    }

    &.completed {
      opacity: 0.6;
      background: #e8f5e9;
    }

    .task-number {
      width: 32px;
      height: 32px;
      background: #0f3d35;
      color: #fff;
      border-radius: 50%;
      display: flex;
      align-items: center;
      justify-content: center;
      font-weight: 700;
      font-size: 14px;
      flex-shrink: 0;
    }

    .task-info {
      flex: 1;

      .task-name {
        font-size: 16px;
        font-weight: 600;
        color: #333;
      }

      .task-detail {
        font-size: 13px;
        color: #888;
        margin-top: 2px;
      }
    }

    .task-action {
      flex-shrink: 0;
    }

    .task-done {
      color: #2e7d32;
      font-weight: 600;
    }
  }

  .task-empty {
    text-align: center;
    padding: 40px 20px;
    background: #e8f5e9;
    border-radius: 12px;

    .empty-icon {
      font-size: 48px;
      display: block;
      margin-bottom: 8px;
    }

    .empty-text {
      font-size: 16px;
      color: #2e7d32;
      font-weight: 600;
    }
  }
}

// 学习建议
.suggestions {
  margin-bottom: 24px;

  .suggestion-header {
    display: flex;
    align-items: center;
    gap: 8px;
    margin-bottom: 16px;

    .suggestion-icon {
      font-size: 24px;
    }

    .suggestion-title {
      font-size: 18px;
      font-weight: 600;
      color: #333;
    }
  }

  .suggestion-list {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .suggestion-item {
    display: flex;
    align-items: flex-start;
    gap: 12px;
    padding: 12px 16px;
    background: #f8f9fa;
    border-radius: 8px;
    font-size: 14px;
    color: #555;

    .suggestion-icon-text {
      flex-shrink: 0;
    }

    .suggestion-text {
      flex: 1;
      line-height: 1.5;
    }
  }
}

// 操作按钮
.actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 24px;

  .btn-icon {
    margin-right: 4px;
  }
}

.exit-hint {
  text-align: center;
  font-size: 14px;
  color: #999;
}

@media (max-width: 700px) {
  .container {
    padding: 24px 20px;
  }

  .overview-stats {
    gap: 12px;
  }

  .stat-card {
    padding: 12px 16px;
    min-width: 80px;

    .stat-value {
      font-size: 24px;
    }
  }

  .task-item {
    flex-wrap: wrap;

    .task-action {
      width: 100%;
      margin-top: 8px;

      .el-button {
        width: 100%;
      }
    }
  }

  .actions {
    flex-direction: column;

    .el-button {
      width: 100%;
    }
  }
}
</style>
