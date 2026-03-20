import request from './request'

export function getCategoryList() {
  return request({
    url: '/category/list',
    method: 'get'
  })
}

export function createQuestion(data) {
  return request({
    url: '/qa/question/create',
    method: 'post',
    data
  })
}

export function getQuestionList(params) {
  return request({
    url: '/qa/question/list',
    method: 'get',
    params
  })
}

export function getQuestionDetail(questionId) {
  return request({
    url: '/qa/question/detail',
    method: 'get',
    params: { questionId }
  })
}

export function createAnswer(data) {
  return request({
    url: '/qa/answer/create',
    method: 'post',
    data
  })
}

export function getAnswerList(questionId) {
  return request({
    url: '/qa/answer/list',
    method: 'get',
    params: { questionId }
  })
}

export function likeQuestion(questionId, userId) {
  return request({
    url: '/qa/question/like',
    method: 'post',
    params: { questionId, userId }
  })
}

export function likeAnswer(answerId, userId) {
  return request({
    url: '/qa/answer/like',
    method: 'post',
    params: { answerId, userId }
  })
}

export function acceptAnswer(answerId, questionAuthorId) {
  return request({
    url: '/qa/answer/accept',
    method: 'post',
    params: { answerId, questionAuthorId }
  })
}

export function collectQuestion(questionId, userId) {
  return request({
    url: '/qa/question/collect',
    method: 'post',
    params: { questionId, userId }
  })
}

export function uncollectQuestion(questionId, userId) {
  return request({
    url: '/qa/question/uncollect',
    method: 'post',
    params: { questionId, userId }
  })
}

export function checkQuestionCollected(questionId, userId) {
  return request({
    url: '/qa/question/isCollected',
    method: 'get',
    params: { questionId, userId }
  })
}

export function checkQuestionLiked(questionId, userId) {
  return request({
    url: '/qa/question/isLiked',
    method: 'get',
    params: { questionId, userId }
  })
}
