<template>
  <a-card title="队伍管理">
    <a-table :columns="cols" :data-source="list" row-key="id">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key === 'members'">
          <a-avatar-group>
            <a-avatar v-for="m in record.members" :key="m" :size="24">{{ m[0] }}</a-avatar>
          </a-avatar-group>
        </template>
        <template v-if="column.key === 'qualErrors'">
          <a-tag v-for="e in record.errors" :key="e" color="red">{{ e }}</a-tag>
          <a-tag v-if="!record.errors?.length" color="green">✅ 合规</a-tag>
        </template>
      </template>
    </a-table>
  </a-card>
</template>

<script setup lang="ts">
import { ref } from 'vue'
const list = ref([
  { id: 1, name: 'Alpha', members: ['张', '李', '王', '赵'], errors: [] },
  { id: 2, name: 'Beta', members: ['钱', '孙', '周'], errors: ['GRADE_OUT_OF_RANGE'] },
  { id: 3, name: 'Gamma', members: ['吴', '郑'], errors: ['PREVIOUS_WINNER_BLOCKED'] }
])
const cols = [
  { title: 'ID', dataIndex: 'id', key: 'id', width: 60 },
  { title: '队伍名', dataIndex: 'name', key: 'name', width: 120 },
  { title: '成员', key: 'members', width: 200 },
  { title: '资格校验', key: 'qualErrors' }
]
</script>
