<template>
  <div class="test-page">
    <div class="container">
      <div class="title">汉语盲文单元测试</div>

      <!-- 结果页 -->
      <div v-if="showResult" class="result-section">
        <div class="result-score">{{ finalScore }}</div>
        <div class="result-label">分</div>
        <div class="result-message">{{ resultMessage }}</div>
        <div class="result-stats">
          <div class="stat-item correct">
            <span class="stat-num">{{ correctCount }}</span>
            <span class="stat-desc">正确</span>
          </div>
          <div class="stat-item wrong">
            <span class="stat-num">{{ wrongTotal }}</span>
            <span class="stat-desc">错误</span>
          </div>
        </div>
        <div class="result-hint">按 7 重新测试 · 按 8 返回学习中心</div>
      </div>

      <!-- 答题页 -->
      <div v-else class="test-area">
        <!-- 左上角进度显示 -->
        <div class="progress-indicator">
          <div class="progress-badge" :class="currentType">
            {{ currentTypeLabel }}测试
          </div>
          <div class="progress-text">
            {{ currentQuestionIndex + 1 }} / {{ currentQuestions.length }}
          </div>
        </div>

        <!-- 当前题目大字显示 -->
        <div class="current-question-display">
          <div class="question-char" :class="currentType">
            {{ currentQuestion }}
          </div>
        </div>

        <div class="question-display">
          <div class="question-type">
            请输入{{ currentTypeLabel }}对应的盲文点位
          </div>
          <!-- 盲文点阵 -->
          <div class="braille-grid-wrap">
            <div class="braille-grid">
              <div
                v-for="dot in [1, 4, 2, 5, 3, 6]"
                :key="dot"
                class="braille-dot"
                :class="{ active: currentPattern.includes(dot) }"
              >
                <span class="braille-dot-index">{{ dot }}</span>
              </div>
            </div>
          </div>
          <div class="braille-question-text" v-if="showCorrectAnswer">
            正确答案是：<strong class="correct-char">{{ currentQuestion }}</strong>
          </div>
        </div>

        <!-- 操作提示 -->
        <div class="input-section">
          <div class="input-prompt">按 7 清空 · 按 8 确认</div>
          <div class="status-text">{{ statusText }}</div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter } from 'vue-router'
import { useWrongBook } from '../hooks/useWrongBook'

const router = useRouter()

// 错题本
const { addWrongQuestion } = useWrongBook()

// ============ 声母数据 ============
const CHINESE_INITIALS = {
  'b': [1, 4],
  'p': [1, 2, 4],
  'm': [1, 3, 4],
  'f': [1, 2, 4],
  'd': [1, 4, 5],
  't': [2, 3, 4, 5],
  'n': [1, 3, 4, 5],
  'l': [1, 2, 3],
  'g': [1, 2, 4, 5],
  'k': [1, 3],
  'h': [1, 2, 5],
  'j': [2, 4, 6],
  'q': [1, 2, 4, 6],
  'x': [2, 4, 5],
  'zh': [1, 2, 4, 6],
  'ch': [1, 4, 6],
  'sh': [2, 4, 6],
  'r': [1, 2, 3, 5],
  'z': [1, 3, 5, 6],
  'c': [1, 4, 5],
  's': [2, 3, 4, 5]
}

// ============ 韵母数据 ============
const CHINESE_FINALS = {
  'a': [1],
  'o': [1, 3, 5],
  'e': [1, 5],
  'i': [2, 4],
  'u': [1, 3, 6],
  'ü': [1, 2, 6],
  'ai': [1, 2],
  'ei': [2, 5],
  'ui': [2, 3, 6],
  'ao': [1, 3],
  'ou': [2, 3, 5],
  'iu': [2, 3, 4],
  'ie': [2, 4, 6],
  'üe': [2, 6],
  'an': [1, 2, 3],
  'en': [2, 4, 5],
  'in': [2, 3, 4, 6],
  'un': [1, 3, 5, 6],
  'ün': [2, 4, 6],
  'ang': [1, 2, 3, 4],
  'eng': [2, 5, 6],
  'ing': [2, 3, 4, 5],
  'ong': [2, 3, 5, 6],
  'ian': [2, 4, 5],
  'uan': [1, 3, 4, 5],
  'üan': [1, 2, 4, 5],
  'iang': [2, 3, 4, 5, 6],
  'uang': [1, 2, 3, 4, 6],
  'ueng': [2, 3, 4, 5, 6],
  'iong': [1, 3, 4, 5, 6]
}

const SHENGMU_QUESTIONS_COUNT = 15
const YUNMU_QUESTIONS_COUNT = 10

// ============ 状态 ============
const showResult = ref(false)
const isTestActive = ref(false)
const currentType = ref('shengmu')  // 'shengmu' | 'yunmu'
const currentQuestionIndex = ref(0)
const currentQuestions = ref([])  // { item: string, type: string, pattern: number[] }[]
const userInput = ref([])
const canInput = ref(false)
const statusText = ref('')
const correctCount = ref(0)
const wrongCount = ref(0)  // 当前题错误次数
const wrongTotal = ref(0)
const finalScore = ref(0)
const waitingForContinue = ref(false)
const showCorrectAnswer = ref(false)

// ============ 计时器 ============
let inactivityTimerId = null
let resultTimerId = null
let zhVoice = null
let speechReady = false
let isActive = true

const INACTIVITY_TIMEOUT = 15_000
const MAX_WRONG_ALLOWED = 2
const RESULT_EXIT_TIMEOUT = 20_000

// ============ 计算属性 ============
const currentQuestion = computed(() => {
  if (currentQuestions.value.length === 0) return ''
  return currentQuestions.value[currentQuestionIndex.value]?.item || ''
})

const currentPattern = computed(() => {
  if (currentQuestions.value.length === 0) return []
  return currentQuestions.value[currentQuestionIndex.value]?.pattern || []
})

const currentTypeLabel = computed(() => currentType.value === 'shengmu' ? '声母' : '韵母')

const resultMessage = computed(() => {
  if (finalScore.value >= 90) return '太棒了！汉语盲文掌握程度很高，继续保持！'
  if (finalScore.value >= 70) return '表现不错，还有提升空间！'
  if (finalScore.value >= 60) return '及格了，建议多练习！'
  return '继续加油，多练习会越来越好！'
})

// ============ 语音功能 ============
function initSpeech() {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) return

  const loadVoices = () => {
    const voices = window.speechSynthesis.getVoices()
    zhVoice = voices.find(v => v.lang && v.lang.startsWith('zh'))
    speechReady = !!zhVoice
  }

  loadVoices()

  if (!window.speechSynthesis.onvoiceschanged) {
    window.speechSynthesis.onvoiceschanged = () => {
      loadVoices()
    }
  }
}

function waitForSpeechReady() {
  return new Promise((resolve) => {
    if (speechReady || zhVoice) {
      resolve()
      return
    }
    let attempts = 0
    const maxAttempts = 100
    const check = () => {
      attempts++
      if (speechReady || zhVoice) {
        resolve()
        return
      }
      const voices = window.speechSynthesis.getVoices()
      zhVoice = voices.find(v => v.lang && v.lang.startsWith('zh'))
      if (zhVoice) {
        speechReady = true
        resolve()
        return
      }
      if (attempts >= maxAttempts) {
        resolve()
        return
      }
      setTimeout(check, 100)
    }
    check()
  })
}

function speak(text) {
  if (!isActive) return Promise.resolve()
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
    return new Promise(resolve => setTimeout(resolve, 500))
  }
  return new Promise((resolve) => {
    const u = new SpeechSynthesisUtterance(text)
    if (zhVoice) {
      u.voice = zhVoice
    }
    u.lang = 'zh-CN'
    u.rate = 0.9
    u.onend = () => { if (isActive) resolve() }
    u.onerror = () => { if (isActive) resolve() }

    try {
      window.speechSynthesis.speak(u)
    } catch (e) {
      console.error('Speech synthesis error:', e)
      resolve()
    }
  })
}

function stopSpeaking() {
  if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
    window.speechSynthesis.cancel()
  }
}

function clearInactivityTimer() {
  if (inactivityTimerId != null) {
    clearTimeout(inactivityTimerId)
    inactivityTimerId = null
  }
}

function clearResultTimer() {
  if (resultTimerId != null) {
    clearTimeout(resultTimerId)
    resultTimerId = null
  }
}

function clearAllTimers() {
  clearInactivityTimer()
  clearResultTimer()
}

// ============ 题目生成 ============
function shuffleArray(arr) {
  const a = [...arr]
  for (let i = a.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [a[i], a[j]] = [a[j], a[i]]
  }
  return a
}

function generateQuestions() {
  const initials = Object.keys(CHINESE_INITIALS)
  const finals = Object.keys(CHINESE_FINALS)

  const shuffledInitials = shuffleArray(initials).slice(0, SHENGMU_QUESTIONS_COUNT)
  const shuffledFinals = shuffleArray(finals).slice(0, YUNMU_QUESTIONS_COUNT)

  const questions = [
    ...shuffledInitials.map(item => ({
      item,
      type: 'shengmu',
      pattern: CHINESE_INITIALS[item]
    })),
    ...shuffledFinals.map(item => ({
      item,
      type: 'yunmu',
      pattern: CHINESE_FINALS[item]
    }))
  ]

  // 随机决定声母和韵母的顺序（要么全声母在前，要么全韵母在前）
  if (Math.random() < 0.5) {
    questions.reverse()
  }

  currentQuestions.value = questions
}

// ============ 检查答案 ============
function checkAnswer() {
  const correctPattern = currentPattern.value
  const inputSet = new Set(userInput.value)
  const correctSet = new Set(correctPattern)

  if (inputSet.size !== correctSet.size) return false
  for (const dot of correctSet) {
    if (!inputSet.has(dot)) return false
  }
  return true
}

// ============ 播报考题 ============
async function playCurrentQuestion() {
  if (!isTestActive.value) return

  canInput.value = false
  showCorrectAnswer.value = false
  userInput.value = []
  wrongCount.value = 0
  waitingForContinue.value = false
  clearInactivityTimer()
  stopSpeaking()

  await waitForSpeechReady()
  if (!isTestActive.value) return

  const q = currentQuestions.value[currentQuestionIndex.value]
  const typeLabel = q.type === 'shengmu' ? '声母' : '韵母'
  statusText.value = `请输入${typeLabel} ${q.item} 对应的点位`

  await speak(`请输入${typeLabel} ${q.item} 对应的点位`)
  if (!isTestActive.value) return

  canInput.value = true
  startInactivityTimer()
}

// ============ 提交答案 ============
async function submitAnswer() {
  if (!canInput.value) return
  canInput.value = false
  clearInactivityTimer()
  stopSpeaking()

  const isCorrect = checkAnswer()

  if (isCorrect) {
    correctCount.value++
    statusText.value = '正确！'
    await speak('正确')
    if (!isTestActive.value) return
    goToNextQuestion()
  } else {
    wrongCount.value++
    wrongTotal.value++

    if (wrongCount.value >= MAX_WRONG_ALLOWED) {
      // 两次错误，显示正确答案
      showCorrectAnswer.value = true
      const q = currentQuestions.value[currentQuestionIndex.value]
      const typeLabel = q.type === 'shengmu' ? '声母' : '韵母'
      statusText.value = `正确答案是 ${q.item}`
      
      // 添加到错题本
      addWrongQuestion({
        type: 'chinese',
        question: q.item,
        braillePattern: [...q.pattern],
        userAnswer: [...userInput.value],
        hint: `${typeLabel} ${q.item}`
      })
      
      await speak(`错误。正确答案是${typeLabel}${q.item}，点位为${currentPattern.value.map(n => numberToChinese(n)).join('、')}`)
      if (!isTestActive.value) return
      goToNextQuestion()
    } else {
      // 第一次错误，重试
      statusText.value = '错误，请重新输入（还有 1 次机会）'
      await speak('错误，请重新输入')
      if (!isTestActive.value) return
      userInput.value = []
      pressedDots.value = new Set()
      canInput.value = true
      startInactivityTimer()
    }
  }
}

// ============ 下一题 ============
async function goToNextQuestion() {
  currentQuestionIndex.value++

  if (currentQuestionIndex.value >= SHENGMU_QUESTIONS_COUNT && currentType.value === 'shengmu') {
    // 声母测试完成，进入韵母测试
    currentType.value = 'yunmu'
    await speak('声母测试完成，即将进入韵母测试')
    if (!isTestActive.value) return
    await new Promise(r => setTimeout(r, 1500))
    await playCurrentQuestion()
    return
  }

  if (currentQuestionIndex.value >= currentQuestions.value.length) {
    finishTest()
    return
  }

  await new Promise(r => setTimeout(r, 800))
  if (!isTestActive.value) return
  await playCurrentQuestion()
}

// ============ 完成测试 ============
async function finishTest() {
  isTestActive.value = false
  clearAllTimers()
  stopSpeaking()

  correctCount.value = currentQuestions.value.length - wrongTotal.value
  finalScore.value = Math.round((correctCount.value / currentQuestions.value.length) * 100)
  showResult.value = true

  // 标记测试完成
  localStorage.setItem('see_again_chinese_test_completed', 'true')

  await new Promise(r => setTimeout(r, 500))
  await speak(`测试完成，您的得分是${finalScore.value}分。${resultMessage.value}`)
  if (!isActive) return

  // 20秒自动退出
  resultTimerId = window.setTimeout(() => {
    exitTest()
  }, RESULT_EXIT_TIMEOUT)
}

// ============ 退出测试 ============
function exitTest() {
  isActive = false
  isTestActive.value = false
  clearAllTimers()
  stopSpeaking()
  router.push('/learn')
}

function restartTest() {
  clearAllTimers()
  stopSpeaking()
  showResult.value = false
  isTestActive.value = true
  currentType.value = 'shengmu'
  currentQuestionIndex.value = 0
  correctCount.value = 0
  wrongTotal.value = 0
  wrongCount.value = 0
  userInput.value = []
  showCorrectAnswer.value = false
  generateQuestions()
  playWelcomeSpeech()
}

// ============ 无操作计时器 ============
function startInactivityTimer() {
  clearInactivityTimer()
  inactivityTimerId = window.setTimeout(async () => {
    if (!canInput.value || !isTestActive.value) return
    canInput.value = false
    waitingForContinue.value = true
    await speak('超时，正在重新播报考题')
    if (!isTestActive.value) return
    waitingForContinue.value = false
    await playCurrentQuestion()
  }, INACTIVITY_TIMEOUT)
}

// ============ 键盘处理 ============
function handleKeyDown(e) {
  // 结果页
  if (showResult.value) {
    if (e.key === '7') { e.preventDefault(); restartTest(); return }
    if (e.key === '8') { e.preventDefault(); exitTest(); return }
    return
  }

  // 等待继续状态（超时后任意键继续）
  if (waitingForContinue.value) {
    e.preventDefault()
    waitingForContinue.value = false
    playCurrentQuestion()
    return
  }

  if (!canInput.value || !isTestActive.value) return

  const key = e.key

  if (['1', '2', '3', '4', '5', '6'].includes(key)) {
    e.preventDefault()
    const n = Number(key)
    if (!userInput.value.includes(n)) {
      userInput.value.push(n)
      userInput.value.sort((a, b) => a - b)
      speak(numberToChinese(n))
    }
    startInactivityTimer()
    return
  }

  if (key === '7') {
    e.preventDefault()
    if (userInput.value.length > 0) {
      userInput.value = []
      showCorrectAnswer.value = false
      speak('已清空')
      setStatus('当前输入已清空')
    }
    startInactivityTimer()
    return
  }

  if (key === '8' || key === 'Enter') {
    e.preventDefault()
    if (userInput.value.length === 0) {
      setStatus('请先输入至少一个点位')
      startInactivityTimer()
      return
    }
    submitAnswer()
  }
}

// ============ 辅助 ============
function setStatus(text) {
  statusText.value = text || ''
}

function numberToChinese(n) {
  const map = { 1: '一', 2: '二', 3: '三', 4: '四', 5: '五', 6: '六' }
  return map[n] || String(n)
}

// ============ 开始测试（播报注意事项） ============
async function playWelcomeSpeech() {
  isTestActive.value = true
  currentType.value = 'shengmu'
  currentQuestionIndex.value = 0
  correctCount.value = 0
  wrongTotal.value = 0
  wrongCount.value = 0
  userInput.value = []
  showCorrectAnswer.value = false

  generateQuestions()

  await waitForSpeechReady()

  const welcomeText =
    '欢迎来到汉语盲文单元测试。' +
    '本次测试共25题，其中声母15题，韵母10题。' +
    '规则如下：' +
    '第一，系统会语音播报考题。' +
    '第二，请根据屏幕显示的盲文点阵，输入对应的声母或韵母。' +
    '第三，输入1到6选择点位，按纽7用于清空，按纽8用于提交答案。' +
    '第四，每题有2次答题机会，2次错误后将显示正确答案。' +
    '即将开始，你准备好了吗'

  await speak(welcomeText)
  if (!isTestActive.value) return

  await new Promise(r => setTimeout(r, 3000))
  if (!isTestActive.value) return

  await speak('汉语盲文单元测试开始，首先是声母测试，共15题')
  if (!isTestActive.value) return

  await new Promise(r => setTimeout(r, 1500))
  if (!isTestActive.value) return

  await playCurrentQuestion()
}

onMounted(() => {
  initSpeech()
  waitForSpeechReady()
  window.addEventListener('keydown', handleKeyDown)
  setTimeout(() => {
    playWelcomeSpeech()
  }, 1200)
})

onBeforeUnmount(() => {
  isActive = false
  isTestActive.value = false
  window.removeEventListener('keydown', handleKeyDown)
  clearAllTimers()
  stopSpeaking()
})
</script>

<style scoped lang="scss">
.test-page {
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
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 20px;
  color: #0f3d35;
  text-align: center;
}

// 进度指示器
.progress-indicator {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 20px;
}

.progress-badge {
  font-size: 13px;
  font-weight: 700;
  padding: 4px 14px;
  border-radius: 999px;
  color: #fff;

  &.shengmu {
    background: #3498db;
  }

  &.yunmu {
    background: #e74c3c;
  }
}

.progress-text {
  font-size: 14px;
  color: #888;
  font-weight: 600;
}

// 答题区
.test-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 20px;
}

.current-question-display {
  text-align: center;
  width: 100%;
}

.question-char {
  font-size: 120px;
  font-weight: 800;
  line-height: 1;
  padding: 20px 60px;
  border-radius: 20px;
  background: #f5f7fa;
  display: inline-block;

  &.shengmu {
    color: #3498db;
  }

  &.yunmu {
    color: #e74c3c;
  }
}

.question-display {
  text-align: center;
  width: 100%;
}

.question-type {
  font-size: 16px;
  color: #666;
  margin-bottom: 16px;
}

.braille-grid-wrap {
  display: flex;
  justify-content: center;
}

.braille-grid {
  display: inline-grid;
  grid-template-columns: repeat(2, 56px);
  grid-template-rows: repeat(3, 56px);
  gap: 10px 24px;
}

.braille-dot {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  border: 3px solid #ccc;
  box-sizing: border-box;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 16px;
  color: #999;
  transition: all 0.2s;
}

.braille-dot.active {
  background: #000;
  border-color: #000;
  color: #fff;
  box-shadow: 0 0 0 3px rgba(0, 0, 0, 0.15);
}

.braille-dot-index {
  opacity: 0.6;
}

.braille-question-text {
  margin-top: 14px;
  font-size: 14px;
  color: #555;
}

.correct-char {
  font-size: 18px;
  font-weight: 700;
  color: #0f3d35;
}

.input-section {
  text-align: center;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}

.input-prompt {
  font-size: 15px;
  color: #888;
  background: #f5f7fa;
  padding: 8px 24px;
  border-radius: 999px;
}

.status-text {
  font-size: 13px;
  color: #888;
  min-height: 18px;
}

// 结果页
.result-section {
  text-align: center;
  padding: 20px 0;
}

.result-score {
  font-size: 120px;
  font-weight: 800;
  color: #0f3d35;
  line-height: 1;
}

.result-label {
  font-size: 32px;
  font-weight: 600;
  color: #0f3d35;
  margin-top: -8px;
}

.result-message {
  font-size: 20px;
  color: #555;
  margin: 16px 0 32px;
}

.result-stats {
  display: flex;
  justify-content: center;
  gap: 40px;
  margin-bottom: 40px;
}

.stat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;

  .stat-num {
    font-size: 40px;
    font-weight: 800;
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
}

.result-hint {
  font-size: 14px;
  color: #999;
}

@media (max-width: 700px) {
  .question-char {
    font-size: 80px;
    padding: 16px 40px;
  }

  .braille-grid {
    grid-template-columns: repeat(2, 48px);
    grid-template-rows: repeat(3, 48px);
  }

  .braille-dot {
    width: 48px;
    height: 48px;
  }

  .result-score {
    font-size: 80px;
  }
}
</style>
