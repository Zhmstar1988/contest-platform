<template>
  <a-card title="作品管理">
    <a-alert type="info" :closable="false" style="margin-bottom:12px">
      🎨 SimHash 64-bit 查重 —— 阈值 Hamming ≤ {{ similarityThreshold }} (可在 Settings 修改)
    </a-alert>
    <a-table :columns="columns" :data-source="projects" :pagination="{ pageSize: 10 }" row-key="id">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'simhash'">
          <code>{{ record.simhash || '-' }}</code>
        </template>
        <template v-if="column.key === 'similarity'">
          <a-button size="small" type="primary" @click="runSimilarity(record)">🔍 查重检测</a-button>
          <div v-if="record.similarityResult" class="similarity-result">
            <p v-for="s in record.similarityResult.top5" :key="s.subId">
              vs SUB-{{ s.subId }}: Hamming = <strong :class="s.hamming <= 30 ? 'green' : 'red'">{{ s.hamming }}</strong>
            </p>
          </div>
        </template>
      </template>
    </a-table>
  </a-card>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { message } from 'ant-design-vue'

const similarityThreshold = 30
const projects = ref([
  { id: 1, title: '智能垃圾分类系统', version: 3, simhash: 'a3f9c4b1e2d87f60' },
  { id: 2, title: '校园导航机器人', version: 1, simhash: 'b7e2a9c1f5d38470' }
])

const columns = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '作品名称', dataIndex: 'title', key: 'title' },
  { title: '版本', dataIndex: 'version', key: 'version', width: 80 },
  { title: 'SimHash 16-hex', key: 'simhash', width: 180 },
  { title: '查重 (Hamming)', key: 'similarity', width: 280 }
]

function runSimilarity(p: any) {
  message.info(`调用 /api/submissions/{id}/similarity → 计算 Hamming 距离`)
  // 模拟结果
  p.similarityResult = {
    top5: Array.from({ length: 5 }, (_, i) => ({ subId: 1000 + i, hamming: Math.floor(Math.random() * 60) + 5 }))
  }
}
</script>

<style scoped>
.similarity-result { margin-top: 8px; font-size: 12px; }
.similarity-result p { margin: 2px 0; }
.green { color: #52c41a; }
.red { color: #f5222d; font-weight: 700; }
</style>
