import { defineStore } from 'pinia'
import { ref } from 'vue'

export const useUserStore = defineStore('user', () => {
  const profile = ref<any>(null)
  const achievements = ref<any[]>([])
  const previousContests = ref<any[]>([])
  const skills = ref<string[]>([])

  async function fetchProfile(id: number) {
    try {
      // profile.value = await userApi.profile(id)
    } catch {}
  }

  return { profile, achievements, previousContests, skills, fetchProfile }
})
