import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import http from '@/utils/http'

export const useUserStore = defineStore('user', () => {
  const token = ref(localStorage.getItem('sims_token') || '')
  const userId = ref(Number(localStorage.getItem('sims_userId') || 0))
  const username = ref(localStorage.getItem('sims_username') || '')
  const realName = ref(localStorage.getItem('sims_realName') || '')
  const role = ref(localStorage.getItem('sims_role') || '')
  const profileId = ref(localStorage.getItem('sims_profileId') ? Number(localStorage.getItem('sims_profileId')) : null)

  const isLogin = computed(() => !!token.value)
  const isAdmin = computed(() => role.value === 'ADMIN')
  const isTeacher = computed(() => role.value === 'TEACHER')
  const isStudent = computed(() => role.value === 'STUDENT')

  function persist() {
    localStorage.setItem('sims_token', token.value || '')
    localStorage.setItem('sims_userId', String(userId.value || ''))
    localStorage.setItem('sims_username', username.value || '')
    localStorage.setItem('sims_realName', realName.value || '')
    localStorage.setItem('sims_role', role.value || '')
    localStorage.setItem('sims_profileId', profileId.value == null ? '' : String(profileId.value))
  }

  async function login(form) {
    const res = await http.post('/auth/login', form)
    token.value = res.data.token
    userId.value = res.data.userId
    username.value = res.data.username
    realName.value = res.data.realName
    role.value = res.data.role
    profileId.value = res.data.profileId
    persist()
    return res.data
  }

  function logout() {
    token.value = ''
    userId.value = 0
    username.value = ''
    realName.value = ''
    role.value = ''
    profileId.value = null
    persist()
  }

  return {
    token, userId, username, realName, role, profileId,
    isLogin, isAdmin, isTeacher, isStudent,
    login, logout
  }
})
