<template>
  <div class="page-card">
    <div class="filter-bar" style="justify-content:space-between">
      <h3 class="page-title" style="margin:0">我的信息</h3>
      <el-button type="primary" @click="exportScores" :disabled="!info">导出成绩单</el-button>
    </div>
    <el-descriptions v-if="info" :column="2" border>
      <el-descriptions-item label="学号">{{ info.studentNo }}</el-descriptions-item>
      <el-descriptions-item label="姓名">{{ info.name }}</el-descriptions-item>
      <el-descriptions-item label="性别">{{ info.gender }}</el-descriptions-item>
      <el-descriptions-item label="年级">{{ info.grade }}</el-descriptions-item>
      <el-descriptions-item label="院校">{{ info.universityName }}</el-descriptions-item>
      <el-descriptions-item label="学院">{{ info.collegeName }}</el-descriptions-item>
      <el-descriptions-item label="专业">{{ info.majorName }}</el-descriptions-item>
      <el-descriptions-item label="班级">{{ info.className }}</el-descriptions-item>
      <el-descriptions-item label="电话">{{ info.phone }}</el-descriptions-item>
      <el-descriptions-item label="平均分">{{ info.avgScore }}</el-descriptions-item>
      <el-descriptions-item label="总分">{{ info.totalScore }}</el-descriptions-item>
    </el-descriptions>

    <h3 class="page-title" style="margin-top:24px">各科成绩</h3>
    <el-table :data="scoreList" border>
      <el-table-column prop="courseCode" label="课程代码" width="120" />
      <el-table-column prop="courseName" label="课程名称" />
      <el-table-column prop="examTerm" label="学期" width="140" />
      <el-table-column prop="score" label="成绩" width="100" />
    </el-table>

    <h3 class="page-title" style="margin-top:24px">修改密码</h3>
    <el-form label-width="90px" style="max-width:420px">
      <el-form-item label="原密码"><el-input v-model="pwd.oldPassword" type="password" show-password /></el-form-item>
      <el-form-item label="新密码"><el-input v-model="pwd.newPassword" type="password" show-password /></el-form-item>
      <el-form-item>
        <el-button type="primary" @click="changePwd">保存密码</el-button>
      </el-form-item>
    </el-form>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '@/utils/http'
import { exportStudentScoresCsv } from '@/utils/exportCsv'

const info = ref(null)
const scoreList = ref([])
const pwd = reactive({ oldPassword: '', newPassword: '' })

async function load() {
  const res = await http.get('/students/me/profile')
  info.value = res.data
  const scores = await http.get('/scores')
  scoreList.value = scores.data || []
}

function exportScores() {
  if (!info.value) return
  exportStudentScoresCsv(info.value, scoreList.value)
  ElMessage.success('成绩单已导出')
}

async function changePwd() {
  await http.post('/auth/password', pwd)
  ElMessage.success('密码已修改')
  pwd.oldPassword = ''
  pwd.newPassword = ''
}

onMounted(load)
</script>
