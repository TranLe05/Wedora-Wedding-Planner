<script setup>
defineEmits(['open-assistant'])
</script>

<template>
  <div class="ai-section">
    <h3><span>✨</span> AI Gợi ý</h3>
    <div class="ai-card">
      <div class="ai-text">Trò chuyện với chuyên gia để nhận gợi ý tổ chức cưới tốt nhất.</div>
      <button class="btn-ai" @click="$emit('open-assistant')">Mở khung chat ngay</button>
      <div class="ai-bg-emoji">🤖</div>
    </div>
  </div>
</template>

<style scoped src="../../styles/WeddingDashboardView.css"></style>
