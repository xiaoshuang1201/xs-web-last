<template>
  <div>
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px;">
      <h2 style="font-size:20px;font-weight:bold;">FAQ 问答管理</h2>
      <a-button type="primary" @click="openForm(null)">新增 FAQ</a-button>
    </div>
    <a-table :columns="columns" :data-source="faqs" :loading="loading" row-key="index" size="middle">
      <template #bodyCell="{column,record}">
        <template v-if="column.key==='q'"><span style="display:block;max-width:300px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">{{record.question}}</span></template>
        <template v-if="column.key==='a'"><span style="display:block;max-width:400px;overflow:hidden;text-overflow:ellipsis;white-space:nowrap;">{{record.answer}}</span></template>
        <template v-if="column.key==='action'">
          <a-space>
            <a type="link" @click="openForm(record)">编辑</a>
            <a-popconfirm title="确认删除此FAQ？" @confirm="handleDelete(record.index)"><a type="link" danger>删除</a></a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
    <a-modal :open="formOpen" :title="editing?'编辑FAQ':'新增FAQ'" @ok="handleSubmit" @cancel="formOpen=false" :confirm-loading="submitting" width="640px">
      <a-form layout="vertical">
        <a-form-item label="问题" required><a-textarea v-model:value="form.question" :rows="2" /></a-form-item>
        <a-form-item label="答案" required><a-textarea v-model:value="form.answer" :rows="4" /></a-form-item>
        <a-row :gutter="16">
          <a-col :span="12"><a-form-item label="分类"><a-input v-model:value="form.category" /></a-form-item></a-col>
          <a-col :span="12"><a-form-item label="关键词(逗号分隔)"><a-input v-model:value="form.keywords" /></a-form-item></a-col>
        </a-row>
      </a-form>
    </a-modal>
  </div>
</template>

<script setup lang="ts">
import { ref,reactive,onMounted } from 'vue';
import { message } from 'ant-design-vue';
import api from '../../api';

const columns=[{title:'问题',key:'q'},{title:'答案',key:'a'},{title:'分类',dataIndex:'category',key:'category',width:100},{title:'操作',key:'action',width:150}];
const faqs=ref([]);
const loading=ref(false);
const formOpen=ref(false);
const editing=ref<any>(null);
const submitting=ref(false);
const form=reactive({question:'',answer:'',category:'',keywords:''});

async function fetchFaqs(){loading.value=true;try{const r=await api.get('/admin/faq');faqs.value=r.data.map((item:any,i:number)=>({...item,index:i}));}finally{loading.value=false}}

function openForm(rec:any){editing.value=rec;if(rec){form.question=rec.question||'';form.answer=rec.answer||'';form.category=rec.category||'';form.keywords=rec.keywords||'';}else{form.question='';form.answer='';form.category='';form.keywords='';}formOpen.value=true;}

async function handleSubmit(){submitting.value=true;try{const p={question:form.question,answer:form.answer,category:form.category,keywords:form.keywords};if(editing.value) await api.put(`/admin/faq/${editing.value.index}`,p);else await api.post('/admin/faq',p);message.success('保存成功');formOpen.value=false;fetchFaqs();}finally{submitting.value=false}}

async function handleDelete(i:number){await api.delete(`/admin/faq/${i}`);message.success('删除成功');fetchFaqs();}

onMounted(fetchFaqs);
</script>
