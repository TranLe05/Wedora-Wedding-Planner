<script setup>
defineProps({
  variant: {
    type: String,
    default: 'primary',
    validator: (val) => ['primary', 'secondary', 'danger', 'warning', 'success'].includes(val),
  },
})
</script>

<template>
  <span class="base-badge" :class="[`base-badge--${variant}`]">
    <slot />
  </span>
</template>

<style scoped>
.base-badge {
  display: inline-block;
  padding: 4px 10px;
  border-radius: 99px;
  font-size: 11px;
  font-weight: 600;
  line-height: 1.2;
  white-space: nowrap;
}

.base-badge--primary {
  background: var(--brand-petal);
  color: var(--primary);
}

.base-badge--secondary {
  background: var(--accent);
  color: var(--accent-foreground);
}

.base-badge--danger {
  background: var(--brand-snow);
  color: var(--destructive);
}

.base-badge--warning {
  background: #fff9e6;
  color: #a66300;
}

.base-badge--success {
  background: #f0fdf4;
  color: var(--brand-mint);
}
</style>
