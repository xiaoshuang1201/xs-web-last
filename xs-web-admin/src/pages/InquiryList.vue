<template>
  <div>
    <h2 style="font-size:20px;font-weight:bold;margin-bottom:16px;">询价记录</h2>
    <a-table :columns="columns" :data-source="inquiries" :loading="loading" row-key="id" size="middle">
      <template #bodyCell="{column,record}">
        <template v-if="column.key==='createdAt'">{{fmt(record.createdAt)}}</template>
        <template v-if="column.key==='status'"><a-tag :color="record.status==='pending'?'orange':'green'">{{record.status==='pending'?'待处理':'已处理'}}</a-tag></template>
      </template>
    </a-table>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import api from '../api';
const columns=[{title:'公司',dataIndex:'company',key:'company'},{title:'联系人',dataIndex:'name',key:'name'},{title:'电话',dataIndex:'phone',key:'phone'},{title:'产品型号',dataIndex:'productModel',key:'productModel'},{title:'需求描述',dataIndex:'description',key:'description',ellipsis:true},{title:'状态',key:'status',width:100},{title:'提交时间',key:'createdAt',width:180}];
const inquiries=ref([]),loading=ref(false);
function fmt(d:string){return d?new Date(d).toLocaleString('zh-CN'):'';}
onMounted(async()=>{loading.value=true;try{const r=await api.get('/admin/inquiries');inquiries.value=r.data}finally{loading.value=false}});
</script>
