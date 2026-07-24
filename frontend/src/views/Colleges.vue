<template>
  <div class="page-card">
    <div class="filter-bar">
      <el-select v-model="query.universityId" clearable placeholder="所属院校" style="width:200px">
        <el-option v-for="u in universities" :key="u.id" :label="u.name" :value="u.id" />
      </el-select>
      <el-input v-model="query.name" placeholder="学院名称" clearable style="width:180px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openEdit()">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="学院名称" />
      <el-table-column prop="code" label="代码" width="120" />
      <el-table-column prop="universityId" label="院校ID" width="100" />
      <el-table-column label="操作" width="220">
        <template #default="{ row }">
          <el-button link type="primary" @click="router.push(`/colleges/${row.id}`)">查看详情</el-button>
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="mt" layout="total, prev, pager, next" :total="total" v-model:current-page="query.page" @current-change="load" />

    <el-dialog v-model="visible" :title="form.id ? '编辑学院' : '新增学院'" width="480px" align-center>
      <el-form label-width="80px">
        <el-form-item label="院校">
          <el-select v-model="form.universityId" style="width:100%">
            <el-option v-for="u in universities" :key="u.id" :label="u.name" :value="u.id" />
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
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import http from '@/utils/http'

const router = useRouter()
const list = ref([])
const total = ref(0)
const universities = ref([])
const visible = ref(false)
const query = reactive({ page: 1, size: 10, name: '', universityId: null })
const form = reactive({ id: null, universityId: null, name: '', code: '' })

async function loadOptions() {
  const res = await http.get('/universities/all')
  universities.value = res.data
}

async function load() {
  const res = await http.get('/colleges', { params: query })
  list.value = res.data.records
  total.value = res.data.total
}

function openEdit(row) {
  Object.assign(form, row || { id: null, universityId: universities.value[0]?.id || null, name: '', code: '' })
  visible.value = true
}

async function save() {
  if (form.id) await http.put(`/colleges/${form.id}`, form)
  else await http.post('/colleges', form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除学院「${row.name}」？`, '提示')
  await http.delete(`/colleges/${row.id}`)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => { await loadOptions(); load() })
</script>

<style scoped>
.mt { margin-top: 16px; justify-content: flex-end; }
</style>
