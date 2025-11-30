<template>
  <div class="home">
    <!-- Hero Section -->
    <div class="hero">
      <div class="hero-content">
        <h1>这是一个在线盲文学习和交流平台</h1>
        <p>创造盲文学习新方式，为每一个对盲文感到好奇的人提供低成本的学习机会</p>
        <el-button type="success" size="large" class="hero-btn" @click="$router.push('/login')">注册登录</el-button>
        <p class="sub-text">为大众和视障人士提供交流平台，促进相互了解</p>
      </div>
    </div>

    <!-- Feature Cards -->
    <div class="features">
      <el-row :gutter="40" justify="center">
        <el-col :span="8">
          <div class="card" @click="$router.push('/qa')">
            <el-icon class="icon" color="#009688"><ChatDotSquare /></el-icon>
            <div class="info">
              <h3>问答</h3>
              <p>提出问题并向他人学习</p>
            </div>
          </div>
        </el-col>
        <el-col :span="8">
          <div class="card">
            <el-icon class="icon" color="#009688"><Reading /></el-icon>
            <div class="info">
              <h3>学习</h3>
              <p>通过各种方式学习盲文</p>
            </div>
          </div>
        </el-col>
      </el-row>
    </div>
  </div>
</template>

<style scoped lang="scss">
.hero {
  background-color: #0f3d35; /* 模拟截图中的深绿色背景 */
  background-image: linear-gradient(rgba(15, 61, 53, 0.9), rgba(15, 61, 53, 0.9));
  /* 这里可以使用截图中的背景图作为 background-image */
  height: 400px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  text-align: center;

  h1 { font-size: 36px; margin-bottom: 20px; }
  p { font-size: 16px; opacity: 0.8; margin-bottom: 30px; }
  .hero-btn { background-color: #009688; border: none; padding: 12px 40px; }
  .sub-text { margin-top: 40px; font-size: 14px; opacity: 0.6; }
}

.features {
  margin-top: -50px; /* 卡片上浮效果 */
  padding-bottom: 50px;

  .card {
    background: #fff;
    padding: 30px;
    border-radius: 8px;
    display: flex;
    align-items: center;
    gap: 20px;
    box-shadow: 0 4px 12px rgba(0,0,0,0.1);
    cursor: pointer;
    transition: transform 0.2s;

    &:hover { transform: translateY(-5px); }
    .icon { font-size: 40px; }
    h3 { margin: 0 0 5px 0; color: #333; }
    p { margin: 0; color: #999; font-size: 14px; }
  }
}
</style>