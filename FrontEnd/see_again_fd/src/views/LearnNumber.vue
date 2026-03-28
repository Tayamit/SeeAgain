<template>
  <div class="braille-page">
    <div class="container">
      <div class="title">6点盲文数字教学（0-9）</div>

      <!-- 选择继续学习或重新开始 -->
      <div v-if="showResumeChoice" class="choice-section">
        <div class="choice-title">您有未完成的学习进度</div>
        <div class="choice-hint">当前进度：数字 {{ currentNumber }}（第 {{ currentIndex + 1 }} / {{ lessons.length }} 个）</div>
        <div class="choice-buttons">
          <el-button type="primary" size="large" @click="resumeLearning">按 1 继续学习</el-button>
          <el-button type="warning" size="large" @click="startNewLearning">按 2 重新开始</el-button>
        </div>
      </div>

      <!-- 询问是否继续学习 -->
      <div v-else-if="showContinueChoice" class="choice-section">
        <div class="choice-title">您已多次超时</div>
        <div class="choice-hint">是否继续当前学习？</div>
        <div class="choice-buttons">
          <el-button type="primary" size="large" @click="continueLearning">按 1 继续学习</el-button>
          <el-button type="danger" size="large" @click="exitAndSave">按 2 退出学习</el-button>
        </div>
      </div>

      <!-- 正常学习界面 -->
      <div v-else class="learning-area">
        <div class="top-row">
          <div class="letter-display">
            <div class="letter-label">当前数字</div>
            <div class="letter-char">{{ currentNumber }}</div>
            <div class="progress-text">
              进度：第 {{ currentIndex + 1 }} / {{ lessons.length }} 个
            </div>
          </div>

          <div class="right-panel">
            <!-- 数字符号点阵 -->
            <div class="braille-block">
              <div class="braille-title">数字符号（固定点位）</div>
              <div class="braille-grid">
                <div
                  v-for="dot in [1, 4, 2, 5, 3, 6]"
                  :key="'sign-' + dot"
                  class="braille-dot"
                  :class="{ active: numberSignPattern.includes(dot) }"
                >
                  <span class="braille-dot-index">{{ dot }}</span>
                </div>
              </div>
            </div>

            <!-- 数字对应字母点阵 -->
            <div class="braille-block">
              <div class="braille-title">数字 {{ currentNumber }} 的对应字母（{{ numberLetterName }}）</div>
              <div class="braille-grid">
                <div
                  v-for="dot in [1, 4, 2, 5, 3, 6]"
                  :key="'letter-' + dot"
                  class="braille-dot"
                  :class="{ active: numberLetterPattern.includes(dot) }"
                >
                  <span class="braille-dot-index">{{ dot }}</span>
                </div>
              </div>
            </div>

            <div class="input-block">
              <div><strong>当前输入点位：</strong></div>
              <div class="input-row">
                <span
                  v-if="currentInput.length === 0"
                  class="tag tag-empty"
                >
                  尚未输入
                </span>
                <span
                  v-else
                  v-for="n in currentInput"
                  :key="n"
                  class="tag"
                >
                  {{ n }}
                </span>
              </div>
              <div class="log-text">{{ statusText }}</div>
            </div>
          </div>
        </div>

        <div class="bottom-row">

          <div v-if="showStartButton">
            <el-button
              type="primary"
              size="large"
              class="start-btn"
              @click="handleStartClick"
            >
              {{ startButtonText }}
            </el-button>
          </div>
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

// 26个字母的盲文点阵
const ALPHABET_BRAILLE = {
  A: [1], B: [1, 2], C: [1, 4], D: [1, 4, 5], E: [1, 5],
  F: [1, 2, 4], G: [1, 2, 4, 5], H: [1, 2, 5], I: [2, 4], J: [2, 4, 5],
  K: [1, 3], L: [1, 2, 3], M: [1, 3, 4], N: [1, 3, 4, 5], O: [1, 3, 5],
  P: [1, 2, 3, 4], Q: [1, 2, 3, 4, 5], R: [1, 2, 3, 5], S: [2, 3, 4], T: [2, 3, 4, 5],
  U: [1, 3, 6], V: [1, 2, 3, 6], W: [2, 4, 5, 6], X: [1, 3, 4, 6], Y: [1, 3, 4, 5, 6],
  Z: [1, 3, 5, 6]
}

// 数字符号点阵（固定为 3,4,5,6）
const NUMBER_SIGN_PATTERN = [3, 4, 5, 6]

// 数字0-9对应的字母
const NUMBER_TO_LETTER = {
  0: 'J', 1: 'A', 2: 'B', 3: 'C', 4: 'D',
  5: 'E', 6: 'F', 7: 'G', 8: 'H', 9: 'I'
}

const STORAGE_KEY = 'see_again_braille_number_index'
const INACTIVITY_TIMEOUT = 15_000  // 15秒
const MAX_TIMEOUTS = 4  // 超时4次后询问
const LONG_PRESS_EXIT_TIME = 1500  // 长按1.5秒退出

const lessons = Array.from({ length: 10 }, (_, i) => i)  // 0-9
const currentIndex = ref(0)
const currentInput = ref([])
const canInput = ref(false)
const isTeaching = ref(false)
const isLearningActive = ref(false)  // 学习是否正在进行
const statusText = ref('')
const hasStarted = ref(false)
const showResumeChoice = ref(false)
const showContinueChoice = ref(false)
const waitingForKeyContinue = ref(false)
const timeoutCount = ref(0)
const startButtonText = ref('开始学习')
const showStartButton = ref(true)
const isPlayingSpeech = ref(false)  // 是否正在播放语音

let inactivityTimerId = null
let exitTimerId = null
let zhVoice = null
let speechReady = false
let isActive = true  // 组件活跃标记，退出时阻断语音链
let key7PressTime = null
let key8PressTime = null

const currentNumber = computed(() => lessons[currentIndex.value] ?? 0)
const numberLetterName = computed(() => NUMBER_TO_LETTER[currentNumber.value] || '')
const numberLetterPattern = computed(() => {
  const letter = numberLetterName.value
  return ALPHABET_BRAILLE[letter] || []
})
const numberSignPattern = computed(() => NUMBER_SIGN_PATTERN)

// 获取完整点阵（数字符号 + 字母点阵）
const fullPattern = computed(() => {
  return [...NUMBER_SIGN_PATTERN, ...numberLetterPattern.value].sort((a, b) => a - b)
})

function numberToChinese(n) {
  const map = { 1: '一', 2: '二', 3: '三', 4: '四', 5: '五', 6: '六' }
  return map[n] || String(n)
}

function letterToChinese(l) {
  const map = { A: '啊', B: '波', C: '此', D: '的', E: '鹅',
    F: '佛', G: '哥', H: '喝', I: '伊', J: '杰' }
  return map[l] || l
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

  if (window.speechSynthesis.getVoices().length === 0) {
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
    const check = () => {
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
      setTimeout(check, 100)
    }
    check()
  })
}

function speak(text) {
  if (!isActive) return Promise.resolve()
  if (typeof window === 'undefined' || !('speechSynthesis' in window)) {
    return new Promise(resolve => setTimeout(resolve, 400))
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

function loadProgress() {
  if (typeof window === 'undefined') return
  const saved = window.localStorage.getItem(STORAGE_KEY)
  if (saved != null) {
    const idx = parseInt(saved, 10)
    if (!Number.isNaN(idx) && idx >= 0 && idx < lessons.length) {
      currentIndex.value = idx
      startButtonText.value = '继续学习'
      return true
    }
  }
  currentIndex.value = 0
  startButtonText.value = '开始学习'
  return false
}

function saveProgress() {
  if (typeof window === 'undefined') return
  window.localStorage.setItem(STORAGE_KEY, String(currentIndex.value))
}

function clearProgress() {
  if (typeof window === 'undefined') return
  window.localStorage.removeItem(STORAGE_KEY)
}

function resetInput() {
  currentInput.value = []
}

function setStatus(text) {
  statusText.value = text || ''
}

function clearInactivityTimer() {
  if (inactivityTimerId != null) {
    clearTimeout(inactivityTimerId)
    inactivityTimerId = null
  }
}

function clearExitTimer() {
  if (exitTimerId != null) {
    clearTimeout(exitTimerId)
    exitTimerId = null
  }
}

function clearAllTimers() {
  clearInactivityTimer()
  clearExitTimer()
}

async function playTeachingForCurrent() {
  if (!isLearningActive.value) return

  isPlayingSpeech.value = true
  canInput.value = false
  clearAllTimers()
  resetInput()

  await waitForSpeechReady()

  const number = currentNumber.value
  const letter = numberLetterName.value
  const letterPattern = numberLetterPattern.value

  // 讲解数字
  await speak(`数字 ${number}，对应字母 ${letter}（${letterToChinese(letter)}）`)

  if (!isLearningActive.value) {
    isPlayingSpeech.value = false
    return
  }

  await new Promise(r => setTimeout(r, 400))

  // 讲解数字符号点位
  await speak('数字符号点位是')
  for (const p of NUMBER_SIGN_PATTERN) {
    await speak(numberToChinese(p))
    if (!isLearningActive.value) {
      isPlayingSpeech.value = false
      return
    }
    await new Promise(r => setTimeout(r, 250))
  }

  if (!isLearningActive.value) {
    isPlayingSpeech.value = false
    return
  }

  await new Promise(r => setTimeout(r, 300))
  await speak('字母')
  await speak(letter)
  await speak('点位是')
  for (const p of letterPattern) {
    await speak(numberToChinese(p))
    if (!isLearningActive.value) {
      isPlayingSpeech.value = false
      return
    }
    await new Promise(r => setTimeout(r, 250))
  }

  if (!isLearningActive.value) {
    isPlayingSpeech.value = false
    return
  }

  await new Promise(r => setTimeout(r, 300))
  await speak('请开始输入，先按数字符号 3 4 5 6，再按字母点位')

  if (!isLearningActive.value) {
    isPlayingSpeech.value = false
    return
  }

  isPlayingSpeech.value = false
  canInput.value = true
  setStatus('请输入点位：先输入 3 4 5 6，再输入字母点位，7清空，8提交')
  startInactivityTimer()
}

function goToNextLesson() {
  currentIndex.value += 1
  if (currentIndex.value >= lessons.length) {
    canInput.value = false
    isTeaching.value = false
    isLearningActive.value = false
    clearAllTimers()
    clearProgress()
    setStatus('全部数字学习完成！可以重新返回并再次开始一轮学习。')
    speak('所有数字学习完成，本次学习结束')
    hasStarted.value = false
    startButtonText.value = '重新开始'
    showStartButton.value = true
    timeoutCount.value = 0
    return
  }
  saveProgress()
  playTeachingForCurrent()
}

function exitLearning() {
  clearAllTimers()
  isLearningActive.value = false
  stopSpeaking()
  if (currentIndex.value > 0) {
    saveProgress()
  }
  router.push('/learn')
}

function exitAndSave() {
  isLearningActive.value = false
  stopSpeaking()
  saveProgress()
  router.push('/learn')
}

function continueLearning() {
  if (!isLearningActive.value) return
  clearExitTimer()
  showContinueChoice.value = false
  waitingForKeyContinue.value = false
  timeoutCount.value = 0
  canInput.value = true
  setStatus('继续学习中...')
  startInactivityTimer()
}

function handleKeyDown(e) {
  // 长按7+8退出检测（任何时候都有效）
  if (e.key === '7') {
    key7PressTime = Date.now()
  }
  if (e.key === '8') {
    key8PressTime = Date.now()
  }
  if (key7PressTime && key8PressTime) {
    const pressDuration = Date.now() - Math.min(key7PressTime, key8PressTime)
    if (pressDuration >= LONG_PRESS_EXIT_TIME) {
      e.preventDefault()
      isLearningActive.value = false
      stopSpeaking()
      saveProgress()
      router.push('/learn')
      return
    }
  }

  // 在无进度且未开始学习时，按1直接开始
  if (!hasStarted.value && !showResumeChoice.value && !showContinueChoice.value) {
    if (e.key === '1' || e.key === 'Enter') {
      e.preventDefault()
      startLearning()
      return
    }
  }

  // 在选择界面处理 1 和 2
  if (showResumeChoice.value) {
    if (e.key === '1') {
      e.preventDefault()
      resumeLearning()
      return
    }
    if (e.key === '2') {
      e.preventDefault()
      startNewLearning()
      return
    }
    return
  }

  // 在是否继续界面处理
  if (showContinueChoice.value) {
    if (e.key === '1') {
      e.preventDefault()
      continueLearning()
      return
    }
    if (e.key === '2') {
      e.preventDefault()
      exitAndSave()
      return
    }
    return
  }

  // 等待选择时
  if (waitingForKeyContinue.value) {
    if (e.key === '1') {
      e.preventDefault()
      continueLearning()
      return
    }
    if (e.key === '2') {
      e.preventDefault()
      exitAndSave()
      return
    }
    return
  }

  // 正在播放语音时忽略按键
  if (isPlayingSpeech.value) {
    return
  }

  if (!canInput.value) return

  const key = e.key

  if (['1', '2', '3', '4', '5', '6'].includes(key)) {
    e.preventDefault()
    const n = Number(key)
    currentInput.value.push(n)
    currentInput.value.sort((a, b) => a - b)
    speak(numberToChinese(n))
    startInactivityTimer()
    return
  }

  // 数字键7清空输入
  if (key === '7') {
    e.preventDefault()
    if (currentInput.value.length > 0) {
      resetInput()
      speak('已清空')
      setStatus('当前输入已清空，请重新输入。')
      startInactivityTimer()
    }
    return
  }

  if (key === 'Backspace') {
    e.preventDefault()
    if (currentInput.value.length > 0) {
      resetInput()
      speak('已清空输入')
      setStatus('当前输入已清空，请重新输入。')
      startInactivityTimer()
    }
    return
  }

  if (key === 'Enter' || key === '8') {
    e.preventDefault()
    if (currentInput.value.length === 0) {
      setStatus('请先输入点位再提交。')
      return
    }
    clearInactivityTimer()
    canInput.value = false

    const correctPattern = fullPattern.value
    const sortedInput = [...currentInput.value].sort((a, b) => a - b)

    const isCorrect =
      sortedInput.length === correctPattern.length &&
      sortedInput.every((v, i) => v === correctPattern[i])

    if (isCorrect) {
      setStatus('回答正确，正在进入下一个数字……')
      speak('正确').then(() => {
        setTimeout(() => {
          goToNextLesson()
        }, 500)
      })
    } else {
      setStatus('回答错误，将重新讲解当前数字。')
      // 添加到错题本
      const number = currentNumber.value
      addWrongQuestion({
        type: 'number',
        question: String(number),
        braillePattern: [...correctPattern],
        userAnswer: [...currentInput.value],
        hint: `数字 ${number}`
      })
      speak('错误，即将重新讲解').then(() => {
        setTimeout(() => {
          playTeachingForCurrent()
        }, 500)
      })
    }
  }
}

function handleKeyUp(e) {
  if (e.key === '7') {
    key7PressTime = null
  }
  if (e.key === '8') {
    key8PressTime = null
  }
}

function resumeLearning() {
  showResumeChoice.value = false
  hasStarted.value = true
  isLearningActive.value = true
  showStartButton.value = false
  timeoutCount.value = 0
  setStatus('继续学习当前数字，请认真听讲。')
  playTeachingForCurrent()
}

function startNewLearning() {
  clearProgress()
  currentIndex.value = 0
  timeoutCount.value = 0
  showResumeChoice.value = false
  startLearning()
}

function handleStartClick() {
  startLearning()
}

function startLearning() {
  hasStarted.value = true
  isLearningActive.value = true
  showStartButton.value = false
  timeoutCount.value = 0
  setStatus('正在播放学习注意事项，请认真听取...')
  playWelcomeSpeech()
}

async function playWelcomeSpeech() {
  if (!isLearningActive.value) return

  isPlayingSpeech.value = true
  clearAllTimers()
  stopSpeaking()

  await waitForSpeechReady()

  const welcomeText =
    '欢迎来到盲文数字学习模块。' +
    '本课程将帮助你学习数字 0 到 9 的盲文表示。' +
    '盲文数字由两部分组成：' +
    '第一部分是数字符号，点位固定为 3、4、5、6，表示后面是数字。' +
    '第二部分是数字对应的字母点位。' +
    '例如数字1对应字母A，数字2对应字母B，以此类推。' +
    '学习规则如下：' +
    '第一，按顺序学习每个数字，当前数字正确后将进行下一个数字的学习。' +
    '第二，长按7和8可以保存进度并退出学习。' +
    '第三，输入时先按数字符号 3、4、5、6，再按字母的点位，7清空，8提交。' +
    '即将开始学习，你准备好了吗'

  await speak(welcomeText)

  if (!isLearningActive.value) {
    isPlayingSpeech.value = false
    return
  }

  // 等待3秒后再开始讲解
  await new Promise(r => setTimeout(r, 3000))

  if (!isLearningActive.value) {
    isPlayingSpeech.value = false
    return
  }

  isPlayingSpeech.value = false
  setStatus('正在为你讲解当前数字，请先认真听讲。')
  playTeachingForCurrent()
}

// 启动15秒无操作计时器
function startInactivityTimer() {
  clearInactivityTimer()
  waitingForKeyContinue.value = false
  showContinueChoice.value = false

  inactivityTimerId = window.setTimeout(async () => {
    canInput.value = false
    timeoutCount.value++

    if (timeoutCount.value >= MAX_TIMEOUTS) {
      waitingForKeyContinue.value = true
      showContinueChoice.value = true
      setStatus('已多次超时，即将保存进度并退出。')
      speak('您已超过60秒无操作，即将保存进度并退出学习。按1继续学习，按2立即退出。')

      clearExitTimer()
      exitTimerId = window.setTimeout(() => {
        exitAndSave()
      }, 15000)
      return
    }

    // 超时1-3次，重新播报讲解
    waitingForKeyContinue.value = true
    setStatus('已超过15秒无操作，正在重新讲解。')
    await playTeachingForCurrent()
  }, INACTIVITY_TIMEOUT)
}

onMounted(() => {
  initSpeech()
  waitForSpeechReady()

  const hasProgress = loadProgress()
  if (hasProgress) {
    showResumeChoice.value = true
    setTimeout(() => {
      speak('您有未完成的学习进度。按1继续学习，按2重新开始。')
    }, 500)
  } else {
    showStartButton.value = false
    setTimeout(() => {
      startLearning()
    }, 1200)
  }

  window.addEventListener('keydown', handleKeyDown)
  window.addEventListener('keyup', handleKeyUp)
})

onBeforeUnmount(() => {
  isActive = false
  isLearningActive.value = false
  window.removeEventListener('keydown', handleKeyDown)
  window.removeEventListener('keyup', handleKeyUp)
  clearAllTimers()
  stopSpeaking()
})
</script>

<style scoped lang="scss">
.braille-page {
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
  margin-bottom: 8px;
  color: #0f3d35;
}

.subtitle {
  font-size: 14px;
  color: #666;
  margin-bottom: 24px;
}

.choice-section {
  text-align: center;
  padding: 40px 20px;
}

.choice-title {
  font-size: 28px;
  font-weight: 700;
  color: #0f3d35;
  margin-bottom: 16px;
}

.choice-hint {
  font-size: 18px;
  color: #666;
  margin-bottom: 32px;
}

.choice-buttons {
  display: flex;
  justify-content: center;
  gap: 24px;
  margin-bottom: 24px;
}

.choice-tip {
  font-size: 14px;
  color: #999;
  margin-top: 16px;
}

.top-row {
  display: flex;
  align-items: stretch;
  gap: 32px;
  flex-wrap: wrap;
}

.letter-display {
  flex: 0 0 auto;
  min-width: 200px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  border-radius: 16px;
  background: #f5f7fa;
  padding: 24px;
}

.letter-label {
  font-size: 16px;
  color: #666;
  margin-bottom: 8px;
}

.letter-char {
  font-size: 120px;
  font-weight: 800;
  color: #e74c3c;
  line-height: 1;
}

.progress-text {
  margin-top: 8px;
  font-size: 14px;
  color: #999;
}

.right-panel {
  flex: 1;
  min-width: 300px;
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.braille-block {
  background: #f5f7fa;
  border-radius: 16px;
  padding: 16px 20px;
}

.braille-title {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 8px;
  color: #333;
}

.braille-grid {
  display: grid;
  grid-template-columns: repeat(2, 48px);
  grid-template-rows: repeat(3, 48px);
  gap: 8px 24px;
  justify-content: flex-start;
}

.braille-dot {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  border: 2px solid #ccc;
  box-sizing: border-box;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  color: #999;
  transition: all 0.2s;
}

.braille-dot.active {
  background: #000;
  border-color: #000;
  color: #fff;
  box-shadow: 0 0 0 2px rgba(0, 0, 0, 0.15);
}

.braille-dot-index {
  opacity: 0.6;
}

.input-block {
  background: #f5f7fa;
  border-radius: 16px;
  padding: 16px 20px;
  font-size: 14px;
  color: #333;
}

.input-row {
  display: flex;
  align-items: center;
  margin-top: 4px;
  flex-wrap: wrap;
  gap: 4px;
  min-height: 28px;
}

.tag {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 24px;
  padding: 2px 10px;
  border-radius: 999px;
  border: 1px solid #0f3d35;
  color: #0f3d35;
  font-size: 13px;
  background: #e0f2f1;
}

.tag-empty {
  color: #999;
  border-color: #ccc;
  background: #fff;
}

.log-text {
  margin-top: 8px;
  font-size: 13px;
  color: #888;
  min-height: 18px;
}

.bottom-row {
  margin-top: 24px;
  display: flex;
  justify-content: space-between;
  align-items: flex-end;
  gap: 24px;
  flex-wrap: wrap;
}

.hint-list {
  font-size: 13px;
  color: #555;
  line-height: 1.8;
  max-width: 70%;
}

.hint-list strong {
  color: #0f3d35;
}

.start-btn {
  box-shadow: 0 10px 20px rgba(0, 0, 0, 0.25);
}

@media (max-width: 800px) {
  .letter-display {
    flex: 1 1 100%;
  }

  .letter-char {
    font-size: 100px;
  }

  .braille-grid {
    justify-content: center;
  }

  .hint-list {
    max-width: 100%;
  }

  .choice-buttons {
    flex-direction: column;
  }
}
</style>
