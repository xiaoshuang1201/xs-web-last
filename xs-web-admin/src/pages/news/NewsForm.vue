<template>
  <a-modal :open="open" :title="record?'编辑新闻':'新增新闻'" @ok="handleSubmit" @cancel="$emit('update:open',false)" :confirm-loading="submitting" width="720px">
    <a-form :model="form" layout="vertical">
      <a-form-item label="标题" required><a-input v-model:value="form.title" /></a-form-item>
      <a-form-item label="摘要"><a-textarea v-model:value="form.summary" :rows="2" /></a-form-item>
      <a-form-item label="正文" required><a-textarea v-model:value="form.content" :rows="8" /></a-form-item>
      <a-row :gutter="16">
        <a-col :span="16"><a-form-item label="封面图URL"><a-input v-model:value="form.coverUrl" /></a-form-item></a-col>
        <a-col :span="8"><a-form-item label="发布时间"><a-date-picker v-model:value="form.publishedAt" show-time style="width:100%;" /></a-form-item></a-col>
      </a-row>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue';
import { message } from 'ant-design-vue';
import dayjs from 'dayjs';
import api from '../../api';

const props=defineProps<{open:boolean;record:any}>();
const emit=defineEmits(['update:open','saved']);
const submitting=ref(false);
const form=reactive({title:'',summary:'',content:'',coverUrl:'',publishedAt:null as any});

watch(()=>props.record,(val)=>{
  if(val){form.title=val.title||'';form.summary=val.summary||'';form.content=val.content||'';form.coverUrl=val.coverUrl||'';form.publishedAt=val.publishedAt?dayjs(val.publishedAt):null;}
  else{form.title='';form.summary='';form.content='';form.coverUrl='';form.publishedAt=null;}
},{immediate:true});

async function handleSubmit(){
  submitting.value=true;
  try{
    const payload={title:form.title,summary:form.summary,content:form.content,coverUrl:form.coverUrl,publishedAt:form.publishedAt?form.publishedAt.toISOString():null};
    if(props.record?.id) await api.put(`/admin/news/${props.record.id}`,payload);
    else await api.post('/admin/news',payload);
    message.success(props.record?'更新成功':'新增成功');
    emit('update:open',false);emit('saved');
  }finally{submitting.value=false;}
}
</script>
