<template>
  <div class="page-card">
    <div class="filter-bar">
      <el-input v-model="query.name" placeholder="院校名称" clearable style="width:200px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button type="success" @click="openEdit()">新增</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="code" label="代码" width="120" />
      <el-table-column prop="address" label="地址" />
      <el-table-column label="操作" width="160">
        <template #default="{ row }">
          <el-button link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="mt" layout="total, prev, pager, next" :total="total" v-model:current-page="query.page" @current-change="load" />

    <el-dialog v-model="visible" :title="form.id ? '编辑院校' : '新增院校'" width="480px" align-center>
      <el-form label-width="80px">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="代码"><el-input v-model="form.code" /></el-form-item>
        <el-form-item label="地址"><el-input v-model="form.address" /></el-form-item>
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
const visible = ref(false)
const query = reactive({ page: 1, size: 10, name: '' })
const form = reactive({ id: null, name: '', code: '', address: '' })

async function load() {
  const res = await http.get('/universities', { params: query })
  list.value = res.data.records
  total.value = res.data.total
}

function openEdit(row) {
  Object.assign(form, row || { id: null, name: '', code: '', address: '' })
  visible.value = true
}

async function save() {
  if (form.id) await http.put(`/universities/${form.id}`, form)
  else await http.post('/universities', form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm(`确认删除院校「${row.name}」？`, '提示')
  await http.delete(`/universities/${row.id}`)
  ElMessage.success('已删除')
  load()
}

onMounted(load)
</script>

<style scoped>
.mt { margin-top: 16px; justify-content: flex-end; }
</style>
