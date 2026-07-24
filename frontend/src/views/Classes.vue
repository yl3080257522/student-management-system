<template>
  <div class="page-card">
    <div class="filter-bar">
      <el-select v-model="query.collegeId" clearable placeholder="学院" style="width:180px" @change="onCollegeChange">
        <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="query.divisionId" clearable placeholder="学部" style="width:180px" @change="onDivisionChange">
        <el-option v-for="d in divisions" :key="d.id" :label="`${d.name}（${d.programYears}年）`" :value="d.id" />
      </el-select>
      <el-select v-model="query.majorId" clearable placeholder="专业" style="width:180px">
        <el-option v-for="m in majors" :key="m.id" :label="m.name" :value="m.id" />
      </el-select>
      <el-input v-model="query.grade" placeholder="年级" clearable style="width:120px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openEdit()">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="班级名称" />
      <el-table-column prop="grade" label="年级" width="100" />
      <el-table-column prop="collegeId" label="学院ID" width="100" />
      <el-table-column prop="divisionId" label="学部ID" width="100" />
      <el-table-column prop="majorId" label="专业ID" width="100" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="mt" layout="total, prev, pager, next" :total="total" v-model:current-page="query.page" @current-change="load" />

    <el-dialog v-model="visible" :title="form.id ? '编辑班级' : '新增班级'" width="480px" align-center>
      <el-form label-width="80px">
        <el-form-item label="学院">
          <el-select v-model="form.collegeId" style="width:100%" @change="onFormCollegeChange">
            <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学部">
          <el-select v-model="form.divisionId" style="width:100%" @change="loadFormMajors">
            <el-option v-for="d in formDivisions" :key="d.id" :label="`${d.name}（${d.programYears}年）`" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="专业">
          <el-select v-model="form.majorId" style="width:100%">
            <el-option v-for="m in formMajors" :key="m.id" :label="m.name" :value="m.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="年级"><el-input-number v-model="form.grade" :min="2000" :max="2100" /></el-form-item>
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
const divisions = ref([])
const majors = ref([])
const formDivisions = ref([])
const formMajors = ref([])
const visible = ref(false)
const query = reactive({ page: 1, size: 10, collegeId: null, divisionId: null, majorId: null, grade: '' })
const form = reactive({ id: null, collegeId: null, divisionId: null, majorId: null, name: '', grade: 2024 })

async function loadOptions() {
  colleges.value = (await http.get('/colleges/all')).data
}

async function loadDivisions(collegeId) {
  return collegeId
    ? (await http.get('/divisions/all', { params: { collegeId } })).data || []
    : []
}

async function onCollegeChange(val) {
  query.divisionId = null
  query.majorId = null
  divisions.value = await loadDivisions(val)
  majors.value = []
}

async function onDivisionChange(val) {
  query.majorId = null
  majors.value = val
    ? (await http.get('/majors/all', { params: { collegeId: query.collegeId, divisionId: val } })).data || []
    : []
}

async function onFormCollegeChange() {
  form.divisionId = null
  form.majorId = null
  formDivisions.value = await loadDivisions(form.collegeId)
  form.divisionId = formDivisions.value.find(d => d.code === 'UG')?.id || formDivisions.value[0]?.id || null
  await loadFormMajors()
}

async function loadFormMajors() {
  formMajors.value = (form.collegeId && form.divisionId)
    ? (await http.get('/majors/all', { params: { collegeId: form.collegeId, divisionId: form.divisionId } })).data || []
    : []
  if (form.majorId && !formMajors.value.some(m => m.id === form.majorId)) {
    form.majorId = formMajors.value[0]?.id || null
  }
}

async function load() {
  const params = { ...query, grade: query.grade || null }
  const res = await http.get('/classes', { params })
  list.value = res.data.records
  total.value = res.data.total
}

async function openEdit(row) {
  Object.assign(form, row || {
    id: null,
    collegeId: colleges.value[0]?.id || null,
    divisionId: null,
    majorId: null,
    name: '',
    grade: 2024
  })
  formDivisions.value = await loadDivisions(form.collegeId)
  if (!form.divisionId) {
    form.divisionId = formDivisions.value.find(d => d.code === 'UG')?.id || formDivisions.value[0]?.id || null
  }
  await loadFormMajors()
  visible.value = true
}

async function save() {
  if (form.id) await http.put(`/classes/${form.id}`, form)
  else await http.post('/classes', form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除班级「${row.name}」？`, '提示')
  await http.delete(`/classes/${row.id}`)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => { await loadOptions(); load() })
</script>

<style scoped>
.mt { margin-top: 16px; justify-content: flex-end; }
</style>
