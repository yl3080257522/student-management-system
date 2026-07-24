<template>
  <div class="page-card">
    <div class="filter-bar">
      <el-select v-model="query.collegeId" clearable placeholder="学院" style="width:180px">
        <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
      </el-select>
      <el-input v-model="query.term" placeholder="学期" clearable style="width:160px" />
      <el-input v-model="query.name" placeholder="课程名" clearable style="width:160px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button v-if="user.isAdmin" type="success" @click="openEdit()">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="code" label="课程代码" width="120" />
      <el-table-column prop="name" label="课程名称" />
      <el-table-column prop="credit" label="学分" width="80" />
      <el-table-column prop="term" label="学期" width="140" />
      <el-table-column prop="collegeId" label="学院ID" width="100" />
      <el-table-column prop="teacherId" label="教师ID" width="100" />
      <el-table-column v-if="user.isAdmin" label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="mt" layout="total, prev, pager, next" :total="total" v-model:current-page="query.page" @current-change="load" />

    <el-dialog v-model="visible" :title="form.id ? '编辑课程' : '新增课程'" width="520px" align-center>
      <el-form label-width="90px">
        <el-form-item label="学院">
          <el-select v-model="form.collegeId" style="width:100%">
            <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="授课教师">
          <el-select v-model="form.teacherId" clearable style="width:100%">
            <el-option v-for="t in teachers" :key="t.id" :label="`${t.name}(${t.teacherNo})`" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="代码"><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="学分"><el-input-number v-model="form.credit" :min="0.5" :step="0.5" /></el-form-item>
        <el-form-item label="学期"><el-input v-model="form.term" placeholder="如 2024-2025-1" /></el-form-item>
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
const total = ref(0)
const colleges = ref([])
const teachers = ref([])
const visible = ref(false)
const query = reactive({ page: 1, size: 10, collegeId: null, term: '', name: '' })
const form = reactive({ id: null, collegeId: null, teacherId: null, code: '', name: '', credit: 2, term: '2024-2025-1' })

async function loadOptions() {
  colleges.value = (await http.get('/colleges/all')).data
  teachers.value = (await http.get('/teachers/all')).data
}

async function load() {
  const res = await http.get('/courses', { params: query })
  list.value = res.data.records
  total.value = res.data.total
}

function openEdit(row) {
  Object.assign(form, row || { id: null, collegeId: colleges.value[0]?.id || null, teacherId: null, code: '', name: '', credit: 2, term: '2024-2025-1' })
  visible.value = true
}

async function save() {
  if (form.id) await http.put(`/courses/${form.id}`, form)
  else await http.post('/courses', form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除课程「${row.name}」？`, '提示')
  await http.delete(`/courses/${row.id}`)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => { await loadOptions(); load() })
</script>

<style scoped>
.mt { margin-top: 16px; justify-content: flex-end; }
</style>
