<template>
  <div class="comprehensive-review-page">
    <div class="container">
      <!-- 标题 -->
      <div class="title">综合复习</div>

      <!-- 模式选择页面 -->
      <div v-if="!selectedMode && !isReviewing" class="mode-selection">
        <!-- 错题复习 -->
        <div class="mode-card" :class="{ disabled: reviewStats.needReview === 0 }" @click="startReviewMode('wrong')">
          <div class="mode-icon">📚</div>
          <div class="mode-info">
            <h4>错题复习</h4>
            <p v-if="reviewStats.needReview > 0">{{ reviewStats.needReview }} 道题目待复习</p>
            <p v-else>暂无待复习题目</p>
          </div>
          <el-button v-if="reviewStats.needReview > 0" type="primary">开始复习</el-button>
          <span v-else class="mode-badge done">已完成</span>
        </div>

        <!-- 综合测试 -->
        <div class="mode-card" @click="startReviewMode('comprehensive')">
          <div class="mode-icon">🎯</div>
          <div class="mode-info">
            <h4>综合测试</h4>
            <p>所有模块随机出题，检验学习成果</p>
            <span class="mode-hint">约 {{ questionBankStats.total }} 道题随机抽取</span>
          </div>
          <el-button type="success">开始测试</el-button>
        </div>

        <!-- 指定模块 -->
        <div class="mode-card" @click="showModuleSelector = true">
          <div class="mode-icon">📋</div>
          <div class="mode-info">
            <h4>指定模块</h4>
            <p>针对某个模块进行专项练习</p>
          </div>
          <el-button type="warning">选择模块</el-button>
        </div>

        <!-- 智能复习计划 -->
        <div class="mode-card ai-plan" @click="goToSmartReviewPlan">
          <div class="mode-icon">🤖</div>
          <div class="mode-info">
            <h4>智能复习计划</h4>
            <p>AI智能分析，安排每日复习任务</p>
          </div>
          <el-button type="info">查看计划</el-button>
        </div>

        <!-- 模块选择对话框 -->
        <el-dialog v-model="showModuleSelector" title="选择模块" width="400px" center>
          <div class="module-selector">
            <div class="selector-item" @click="startReviewMode('module', 'alphabet')">
              <div class="selector-icon">🔤</div>
              <div class="selector-info">
                <span class="selector-title">英文字母</span>
                <span class="selector-count">{{ questionBankStats.alphabet }} 道题</span>
              </div>
            </div>
            <div class="selector-item" @click="startReviewMode('module', 'number')">
              <div class="selector-icon">🔢</div>
              <div class="selector-info">
                <span class="selector-title">数字盲文</span>
                <span class="selector-count">{{ questionBankStats.number }} 道题</span>
              </div>
            </div>
            <div class="selector-item" @click="startReviewMode('module', 'chinese')">
              <div class="selector-icon">🇨🇳</div>
              <div class="selector-info">
                <span class="selector-title">汉语盲文</span>
                <span class="selector-count">{{ questionBankStats.chinese }} 道题</span>
              </div>
            </div>
            <div class="selector-item" @click="startReviewMode('module', 'tone')">
              <div class="selector-icon">🎵</div>
              <div class="selector-info">
                <span class="selector-title">声调盲文</span>
                <span class="selector-count">{{ questionBankStats.tone }} 道题</span>
              </div>
            </div>
          </div>
        </el-dialog>

        <!-- 错题本统计 -->
        <div class="wrong-book-stats">
          <h5>错题本统计</h5>
          <div class="stats-row">
            <div class="stat-item">
              <span class="stat-num">{{ reviewStats.total }}</span>
              <span class="stat-label">错题总数</span>
            </div>
            <div class="stat-item">
              <span class="stat-num">{{ reviewStats.needReview }}</span>
              <span class="stat-label">待复习</span>
            </div>
            <div class="stat-item">
              <span class="stat-num">{{ reviewStats.learning }}</span>
              <span class="stat-label">学习中</span>
            </div>
            <div class="stat-item">
              <span class="stat-num">{{ reviewStats.mastered }}</span>
              <span class="stat-label">已掌握</span>
            </div>
          </div>
        </div>

        <!-- 语音引导提示 -->
        <div class="voice-guide-hint">
          <div class="guide-title">请选择操作：</div>
          <div class="guide-options">
            <div class="guide-item" :class="{ highlight: reviewStats.needReview > 0 }">
              <span class="guide-key">1</span>
              <span class="guide-text">错题复习</span>
              <span class="guide-count" v-if="reviewStats.needReview > 0">{{ reviewStats.needReview }}道待复习</span>
            </div>
            <div class="guide-item">
              <span class="guide-key">2</span>
              <span class="guide-text">综合测试</span>
            </div>
            <div class="guide-item">
              <span class="guide-key">4</span>
              <span class="guide-text">智能复习计划</span>
            </div>
          </div>
        </div>

        <div class="exit-hint">按 8 返回学习中心</div>
      </div>

      <!-- 复习/测试进行中 -->
      <div v-if="isReviewing" class="review-container">
        <!-- 顶部进度条 -->
        <div class="review-header">
          <div class="mode-badge" :class="selectedMode">{{ modeLabel }}</div>
          <div class="progress-bar">
            <div class="progress-fill" :style="{ width: progressPercent + '%' }"></div>
          </div>
          <div class="progress-text">{{ currentIndex + 1 }} / {{ reviewQuestions.length }}</div>
        </div>

        <!-- 统计信息 -->
        <div class="review-stats">
          <div class="stat-badge correct">
            <span>✓</span> {{ correctCount }}
          </div>
          <div class="stat-badge wrong">
            <span>✗</span> {{ wrongCount }}
          </div>
        </div>

        <!-- 当前题目 -->
        <div class="current-question">
          <div class="question-module" :class="currentQuestion.type">
            {{ currentQuestion.moduleName }}
          </div>
          <div class="question-hint">{{ currentQuestion.hint }}</div>
          <div v-if="selectedMode === 'wrong'" class="question-level">
            阶段 {{ currentQuestion.level }} · 
            {{ currentQuestion.correctCount >= 1 ? '再答对1次升级' : '需连续答对2次升级' }}
          </div>
        </div>

        <!-- 盲文点阵显示 -->
        <div class="braille-display">
          <div class="braille-grid">
            <div
              v-for="dot in [1, 4, 2, 5, 3, 6]"
              :key="dot"
              class="braille-dot"
              :class="{ active: currentInput.includes(dot) }"
            >
              <span class="dot-index">{{ dot }}</span>
            </div>
          </div>
        </div>

        <!-- 用户输入显示 -->
        <div class="input-display">
          <div class="input-label">你的输入：</div>
          <div class="input-dots">
            <span v-if="currentInput.length === 0" class="input-empty">尚未输入</span>
            <span v-else v-for="dot in currentInput" :key="dot" class="input-dot">{{ dot }}</span>
          </div>
        </div>

        <!-- 提示信息 -->
        <div class="status-display">
          <div class="status-text">{{ statusText }}</div>
          <div class="status-hint">按 1-6 输入点位，7 清空，8 确认</div>
        </div>
      </div>

      <!-- 结果页面 -->
      <div v-if="showResult" class="result-section">
        <div class="result-icon" :class="{ allCorrect: allCorrect }">
          {{ allCorrect ? '🎉' : '📚' }}
        </div>
        <div class="result-title">
          {{ allCorrect ? '太棒了！全部正确！' : '复习完成' }}
        </div>
        <div class="result-stats">
          <div class="result-stat correct">
            <span class="stat-num">{{ correctCount }}</span>
            <span class="stat-desc">正确</span>
          </div>
          <div class="result-stat wrong">
            <span class="stat-num">{{ wrongCount }}</span>
            <span class="stat-desc">错误</span>
          </div>
          <div v-if="selectedMode === 'wrong'" class="result-stat mastered">
            <span class="stat-num">{{ masteredCount }}</span>
            <span class="stat-desc">新掌握</span>
          </div>
        </div>
        <div class="result-message">{{ resultMessage }}</div>
        <div class="result-actions">
          <el-button type="primary" @click="restartReview">再来一轮</el-button>
          <el-button @click="goBack">返回</el-button>
        </div>
        <div class="result-hint">按 7 再来一轮 · 按 8 返回</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onBeforeUnmount } from 'vue'
import { useRouter } from 'vue-router'
import { useWrongBook } from '../hooks/useWrongBook'
import { useSpeech } from '../hooks/useSpeech'
import { useEbbinghaus } from '../hooks/useEbbinghaus'

const router = useRouter()

// 错题本
const {
  getReviewableQuestions,
  getStats,
  updateReviewResult,
  addWrongQuestion,
  generateComprehensiveTest,
  generateModuleTest,
  getQuestionBankStats
} = useWrongBook()

// 语音播报
const speechStore = useSpeech()

// 艾宾浩斯算法
const { handleAnswer } = useEbbinghaus()

// 模式选择
const selectedMode = ref(null) // 'wrong' | 'comprehensive' | 'module'
const selectedModuleType = ref(null) // 指定模块类型
const showModuleSelector = ref(false)

// 语音引导状态
const showVoiceGuide = ref(true) // 是否显示语音引导提示
const isWaitingForChoice = ref(false) // 是否等待用户选择

// 复习状态
const isReviewing = ref(false)
const showResult = ref(false)
const reviewQuestions = ref([])
const currentIndex = ref(0)
const currentInput = ref([])
const correctCount = ref(0)
const wrongCount = ref(0)
const masteredCount = ref(0)
const statusText = ref('')
const canInput = ref(false)
const isActive = ref(true)

// 用于跟踪是否是新掌握的题目
const newlyMastered = new Set()

// 长按退出检测
let key7PressTime = null
let key8PressTime = null
const LONG_PRESS_EXIT_TIME = 1500

// 计时器
let inactivityTimerId = null
const INACTIVITY_TIMEOUT = 30000

// 统计数据
const reviewStats = computed(() => getStats())
const questionBankStats = computed(() => getQuestionBankStats())

// 模式标签
const modeLabel = computed(() => {
  if (selectedMode.value === 'wrong') return '错题复习'
  if (selectedMode.value === 'comprehensive') return '综合测试'
  if (selectedMode.value === 'module') {
    const labels = {
      alphabet: '英文字母',
      number: '数字盲文',
      chinese: '汉语盲文',
      tone: '声调盲文'
    }
    return labels[selectedModuleType.value] || '模块测试'
  }
  return ''
})

// 当前题目
const currentQuestion = computed(() => {
  if (reviewQuestions.value.length === 0) return null
  return reviewQuestions.value[currentIndex.value] || null
})

// 进度百分比
const progressPercent = computed(() => {
  if (reviewQuestions.value.length === 0) return 0
  return Math.round((currentIndex.value / reviewQuestions.value.length) * 100)
})

// 是否全部正确
const allCorrect = computed(() => wrongCount.value === 0 && reviewQuestions.value.length > 0)

// 结果消息
const resultMessage = computed(() => {
  const rate = reviewQuestions.value.length > 0
    ? Math.round((correctCount.value / reviewQuestions.value.length) * 100)
    : 0

  if (allCorrect.value) return '太棒了！本次全部正确，继续保持！'
  if (rate >= 80) return '表现优秀！大部分题目都答对了'
  if (rate >= 60) return '做得不错，继续加油！'
  return '需要多加练习，不要气馁'
})

// 初始化
async function init() {
  await speechStore.waitForSpeechReady()
  showVoiceGuide.value = true
  // 播报语音引导
  await playVoiceGuide()
}

// 播报语音引导
async function playVoiceGuide() {
  const stats = reviewStats.value
  const { needReview, total, mastered, learning } = stats

  isWaitingForChoice.value = true

  if (needReview > 0) {
    // 有错题待复习
    await speechStore.speak(
      `欢迎来到综合复习。您有 ${needReview} 道错题待复习。` +
      `按 1 进入错题复习。` +
      `按 2 进行综合测试。` +
      `按 4 查看智能复习计划。`
    )
  } else if (total > 0) {
    // 有错题但无需立即复习
    await speechStore.speak(
      `欢迎来到综合复习。您目前没有需要立即复习的错题。` +
      `您的错题本中共有 ${total} 道错题，其中 ${mastered} 道已掌握，${learning} 道学习中。` +
      `按 2 进行综合测试，巩固学习成果。` +
      `按 4 查看智能复习计划。`
    )
  } else {
    // 没有错题
    await speechStore.speak(
      `太棒了！您的错题本为空，说明您之前的学习掌握得非常好。` +
      `按 2 进行综合测试，检验学习成果。` +
      `按 4 查看智能复习计划。`
    )
  }
}

// 处理语音引导选择
async function handleVoiceGuideChoice(choice) {
  isWaitingForChoice.value = false
  stopSpeaking()

  if (choice === '1') {
    // 错题复习
    startReviewMode('wrong')
  } else if (choice === '2') {
    // 综合测试
    startReviewMode('comprehensive')
  } else if (choice === '4') {
    // 智能复习计划
    goToSmartReviewPlan()
  }
}

// 跳转到智能复习计划页面
function goToSmartReviewPlan() {
  router.push('/learn/smart-review-plan')
}

// 开始指定模式
async function startReviewMode(mode, moduleType = null) {
  showModuleSelector.value = false
  selectedMode.value = mode
  selectedModuleType.value = moduleType
  isReviewing.value = true
  showResult.value = false

  // 重置计数
  currentIndex.value = 0
  correctCount.value = 0
  wrongCount.value = 0
  masteredCount.value = 0
  newlyMastered.clear()

  // 根据模式获取题目
  if (mode === 'wrong') {
    const questions = getReviewableQuestions()
    if (questions.length === 0) {
      await speechStore.speak('当前没有需要复习的错题')
      isReviewing.value = false
      return
    }
    reviewQuestions.value = questions
    await speechStore.speakReviewIntro(questions.length)
  } else if (mode === 'comprehensive') {
    reviewQuestions.value = generateComprehensiveTest(20)
    await speechStore.speak('欢迎来到综合测试，共20道题目，涵盖所有学习模块。按1到6输入点位，按8提交答案。准备好了吗，开始吧')
  } else if (mode === 'module') {
    reviewQuestions.value = generateModuleTest(moduleType, 15)
    const moduleNames = {
      alphabet: '英文字母',
      number: '数字盲文',
      chinese: '汉语盲文',
      tone: '声调盲文'
    }
    await speechStore.speak(`欢迎来到${moduleNames[moduleType]}专项测试，共${reviewQuestions.value.length}道题目。按1到6输入点位，按8提交答案。准备好了吗，开始吧`)
  }

  // 等待3秒后开始
  await new Promise(r => setTimeout(r, 3000))
  if (!isActive.value) return

  // 开始第一题
  await playCurrentQuestion()
}

// 重新开始
async function restartReview() {
  showResult.value = false
  await startReviewMode(selectedMode.value, selectedModuleType.value)
}

// 返回
function goBack() {
  isActive.value = false
  clearInactivityTimer()
  stopSpeaking()
  router.push('/learn')
}

// 播报当前题目
async function playCurrentQuestion() {
  if (!currentQuestion.value) return

  canInput.value = false
  currentInput.value = []
  clearInactivityTimer()

  const q = currentQuestion.value

  // 播报进度
  await speechStore.speakProgress(currentIndex.value + 1, reviewQuestions.value.length)

  // 播报考题
  await speechStore.speakQuestion(q.moduleName, q.hint)

  // 播报输入提示
  await speechStore.speakStartHint()

  canInput.value = true
  statusText.value = `请输入 ${q.moduleName} ${q.hint} 的点位`

  startInactivityTimer()
}

// 检查答案
function checkAnswer() {
  if (!currentQuestion.value) return false

  const correctPattern = currentQuestion.value.braillePattern
  const userInputSet = new Set(currentInput.value)
  const correctSet = new Set(correctPattern)

  if (userInputSet.size !== correctSet.size) return false

  for (const dot of correctSet) {
    if (!userInputSet.has(dot)) return false
  }

  return true
}

// 提交答案
async function submitAnswer() {
  if (!canInput.value || currentInput.value.length === 0) {
    statusText.value = '请先输入点位'
    return
  }

  canInput.value = false
  clearInactivityTimer()
  stopSpeaking()

  const isCorrect = checkAnswer()
  const q = currentQuestion.value

  if (isCorrect) {
    correctCount.value++

    // 错题复习模式：更新错题本
    if (selectedMode.value === 'wrong') {
      const result = handleAnswer(true, q.level)
      updateReviewResult(q.id, true)

      // 检查是否新掌握
      if (result.leveledUp && result.newLevel >= 4) {
        if (!newlyMastered.has(q.id)) {
          masteredCount.value++
          newlyMastered.add(q.id)
        }
        await speechStore.speakLevelUp(result.newLevel)
      } else if (result.leveledUp) {
        await speechStore.speakLevelUp(result.newLevel)
      } else if (result.needOneMoreCorrect) {
        await speechStore.speak('还需要再答对一次才能升级')
      }
    }

    await speechStore.speakCorrect()

    if (!isActive.value) return
    await new Promise(r => setTimeout(r, 800))
    goToNextQuestion()
  } else {
    wrongCount.value++

    // 非错题复习模式：答错加入错题本
    if (selectedMode.value !== 'wrong') {
      addWrongQuestion({
        type: q.type,
        question: q.question,
        braillePattern: [...q.braillePattern],
        userAnswer: [...currentInput.value],
        hint: q.hint
      })
    }

    // 错题复习模式：更新错题本
    if (selectedMode.value === 'wrong') {
      updateReviewResult(q.id, false)
    }

    await speechStore.speakWrong(q.braillePattern)

    if (!isActive.value) return
    await new Promise(r => setTimeout(r, 1500))
    playCurrentQuestion()
  }
}

// 下一题
async function goToNextQuestion() {
  currentIndex.value++

  if (currentIndex.value >= reviewQuestions.value.length) {
    await finishReview()
    return
  }

  await new Promise(r => setTimeout(r, 500))
  if (!isActive.value) return
  await playCurrentQuestion()
}

// 完成复习
async function finishReview() {
  isReviewing.value = false
  showResult.value = true
  clearInactivityTimer()

  const statsObj = {
    total: reviewQuestions.value.length,
    correct: correctCount.value,
    wrong: wrongCount.value,
    allCorrect: allCorrect.value
  }

  await speechStore.speakReviewComplete(statsObj)
}

// 清空输入
function clearInput() {
  currentInput.value = []
  statusText.value = '输入已清空，请重新输入'
}

// 停止语音
function stopSpeaking() {
  speechStore.stopSpeaking()
}

// 计时器
function startInactivityTimer() {
  clearInactivityTimer()

  inactivityTimerId = window.setTimeout(async () => {
    if (!canInput.value || !isReviewing.value) return

    canInput.value = false
    await speechStore.speak('超时，正在重新播报考题')
    if (!isActive.value) return

    await playCurrentQuestion()
  }, INACTIVITY_TIMEOUT)
}

function clearInactivityTimer() {
  if (inactivityTimerId !== null) {
    clearTimeout(inactivityTimerId)
    inactivityTimerId = null
  }
}

// 键盘处理
function handleKeyDown(e) {
  // 结果页面
  if (showResult.value) {
    if (e.key === '7') {
      e.preventDefault()
      restartReview()
      return
    }
    if (e.key === '8') {
      e.preventDefault()
      goBack()
      return
    }
    return
  }

  // 模式选择页面
  if (!selectedMode.value && !isReviewing.value) {
    // 等待语音引导选择
    if (isWaitingForChoice.value) {
      if (e.key === '1') {
        e.preventDefault()
        handleVoiceGuideChoice('1')
        return
      }
      if (e.key === '2') {
        e.preventDefault()
        handleVoiceGuideChoice('2')
        return
      }
      if (e.key === '4') {
        e.preventDefault()
        handleVoiceGuideChoice('4')
        return
      }
    }
    if (e.key === '8') {
      e.preventDefault()
      goBack()
      return
    }
    return
  }

  // 长按7+8退出
  if (e.key === '7') key7PressTime = Date.now()
  if (e.key === '8') key8PressTime = Date.now()

  if (key7PressTime && key8PressTime) {
    const pressDuration = Date.now() - Math.min(key7PressTime, key8PressTime)
    if (pressDuration >= LONG_PRESS_EXIT_TIME) {
      e.preventDefault()
      goBack()
      return
    }
  }

  if (!isReviewing.value) return

  const key = e.key

  // 点位输入 1-6
  if (['1', '2', '3', '4', '5', '6'].includes(key)) {
    if (!canInput.value) return
    e.preventDefault()

    const n = Number(key)
    if (!currentInput.value.includes(n)) {
      currentInput.value.push(n)
      currentInput.value.sort((a, b) => a - b)
      speechStore.speak(speechStore.numberToChinese(n))
    }

    statusText.value = `已输入：${currentInput.value.join('、')}`
    startInactivityTimer()
    return
  }

  // 清空输入 7
  if (key === '7') {
    if (!canInput.value) return
    e.preventDefault()

    if (currentInput.value.length > 0) {
      clearInput()
      speechStore.speak('已清空')
    }

    startInactivityTimer()
    return
  }

  // 提交答案 8 或 Enter
  if (key === '8' || key === 'Enter') {
    if (!canInput.value) return
    e.preventDefault()
    submitAnswer()
    return
  }
}

function handleKeyUp(e) {
  if (e.key === '7') key7PressTime = null
  if (e.key === '8') key8PressTime = null
}

// 生命周期
onMounted(() => {
  window.addEventListener('keydown', handleKeyDown)
  window.addEventListener('keyup', handleKeyUp)

  setTimeout(() => {
    init()
  }, 500)
})

onBeforeUnmount(() => {
  isActive.value = false
  window.removeEventListener('keydown', handleKeyDown)
  window.removeEventListener('keyup', handleKeyUp)
  clearInactivityTimer()
  stopSpeaking()
})
</script>

<style scoped lang="scss">
.comprehensive-review-page {
  min-height: calc(100vh - 60px);
  background: #0f3d35;
  display: flex;
  align-items: center;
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

// 模式选择
.mode-selection {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.mode-card {
  display: flex;
  align-items: center;
  gap: 20px;
  padding: 24px;
  background: #f8f9fa;
  border-radius: 12px;
  cursor: pointer;
  transition: all 0.3s;
  border: 2px solid transparent;

  &:hover {
    background: #f0f4f8;
    border-color: #0f3d35;
    transform: translateX(4px);
  }

  &.disabled {
    opacity: 0.6;
    cursor: not-allowed;
    &:hover {
      transform: none;
      border-color: transparent;
      background: #f8f9fa;
    }
  }

  .mode-icon {
    font-size: 40px;
    flex-shrink: 0;
  }

  .mode-info {
    flex: 1;

    h4 {
      margin: 0 0 4px 0;
      font-size: 18px;
      color: #333;
    }

    p {
      margin: 0;
      font-size: 14px;
      color: #666;
    }

    .mode-hint {
      font-size: 12px;
      color: #999;
    }
  }

  .mode-badge {
    padding: 4px 12px;
    border-radius: 999px;
    font-size: 12px;
    font-weight: 600;
    background: #e8f5e9;
    color: #2e7d32;

    &.done {
      background: #e0e0e0;
      color: #888;
    }
  }
}

// 模块选择器
.module-selector {
  display: flex;
  flex-direction: column;
  gap: 12px;
}

.selector-item {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 16px;
  background: #f8f9fa;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;

  &:hover {
    background: #e8f0f4;
    transform: translateX(4px);
  }

  .selector-icon {
    font-size: 32px;
  }

  .selector-info {
    display: flex;
    flex-direction: column;
    gap: 2px;

    .selector-title {
      font-size: 16px;
      font-weight: 600;
      color: #333;
    }

    .selector-count {
      font-size: 12px;
      color: #888;
    }
  }
}

// 智能复习计划卡片
.mode-card.ai-plan {
  background: linear-gradient(135deg, #f5f7fa 0%, #e8f0f8 100%);
  border: 2px dashed #667eea;

  .mode-icon {
    font-size: 40px;
  }

  h4 {
    color: #667eea;
  }
}

// 错题本统计
.wrong-book-stats {
  margin-top: 24px;
  padding: 20px;
  background: #f8f9fa;
  border-radius: 12px;

  h5 {
    margin: 0 0 16px 0;
    font-size: 14px;
    color: #666;
    text-align: center;
  }

  .stats-row {
    display: flex;
    justify-content: space-around;
  }

  .stat-item {
    display: flex;
    flex-direction: column;
    align-items: center;
    gap: 4px;

    .stat-num {
      font-size: 28px;
      font-weight: 700;
      color: #0f3d35;
    }

    .stat-label {
      font-size: 12px;
      color: #888;
    }
  }
}

.exit-hint {
  text-align: center;
  font-size: 14px;
  color: #999;
  margin-top: 24px;
}

// 语音引导提示
.voice-guide-hint {
  margin-top: 24px;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  border-radius: 12px;
  color: #fff;

  .guide-title {
    text-align: center;
    font-size: 16px;
    font-weight: 600;
    margin-bottom: 16px;
  }

  .guide-options {
    display: flex;
    flex-direction: column;
    gap: 12px;
  }

  .guide-item {
    display: flex;
    align-items: center;
    gap: 12px;
    padding: 12px 16px;
    background: rgba(255, 255, 255, 0.2);
    border-radius: 8px;
    transition: all 0.3s;

    &.highlight {
      background: rgba(255, 255, 255, 0.3);
      border-left: 4px solid #fff;
    }

    .guide-key {
      display: flex;
      align-items: center;
      justify-content: center;
      width: 32px;
      height: 32px;
      background: #fff;
      color: #667eea;
      border-radius: 6px;
      font-weight: 700;
      font-size: 16px;
    }

    .guide-text {
      flex: 1;
      font-size: 15px;
    }

    .guide-count {
      font-size: 13px;
      opacity: 0.9;
    }
  }
}

// 复习进行中
.review-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}

.review-header {
  width: 100%;
  display: flex;
  align-items: center;
  gap: 16px;

  .mode-badge {
    padding: 4px 12px;
    border-radius: 999px;
    font-size: 12px;
    font-weight: 600;
    color: #fff;

    &.wrong {
      background: #e74c3c;
    }

    &.comprehensive {
      background: #3498db;
    }

    &.module {
      background: #9b59b6;
    }
  }

  .progress-bar {
    flex: 1;
    height: 8px;
    background: #e0e0e0;
    border-radius: 4px;
    overflow: hidden;
  }

  .progress-fill {
    height: 100%;
    background: linear-gradient(90deg, #0f3d35, #009688);
    transition: width 0.3s;
  }

  .progress-text {
    font-size: 14px;
    color: #666;
    font-weight: 600;
  }
}

.review-stats {
  display: flex;
  gap: 16px;
}

.stat-badge {
  display: flex;
  align-items: center;
  gap: 4px;
  padding: 8px 16px;
  border-radius: 999px;
  font-size: 16px;
  font-weight: 600;

  &.correct {
    background: #e8f5e9;
    color: #2e7d32;
  }

  &.wrong {
    background: #ffebee;
    color: #c62828;
  }
}

// 当前题目
.current-question {
  text-align: center;
}

.question-module {
  display: inline-block;
  padding: 4px 16px;
  border-radius: 999px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
  margin-bottom: 12px;

  &.alphabet {
    background: #3498db;
  }

  &.number {
    background: #e74c3c;
  }

  &.chinese {
    background: #9b59b6;
  }

  &.tone {
    background: #009688;
  }
}

.question-hint {
  font-size: 48px;
  font-weight: 700;
  color: #0f3d35;
  margin-bottom: 8px;
}

.question-level {
  font-size: 14px;
  color: #888;
}

// 盲文点阵
.braille-display {
  background: #f5f7fa;
  border-radius: 16px;
  padding: 24px 32px;
}

.braille-grid {
  display: grid;
  grid-template-columns: repeat(2, 64px);
  grid-template-rows: repeat(3, 64px);
  gap: 12px 32px;
}

.braille-dot {
  width: 64px;
  height: 64px;
  border-radius: 50%;
  border: 3px solid #ccc;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  color: #999;
  transition: all 0.2s;

  &.active {
    background: #000;
    border-color: #000;
    color: #fff;
    box-shadow: 0 0 0 3px rgba(0, 0, 0, 0.15);
  }

  .dot-index {
    opacity: 0.6;
  }
}

// 输入显示
.input-display {
  text-align: center;
  background: #fff3e0;
  border-radius: 12px;
  padding: 16px 24px;
  min-width: 200px;
}

.input-label {
  font-size: 13px;
  color: #888;
  margin-bottom: 8px;
}

.input-dots {
  display: flex;
  justify-content: center;
  gap: 8px;
  min-height: 32px;
  align-items: center;
}

.input-empty {
  color: #bbb;
  font-size: 14px;
}

.input-dot {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 32px;
  border-radius: 50%;
  background: #0f3d35;
  color: #fff;
  font-size: 16px;
  font-weight: 600;
}

// 状态显示
.status-display {
  text-align: center;
}

.status-text {
  font-size: 16px;
  color: #333;
  margin-bottom: 8px;
}

.status-hint {
  font-size: 13px;
  color: #888;
}

// 结果页面
.result-section {
  text-align: center;
  padding: 40px 20px;
}

.result-icon {
  font-size: 80px;
  margin-bottom: 16px;

  &.allCorrect {
    animation: bounce 0.6s ease infinite alternate;
  }
}

@keyframes bounce {
  from { transform: translateY(0); }
  to { transform: translateY(-10px); }
}

.result-title {
  font-size: 28px;
  font-weight: 700;
  color: #0f3d35;
  margin-bottom: 24px;
}

.result-stats {
  display: flex;
  justify-content: center;
  gap: 40px;
  margin-bottom: 24px;
}

.result-stat {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;

  .stat-num {
    font-size: 48px;
    font-weight: 700;
  }

  .stat-desc {
    font-size: 14px;
    color: #888;
  }

  &.correct .stat-num {
    color: #2e7d32;
  }

  &.wrong .stat-num {
    color: #c62828;
  }

  &.mastered .stat-num {
    color: #009688;
  }
}

.result-message {
  font-size: 18px;
  color: #555;
  margin-bottom: 24px;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
  margin-bottom: 16px;
}

.result-hint {
  font-size: 14px;
  color: #999;
}

@media (max-width: 700px) {
  .container {
    padding: 24px 20px;
  }

  .mode-card {
    flex-direction: column;
    text-align: center;

    .mode-info {
      h4 { font-size: 16px; }
    }
  }

  .stats-row {
    flex-wrap: wrap;
    gap: 16px;
  }

  .question-hint {
    font-size: 36px;
  }

  .braille-grid {
    grid-template-columns: repeat(2, 48px);
    grid-template-rows: repeat(3, 48px);
    gap: 8px 20px;
  }

  .braille-dot {
    width: 48px;
    height: 48px;
  }

  .result-stats {
    gap: 24px;
  }

  .result-stat .stat-num {
    font-size: 36px;
  }
}
</style>
