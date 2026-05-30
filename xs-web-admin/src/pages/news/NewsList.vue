<template>
  <div>
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px;">
      <h2 style="font-size:20px;font-weight:bold;">新闻管理</h2>
      <a-button type="primary" @click="openForm(null)">新增新闻</a-button>
    </div>
    <a-table :columns="columns" :data-source="newsList" :loading="loading" row-key="id" size="middle">
      <template #bodyCell="{column,record}">
        <template v-if="column.key==='publishedAt'">{{ fmt(record.publishedAt) }}</template>
        <template v-if="column.key==='action'">
          <a-space>
            <a type="link" @click="openForm(record)">编辑</a>
            <a-popconfirm title="确认删除此新闻？" @confirm="handleDelete(record.id)"><a type="link" danger>删除</a></a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
    <NewsForm v-model:open="formOpen" :record="editing" @saved="fetchNews" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import api from '../../api';
import NewsForm from './NewsForm.vue';

const columns=[{title:'标题',dataIndex:'title',key:'title'},{title:'发布时间',key:'publishedAt',width:180},{title:'操作',key:'action',width:150}];
const newsList=ref([]);
const loading=ref(false);
const formOpen=ref(false);
const editing=ref<any>(null);

function fmt(d:string){return d?new Date(d).toLocaleString('zh-CN'):'';}

async function fetchNews(){loading.value=true;try{const r=await api.get('/admin/news');newsList.value=r.data}finally{loading.value=false}}

function openForm(r:any){editing.value=r?{...r}:null;formOpen.value=true;}

async function handleDelete(id:number){await api.delete(`/admin/news/${id}`);message.success('删除成功');fetchNews();}

onMounted(fetchNews);
</script>
