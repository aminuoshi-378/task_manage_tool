<template>
  <div class="tasks-list-container">
    <div class="toolbar">
      <el-button type="primary" @click="handleCreate">新建任务</el-button>
      <el-input
        v-model="keyword"
        placeholder="搜索任务"
        clearable
        style="width: 300px"
        @input="loadData"
      >
        <template #prefix>
          <el-icon><Search /></el-icon>
        </template>
      </el-input>
    </div>

    <el-card>
      <div class="filter-bar">
        <el-select v-model="filterStatus" placeholder="状态筛选" clearable style="width: 150px" @change="loadData">
          <el-option label="全部" value="" />
          <el-option label="待办" value="TODO" />
          <el-option label="进行中" value="IN_PROGRESS" />
          <el-option label="已完成" value="DONE" />
        </el-select>
        <el-select v-model="filterPriority" placeholder="优先级筛选" clearable style="width: 150px; margin-left: 10px" @change="loadData">
          <el-option label="全部" value="" />
          <el-option label="低" value="LOW" />
          <el-option label="中" value="MEDIUM" />
          <el-option label="高" value="HIGH" />
        </el-select>
      </div>

      <el-table :data="tableData" border style="width: 100%; margin-top: 20px">
        <el-table-column prop="id" label="ID" width="80" />
        <el-table-column prop="title" label="任务标题" min-width="200" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="getStatusType(row.status)">{{ getStatusLabel(row.status) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="优先级" width="100">
          <template #default="{ row }">
            <el-tag :type="getPriorityType(row.priority)">{{ getPriorityLabel(row.priority) }}</el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="assigneeName" label="负责人" width="120">
          <template #default="{ row }">
            {{ row.assigneeName || '未分配' }}
          </template>
        </el-table-column>
        <el-table-column prop="dueDate" label="截止日期" width="120" />
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleView(row)">查看</el-button>
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>

      <el-pagination
        v-model:current-page="pagination.current"
        v-model:page-size="pagination.size"
        :page-sizes="[10, 20, 50, 100]"
        :total="pagination.total"
        layout="total, sizes, prev, pager, next, jumper"
        style="margin-top: 20px; justify-content: flex-end"
        @size-change="loadData"
        @current-change="loadData"
      />
    </el-card>

    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="600px"
      @close="handleDialogClose"
    >
      <el-form :model="form" :rules="rules" ref="formRef" label-width="80px">
        <el-form-item label="任务标题" prop="title">
          <el-input v-model="form.title" placeholder="请输入任务标题" />
        </el-form-item>
        <el-form-item label="任务描述">
          <el-input
            v-model="form.description"
            type="textarea"
            :rows="3"
            placeholder="请输入任务描述"
          />
        </el-form-item>
        <el-form-item label="状态" prop="status">
          <el-select v-model="form.status" placeholder="请选择状态" style="width: 100%">
            <el-option label="待办" value="TODO" />
            <el-option label="进行中" value="IN_PROGRESS" />
            <el-option label="已完成" value="DONE" />
          </el-select>
        </el-form-item>
        <el-form-item label="优先级" prop="priority">
          <el-select v-model="form.priority" placeholder="请选择优先级" style="width: 100%">
            <el-option label="低" value="LOW" />
            <el-option label="中" value="MEDIUM" />
            <el-option label="高" value="HIGH" />
          </el-select>
        </el-form-item>
        <el-form-item label="负责人">
          <el-select v-model="form.assigneeId" placeholder="请选择负责人" clearable style="width: 100%">
            <el-option
              v-for="member in members"
              :key="member.id"
              :label="member.username"
              :value="member.id"
            />
          </el-select>
        </el-form-item>
        <el-form-item label="开始日期">
          <el-date-picker
            v-model="form.startDate"
            type="date"
            placeholder="选择开始日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
        <el-form-item label="截止日期">
          <el-date-picker
            v-model="form.dueDate"
            type="date"
            placeholder="选择截止日期"
            style="width: 100%"
            value-format="YYYY-MM-DD"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit" :loading="loading">确定</el-button>
      </template>
    </el-dialog>

    <el-dialog
      v-model="detailVisible"
      title="任务详情"
      width="800px"
      @close="handleDetailClose"
    >
      <div v-if="currentTask">
        <div class="task-detail-header">
          <h3>{{ currentTask.title }}</h3>
          <el-tag :type="getPriorityType(currentTask.priority)">
            {{ getPriorityLabel(currentTask.priority) }}
          </el-tag>
        </div>
        <el-divider />
        <div class="task-detail-info">
          <p><strong>状态：</strong>{{ getStatusLabel(currentTask.status) }}</p>
          <p><strong>描述：</strong>{{ currentTask.description || '暂无描述' }}</p>
          <p><strong>负责人：</strong>{{ currentTask.assigneeName || '未分配' }}</p>
          <p><strong>开始日期：</strong>{{ currentTask.startDate || '未设置' }}</p>
          <p><strong>截止日期：</strong>{{ currentTask.dueDate || '未设置' }}</p>
        </div>
        <el-divider />
        <div class="task-detail-actions">
          <el-button @click="handleEdit(currentTask)">编辑</el-button>
          <el-button type="danger" @click="handleDelete(currentTask)">删除</el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getTaskList, createTask, updateTask, deleteTask } from '@/api/task'
import { getMemberList } from '@/api/member'

const keyword = ref('')
const filterStatus = ref('')
const filterPriority = ref('')

const tableData = ref([])
const loading = ref(false)
const dialogVisible = ref(false)
const isEdit = ref(false)
const formRef = ref(null)

const pagination = reactive({
  current: 1,
  size: 10,
  total: 0
})

const form = reactive({
  id: null,
  title: '',
  description: '',
  status: 'TODO',
  priority: 'MEDIUM',
  assigneeId: null,
  startDate: '',
  dueDate: ''
})

const rules = {
  title: [{ required: true, message: '请输入任务标题', trigger: 'blur' }],
  status: [{ required: true, message: '请选择状态', trigger: 'change' }]
}

const dialogTitle = ref('')

const members = ref([])
const currentTask = ref(null)
const detailVisible = ref(false)
const comments = ref([])
const newComment = ref('')
const commentsLoading = ref(false)
const commentLoading = ref(false)

const loadData = async () => {
  loading.value = true
  try {
    const params = {
      current: pagination.current,
      size: pagination.size
    }
    if (filterStatus.value) params.status = filterStatus.value
    if (filterPriority.value) params.priority = filterPriority.value
    if (keyword.value) params.keyword = keyword.value

    const res = await getTaskList(params)
    tableData.value = res.data.records || []
    pagination.total = res.data.total || 0
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const loadMembers = async () => {
  try {
    const res = await getMemberList({ current: 1, size: 100 })
    members.value = res.data.records
  } catch (error) {
    console.error(error)
  }
}

const getStatusType = (status) => {
  const map = { TODO: '', IN_PROGRESS: 'warning', DONE: 'success' }
  return map[status] || ''
}

const getStatusLabel = (status) => {
  const map = { TODO: '待办', IN_PROGRESS: '进行中', DONE: '已完成' }
  return map[status] || status
}

const getPriorityType = (priority) => {
  const map = { LOW: 'info', MEDIUM: 'warning', HIGH: 'danger' }
  return map[priority] || 'info'
}

const getPriorityLabel = (priority) => {
  const map = { LOW: '低', MEDIUM: '中', HIGH: '高' }
  return map[priority] || priority
}

const handleCreate = () => {
  isEdit.value = false
  dialogTitle.value = '新建任务'
  dialogVisible.value = true
  Object.assign(form, {
    id: null,
    title: '',
    description: '',
    status: 'TODO',
    priority: 'MEDIUM',
    assigneeId: null,
    startDate: '',
    dueDate: ''
  })
}

const handleEdit = (task) => {
  detailVisible.value = false
  isEdit.value = true
  dialogTitle.value = '编辑任务'
  dialogVisible.value = true
  Object.assign(form, { ...task, startDate: task.startDate || '', dueDate: task.dueDate || '' })
}

const handleDelete = (task) => {
  ElMessageBox.confirm(`确定要删除任务 "${task.title}" 吗?`, '提示', {
    confirmButtonText: '确定',
    cancelButtonText: '取消',
    type: 'warning'
  }).then(async () => {
    try {
      await deleteTask(task.id)
      ElMessage.success('删除成功')
      loadData()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

const handleSubmit = async () => {
  await formRef.value.validate()
  loading.value = true
  try {
    if (isEdit.value) {
      await updateTask(form)
      ElMessage.success('更新成功')
    } else {
      await createTask(form)
      ElMessage.success('创建成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleView = (task) => {
  currentTask.value = task
  detailVisible.value = true
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

const handleDetailClose = () => {
  currentTask.value = null
  comments.value = []
  newComment.value = ''
}

onMounted(() => {
  loadData()
  loadMembers()
})
</script>

<style scoped>
.tasks-list-container {
  height: 100%;
  overflow: auto;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #fff;
  box-shadow: 0 2px 4px rgba(0, 21, 41, 0.08);
  margin-bottom: 20px;
}

.filter-bar {
  display: flex;
  align-items: center;
}

.task-detail-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.task-detail-header h3 {
  margin: 0;
}

.task-detail-info p {
  margin: 8px 0;
  color: #606266;
}

.task-detail-actions {
  display: flex;
  gap: 10px;
}
</style>
