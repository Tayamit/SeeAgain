<template>
  <div class="braille-page">
    <div class="container">
      <div class="title">6点盲文字母教学</div>

      <!-- 选择继续学习或重新开始 -->
      <div v-if="showResumeChoice" class="choice-section">
        <div class="choice-title">您有未完成的学习进度</div>
        <div class="choice-hint">当前进度：字母 {{ currentLetter }}（第 {{ currentIndex + 1 }} / {{ lessons.length }} 个）</div>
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
            <div class="letter-label">当前字母</div>
            <div class="letter-char">{{ currentLetter }}</div>
            <div class="progress-text">
              进度：第 {{ currentIndex + 1 }} / {{ lessons.length }} 个
            </div>
          </div>

          <div class="right-panel">
            <div class="braille-block">
              <div class="braille-title">当前字母盲文点阵（6 点盲文）</div>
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

const BRAILLE_MAP = {
  A: [1],
  B: [1, 2],
  C: [1, 4],
  D: [1, 4, 5],
  E: [1, 5],
  F: [1, 2, 4],
  G: [1, 2, 4, 5],
  H: [1, 2, 5],
  I: [2, 4],
  J: [2, 4, 5],
  K: [1, 3],
  L: [1, 2, 3],
  M: [1, 3, 4],
  N: [1, 3, 4, 5],
  O: [1, 3, 5],
  P: [1, 2, 3, 4],
  Q: [1, 2, 3, 4, 5],
  R: [1, 2, 3, 5],
  S: [2, 3, 4],
  T: [2, 3, 4, 5],
  U: [1, 3, 6],
  V: [1, 2, 3, 6],
  W: [2, 4, 5, 6],
  X: [1, 3, 4, 6],
  Y: [1, 3, 4, 5, 6],
  Z: [1, 3, 5, 6]
}

const STORAGE_KEY = 'see_again_braille_index'
const INACTIVITY_TIMEOUT = 15_000  // 15秒
const MAX_TIMEOUTS = 4  // 超时4次后询问
const LONG_PRESS_EXIT_TIME = 1500  // 长按1.5秒退出
const EXIT_AFTER_CHOICE_TIMEOUT = 15_000  // 4次超时后15秒无操作退出

const lessons = Object.keys(BRAILLE_MAP)
const currentIndex = ref(0)
const currentInput = ref([])
const canInput = ref(false)
const isTeaching = ref(false)
const isLearningActive = ref(false)  // 学习是否正在进行（用于退出时停止）
const statusText = ref('')
const hasStarted = ref(false)
const showResumeChoice = ref(false)
const showContinueChoice = ref(false)
const waitingForKeyContinue = ref(false)
const timeoutCount = ref(0)
const startButtonText = ref('开始学习')
const showStartButton = ref(true)

let inactivityTimerId = null
let exitTimerId = null  // 4次超时后15秒退出计时器
let zhVoice = null
let speechReady = false
let isActive = true  // 组件活跃标记，退出时阻断语音链
let key7PressTime = null  // 7键按下时间
let key8PressTime = null  // 8键按下时间

const currentLetter = computed(() => lessons[currentIndex.value] || 'A')
const currentPattern = computed(() => BRAILLE_MAP[currentLetter.value] || [])

function numberToChinese(n) {
  const map = { 1: '一', 2: '二', 3: '三', 4: '四', 5: '五', 6: '六' }
  return map[n] || String(n)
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

  // 如果没有语音，监听语音变化
  if (window.speechSynthesis.getVoices().length === 0) {
    window.speechSynthesis.onvoiceschanged = () => {
      loadVoices()
    }
  }
}

// 等待语音准备就绪
function waitForSpeechReady() {
  return new Promise((resolve) => {
    if (speechReady || zhVoice) {
      resolve()
      return
    }
    // 尝试多次直到语音准备就绪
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
    // 如果有中文语音就用中文语音，否则使用默认
    if (zhVoice) {
      u.voice = zhVoice
    }
    u.lang = 'zh-CN'
    u.rate = 0.9
    u.onend = () => { if (isActive) resolve() }
    u.onerror = () => { if (isActive) resolve() }

    // 尝试直接播放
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

// 启动15秒无操作计时器
function startInactivityTimer() {
  clearInactivityTimer()
  waitingForKeyContinue.value = false
  showContinueChoice.value = false

  inactivityTimerId = window.setTimeout(async () => {
    canInput.value = false
    timeoutCount.value++

    if (timeoutCount.value >= MAX_TIMEOUTS) {
      // 超时4次后，提示即将保存进度退出
      waitingForKeyContinue.value = true
      showContinueChoice.value = true
      setStatus('已多次超时，即将保存进度并退出。')
      speak('您已超过60秒无操作，即将保存进度并退出学习。按1继续学习，按2立即退出。')

      // 启动15秒退出计时器
      clearExitTimer()
      exitTimerId = window.setTimeout(() => {
        // 时间到，自动退出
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

function clearAllTimers() {
  clearInactivityTimer()
  clearExitTimer()
}

async function playTeachingForCurrent() {
  // 检查是否已退出学习
  if (!isLearningActive.value) return

  // 确保语音已初始化
  await waitForSpeechReady()

  isTeaching.value = true
  canInput.value = false
  clearAllTimers()
  resetInput()

  const letter = currentLetter.value
  const pattern = currentPattern.value

  await speak(`字母 ${letter}`)
  // 检查是否已退出学习
  if (!isLearningActive.value) return
  await new Promise(r => setTimeout(r, 400))
  await speak('点位')
  // 检查是否已退出学习
  if (!isLearningActive.value) return
  for (const p of pattern) {
    await speak(numberToChinese(p))
    // 检查是否已退出学习
    if (!isLearningActive.value) return
    await new Promise(r => setTimeout(r, 250))
  }
  await speak('请开始输入')

  // 检查是否已退出学习
  if (!isLearningActive.value) return

  isTeaching.value = false
  canInput.value = true
  setStatus('请使用 1~6 输入当前字母的点位，7清空，8提交。')
  startInactivityTimer()
}

function goToNextLesson() {
  currentIndex.value += 1
  if (currentIndex.value >= lessons.length) {
    canInput.value = false
    isTeaching.value = false
    isLearningActive.value = false  // 学习完成
    clearAllTimers()
    clearProgress()
    setStatus('全部字母学习完成！可以重新返回并再次开始一轮学习。')
    speak('所有字母学习完成，本次学习结束')
    hasStarted.value = false
    startButtonText.value = '重新开始'
    showStartButton.value = true
    timeoutCount.value = 0
    return
  }
  saveProgress()
  playTeachingForCurrent()
}

// 退出学习
function exitLearning() {
  clearAllTimers()
  isLearningActive.value = false  // 标记学习已停止
  stopSpeaking()
  if (currentIndex.value > 0) {
    saveProgress()
  }
  router.push('/learn')
}

// 退出并保存
function exitAndSave() {
  isLearningActive.value = false  // 标记学习已停止
  stopSpeaking()
  saveProgress()
  router.push('/learn')
}

// 继续学习
function continueLearning() {
  if (!isLearningActive.value) return  // 检查是否已退出
  clearExitTimer()  // 清除15秒退出计时器
  showContinueChoice.value = false
  waitingForKeyContinue.value = false
  timeoutCount.value = 0
  canInput.value = true
  setStatus('继续学习中...')
  startInactivityTimer()
}

function handleKeyDown(e) {
  // 在无进度且未开始学习时，按1直接开始
  if (!hasStarted.value && !showResumeChoice.value && !showContinueChoice.value) {
    if (e.key === '1' || e.key === 'Enter') {
      e.preventDefault()
      startLearning()
      return
    }
  }

  // 长按7+8退出检测（任何时候都有效，包括朗读注意事项时）
  if (e.key === '7') {
    key7PressTime = Date.now()
  }
  if (e.key === '8') {
    key8PressTime = Date.now()
  }
  // 检查是否同时长按7和8
  if (key7PressTime && key8PressTime) {
    const pressDuration = Date.now() - Math.min(key7PressTime, key8PressTime)
    if (pressDuration >= LONG_PRESS_EXIT_TIME) {
      e.preventDefault()
      // 正在朗读时也能退出
      isLearningActive.value = false
      stopSpeaking()
      saveProgress()
      router.push('/learn')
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

  // 等待选择时，按1继续或按2退出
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

  if (!canInput.value) return

  const key = e.key
  const resetTimer = () => {
    startInactivityTimer()
  }

  if (['1', '2', '3', '4', '5', '6'].includes(key)) {
    e.preventDefault()
    const n = Number(key)
    if (!currentInput.value.includes(n)) {
      currentInput.value.push(n)
      speak(numberToChinese(n))
    }
    resetTimer()
    return
  }

  // 数字键7清空输入
  if (key === '7') {
    e.preventDefault()
    if (currentInput.value.length > 0) {
      resetInput()
      speak('已清空')
      setStatus('当前输入已清空，请重新输入。')
    }
    resetTimer()
    return
  }

  if (key === 'Backspace') {
    e.preventDefault()
    if (currentInput.value.length > 0) {
      resetInput()
      speak('已清空输入')
      setStatus('当前输入已清空，请重新输入。')
    }
    resetTimer()
    return
  }

  if (key === 'Enter' || key === '8') {
    e.preventDefault()
    if (currentInput.value.length === 0) {
      setStatus('请先输入至少一个点位再提交。')
      resetTimer()
      return
    }
    clearInactivityTimer()

    const letter = currentLetter.value
    const correctPattern = currentPattern.value
    const sortedInput = Array.from(new Set(currentInput.value)).sort((a, b) => a - b)
    const sortedCorrect = Array.from(new Set(correctPattern)).sort((a, b) => a - b)

    const isCorrect =
      sortedInput.length === sortedCorrect.length &&
      sortedInput.every((v, i) => v === sortedCorrect[i])

    if (isCorrect) {
      canInput.value = false
      setStatus('回答正确，正在进入下一个字母……')
      speak('正确').then(() => {
        goToNextLesson()
      })
    } else {
      canInput.value = false
      setStatus('回答错误，将重新讲解当前字母。')
      // 添加到错题本
      addWrongQuestion({
        type: 'alphabet',
        question: letter,
        braillePattern: correctPattern,
        userAnswer: [...currentInput.value],
        hint: `字母 ${letter}`
      })
      speak('错误，即将重新讲解').then(() => {
        playTeachingForCurrent()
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

// 继续之前的学习
function resumeLearning() {
  showResumeChoice.value = false
  hasStarted.value = true
  isLearningActive.value = true  // 标记学习开始
  showStartButton.value = false
  timeoutCount.value = 0
  setStatus('继续学习当前字母，请认真听讲。')
  playTeachingForCurrent()
}

// 开始新的学习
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
  isLearningActive.value = true  // 标记学习开始
  showStartButton.value = false
  timeoutCount.value = 0
  setStatus('正在播放学习注意事项，请认真听取...')
  playWelcomeSpeech()
}

// 播放欢迎/注意事项引导语，然后直接开始学习
async function playWelcomeSpeech() {
  // 检查是否已退出学习
  if (!isLearningActive.value) return

  // 等待语音准备就绪
  await waitForSpeechReady()

  const welcomeText =
    '欢迎来到盲文字母学习模块。' +
    '本课程将帮助你学习英文字母 A 到 Z 的盲文表示。' +
    '学习规则如下：' +
    '第一，按顺序学习每个字母，当前字母正确后将进行下一个字母的学习。' +
    '第二，长按7和8可以保存进度并退出学习。'+
    '第三，按纽7清空输入，按纽8提交。'+
    '即将开始学习，你准备好了吗'

  await speak(welcomeText)
  // 检查是否已退出学习
  if (!isLearningActive.value) return

  // 等待3秒后再开始讲解
  await new Promise(r => setTimeout(r, 3000))

  // 再次检查是否已退出学习
  if (!isLearningActive.value) return

  setStatus('正在为你讲解当前字母，请先认真听讲。')
  playTeachingForCurrent()
}

onMounted(() => {
  initSpeech()

  // 立即开始初始化语音
  waitForSpeechReady()

  const hasProgress = loadProgress()
  if (hasProgress) {
    // 有进度时显示选择界面
    showResumeChoice.value = true
    setTimeout(() => {
      speak('您有未完成的学习进度。按1继续学习，按2重新开始。')
    }, 500)
  } else {
    // 无进度时直接开始学习，播报欢迎语
    showStartButton.value = false
    // 延迟一点让语音初始化完成
    setTimeout(() => {
      startLearning()
    }, 1200)
  }

  window.addEventListener('keydown', handleKeyDown)
  window.addEventListener('keyup', handleKeyUp)
})

onBeforeUnmount(() => {
  isActive = false
  isLearningActive.value = false  // 标记学习已停止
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
  flex: 1;
  min-width: 260px;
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
  font-size: 140px;
  font-weight: 800;
  color: #0f3d35;
  line-height: 1;
}

.progress-text {
  margin-top: 8px;
  font-size: 14px;
  color: #999;
}

.right-panel {
  flex: 1;
  min-width: 260px;
  display: flex;
  flex-direction: column;
  justify-content: space-between;
  gap: 24px;
}

.braille-block {
  background: #f5f7fa;
  border-radius: 16px;
  padding: 24px 24px 20px;
}

.braille-title {
  font-size: 16px;
  font-weight: 600;
  margin-bottom: 12px;
  color: #333;
}

.braille-grid {
  display: grid;
  grid-template-columns: repeat(2, 60px);
  grid-template-rows: repeat(3, 60px);
  gap: 16px 32px;
  justify-content: flex-start;
  margin-top: 8px;
}

.braille-dot {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  border: 3px solid #ccc;
  box-sizing: border-box;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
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
  .letter-char {
    font-size: 110px;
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
