<template>
  <a-card title="审计日志 (audit_log)">
    <a-timeline>
      <a-timeline-item v-for="(log, i) in logs" :key="i" :color="log.level">
        <div class="time">{{ log.time }} · trace={{ log.trace }}</div>
        <div class="main">
          <a-tag>{{ log.module }}</a-tag>
          <a-tag color="blue">{{ log.action }}</a-tag>
          → {{ log.detail }}
        </div>
      </a-timeline-item>
    </a-timeline>
  </a-card>
</template>

<script setup lang="ts">
import { ref } from 'vue'
const logs = ref([
  { time: '2025-11-01 14:23:11', trace: 'tx-abc-123', module: 'SUBMISSION', action: 'CREATE', detail: 'contest=101 team=1 simhash=a3f9...', level: 'blue' },
  { time: '2025-11-01 14:22:55', trace: 'tx-abc-122', module: 'SIMHASH', action: 'FLAG', detail: 'Hamming=28 ≤ 30 → SIMILARITY_REVIEW', level: 'orange' },
  { time: '2025-11-01 14:22:40', trace: 'tx-abc-121', module: 'JUDGE', action: 'ASSIGN', detail: '3 judges/submission, maxLoad=17', level: 'green' }
])
</script>

<style scoped>
.time { font-size: 12px; color: #999; font-family: monospace; }
.main { margin: 4px 0; }
</style>
