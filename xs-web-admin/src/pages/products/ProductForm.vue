<template>
  <a-modal :open="open" :title="record?'编辑产品':'新增产品'" @ok="handleSubmit" @cancel="$emit('update:open',false)" :confirm-loading="submitting" width="640px">
    <a-form :model="form" layout="vertical">
      <a-row :gutter="16">
        <a-col :span="12"><a-form-item label="产品名称" required><a-input v-model:value="form.name" /></a-form-item></a-col>
        <a-col :span="12"><a-form-item label="型号" required><a-input v-model:value="form.model" /></a-form-item></a-col>
      </a-row>
      <a-row :gutter="16">
        <a-col :span="8"><a-form-item label="分类"><a-input v-model:value="form.category" /></a-form-item></a-col>
        <a-col :span="8"><a-form-item label="功率范围"><a-input v-model:value="form.powerRange" placeholder="如:100kW-2000kW" /></a-form-item></a-col>
        <a-col :span="8"><a-form-item label="频率范围"><a-input v-model:value="form.frequencyRange" placeholder="如:500Hz-8000Hz" /></a-form-item></a-col>
      </a-row>
      <a-form-item label="电压"><a-input v-model:value="form.voltage" /></a-form-item>
      <a-form-item label="产品描述"><a-textarea v-model:value="form.description" :rows="3" /></a-form-item>
      <a-form-item label="产品特性(JSON)"><a-textarea v-model:value="form.features" :rows="2" placeholder='["特性1","特性2"]' /></a-form-item>
      <a-form-item label="详细参数(JSON)"><a-textarea v-model:value="form.specs" :rows="2" placeholder='[{"name":"电压","value":"380V"}]' /></a-form-item>
      <a-row :gutter="16">
        <a-col :span="16"><a-form-item label="图片URL"><a-input v-model:value="form.imageUrl" /></a-form-item></a-col>
        <a-col :span="8"><a-form-item label="排序"><a-input-number v-model:value="form.sortOrder" :min="0" style="width:100%;" /></a-form-item></a-col>
      </a-row>
    </a-form>
  </a-modal>
</template>

<script setup lang="ts">
import { reactive, ref, watch } from 'vue';
import { message } from 'ant-design-vue';
import api from '../../api';

const props = defineProps<{open:boolean; record:any}>();
const emit = defineEmits(['update:open','saved']);
const submitting = ref(false);
const form = reactive<Record<string,any>>({
  name:'',model:'',category:'',powerRange:'',frequencyRange:'',
  voltage:'',description:'',features:'',specs:'',imageUrl:'',sortOrder:0,
});

watch(()=>props.record, (val)=>{
  if(val){ Object.keys(form).forEach(k=>{(form as any)[k]=val[k]??(k==='sortOrder'?0:'')}); }
  else{ Object.keys(form).forEach(k=>{(form as any)[k]=(k==='sortOrder'?0:'')}); }
}, {immediate:true});

async function handleSubmit(){
  submitting.value=true;
  try{
    const payload={...form};
    if(props.record?.id) await api.put(`/admin/products/${props.record.id}`,payload);
    else await api.post('/admin/products',payload);
    message.success(props.record?'更新成功':'新增成功');
    emit('update:open',false); emit('saved');
  }finally{submitting.value=false;}
}
</script>
