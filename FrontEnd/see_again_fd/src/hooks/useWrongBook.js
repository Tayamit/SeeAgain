/**
 * 错题本管理系统 (useWrongBook.js)
 * 
 * 统一管理所有学习模块的错题数据
 * 使用 localStorage 持久化存储
 * 
 * 数据结构：
 * {
 *   id: string,           // 唯一标识符
 *   type: string,         // 'alphabet' | 'number' | 'chinese' | 'tone'
 *   question: string,     // 题目标识（如字母 A、数字 5、声调名称等）
 *   braillePattern: number[], // 正确盲文点位
 *   userAnswer: number[], // 用户错误输入的点位
 *   errorCount: number,   // 累计错误次数
 *   correctCount: number, // 连续正确次数（用于判断是否掌握）
 *   level: number,       // 艾宾浩斯阶段 0-5
 *   lastReviewTime: number, // 上次复习时间戳
 *   nextReviewTime: number, // 下次复习时间戳
 *   createdAt: number,    // 加入错题本的时间戳
 *   moduleName: string,   // 模块名称（用于显示）
 *   hint: string,         // 提示信息（如"字母A"）
 * }
 */

import { ref, computed } from 'vue'

const STORAGE_KEY = 'see_again_wrong_book'

// 响应式错题列表
const wrongQuestions = ref([])

// 是否已初始化
let isInitialized = false

/**
 * 从 localStorage 加载错题数据
 */
function loadFromStorage() {
  if (typeof window === 'undefined') return
  
  try {
    const saved = localStorage.getItem(STORAGE_KEY)
    if (saved) {
      const parsed = JSON.parse(saved)
      wrongQuestions.value = Array.isArray(parsed) ? parsed : []
    }
  } catch (e) {
    console.error('加载错题本失败:', e)
    wrongQuestions.value = []
  }
  isInitialized = true
}

/**
 * 保存错题数据到 localStorage
 */
function saveToStorage() {
  if (typeof window === 'undefined') return
  
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(wrongQuestions.value))
  } catch (e) {
    console.error('保存错题本失败:', e)
  }
}

/**
 * 生成唯一 ID
 */
function generateId() {
  return `wrong_${Date.now()}_${Math.random().toString(36).substring(2, 9)}`
}

/**
 * 数组打乱函数
 */
function shuffleArray(arr) {
  const a = [...arr]
  for (let i = a.length - 1; i > 0; i--) {
    const j = Math.floor(Math.random() * (i + 1));
    [a[i], a[j]] = [a[j], a[i]]
  }
  return a
}

// ==================== 题库数据 ====================

// 英文字母盲文点阵
const ALPHABET_BRAILLE = {
  A: [1], B: [1, 2], C: [1, 4], D: [1, 4, 5], E: [1, 5],
  F: [1, 2, 4], G: [1, 2, 4, 5], H: [1, 2, 5], I: [2, 4], J: [2, 4, 5],
  K: [1, 3], L: [1, 2, 3], M: [1, 3, 4], N: [1, 3, 4, 5], O: [1, 3, 5],
  P: [1, 2, 3, 4], Q: [1, 2, 3, 4, 5], R: [1, 2, 3, 5], S: [2, 3, 4], T: [2, 3, 4, 5],
  U: [1, 3, 6], V: [1, 2, 3, 6], W: [2, 4, 5, 6], X: [1, 3, 4, 6], Y: [1, 3, 4, 5, 6],
  Z: [1, 3, 5, 6]
}

// 数字盲文点阵（包含数字符号）
const NUMBER_BRAILLE = {
  '0': [3, 4, 5, 6, 2, 4, 5],
  '1': [3, 4, 5, 6, 1],
  '2': [3, 4, 5, 6, 1, 2],
  '3': [3, 4, 5, 6, 1, 4],
  '4': [3, 4, 5, 6, 1, 4, 5],
  '5': [3, 4, 5, 6, 1, 5],
  '6': [3, 4, 5, 6, 1, 2, 4],
  '7': [3, 4, 5, 6, 1, 2, 4, 5],
  '8': [3, 4, 5, 6, 1, 2, 5],
  '9': [3, 4, 5, 6, 2, 4]
}

// 声调盲文点阵
const TONE_BRAILLE = {
  '第一声': [4],
  '第二声': [4, 5],
  '第三声': [4, 6],
  '第四声': [5],
  '轻声': []
}

// 汉语盲文（声母韵母）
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
  'ong': [2, 3, 5, 6]
}

// ==================== 题库生成方法 ====================

/**
 * 获取所有题库题目（用于综合测试）
 */
function getAllQuestions() {
  const questions = []

  // 英文字母
  Object.entries(ALPHABET_BRAILLE).forEach(([letter, pattern]) => {
    questions.push({
      id: `alphabet_${letter}`,
      type: 'alphabet',
      question: letter,
      braillePattern: pattern,
      hint: `字母 ${letter}`,
      moduleName: '英文字母'
    })
  })

  // 数字
  Object.entries(NUMBER_BRAILLE).forEach(([num, pattern]) => {
    questions.push({
      id: `number_${num}`,
      type: 'number',
      question: num,
      braillePattern: pattern,
      hint: `数字 ${num}`,
      moduleName: '数字盲文'
    })
  })

  // 声调
  Object.entries(TONE_BRAILLE).forEach(([tone, pattern]) => {
    questions.push({
      id: `tone_${tone}`,
      type: 'tone',
      question: tone,
      braillePattern: pattern,
      hint: `声调 ${tone}`,
      moduleName: '声调盲文'
    })
  })

  // 汉语盲文 - 声母
  Object.entries(CHINESE_INITIALS).forEach(([initial, pattern]) => {
    questions.push({
      id: `chinese_s_${initial}`,
      type: 'chinese',
      question: initial,
      braillePattern: pattern,
      hint: `声母 ${initial}`,
      moduleName: '汉语盲文'
    })
  })

  // 汉语盲文 - 韵母（选取常用的）
  const commonFinals = ['a', 'o', 'e', 'i', 'u', 'ai', 'ei', 'ao', 'ou', 'an', 'en', 'ang', 'eng']
  commonFinals.forEach(final => {
    if (CHINESE_FINALS[final]) {
      questions.push({
        id: `chinese_f_${final}`,
        type: 'chinese',
        question: final,
        braillePattern: CHINESE_FINALS[final],
        hint: `韵母 ${final}`,
        moduleName: '汉语盲文'
      })
    }
  })

  return questions
}

/**
 * 生成综合测试题目（随机抽取）
 * @param {number} count - 题目数量
 */
function generateComprehensiveTest(count = 20) {
  const allQuestions = getAllQuestions()
  const shuffled = shuffleArray(allQuestions)
  return shuffled.slice(0, Math.min(count, shuffled.length))
}

/**
 * 生成指定模块的测试题目
 * @param {string} type - 模块类型
 * @param {number} count - 题目数量
 */
function generateModuleTest(type, count = 15) {
  const allQuestions = getAllQuestions().filter(q => q.type === type)
  const shuffled = shuffleArray(allQuestions)
  return shuffled.slice(0, Math.min(count, shuffled.length))
}

/**
 * 获取题库统计信息
 */
function getQuestionBankStats() {
  const allQuestions = getAllQuestions()
  const stats = {
    total: allQuestions.length,
    alphabet: allQuestions.filter(q => q.type === 'alphabet').length,
    number: allQuestions.filter(q => q.type === 'number').length,
    tone: allQuestions.filter(q => q.type === 'tone').length,
    chinese: allQuestions.filter(q => q.type === 'chinese').length
  }
  return stats
}

/**
 * 获取模块名称的中文显示
 */
function getModuleDisplayName(type) {
  const nameMap = {
    'alphabet': '英文字母',
    'number': '数字盲文',
    'chinese': '汉语盲文',
    'tone': '声调盲文'
  }
  return nameMap[type] || type
}

/**
 * 添加错题（如果已存在则更新）
 * @param {Object} wrongData - 错题数据
 * @param {string} wrongData.type - 模块类型
 * @param {string} wrongData.question - 题目标识
 * @param {number[]} wrongData.braillePattern - 正确盲文点位
 * @param {number[]} wrongData.userAnswer - 用户错误答案
 * @param {string} wrongData.hint - 提示信息
 */
function addWrongQuestion({ type, question, braillePattern, userAnswer, hint }) {
  // 确保已初始化
  if (!isInitialized) {
    loadFromStorage()
  }

  const now = Date.now()
  
  // 检查是否已存在相同的错题
  const existingIndex = wrongQuestions.value.findIndex(
    item => item.type === type && item.question === question
  )

  if (existingIndex !== -1) {
    // 已存在：更新错误次数和用户答案
    const existing = wrongQuestions.value[existingIndex]
    existing.userAnswer = userAnswer
    existing.errorCount += 1
    existing.correctCount = 0 // 答错后重置连续正确次数
    existing.level = 0 // 答错后回到 level 0
    existing.lastReviewTime = now
    existing.nextReviewTime = calculateNextReviewTime(0)
  } else {
    // 新错题
    const newWrong = {
      id: generateId(),
      type,
      question,
      braillePattern,
      userAnswer,
      errorCount: 1,
      correctCount: 0,
      level: 0,
      lastReviewTime: now,
      nextReviewTime: calculateNextReviewTime(0),
      createdAt: now,
      moduleName: getModuleDisplayName(type),
      hint: hint || question
    }
    wrongQuestions.value.push(newWrong)
  }

  saveToStorage()
}

/**
 * 根据艾宾浩斯阶段计算下次复习时间
 * @param {number} level - 当前阶段 (0-5)
 * @returns {number} 下次复习的时间戳
 */
function calculateNextReviewTime(level) {
  const now = Date.now()
  const intervals = {
    0: 0,           // 立即复习
    1: 5 * 60 * 1000,      // 5分钟
    2: 30 * 60 * 1000,     // 30分钟
    3: 12 * 60 * 60 * 1000, // 12小时
    4: 24 * 60 * 60 * 1000, // 1天
    5: 3 * 24 * 60 * 60 * 1000 // 3天
  }
  const interval = intervals[level] || 0
  return now + interval
}

/**
 * 更新复习结果（答对或答错后调用）
 * @param {string} id - 错题 ID
 * @param {boolean} isCorrect - 是否答对
 */
function updateReviewResult(id, isCorrect) {
  const question = wrongQuestions.value.find(item => item.id === id)
  if (!question) return

  const now = Date.now()

  if (isCorrect) {
    question.correctCount += 1
    
    // 连续答对2次才升级（确保真正掌握）
    if (question.correctCount >= 2) {
      question.level = Math.min(question.level + 1, 5)
      question.correctCount = 0 // 重置连续正确计数
    }
  } else {
    question.errorCount += 1
    question.level = 0
    question.correctCount = 0
  }

  question.lastReviewTime = now
  question.nextReviewTime = calculateNextReviewTime(question.level)
  saveToStorage()
}

/**
 * 获取所有需要复习的题目（当前时间 >= 下次复习时间）
 * 按优先级排序：level 低的先复习，errorCount 高的先复习
 */
function getReviewableQuestions() {
  const now = Date.now()
  
  return wrongQuestions.value
    .filter(item => now >= item.nextReviewTime)
    .sort((a, b) => {
      // 首先按 level 排序（level 低的优先）
      if (a.level !== b.level) {
        return a.level - b.level
      }
      // 然后按错误次数排序（错误次数多的优先）
      return b.errorCount - a.errorCount
    })
}

/**
 * 获取复习统计信息
 */
function getStats() {
  const now = Date.now()
  
  const total = wrongQuestions.value.length
  const needReview = wrongQuestions.value.filter(item => now >= item.nextReviewTime).length
  const mastered = wrongQuestions.value.filter(item => item.level >= 4).length // level >= 4 视为已掌握
  const learning = total - mastered
  
  return {
    total,
    needReview,
    mastered,
    learning,
    masteryRate: total > 0 ? Math.round((mastered / total) * 100) : 100
  }
}

/**
 * 获取所有错题（按模块分组）
 */
function getQuestionsByModule() {
  const grouped = {
    alphabet: [],
    number: [],
    chinese: [],
    tone: []
  }
  
  wrongQuestions.value.forEach(item => {
    if (grouped[item.type]) {
      grouped[item.type].push(item)
    }
  })
  
  return grouped
}

/**
 * 删除错题（从错题本中移除）
 * @param {string} id - 错题 ID
 */
function removeWrongQuestion(id) {
  const index = wrongQuestions.value.findIndex(item => item.id === id)
  if (index !== -1) {
    wrongQuestions.value.splice(index, 1)
    saveToStorage()
  }
}

/**
 * 清空指定模块的所有错题
 * @param {string} type - 模块类型
 */
function clearModuleQuestions(type) {
  wrongQuestions.value = wrongQuestions.value.filter(item => item.type !== type)
  saveToStorage()
}

/**
 * 清空所有错题
 */
function clearAllQuestions() {
  wrongQuestions.value = []
  saveToStorage()
}

/**
 * 获取某个题目的信息
 * @param {string} type - 模块类型
 * @param {string} question - 题目标识
 */
function getQuestion(type, question) {
  return wrongQuestions.value.find(
    item => item.type === type && item.question === question
  )
}

// 初始化
loadFromStorage()

export function useWrongBook() {
  return {
    wrongQuestions,
    addWrongQuestion,
    updateReviewResult,
    getReviewableQuestions,
    getStats,
    getQuestionsByModule,
    removeWrongQuestion,
    clearModuleQuestions,
    clearAllQuestions,
    getQuestion,
    calculateNextReviewTime,
    // 题库相关
    getAllQuestions,
    generateComprehensiveTest,
    generateModuleTest,
    getQuestionBankStats,
    // 题库数据（供其他模块使用）
    ALPHABET_BRAILLE,
    NUMBER_BRAILLE,
    TONE_BRAILLE,
    CHINESE_INITIALS,
    CHINESE_FINALS
  }
}
