<template>
  <a-card title="评审工作台">
    <a-space style="margin-bottom:12px">
      <a-button type="primary" @click="runAssign">🔄 执行分配 (Round-Robin + Lua 负载均衡)</a-button>
      <a-select v-model="contestId" placeholder="选择竞赛" style="width:200px">
        <a-select-option :value="101">全国程序设计大赛</a-select-option>
        <a-select-option :value="102">创新设计挑战赛</a-select-option>
      </a-select>
    </a-space>
    <a-alert type="info" :closable="false" style="margin-bottom:12px">
      评分维度: 创意度 (30%) + 技术实现 (40%) + 完成度 (30%) —— 打分后 Redis SETNX 幂等防重复
    </a-alert>
    <a-table :columns="cols" :data-source="subQueue" row-key="id" size="small">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'judges'">
          <a-tag v-for="j in record.assignedJudges" :key="j" :color="record.scoredJudges.includes(j) ? 'green' : 'orange'">JUDGE-{{ j }}</a-tag>
        </template>
        <template v-if="column.key === 'score'">
          <a-progress :percent="Math.round(record.scoredJudges.length / 3 * 100)" :status="record.scoredJudges.length === 3 ? 'success' : 'active'" />
        </template>
      </template>
    </a-table>
  </a-card>
</template>

<script setup lang="ts">
import { ref } from 'vue'
const contestId = ref(101)
const subQueue = ref([
  { id: 'SUB-1001', assignedJudges: [1, 2, 3], scoredJudges: [1, 2, 3] },
  { id: 'SUB-1002', assignedJudges: [4, 5, 1], scoredJudges: [4] },
  { id: 'SUB-1003', assignedJudges: [2, 3, 5], scoredJudges: [] }
])
const cols = [
  { title: 'Submission', dataIndex: 'id', key: 'id', width: 130 },
  { title: '分配评委', key: 'judges', width: 200 },
  { title: '打分进度', key: 'score', width: 160 }
]
function runAssign() { console.log('assigning judges with balanced Lua') }
</script>
