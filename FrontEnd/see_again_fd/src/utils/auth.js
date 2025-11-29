// 用户认证工具函数

export function getToken() {
  return localStorage.getItem('token')
}

export function setToken(token) {
  localStorage.setItem('token', token)
}

export function removeToken() {
  localStorage.removeItem('token')
}

export function getUserInfo() {
  const userInfo = localStorage.getItem('userInfo')
  return userInfo ? JSON.parse(userInfo) : null
}

export function setUserInfo(userInfo) {
  localStorage.setItem('userInfo', JSON.stringify(userInfo))
}

export function removeUserInfo() {
  localStorage.removeItem('userInfo')
  localStorage.removeItem('userId')
}

export function isLoggedIn() {
  return !!getToken()
}

export function logout() {
  removeToken()
  removeUserInfo()
}
