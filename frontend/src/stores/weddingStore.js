import { computed, ref } from 'vue'
import { defineStore } from 'pinia'
import { weddingApi } from '@/features/weddings/api/weddingApi'

export const useWeddingStore = defineStore('weddings', () => {
  const weddings = ref([])
  const selectedWedding = ref(null)
  const currentRole = ref(null)
  const loading = ref(false)

  const hasWeddings = computed(() => weddings.value.length > 0)

  const isOwnerOrPartner = computed(
    () => currentRole.value === 'OWNER' || currentRole.value === 'PARTNER',
  )
  const isViewer = computed(() => !isOwnerOrPartner.value)

  async function fetchWeddings() {
    loading.value = true

    try {
      const response = await weddingApi.getAll()
      weddings.value = response.data
      return weddings.value
    } finally {
      loading.value = false
    }
  }

  async function fetchWedding(id) {
    loading.value = true

    try {
      const response = await weddingApi.getById(id)
      selectedWedding.value = response.data
      return selectedWedding.value
    } finally {
      loading.value = false
    }
  }

  async function createWedding(payload, coupleAvatar = null) {
    const response = await weddingApi.create(payload, coupleAvatar)
    const createdWedding = response.data

    weddings.value.push(createdWedding)
    selectedWedding.value = createdWedding

    return createdWedding
  }

  async function updateWedding(id, payload) {
    const response = await weddingApi.update(id, payload)
    const updatedWedding = response.data

    selectedWedding.value = updatedWedding

    const index = weddings.value.findIndex((wedding) => wedding.id === updatedWedding.id)

    if (index !== -1) {
      weddings.value[index] = updatedWedding
    }

    return updatedWedding
  }

  function setActiveWedding(wedding, role) {
    selectedWedding.value = wedding
    currentRole.value = role
    localStorage.setItem('selectedWeddingId', wedding.id)
  }

  function clearWeddings() {
    weddings.value = []
    selectedWedding.value = null
    currentRole.value = null
    localStorage.removeItem('selectedWeddingId')
  }

  return {
    weddings,
    selectedWedding,
    currentRole,
    loading,
    hasWeddings,
    isViewer,
    isOwnerOrPartner,
    fetchWeddings,
    fetchWedding,
    createWedding,
    updateWedding,
    clearWeddings,
    setActiveWedding
  }
})
