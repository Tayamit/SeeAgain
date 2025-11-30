import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
    // 默认未登录，改为 true 可模拟登录后状态
    const isLoggedIn = ref(false)
    const userInfo = ref({
        userId: 1, // 用户ID
        username: 'Mockplus',
        avatar: 'https://cube.elemecdn.com/0/88/03b0d39583f48206768a7534e55bcpng.png',
        email: '1810000000'
    })

    function login(user) { 
        isLoggedIn.value = true
        if (user) {
            userInfo.value = { ...userInfo.value, ...user }
        }
    }
    function logout() { 
        isLoggedIn.value = false 
        userInfo.value = {
            userId: null,
            username: '',
            avatar: '',
            email: ''
        }
    }

    return { isLoggedIn, userInfo, login, logout }
})