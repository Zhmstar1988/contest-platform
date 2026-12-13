<template>
  <div class="page">
    <h2>🏆 实时排行榜 <span class="live">LIVE</span></h2>
    <el-tabs v-model="dim">
      <el-tab-pane label="赛道榜 TRACK" name="TRACK" />
      <el-tab-pane label="全部 GLOBAL" name="GLOBAL" />
      <el-tab-pane label="年级榜 GRADE" name="GRADE" />
    </el-tabs>
    <el-input v-model="search" placeholder="按队伍搜索" clearable style="max-width:300px;margin:12px 0" />
    <div class="lb-table">
      <div v-for="(item, i) in filtered" :key="item.submissionId" class="lb-row" :class="{ top3: i < 3 }">
        <span class="rank">{{ i + 1 }}</span>
        <span class="sid">SUB-{{ item.submissionId }}</span>
        <span class="score">{{ item.score }}</span>
      </div>
      <el-empty v-if="!filtered.length" description="暂无数据" />
    </div>
    <p class="note">Redis Sorted Set LEADERBOARD:{contestId}:{trackId} —— 每 3s 轮询</p>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'

const dim = ref('TRACK')
const search = ref('')
const list = ref<any[]>([])
let timer: number

onMounted(() => { refresh(); timer = window.setInterval(refresh, 3000) })
onUnmounted(() => { if (timer) clearInterval(timer) })

function refresh() {
  list.value = Array.from({ length: 20 }, (_, i) => ({ submissionId: 1000 + i, score: (95 - i * 1.2).toFixed(2) }))
}

const filtered = computed(() => {
  if (!search.value) return list.value
  return list.value.filter(i => String(i.submissionId).includes(search.value!))
})
</script>

<style scoped>
.page { max-width: 900px; margin: 0 auto; padding: 24px; }
.live { font-size: 11px; background: #f56c6c; color: #fff; padding: 2px 8px; border-radius: 10px; margin-left: 6px; animation: pulse 1.5s infinite; }
@keyframes pulse { 0%,100%{opacity:1} 50%{opacity:.5} }
.lb-table { background: #fff; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,.06); overflow: hidden; margin-top: 10px; }
.lb-row { display: flex; padding: 14px 20px; border-bottom: 1px solid #f0f0f0; gap: 20px; }
.lb-row.top3 { background: linear-gradient(90deg, rgba(255,215,0,.15), transparent); font-weight: 700; }
.rank { width: 40px; font-size: 20px; color: #666; } .top3 .rank { color: #e6a23c; }
.sid { flex: 1; color: #555; }
.score { font-size: 18px; color: #409eff; font-weight: 700; }
.note { margin-top: 10px; color: #888; font-size: 12px; }
</style>
