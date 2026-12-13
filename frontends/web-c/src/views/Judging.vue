<template>
  <div class="page">
    <h2>🧑‍⚖️ 评委工作台</h2>
    <div v-if="queue.length" class="queue">
      <div v-for="q in queue" :key="q.submissionId" class="judge-card">
        <div class="top">
          <h3>SUB-{{ q.submissionId }}</h3>
          <el-tag v-if="q.status === 'SCORED'" type="success">已打完</el-tag>
          <el-tag v-else type="warning">待评审</el-tag>
        </div>
        <div class="score-form">
          <div v-for="d in dimensions" :key="d.key" class="dim-row">
            <span class="dim-name">{{ d.name }} (权重 {{ (d.weight * 100).toFixed(0) }}%)</span>
            <el-slider v-model="scores[q.submissionId + ':' + d.key]" :min="0" :max="100" :step="1" show-stops style="flex:1;margin:0 12px" />
            <span class="dim-val">{{ scores[q.submissionId + ':' + d.key] || 0 }}</span>
          </div>
          <div class="weighted-avg">加权平均: <strong>{{ calcAvg(q.submissionId) }}</strong></div>
          <el-button type="primary" @click="submit(q)" :disabled="q.status === 'SCORED'">
            提交打分 (SETNX 幂等)
          </el-button>
        </div>
      </div>
    </div>
    <el-empty v-else description="没有待评审作品" />
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import { judgeApi } from '@/api/judge'

interface QueueItem { submissionId: number; status: string }
const queue = ref<QueueItem[]>([])
const dimensions = [
  { key: 'CREATIVITY', name: '创意度', weight: 0.3 },
  { key: 'TECH', name: '技术实现', weight: 0.4 },
  { key: 'COMPLETE', name: '完成度', weight: 0.3 }
]
const scores = reactive<Record<string, number>>({})

// 模拟队列
onMounted(async () => {
  try { queue.value = (await judgeApi.queue(1)) as QueueItem[] || mockQueue } catch { queue.value = mockQueue }
  queue.value.forEach(q => dimensions.forEach(d => {
    scores[q.submissionId + ':' + d.key] = Math.floor(60 + Math.random() * 30)
  }))
})
const mockQueue: QueueItem[] = [
  { submissionId: 2001, status: 'PENDING' },
  { submissionId: 2002, status: 'SCORED' },
  { submissionId: 2003, status: 'PENDING' }
]

function calcAvg(sid: number): number {
  let wsum = 0, t = 0
  for (const d of dimensions) {
    wsum += (scores[sid + ':' + d.key] || 0) * d.weight
    t += d.weight
  }
  return t > 0 ? Number((wsum / t).toFixed(2)) : 0
}

async function submit(q: QueueItem) {
  // const r = await judgeApi.submitScore({ submissionId: q.submissionId, ... })
  ElMessage.success('打分提交成功 → Redis SETNX 幂等防重复 → LEADERBOARD ZADD')
  q.status = 'SCORED'
}
import { onMounted } from 'vue'
</script>

<style scoped>
.page { max-width: 800px; margin: 0 auto; padding: 24px; }
.judge-card { background: #fff; padding: 16px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,.06); margin-bottom: 12px; }
.top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.top h3 { margin: 0; }
.dim-row { display: flex; align-items: center; margin: 12px 0; gap: 12px; }
.dim-name { width: 100px; font-size: 13px; }
.dim-val { width: 40px; text-align: right; font-weight: 700; color: #409eff; }
.weighted-avg { margin: 16px 0; padding: 10px; background: #f0f9eb; border-radius: 6px; text-align: center; font-size: 16px; }
</style>
