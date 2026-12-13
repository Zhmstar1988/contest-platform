import { defineStore } from 'pinia'
import { ref } from 'vue'
import { contestApi } from '@/api/contest'

export const useContestStore = defineStore('contest', () => {
  const hotList = ref<any[]>([])
  const categories = ref<any[]>([])
  const loading = ref(false)

  async function fetchHot() {
    loading.value = true
    try {
      hotList.value = (await contestApi.hot()) as any[]
    } catch (e) {
      hotList.value = []
    } finally {
      loading.value = false
    }
  }

  async function fetchCategories() {
    try {
      categories.value = (await contestApi.categories()) as any[]
    } catch { categories.value = [] }
  }

  return { hotList, categories, loading, fetchHot, fetchCategories }
})
