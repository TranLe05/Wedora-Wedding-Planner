<script setup>
import { Users, MapPin, ClipboardList } from 'lucide-vue-next'
</script>

<template>
  <section id="how-it-works" class="steps-section">
    <div class="section-header">
      <h2 class="intro-section-title">
        Bắt đầu chỉ với 3 bước <span style="image-rendering: pixelated">💍</span>
      </h2>
    </div>

    <div class="steps-grid">
      <div class="intro-step-line"></div>

      <div class="step-item">
        <div class="step-number">1</div>
        <div class="step-icon-box"><Users style="color: rgba(212, 83, 126, 0.5)" size="48" /></div>
        <h3>Tạo tài khoản</h3>
        <p>Đăng ký miễn phí chỉ trong 30 giây với email của bạn.</p>
      </div>

      <div class="step-item">
        <div class="step-number">2</div>
        <div class="step-icon-box" style="border-color: #80cbc4">
          <MapPin style="color: rgba(128, 203, 196, 0.5)" size="48" />
        </div>
        <h3>Thiết lập kế hoạch</h3>
        <p>Nhập thông tin đám cưới cơ bản để Wedora tạo sườn kế hoạch.</p>
      </div>

      <div class="step-item">
        <div class="step-number">3</div>
        <div class="step-icon-box" style="border-color: #f6c85f">
          <ClipboardList style="color: rgba(246, 200, 95, 0.5)" size="48" />
        </div>
        <h3>Bắt đầu lên kế hoạch</h3>
        <p>Quản lý mọi công việc, chi phí từ một màn hình duy nhất.</p>
      </div>
    </div>
  </section>
</template>
