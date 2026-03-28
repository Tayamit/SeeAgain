/**
 * 艾宾浩斯遗忘曲线复习算法 (useEbbinghaus.js)
 * 
 * 基于艾宾浩斯遗忘曲线理论，智能安排复习时间间隔
 * 
 * 复习间隔规则（简化版）：
 * - level 0 → 立即复习（刚加入或答错）
 * - level 1 → 5分钟后
 * - level 2 → 30分钟后
 * - level 3 → 12小时后
 * - level 4 → 1天后
 * - level 5 → 3天后
 * - level 6+ → 7天后（最高级别，永不遗忘）
 * 
 * 答题规则：
 * - 答对 → level +1（间隔时间增加）
 * - 答错 → level = 0（重新开始）
 * - 连续答对2次 → 才升级（确保真正掌握）
 */

import { ref, computed } from 'vue'

/**
 * 艾宾浩斯复习间隔配置（毫秒）
 */
export const REVIEW_INTERVALS = {
  0: 0,                  // 立即复习
  1: 5 * 60 * 1000,      // 5分钟
  2: 30 * 60 * 1000,     // 30分钟
  3: 12 * 60 * 60 * 1000, // 12小时
  4: 24 * 60 * 60 * 1000, // 1天
  5: 3 * 24 * 60 * 60 * 1000, // 3天
  6: 7 * 24 * 60 * 60 * 1000  // 7天（最高级）
}

/**
 * 艾宾浩斯阶段描述
 */
export const LEVEL_DESCRIPTIONS = {
  0: '初次学习/遗忘点',
  1: '5分钟后复习',
  2: '30分钟后复习',
  3: '12小时后复习',
  4: '1天后复习',
  5: '3天后复习',
  6: '已掌握（7天复习）'
}

/**
 * 将毫秒转换为可读时间字符串
 */
function formatInterval(ms) {
  if (ms === 0) return '立即'
  
  const minutes = Math.floor(ms / (60 * 1000))
  const hours = Math.floor(ms / (60 * 60 * 1000))
  const days = Math.floor(ms / (24 * 60 * 60 * 1000))
  
  if (days > 0) return `${days}天`
  if (hours > 0) return `${hours}小时`
  if (minutes > 0) return `${minutes}分钟`
  return `${Math.floor(ms / 1000)}秒`
}

/**
 * 计算下次复习时间
 * @param {number} level - 当前阶段 (0-6)
 * @returns {number} 下次复习的时间戳
 */
export function calculateNextReviewTime(level) {
  const now = Date.now()
  const interval = REVIEW_INTERVALS[level] || REVIEW_INTERVALS[6]
  return now + interval
}

/**
 * 计算距离下次复习的剩余时间
 * @param {number} nextReviewTime - 下次复习时间戳
 * @returns {string} 剩余时间可读字符串
 */
export function getTimeUntilReview(nextReviewTime) {
  const now = Date.now()
  const diff = nextReviewTime - now
  
  if (diff <= 0) return '现在可以复习'
  
  const minutes = Math.floor(diff / (60 * 1000))
  const hours = Math.floor(diff / (60 * 60 * 1000))
  const days = Math.floor(diff / (24 * 60 * 60 * 1000))
  
  if (days > 0) return `${days}天${hours % 24}小时后`
  if (hours > 0) return `${hours}小时${minutes % 60}分钟后`
  return `${minutes}分钟后`
}

/**
 * 获取当前复习阶段信息
 * @param {number} level - 当前阶段
 */
export function getLevelInfo(level) {
  return {
    level,
    description: LEVEL_DESCRIPTIONS[level] || LEVEL_DESCRIPTIONS[6],
    interval: REVIEW_INTERVALS[level] || REVIEW_INTERVALS[6],
    intervalText: formatInterval(REVIEW_INTERVALS[level] || REVIEW_INTERVALS[6])
  }
}

/**
 * 判断题目是否需要立即复习
 * @param {Object} question - 错题对象
 */
export function needsReview(question) {
  if (!question) return false
  return Date.now() >= question.nextReviewTime
}

/**
 * 获取复习优先级
 * @param {Object} question - 错题对象
 * @returns {number} 优先级数值（越小越高）
 */
export function getReviewPriority(question) {
  if (!question) return 999
  
  // 优先级计算：
  // 1. 首先看是否到期（到期优先）
  // 2. level 越低越优先（知识越不牢固）
  // 3. 错误次数越多越优先
  // 4. 创建时间越早越优先
  
  const isDue = Date.now() >= question.nextReviewTime
  const basePriority = isDue ? 0 : 1000 // 到期的题目优先级更高
  
  const levelWeight = question.level * 10
  const errorWeight = question.errorCount * 5
  const ageWeight = Math.floor((Date.now() - question.createdAt) / (60 * 1000)) // 分钟
  
  return basePriority + levelWeight + errorWeight + (ageWeight / 100)
}

/**
 * 排序复习题目列表
 * @param {Array} questions - 题目列表
 * @returns {Array} 排序后的题目列表
 */
export function sortReviewQuestions(questions) {
  return [...questions].sort((a, b) => {
    return getReviewPriority(a) - getReviewPriority(b)
  })
}

/**
 * 创建艾宾浩斯复习 Hook
 */
export function useEbbinghaus() {
  const currentLevel = ref(0)
  const consecutiveCorrect = ref(0)
  
  /**
   * 处理答题结果
   * @param {boolean} isCorrect - 是否答对
   * @param {number} currentLevel - 当前 level
   * @returns {Object} 更新后的结果 { newLevel, nextReviewTime, intervalText }
   */
  function handleAnswer(isCorrect, level = 0) {
    if (isCorrect) {
      consecutiveCorrect.value += 1
      
      // 连续答对2次才升级
      if (consecutiveCorrect.value >= 2) {
        const newLevel = Math.min(level + 1, 6)
        consecutiveCorrect.value = 0
        currentLevel.value = newLevel
        
        return {
          newLevel,
          nextReviewTime: calculateNextReviewTime(newLevel),
          intervalText: formatInterval(REVIEW_INTERVALS[newLevel]),
          leveledUp: true
        }
      }
      
      // 没达到升级条件，保持当前 level
      return {
        newLevel: level,
        nextReviewTime: calculateNextReviewTime(level),
        intervalText: formatInterval(REVIEW_INTERVALS[level]),
        leveledUp: false,
        needOneMoreCorrect: true,
        consecutiveCorrect: consecutiveCorrect.value
      }
    } else {
      // 答错，重置
      consecutiveCorrect.value = 0
      currentLevel.value = 0
      
      return {
        newLevel: 0,
        nextReviewTime: calculateNextReviewTime(0),
        intervalText: '立即复习',
        leveledUp: false,
        reset: true
      }
    }
  }
  
  /**
   * 重置连续正确计数
   */
  function resetConsecutiveCorrect() {
    consecutiveCorrect.value = 0
  }
  
  /**
   * 获取复习进度描述
   * @param {number} level - 当前 level
   * @param {number} correctCount - 连续正确次数
   */
  function getProgressDescription(level, correctCount) {
    if (correctCount === 0) {
      return `当前阶段: ${LEVEL_DESCRIPTIONS[level]}`
    }
    return `再答对1次将升级到 ${LEVEL_DESCRIPTIONS[Math.min(level + 1, 6)]}`
  }
  
  return {
    currentLevel,
    consecutiveCorrect,
    handleAnswer,
    resetConsecutiveCorrect,
    getProgressDescription,
    calculateNextReviewTime,
    getTimeUntilReview,
    getLevelInfo,
    needsReview,
    getReviewPriority,
    sortReviewQuestions,
    REVIEW_INTERVALS,
    LEVEL_DESCRIPTIONS
  }
}
