<template>
  <div class="page-card">
    <div class="filter-bar">
      <el-select v-model="query.collegeId" clearable placeholder="所属学院" style="width:200px" @change="onQueryCollegeChange">
        <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-select v-model="query.divisionId" clearable placeholder="学部" style="width:180px">
        <el-option v-for="d in queryDivisions" :key="d.id" :label="`${d.name}（${d.programYears}年）`" :value="d.id" />
      </el-select>
      <el-input v-model="query.name" placeholder="专业名称" clearable style="width:180px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openEdit()">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="专业名称" />
      <el-table-column prop="code" label="代码" width="120" />
      <el-table-column prop="collegeId" label="学院ID" width="100" />
      <el-table-column prop="divisionId" label="学部ID" width="100" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="mt" layout="total, prev, pager, next" :total="total" v-model:current-page="query.page" @current-change="load" />

    <el-dialog v-model="visible" :title="form.id ? '编辑专业' : '新增专业'" width="480px" align-center>
      <el-form label-width="80px">
        <el-form-item label="学院">
          <el-select v-model="form.collegeId" style="width:100%" @change="loadFormDivisions">
            <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="学部">
          <el-select v-model="form.divisionId" style="width:100%">
            <el-option v-for="d in formDivisions" :key="d.id" :label="`${d.name}（${d.programYears}年）`" :value="d.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="代码"><el-input v-model="form.code" /></el-form-item>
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
const queryDivisions = ref([])
const formDivisions = ref([])
const visible = ref(false)
const query = reactive({ page: 1, size: 10, name: '', collegeId: null, divisionId: null })
const form = reactive({ id: null, collegeId: null, divisionId: null, name: '', code: '' })

async function loadOptions() {
  colleges.value = (await http.get('/colleges/all')).data
}

async function loadQueryDivisions(collegeId) {
  queryDivisions.value = collegeId
    ? (await http.get('/divisions/all', { params: { collegeId } })).data || []
    : []
}

async function loadFormDivisions() {
  formDivisions.value = form.collegeId
    ? (await http.get('/divisions/all', { params: { collegeId: form.collegeId } })).data || []
    : []
  if (form.divisionId && !formDivisions.value.some(d => d.id === form.divisionId)) {
    form.divisionId = formDivisions.value.find(d => d.code === 'UG')?.id || formDivisions.value[0]?.id || null
  }
  if (!form.divisionId) {
    form.divisionId = formDivisions.value.find(d => d.code === 'UG')?.id || formDivisions.value[0]?.id || null
  }
}

async function onQueryCollegeChange(val) {
  query.divisionId = null
  await loadQueryDivisions(val)
}

async function load() {
  const res = await http.get('/majors', { params: query })
  list.value = res.data.records
  total.value = res.data.total
}

async function openEdit(row) {
  Object.assign(form, row || {
    id: null,
    collegeId: colleges.value[0]?.id || null,
    divisionId: null,
    name: '',
    code: ''
  })
  await loadFormDivisions()
  visible.value = true
}

async function save() {
  if (form.id) await http.put(`/majors/${form.id}`, form)
  else await http.post('/majors', form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除专业「${row.name}」？`, '提示')
  await http.delete(`/majors/${row.id}`)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => { await loadOptions(); load() })
</script>

<style scoped>
.mt { margin-top: 16px; justify-content: flex-end; }
</style>
