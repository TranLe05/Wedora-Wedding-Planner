<script setup>
import { Check } from 'lucide-vue-next'
import { INVITATION_CONFIG } from '@/utils/invitationConfig'

const templateKey = defineModel('templateKey', { type: String, required: true })
</script>

<template>
  <div class="editor-sidebar">
    <div class="sidebar-header">
      <span>Chọn mẫu thiệp</span>
    </div>
    <div class="template-list">
      <div
        v-for="tpl in INVITATION_CONFIG.templates"
        :key="tpl.id"
        @click="templateKey = tpl.id"
        class="template-card"
        :class="{ active: templateKey === tpl.id }"
      >
        <div class="template-preview" :class="tpl.gradient">
          <div v-if="templateKey === tpl.id" class="check-badge">
            <Check size="12" />
          </div>
          <div class="template-circle"></div>
          <div class="skeleton-line w-80 mb-1"></div>
          <div class="skeleton-line w-60 mb-4"></div>
          <div class="skeleton-line w-40 mt-4 highlight"></div>
        </div>
        <p class="template-name">{{ tpl.name }}</p>
      </div>
    </div>
  </div>
</template>

<style scoped src="../styles/InvitationEditorView.css"></style>
