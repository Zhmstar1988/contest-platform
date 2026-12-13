<template>
  <a-card title="排行榜 BI (ClickHouse / Redis Snapshot)">
    <a-space style="margin-bottom:12px;flex-wrap:wrap">
      <a-date-picker show-time placeholder="起始日期" />
      <a-date-picker show-time placeholder="截止日期" />
      <a-select v-model:value="dim" style="width:120px">
        <a-select-option value="TRACK">赛道</a-select-option>
        <a-select-option value="GLOBAL">全部</a-select-option>
        <a-select-option value="GRADE">年级</a-select-option>
      </a-select>
      <a-button type="primary">🔍 查询</a-button>
      <a-button>⬇️ 下载 Excel</a-button>
    </a-space>
    <a-alert type="info" :closable="false" style="margin-bottom:12px">
      🧠 SQL: SELECT * FROM final_leaderboard WHERE contest_id = ? AND track = ? GROUP BY ? ORDER BY score DESC LIMIT 100
    </a-alert>
    <a-table :columns="cols" :data-source="data" row-key="id" :pagination="{ pageSize: 20 }" bordered />
  </a-card>
</template>

<script setup lang="ts">
import { ref } from 'vue'
const dim = ref('TRACK')
const cols = [
  { title: '排名', dataIndex: 'rank', key: 'rank', width: 80 },
  { title: '队伍', dataIndex: 'name', key: 'name' },
  { title: '加权总分', dataIndex: 'score', key: 'score', width: 120, sorter: true },
  { title: '数据源', dataIndex: 'source', key: 'source', width: 120 }
]
const data = ref([
  { rank: 1, name: 'Team Alpha', score: 95.2, source: 'ClickHouse' },
  { rank: 2, name: 'Team Beta', score: 92.8, source: 'ClickHouse' },
  { rank: 3, name: 'Team Gamma', score: 91.5, source: 'Redis Real-Time' }
])
</script>
