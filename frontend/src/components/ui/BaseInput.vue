<script setup>
defineOptions({ inheritAttrs: false })

const model = defineModel({
  type: [String, Number],
  default: '',
})

defineProps({
  id: {
    type: String,
    required: true,
  },
  label: {
    type: String,
    required: true,
  },
  error: {
    type: String,
    default: '',
  },
  hint: {
    type: String,
    default: '',
  }
})
</script>

<template>
  <div class="base-input">
    <label :for="id">{{ label }}</label>
    <div class="base-input__control" :class="{ 'base-input__control--invalid': error }">
      <span v-if="$slots.icon" class="base-input__icon" aria-hidden="true">
        <slot name="icon" />
      </span>
      <input
        :id="id"
        v-model="model"
        v-bind="$attrs"
        :class="{
          'base-input__field--with-icon': $slots.icon,
          'base-input__field--with-suffix': $slots.suffix,
        }"
        :aria-invalid="Boolean(error)"
        :aria-describedby="error ? `${id}-error` : hint ? `${id}-hint` : undefined"
      />

      <span v-if="$slots.suffix" class="base-input__suffix">
        <slot name="suffix" />
      </span>
    </div>
    <p v-if="error" :id="`${id}-error`" class="base-input__error">{{ error }}</p>
    <p v-else-if="hint" :id="`${id}-hint`" class="base-input__hint">{{ hint }}</p>
  </div>
</template>

<style scoped src="../styles/BaseInput.css"></style>
