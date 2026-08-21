<script setup>
defineProps({
  type: {
    type: String,
    default: 'error',
    validator: (val) => ['error', 'success', 'info'].includes(val),
  },
})
</script>

<template>
  <div class="base-alert" :class="`base-alert--${type}`" role="alert">
    <slot />
  </div>
</template>

<style scoped>
.base-alert {
  margin: 0 0 20px;
  padding: 12px 16px;
  border-radius: 12px;
  font-size: 13px;
  font-weight: 500;
  line-height: 1.5;
}

.base-alert--error {
  color: var(--destructive);
  background: color-mix(in srgb, var(--destructive) 8%, var(--card));
  border: 1px solid color-mix(in srgb, var(--destructive) 25%, transparent);
}

.base-alert--success {
  color: #2e6e6b;
  background: #e0f2f1;
  border: 1px solid #80cbc4;
}

.base-alert--info {
  color: var(--primary);
  background: var(--brand-petal);
  border: 1px solid var(--secondary);
}
</style>
