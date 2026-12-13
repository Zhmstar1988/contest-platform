<template>
  <div class="page">
    <h2>全部竞赛</h2>
    <div class="filters">
      <el-select v-model="f.category" placeholder="分类" clearable>
        <el-option v-for="c in catList" :key="c" :label="c" :value="c" />
      </el-select>
      <el-select v-model="f.status" placeholder="状态" clearable>
        <el-option label="报名中" value="REGISTERING" />
        <el-option label="进行中" value="SUBMITTING" />
        <el-option label="评审中" value="JUDGING" />
        <el-option label="已结束" value="FINISHED" />
      </el-select>
      <el-select v-model="sort" placeholder="排序">
        <el-option label="热度" value="hot" />
        <el-option label="报名截止" value="deadline" />
      </el-select>
    </div>
    <div class="grid">
      <div v-for="c in filtered" :key="c.id" class="card" @click="$router.push(`/contests/${c.id}`)">
        <div class="cover"></div>
        <div class="info">
          <h3>{{ c.name }}</h3>
          <div class="tags">
            <el-tag size="small" type="info">{{ c.category }}</el-tag>
            <el-tag size="small" type="success">{{ c.level }}</el-tag>
            <el-tag size="small" :type="statusTag(c.status)">{{ c.status }}</el-tag>
          </div>
          <p class="desc">{{ c.description?.slice(0, 80) }}...</p>
          <div class="meta">🔥 {{ c.hotScore || 0 }} · 📅 {{ c.registrationDeadline }}</div>
        </div>
      </div>
    </div>
    <el-empty v-if="!filtered.length" description="没有符合条件的竞赛" />
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, computed, onMounted } from 'vue'
import { contestApi } from '@/api/contest'

const list = ref<any[]>([])
const catList = ['all', 'innovation', 'programming', 'robotics', 'design', 'essay']
const f = reactive({ category: '', status: '' })
const sort = ref('hot')

onMounted(async () => {
  try { list.value = (await contestApi.list()) as any[] } catch {}
})

const filtered = computed(() => {
  let arr = list.value
  if (f.category) arr = arr.filter(c => c.category === f.category)
  if (f.status) arr = arr.filter(c => c.status === f.status)
  if (sort.value === 'hot') arr = [...arr].sort((a, b) => (b.hotScore || 0) - (a.hotScore || 0))
  else arr = [...arr].sort((a, b) => new Date(b.registrationDeadline).getTime() - new Date(a.registrationDeadline).getTime())
  return arr
})

function statusTag(s: string) {
  return { REGISTERING: 'primary', SUBMITTING: 'warning', JUDGING: 'danger', FINISHED: 'info' }[s] || 'info'
}
</script>

<style scoped>
.page { max-width: 1200px; margin: 0 auto; padding: 24px; }
.filters { display: flex; gap: 12px; margin-bottom: 20px; }
.grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(280px, 1fr)); gap: 16px; }
.card { background: #fff; border-radius: 10px; overflow: hidden; box-shadow: 0 2px 10px rgba(0,0,0,.06); cursor: pointer; transition: transform .2s; }
.card:hover { transform: translateY(-4px); }
.cover { height: 140px; background: linear-gradient(135deg,#667eea,#764ba2); }
.info { padding: 12px 14px; }
h3 { margin: 0 0 6px; }
.tags { display: flex; gap: 6px; margin-bottom: 8px; }
.desc { margin: 0 0 8px; color: #666; font-size: 13px; }
.meta { font-size: 12px; color: #888; }
</style>
