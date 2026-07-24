<template>
  <div>
    <div class="page-card" style="margin-bottom:16px">
      <div class="header-row">
        <div class="header-left">
          <h3 class="page-title" style="margin:0">{{ college?.name || '学院详情' }}</h3>
          <el-tag v-if="college" type="info">{{ college.code }}</el-tag>
          <el-radio-group
            v-if="divisions.length"
            v-model="activeDivisionId"
            size="small"
            @change="onDivisionChange"
          >
            <el-radio-button
              v-for="d in sortedDivisions"
              :key="d.id"
              :label="d.id"
            >
              {{ displayDivisionName(d) }}
            </el-radio-button>
          </el-radio-group>
        </div>
        <el-button @click="router.push('/colleges')">返回学院列表</el-button>
      </div>
      <el-descriptions v-if="college" :column="4" border>
        <el-descriptions-item label="学院代码">{{ college.code }}</el-descriptions-item>
        <el-descriptions-item label="院校ID">{{ college.universityId }}</el-descriptions-item>
        <el-descriptions-item label="专业数">{{ majorsAll.length }}</el-descriptions-item>
        <el-descriptions-item label="学生总数">{{ studentTotalAll }}</el-descriptions-item>
      </el-descriptions>
    </div>

    <div class="page-card">
      <el-tabs v-model="tab">
        <el-tab-pane label="全部部门" name="departments">
          <el-table :data="departments" border>
            <el-table-column prop="name" label="部门名称" />
            <el-table-column prop="code" label="部门代码" width="140" />
            <el-table-column label="教师数" width="100">
              <template #default="{ row }">{{ teacherCountByDept(row.id) }}</template>
            </el-table-column>
            <el-table-column label="操作" width="160">
              <template #default="{ row }">
                <el-button link type="primary" @click="viewDeptTeachers(row)">查看教师</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="全部教师" name="teachers">
          <div class="filter-bar">
            <el-select v-model="teacherQuery.departmentId" clearable placeholder="部门" style="width:180px">
              <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
            </el-select>
            <el-input v-model="teacherQuery.name" placeholder="姓名" clearable style="width:120px" />
            <el-input v-model="teacherQuery.title" placeholder="职称" clearable style="width:120px" />
            <el-date-picker
              v-model="teacherQuery.hireRange"
              type="daterange"
              value-format="YYYY-MM-DD"
              start-placeholder="入职起"
              end-placeholder="入职止"
              style="width:260px"
            />
            <el-button type="primary" @click="loadTeachers">查询</el-button>
          </div>
          <el-table :data="teachers" border>
            <el-table-column prop="teacherNo" label="工号" width="120" />
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column prop="gender" label="性别" width="70" />
            <el-table-column prop="title" label="职称" width="120" />
            <el-table-column label="所属部门" width="160">
              <template #default="{ row }">{{ deptName(row.departmentId) }}</template>
            </el-table-column>
            <el-table-column prop="hireDate" label="入职时间" width="130" />
            <el-table-column prop="phone" label="电话" />
          </el-table>
          <el-pagination
            class="mt"
            layout="total, prev, pager, next"
            :total="teacherTotal"
            v-model:current-page="teacherQuery.page"
            @current-change="loadTeachers"
          />
        </el-tab-pane>

        <el-tab-pane label="学部专业" name="majors">
          <el-table :data="majors" border>
            <el-table-column prop="name" label="专业名称" />
            <el-table-column prop="code" label="专业代码" width="140" />
            <el-table-column label="操作" width="160">
              <template #default="{ row }">
                <el-button link type="primary" @click="viewMajorStudents(row)">查看学生</el-button>
              </template>
            </el-table-column>
          </el-table>
        </el-tab-pane>

        <el-tab-pane label="学部学生" name="students">
          <div class="filter-bar">
            <el-select v-model="studentQuery.majorId" clearable placeholder="专业" style="width:180px">
              <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
            </el-select>
            <el-select v-model="studentQuery.classId" clearable placeholder="班级" style="width:180px">
              <el-option v-for="c in classList" :key="c.id" :label="c.name" :value="c.id" />
            </el-select>
            <el-input v-model="studentQuery.name" placeholder="姓名" clearable style="width:140px" />
            <el-input v-model="studentQuery.studentNo" placeholder="学号" clearable style="width:160px" />
            <el-button type="primary" @click="loadStudents">查询</el-button>
          </div>
          <el-table :data="students" border>
            <el-table-column prop="studentNo" label="学号" width="130" />
            <el-table-column prop="name" label="姓名" width="100" />
            <el-table-column prop="gender" label="性别" width="70" />
            <el-table-column prop="divisionName" label="学部" width="110" />
            <el-table-column prop="majorName" label="专业" />
            <el-table-column prop="className" label="班级" />
            <el-table-column prop="avgScore" label="平均分" width="90" />
            <el-table-column prop="totalScore" label="总分" width="90" />
            <el-table-column label="操作" width="200" fixed="right">
              <template #default="{ row }">
                <el-button link type="primary" @click="openScores(row)">各科成绩</el-button>
                <el-button link type="success" @click="exportScores(row)">导出成绩</el-button>
              </template>
            </el-table-column>
          </el-table>
          <el-pagination
            class="mt"
            layout="total, prev, pager, next"
            :total="studentTotal"
            v-model:current-page="studentQuery.page"
            @current-change="loadStudents"
          />
        </el-tab-pane>
      </el-tabs>
    </div>

    <el-dialog v-model="scoreVisible" :title="`成绩明细 - ${currentStudent?.name || ''}`" width="720px" align-center>
      <el-descriptions v-if="currentStudent" :column="3" border style="margin-bottom:12px">
        <el-descriptions-item label="学号">{{ currentStudent.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ currentStudent.className }}</el-descriptions-item>
        <el-descriptions-item label="专业">{{ currentStudent.majorName }}</el-descriptions-item>
        <el-descriptions-item label="总分">{{ currentStudent.totalScore }}</el-descriptions-item>
        <el-descriptions-item label="平均分">{{ currentStudent.avgScore }}</el-descriptions-item>
        <el-descriptions-item label="科目数">{{ scoreList.length }}</el-descriptions-item>
      </el-descriptions>
      <el-table :data="scoreList" border max-height="360">
        <el-table-column prop="courseCode" label="课程代码" width="120" />
        <el-table-column prop="courseName" label="课程名称" />
        <el-table-column prop="examTerm" label="学期" width="140" />
        <el-table-column prop="score" label="成绩" width="100" />
      </el-table>
      <template #footer>
        <el-button @click="scoreVisible=false">关闭</el-button>
        <el-button type="primary" @click="exportScores(currentStudent)">导出成绩单</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { computed, onMounted, reactive, ref, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import http from '@/utils/http'
import { exportStudentScoresCsv } from '@/utils/exportCsv'

const route = useRoute()
const router = useRouter()
const collegeId = computed(() => Number(route.params.id))
const college = ref(null)
const divisions = ref([])
const activeDivisionId = ref(null)
const departments = ref([])
const majors = ref([])
const majorsAll = ref([])
const classList = ref([])
const students = ref([])
const studentTotal = ref(0)
const studentTotalAll = ref(0)
const teachers = ref([])
const teacherTotal = ref(0)
const allCollegeTeachers = ref([])
const tab = ref('majors')
const scoreVisible = ref(false)
const currentStudent = ref(null)
const scoreList = ref([])

const studentQuery = reactive({ page: 1, size: 10, classId: null, majorId: null, name: '', studentNo: '' })
const teacherQuery = reactive({
  page: 1,
  size: 10,
  departmentId: null,
  name: '',
  title: '',
  hireRange: null
})

function deptName(id) {
  return departments.value.find(d => d.id === id)?.name || '-'
}

function teacherCountByDept(deptId) {
  return allCollegeTeachers.value.filter(t => t.departmentId === deptId).length
}

function displayDivisionName(d) {
  if (d?.code === 'UG') return '本科生学部'
  if (d?.code === 'PG') return '研究生学部'
  return d?.name || ''
}

const sortedDivisions = computed(() => {
  const order = { UG: 0, PG: 1 }
  return [...divisions.value].sort((a, b) => (order[a.code] ?? 9) - (order[b.code] ?? 9))
})

async function loadCollege() {
  college.value = (await http.get(`/colleges/${collegeId.value}`)).data
}

async function loadDivisions() {
  divisions.value = (await http.get('/divisions/summary', { params: { collegeId: collegeId.value } })).data || []
  if (!activeDivisionId.value && divisions.value.length) {
    const ug = divisions.value.find(d => d.code === 'UG')
    activeDivisionId.value = ug?.id || divisions.value[0].id
  }
}

async function loadDepartments() {
  departments.value = (await http.get('/departments/all', { params: { collegeId: collegeId.value } })).data || []
}

async function loadMajors() {
  majorsAll.value = (await http.get('/majors/all', { params: { collegeId: collegeId.value } })).data || []
  majors.value = (await http.get('/majors/all', {
    params: { collegeId: collegeId.value, divisionId: activeDivisionId.value }
  })).data || []
}

async function loadClasses() {
  classList.value = (await http.get('/classes/all', {
    params: { collegeId: collegeId.value, divisionId: activeDivisionId.value }
  })).data || []
}

async function loadStudents() {
  const res = await http.get('/students', {
    params: {
      page: studentQuery.page,
      size: studentQuery.size,
      collegeId: collegeId.value,
      divisionId: activeDivisionId.value,
      classId: studentQuery.classId,
      majorId: studentQuery.majorId,
      name: studentQuery.name || null,
      studentNo: studentQuery.studentNo || null
    }
  })
  students.value = res.data.records || []
  studentTotal.value = res.data.total || 0
}

async function loadStudentTotalAll() {
  const res = await http.get('/students', {
    params: { page: 1, size: 1, collegeId: collegeId.value }
  })
  studentTotalAll.value = res.data.total || 0
}

async function loadTeachers() {
  const params = {
    page: teacherQuery.page,
    size: teacherQuery.size,
    collegeId: collegeId.value,
    departmentId: teacherQuery.departmentId,
    name: teacherQuery.name || null,
    title: teacherQuery.title || null
  }
  if (teacherQuery.hireRange?.length === 2) {
    params.hireDateFrom = teacherQuery.hireRange[0]
    params.hireDateTo = teacherQuery.hireRange[1]
  }
  const res = await http.get('/teachers', { params })
  teachers.value = res.data.records || []
  teacherTotal.value = res.data.total || 0
}

async function loadAllCollegeTeachers() {
  allCollegeTeachers.value = (await http.get('/teachers/all', { params: { collegeId: collegeId.value } })).data || []
}

function onDivisionChange() {
  studentQuery.page = 1
  studentQuery.majorId = null
  studentQuery.classId = null
  loadMajors()
  loadClasses()
  loadStudents()
  loadDivisions()
}

function viewDeptTeachers(dept) {
  teacherQuery.departmentId = dept.id
  teacherQuery.page = 1
  tab.value = 'teachers'
  loadTeachers()
  ElMessage.success(`已筛选部门「${dept.name}」教师`)
}

function viewMajorStudents(major) {
  studentQuery.classId = null
  studentQuery.majorId = major.id
  tab.value = 'students'
  studentQuery.page = 1
  loadStudents()
  ElMessage.success(`已筛选专业「${major.name}」学生`)
}

async function openScores(row) {
  currentStudent.value = row
  const res = await http.get('/scores', { params: { studentId: row.id } })
  scoreList.value = res.data || []
  scoreVisible.value = true
}

async function exportScores(row) {
  if (!row) return
  const res = await http.get('/scores', { params: { studentId: row.id } })
  exportStudentScoresCsv(row, res.data || [])
  ElMessage.success('成绩单已导出')
}

async function reloadAll() {
  activeDivisionId.value = null
  await Promise.all([
    loadCollege(),
    loadDivisions(),
    loadDepartments(),
    loadAllCollegeTeachers(),
    loadTeachers(),
    loadStudentTotalAll()
  ])
  await loadMajors()
  await loadClasses()
  await loadStudents()
}

watch(() => route.params.id, async () => {
  if (!route.params.id) return
  await reloadAll()
})

onMounted(reloadAll)
</script>

<style scoped>
.header-row {
  display: flex;
  align-items: center;
  justify-content: space-between;
  margin-bottom: 16px;
}
.header-left {
  display: flex;
  align-items: center;
  gap: 10px;
  flex-wrap: wrap;
}
.mt { margin-top: 16px; justify-content: flex-end; }
</style>
