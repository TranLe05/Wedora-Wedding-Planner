<script setup>
defineOptions({ inheritAttrs: false })

defineProps({
  variant: {
    type: String,
    default: 'primary',
    validator: (value) => ['primary', 'secondary', 'outline', 'ghost', 'danger'].includes(value),
  },
  size: {
    type: String,
    default: 'md',
    validator: (value) => ['sm', 'md', 'lg'].includes(value),
  },
  loading: {
    type: Boolean,
    default: false,
  },
  disabled: {
    type: Boolean,
    default: false,
  },
  fullWidth: {
    type: Boolean,
    default: false,
  },
})
</script>

<template>
  <button
    v-bind="$attrs"
    class="base-button"
    :class="[`base-button--${variant}`, `base-button--${size}`, { 'base-button--full': fullWidth }]"
    :disabled="disabled || loading"
    :aria-busy="loading"
  >
    <span v-if="loading" class="base-button__spinner" aria-hidden="true"></span>
    <slot name="icon"></slot>
    <span
      ><slot>{{ loading ? 'Đang xử lý...' : '' }}</slot></span
    >
  </button>
</template>

<style scoped src="../styles/BaseButton.css"></style>
