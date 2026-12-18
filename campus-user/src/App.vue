<template>
  <div class="app-shell">
    <router-view v-slot="{ Component }">
      <transition name="page" mode="out-in">
        <component :is="Component" />
      </transition>
    </router-view>
  </div>
</template>

<style>
.app-shell {
  width: 100%;
  max-width: 480px;
  min-height: 100vh;
  margin: 0 auto;
  background: #f5f7f6;
  position: relative;
  overflow-x: hidden;
  box-shadow: 0 0 40px rgba(23, 60, 45, 0.08);
}
</style>
