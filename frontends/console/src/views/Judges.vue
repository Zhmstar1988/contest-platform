<template>
  <a-card title="评委管理">
    <a-alert type="info" :closable="false" style="margin-bottom:12px">
      📊 平衡指标: Min/Max Load —— judge_assign.lua 会优先选最小负载的评委
    </a-alert>
    <a-table :columns="cols" :data-source="list" row-key="id">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'load'">
          <a-progress :percent="Math.round(record.load / maxLoad * 100)" :status="record.load >= maxLoad ? 'exception' : 'active'" />
          <span style="margin-top:4px;display:block;font-size:12px;color:#999">{{ record.load }} / {{ maxLoad }}</span>
        </template>
        <template v-if="column.key === 'balance'">
          <span class="balance-indicator">
            🟢 Min Load: {{ minLoad }} &nbsp; 🟡 Max Load: {{ maxLoad }} &nbsp; 📊 Spread: {{ maxLoad - minLoad }}
          </span>
        </template>
      </template>
    </a-table>
  </a-card>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue'
const list = ref([
  { id: 1, name: '张教授', area: 'AI', load: 8 },
  { id: 2, name: '李副教授', area: '前端', load: 5 },
  { id: 3, name: '王讲师', area: '后端', load: 6 },
  { id: 4, name: '赵博士', area: '算法', load: 3 },
  { id: 5, name: '陈专家', area: '架构', load: 7 }
])
const loads = computed(() => list.value.map(x => x.load))
const minLoad = computed(() => Math.min(...loads.value))
const maxLoad = computed(() => Math.max(...loads.value))
const cols = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '评委', dataIndex: 'name', key: 'name', width: 120 },
  { title: '专长领域', dataIndex: 'area', key: 'area', width: 120 },
  { title: '负载 (次)', key: 'load', width: 200 },
  { title: '平衡指示', key: 'balance' }
]
</script>

<style scoped>
.balance-indicator { font-family: monospace; font-size: 12px; }
</style>
