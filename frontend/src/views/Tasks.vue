<template>
  <div class="tasks-container">
    <div class="toolbar">
      <div class="toolbar-left">
        <el-button type="primary" @click="handleCreate">新建任务</el-button>
        <el-radio-group v-model="viewMode" style="margin-left: 20px">
          <el-radio-button value="list">列表</el-radio-button>
          <el-radio-button value="kanban">看板</el-radio-button>
        </el-radio-group>
      </div>
      <div class="toolbar-right">
        <el-date-picker
          v-if="viewMode === 'kanban'"
          v-model="selectedDate"
          type="date"
          placeholder="选择日期筛选"
          format="YYYY-MM-DD"
          value-format="YYYY-MM-DD"
          clearable
          @change="loadData"
          style="width: 200px; margin-right: 10px"
        />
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
    </div>

    <!-- 列表视图 -->
    <div v-if="viewMode === 'list'" class="list-view">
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
          <el-table-column label="操作" width="200">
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
    </div>

    <!-- 看板视图 -->
    <div v-if="viewMode === 'kanban'" class="kanban" v-loading="loading">
      <div
        v-for="column in columns"
        :key="column.key"
        class="kanban-column"
      >
        <div class="column-header">
          <span class="column-title">{{ column.title }}</span>
          <el-badge :value="tasks[column.key]?.length || 0" type="primary" />
        </div>
        <div class="task-list" @drop="onDrop(column.key, $event)" @dragover.prevent>
          <div
            v-for="task in tasks[column.key]"
            :key="task.id"
            class="task-card"
            draggable="true"
            @dragstart="onDragStart(task, $event)"
            @click="handleView(task)"
          >
            <div class="task-header">
              <el-tag :type="getPriorityType(task.priority)" size="small">
                {{ getPriorityLabel(task.priority) }}
              </el-tag>
              <span v-if="task.dueDate" class="due-date">{{ task.dueDate }}</span>
            </div>
            <div class="task-title">{{ task.title }}</div>
            <div class="task-footer">
              <div class="assignee" v-if="task.assigneeId">
                <el-icon><User /></el-icon>
                <span>{{ task.assigneeName || '未分配' }}</span>
              </div>
            </div>
            <div class="task-actions">
              <el-button
                size="small"
                @click.stop="handleQuickUpdateStatus(task, getRelativeStatus(task.status))"
                :type="getStatusType(task.status)"
              >
                {{ getQuickStatusLabel(task.status) }}
              </el-button>
            </div>
          </div>
        </div>
      </div>
    </div>

    <!-- 新建/编辑任务对话框 -->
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

    <!-- 任务详情对话框 -->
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
        <el-divider />
        <div class="comments-section">
          <h4>评论</h4>
          <div class="comment-list" v-loading="commentsLoading">
            <div v-if="comments.length === 0" class="no-comments">暂无评论</div>
            <div v-else>
              <div v-for="comment in comments" :key="comment.id" class="comment-item">
                <div class="comment-header">
                  <span class="comment-user">{{ comment.userName }}</span>
                  <span class="comment-time">{{ comment.createTime }}</span>
                </div>
                <div class="comment-content">{{ comment.content }}</div>
              </div>
            </div>
          </div>
          <el-input
            v-model="newComment"
            type="textarea"
            :rows="3"
            placeholder="输入评论..."
            style="margin-top: 20px"
          />
          <el-button type="primary" @click="handleAddComment" style="margin-top: 10px" :loading="commentLoading">
            发表评论
          </el-button>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search } from '@element-plus/icons-vue'
import { getKanban, getTaskList, createTask, updateTask, deleteTask } from '@/api/task'
import { getMemberList } from '@/api/member'
import { getCommentsByTaskId, createComment } from '@/api/comment'

const viewMode = ref('kanban')
const filterStatus = ref('')
const filterPriority = ref('')
const selectedDate = ref(new Date().toISOString().split('T')[0])

const columns = [
  { key: 'TODO', title: '待办' },
  { key: 'IN_PROGRESS', title: '进行中' },
  { key: 'DONE', title: '已完成' }
]

// 列表视图数据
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

// 看板视图数据
const tasks = ref({
  TODO: [],
  IN_PROGRESS: [],
  DONE: []
})

const members = ref([])
const keyword = ref('')

// 详情和评论
const currentTask = ref(null)
const detailVisible = ref(false)
const comments = ref([])
const newComment = ref('')
const commentsLoading = ref(false)
const commentLoading = ref(false)

let draggedTask = null

// 加载列表数据
const loadData = async () => {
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
  }
}

// 加载看板数据
const loadKanbanData = async () => {
  loading.value = true
  try {
    const res = await getKanban(selectedDate.value)
    tasks.value = res.data || { TODO: [], IN_PROGRESS: [], DONE: [] }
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

const loadComments = async (taskId) => {
  commentsLoading.value = true
  try {
    const res = await getCommentsByTaskId(taskId)
    comments.value = res.data || []
  } catch (error) {
    console.error(error)
  } finally {
    commentsLoading.value = false
  }
}

// 状态相关方法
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

const getRelativeStatus = (status) => {
  const map = { TODO: 'IN_PROGRESS', IN_PROGRESS: 'DONE', DONE: 'TODO' }
  return map[status]
}

const getQuickStatusLabel = (status) => {
  const map = { TODO: '开始', IN_PROGRESS: '完成', DONE: '重置' }
  return map[status]
}

// 拖拽功能
const onDragStart = (task, event) => {
  draggedTask = task
  event.dataTransfer.effectAllowed = 'move'
}

const onDrop = async (status, event) => {
  event.preventDefault()
  if (!draggedTask || draggedTask.status === status) return

  try {
    await updateTask({ id: draggedTask.id, title: draggedTask.title, status })
    ElMessage.success('状态更新成功')
    loadKanbanData()
  } catch (error) {
    console.error(error)
  }
  draggedTask = null
}

// 快速更新状态
const handleQuickUpdateStatus = async (task, newStatus) => {
  ElMessageBox.confirm(
    `确定要将任务 "${task.title}" ${getStatusLabel(newStatus)} 吗?`,
    '确认操作',
    {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    }
  ).then(async () => {
    try {
      await updateTask({ id: task.id, title: task.title, status: newStatus })
      ElMessage.success('状态更新成功')
      loadKanbanData()
    } catch (error) {
      console.error(error)
    }
  }).catch(() => {})
}

// 列表操作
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
      if (viewMode.value === 'list') {
        loadData()
      } else {
        loadKanbanData()
      }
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
    if (viewMode.value === 'list') {
      loadData()
    } else {
      loadKanbanData()
    }
  } catch (error) {
    console.error(error)
  } finally {
    loading.value = false
  }
}

const handleView = async (task) => {
  currentTask.value = task
  detailVisible.value = true
  await loadComments(task.id)
}

const handleDialogClose = () => {
  formRef.value?.resetFields()
}

const handleDetailClose = () => {
  currentTask.value = null
  comments.value = []
  newComment.value = ''
}

// 评论功能
const handleAddComment = async () => {
  if (!newComment.value.trim()) {
    ElMessage.warning('请输入评论内容')
    return
  }
  commentLoading.value = true
  try {
    await createComment({ taskId: currentTask.value.id, content: newComment.value })
    ElMessage.success('评论成功')
    newComment.value = ''
    await loadComments(currentTask.value.id)
  } catch (error) {
    console.error(error)
  } finally {
    commentLoading.value = false
  }
}

// 查看详情时切换到列表模式
const handleQuickView = (task) => {
  viewMode.value = 'list'
  handleView(task)
}

onMounted(() => {
  if (viewMode.value === 'kanban') {
    loadKanbanData()
  } else {
    loadData()
  }
  loadMembers()
})
</script>

<style scoped>
.tasks-container {
  height: 100vh;
  display: flex;
  flex-direction: column;
}

.toolbar {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 16px 20px;
  background: #fff;
  box-shadow: 0 2px 4px rgba(0, 21, 41, 0.08);
}

.toolbar-left,
.toolbar-right {
  display: flex;
  align-items: center;
}

.toolbar-right {
  gap: 10px;
}

/* 列表视图样式 */
.list-view {
  flex: 1;
  overflow: auto;
  padding: 20px;
}

.filter-bar {
  display: flex;
  align-items: center;
}

/* 看板视图样式 */
.kanban {
  display: flex;
  gap: 20px;
  height: calc(100vh - 100px);
  padding: 20px;
}

.kanban-column {
  flex: 1;
  background: #f5f7fa;
  border-radius: 8px;
  padding: 16px;
  display: flex;
  flex-direction: column;
  min-width: 300px;
}

.column-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 16px;
  font-weight: bold;
  font-size: 16px;
}

.task-list {
  flex: 1;
  overflow-y: auto;
}

.task-card {
  background: white;
  border-radius: 8px;
  padding: 16px;
  margin-bottom: 12px;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 0 2px 4px rgba(0, 0, 0, 0.1);
  position: relative;
}

.task-card:hover {
  box-shadow: 0 4px 8px rgba(0, 0, 0, 0.15);
  transform: translateY(-2px);
}

.task-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.task-title {
  font-weight: 500;
  margin-bottom: 12px;
  word-break: break-word;
}

.task-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.assignee {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: #909399;
}

.due-date {
  font-size: 12px;
  color: #909399;
}

.task-actions {
  position: absolute;
  bottom: 16px;
  right: 16px;
}

/* 任务详情样式 */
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

/* 评论样式 */
.comments-section h4 {
  margin-bottom: 16px;
}

.comment-list {
  max-height: 300px;
  overflow-y: auto;
  margin-bottom: 16px;
}

.no-comments {
  text-align: center;
  color: #909399;
  padding: 20px 0;
}

.comment-item {
  background: #f5f7fa;
  border-radius: 8px;
  padding: 12px;
  margin-bottom: 12px;
}

.comment-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 8px;
}

.comment-user {
  font-weight: 500;
  color: #409eff;
}

.comment-time {
  font-size: 12px;
  color: #909399;
}

.comment-content {
  color: #606266;
  word-break: break-word;
}
</style>
