<template>
  <el-container class="layout">
    <el-aside width="220px" class="aside">
      <div class="brand">学生信息管理</div>
      <el-menu :default-active="route.path" router background-color="#0b3a4a" text-color="#d7e8ef" active-text-color="#57c5b6" class="side-menu">
        <el-menu-item index="/dashboard">
          <el-icon><DataAnalysis /></el-icon>
          <span>数据概览</span>
        </el-menu-item>
        <el-menu-item v-if="user.isAdmin" index="/universities">
          <el-icon><School /></el-icon>
          <span>院校管理</span>
        </el-menu-item>
        <el-menu-item v-if="user.isAdmin" index="/colleges">
          <el-icon><OfficeBuilding /></el-icon>
          <span>学院管理</span>
        </el-menu-item>
        <el-menu-item v-if="user.isAdmin" index="/majors">
          <el-icon><Collection /></el-icon>
          <span>专业管理</span>
        </el-menu-item>
        <el-menu-item v-if="user.isAdmin" index="/classes">
          <el-icon><Grid /></el-icon>
          <span>班级管理</span>
        </el-menu-item>
        <el-menu-item v-if="user.isAdmin || user.isTeacher" index="/students">
          <el-icon><User /></el-icon>
          <span>学生管理</span>
        </el-menu-item>
        <el-menu-item v-if="user.isAdmin" index="/teachers">
          <el-icon><Avatar /></el-icon>
          <span>教师管理</span>
        </el-menu-item>
        <el-menu-item v-if="user.isAdmin || user.isTeacher" index="/courses">
          <el-icon><Reading /></el-icon>
          <span>课程管理</span>
        </el-menu-item>
        <el-menu-item index="/scores">
          <el-icon><Document /></el-icon>
          <span>{{ user.isStudent ? '我的成绩' : '成绩管理' }}</span>
        </el-menu-item>
        <el-menu-item index="/rankings">
          <el-icon><Trophy /></el-icon>
          <span>成绩排名</span>
        </el-menu-item>
        <el-menu-item index="/notices">
          <el-icon><Bell /></el-icon>
          <span>教务通知</span>
        </el-menu-item>
        <el-menu-item v-if="user.isStudent" index="/profile">
          <el-icon><UserFilled /></el-icon>
          <span>我的信息</span>
        </el-menu-item>
      </el-menu>
      <div class="aside-footer">
        <img class="wechat-qr" src="/wechat-qr.png" alt="微信二维码" />
      </div>
    </el-aside>
    <el-container>
      <el-header class="header">
        <div class="header-title">{{ route.meta.title || '学生信息管理系统' }}</div>
        <div class="header-center">
          <span>微信：{{ contact.wechatName }}</span>
          <span class="header-sep">|</span>
          <span>手机：{{ contact.phone }}</span>
        </div>
        <div class="header-right">
          <span>{{ user.realName || user.username }}（{{ roleLabel }}）</span>
          <el-button link type="primary" @click="onLogout">退出</el-button>
        </div>
      </el-header>
      <el-main class="main">
        <router-view />
      </el-main>
    </el-container>
  </el-container>
</template>

<script setup>
import { computed } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'

const route = useRoute()
const router = useRouter()
const user = useUserStore()

/** 请按需修改为你的真实微信名与手机号 */
const contact = {
  wechatName: '待填写',
  phone: '待填写'
}

const roleLabel = computed(() => {
  if (user.role === 'ADMIN') return '管理员'
  if (user.role === 'TEACHER') return '教师'
  if (user.role === 'STUDENT') return '学生'
  return user.role
})

function onLogout() {
  user.logout()
  router.push('/login')
}
</script>

<style scoped>
.layout { height: 100vh; }
.aside {
  background: #0b3a4a;
  color: #fff;
  display: flex;
  flex-direction: column;
  height: 100vh;
  overflow: hidden;
}
.brand {
  height: 60px;
  flex-shrink: 0;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  letter-spacing: 1px;
  border-bottom: 1px solid rgba(255,255,255,0.08);
}
.side-menu {
  flex: 1;
  overflow-y: auto;
  border-right: none;
}
.aside-footer {
  flex-shrink: 0;
  padding: 12px 16px 16px;
  border-top: 1px solid rgba(255,255,255,0.08);
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 8px;
}
.wechat-qr {
  width: 140px;
  height: 140px;
  object-fit: contain;
  background: #fff;
  border-radius: 8px;
  padding: 6px;
}
.header {
  position: relative;
  background: #fff;
  display: flex;
  align-items: center;
  justify-content: space-between;
  border-bottom: 1px solid #e8eef2;
}
.header-title { font-size: 16px; font-weight: 600; z-index: 1; }
.header-center {
  position: absolute;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  align-items: center;
  gap: 12px;
  color: #506070;
  font-size: 14px;
  white-space: nowrap;
}
.header-sep { color: #c0c8d0; }
.header-right { display: flex; gap: 12px; align-items: center; color: #506070; z-index: 1; }
.main { padding: 20px; }
</style>
