<template>
  <a-layout style="min-height:100vh">
    <a-layout-sider v-model:collapsed="collapsed" collapsible>
      <div class="logo">🏆 竞赛控制台</div>
      <a-menu theme="dark" mode="inline" :selected-keys="[route.path]" @click="onMenuClick">
        <a-menu-item key="/dashboard"><DashboardOutlined />仪表盘</a-menu-item>
        <a-menu-item key="/contests"><TrophyOutlined />竞赛管理</a-menu-item>
        <a-menu-item key="/teams"><TeamOutlined />队伍管理</a-menu-item>
        <a-menu-item key="/projects"><FileOutlined />作品管理</a-menu-item>
        <a-menu-item key="/submissions"><SendOutlined />提交管理</a-menu-item>
        <a-menu-item key="/judging"><AuditOutlined />评审</a-menu-item>
        <a-menu-item key="/judges"><UserOutlined />评委管理</a-menu-item>
        <a-menu-item key="/leaderboard"><BarChartOutlined />排行榜 BI</a-menu-item>
        <a-menu-item key="/audit"><FileProtectOutlined />审计日志</a-menu-item>
        <a-menu-item key="/settings"><SettingOutlined />系统设置</a-menu-item>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header style="background:#fff;display:flex;align-items:center;padding:0 24px;border-bottom:1px solid #f0f0f0">
        <h3 style="margin:0">{{ currentTitle }}</h3>
        <a-dropdown style="margin-left:auto">
          <a-button>管理员 ▾</a-button>
          <template #overlay>
            <a-menu>
              <a-menu-item>个人中心</a-menu-item>
              <a-menu-item>退出</a-menu-item>
            </a-menu>
          </template>
        </a-dropdown>
      </a-layout-header>
      <a-layout-content style="margin:16px 24px 0">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { computed, ref } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import {
  DashboardOutlined, TrophyOutlined, TeamOutlined, FileOutlined, SendOutlined,
  AuditOutlined, UserOutlined, BarChartOutlined, FileProtectOutlined, SettingOutlined
} from '@ant-design/icons-vue'

const route = useRoute()
const router = useRouter()
const collapsed = ref(false)
const currentTitle = computed(() => (route.meta.title as string) || '')
function onMenuClick({ key }: { key: string }) { router.push(key) }
</script>

<style>
.logo { color: #fff; font-size: 18px; text-align: center; padding: 16px; font-weight: 700; }
body { margin: 0; font-family: -apple-system, BlinkMacSystemFont, 'Segoe UI', Roboto, sans-serif; }
</style>
