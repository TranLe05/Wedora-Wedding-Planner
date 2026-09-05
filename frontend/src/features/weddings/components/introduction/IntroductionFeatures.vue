<script setup>
import { ClipboardList, Wallet, Users, Mail, Sparkles, Handshake } from 'lucide-vue-next'
</script>

<template>
  <section id="features" class="features-section">
    <div class="section-header">
      <h2 class="intro-section-title">
        Mọi thứ bạn cần để chuẩn bị đám cưới <span style="image-rendering: pixelated">🌸</span>
      </h2>
      <p class="section-subtitle">Một nền tảng, đầy đủ công cụ</p>
    </div>

    <div class="features-grid">
      <div class="feature-card">
        <div class="feature-icon-wrap" style="background-color: #fbeaf0; color: #d4537e">
          <ClipboardList size="28" />
        </div>
        <h3>Checklist thông minh</h3>
        <p>Theo dõi từng việc cần làm, chia theo danh mục, không bỏ sót điều gì.</p>
      </div>
      <div class="feature-card">
        <div class="feature-icon-wrap" style="background-color: #fff3e0; color: #f6c85f">
          <Wallet size="28" />
        </div>
        <h3>Quản lý ngân sách</h3>
        <p>Theo dõi chi tiêu, so sánh dự kiến và thực tế theo từng hạng mục rõ ràng.</p>
      </div>
      <div class="feature-card">
        <div class="feature-icon-wrap" style="background-color: #e0f2f1; color: #80cbc4">
          <Users size="28" />
        </div>
        <h3>Quản lý khách mời</h3>
        <p>Import/Export danh sách khách mời, sắp xếp sơ đồ bàn tiệc dễ dàng.</p>
      </div>
      <div class="feature-card">
        <div class="feature-icon-wrap" style="background-color: #ede7f6; color: #9b4b66">
          <Mail size="28" />
        </div>
        <h3>Thiệp cưới online</h3>
        <p>Tự thiết kế thiệp theo sở thích, chia sẻ bằng link chỉ trong vài phút.</p>
      </div>
      <div class="feature-card">
        <div class="feature-icon-wrap" style="background-color: #e3f2fd; color: #42a5f5">
          <Sparkles size="28" />
        </div>
        <h3>Trợ lý AI 24/7</h3>
        <p>Hỏi đáp về ngân sách, lịch trình, phong cách cưới — AI luôn sẵn sàng hỗ trợ.</p>
      </div>
      <div class="feature-card">
        <div class="feature-icon-wrap" style="background-color: #fbeaf0; color: #d4537e">
          <Handshake size="28" />
        </div>
        <h3>Đồng hành cùng mọi người</h3>
        <p>Mời người thân, bạn bè cùng tham gia quản lý kế hoạch cưới.</p>
      </div>
    </div>
  </section>
</template>
