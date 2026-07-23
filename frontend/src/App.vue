<script setup lang="ts">
/**
 * 根布局：顶栏导航 + 路由页面出口
 */
</script>

<template>
  <div class="app-shell">
    <header class="app-header">
      <div class="brand">天气助手</div>
      <nav class="nav">
        <router-link to="/">首页</router-link>
      </nav>
    </header>
    <main>
      <router-view />
    </main>
  </div>
</template>

<style scoped>
.app-shell {
  min-height: 100vh;
}

.app-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  height: 52px;
  padding: 0 20px;
  background: #0f172a;
  color: #f8fafc;
}

.brand {
  font-weight: 600;
  letter-spacing: 0.02em;
}

.nav a {
  color: #cbd5e1;
  font-size: 14px;
}

.nav a.router-link-active {
  color: #fff;
}
</style>
