import { defineStore } from 'pinia'
import { computed, ref } from 'vue'
import { addCart, cleanCart, listCart, subCart } from '@/api'

export const useCartStore = defineStore('cart', () => {
  const items = ref([])
  const loading = ref(false)

  const count = computed(() => items.value.reduce((sum, item) => sum + item.number, 0))
  const total = computed(() =>
    items.value.reduce((sum, item) => sum + Number(item.amount) * item.number, 0)
  )
  const merchantId = computed(() => items.value[0]?.merchantId || null)

  async function load() {
    loading.value = true
    try {
      items.value = (await listCart()) || []
    } catch (e) {
      items.value = []
    } finally {
      loading.value = false
    }
  }

  async function add(payload) {
    await addCart(payload)
    await load()
  }

  async function sub(payload) {
    await subCart(payload)
    await load()
  }

  async function clear() {
    await cleanCart()
    items.value = []
  }

  function numberByDish(dishId, flavor, setmealId = null) {
    const item = items.value.find((i) => {
      if (setmealId) return i.setmealId === setmealId
      return i.dishId === dishId && (!flavor || i.dishFlavor === flavor)
    })
    return item ? item.number : 0
  }

  return { items, loading, count, total, merchantId, load, add, sub, clear, numberByDish }
})
