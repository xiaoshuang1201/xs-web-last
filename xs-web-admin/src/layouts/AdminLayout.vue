<template>
  <a-layout style="min-height:100vh;">
    <a-layout-sider v-model:collapsed="collapsed" collapsible breakpoint="lg">
      <div style="color:#fff;text-align:center;padding:16px 0;font-weight:bold;font-size:18px;white-space:nowrap;overflow:hidden;">
        {{ collapsed ? '新鼎' : '新鼎电炉管理后台' }}
      </div>
      <a-menu theme="dark" mode="inline" :selected-keys="[currentKey]" @click="handleMenuClick">
        <a-menu-item key="dashboard">
          <dashboard-outlined /><span>仪表盘</span>
        </a-menu-item>
        <a-sub-menu key="products">
          <template #title><appstore-outlined /><span>产品管理</span></template>
          <a-menu-item key="products/list">产品列表</a-menu-item>
        </a-sub-menu>
        <a-sub-menu key="news">
          <template #title><read-outlined /><span>新闻管理</span></template>
          <a-menu-item key="news/list">新闻列表</a-menu-item>
        </a-sub-menu>
        <a-sub-menu key="agent">
          <template #title><robot-outlined /><span>Agent 管理</span></template>
          <a-menu-item key="agent/faq">FAQ 管理</a-menu-item>
          <a-menu-item key="agent/prompt">Prompt 编辑</a-menu-item>
        </a-sub-menu>
        <a-menu-item key="inquiries">
          <mail-outlined /><span>询价记录</span>
        </a-menu-item>
        <a-menu-item key="repairs">
          <tool-outlined /><span>报修记录</span>
        </a-menu-item>
      </a-menu>
    </a-layout-sider>
    <a-layout>
      <a-layout-header style="background:#fff;padding:0 24px;display:flex;justify-content:space-between;align-items:center;border-bottom:1px solid #f0f0f0;">
        <span style="color:#8c8c8c;font-size:14px;">欢迎回来</span>
        <a-button type="link" danger @click="handleLogout">退出登录</a-button>
      </a-layout-header>
      <a-layout-content style="margin:24px;padding:24px;background:#fff;border-radius:8px;">
        <router-view />
      </a-layout-content>
    </a-layout>
  </a-layout>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import { useRouter, useRoute } from 'vue-router';
import { DashboardOutlined, AppstoreOutlined, ReadOutlined, RobotOutlined, MailOutlined, ToolOutlined } from '@ant-design/icons-vue';

const router = useRouter();
const route = useRoute();
const collapsed = ref(false);

const currentKey = computed(() => {
  const p = route.path;
  if (p === '/') return 'dashboard';
  if (p.startsWith('/products')) return 'products/list';
  if (p.startsWith('/news')) return 'news/list';
  if (p.startsWith('/agent/faq')) return 'agent/faq';
  if (p.startsWith('/agent/prompt')) return 'agent/prompt';
  if (p.startsWith('/inquiries')) return 'inquiries';
  if (p.startsWith('/repairs')) return 'repairs';
  return 'dashboard';
});

const menuMap: Record<string,string> = {
  dashboard:'/', 'products/list':'/products', 'news/list':'/news',
  'agent/faq':'/agent/faq', 'agent/prompt':'/agent/prompt',
  inquiries:'/inquiries', repairs:'/repairs',
};

function handleMenuClick({key}:{key:string}) {
  const p = menuMap[key]; if (p) router.push(p);
}

function handleLogout() {
  localStorage.removeItem('admin_token');
  router.push('/login');
}
</script>
