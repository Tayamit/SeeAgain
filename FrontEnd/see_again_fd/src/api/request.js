import axios from 'axios'

const request = axios.create({
  baseURL: '/api', // Proxy will be set in vite.config.js
  timeout: 30000
})

// Request interceptor
request.interceptors.request.use(config => {
  // Add token if available
  const token = localStorage.getItem('token')
  if (token) {
    // Backend user interceptor expects 'authentication' header (from application.yml: user-token-name)
    config.headers['authentication'] = token
  }
  return config
}, error => {
  return Promise.reject(error)
})

// Response interceptor
request.interceptors.response.use(response => {
  const res = response.data
  // Backend returns code: 1 for success, code: 0 for error
  if (res.code === 1) {
    return res.data
  } else {
    // Handle error
    console.error(res.msg || 'Error')
    return Promise.reject(new Error(res.msg || 'Error'))
  }
}, error => {
  console.error('Request Error:', error)
  return Promise.reject(error)
})

export default request
