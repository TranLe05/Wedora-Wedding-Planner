<script setup>
defineProps({
  size: {
    type: String,
    default: 'md',
    validator: (val) => ['sm', 'md', 'lg'].includes(val),
  },
  color: {
    type: String,
    default: 'currentColor',
  },
})
</script>

<template>
  <span
    class="base-spinner"
    :class="`spinner-${size}`"
    :style="{
      borderTopColor: color,
      borderRightColor: color,
      borderBottomColor: color,
      borderLeftColor: 'transparent',
    }"
    aria-hidden="true"
  ></span>
</template>

<style scoped>
.base-spinner {
  display: inline-block;
  border-style: solid;
  border-radius: 50%;
  animation: base-spin 0.8s linear infinite;
  flex-shrink: 0;
}

.spinner-sm {
  width: 14px;
  height: 14px;
  border-width: 2px;
}
.spinner-md {
  width: 24px;
  height: 24px;
  border-width: 3px;
}
.spinner-lg {
  width: 40px;
  height: 40px;
  border-width: 4px;
}

@keyframes base-spin {
  to {
    transform: rotate(360deg);
  }
}
</style>
