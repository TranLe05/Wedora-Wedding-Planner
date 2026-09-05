<script setup>
import { computed, ref, onMounted, onUnmounted } from 'vue'
import { INVITATION_CONFIG } from '@/utils/invitationConfig'
import { Music, Play, Pause } from 'lucide-vue-next'

const props = defineProps({
  invitation: { type: Object, required: true },
  customData: { type: Object, required: true },
})

const audioRef = ref(null)
const isPlaying = ref(false)
const showPlayPrompt = ref(false)

const formatDay = (dateString) => {
  if (!dateString) return '22'
  return new Date(dateString).getDate().toString().padStart(2, '0')
}
const formatMonthYear = (dateString) => {
  if (!dateString) return '10 / 2026'
  const d = new Date(dateString)
  return `${(d.getMonth() + 1).toString().padStart(2, '0')} / ${d.getFullYear()}`
}
const formatWeekday = (dateString) => {
  if (!dateString) return 'THỨ BẢY'
  const days = ['CHỦ NHẬT', 'THỨ HAI', 'THỨ BA', 'THỨ TƯ', 'THỨ NĂM', 'THỨ SÁU', 'THỨ BẢY']
  return days[new Date(dateString).getDay()]
}

const backgroundClass = computed(() => {
  const key = props.invitation.templateKey || 'TEMPLATE_01'
  return `grad-${key.split('_')[1] || '01'}`
})

const coverImage = computed(() => {
  return (
    props.invitation.coverImageUrl ||
    'https://images.unsplash.com/photo-1519225421980-715cb0215aed?q=80&w=600&auto=format&fit=crop'
  )
})

const currentMusicUrl = computed(() => {
  const song = INVITATION_CONFIG.music.find((m) => m.id === props.customData.musicId)
  return song ? song.url : ''
})

const toggleMusic = () => {
  if (!audioRef.value) return
  if (audioRef.value.paused) {
    audioRef.value.play()
    isPlaying.value = true
    showPlayPrompt.value = false
  } else {
    audioRef.value.pause()
    isPlaying.value = false
  }
}

onMounted(() => {
  if (props.customData.musicEnabled && audioRef.value) {
    audioRef.value
      .play()
      .then(() => {
        isPlaying.value = true
      })
      .catch(() => {
        isPlaying.value = false
        showPlayPrompt.value = true
      })
  }
})

onUnmounted(() => {
  if (audioRef.value) audioRef.value.pause()
})
</script>

<template>
  <div class="invitation-card" :class="backgroundClass">
    <div class="cover-section">
      <div class="gold-ring"></div>
      <img :src="coverImage" alt="Couple" class="cover-image" />

      <svg class="floral-branch top-left" viewBox="0 0 100 100" xmlns="http://www.w3.org/2000/svg">
        <path d="M 50,50 C 20,30 10,10 10,10 C 40,10 60,30 50,50 Z" fill="#425035" opacity="0.8" />
        <path d="M 50,50 C 30,70 10,90 10,90 C 10,50 40,40 50,50 Z" fill="#586A45" opacity="0.7" />
        <path d="M 50,50 C 70,30 90,10 90,10 C 90,40 60,60 50,50 Z" fill="#6B8253" opacity="0.6" />
        <circle cx="25" cy="25" r="4" fill="#FFFDF5" />
        <circle cx="25" cy="25" r="1.5" fill="#D4AF37" />
        <circle cx="75" cy="35" r="3" fill="#FFFDF5" />
        <circle cx="75" cy="35" r="1" fill="#D4AF37" />
      </svg>

      <svg
        class="floral-branch bottom-right"
        viewBox="0 0 100 100"
        xmlns="http://www.w3.org/2000/svg"
      >
        <path d="M 50,50 C 20,30 10,10 10,10 C 40,10 60,30 50,50 Z" fill="#425035" opacity="0.8" />
        <path d="M 50,50 C 30,70 10,90 10,90 C 10,50 40,40 50,50 Z" fill="#586A45" opacity="0.7" />
        <path d="M 50,50 C 70,30 90,10 90,10 C 90,40 60,60 50,50 Z" fill="#6B8253" opacity="0.6" />
        <circle cx="25" cy="25" r="4" fill="#FFFDF5" />
        <circle cx="25" cy="25" r="1.5" fill="#D4AF37" />
      </svg>
    </div>

    <h1
      class="card-title"
      :class="[`font-${customData.font || 'elegant'}`]"
      :style="{ color: customData.color || '#1A2B4C' }"
    >
      {{ invitation.title || 'Tên Cô Dâu & Chú Rể' }}
    </h1>

    <div class="info-section">
      <div class="date-row" :style="{ color: customData.color || '#1A2B4C' }">
        <span class="day">{{ formatWeekday(invitation.displayDate) }}</span>
        <span
          class="divider-line"
          :style="{ backgroundColor: customData.color || '#1A2B4C' }"
        ></span>
        <span class="date-huge">{{ formatDay(invitation.displayDate) }}</span>
        <span
          class="divider-line"
          :style="{ backgroundColor: customData.color || '#1A2B4C' }"
        ></span>
        <span class="time">LÚC {{ invitation.displayTime || '19:00' }}</span>
      </div>
      <div class="year-row" :style="{ color: customData.color || '#1A2B4C' }">
        {{ formatMonthYear(invitation.displayDate) }}
      </div>
      <p class="info-location">{{ invitation.displayLocation || 'Địa điểm tổ chức tiệc cưới' }}</p>
    </div>

    <p class="card-message">{{ invitation.message || 'Rất hân hạnh được đón tiếp...' }}</p>

    <svg
      class="footer-floral"
      viewBox="0 0 560 120"
      preserveAspectRatio="none"
      xmlns="http://www.w3.org/2000/svg"
    >
      <path d="M 0,120 C 60,50 120,40 180,120 Z" fill="rgba(88, 106, 69, 0.15)" />
      <path d="M 100,120 C 180,30 250,50 300,120 Z" fill="rgba(197, 160, 89, 0.2)" />
      <path d="M 220,120 C 320,10 400,60 560,120 Z" fill="rgba(88, 106, 69, 0.1)" />
      <path d="M 400,120 C 460,40 500,20 560,120 Z" fill="rgba(197, 160, 89, 0.15)" />
      <circle cx="80" cy="60" r="2" fill="#D4AF37" opacity="0.6" />
      <circle cx="120" cy="40" r="1.5" fill="#D4AF37" opacity="0.4" />
      <circle cx="280" cy="30" r="2.5" fill="#586A45" opacity="0.5" />
      <circle cx="480" cy="50" r="2" fill="#D4AF37" opacity="0.6" />
    </svg>

    <template v-if="customData.musicEnabled && currentMusicUrl">
      <audio
        ref="audioRef"
        :src="currentMusicUrl"
        loop
        preload="auto"
        style="display: none"
      ></audio>
      <button
        class="floating-music-btn"
        :class="{ 'is-playing': isPlaying, 'prompt-pulse': showPlayPrompt }"
        @click="toggleMusic"
        :style="{ backgroundColor: customData.color || 'var(--primary)' }"
      >
        <Music v-if="isPlaying" size="18" class="music-icon spin" />
        <Play v-else-if="showPlayPrompt" size="18" class="music-icon" style="margin-left: 2px" />
        <Pause v-else size="18" class="music-icon" />
      </button>
    </template>
  </div>
</template>

<style scoped>
.invitation-card {
  width: 100%;
  max-width: 560px;
  min-height: 760px;
  border-radius: 24px;
  box-shadow: var(--shadow-dialog);
  padding: 48px 40px 140px 40px;
  display: flex;
  flex-direction: column;
  align-items: center;
  position: relative;
  overflow: hidden;
  background-color: #fdfcf8;
  background-image: url("data:image/svg+xml,%3Csvg width='100' height='100' viewBox='0 0 100 100' xmlns='http://www.w3.org/2000/svg'%3E%3Cfilter id='noise'%3E%3CfeTurbulence type='fractalNoise' baseFrequency='0.8' numOctaves='4' stitchTiles='stitch'/%3E%3C/filter%3E%3Crect width='100' height='100' filter='url(%23noise)' opacity='0.04'/%3E%3C/svg%3E");
}

.cover-section {
  position: relative;
  width: 260px;
  height: 260px;
  margin: 0 auto 40px;
}

.gold-ring {
  position: absolute;
  inset: -12px;
  border: 1.5px solid #d4af37;
  border-radius: 50%;
  z-index: 1;
}

.cover-image {
  width: 100%;
  height: 100%;
  border-radius: 50%;
  object-fit: cover;
  position: relative;
  z-index: 2;
  box-shadow: 0 8px 24px rgba(0, 0, 0, 0.1);
}

.floral-branch {
  position: absolute;
  width: 140px;
  height: 140px;
  z-index: 3;
}
.top-left {
  top: -20px;
  left: -40px;
  transform: rotate(-15deg);
}
.bottom-right {
  bottom: -20px;
  right: -40px;
  transform: rotate(165deg);
}

.card-title {
  font-size: 42px;
  text-align: center;
  margin-bottom: 24px;
  line-height: 1.2;
}

.info-section {
  text-align: center;
  margin-bottom: 32px;
}

.date-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 16px;
  margin-bottom: 8px;
}
.date-huge {
  font-size: 48px;
  font-weight: 700;
  line-height: 1;
}
.divider-line {
  width: 1px;
  height: 36px;
  opacity: 0.3;
}
.day,
.time {
  font-size: 13px;
  font-weight: 600;
  letter-spacing: 0.1em;
  text-transform: uppercase;
}

.year-row {
  font-size: 14px;
  font-weight: 700;
  letter-spacing: 0.15em;
  margin-bottom: 16px;
  text-transform: uppercase;
}

.info-location {
  font-size: 15px;
  color: var(--foreground);
  font-style: italic;
  margin: 0;
}

.card-message {
  font-size: 15px;
  color: var(--brand-plum-soft);
  text-align: center;
  white-space: pre-wrap;
  line-height: 1.8;
  margin-bottom: 40px;
  max-width: 85%;
}

.footer-floral {
  position: absolute;
  bottom: 0;
  left: 0;
  width: 100%;
  height: 120px;
  z-index: 10;
  pointer-events: none;
}

.floating-music-btn {
  position: absolute;
  bottom: 24px;
  right: 24px;
  width: 44px;
  height: 44px;
  border-radius: 50%;
  border: 3px solid rgba(255, 255, 255, 0.8);
  color: white;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  box-shadow: 0 4px 12px rgba(0, 0, 0, 0.15);
  transition: transform 0.2s;
  z-index: 20;
}
.floating-music-btn:hover {
  transform: scale(1.1);
}
.music-icon.spin {
  animation: spinRecord 3s linear infinite;
}
.prompt-pulse {
  animation: highlightPulse 2s infinite;
}

@keyframes spinRecord {
  to {
    transform: rotate(360deg);
  }
}
@keyframes highlightPulse {
  0% {
    box-shadow: 0 0 0 0 rgba(212, 83, 126, 0.7);
  }
  70% {
    box-shadow: 0 0 0 15px rgba(212, 83, 126, 0);
  }
  100% {
    box-shadow: 0 0 0 0 rgba(212, 83, 126, 0);
  }
}

.grad-01 {
  background: linear-gradient(135deg, #fdfcf8, #ede7f6);
}
.grad-02 {
  background: linear-gradient(135deg, #fdfcf8, #fbeaf0);
}
.grad-03 {
  background: linear-gradient(135deg, #fdfcf8, #e0f2f1);
}

@import url('https://fonts.googleapis.com/css2?family=Playfair+Display:ital,wght@0,400;0,700;1,400&family=Quicksand:wght@400;500;600;700&display=swap');
.font-elegant {
  font-family: 'Playfair Display', serif;
}

.font-rounded {
  font-family: 'Quicksand', sans-serif;
}
</style>
