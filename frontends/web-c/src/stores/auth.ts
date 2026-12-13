import { defineStore } from 'pinia'
import { ref, computed } from 'vue'

export const useAuthStore = defineStore('auth', () => {
  const token = ref(localStorage.getItem('token') || '')
  const role = ref(localStorage.getItem('role') || '')
  const username = ref(localStorage.getItem('username') || '')
  const userId = ref<number>(Number(localStorage.getItem('userId')) || 0)

  const isLoggedIn = computed(() => !!token.value)
  const isJudge = computed(() => role.value === 'judge')
  const isStudent = computed(() => ['student', 'contestant'].includes(role.value))
  const isAdmin = computed(() => role.value === 'admin')

  function login(t: string, r: string, u: string, id: number) {
    token.value = t
    role.value = r
    username.value = u
    userId.value = id
    localStorage.setItem('token', t)
    localStorage.setItem('role', r)
    localStorage.setItem('username', u)
    localStorage.setItem('userId', String(id))
  }
  function logout() {
    token.value = ''; role.value = ''; username.value = ''; userId.value = 0
    localStorage.removeItem('token'); localStorage.removeItem('role')
    localStorage.removeItem('username'); localStorage.removeItem('userId')
  }

  return { token, role, username, userId, isLoggedIn, isJudge, isStudent, isAdmin, login, logout }
})
