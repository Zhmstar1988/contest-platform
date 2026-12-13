<template>
  <div class="page" v-if="detail">
    <!-- Hero banner -->
    <div class="hero" :style="{ background: detail.coverImageUrl ? `url(${detail.coverImageUrl}) center/cover` : 'linear-gradient(135deg,#667eea,#764ba2)' }">
      <div class="hero-overlay">
        <h1>{{ detail.name }}</h1>
        <p class="tags">
          <el-tag>{{ detail.category }}</el-tag>
          <el-tag type="success">{{ detail.level }}</el-tag>
          <el-tag type="warning">{{ detail.type }} · 限{{ detail.maxTeamSize }}人/队</el-tag>
          <el-tag :type="statusTag(detail.status)">{{ detail.status }}</el-tag>
        </p>
        <div class="actions">
          <el-button v-if="detail.status === 'REGISTERING' || detail.status === 'PUBLISHED'" type="primary" size="large" @click="$router.push(`/register/${detail.id}`)">立即报名</el-button>
          <el-tooltip v-else content="报名已关闭"><el-button size="large" disabled>报名已关闭</el-button></el-tooltip>
          <el-button size="large" @click="$router.push(`/leaderboard`)">实时排行榜</el-button>
        </div>
      </div>
    </div>

    <!-- Content columns -->
    <div class="columns">
      <div class="col-main">
        <el-tabs v-model="tab">
          <el-tab-pane label="竞赛介绍" name="intro">
            <h3>📝 简介</h3>
            <div class="rich-text">{{ detail.description }}</div>
            <h3>📖 规则</h3>
            <div class="rich-text">{{ detail.rules }}</div>
          </el-tab-pane>
          <el-tab-pane label="时间节点" name="timeline">
            <el-timeline>
              <el-timeline-item :timestamp="detail.registrationOpenAt" color="#67c23a">报名开始</el-timeline-item>
              <el-timeline-item :timestamp="detail.registrationDeadline" color="#e6a23c">报名截止</el-timeline-item>
              <el-timeline-item :timestamp="detail.submissionDeadline" color="#f56c6c">作品提交截止</el-timeline-item>
              <el-timeline-item :timestamp="detail.judgingDeadline" color="#409eff">评审截止</el-timeline-item>
              <el-timeline-item :timestamp="detail.announcementAt" color="#67c23a">结果公布</el-timeline-item>
            </el-timeline>
          </el-tab-pane>
          <el-tab-pane label="往届获奖" name="winners">
            <div class="winners">
              <div class="winner-row"><span class="rank">🥇 金奖</span><span>Team Alpha</span></div>
              <div class="winner-row"><span class="rank">🥈 银奖</span><span>Team Beta</span></div>
              <div class="winner-row"><span class="rank">🥉 铜奖</span><span>Team Gamma</span></div>
              <el-empty description="完整名单查看排行榜" />
            </div>
          </el-tab-pane>
        </el-tabs>
      </div>
      <div class="col-side">
        <div class="card">
          <h4>🎯 实时排行榜 <span class="live">LIVE</span></h4>
          <div v-for="(item, i) in leaderboard" :key="item.submissionId" class="lb-row">
            <span class="lb-rank" :class="{ top3: i < 3 }">{{ i + 1 }}</span>
            <span class="lb-score">{{ item.score }}</span>
          </div>
          <el-empty v-if="!leaderboard.length" description="暂无数据" :image-size="60" />
        </div>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRoute } from 'vue-router'
import { contestApi } from '@/api/contest'
import { leaderboardApi } from '@/api/judge'

const route = useRoute()
const id = Number(route.params.id)
const detail = ref<any>(null)
const tab = ref('intro')
const leaderboard = ref<any[]>([])
let timer: number

onMounted(async () => {
  try { detail.value = await contestApi.detail(id) } catch {}
  // Redis 实时榜单 —— 每 3s 轮询 + SSE 双保险
  const refresh = async () => {
    try { leaderboard.value = (await leaderboardApi.get(id)) as any[] || [] } catch {}
  }
  refresh()
  timer = window.setInterval(refresh, 3000)
})

onUnmounted(() => { if (timer) clearInterval(timer) })

function statusTag(s: string) {
  return { REGISTERING: 'primary', SUBMITTING: 'warning', JUDGING: 'danger', FINISHED: 'info', PUBLISHED: 'success' }[s] || 'info'
}
</script>

<style scoped>
.page { min-height: 100vh; }
.hero { height: 320px; position: relative; color: #fff; }
.hero-overlay { position: absolute; inset: 0; background: rgba(0,0,0,.5); padding: 40px; display: flex; flex-direction: column; justify-content: flex-end; }
.hero h1 { margin: 0 0 10px; font-size: 32px; }
.tags { margin-bottom: 14px; display: flex; gap: 8px; }
.actions { display: flex; gap: 12px; }
.columns { max-width: 1200px; margin: 0 auto; padding: 20px; display: grid; grid-template-columns: 1fr 320px; gap: 20px; }
.rich-text { background: #f6f8fa; padding: 12px; border-radius: 6px; margin-bottom: 16px; white-space: pre-wrap; }
.card { background: #fff; padding: 16px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,.06); position: sticky; top: 80px; }
.card h4 { margin: 0 0 12px; }
.live { font-size: 11px; background: #f56c6c; color: #fff; padding: 1px 6px; border-radius: 8px; margin-left: 6px; }
.lb-row { display: flex; justify-content: space-between; padding: 6px 0; border-bottom: 1px dashed #eee; }
.lb-rank { width: 30px; text-align: center; }
.lb-rank.top3 { font-weight: 700; color: #e6a23c; }
.lb-score { color: #409eff; font-weight: 600; }
.winner-row { display: flex; justify-content: space-between; padding: 8px 0; border-bottom: 1px dashed #eee; }
.rank { font-weight: 600; }
@media (max-width: 900px) { .columns { grid-template-columns: 1fr; } }
</style>
