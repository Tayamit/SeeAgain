<template>
  <div class="learn-keyboard-container" @keydown="handleKeyDown" tabindex="0" ref="containerRef">
    <!-- 页面头部 -->
    <div class="page-header">
      <el-button class="back-btn" @click="goBack">返回</el-button>
      <h1>盲文键盘练习</h1>
    </div>

    <!-- 主内容区：左中右布局 -->
    <div class="main-content">
      <!-- 左侧：进度显示 -->
      <div class="left-panel">
        <h3 class="panel-title">练习进度</h3>
        <!-- 待练习的数字 -->
        <div class="pending-section">
          <p class="section-label">待练习：</p>
          <div class="pending-numbers">
            <span
              v-for="n in 8"
              :key="'pending-' + n"
              class="pending-num"
              :class="{
                'current': currentPracticeNumber === n && practiceMode === 'practice',
                'completed': practicedNumbers.has(n)
              }"
              v-show="!practicedNumbers.has(n) || currentPracticeNumber === n"
            >{{ n }}</span>
            <span v-if="remainingNumbers.length === 0" class="all-done">已完成！</span>
          </div>
        </div>
        <!-- 剩余题数 -->
        <div class="remaining-section">
          <p>剩余题数：<span class="highlight">{{ remainingQuestions }}</span></p>
          <p>正确数：<span class="highlight">{{ correctCount }}</span></p>
        </div>
      </div>

      <!-- 中间：状态和盲文显示 -->
      <div class="center-panel">
        <!-- 状态显示 -->
        <div class="status-bar">
          <span class="status-label">当前状态：</span>
          <span class="status-text">{{ status }}</span>
        </div>

        <!-- 盲文点位显示 -->
        <div class="braille-display">
          <div class="braille-letter">{{ currentShowLetter }}</div>
          <div class="braille-dots">
            <div
              v-for="dot in [1, 4, 2, 5, 3, 6]"
              :key="dot"
              class="dot"
              :class="{ active: displayDots.includes(dot) }"
            >
              {{ dot }}
            </div>
          </div>
        </div>

        <!-- 输入区域 -->
        <div class="input-section" v-if="canInput">
          <div class="input-display">
            <span class="input-label">当前输入：</span>
            <span class="input-dots">
              <span
                v-for="n in currentInput"
                :key="n"
                class="input-dot"
              >{{ n }}</span>
            </span>
          </div>
          <p class="input-hint">请输入数字 1-8</p>
        </div>

        <!-- 重复播报询问 -->
        <div v-if="showRepeatAsk" class="repeat-ask-section">
          <p>{{ repeatAskText }}</p>
          <p class="repeat-hint">{{ repeatAskHint }}</p>
        </div>
      </div>

      <!-- 右侧：键盘可视化 -->
      <div class="right-panel">
        <h3 class="panel-title">键盘</h3>
        <div class="keyboard-visual">
          <div class="keyboard-row">
            <div class="key key-num" :class="{ active: currentInput.includes(1) || displayDots.includes(1) }">1</div>
            <div class="key key-num" :class="{ active: currentInput.includes(4) || displayDots.includes(4) }">4</div>
          </div>
          <div class="keyboard-row">
            <div class="key key-num" :class="{ active: currentInput.includes(2) || displayDots.includes(2) }">2</div>
            <div class="key key-num" :class="{ active: currentInput.includes(5) || displayDots.includes(5) }">5</div>
          </div>
          <div class="keyboard-row">
            <div class="key key-num" :class="{ active: currentInput.includes(3) || displayDots.includes(3) }">3</div>
            <div class="key key-num" :class="{ active: currentInput.includes(6) || displayDots.includes(6) }">6</div>
          </div>
          <div class="keyboard-row">
            <div class="key key-func" :class="{ active: currentInput.includes(7) || displayDots.includes(7) }">7<br><span class="key-hint">清空</span></div>
            <div class="key key-func" :class="{ active: currentInput.includes(8) || displayDots.includes(8) }">8<br><span class="key-hint">确认</span></div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted, onUnmounted, computed, nextTick } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'

const router = useRouter()

// ============ 状态变量 ============
const status = ref('欢迎进入盲文键盘练习')
const canInput = ref(false)
const showRepeatAsk = ref(false)

// 输入相关
const currentInput = ref([])
const currentShowLetter = ref('')
const displayDots = ref([])

// 超时相关
const INACTIVITY_TIMEOUT = 10000
let inactivityTimerId = null
let isActive = true  // 组件活跃标记，退出时阻断语音链

let isTestCompleted = ref(false)

// 练习相关
const practiceMode = ref('intro') // intro, explore, keyboard, practice
const keyboardExplored = ref(false)
const exploredKeys = ref(new Set())
const correctCount = ref(0)
const correctNumbers = ref(new Set())
const totalAttempts = ref(0)
const practicedNumbers = ref(new Set())
const currentPracticeNumber = ref(0)

// 重复询问界面的文本
const repeatAskText = ref('是否需要重复播报？')
const repeatAskHint = ref('按7重新播报，按8继续')

// 语音相关
let zhVoice = null
let speechReady = false
const isSpeaking = ref(false)

const containerRef = ref(null)

// 计算属性
const remainingNumbers = computed(() => {
  const arr = []
  for (let i = 1; i <= 8; i++) {
    if (!practicedNumbers.value.has(i)) {
      arr.push(i)
    }
  }
  return arr
})

const remainingQuestions = computed(() => {
  const totalQuestions = 15
  return Math.max(0, totalQuestions - totalAttempts.value)
})

// ============ 生命周期 ============
onMounted(async () => {
  await nextTick()
  containerRef.value?.focus()
  initSpeech()
  await playIntroduction()
})

onUnmounted(() => {
  isActive = false
  clearInactivityTimer()
  stopSpeaking()
})

// ============ 语音功能 ============
function initSpeech() {
  if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
    const voices = window.speechSynthesis.getVoices()
    zhVoice = voices.find(v => v.lang.includes('zh')) || voices[0]
    speechReady = true
  }
}

async function speak(text) {
  if (!isActive) return
  if (!speechReady) {
    console.warn('语音未准备好')
    return
  }

  return new Promise((resolve) => {
    window.speechSynthesis.cancel()

    const utterance = new SpeechSynthesisUtterance(text)
    utterance.lang = 'zh-CN'
    utterance.rate = 0.9
    utterance.pitch = 1

    if (zhVoice) {
      utterance.voice = zhVoice
    }

    utterance.onstart = () => {
      if (isActive) isSpeaking.value = true
    }

    utterance.onend = () => {
      if (isActive) {
        isSpeaking.value = false
        resolve()
      }
    }

    utterance.onerror = () => {
      if (isActive) {
        isSpeaking.value = false
        resolve()
      }
    }

    window.speechSynthesis.speak(utterance)
  })
}

function stopSpeaking() {
  if (typeof window !== 'undefined' && 'speechSynthesis' in window) {
    window.speechSynthesis.cancel()
  }
  isSpeaking.value = false
}

// ============ 超时处理 ============
function startInactivityTimer() {
  clearInactivityTimer()

  if (isTestCompleted.value) {
    // 测试完成后，无操作退出
    inactivityTimerId = setTimeout(() => {
      speak('超时无操作，即将返回学习页面')
      setTimeout(() => goBack(), 2000)
    }, INACTIVITY_TIMEOUT)
  } else {
    // 非测试阶段：每8秒提醒一次，但不退出
    inactivityTimerId = setTimeout(() => {
      speak('请继续练习')
      // 继续设置定时器提醒
      startInactivityTimer()
    }, INACTIVITY_TIMEOUT)
  }
}

function clearInactivityTimer() {
  if (inactivityTimerId) {
    clearTimeout(inactivityTimerId)
    inactivityTimerId = null
  }
}

// ============ 练习流程 ============
async function playIntroduction() {
  status.value = '欢迎进入盲文键盘练习'
  canInput.value = false
  await speak('欢迎进入盲文键盘练习')
  await speak('本练习包含键盘探索和听数字测试两个阶段')

  // 开始键盘探索
  await playKeyboardIntro()
}

async function playKeyboardIntro() {
  canInput.value = false
  stopSpeaking()

  practiceMode.value = 'explore'
  exploredKeys.value = new Set()
  canInput.value = true
  setStatus('探索键盘：轻触按钮了解位置')
  await speak('这是键盘探索阶段，请按数字键1-8了解每个按键的位置')
  startInactivityTimer()
}

function nextNumber() {
  // 确保每个数字都被测试过
  const remainingNumbers = []
  for (let i = 1; i <= 8; i++) {
    if (!practicedNumbers.value.has(i)) {
      remainingNumbers.push(i)
    }
  }

  if (remainingNumbers.length > 0) {
    // 还有未测试的数字，随机选一个
    currentPracticeNumber.value = remainingNumbers[Math.floor(Math.random() * remainingNumbers.length)]
  } else {
    // 所有数字都测试过了，随机选
    currentPracticeNumber.value = Math.floor(Math.random() * 8) + 1
  }

  currentShowLetter.value = String(currentPracticeNumber.value)
  displayDots.value = [currentPracticeNumber.value]

  canInput.value = true
  setStatus(`请输入听到的数字（当前：${currentPracticeNumber.value}）`)

  const questionNum = totalAttempts.value + 1
  speak(`第${numberToChinese(questionNum)}题，请选择数字${currentPracticeNumber.value}`)
  startInactivityTimer()
}

function numberToChinese(n) {
  const map = { 1: '一', 2: '二', 3: '三', 4: '四', 5: '五', 6: '六', 7: '七', 8: '八', 9: '九', 10: '十', 11: '十一', 12: '十二', 13: '十三', 14: '十四', 15: '十五' }
  return map[n] || String(n)
}

function setStatus(text) {
  status.value = text
}

function resetInput() {
  currentInput.value = []
  displayDots.value = []
}

// 处理按8确认提交
async function handleSubmit() {
  if (currentInput.value.length === 0) {
    speak('请先输入数字')
    return
  }

  totalAttempts.value++
  const inputNum = currentInput.value[0]

  if (inputNum === currentPracticeNumber.value) {
    correctCount.value++
    practicedNumbers.value.add(currentPracticeNumber.value)
    correctNumbers.value.add(currentPracticeNumber.value)
    speak('正确')

    if (totalAttempts.value >= 15) {
      await speak('恭喜完成练习！')
      isTestCompleted.value = true
      showRepeatAsk.value = true
      repeatAskText.value = '恭喜完成练习！'
      repeatAskHint.value = '按7重新练习，按8返回'
      setStatus('练习完成')
    } else {
      setTimeout(() => nextNumber(), 1000)
    }
  } else {
    speak('错误，正确答案是' + currentPracticeNumber.value)
    setTimeout(() => nextNumber(), 1500)
  }

  startInactivityTimer()
}

// ============ 按键处理 ============
async function handleKeyDown(e) {
  const key = e.key

  if (isSpeaking.value) {
    e.preventDefault()
    return
  }

  // 重复询问界面
  if (showRepeatAsk.value) {
    if (key === '7') {
      e.preventDefault()
      // 再次探索
      showRepeatAsk.value = false
      exploredKeys.value.clear()
      keyboardExplored.value = false
      isTestCompleted.value = false
      await playKeyboardIntro()
      return
    }
    if (key === '8' || key === 'Enter') {
      e.preventDefault()
      // 开始测试
      showRepeatAsk.value = false
      practiceMode.value = 'practice'
      correctCount.value = 0
      practicedNumbers.value = new Set()
      totalAttempts.value = 0
      correctNumbers.value = new Set()
      isTestCompleted.value = false
      await speak('即将开始键盘测试')
      nextNumber()
      return
    }
    return
  }

  // 探索模式
  if (practiceMode.value === 'explore') {
    if (['1', '2', '3', '4', '5', '6', '7', '8'].includes(key)) {
      e.preventDefault()
      const n = Number(key)

      exploredKeys.value.add(n)

      let row, col
      if (n === 7) { row = 4; col = 1 }
      else if (n === 8) { row = 4; col = 2 }
      else if (n === 1) { row = 1; col = 1 }
      else if (n === 4) { row = 1; col = 2 }
      else if (n === 2) { row = 2; col = 1 }
      else if (n === 5) { row = 2; col = 2 }
      else if (n === 3) { row = 3; col = 1 }
      else if (n === 6) { row = 3; col = 2 }

      await speak(`第${numberToChinese(col)}列第${numberToChinese(row)}行，数字${n}`)

      if (exploredKeys.value.size >= 8) {
        canInput.value = false
        keyboardExplored.value = true
        await speak('键盘探索完成，按7再次探索，按8开始测试')
        showRepeatAsk.value = true
        repeatAskText.value = '键盘探索完成'
        repeatAskHint.value = '按7再次探索，按8开始测试'
        setStatus('键盘探索完成')
        startInactivityTimer()
      } else {
        startInactivityTimer()
      }
      return
    }
  }

  // 数字输入（测试模式：按1-8直接判断对错，无需清空和提交）
  if (canInput.value && ['1', '2', '3', '4', '5', '6','7','8'].includes(key)) {
    e.preventDefault()
    const n = Number(key)

    currentInput.value = [n]
    displayDots.value = [n]

    const correctAnswer = currentPracticeNumber.value
    await speak(`您选择的是数字${n}`)

    if (n === correctAnswer) {
      totalAttempts.value++
      correctCount.value++
      practicedNumbers.value.add(correctAnswer)
      correctNumbers.value.add(correctAnswer)
      speak('正确')

      if (totalAttempts.value >= 15) {
        await speak('恭喜完成练习！')
        isTestCompleted.value = true
        showRepeatAsk.value = true
        repeatAskText.value = '恭喜完成练习！'
        repeatAskHint.value = '按7重新练习，按8返回'
        setStatus('练习完成')
      } else {
        setTimeout(() => nextNumber(), 1000)
      }
    } else {
      speak(`错误，正确答案是${correctAnswer}`)
      // 错误不跳转，等待用户重新输入
    }

    startInactivityTimer()
    return
  }

  // 练习模式：按7重新播报当前数字
  if (canInput.value && practiceMode.value === 'practice' && key === '7') {
    e.preventDefault()
    await speak(`请按键盘上的数字${currentPracticeNumber.value}`)
    startInactivityTimer()
    return
  }

  // 练习模式：按8跳过当前题目
  if (canInput.value && practiceMode.value === 'practice' && key === '8') {
    e.preventDefault()
    speak('跳过')
    if (totalAttempts.value >= 15) {
      await speak('恭喜完成练习！')
      isTestCompleted.value = true
      showRepeatAsk.value = true
      repeatAskText.value = '恭喜完成练习！'
      repeatAskHint.value = '按7重新练习，按8返回'
      setStatus('练习完成')
    } else {
      setTimeout(() => nextNumber(), 1000)
    }
    startInactivityTimer()
    return
  }

}

function goBack() {
  clearInactivityTimer()
  stopSpeaking()
  router.push('/learn')
}
</script>

<style scoped>
.learn-keyboard-container {
  min-height: 100vh;
  padding: 20px;
  background: linear-gradient(135deg, #667eea 0%, #764ba2 100%);
  color: white;
  outline: none;
}

.page-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
}

.page-header h1 {
  margin: 0;
  font-size: 28px;
}

.back-btn {
  background: rgba(255,255,255,0.2);
  border: 1px solid rgba(255,255,255,0.3);
  color: white;
}

/* 三栏布局 */
.main-content {
  display: flex;
  gap: 30px;
  align-items: flex-start;
}

/* 左侧面板 - 进度 */
.left-panel {
  width: 200px;
  background: rgba(0,0,0,0.3);
  border-radius: 15px;
  padding: 20px;
}

.panel-title {
  margin: 0 0 20px 0;
  font-size: 18px;
  text-align: center;
  color: #ffd700;
}

.pending-section {
  margin-bottom: 20px;
}

.section-label {
  font-size: 14px;
  margin-bottom: 10px;
  opacity: 0.8;
}

.pending-numbers {
  display: flex;
  flex-wrap: wrap;
  gap: 8px;
}

.pending-num {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 36px;
  height: 36px;
  background: rgba(255,255,255,0.15);
  border-radius: 8px;
  font-size: 16px;
  font-weight: bold;
  transition: all 0.3s;
}

.pending-num.current {
  background: #ffd700;
  color: #333;
  transform: scale(1.1);
}

.pending-num.completed {
  background: rgba(76,175,80,0.5);
  opacity: 0.5;
}

.all-done {
  color: #4caf50;
  font-weight: bold;
}

.remaining-section {
  padding-top: 15px;
  border-top: 1px solid rgba(255,255,255,0.2);
}

.remaining-section p {
  margin: 8px 0;
  font-size: 14px;
}

.remaining-section .highlight {
  color: #ffd700;
  font-weight: bold;
  font-size: 18px;
}

/* 中间面板 */
.center-panel {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
}

.status-bar {
  width: 100%;
  background: rgba(0,0,0,0.3);
  padding: 15px 20px;
  border-radius: 10px;
  margin-bottom: 30px;
  font-size: 18px;
  text-align: center;
}

.status-label {
  opacity: 0.8;
}

.braille-display {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  padding: 40px;
  background: rgba(255,255,255,0.1);
  border-radius: 20px;
  margin-bottom: 30px;
}

.braille-letter {
  font-size: 120px;
  font-weight: bold;
  margin-bottom: 30px;
  min-height: 150px;
}

.braille-dots {
  display: grid;
  grid-template-columns: repeat(2, 60px);
  grid-template-rows: repeat(3, 60px);
  gap: 15px;
}

.dot {
  width: 60px;
  height: 60px;
  border-radius: 50%;
  background: rgba(255,255,255,0.2);
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
  transition: all 0.3s;
}

.dot.active {
  background: #ffd700;
  color: #333;
  transform: scale(1.1);
}

.input-section {
  width: 100%;
  max-width: 400px;
  background: rgba(0,0,0,0.3);
  padding: 20px;
  border-radius: 10px;
  text-align: center;
}

.input-display {
  font-size: 24px;
  margin-bottom: 15px;
}

.input-dots {
  display: inline-flex;
  gap: 10px;
}

.input-dot {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 40px;
  height: 40px;
  background: #ffd700;
  color: #333;
  border-radius: 50%;
  font-weight: bold;
  font-size: 20px;
}

.input-hint {
  opacity: 0.7;
  font-size: 16px;
  margin-top: 10px;
}

/* 右侧面板 - 键盘 */
.right-panel {
  width: 180px;
  background: rgba(0,0,0,0.3);
  border-radius: 15px;
  padding: 20px;
}

.keyboard-visual {
  display: flex;
  flex-direction: column;
  gap: 10px;
  align-items: center;
}

.keyboard-row {
  display: flex;
  gap: 10px;
}

.key {
  width: 60px;
  height: 60px;
  border-radius: 12px;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: bold;
  background: rgba(255,255,255,0.15);
  border: 2px solid rgba(255,255,255,0.2);
  transition: all 0.2s;
}

.key.active {
  background: #ffd700;
  color: #333;
  border-color: #ffd700;
  transform: scale(1.05);
  box-shadow: 0 0 15px rgba(255,215,0,0.5);
}

.key-func {
  font-size: 20px;
}

.key-hint {
  font-size: 10px;
  font-weight: normal;
  opacity: 0.7;
  margin-top: 2px;
}

/* 重复询问 */
.repeat-ask-section {
  width: 100%;
  max-width: 400px;
  background: rgba(0,0,0,0.5);
  padding: 30px;
  border-radius: 15px;
  text-align: center;
  font-size: 24px;
}

.repeat-ask-section p {
  margin: 10px 0;
}

.repeat-hint {
  color: #ffd700;
  font-size: 18px;
}
</style>
