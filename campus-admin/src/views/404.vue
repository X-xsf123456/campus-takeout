<template>
  <div class="not-found">
    <div class="code">404</div>
    <h2>页面走丢了</h2>
    <p class="muted">你访问的页面不存在，可能已被移除或地址输入有误。</p>
    <el-button type="primary" @click="$router.replace('/')">返回首页</el-button>
  </div>
</template>

<style scoped>
.not-found {
  min-height: 100vh;
  display: grid;
  place-content: center;
  justify-items: center;
  gap: 10px;
  background: radial-gradient(circle at 50% 0%, #e8f5ee, transparent 60%), var(--bg);
  text-align: center;
}
.code {
  font-size: 96px;
  font-weight: 900;
  letter-spacing: 4px;
  background: linear-gradient(135deg, #2f9e6e, #b7e6ce);
  -webkit-background-clip: text;
  background-clip: text;
  color: transparent;
}
h2 {
  margin: 0;
}
</style>
