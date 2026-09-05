<script setup>
import { RouterLink } from 'vue-router'
import { Heart } from 'lucide-vue-next'
</script>

<template>
  <div>
    <section class="testimonial-section">
      <div class="quote-mark">"</div>
      <div class="testimonial-card">
        <div class="author-avatar"><Heart color="white" size="24" /></div>
        <p class="testimonial-text">
          "Wedora giúp tụi mình tiết kiệm rất nhiều thời gian, không còn lo quên việc gì trong quá trình chuẩn bị cưới nữa!"
        </p>
        <div style="display: flex; flex-direction: column; align-items: center">
          <span class="author-name">Minh & Lan</span>
          <span class="author-date">Đám cưới tháng 06/2026</span>
        </div>
      </div>
    </section>

    <section class="cta-section">
      <div class="cta-icon-wrap"><Heart style="color: rgba(212, 83, 126, 0.7)" size="64" /></div>
      <h2 class="cta-title">
        Sẵn sàng bắt đầu hành trình của bạn chưa? <span style="image-rendering: pixelated">💗</span>
      </h2>
      <RouterLink to="/register" class="btn-start" style="padding: 0 40px">
        Tạo tài khoản miễn phí ngay <span style="image-rendering: pixelated">🎉</span>
      </RouterLink>
    </section>
  </div>
</template>
