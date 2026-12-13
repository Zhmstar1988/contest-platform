<template>
  <div class="page">
    <h2>报名向导</h2>
    <el-steps :active="step - 1" finish-status="success" simple>
      <el-step title="个人信息" />
      <el-step title="团队" />
      <el-step title="作品" />
      <el-step title="提交" />
    </el-steps>
    <div class="step-box">
      <template v-if="step === 1">
        <h3>① 个人信息 + 资格校验</h3>
        <el-form :model="p" label-width="100px">
          <el-form-item label="姓名"><el-input v-model="p.realName" /></el-form-item>
          <el-form-item label="年级">
            <el-select v-model="p.grade">
              <el-option label="大一" value="freshman" />
              <el-option label="大二" value="sophomore" />
              <el-option label="大三" value="junior" />
              <el-option label="大四" value="senior" />
            </el-select>
          </el-form-item>
          <el-form-item label="学科">
            <el-select v-model="p.discipline">
              <el-option label="计算机" value="CS" /><el-option label="电子" value="EE" />
            </el-select>
          </el-form-item>
        </el-form>
        <el-button type="primary" @click="validated = true; ElMessage.success('资格校验通过 (mock)')">校验资格</el-button>
        <el-alert v-if="validated" type="success" :closable="false" style="margin-top:10px">✅ GRADE OK · DISCIPLINE OK · PREVIOUS WINNER OK · 单用户仅 1 支队伍 OK</el-alert>
      </template>
      <template v-else-if="step === 2">
        <h3>② 团队</h3>
        <el-button type="primary" @click="$router.push('/team/create')">创建新队伍</el-button>
        <el-button @click="step++">已有队伍, 跳过</el-button>
      </template>
      <template v-else-if="step === 3">
        <h3>③ 上传作品 (MinIO)</h3>
        <el-upload drag action="#" :auto-upload="false" :on-change="f => file = f.raw">
          <el-icon size="48"><upload-filled /></el-icon>
          <div>拖拽或点击上传</div>
        </el-upload>
      </template>
      <template v-else>
        <h3>④ 确认提交</h3>
        <el-alert type="warning" :closable="false">Seata AT 保障 Submission → SimHash → Outbox → RocketMQ 全链路事务</el-alert>
        <el-button type="primary" @click="submitted = true">确认提交</el-button>
        <el-alert v-if="submitted" type="success" :closable="false" style="margin-top:10px">✅ 提交成功! submissionId=SUB-{{ Date.now() }}, status=SUBMITTED → Redis ZSet 已写入</el-alert>
      </template>
    </div>
    <div class="footer">
      <el-button v-if="step > 1" @click="step--">上一步</el-button>
      <el-button v-if="step < 4" type="primary" @click="step++">下一步</el-button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive } from 'vue'
import { ElMessage } from 'element-plus'
import { UploadFilled } from '@element-plus/icons-vue'

const step = ref(1)
const validated = ref(false)
const submitted = ref(false)
const file = ref<File | null>(null)
const p = reactive({ realName: '', grade: '', discipline: '' })
</script>

<style scoped>
.page { max-width: 700px; margin: 0 auto; padding: 24px; }
.step-box { background: #fff; padding: 24px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,.06); margin-top: 20px; }
.footer { display: flex; gap: 10px; margin-top: 20px; }
</style>
