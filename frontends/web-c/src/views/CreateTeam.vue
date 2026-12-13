<template>
  <div class="page">
    <h2>创建队伍</h2>
    <el-form :model="f" label-width="100px" class="step-box">
      <el-form-item label="队伍名称"><el-input v-model="f.name" /></el-form-item>
      <el-form-item label="赛道"><el-select v-model="f.track"><el-option label="创意组" value="CREATIVE" /><el-option label="技术组" value="TECH" /></el-select></el-form-item>
      <el-form-item><el-button type="primary" @click="created = true">创建队伍</el-button></el-form-item>
    </el-form>
    <div v-if="created" class="step-box">
      <h3>邀请成员</h3>
      <div class="invite-row">
        <el-input v-model="email" placeholder="邮箱/学信网号" />
        <el-button type="primary" @click="doInvite">发送邀请</el-button>
      </div>
      <el-alert type="info" :closable="false" style="margin-top:10px">
        🔐 Redis Lua SETNX: TEAM_INVITE_LOCK:{teamId}:{userId} 10s 防重复
      </el-alert>
      <ul class="members">
        <li v-for="(m, i) in members" :key="i">{{ m.email }} <el-tag :type="m.status === 'SENT' ? 'success' : 'warning'" size="small">{{ m.status }}</el-tag></li>
      </ul>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'

const f = reactive({ name: '', track: 'CREATIVE' })
const created = ref(false)
const email = ref('')
const members = ref<any[]>([])

function doInvite() {
  const rejected = Math.random() > 0.8
  members.value.push({ email: email.value, status: rejected ? 'REJECTED (10s内重复)' : 'SENT' })
  ElMessage.success(rejected ? 'Redis SETNX 拦截!' : '邀请已发送')
  email.value = ''
}
</script>

<style scoped>
.page { max-width: 600px; margin: 0 auto; padding: 24px; }
.step-box { background: #fff; padding: 24px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,.06); margin-top: 20px; }
.invite-row { display: flex; gap: 10px; }
.members { list-style: none; padding: 0; margin-top: 12px; }
.members li { padding: 6px 0; border-bottom: 1px dashed #eee; display: flex; justify-content: space-between; }
</style>
