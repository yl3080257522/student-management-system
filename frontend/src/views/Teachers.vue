<template>
  <div class="page-card">
    <div class="filter-bar">
      <el-select v-model="query.collegeId" clearable placeholder="学院" style="width:180px" @change="onCollegeChange">
        <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="query.departmentId" clearable placeholder="部门" style="width:180px">
        <el-option v-for="d in departments" :key="d.id" :label="d.name" :value="d.id" />
      </el-select>
      <el-input v-model="query.teacherNo" placeholder="工号" clearable style="width:140px" />
      <el-input v-model="query.name" placeholder="姓名" clearable style="width:120px" />
      <el-input v-model="query.title" placeholder="职称" clearable style="width:120px" />
      <el-date-picker
        v-model="query.hireRange"
        type="daterange"
        value-format="YYYY-MM-DD"
        start-placeholder="入职起"
        end-placeholder="入职止"
        style="width:260px"
      />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openEdit()">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="teacherNo" label="工号" width="130" />
      <el-table-column prop="name" label="姓名" width="100" />
      <el-table-column prop="gender" label="性别" width="70" />
      <el-table-column prop="title" label="职称" width="120" />
      <el-table-column label="部门" width="140">
        <template #default="{ row }">{{ deptName(row.departmentId) }}</template>
      </el-table-column>
      <el-table-column prop="hireDate" label="入职时间" width="120" />
      <el-table-column prop="collegeId" label="学院ID" width="90" />
      <el-table-column prop="phone" label="电话" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="mt" layout="total, prev, pager, next" :total="total" v-model:current-page="query.page" @current-change="load" />

    <el-dialog v-model="visible" :title="form.id ? '编辑教师' : '新增教师'" width="520px" align-center>
      <el-form label-width="90px">
        <el-form-item label="学院">
          <el-select v-model="form.collegeId" style="width:100%" @change="loadFormDepartments">
            <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="部门">
          <el-select v-model="form.departmentId" clearable style="width:100%">
            <el-option v-for="d in formDepartments" :key="d.id" :label="d.name" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="工号"><el-input v-model="form.teacherNo" :disabled="!!form.id" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.gender"><el-radio label="男" /><el-radio label="女" /></el-radio-group>
        </el-form-item>
        <el-form-item label="职称"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="入职时间">
          <el-date-picker v-model="form.hireDate" type="date" value-format="YYYY-MM-DD" style="width:100%" />
        </el-form-item>
        <el-form-item label="电话"><el-input v-model="form.phone" /></el-form-item>
        <el-form-item v-if="!form.id" label="登录账号"><el-input v-model="form.username" placeholder="默认工号" /></el-form-item>
        <el-form-item v-if="!form.id" label="初始密码"><el-input v-model="form.password" placeholder="默认 admin123" /></el-form-item>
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

const list = ref([])
const total = ref(0)
const colleges = ref([])
const departments = ref([])
const allDepartments = ref([])
const formDepartments = ref([])
const visible = ref(false)
const query = reactive({
  page: 1, size: 10, collegeId: null, departmentId: null,
  teacherNo: '', name: '', title: '', hireRange: null
})
const form = reactive({
  id: null, collegeId: null, departmentId: null, teacherNo: '', name: '',
  gender: '男', title: '', phone: '', hireDate: '', username: '', password: ''
})

function deptName(id) {
  return allDepartments.value.find(d => d.id === id)?.name || '-'
}

async function loadOptions() {
  colleges.value = (await http.get('/colleges/all')).data
  allDepartments.value = (await http.get('/departments/all')).data || []
}

async function onCollegeChange(val) {
  query.departmentId = null
  departments.value = val
    ? (await http.get('/departments/all', { params: { collegeId: val } })).data || []
    : []
}

async function loadFormDepartments(collegeId) {
  form.departmentId = null
  formDepartments.value = collegeId
    ? (await http.get('/departments/all', { params: { collegeId } })).data || []
    : []
}

async function load() {
  const params = {
    page: query.page,
    size: query.size,
    collegeId: query.collegeId,
    departmentId: query.departmentId,
    teacherNo: query.teacherNo || null,
    name: query.name || null,
    title: query.title || null
  }
  if (query.hireRange?.length === 2) {
    params.hireDateFrom = query.hireRange[0]
    params.hireDateTo = query.hireRange[1]
  }
  const res = await http.get('/teachers', { params })
  list.value = res.data.records
  total.value = res.data.total
}

async function openEdit(row) {
  if (row) {
    Object.assign(form, {
      id: row.id,
      collegeId: row.collegeId,
      departmentId: row.departmentId,
      teacherNo: row.teacherNo,
      name: row.name,
      gender: row.gender || '男',
      title: row.title || '',
      phone: row.phone || '',
      hireDate: row.hireDate || '',
      username: '',
      password: ''
    })
    formDepartments.value = (await http.get('/departments/all', { params: { collegeId: row.collegeId } })).data || []
  } else {
    Object.assign(form, {
      id: null,
      collegeId: colleges.value[0]?.id || null,
      departmentId: null,
      teacherNo: '',
      name: '',
      gender: '男',
      title: '',
      phone: '',
      hireDate: '',
      username: '',
      password: ''
    })
    await loadFormDepartments(form.collegeId)
  }
  visible.value = true
}

async function save() {
  if (form.id) await http.put(`/teachers/${form.id}`, form)
  else await http.post('/teachers', form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除教师「${row.name}」？`, '提示')
  await http.delete(`/teachers/${row.id}`)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => { await loadOptions(); load() })
</script>

<style scoped>
.mt { margin-top: 16px; justify-content: flex-end; }
</style>
