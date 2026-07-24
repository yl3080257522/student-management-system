<template>
  <div class="page-card">
    <div class="filter-bar">
      <el-select v-if="!user.isStudent" v-model="query.courseId" clearable placeholder="课程" style="width:200px">
        <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-input v-model="query.examTerm" placeholder="学期" clearable style="width:150px" />
      <el-input v-if="!user.isStudent" v-model="query.studentNo" placeholder="学号" clearable style="width:140px" />
      <el-input v-if="!user.isStudent" v-model="query.studentName" placeholder="姓名" clearable style="width:120px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button v-if="!user.isStudent" type="success" @click="openEdit()">录入成绩</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="studentNo" label="学号" width="130" />
      <el-table-column prop="studentName" label="姓名" width="100" />
      <el-table-column prop="courseName" label="课程" />
      <el-table-column prop="courseCode" label="课程代码" width="120" />
      <el-table-column prop="examTerm" label="学期" width="140" />
      <el-table-column prop="score" label="成绩" width="90" />
      <el-table-column v-if="!user.isStudent" label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">修改</el-button>
          <el-button v-if="user.isAdmin" link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>

    <el-dialog v-model="visible" :title="form.id ? '修改成绩' : '录入成绩'" width="480px" align-center>
      <el-form label-width="90px">
        <el-form-item label="课程">
          <el-select v-model="form.courseId" style="width:100%" :disabled="!!form.id">
            <el-option v-for="c in courses" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学生">
          <el-select v-model="form.studentId" filterable style="width:100%" :disabled="!!form.id">
            <el-option v-for="s in students" :key="s.id" :label="`${s.name}(${s.studentNo})`" :value="s.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学期"><el-input v-model="form.examTerm" /></el-form-item>
        <el-form-item label="成绩"><el-input-number v-model="form.score" :min="0" :max="100" :precision="2" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { onMounted, reactive, ref } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '@/utils/http'
import { useUserStore } from '@/stores/user'

const user = useUserStore()
const list = ref([])
const courses = ref([])
const students = ref([])
const visible = ref(false)
const query = reactive({ courseId: null, examTerm: '', studentNo: '', studentName: '' })
const form = reactive({ id: null, courseId: null, studentId: null, examTerm: '2024-2025-1', score: 0 })

async function loadOptions() {
  courses.value = (await http.get('/courses/all')).data
  if (!user.isStudent) {
    const res = await http.get('/students', { params: { page: 1, size: 500 } })
    students.value = res.data.records
  }
}

async function load() {
  const res = await http.get('/scores', { params: query })
  list.value = res.data
}

function openEdit(row) {
  if (row) {
    Object.assign(form, {
      id: row.id, courseId: row.courseId, studentId: row.studentId,
      examTerm: row.examTerm, score: Number(row.score)
    })
  } else {
    Object.assign(form, {
      id: null, courseId: courses.value[0]?.id || null, studentId: students.value[0]?.id || null,
      examTerm: '2024-2025-1', score: 0
    })
  }
  visible.value = true
}

async function save() {
  if (form.id) await http.put(`/scores/${form.id}`, form)
  else await http.post('/scores', form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除该成绩？', '提示')
  await http.delete(`/scores/${row.id}`)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => { await loadOptions(); load() })
</script>
