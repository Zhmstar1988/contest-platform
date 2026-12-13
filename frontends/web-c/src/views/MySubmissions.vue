<template>
  <div class="page">
    <h2>我的提交</h2>
    <div class="list">
      <div v-for="s in subs" :key="s.id" class="sub-card" :class="{ flagged: s.similarityFlagged }">
        <div class="top">
          <h3>SUB-{{ s.id }}</h3>
          <div class="badges">
            <el-tag :type="flagType(s.similarityFlagged)">{{ flagText(s.similarityFlagged) }}</el-tag>
            <el-tag :type="judgeStatusType(s.judgeStatus)">{{ s.judgeStatus }}</el-tag>
          </div>
        </div>
        <p>SimHash: <code>{{ s.simhash }}</code>
          <span v-if="s.similarityFlagged">⚠️ 最近 Hamming 距离: {{ s.simhashHamming }} (similar_to={{ s.similarToId }})</span>
        </p>
        <div class="meta">
          📝 版本: v{{ s.version }} | 🏅 评委打分: {{ s.judgeCount }}/{{ s.judgeTotal }} |
          📅 {{ s.createTime }}
        </div>
        <div class="actions">
          <el-button size="small" :disabled="s.status === 'JUDGING' || s.status === 'SCORED'" @click="resubmit(s)">重提交</el-button>
          <el-button size="small" @click="$router.push(`/project/upload`)">查看历史版本</el-button>
          <el-button size="small" @click="checkSimilarity(s)">🛠️ 查重检测</el-button>
        </div>
      </div>
    </div>
    <el-empty v-if="!subs.length" description="暂无提交, 去报名一个竞赛吧!" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { ElMessage } from 'element-plus'
import { submissionApi } from '@/api/submission'

interface Submission {
  id: number; version: number; simhash: string; similarityFlagged: number;
  simhashHamming?: number; similarToId?: number; judgeCount: number; judgeTotal: number;
  judgeStatus: string; status: string; createTime: string
}

const subs = ref<Submission[]>([])

onMounted(async () => {
  try { subs.value = (await submissionApi.listMine()) as Submission[] }
  catch { subs.value = mockSubs }
})

const mockSubs: Submission[] = [
  { id: 1001, version: 2, simhash: 'a3f9c4b1e2d87f60', similarityFlagged: 0, judgeCount: 3, judgeTotal: 3, judgeStatus: 'SCORED', status: 'SCORED', createTime: '2025-10-01' },
  { id: 1002, version: 1, simhash: 'b7e2a9c1f5d38470', similarityFlagged: 1, simhashHamming: 28, similarToId: 1001, judgeCount: 1, judgeTotal: 3, judgeStatus: 'PENDING', status: 'SIMILARITY_REVIEW', createTime: '2025-10-05' }
]

function flagType(f: number) { return f ? 'danger' : 'success' }
function flagText(f: number) { return f ? '⚠️ SIMILARITY_FLAGGED' : '✅ 原创' }
function judgeStatusType(s: string) { return { PENDING: 'info', SCORED: 'success' }[s] || 'info' }
function resubmit(s: Submission) { ElMessage.info(`Resubmit SUB-${s.id}, version + 1`) }
function checkSimilarity(s: Submission) { ElMessage.info(`调用 /api/submissions/${s.id}/similarity`) }
</script>

<style scoped>
.page { max-width: 800px; margin: 0 auto; padding: 24px; }
.sub-card { background: #fff; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,.06); padding: 16px; margin-bottom: 12px; border-left: 4px solid #67c23a; }
.sub-card.flagged { border-left-color: #f56c6c; background: #fef0f0; }
.top { display: flex; justify-content: space-between; align-items: center; }
.top h3 { margin: 0; }
.badges { display: flex; gap: 8px; }
.meta { color: #888; font-size: 12px; margin: 8px 0; }
.actions { display: flex; gap: 10px; }
code { background: #f4f4f5; padding: 2px 6px; border-radius: 3px; font-size: 12px; }
</style>
