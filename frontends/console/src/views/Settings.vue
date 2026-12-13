<template>
  <a-card title="系统设置">
    <a-tabs v-model:activeKey="tab">
      <a-tab-pane key="sentinel" tab="🛡️ Sentinel 规则">
        <a-alert type="info" :closable="false" style="margin-bottom:12px">流量保护 / 降级规则 JSON 编辑器</a-alert>
        <a-textarea v-model:value="sentinelJson" :rows="12" style="font-family:monospace" />
        <div style="margin-top:8px">
          <a-button type="primary" @click="saveSentinel">💾 保存</a-button>
        </div>
      </a-tab-pane>
      <a-tab-pane key="gray" tab="🟡 灰度开关">
        <a-form layout="vertical">
          <a-form-item label="竞赛灰度开关 (白名单)">
            <a-input-number v-model:value="gray.contestWhitelist" :min="0" />
          </a-form-item>
          <a-form-item label="功能灰度 (0-100%)">
            <a-slider v-model:value="gray.featurePercent" :marks="{ 0: '0%', 25: '25%', 50: '50%', 75: '75%', 100: '100%' }" />
          </a-form-item>
          <a-form-item label="Emergentency Stop">
            <a-switch v-model:checked="gray.emergencyStop" />
            <span v-if="gray.emergencyStop" style="color:#f5222d;margin-left:8px">⚠️ 已触发, 所有写入接口拒绝</span>
          </a-form-item>
        </a-form>
      </a-tab-pane>
      <a-tab-pane key="similarity" tab="🔍 查重阈值">
        <a-form layout="vertical">
          <a-form-item label="SimHash Hamming 相似度阈值 (默认 30)">
            <a-slider v-model:value="similarity.threshold" :min="10" :max="50" :marks="{ 15: '15', 20: '20', 25: '25', 30: '30', 35: '35', 40: '40' }" />
            <p style="margin-top:8px;color:#888">
              Hamming distance ≤ {{ similarity.threshold }} 被判定为相似<br/>
              <strong>越低越严格</strong>: 15 几乎相同, 30 高度相似, 40 弱相关
            </p>
          </a-form-item>
          <a-form-item label="是否开启自动标记">
            <a-switch v-model:checked="similarity.autoFlag" />
          </a-form-item>
          <a-form-item label="自动 DISQUALIFIED (而不是 SIMILARITY_REVIEW)">
            <a-switch v-model:checked="similarity.autoDisqualify" />
          </a-form-item>
        </a-form>
      </a-tab-pane>
      <a-tab-pane key="infra" tab="⚙️ 基础设施状态">
        <a-descriptions bordered>
          <a-descriptions-item label="Nacos">🟢 healthy</a-descriptions-item>
          <a-descriptions-item label="Seata TC">🟢 healthy (store=MySQL)</a-descriptions-item>
          <a-descriptions-item label="RocketMQ">🟢 brokers=3</a-descriptions-item>
          <a-descriptions-item label="Redis Cluster">🟢 6 nodes</a-descriptions-item>
          <a-descriptions-item label="ClickHouse">🟢 replicas=2</a-descriptions-item>
          <a-descriptions-item label="MySQL ShardingSphere">🟢 4db4tbl</a-descriptions-item>
          <a-descriptions-item label="MinIO">🟢 buckets=5</a-descriptions-item>
          <a-descriptions-item label="Elasticsearch">🟢 nodes=3</a-descriptions-item>
        </a-descriptions>
      </a-tab-pane>
    </a-tabs>
  </a-card>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { message } from 'ant-design-vue'

const tab = ref('sentinel')
const sentinelJson = ref(`[
  { "resource": "submission.create", "grade": "FlowRule", "count": 100, "intervalSec": 1 },
  { "resource": "judge.assign", "grade": "FlowRule", "count": 10, "intervalSec": 60 },
  { "resource": "leaderboard.update", "grade": "DegradeRule", "minRt": 200, "fallback": "mock" }
]`)
const gray = reactive({ contestWhitelist: 0, featurePercent: 10, emergencyStop: false })
const similarity = reactive({ threshold: 30, autoFlag: true, autoDisqualify: false })

function saveSentinel() { message.success('Sentinel 规则已下发到 Nacos') }
</script>
