<template>
  <div class="home">
    <!-- Navbar -->
    <nav class="navbar">
      <div class="nav-inner">
        <div class="logo" @click="$router.push('/home')">🏆 学科竞赛平台</div>
        <div class="nav-links">
          <router-link to="/home">首页</router-link>
          <router-link to="/contests">竞赛列表</router-link>
          <router-link to="/leaderboard">排行榜</router-link>
          <router-link v-if="auth.isStudent" to="/submissions">我的提交</router-link>
          <router-link v-if="auth.isJudge" to="/judging">评委工作台</router-link>
        </div>
        <div class="nav-right">
          <span v-if="auth.isLoggedIn">Hi, {{ auth.username }} [{{ auth.role }}]</span>
          <el-button v-if="auth.isLoggedIn" size="small" @click="auth.logout(); $router.push('/login')">退出</el-button>
          <el-button v-else size="small" @click="$router.push('/login')">登录</el-button>
        </div>
      </div>
    </nav>

    <!-- Hero -->
    <section class="hero">
      <h1>发现竞赛 · 组队参赛 · 冲击排行榜</h1>
      <p>12 微服务架构 · Redis 实时排行榜 · SimHash 作品查重 · Seata 分布式事务</p>
      <div class="hero-btns">
        <el-button type="primary" size="large" @click="$router.push('/contests')">浏览全部竞赛</el-button>
        <el-button size="large" @click="$router.push('/leaderboard')">查看排行榜</el-button>
      </div>
    </section>

    <!-- 热门竞赛 (ZSet HOT_TOP via SSE) -->
    <section class="section">
      <h2>🔥 热门竞赛 <span class="live-dot">LIVE</span></h2>
      <div class="hot-grid">
        <div v-for="c in hotList" :key="c.id" class="card hot" @click="$router.push(`/contests/${c.id}`)">
          <div class="cover" :style="{ background: c.coverImageUrl ? `url(${c.coverImageUrl}) center/cover` : 'linear-gradient(135deg,#667eea,#764ba2)' }"></div>
          <div class="info">
            <h3>{{ c.name }}</h3>
            <p class="meta">{{ c.category }} · {{ c.level }} · 🔥 {{ c.hotScore || 0 }}</p>
            <div class="deadline">截止: {{ c.registrationDeadline || c.submissionDeadline || '待定' }}</div>
          </div>
        </div>
      </div>
    </section>

    <!-- 分类卡片 -->
    <section class="section">
      <h2>📚 竞赛分类</h2>
      <div class="cat-grid">
        <div v-for="cat in categories" :key="cat" class="card cat" @click="$router.push({ path: '/contests', query: { category: cat } })">
          <div class="cat-emoji">{{ getEmoji(cat) }}</div>
          <div class="cat-name">{{ cat }}</div>
        </div>
      </div>
    </section>

    <!-- 滚动公告 -->
    <section class="section">
      <h2>📢 最新公告</h2>
      <el-alert type="info" show-icon :closable="false" title="🎯 平台已上线 Redis ZSet 实时排行榜 —— 查看 Leaderboard 体验 SSE 推送!" />
      <ul class="notice-list">
        <li><el-tag size="small" type="success">NEW</el-tag> Seata AT 分布式事务保障提交与查重一致性</li>
        <li><el-tag size="small">HOT</el-tag> SimHash 64-bit 查重已启用, 阈值 Hamming ≤ 30</li>
        <li><el-tag size="small" type="warning">SOON</el-tag> ClickHouse 历史榜即将上线</li>
      </ul>
    </section>
  </div>
</template>

<script setup lang="ts">
import { onMounted, ref } from 'vue'
import { useAuthStore } from '@/stores/auth'
import { useContestStore } from '@/stores/contest'

const auth = useAuthStore()
const contest = useContestStore()
const hotList = ref<any[]>([])
const categories = ref<string[]>(['all', 'innovation', 'programming', 'robotics', 'design', 'essay'])

onMounted(async () => {
  try { hotList.value = (await import('@/api/contest').then(m => m.contestApi.hot())) as any[] || [] }
  catch { hotList.value = [] }

  // SSE 订阅热门竞赛实时更新
  try {
    const ev = new EventSource('/sse/contest/hot')
    ev.onmessage = e => { try { const arr = JSON.parse(e.data); hotList.value = arr } catch {} }
    setTimeout(() => ev.close(), 60000)
  } catch {}
})

function getEmoji(cat: string) {
  const map: Record<string, string> = {
    all: '🏆', innovation: '💡', programming: '💻', robotics: '🤖', design: '🎨', essay: '✍️'
  }
  return map[cat] || '📌'
}
</script>

<style scoped>
.home { min-height: 100vh; background: #f8fafc; }
.navbar { background: #fff; border-bottom: 1px solid #eee; position: sticky; top: 0; z-index: 100; }
.nav-inner { max-width: 1200px; margin: 0 auto; padding: 12px 20px; display: flex; align-items: center; gap: 24px; }
.logo { font-size: 18px; font-weight: 700; cursor: pointer; color: #333; }
.nav-links { display: flex; gap: 20px; flex: 1; }
.nav-links a { color: #555; text-decoration: none; }
.nav-links a.router-link-active { color: #667eea; font-weight: 600; }
.hero { text-align: center; padding: 60px 20px; background: linear-gradient(135deg, #667eea 0%, #764ba2 100%); color: #fff; }
.hero h1 { font-size: 36px; margin: 0 0 12px; }
.hero p { opacity: .9; margin: 0 0 24px; }
.hero-btns { display: flex; gap: 12px; justify-content: center; }
.section { max-width: 1200px; margin: 0 auto; padding: 30px 20px; }
.section h2 { margin-bottom: 16px; }
.live-dot { font-size: 12px; background: #f56c6c; color: #fff; padding: 2px 8px; border-radius: 10px; margin-left: 6px; animation: pulse 1.5s infinite; }
@keyframes pulse { 0%,100%{opacity:1} 50%{opacity:.5} }
.hot-grid, .cat-grid { display: grid; gap: 16px; }
.hot-grid { grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); }
.cat-grid { grid-template-columns: repeat(auto-fill, minmax(160px, 1fr)); }
.card { background: #fff; border-radius: 10px; overflow: hidden; box-shadow: 0 2px 10px rgba(0,0,0,.06); cursor: pointer; transition: transform .2s; }
.card:hover { transform: translateY(-4px); }
.card .cover { height: 140px; background: #eee; }
.card .info { padding: 12px 14px; }
.card h3 { margin: 0 0 6px; font-size: 16px; }
.card .meta { margin: 0; color: #888; font-size: 13px; }
.card .deadline { margin-top: 8px; font-size: 12px; color: #f56c6c; }
.cat { text-align: center; padding: 24px 0; }
.cat-emoji { font-size: 36px; }
.cat-name { margin-top: 8px; font-weight: 600; }
.notice-list { margin-top: 16px; list-style: none; padding: 0; }
.notice-list li { padding: 10px 0; border-bottom: 1px dashed #eee; display: flex; gap: 10px; align-items: center; }
</style>
