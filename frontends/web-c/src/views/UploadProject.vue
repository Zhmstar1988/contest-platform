<template>
  <div class="page">
    <h2>上传作品</h2>
    <el-upload drag :on-change="onFile" :show-file-list="false">
      <el-icon class="el-icon--upload" size="48"><upload-filled /></el-icon>
      <div class="el-upload__text">将作品文件拖到此处, 或<em>点击上传</em></div>
      <template #tip>
        <div class="el-upload__tip">支持 zip / rar / pdf / docx, 最大 500MB (MinIO)</div>
      </template>
    </el-upload>

    <div v-if="file" class="upload-result">
      <div class="file-info">
        📄 {{ file.name }} · {{ (file.size / 1024 / 1024).toFixed(2) }} MB
        <el-progress :percentage="progress" :status="progress === 100 ? 'success' : ''" />
      </div>
      <!-- SimHash 相似度指示器 -->
      <div class="simhash-badge" :class="{ green: similarity < 20, yellow: similarity >= 20 && similarity < 30, red: similarity >= 30 }">
        SimHash 相似度指数: <strong>{{ similarity }}</strong>
        <span v-if="similarity >= 30"> ⚠️ 疑似重复 (Hamming ≥ 30)</span>
        <span v-else> ✅ 原创 (Hamming < 30)</span>
      </div>
    </div>

    <div v-if="similarSubs.length" class="similar-list">
      <h4>🔍 可能相似的作品 (Top 5)</h4>
      <table>
        <thead><tr><th>作品ID</th><th>Hamming 距离</th><th>操作</th></tr></thead>
        <tbody>
          <tr v-for="s in similarSubs" :key="s.id">
            <td>{{ s.id }}</td><td>{{ s.hamming }}</td>
            <td><el-link type="primary" :href="`/submissions/${s.id}`">查看</el-link></td>
          </tr>
        </tbody>
      </table>
    </div>

    <el-button type="primary" :disabled="progress < 100" @click="$router.push('/submissions')">确认提交</el-button>
  </div>
</template>

<script setup lang="ts">
import { ref } from 'vue'
import { UploadFilled } from '@element-plus/icons-vue'

const file = ref<File | null>(null)
const progress = ref(0)
const similarity = ref(12)
const similarSubs = ref<any[]>([])

function onFile(f: any) {
  file.value = f.raw
  // 模拟上传 + SimHash 查重
  let p = 0
  const t = setInterval(() => {
    p += 10
    progress.value = p
    if (p >= 100) {
      clearInterval(t)
      similarity.value = Math.floor(Math.random() * 40)
      if (similarity.value >= 20) {
        similarSubs.value = [
          { id: 'SUB-' + (1000 + Math.floor(Math.random() * 50)), hamming: similarity.value + 2 },
          { id: 'SUB-' + (1000 + Math.floor(Math.random() * 50)), hamming: similarity.value + 5 },
          { id: 'SUB-' + (1000 + Math.floor(Math.random() * 50)), hamming: similarity.value + 8 }
        ]
      }
    }
  }, 300)
}
</script>

<style scoped>
.page { max-width: 800px; margin: 0 auto; padding: 24px; }
.upload-result { margin-top: 20px; background: #fff; padding: 20px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,.06); }
.file-info { margin-bottom: 12px; }
.simhash-badge { padding: 12px; border-radius: 6px; text-align: center; font-size: 14px; }
.simhash-badge.green { background: #f0f9eb; color: #67c23a; border: 1px solid #67c23a; }
.simhash-badge.yellow { background: #fdf6ec; color: #e6a23c; border: 1px solid #e6a23c; }
.simhash-badge.red { background: #fef0f0; color: #f56c6c; border: 1px solid #f56c6c; }
.similar-list { margin-top: 20px; background: #fff; padding: 20px; border-radius: 10px; box-shadow: 0 2px 10px rgba(0,0,0,.06); }
table { width: 100%; border-collapse: collapse; margin-top: 10px; }
th, td { padding: 8px; text-align: left; border-bottom: 1px solid #eee; }
</style>
