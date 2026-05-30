<template>
  <div>
    <h2 style="font-size:20px;font-weight:bold;margin-bottom:24px;">仪表盘</h2>
    <a-spin :spinning="loading">
      <a-row :gutter="16">
        <a-col :span="6">
          <a-card><a-statistic title="产品总数" :value="data.productCount" suffix="个">
            <template #prefix><appstore-outlined /></template>
          </a-statistic></a-card>
        </a-col>
        <a-col :span="6">
          <a-card><a-statistic title="新闻总数" :value="data.newsCount" suffix="篇">
            <template #prefix><read-outlined /></template>
          </a-statistic></a-card>
        </a-col>
        <a-col :span="6">
          <a-card><a-statistic title="今日询价" :value="data.todayInquiryCount" suffix="条">
            <template #prefix><mail-outlined /></template>
          </a-statistic></a-card>
        </a-col>
        <a-col :span="6">
          <a-card><a-statistic title="待处理报修" :value="data.pendingRepairCount" suffix="条" :value-style="{color: data.pendingRepairCount>0?'#cf1322':undefined}">
            <template #prefix><tool-outlined /></template>
          </a-statistic></a-card>
        </a-col>
      </a-row>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted } from 'vue';
import { AppstoreOutlined, ReadOutlined, MailOutlined, ToolOutlined } from '@ant-design/icons-vue';
import api from '../api';
const loading=ref(false);
const data=reactive({productCount:0,newsCount:0,todayInquiryCount:0,pendingRepairCount:0});
onMounted(async()=>{loading.value=true;try{const r=await api.get('/admin/dashboard');Object.assign(data,r.data)}finally{loading.value=false}});
</script>
