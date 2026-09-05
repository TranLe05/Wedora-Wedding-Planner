<script setup>
import { RouterLink } from 'vue-router'
</script>

<template>
  <nav class="landing-nav">
    <RouterLink to="/" class="nav-brand">
      <img src="/src/assets/images/logo/ring-1.png" alt="Background" class="nav-logo-circle" />
      <span class="nav-title">Wedora</span>
    </RouterLink>

    <div class="nav-links">
      <a href="#features">Tính năng</a>
      <a href="#how-it-works">Cách hoạt động</a>
    </div>

    <div class="nav-actions">
      <RouterLink to="/login" class="btn-login">Đăng nhập</RouterLink>
      <RouterLink to="/register" class="btn-register">Đăng ký miễn phí</RouterLink>
    </div>
  </nav>
</template>
