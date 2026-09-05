<script setup>
import { RouterLink } from 'vue-router'
import { Sparkles } from 'lucide-vue-next'
</script>

<template>
  <section class="hero-section">
    <div class="decor-icon decor-1">✿</div>
    <div class="decor-icon decor-2">♥</div>
    <div class="decor-icon decor-3">✦</div>

    <div class="hero-container">
      <div class="intro-hero-content">
        <div class="hero-badge"><Sparkles size="12" /> Được tin dùng bởi các cặp đôi Việt Nam</div>
        <h1 class="hero-title">
          Lên kế hoạch cưới cùng nhau, dễ dàng hơn bao giờ hết
          <span style="image-rendering: pixelated">💗</span>
        </h1>
        <p class="hero-desc">
          Từ checklist, ngân sách, khách mời đến thiệp cưới online — Wedora đồng hành cùng bạn
          trong từng bước chuẩn bị cho ngày trọng đại.
        </p>

        <div class="hero-actions">
          <RouterLink to="/register" class="btn-start">
            Bắt đầu miễn phí <span style="image-rendering: pixelated">🎉</span>
          </RouterLink>
          <button class="btn-demo">Xem demo</button>
        </div>
        <p class="hero-note">
          <span style="color: #80cbc4">✓</span> Miễn phí sử dụng · Không cần thẻ tín dụng
        </p>
      </div>

      <div class="intro-hero-visual">
        <div class="visual-box">
          <div class="visual-bg-pattern"></div>
          <div style="position: relative; z-index: 10; text-align: center; display: flex; justify-content: center;">
            <img
              src="/src/assets/images/backgrounds/background.jpg"
              alt="Background"
              class="hero-chibi-img"
            />
          </div>
        </div>
      </div>
    </div>
  </section>
</template>
