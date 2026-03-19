<template>
  <div class="test-page">
    <div class="container">
      <!-- 左上角进度显示 -->
      <div class="progress-indicator">
        <div class="progress-badge" :class="currentTestType">
          {{ currentTestType === 'alphabet' ? '字母测试' : '数字测试' }}
        </div>
        <div class="progress-text">
          {{ currentQuestionIndex + 1 }} / {{ currentTestType === 'alphabet' ? alphabetTotal : numberTotal }}
        </div>
      </div>

      <div class="title">{{ pageTitle }}</div>

      <!-- 测试结果展示 -->
      <div v-if="showResult" class="result-section">
        <div class="result-icon" :class="{ success: finalScore >= 60 }">
          <el-icon size="80" color="#fff"><CircleCheck v-if="finalScore >= 60" /><CircleClose v-else /></el-icon>
        </div>
        <div class="result-score">{{ finalScore }}%</div>
        <div class="result-detail">
          正确 {{ correctCount }} / {{ alphabetTotal + numberTotal }}
        </div>
        <div class="result-message">{{ resultMessage }}</div>
        <div class="result-hint">按 7 重新测试 · 按 8 退出 · 20秒无操作自动退出</div>
        <div class="result-actions">
          <el-button type="primary" size="large" @click="restartTest">再测一次</el-button>
          <el-button type="warning" size="large" @click="exitTest">返回学习</el-button>
        </div>
        <div class="result-actions">
          <el-button type="primary" size="large" @click="restartTest">再测一次</el-button>
          <el-button type="warning" size="large" @click="exitTest">返回学习</el-button>
        </div>
      </div>

      <!-- 测试进行中 -->
      <div v-else-if="!showWelcome" class="test-area">
        <!-- 当前题目显示 -->
        <div class="current-question-display">
          <div class="question-char" :class="currentTestType">
            {{ currentQuestionDisplay }}
          </div>
        </div>

        <div class="question-display">
          <div class="question-type">
            {{ currentTestType === 'alphabet' ? '请输入字母对应的盲文点位' : '请输入数字对应的盲文点位' }}
          </div>
          <div class="question-braille" v-if="currentTestType === 'alphabet'">
            <div class="braille-grid">
              <div class="grid-label">字母</div>
              <div class="braille-dot-row">
                <div
                  v-for="dot in [1, 4, 2, 5, 3, 6]"
                  :key="dot"
                  class="braille-dot"
                  :class="{ active: currentBraillePattern.includes(dot) }"
                >
                  <span class="braille-dot-index">{{ dot }}</span>
                </div>
              </div>
            </div>
          </div>
          <div class="question-number" v-else>
            <div class="number-grids">
              <!-- 数字符号点阵 -->
              <div class="braille-grid">
                <div class="grid-label">数</div>
                <div class="braille-dot-row">
                  <div
                    v-for="dot in [1, 4, 2, 5, 3, 6]"
                    :key="'sign-' + dot"
                    class="braille-dot"
                    :class="{ active: userInput.includes(dot) }"
                  >
                    <span class="braille-dot-index">{{ dot }}</span>
                  </div>
                </div>
              </div>
              <!-- 数字对应字母点阵 -->
              <div class="braille-grid">
                <div class="grid-label">字</div>
                <div class="braille-dot-row">
                  <div
                    v-for="dot in [1, 4, 2, 5, 3, 6]"
                    :key="'letter-' + dot"
                    class="braille-dot"
                  >
                    <span class="braille-dot-index">{{ dot }}</span>
                  </div>
                </div>
              </div>
            </div>
          </div>
        </div>

        <div class="input-section">
          <div class="input-prompt">您的输入：</div>
          <div class="input-display">
            <span
              v-if="userInput.length === 0"
              class="input-empty"
            >
              等待输入...
            </span>
            <span
              v-else
              v-for="(n, idx) in userInput"
              :key="idx"
              class="input-tag"
            >
              {{ n }}
            </span>
          </div>
          <div class="input-hint">{{ statusText }}</div>
        </div>

        <div class="control-section">
          <div class="timeout-warning" v-if="timeoutCount > 0">
            本题已复读 {{ timeoutCount }} 次
          </div>
        </div>
      </div>

      <!-- 等待按键继续（超时60秒后） -->
      <div v-else-if="waitingForContinue" class="waiting-section">
        <div class="waiting-icon">
          <el-icon size="60" color="#f57c00"><Warning /></el-icon>
        </div>
        <div class="waiting-text">超时已超过60秒</div>
        <div class="waiting-hint">点击任意键继续，或将自动保存退出</div>
      </div>

      <!-- 欢迎/注意事项界面（初始加载） -->
      <div v-else class="welcome-section">
        <div class="welcome-icon">
          <el-icon size="80" color="#0f3d35"><Microphone /></el-icon>
        </div>
        <div class="welcome-text">{{ statusText }}</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { computed, onBeforeUnmount, onMounted, ref } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { Microphone, CircleCheck, CircleClose, Warning } from '@element-plus/icons-vue'

const router = useRouter()
const route = useRoute()

// 26个字母的盲文点阵
const ALPHABET_BRAILLE = {
  A: [1], B: [1, 2], C: [1, 4], D: [1, 4, 5], E: [1, 5],
  F: [1, 2, 4], G: [1, 2, 4, 5], H: [1, 2, 5], I: [2, 4], J: [2, 4, 5],
  K: [1, 3], L: [1, 2, 3], M: [1, 3, 4], N: [1, 3, 4, 5], O: [1, 3, 5],
  P: [1, 2, 3, 4], Q: [1, 2, 3, 4, 5], R: [1, 2, 3, 5], S: [2, 3, 4], T: [2, 3, 4, 5],
  U: [1, 3, 6], V: [1, 2, 3, 6], W: [2, 4, 5, 6], X: [1, 3, 4, 6], Y: [1, 3, 4, 5, 6],
  Z: [1, 3, 5, 6]
}

// 数字符号点阵（3456）
const NUMBER_SIGN_PATTERN = [3, 4, 5, 6]

// 数字0-9对应的字母（用于显示和计算点阵）
const NUMBER_TO_LETTER = {
  0: 'J', 1: 'A', 2: 'B', 3: 'C', 4: 'D',
  5: 'E', 6: 'F', 7: 'G', 8: 'H', 9: 'I'
}

// 测试类型：alphabet 或 number
const currentTestType = ref('alphabet')
const alphabetTotal = 15
const numberTotal = 10

// 当前测试进度
const currentQuestionIndex = ref(0)
const currentQuestions = ref([])
const userInput = ref([])
const canInput = ref(false)
const showWelcome = ref(true)
const waitingForContinue = ref(false)
const timeoutCount = ref(0)
const statusText = ref('正在加载语音系统...')
const isTestActive = ref(false)
const showResult = ref(false)
const finalScore = ref(0)
const correctCount = ref(0)
const wrongCount = ref(0)  // 当前题目错误次数
const isPlayingQuestion = ref(false)  // 是否正在播放题目语音
const isWelcomePlaying = ref(false)  // 是否正在播放欢迎语
const pressedDots = ref(new Set())  // 数字测试：记录所有按过的点位（允许重复）

let inactivityTimerId = null
let resultTimerId = null  // 结果页20秒退出计时器
let exitTimerId = null
let zhVoice = null
let speechReady = false
let isActive = true  // 组件活跃标记，退出时阻断语音链
let currentPlayPromise = null  // 追踪当前播放的 Promise

const INACTIVITY_TIMEOUT = 15_000  // 15秒复读
const MAX_WRONG_ALLOWED = 2  // 允许错误2次，第2次错误后显示答案
const RESULT_EXIT_TIMEOUT = 20_000  // 20秒无操作退出

const pageTitle = computed(() => {
  if (currentTestType.value === 'alphabet') {
    return '英文字母测试'
  }
  return '数字测试'
})

const currentQuestion = computed(() => {
  return currentQuestions.value[currentQuestionIndex.value] ?? null
})

// 当前题目显示（数字或字母）
const currentQuestionDisplay = computed(() => {
  if (currentQuestion.value === null) return '?'
  return String(currentQuestion.value)
})

const currentBraillePattern = computed(() => {
  if (!currentQuestion.value) return []
  if (currentTestType.value === 'alphabet') {
    return ALPHABET_BRAILLE[currentQuestion.value] || []
  }
  // 数字只返回字母部分的点阵
  const num = currentQuestion.value
  if (num >= 0 && num <= 9) {
    const letter = NUMBER_TO_LETTER[num]
    return ALPHABET_BRAILLE[letter] || []
  }
  // 两位数：十位和个位各需要两个点阵，但用户只需输入所有点位
  return []
})

// 数字符号点阵（固定为3456）
const numberSignPattern = computed(() => {
  if (currentTestType.value !== 'number') return []
  return NUMBER_SIGN_PATTERN
})

// 数字对应字母的点阵
const numberLetterPattern = computed(() => {
  if (currentTestType.value !== 'number') return []
  const num = currentQuestion.value
  if (num === null || num === undefined) return []
  // 数字0-9用字母表示
  if (num >= 0 && num <= 9) {
    const letter = NUMBER_TO_LETTER[num]
    return ALPHABET_BRAILLE[letter] || []
  }
  // 两位数
  return []
})

// 数字对应字母的名称（用于显示标签）
const numberLetterName = computed(() => {
  if (currentTestType.value !== 'number') return ''
  const num = currentQuestion.value
  if (num === null || num === undefined) return ''
  if (num >= 0 && num <= 9) {
    return '字'
  }
  return ''
})

const resultMessage = computed(() => {
  if (finalScore.value >= 90) return '太棒了！正确率很高，继续保持！'
  if (finalScore.value >= 70) return '表现不错，还有提升空间！'
  if (finalScore.value >= 60) return '及格了，建议多练习！'
  return '继续加油，多练习会越来越好！'
})

// 生成随机题目
function generateQuestions(type, count) {
  const items = type === 'alphabet'
    ? 'ABCDEFGHIJKLMNOPQRSTUVWXYZ'.split('')
    : [0, 1, 2, 3, 4, 5, 6, 7, 8, 9]

  const actualCount = count || (type === 'alphabet' ? alphabetTotal : numberTotal)

  // 打乱并取前count个
  const shuffled = [...items].sort(function() { return Math.random() - 0.5 })
  return shuffled.slice(0, actualCount)
}

function initSpeech() {
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
    return
  }

  const loadVoices = () => {
    const voices = window.speechSynthesis.getVoices()
    zhVoice = voices.find(v => v.lang && v.lang.startsWith('zh'))
    speechReady = !!zhVoice
  }

  loadVoices()

  // 如果语音已加载，直接完成
  if (window.speechSynthesis.getVoices().length > 0) {
    return
  }

  // 防止重复绑定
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
    const maxAttempts = 100  // 最多等待10秒（100 * 100ms）
    const check = () => {
      attempts++
      if (speechReady || zhVoice) {
        resolve()
        return
      }
      if (attempts >= maxAttempts) {
        // 超时10秒后继续，允许使用默认语音
        console.warn('Speech synthesis timeout, using default voice')
        speechReady = true  // 允许继续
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

function clearExitTimer() {
  if (resultTimerId != null) {
    clearTimeout(resultTimerId)
    resultTimerId = null
  }
}

function clearAllTimers() {
  clearInactivityTimer()
  clearExitTimer()
}

function resetInput() {
  userInput.value = []
  pressedDots.value = new Set()
}

// 启动计时器
function startInactivityTimer() {
  clearInactivityTimer()
  waitingForContinue.value = false

  inactivityTimerId = window.setTimeout(async () => {
    if (!isTestActive.value || isPlayingQuestion.value || isWelcomePlaying.value) return

    timeoutCount.value++

    // 超过60秒总超时（4次15秒 = 60秒）
    if (timeoutCount.value >= 4) {
      waitingForContinue.value = true
      canInput.value = false
      clearInactivityTimer()
      setStatus('已超过60秒无操作，请点击任意键继续...')
      speak('已超过60秒无操作，请点击任意键继续')
      return
    }

    // 15秒复读当前题目
    canInput.value = false
    setStatus('超时15秒，正在复读题目...')
    await playCurrentQuestion()
  }, INACTIVITY_TIMEOUT)
}

async function playCurrentQuestion() {
  // 如果已经有正在进行的播放，跳过这次调用
  if (isPlayingQuestion.value || currentPlayPromise) {
    return
  }

  if (!isTestActive.value) return

  isPlayingQuestion.value = true
  currentPlayPromise = true
  canInput.value = false
  clearInactivityTimer()
  resetInput()
  wrongCount.value = 0  // 重置当前题目错误次数

  const question = currentQuestion.value
  if (!question) {
    isPlayingQuestion.value = false
    currentPlayPromise = false
    return
  }

  if (currentTestType.value === 'alphabet') {
    await speak(`请输入字母 ${question} 对应的点位`)
  } else {
    // 数字测试：提示完整点位数
    const fullPattern = getFullBraillePattern(question, 'number')
    await speak(`请输入数字 ${question} 对应的点位，共 ${fullPattern.length} 个点位`)
  }

  if (!isTestActive.value) {
    isPlayingQuestion.value = false
    currentPlayPromise = false
    return
  }

  // 等待一下再开始输入
  await new Promise(r => setTimeout(r, 500))

  if (isTestActive.value) {
    isPlayingQuestion.value = false
    currentPlayPromise = false
    canInput.value = true
    if (currentTestType.value === 'alphabet') {
      setStatus('请输入盲文点位，1-6输入点位，7清空，8提交')
    } else {
      const fullPattern = getFullBraillePattern(currentQuestion.value, 'number')
      setStatus(`请输入数字点位，共 ${fullPattern.length} 个，1-6输入，7清空，8提交`)
    }
    startInactivityTimer()
  }
}

async function showCorrectAnswer() {
  const question = currentQuestion.value
  canInput.value = false
  clearInactivityTimer()

  if (currentTestType.value === 'alphabet') {
    await speak(`字母 ${question} 的完整点位是`)
  } else {
    await speak(`数字 ${question} 的完整点位是`)
  }

  // 播报完整答案（包含数字符号）
  await new Promise(r => setTimeout(r, 800))
  const fullPattern = getFullBraillePattern(question, currentTestType.value)

  for (const p of fullPattern) {
    await speak(numberToChinese(p))
    await new Promise(r => setTimeout(r, 250))
  }
}

// 播报答案后继续当前题目（让用户再次输入）
async function showCorrectAnswerAndContinue() {
  const question = currentQuestion.value
  canInput.value = false
  clearInactivityTimer()

  if (currentTestType.value === 'alphabet') {
    await speak(`字母 ${question} 的完整点位是`)
  } else {
    await speak(`数字 ${question} 的完整点位是`)
  }

  // 播报完整答案（包含数字符号）
  await new Promise(r => setTimeout(r, 800))
  const fullPattern = getFullBraillePattern(question, currentTestType.value)

  for (const p of fullPattern) {
    await speak(numberToChinese(p))
    await new Promise(r => setTimeout(r, 250))
  }

  // 播报后继续答题
  await new Promise(r => setTimeout(r, 800))
  resetInput()
  canInput.value = true
  setStatus('请继续输入答案')
  startInactivityTimer()
}

function goToNextQuestion() {
  currentQuestionIndex.value++

  if (currentQuestionIndex.value >= currentQuestions.value.length) {
    // 当前类型测试完成
    if (currentTestType.value === 'alphabet') {
      // 切换到数字测试
      currentTestType.value = 'number'
      currentQuestionIndex.value = 0
      currentQuestions.value = generateQuestions('number', numberTotal)
      timeoutCount.value = 0
      speak('字母测试完成，即将开始数字测试').then(() => {
        setTimeout(() => {
          playCurrentQuestion()
        }, 1500)
      })
    } else {
      // 全部测试完成
      finishTest()
    }
    return
  }

  timeoutCount.value = 0
  wrongCount.value = 0
  playCurrentQuestion()
}

// 获取当前题目的完整点阵（包括数字符号）
function getFullBraillePattern(question, type) {
  if (type === 'alphabet') {
    return ALPHABET_BRAILLE[question] || []
  }
  // 数字：先数字符号，再字母点阵
  const pattern = [...NUMBER_SIGN_PATTERN]
  if (question >= 0 && question <= 9) {
    const letter = NUMBER_TO_LETTER[question]
    pattern.push(...(ALPHABET_BRAILLE[letter] || []))
  }
  return pattern
}

// 比较答案
function checkAnswer() {
  const question = currentQuestion.value
  const patternArr = getFullBraillePattern(question, currentTestType.value)

  // 数字测试：使用 pressedDots 判断
  if (currentTestType.value === 'number') {
    // 比较 Set 的内容
    const inputSet = pressedDots.value
    const correctSet = new Set(patternArr)
    if (inputSet.size !== correctSet.size) {
      return false
    }
    for (const item of correctSet) {
      if (!inputSet.has(item)) {
        return false
      }
    }
    return true
  }

  // 字母测试：使用排序数组比较
  const inputArr = [...userInput.value].sort(sortNum)
  const correctArr = [...patternArr].sort(sortNum)

  if (inputArr.length === correctArr.length) {
    var allMatch = true
    for (var i = 0; i < inputArr.length; i++) {
      if (inputArr[i] !== correctArr[i]) {
        allMatch = false
        break
      }
    }
    return allMatch
  }
  return false
}

function sortNum(a, b) {
  return a - b
}

function submitAnswer() {
  if (!canInput.value) return

  // 数字测试和字母测试都检查 pressedDots
  const inputSize = currentTestType.value === 'number'
    ? pressedDots.value.size
    : userInput.value.length

  if (inputSize === 0) {
    setStatus('请先输入点位再提交')
    return
  }

  clearInactivityTimer()
  canInput.value = false
  const isCorrect = checkAnswer()

  if (isCorrect) {
    correctCount.value++
    wrongCount.value = 0  // 重置错误计数
    setStatus('正确！')
    speak('正确').then(() => {
      setTimeout(() => {
        goToNextQuestion()
      }, 800)
    })
  } else {
    wrongCount.value++

    // 错误时：提示错误，清空输入，继续当前题目
    if (wrongCount.value >= 2) {
      // 连续错误2次及以上：额外播报正确答案
      setStatus(`错误${wrongCount.value}次，正确答案是...`)
      speak(`错误，继续答题，答案是`)
      showCorrectAnswerAndContinue()
    } else {
      // 第1次错误
      setStatus('错误，请继续输入')
      speak('错误，请继续输入')
      resetInput()
      canInput.value = true
      startInactivityTimer()
    }
  }
}

function finishTest() {
  isTestActive.value = false
  clearAllTimers()
  stopSpeaking()

  const total = alphabetTotal + numberTotal
  finalScore.value = Math.round((correctCount.value / total) * 100)
  showResult.value = true

  if (finalScore.value >= 60) {
    speak(`测试完成，您的得分是${finalScore.value}分，表现${finalScore.value >= 90 ? '非常出色' : '不错'}，按7重新测试，按8退出`)
  } else {
    speak(`测试完成，您的得分是${finalScore.value}分，继续加油，多练习会越来越好，按7重新测试，按8退出`)
  }

  startResultExitTimer()
}

function restartTest() {
  showResult.value = false
  clearExitTimer()
  currentTestType.value = 'alphabet'
  currentQuestionIndex.value = 0
  currentQuestions.value = generateQuestions('alphabet', alphabetTotal)
  correctCount.value = 0
  timeoutCount.value = 0
  wrongCount.value = 0
  resetInput()
  startTest()
}

function startResultExitTimer() {
  clearExitTimer()
  resultTimerId = window.setTimeout(() => {
    speak('20秒无操作，正在退出...')
    setTimeout(() => exitTest(), 1500)
  }, RESULT_EXIT_TIMEOUT)
}

function exitTest() {
  localStorage.setItem('see_again_test_completed', 'true')
  router.push('/learn')
}

function exitAndSave() {
  isTestActive.value = false
  clearAllTimers()
  stopSpeaking()
  localStorage.setItem('see_again_test_completed', 'true')
  router.push('/learn')
}

function setStatus(text) {
  statusText.value = text || ''
}

function numberToChinese(n) {
  const map = { 1: '一', 2: '二', 3: '三', 4: '四', 5: '五', 6: '六' }
  return map[n] || String(n)
}

function handleKeyDown(e) {
  // 测试完成结果页
  if (showResult.value) {
    const key = e.key
    if (key === '7') {
      e.preventDefault()
      clearExitTimer()
      restartTest()
    } else if (key === '8') {
      e.preventDefault()
      speak('正在退出')
      setTimeout(() => exitTest(), 1000)
    }
    return
  }

  // 60秒超时等待 - 点击任意键继续
  if (waitingForContinue.value) {
    waitingForContinue.value = false
    timeoutCount.value = 0
    goToNextQuestion()
    return
  }

  // 欢迎界面直接开始
  if (showWelcome.value) {
    return
  }

  // 正在播放题目时忽略按键
  if (isPlayingQuestion.value) {
    return
  }

  if (!canInput.value) return

  const key = e.key

  // 输入点位 1-6
  if (['1', '2', '3', '4', '5', '6'].includes(key)) {
    e.preventDefault()
    const n = Number(key)

    // 数字测试：使用 Set 记录已按过的点位（允许重复按）
    if (currentTestType.value === 'number') {
      pressedDots.value.add(n)
      speak(numberToChinese(n))
      userInput.value = [...pressedDots.value].sort(sortNum)
      startInactivityTimer()

      // 数字测试：提示当前输入进度
      const question = currentQuestion.value
      const fullPattern = getFullBraillePattern(question, 'number')
      const remaining = fullPattern.length - pressedDots.value.size
      if (remaining > 0) {
        setStatus(`已输入 ${[...pressedDots.value].join('')}，还需输入 ${remaining} 个点位`)
      }
      return
    }

    // 字母测试：不允许重复输入
    if (!userInput.value.includes(n)) {
      userInput.value.push(n)
      userInput.value.sort(sortNum)
      speak(numberToChinese(n))
      startInactivityTimer()
    }
    return
  }

  // 清空输入 7
  if (key === '7') {
    e.preventDefault()
    if (userInput.value.length > 0 || pressedDots.value.size > 0) {
      resetInput()
      speak('已清空')
      setStatus('输入已清空，请重新输入')
      startInactivityTimer()
    }
    return
  }

  // Backspace 也清空
  if (key === 'Backspace') {
    e.preventDefault()
    if (userInput.value.length > 0 || pressedDots.value.size > 0) {
      resetInput()
      speak('已清空')
      setStatus('输入已清空，请重新输入')
      startInactivityTimer()
    }
    return
  }

  // 提交答案 8 或 Enter
  if (key === 'Enter' || key === '8') {
    e.preventDefault()
    submitAnswer()
    return
  }
}

// 播放欢迎语并开始测试
async function playWelcomeSpeech() {
  showWelcome.value = true
  isTestActive.value = false
  isWelcomePlaying.value = true
  clearAllTimers()  // 清除所有旧计时器
  stopSpeaking()  // 停止任何正在播放的语音

  await waitForSpeechReady()
  setStatus('正在播放测试说明，请仔细听取...')

  const welcomeText =
    '欢迎来到英文与数字盲文测试模块。' +
    '本次测试共25题。' +
    '规则如下：' +
    '第一，系统会语音播报题目，请根据盲文点阵输入对应的数字。' +
    '第二，输入1到6选择点位，按钮7用于清空，按钮8用于提交答案。' +
    '第三，连续错误两次将播报答案' +
    '长按7和8可以提前退出测试。' +
    '3秒后开始测试...'

  await speak(welcomeText)

  // 等待3秒
  await new Promise(r => setTimeout(r, 3000))

  isWelcomePlaying.value = false
  // 开始测试
  startTest()
}

function startTest() {
  isTestActive.value = true
  showWelcome.value = false
  showResult.value = false
  currentQuestionIndex.value = 0
  currentQuestions.value = generateQuestions('alphabet', alphabetTotal)
  timeoutCount.value = 0
  wrongCount.value = 0
  resetInput()
  setStatus('测试开始，请听题...')

  playCurrentQuestion()
}

onMounted(() => {
  initSpeech()

  // 检查测试类型参数
  const type = route.query.type
  if (type === 'number') {
    currentTestType.value = 'number'
    currentQuestions.value = generateQuestions('number', numberTotal)
  }

  // 延迟加载语音后播放欢迎语
  setTimeout(() => {
    playWelcomeSpeech()
  }, 1000)

  window.addEventListener('keydown', handleKeyDown)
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
  position: relative;
}

.progress-indicator {
  position: absolute;
  top: 20px;
  left: 20px;
  display: flex;
  align-items: center;
  gap: 12px;
}

.progress-badge {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  color: #fff;

  &.alphabet {
    background: linear-gradient(135deg, #3498db, #2980b9);
  }

  &.number {
    background: linear-gradient(135deg, #e74c3c, #c0392b);
  }
}

.progress-text {
  font-size: 14px;
  color: #666;
  font-weight: 500;
}

.title {
  font-size: 24px;
  font-weight: 700;
  margin-bottom: 24px;
  color: #0f3d35;
  text-align: center;
}

.welcome-section {
  text-align: center;
  padding: 60px 20px;
}

.welcome-icon {
  margin-bottom: 24px;
}

.welcome-text {
  font-size: 18px;
  color: #666;
  line-height: 1.8;
}

.waiting-section {
  text-align: center;
  padding: 60px 20px;
}

.waiting-icon {
  margin-bottom: 24px;
  color: #f57c00;
}

.waiting-text {
  font-size: 28px;
  font-weight: 700;
  color: #f57c00;
  margin-bottom: 16px;
}

.waiting-hint {
  font-size: 16px;
  color: #999;
}

.test-area {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 24px;
}

// 当前题目大字体显示
.current-question-display {
  text-align: center;
}

.question-char {
  font-size: 120px;
  font-weight: 800;
  line-height: 1;
  padding: 20px 60px;
  border-radius: 20px;
  background: #f5f7fa;
  display: inline-block;

  &.alphabet {
    color: #3498db;
  }

  &.number {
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
  margin-bottom: 20px;
}

.question-braille, .question-number {
  display: flex;
  justify-content: center;
}

.number-grids {
  display: flex;
  gap: 24px;
  justify-content: center;
}

.braille-grid {
  display: flex;
  flex-direction: column;
  align-items: center;
  background: #f5f7fa;
  padding: 20px 24px 16px;
  border-radius: 16px;
}

.grid-label {
  font-size: 14px;
  color: #888;
  margin-bottom: 12px;
  font-weight: 500;
}

.braille-dot-row {
  display: grid;
  grid-template-columns: repeat(2, 56px);
  grid-template-rows: repeat(3, 56px);
  gap: 12px 28px;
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

.input-section {
  width: 100%;
  max-width: 500px;
  background: #f5f7fa;
  border-radius: 16px;
  padding: 20px 24px;
}

.input-prompt {
  font-size: 14px;
  color: #666;
  margin-bottom: 8px;
}

.input-display {
  display: flex;
  align-items: center;
  gap: 8px;
  min-height: 40px;
  flex-wrap: wrap;
}

.input-empty {
  color: #999;
  font-size: 14px;
}

.input-tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 32px;
  height: 32px;
  padding: 0 12px;
  border-radius: 999px;
  border: 2px solid #0f3d35;
  color: #0f3d35;
  font-size: 16px;
  font-weight: 600;
  background: #e0f2f1;
}

.input-hint {
  margin-top: 12px;
  font-size: 13px;
  color: #888;
}

.control-section {
  text-align: center;
}

.timeout-warning {
  font-size: 14px;
  color: #f57c00;
  background: #fff3e0;
  padding: 8px 20px;
  border-radius: 20px;
}

.result-section {
  text-align: center;
  padding: 40px 20px;
}

.result-icon {
  width: 120px;
  height: 120px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  margin: 0 auto 24px;
  background: linear-gradient(135deg, #e74c3c, #c0392b);

  &.success {
    background: linear-gradient(135deg, #2e7d32, #388e3c);
  }
}

.result-score {
  font-size: 72px;
  font-weight: 800;
  color: #0f3d35;
  line-height: 1;
  margin-bottom: 8px;
}

.result-detail {
  font-size: 18px;
  color: #666;
  margin-bottom: 16px;
}

.result-message {
  font-size: 20px;
  color: #333;
  margin-bottom: 12px;
}

.result-hint {
  font-size: 16px;
  color: #888;
  margin-bottom: 28px;
}

.result-actions {
  display: flex;
  justify-content: center;
  gap: 16px;
}

@media (max-width: 600px) {
  .question-char {
    font-size: 80px;
    padding: 16px 40px;
  }

  .braille-dot {
    width: 48px;
    height: 48px;
  }

  .braille-dot-row {
    grid-template-columns: repeat(2, 48px);
    grid-template-rows: repeat(3, 48px);
    gap: 8px 20px;
  }

  .number-grids {
    flex-direction: column;
    gap: 16px;
  }

  .result-score {
    font-size: 56px;
  }

  .result-actions {
    flex-direction: column;
  }
}
</style>
