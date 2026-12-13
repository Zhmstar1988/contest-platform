<template>
  <div class="page">
    <h2>个人中心</h2>
    <div class="profile-box">
      <div class="avatar">👤</div>
      <div class="info">
        <h3>{{ auth.username }} ({{ auth.role }})</h3>
        <p>累计获奖积分: <strong>{{ user.profile?.totalScore || 0 }}</strong></p>
        <p>热度分: <strong>{{ user.profile?.heatScore || 0 }}</strong></p>
      </div>
    </div>
    <h3>🏅 获奖成果</h3>
    <el-empty description="暂无获奖记录" />
    <h3>📚 技能标签</h3>
    <div class="tags">
      <el-tag v-for="s in ['Java', 'Vue3', 'Redis', 'MySQL', '微服务']" :key="s" class="tag">{{ s }}</el-tag>
    </div>
  </div>
</template>

<script setup lang="ts">
import { onMounted } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useUserStore } from '@/stores/user'

const auth = useAuthStore()
const user = useUserStore()
onMounted(() => { if (auth.userId) user.fetchProfile(auth.userId) })
</script>

<style scoped>
.page { max-width: 800px; margin: 0 auto; padding: 24px; }
.profile-box { background: #fff; padding: 24px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,.06); display: flex; gap: 24px; align-items: center; margin-bottom: 20px; }
.avatar { font-size: 60px; }
.info h3 { margin: 0 0 6px; }
.info p { margin: 4px 0; color: #666; }
.tags { display: flex; gap: 8px; flex-wrap: wrap; }
.tag { background: #ecf5ff; }
</style>
