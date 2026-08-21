<script setup>
import { computed } from 'vue'

const props = defineProps({
  percentage: { type: Number, default: 0 },
  color: {
    type: String,
    default: 'primary',
    validator: (val) => ['primary', 'warning', 'success'].includes(val),
  },
})

const clampedPercentage = computed(() => Math.min(100, Math.max(0, props.percentage)))
</script>

<template>
  <div class="base-progress-wrap">
    <div
      class="base-progress-fill"
      :class="`fill-${color}`"
      :style="{ width: `${clampedPercentage}%` }"
    ></div>
  </div>
</template>

<style scoped>
.base-progress-wrap {
  height: 8px;
  width: 100%;
  background: var(--brand-petal);
  border-radius: 99px;
  overflow: hidden;
}

.base-progress-fill {
  height: 100%;
  border-radius: 99px;
  transition: width 1s ease;
}

.fill-primary {
  background-color: var(--primary);
}

.fill-warning {
  background-color: var(--brand-champagne);
}

.fill-success {
  background-color: var(--brand-mint);
}
</style>
