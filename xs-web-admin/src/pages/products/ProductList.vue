<template>
  <div>
    <div style="display:flex;justify-content:space-between;align-items:center;margin-bottom:16px;">
      <h2 style="font-size:20px;font-weight:bold;">产品管理</h2>
      <a-button type="primary" @click="openForm(null)">新增产品</a-button>
    </div>
    <a-table :columns="columns" :data-source="products" :loading="loading" row-key="id" size="middle">
      <template #bodyCell="{ column, record }">
        <template v-if="column.key==='action'">
          <a-space>
            <a type="link" @click="openForm(record)">编辑</a>
            <a-popconfirm title="确认删除此产品？" @confirm="handleDelete(record.id)">
              <a type="link" danger>删除</a>
            </a-popconfirm>
          </a-space>
        </template>
      </template>
    </a-table>
    <ProductForm v-model:open="formOpen" :record="editing" @saved="fetchProducts" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
import { message } from 'ant-design-vue';
import api from '../../api';
import ProductForm from './ProductForm.vue';

const columns = [
  { title:'名称', dataIndex:'name', key:'name' },
  { title:'型号', dataIndex:'model', key:'model' },
  { title:'分类', dataIndex:'category', key:'category' },
  { title:'功率范围', dataIndex:'powerRange', key:'powerRange' },
  { title:'操作', key:'action', width:150 },
];

const products = ref([]);
const loading = ref(false);
const formOpen = ref(false);
const editing = ref<any>(null);

async function fetchProducts() {
  loading.value = true;
  try { const r = await api.get('/admin/products'); products.value = r.data; }
  finally { loading.value = false; }
}

function openForm(r:any) { editing.value = r ? {...r} : null; formOpen.value = true; }

async function handleDelete(id:number) {
  await api.delete(`/admin/products/${id}`);
  message.success('删除成功');
  fetchProducts();
}

onMounted(fetchProducts);
</script>
