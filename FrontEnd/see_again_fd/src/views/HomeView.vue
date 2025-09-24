<template>
  <div class="home">
    你好，点我发送Http请求
  </div>
  <button @click="sendRequest">发送请求</button>
</template>

<script>
import axios from 'axios';

export default {
  name: 'HomeView',
  methods: { 
    sendRequest() {
      const params = {
        username: "admin",
        password: "123456",
      };
      axios.get("http://47.122.120.169:8080/login", {
        params
      })
      .then(response => {
        console.log('请求成功:', response.data);
      })
      .catch(error => {
        console.error('请求失败:', error);
      });
    }
  }
}
</script>