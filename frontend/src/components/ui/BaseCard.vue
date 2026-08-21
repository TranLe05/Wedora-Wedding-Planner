<script setup>
defineProps({
  as: {
    type: String,
    default: 'section',
  },
  padding: {
    type: String,
    default: 'md',
    validator: (value) => ['none', 'sm', 'md', 'lg'].includes(value),
  },
})
</script>

<template>
  <component :is="as" class="base-card" :class="`base-card--${padding}`">
    <slot />
  </component>
</template>

<style scoped src="../styles/BaseCard.css"></style>
