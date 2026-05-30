<template>
  <div style="min-height:100vh;background:#f0f2f5;display:flex;align-items:center;justify-content:center;">
    <div style="background:#fff;border-radius:8px;box-shadow:0 2px 8px rgba(0,0,0,0.1);padding:40px;width:100%;max-width:400px;">
      <h1 style="text-align:center;font-size:24px;font-weight:bold;margin-bottom:8px;">新鼎电炉科技</h1>
      <p style="text-align:center;color:#8c8c8c;margin-bottom:32px;">管理后台</p>
      <a-form :model="form" @finish="handleLogin" layout="vertical">
        <a-form-item label="账号" name="username" :rules="[{required:true,message:'请输入账号'}]">
          <a-input v-model:value="form.username" size="large" placeholder="请输入账号" />
        </a-form-item>
        <a-form-item label="密码" name="password" :rules="[{required:true,message:'请输入密码'}]">
          <a-input-password v-model:value="form.password" size="large" placeholder="请输入密码" />
        </a-form-item>
        <a-form-item>
          <a-button type="primary" html-type="submit" size="large" block :loading="loading">登录</a-button>
        </a-form-item>
      </a-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { useRouter } from 'vue-router';
import { message } from 'ant-design-vue';
import api from '../api';

const router = useRouter();
const loading = ref(false);
const form = reactive({ username: '', password: '' });

async function handleLogin() {
  loading.value = true;
  try {
    const res = await api.post('/admin/login', form);
    localStorage.setItem('admin_token', res.data.token);
    message.success('登录成功');
    router.push('/');
  } catch {
    // handled by interceptor
  } finally {
    loading.value = false;
  }
}
</script>
