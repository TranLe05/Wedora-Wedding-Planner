<script setup>
defineProps({
  dashboardData: { type: Object, required: true },
})
</script>

<template>
  <div class="hero-banner">
    <div class="hero-content">
      <div class="hero-couple-avatar">
        <img
          v-if="dashboardData.coupleAvatarUrl"
          :src="dashboardData.coupleAvatarUrl"
          alt="Couple Avatar"
        />
        <div v-else class="hero-avatar-placeholder">💑</div>
      </div>
      <div class="hero-text-wrap">
        <template v-if="dashboardData.daysUntilWedding > 0">
          <div class="days-count">{{ dashboardData.daysUntilWedding }}</div>
          <div class="days-text">ngày nữa đến ngày cưới của bạn 💗</div>
        </template>

        <template v-else>
          <div class="days-count" style="font-size: 56px; margin-bottom: 4px">Hôm nay 🎉</div>
          <div class="days-text">là ngày trọng đại! Chúc hai bạn trăm năm hạnh phúc 💖</div>
        </template>
      </div>
    </div>
    <div class="hero-visual">
      <div class="progress-ring-wrap">
        <svg class="progress-ring" viewBox="0 0 100 100">
          <circle cx="50" cy="50" r="40" class="ring-bg" />
          <circle
            cx="50"
            cy="50"
            r="40"
            class="ring-fill"
            :stroke-dasharray="251.2"
            :stroke-dashoffset="251.2 * (1 - dashboardData.checklistProgressPercent / 100)"
          />
        </svg>
        <div class="progress-text">
          <span>{{ dashboardData.checklistProgressPercent }}%</span>
        </div>
      </div>
      <div class="couple-illustration">
        <span class="floating-heart">❤️</span>
        <div class="avatars-group">
          <div class="ava-placeholder">👩</div>
          <div class="ava-placeholder">👨</div>
        </div>
      </div>
    </div>
    <div class="decor d-1">🌸</div>
    <div class="decor d-2">✨</div>
  </div>
</template>

<style scoped src="../../styles/WeddingDashboardView.css"></style>
