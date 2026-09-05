<script setup>
import { X, Download } from 'lucide-vue-next'

defineProps({
  show: { type: Boolean, required: true },
  isSubmitting: { type: Boolean, default: false },
})

defineEmits(['close', 'import', 'download-template'])
</script>

<template>
  <Teleport to="body">
    <div v-if="show" class="modal-overlay" @click.self="$emit('close')">
      <div class="custom-modal zoom-in">
        <div class="modal-header">
          <h3>Import danh sách từ Excel 📊</h3>
          <button class="btn-close" @click="$emit('close')"><X size="20" /></button>
        </div>
        <div class="modal-body">
          <div class="upload-zone relative">
            <input
              type="file"
              @change="$emit('import', $event)"
              accept=".xlsx, .xls"
              class="absolute inset-0 w-full h-full opacity-0 cursor-pointer"
              :disabled="isSubmitting"
            />
            <div class="text-center pointer-events-none">
              <p class="font-bold mb-1">Click hoặc kéo thả file Excel vào đây</p>
              <p class="text-xs text-muted">Chỉ hỗ trợ file .xlsx (Tối đa 5MB)</p>
            </div>
          </div>
          <div class="template-guide mt-4">
            <p class="text-sm font-bold text-warning mb-2">⚠️ Lưu ý định dạng file:</p>
            <ul class="text-xs text-muted list-disc pl-4 mb-3">
              <li>Dòng 1 là tiêu đề cột (sẽ bị bỏ qua). Dữ liệu bắt đầu từ dòng 2.</li>
              <li>Cột A (Họ tên) là bắt buộc.</li>
              <li>Cột C (Bên) chỉ nhận giá trị: <b>Nhà gái</b>, <b>Nhà trai</b>, <b>Chung</b>.</li>
              <li>
                Cột E (Đã gửi thiệp): Đánh dấu <b>'x'</b> hoặc <b>'v'</b> nếu khách đã được mời.
              </li>
              <li>Cột F (Ghi chú): Điền thông tin tùy chọn.</li>
            </ul>
            <button @click="$emit('download-template')" class="btn-download-template">
              <Download size="14" /> Tải file mẫu (Template)
            </button>
          </div>
        </div>
      </div>
    </div>
  </Teleport>
</template>

<style scoped src="../styles/GuestView.css"></style>
