<script setup>
import { Instagram, Facebook, MessageCircle } from 'lucide-vue-next'
</script>

<template>
  <footer class="footer-section">
    <div class="footer-grid">
      <div class="footer-col">
        <div class="footer-brand">
          <div class="nav-logo-circle" style="width: 24px; height: 24px; border-color: white">
            <div class="nav-logo-inner" style="width: 6px; height: 6px"></div>
          </div>
          <span style="font-weight: 700; font-size: 18px">Wedora</span>
        </div>
        <p style="font-size: 13px; color: rgba(251, 234, 240, 0.8)">
          Đồng hành cùng bạn đến ngày trọng đại <span style="image-rendering: pixelated">🌸</span>
        </p>
      </div>

      <div class="footer-col">
        <h4>Sản phẩm</h4>
        <a href="#features">Tính năng</a>
        <a href="#">Bảng giá</a>
        <a href="#">Demo</a>
      </div>

      <div class="footer-col">
        <h4>Công ty</h4>
        <a href="#about">Về chúng tôi</a>
        <a href="#contact">Liên hệ</a>
        <a href="#">Blog</a>
      </div>

      <div class="footer-col">
        <h4>Kết nối</h4>
        <div class="social-links">
          <a href="#"><Facebook size="18" /></a>
          <a href="#"><Instagram size="18" /></a>
          <a href="#"><MessageCircle size="18" /></a>
        </div>
      </div>
    </div>

    <div class="footer-bottom">
      <p>
        © 2026 Wedora. Made with
        <span style="color: #d4537e; image-rendering: pixelated">💗</span> for couples in love.
      </p>
    </div>
  </footer>
</template>
