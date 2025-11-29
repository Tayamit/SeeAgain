<script setup>
</script>

<template>
  <div class="home">
    <section class="hero">
      <h1 class="hero-title">看见 · SeeAgain</h1>
      <p class="hero-subtitle">
        为视力障碍人群打造的温暖社区。<br>
        发现友好的地点，分享你的故事，互相帮助。
      </p>
      <div class="hero-actions">
        <router-link to="/community" class="btn primary">加入社区</router-link>
        <router-link to="/locations" class="btn secondary">探索地点</router-link>
      </div>
    </section>

    <section class="features container">
      <div class="card">
        <h2 class="card-title">社区互助</h2>
        <p>在这里，您可以分享生活中的点滴，寻求帮助，或者帮助他人。无论是生活技巧还是情感交流，这里都是您的家。</p>
      </div>
      <div class="card">
        <h2 class="card-title">无障碍地图</h2>
        <p>发现身边对视力障碍友好的设施、店铺和公共场所。查看详细的语音描述和评价，出行更安心。</p>
      </div>
      <div class="card">
        <h2 class="card-title">无障碍设计</h2>
        <p>全站采用高对比度配色和读屏优化，确保每一位用户都能轻松使用。</p>
      </div>
    </section>
    
    <div class="pattern-separator" aria-hidden="true"></div>
  </div>
</template>

<style scoped>
.hero {
  text-align: center;
  padding: 60px 20px;
  background-color: #111;
  border-bottom: 4px solid var(--color-primary);
}

.hero-title {
  font-size: var(--font-size-xxl);
  color: var(--color-primary);
  margin-bottom: 20px;
  text-transform: uppercase;
  letter-spacing: 5px;
}

.hero-subtitle {
  font-size: var(--font-size-lg);
  margin-bottom: 40px;
  max-width: 800px;
  margin-left: auto;
  margin-right: auto;
}

.hero-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  flex-wrap: wrap;
}

.btn.primary {
  background-color: var(--color-primary);
  color: #000;
}

.btn.secondary {
  background-color: transparent;
  color: var(--color-primary);
  border: 4px solid var(--color-primary);
}

.btn {
  text-decoration: none;
  display: inline-block;
}

.features {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 30px;
  margin-top: 40px;
}

.pattern-separator {
  height: 50px;
  background-image: radial-gradient(circle, var(--color-primary) 20%, transparent 20%);
  background-size: 20px 20px;
  margin-top: 50px;
  opacity: 0.5;
}
</style>
