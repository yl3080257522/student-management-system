<template>
  <div class="page-card">
    <div class="filter-bar">
      <el-select v-model="query.universityId" clearable placeholder="院校" style="width:160px" @change="onUnivChange">
        <el-option v-for="u in universities" :key="u.id" :label="u.name" :value="u.id" />
      </el-select>
      <el-select v-model="query.collegeId" clearable placeholder="学院" style="width:160px" @change="onCollegeChange">
        <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="query.classId" clearable placeholder="班级" style="width:160px">
        <el-option v-for="c in classes" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-input v-model="query.grade" placeholder="年级" clearable style="width:100px" />
      <el-input v-model="query.studentNo" placeholder="学号" clearable style="width:140px" />
      <el-input v-model="query.name" placeholder="姓名" clearable style="width:120px" />
      <el-select v-model="query.gender" clearable placeholder="性别" style="width:100px">
        <el-option label="男" value="男" />
        <el-option label="女" value="女" />
      </el-select>
      <el-button type="primary" @click="load">查询</el-button>
      <el-button v-if="user.isAdmin" type="success" @click="openEdit()">新增</el-button>
      <el-button type="warning" @click="exportYearVisible=true">按学年导出</el-button>
    </div>
    <el-alert
      type="info"
      :closable="false"
      show-icon
      style="margin-bottom:12px"
      title="学号规则：9位 = 入学学年4位 + 班级码3位 + 个人序号2位；一学年含两学期（如 2024-2025-1 / 2024-2025-2）"
    />
    <el-table :data="list" border>
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="70" />
      <el-table-column prop="grade" label="年级" width="80" />
      <el-table-column prop="universityName" label="院校" />
      <el-table-column prop="collegeName" label="学院" />
      <el-table-column prop="className" label="班级" />
      <el-table-column prop="avgScore" label="平均分" width="90" />
      <el-table-column prop="totalScore" label="总分" width="90" />
      <el-table-column prop="phone" label="电话" width="130" />
      <el-table-column label="操作" width="240" fixed="right">
        <template #default="{ row }">
          <el-button link type="primary" @click="openScores(row)">各科成绩</el-button>
          <el-button link type="success" @click="exportScores(row)">导出</el-button>
          <template v-if="user.isAdmin">
            <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
            <el-button link type="danger" @click="remove(row)">删除</el-button>
          </template>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="mt" layout="total, prev, pager, next" :total="total" v-model:current-page="query.page" @current-change="load" />

    <el-dialog v-model="visible" :title="form.id ? '编辑学生' : '新增学生'" width="520px" align-center>
      <el-form label-width="100px">
        <el-form-item label="班级">
          <el-select v-model="form.classId" style="width:100%" @change="onFormClassChange">
            <el-option v-for="c in allClasses" :key="c.id" :label="`${c.name}（${c.grade}级）`" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="入学年级">
          <el-input-number v-model="form.grade" :min="2000" :max="2100" @change="refreshStudentNo" />
        </el-form-item>
        <el-form-item label="学号">
          <div style="display:flex;gap:8px;width:100%">
            <el-input v-model="form.studentNo" :disabled="!!form.id" placeholder="自动生成9位学号" />
            <el-button v-if="!form.id" @click="refreshStudentNo">重新生成</el-button>
          </div>
          <div class="hint">格式：学年(4)+班级(3)+个人序号(2)</div>
        </el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender"><el-radio label="男" /><el-radio label="女" /></el-radio-group>
        </el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item v-if="!form.id" label="登录账号"><el-input v-model="form.username" placeholder="默认学号" /></el-form-item>
        <el-form-item v-if="!form.id" label="初始密码"><el-input v-model="form.password" placeholder="默认 admin123" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="scoreVisible" :title="`成绩明细 - ${currentStudent?.name || ''}`" width="720px" align-center>
      <el-descriptions v-if="currentStudent" :column="3" border style="margin-bottom:12px">
        <el-descriptions-item label="学号">{{ currentStudent.studentNo }}</el-descriptions-item>
        <el-descriptions-item label="学院">{{ currentStudent.collegeName }}</el-descriptions-item>
        <el-descriptions-item label="班级">{{ currentStudent.className }}</el-descriptions-item>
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

    <el-dialog v-model="exportYearVisible" title="按学年导出全体成绩" width="480px" align-center>
      <el-form label-width="90px">
        <el-form-item label="学年">
          <el-select v-model="exportYear" filterable allow-create style="width:100%" placeholder="如 2024-2025">
            <el-option v-for="y in yearOptions" :key="y" :label="`${y}（两学期）`" :value="y" />
          </el-select>
        </el-form-item>
        <el-form-item label="学院">
          <el-select v-model="exportCollegeId" clearable placeholder="全部学院" style="width:100%">
            <el-option v-for="c in exportColleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="班级">
          <el-select v-model="exportClassId" clearable placeholder="全部班级" style="width:100%">
            <el-option v-for="c in exportClasses" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="exportYearVisible=false">取消</el-button>
        <el-button type="primary" :loading="exporting" @click="exportByAcademicYear">导出 CSV</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref, watch } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '@/utils/http'
import { useUserStore } from '@/stores/user'
import { exportAcademicYearScoresCsv, exportStudentScoresCsv } from '@/utils/exportCsv'

const user = useUserStore()
const list = ref([])
const total = ref(0)
const universities = ref([])
const colleges = ref([])
const classes = ref([])
const allClasses = ref([])
const exportColleges = ref([])
const exportClasses = ref([])
const visible = ref(false)
const scoreVisible = ref(false)
const exportYearVisible = ref(false)
const exporting = ref(false)
const currentStudent = ref(null)
const scoreList = ref([])
const exportYear = ref('2024-2025')
const exportCollegeId = ref(null)
const exportClassId = ref(null)
const yearOptions = ['2023-2024', '2024-2025', '2025-2026']
const query = reactive({
  page: 1, size: 10, universityId: null, collegeId: null, classId: null,
  grade: '', studentNo: '', name: '', gender: ''
})
const form = reactive({
  id: null, classId: null, studentNo: '', name: '', gender: '男', grade: 2024, phone: '', username: '', password: ''
})

async function loadOptions() {
  universities.value = (await http.get('/universities/all')).data
  allClasses.value = (await http.get('/classes/all')).data
  exportColleges.value = (await http.get('/colleges/all')).data
  exportClasses.value = allClasses.value
}

async function onUnivChange(val) {
  query.collegeId = null
  query.classId = null
  colleges.value = val ? (await http.get('/colleges/all', { params: { universityId: val } })).data : []
  classes.value = []
}

async function onCollegeChange(val) {
  query.classId = null
  classes.value = val ? (await http.get('/classes/all', { params: { collegeId: val } })).data : []
}

async function load() {
  const params = { ...query, grade: query.grade || null }
  const res = await http.get('/students', { params })
  list.value = res.data.records
  total.value = res.data.total
}

async function refreshStudentNo() {
  if (form.id || !form.classId || !form.grade) return
  const res = await http.get('/students/next-no', { params: { classId: form.classId, grade: form.grade } })
  form.studentNo = res.data.studentNo
  if (!form.username) form.username = form.studentNo
}

function onFormClassChange(classId) {
  const cls = allClasses.value.find(c => c.id === classId)
  if (cls?.grade) form.grade = cls.grade
  refreshStudentNo()
}

async function openEdit(row) {
  if (row) {
    Object.assign(form, {
      id: row.id, classId: row.classId, studentNo: row.studentNo, name: row.name,
      gender: row.gender, grade: row.grade, phone: row.phone, username: '', password: ''
    })
  } else {
    const firstClass = allClasses.value[0]
    Object.assign(form, {
      id: null,
      classId: firstClass?.id || null,
      studentNo: '',
      name: '',
      gender: '男',
      grade: firstClass?.grade || new Date().getFullYear(),
      phone: '',
      username: '',
      password: ''
    })
    await refreshStudentNo()
  }
  visible.value = true
}

async function save() {
  const payload = { ...form }
  if (!form.id && !payload.studentNo) {
    await refreshStudentNo()
    payload.studentNo = form.studentNo
  }
  if (form.id) await http.put(`/students/${form.id}`, payload)
  else await http.post('/students', payload)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除学生「${row.name}」？`, '提示')
  await http.delete(`/students/${row.id}`)
  ElMessage.success('已删除')
  load()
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

async function exportByAcademicYear() {
  if (!exportYear.value || !/^\d{4}-\d{4}$/.test(exportYear.value)) {
    ElMessage.warning('请填写正确学年，如 2024-2025')
    return
  }
  exporting.value = true
  try {
    const res = await http.get('/scores/export/academic-year', {
      params: {
        academicYear: exportYear.value,
        collegeId: exportCollegeId.value,
        classId: exportClassId.value
      }
    })
    const rows = res.data || []
    if (!rows.length) {
      ElMessage.warning('该学年暂无成绩数据')
      return
    }
    exportAcademicYearScoresCsv(exportYear.value, rows)
    ElMessage.success(`已导出 ${exportYear.value} 学年成绩`)
    exportYearVisible.value = false
  } finally {
    exporting.value = false
  }
}

watch(exportCollegeId, async (val) => {
  exportClassId.value = null
  exportClasses.value = val
    ? (await http.get('/classes/all', { params: { collegeId: val } })).data
    : allClasses.value
})

onMounted(async () => { await loadOptions(); load() })
</script>

<style scoped>
.mt { margin-top: 16px; justify-content: flex-end; }
.hint { margin-top: 4px; font-size: 12px; color: #909399; }
</style>
