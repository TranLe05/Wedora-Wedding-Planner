<script setup>
import { ref } from 'vue'
import { ChevronDown, Check } from 'lucide-vue-next'
import BaseInput from '@/components/ui/BaseInput.vue'
import BaseAvatarUpload from '@/components/ui/BaseAvatarUpload.vue'
import { INVITATION_CONFIG } from '@/utils/invitationConfig'

const invitation = defineModel('invitation', { type: Object, required: true })
const customData = defineModel('customData', { type: Object, required: true })

defineEmits(['cover-selected', 'cover-cleared'])

const activeSection = ref('content')
const toggleSection = (section) => {
  activeSection.value = activeSection.value === section ? '' : section
}
</script>

<template>
  <div class="customization-panel">
    <div class="panel-section">
      <button
        @click="toggleSection('content')"
        class="accordion-trigger"
        :class="{ open: activeSection === 'content' }"
      >
        Nội dung <ChevronDown size="16" class="accordion-icon" />
      </button>

      <div v-show="activeSection === 'content'" class="accordion-content">
        <BaseInput
          id="title"
          label="Tiêu đề thiệp"
          v-model="invitation.title"
          placeholder="VD: Minh & Lan"
        />
        <BaseInput id="date" type="date" label="Ngày cưới" v-model="invitation.displayDate" />
        <BaseInput id="time" type="time" label="Giờ tổ chức" v-model="invitation.displayTime" />
        <div class="form-group">
          <label>Địa điểm</label>
          <textarea v-model="invitation.displayLocation" rows="2" class="base-textarea"></textarea>
        </div>
        <div class="form-group">
          <label>Lời nhắn (*)</label>
          <textarea v-model="invitation.message" rows="3" required class="base-textarea"></textarea>
        </div>
      </div>
    </div>

    <div class="panel-section">
      <button
        @click="toggleSection('design')"
        class="accordion-trigger"
        :class="{ open: activeSection === 'design' }"
      >
        Tùy chỉnh thiết kế <ChevronDown size="16" class="accordion-icon" />
      </button>

      <div v-show="activeSection === 'design'" class="accordion-content">
        <div class="form-group mb-4">
          <label>Ảnh bìa thiệp cưới</label>
          <div style="display: flex; justify-content: center; margin-top: 8px">
            <BaseAvatarUpload
              :initial-url="invitation.coverImageUrl"
              placeholder-icon="📷"
              placeholder-text="Tải ảnh lên"
              size="120px"
              @file-selected="$emit('cover-selected', $event)"
              @cleared="$emit('cover-cleared')"
            />
          </div>
        </div>

        <div class="form-group">
          <label>Màu chủ đạo</label>
          <div class="color-picker">
            <button
              v-for="color in INVITATION_CONFIG.colors"
              :key="color"
              @click="customData.color = color"
              class="color-btn"
              :class="{ active: customData.color === color }"
              :style="{ backgroundColor: color }"
            >
              <Check v-if="customData.color === color" size="14" class="text-white" />
            </button>
          </div>
        </div>

        <div class="form-group">
          <label>Font chữ</label>
          <select v-model="customData.font" class="base-select">
            <option v-for="font in INVITATION_CONFIG.fonts" :key="font.id" :value="font.id">
              {{ font.label }}
            </option>
          </select>
        </div>

        <div class="form-group">
          <div class="music-toggle">
            <label>Bật nhạc nền</label>
            <input type="checkbox" v-model="customData.musicEnabled" class="custom-checkbox" />
          </div>
          <select
            v-model="customData.musicId"
            :disabled="!customData.musicEnabled"
            class="base-select mt-2"
          >
            <option v-for="song in INVITATION_CONFIG.music" :key="song.id" :value="song.id">
              {{ song.label }}
            </option>
          </select>
        </div>
      </div>
    </div>
  </div>
</template>

<style scoped src="../styles/InvitationEditorView.css"></style>
