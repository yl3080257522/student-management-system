<template>
  <div class="login-page">
    <div class="login-panel">
      <h1>学生信息管理系统</h1>
      <p class="sub">院校教务 · 成绩 · 通知一体化管理</p>
      <el-form :model="form" @keyup.enter="onSubmit">
        <el-form-item>
          <el-input v-model="form.username" placeholder="用户名" prefix-icon="User" size="large" />
        </el-form-item>
        <el-form-item>
          <el-input v-model="form.password" type="password" show-password placeholder="密码" prefix-icon="Lock" size="large" />
        </el-form-item>
        <el-button type="primary" size="large" style="width:100%" :loading="loading" @click="onSubmit">登录</el-button>
      </el-form>
      <div class="tips">
        <div>演示账号（密码均为 admin123）</div>
        <div>管理员 admin · 教师 teacher1 · 学生 student1</div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { useUserStore } from '@/stores/user'

const router = useRouter()
const user = useUserStore()
const loading = ref(false)
const form = reactive({ username: 'admin', password: 'admin123' })

async function onSubmit() {
  if (!form.username || !form.password) {
    ElMessage.warning('请输入用户名和密码')
    return
  }
  loading.value = true
  try {
    await user.login(form)
    ElMessage.success('登录成功')
    router.push('/dashboard')
  } finally {
    loading.value = false
  }
}
</script>

<style scoped>
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background:
    radial-gradient(circle at 20% 20%, rgba(21,152,149,0.25), transparent 40%),
    radial-gradient(circle at 80% 0%, rgba(26,95,122,0.35), transparent 45%),
    linear-gradient(160deg, #0b3a4a, #1a5f7a 45%, #f0f4f8 45%);
}
.login-panel {
  width: 420px;
  background: rgba(255,255,255,0.96);
  border-radius: 16px;
  padding: 36px 32px;
  box-shadow: 0 20px 50px rgba(11,58,74,0.25);
}
h1 {
  margin: 0;
  font-size: 26px;
  color: #0b3a4a;
}
.sub {
  margin: 8px 0 28px;
  color: #6a7f8c;
  font-size: 14px;
}
.tips {
  margin-top: 20px;
  font-size: 12px;
  color: #7a8b97;
  line-height: 1.7;
}
</style>
