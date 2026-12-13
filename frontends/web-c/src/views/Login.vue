<template>
  <div class="login-page">
    <div class="login-box">
      <h1 class="title">学科竞赛平台</h1>
      <p class="subtitle">Contest Platform · Vue3 + Element Plus</p>

      <el-tabs v-model="activeRole" class="role-tabs">
        <el-tab-pane label="学生" name="student" />
        <el-tab-pane label="评委" name="judge" />
        <el-tab-pane label="老师" name="teacher" />
        <el-tab-pane label="管理员" name="admin" />
        <el-tab-pane label="选手" name="contestant" />
      </el-tabs>

      <el-form :model="form" label-position="top" @submit.prevent="doLogin">
        <el-form-item label="用户名">
          <el-input v-model="form.username" placeholder="请输入用户名" />
        </el-form-item>
        <el-form-item label="密码">
          <el-input v-model="form.password" type="password" placeholder="请输入密码" show-password />
        </el-form-item>
        <el-button type="primary" :loading="loading" class="submit" @click="doLogin">
          以{{ roleLabel }}身份登录
        </el-button>
        <el-divider content-position="center">或</el-divider>
        <el-button class="oauth" @click="xuexinwangLogin">学信网 OAuth2 登录 (mock)</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, reactive } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useAuthStore } from '@/stores/auth'

const router = useRouter()
const route = useRoute()
const auth = useAuthStore()
const activeRole = ref('student')
const loading = ref(false)
const form = reactive({ username: '', password: '' })

const roleLabel = computed(() => ({
  admin: '管理员', teacher: '老师', student: '学生', contestant: '选手', judge: '评委'
}[activeRole.value]))

async function doLogin() {
  loading.value = true
  try {
    const mock = { token: 'mock-jwt-' + Date.now(), role: activeRole.value, username: form.username || 'test', userId: 1 }
    auth.login(mock.token, mock.role, mock.username, mock.userId)
    ElMessage.success('登录成功')
    router.push((route.query.redirect as string) || '/home')
  } finally { loading.value = false }
}

function xuexinwangLogin() {
  ElMessage.info('学信网 OAuth2 (mock)')
  auth.login('mock-jwt-xuexin', activeRole.value, 'xuexin_user', 2)
  setTimeout(() => router.push('/home'), 300)
}
</script>

<style scoped>
.login-page { display: flex; align-items: center; justify-content: center; min-height: 100vh; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); }
.login-box { width: 420px; padding: 36px; background: #fff; border-radius: 12px; box-shadow: 0 20px 60px rgba(0,0,0,.2); }
.title { text-align: center; margin: 0; font-size: 28px; color: #333; }
.subtitle { text-align: center; color: #888; margin: 6px 0 20px; font-size: 13px; }
.role-tabs { margin-bottom: 12px; }
.submit { width: 100%; }
.oauth { width: 100%; border-color: #667eea; color: #667eea; }
</style>
