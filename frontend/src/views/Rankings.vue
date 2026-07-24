<template>
  <div class="page-card">
    <h3 class="page-title">成绩排名</h3>

    <div class="filter-bar">
      <el-radio-group v-model="mode" @change="onModeChange">
        <el-radio-button label="course">单科成绩</el-radio-button>
        <el-radio-button label="total">总分 / 平均分</el-radio-button>
        <el-radio-button label="ugAvg">本科生四年平均分</el-radio-button>
        <el-radio-button label="pgAvg">研究生三年平均分</el-radio-button>
      </el-radio-group>
    </div>

    <div class="filter-bar">
      <el-select
        v-if="!user.isStudent"
        v-model="filters.collegeId"
        clearable
        placeholder="学院"
        style="width:180px"
        @change="onCollegeChange"
      >
        <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>

      <el-select
        v-if="!user.isStudent && !isProgramMode"
        v-model="filters.classId"
        clearable
        placeholder="班级"
        style="width:180px"
      >
        <el-option v-for="c in filteredClasses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>

      <el-select
        v-if="mode === 'course'"
        v-model="filters.courseId"
        clearable
        filterable
        placeholder="课程"
        style="width:220px"
      >
        <el-option
          v-for="c in filteredCourses"
          :key="c.id"
          :label="`${c.name}（${c.code}）`"
          :value="c.id"
        />
      </el-select>

      <el-input
        v-if="!isProgramMode"
        v-model="filters.examTerm"
        placeholder="学期"
        clearable
        style="width:160px"
      />

      <el-select v-if="mode === 'total' || isProgramMode" v-model="filters.sortBy" style="width:140px">
        <el-option label="按平均分" value="avg" />
        <el-option label="按总分" value="total" />
      </el-select>

      <el-select v-model="filters.orderAsc" style="width:120px">
        <el-option :value="false" label="从高到低" />
        <el-option :value="true" label="从低到高" />
      </el-select>

      <el-button type="primary" @click="loadRank">查询排名</el-button>
      <el-button @click="resetFilters">重置</el-button>
    </div>

    <el-alert
      v-if="hint"
      :title="hint"
      type="info"
      show-icon
      :closable="false"
      style="margin-bottom:12px"
    />

    <el-table v-if="mode === 'course'" :data="courseRank" border empty-text="暂无数据，请选择课程后查询">
      <el-table-column prop="rankNo" label="名次" width="80" />
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="studentName" label="姓名" width="100" />
      <el-table-column prop="collegeName" label="学院" />
      <el-table-column prop="className" label="班级" />
      <el-table-column prop="courseName" label="课程" />
      <el-table-column prop="score" label="成绩" width="100" sortable />
      <el-table-column prop="examTerm" label="学期" width="140" />
    </el-table>

    <el-table v-else :data="totalRank" border empty-text="暂无数据，请调整筛选条件后查询">
      <el-table-column prop="rankNo" label="名次" width="80" />
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="studentName" label="姓名" width="100" />
      <el-table-column prop="collegeName" label="学院" />
      <el-table-column prop="divisionName" label="学部" width="110" />
      <el-table-column prop="className" label="班级" />
      <el-table-column prop="totalScore" label="总分" width="100" sortable />
      <el-table-column prop="avgScore" label="平均分" width="100" sortable />
      <el-table-column prop="courseCount" label="科目数" width="90" />
      <el-table-column v-if="isProgramMode" prop="programYears" label="学制" width="80" />
    </el-table>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref } from 'vue'
import { ElMessage } from 'element-plus'
import http from '@/utils/http'
import { useUserStore } from '@/stores/user'

const user = useUserStore()
const mode = ref('course')
const courses = ref([])
const colleges = ref([])
const classes = ref([])
const courseRank = ref([])
const totalRank = ref([])

const filters = reactive({
  collegeId: null,
  classId: null,
  courseId: null,
  examTerm: '2024-2025-1',
  sortBy: 'avg',
  orderAsc: false
})

const isProgramMode = computed(() => mode.value === 'ugAvg' || mode.value === 'pgAvg')

const filteredClasses = computed(() => {
  if (!filters.collegeId) return classes.value
  return classes.value.filter(c => c.collegeId === filters.collegeId)
})

const filteredCourses = computed(() => {
  if (!filters.collegeId) return courses.value
  return courses.value.filter(c => c.collegeId === filters.collegeId)
})

const hint = computed(() => {
  const orderText = filters.orderAsc ? '从低到高' : '从高到低'
  if (mode.value === 'course') {
    return `当前：单科排名，可按学院/班级/课程筛选，排序：${orderText}`
  }
  if (mode.value === 'ugAvg') {
    return `当前：本科生学部累计平均分排名（学制4年，统计全部已有成绩），可按学院筛选，排序：${orderText}`
  }
  if (mode.value === 'pgAvg') {
    return `当前：研究生学部累计平均分排名（学制3年，统计全部已有成绩），可按学院筛选，排序：${orderText}`
  }
  const sortText = filters.sortBy === 'total' ? '总分' : '平均分'
  return `当前：综合排名（按${sortText}），可按学院/班级/学期筛选，排序：${orderText}`
})

async function loadOptions() {
  courses.value = (await http.get('/courses/all')).data || []
  if (!user.isStudent) {
    colleges.value = (await http.get('/colleges/all')).data || []
    classes.value = (await http.get('/classes/all')).data || []
  }
  if (!filters.courseId && courses.value.length) {
    filters.courseId = courses.value[0].id
  }
}

function onCollegeChange() {
  filters.classId = null
  if (filters.courseId && !filteredCourses.value.some(c => c.id === filters.courseId)) {
    filters.courseId = filteredCourses.value[0]?.id || null
  }
}

function onModeChange() {
  courseRank.value = []
  totalRank.value = []
  if (isProgramMode.value) {
    filters.sortBy = 'avg'
  }
  loadRank()
}

function resetFilters() {
  filters.collegeId = null
  filters.classId = null
  filters.courseId = courses.value[0]?.id || null
  filters.examTerm = '2024-2025-1'
  filters.sortBy = 'avg'
  filters.orderAsc = false
  loadRank()
}

async function loadRank() {
  if (mode.value === 'course') {
    if (!filters.courseId) {
      ElMessage.warning('请先选择课程')
      courseRank.value = []
      return
    }
    const res = await http.get('/scores/rank/course', {
      params: {
        courseId: filters.courseId,
        examTerm: filters.examTerm || null,
        collegeId: filters.collegeId,
        classId: filters.classId,
        orderAsc: filters.orderAsc
      }
    })
    courseRank.value = res.data || []
    return
  }

  const params = {
    collegeId: filters.collegeId,
    sortBy: filters.sortBy,
    orderAsc: filters.orderAsc
  }
  if (mode.value === 'ugAvg') {
    params.programAvg = true
    params.divisionCode = 'UG'
  } else if (mode.value === 'pgAvg') {
    params.programAvg = true
    params.divisionCode = 'PG'
  } else {
    params.examTerm = filters.examTerm || null
    params.classId = filters.classId
  }
  const res = await http.get('/scores/rank/total', { params })
  totalRank.value = res.data || []
}

onMounted(async () => {
  await loadOptions()
  await loadRank()
})
</script>
