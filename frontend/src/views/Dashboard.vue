<template>
  <div>
    <div class="stat-grid">
      <div class="stat-item"><div class="label">学院数量</div><div class="value">{{ data.collegeCount || 0 }}</div></div>
      <div class="stat-item"><div class="label">教师总数</div><div class="value">{{ data.teacherCount || 0 }}</div></div>
      <div class="stat-item"><div class="label">班级总数</div><div class="value">{{ data.classCount || 0 }}</div></div>
      <div class="stat-item"><div class="label">学生总数</div><div class="value">{{ data.studentCount || 0 }}</div></div>
      <div class="stat-item"><div class="label">专业总数</div><div class="value">{{ data.majorCount || 0 }}</div></div>
      <div class="stat-item"><div class="label">通知数量</div><div class="value">{{ data.noticeCount || 0 }}</div></div>
    </div>

    <el-row :gutter="16">
      <el-col :span="12">
        <div class="page-card">
          <h3 class="page-title">男女比例</h3>
          <p>男生：{{ data.maleCount || 0 }}　女生：{{ data.femaleCount || 0 }}</p>
          <el-progress :percentage="malePercent" :stroke-width="16" status="success" />
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card">
          <h3 class="page-title">成绩分布</h3>
          <el-table :data="data.scoreDistribution || []" size="small">
            <el-table-column prop="levelName" label="等级" />
            <el-table-column prop="cnt" label="人数" />
          </el-table>
        </div>
      </el-col>
    </el-row>

    <el-row :gutter="16" style="margin-top:16px">
      <el-col :span="12">
        <div class="page-card">
          <h3 class="page-title">各学院人数</h3>
          <el-table :data="data.collegeStudentStats || []" size="small">
            <el-table-column prop="name" label="学院" />
            <el-table-column prop="studentCount" label="学生数" width="100" />
          </el-table>
        </div>
      </el-col>
      <el-col :span="12">
        <div class="page-card">
          <h3 class="page-title">最新通知</h3>
          <el-table :data="data.recentNotices || []" size="small" @row-click="goNotice">
            <el-table-column prop="title" label="标题" />
            <el-table-column prop="createdAt" label="时间" width="180" />
          </el-table>
        </div>
      </el-col>
    </el-row>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive } from 'vue'
import { useRouter } from 'vue-router'
import http from '@/utils/http'

const router = useRouter()
const data = reactive({})

const malePercent = computed(() => {
  const total = (data.maleCount || 0) + (data.femaleCount || 0)
  if (!total) return 0
  return Math.round((data.maleCount / total) * 100)
})

async function load() {
  const res = await http.get('/stats/dashboard')
  Object.assign(data, res.data || {})
}

function goNotice() {
  router.push('/notices')
}

onMounted(load)
</script>
