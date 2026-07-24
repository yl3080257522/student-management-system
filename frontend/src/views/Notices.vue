<template>
  <div class="page-card">
    <div class="filter-bar">
      <el-input v-model="query.title" placeholder="标题关键词" clearable style="width:220px" />
      <el-button type="primary" @click="load">查询</el-button>
      <el-button v-if="!user.isStudent" type="success" @click="openEdit()">发布通知</el-button>
    </div>
    <el-table :data="list" border>
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="collegeId" label="可见范围" width="120">
        <template #default="{ row }">{{ row.collegeId ? `学院#${row.collegeId}` : '全校' }}</template>
      </el-table-column>
      <el-table-column prop="createdAt" label="发布时间" width="180" />
      <el-table-column label="操作" width="200">
        <template #default="{ row }">
          <el-button link type="primary" @click="view(row)">查看</el-button>
          <el-button v-if="!user.isStudent" link type="primary" @click="openEdit(row)">编辑</el-button>
          <el-button v-if="!user.isStudent" link type="danger" @click="remove(row)">删除</el-button>
        </template>
      </el-table-column>
    </el-table>
    <el-pagination class="mt" layout="total, prev, pager, next" :total="total" v-model:current-page="query.page" @current-change="load" />

    <el-dialog v-model="visible" :title="form.id ? '编辑通知' : '发布通知'" width="640px" align-center>
      <el-form label-width="90px">
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="可见学院">
          <el-select v-model="form.collegeId" clearable placeholder="不选则为全校可见" style="width:100%">
            <el-option v-for="c in colleges" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="内容"><el-input v-model="form.content" type="textarea" :rows="6" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="viewVisible" title="通知详情" width="640px" align-center>
      <h3>{{ current?.title }}</h3>
      <p style="color:#789; font-size:13px">{{ current?.createdAt }}</p>
      <div style="white-space:pre-wrap; line-height:1.7">{{ current?.content }}</div>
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
const visible = ref(false)
const viewVisible = ref(false)
const current = ref(null)
const query = reactive({ page: 1, size: 10, title: '' })
const form = reactive({ id: null, title: '', content: '', collegeId: null })

async function loadOptions() {
  if (!user.isStudent) {
    colleges.value = (await http.get('/colleges/all')).data
  }
}

async function load() {
  const res = await http.get('/notices', { params: query })
  list.value = res.data.records
  total.value = res.data.total
}

function openEdit(row) {
  Object.assign(form, row || { id: null, title: '', content: '', collegeId: null })
  visible.value = true
}

function view(row) {
  current.value = row
  viewVisible.value = true
}

async function save() {
  if (form.id) await http.put(`/notices/${form.id}`, form)
  else await http.post('/notices', form)
  ElMessage.success('保存成功')
  visible.value = false
  load()
}

async function remove(row) {
  await ElMessageBox.confirm('确认删除该通知？', '提示')
  await http.delete(`/notices/${row.id}`)
  ElMessage.success('已删除')
  load()
}

onMounted(async () => { await loadOptions(); load() })
</script>

<style scoped>
.mt { margin-top: 16px; justify-content: flex-end; }
</style>
