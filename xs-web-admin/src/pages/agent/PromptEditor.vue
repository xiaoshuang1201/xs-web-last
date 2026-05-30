<template>
  <div>
    <h2 style="font-size:20px;font-weight:bold;margin-bottom:16px;">System Prompt 编辑</h2>
    <p style="color:#8c8c8c;margin-bottom:16px;">自定义智能客服的 System Prompt。留空则使用默认 Prompt（根据产品数据库自动生成）。</p>
    <a-spin :spinning="loading">
      <a-textarea v-model:value="prompt" :rows="15" placeholder="输入自定义 System Prompt..." />
      <div style="margin-top:16px;">
        <a-button type="primary" @click="handleSave" :loading="saving">保存</a-button>
        <a-button style="margin-left:8px;" @click="handleReset">恢复默认</a-button>
      </div>
    </a-spin>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import api from '../../api';
const prompt=ref(''),loading=ref(false),saving=ref(false);
onMounted(async()=>{loading.value=true;try{const r=await api.get('/admin/prompt');prompt.value=r.data.prompt||''}finally{loading.value=false}});
async function handleSave(){saving.value=true;try{await api.put('/admin/prompt',{prompt:prompt.value});message.success('保存成功')}finally{saving.value=false}}
function handleReset(){prompt.value='';}
</script>
