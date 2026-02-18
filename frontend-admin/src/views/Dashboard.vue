<template>
  <div class="dashboard-container">
    <!-- 左侧边栏 -->
    <aside class="sidebar">
      <div class="sidebar-header">
        <h3>数据库连接</h3>
        <el-button type="primary" @click="showConnectionDialog = true">
          <el-icon><Plus /></el-icon>
          <span>新建连接</span>
        </el-button>
      </div>
      <div class="sidebar-content">
        <div class="connection-list" v-if="connections.length">
          <div v-for="conn in connections" :key="conn.id" 
               class="connection-item" :class="{ active: selectedConnection?.id === conn.id }"
               @click="selectConnection(conn)">
            <div class="conn-icon">
              <el-icon><Coin /></el-icon>
            </div>
            <div class="conn-info">
              <div class="conn-name">{{ conn.name }}</div>
              <div class="conn-host">{{ conn.host }}:{{ conn.port }}</div>
            </div>
            <el-button type="danger" size="small" text class="conn-delete" @click.stop="deleteConn(conn.id)">
              <el-icon><Delete /></el-icon>
            </el-button>
          </div>
        </div>
        <div v-else class="empty-state">
          <el-icon class="empty-icon"><Connection /></el-icon>
          <p>暂无数据库连接</p>
          <p class="empty-tip">点击上方按钮添加连接</p>
        </div>
      </div>
    </aside>

    <!-- 主内容区 -->
    <main class="main-content">
      <template v-if="selectedConnection">
        <!-- 数据库选择卡片 -->
        <div class="content-card">
          <div class="card-header">
            <h2><el-icon><Folder /></el-icon> 选择数据库</h2>
            <el-button size="small" @click="loadDatabases" :loading="loadingDbs">
              <el-icon><Refresh /></el-icon> 刷新
            </el-button>
          </div>
          <div class="card-body">
            <el-select v-model="selectedDatabase" placeholder="请选择数据库" size="large"
                       @change="loadTables" :loading="loadingDbs" style="width: 100%; max-width: 400px;">
              <el-option v-for="db in databases" :key="db" :label="db" :value="db" />
            </el-select>
          </div>
        </div>

        <!-- 表列表卡片 -->
        <div class="content-card" v-if="selectedDatabase">
          <div class="card-header">
            <h2><el-icon><Grid /></el-icon> 数据表</h2>
          </div>
          <div class="card-body">
            <div class="table-grid" v-if="tables.length">
              <div v-for="table in tables" :key="table.tableName"
                   class="table-item" :class="{ active: selectedTable?.tableName === table.tableName }"
                   @click="selectTable(table)">
                <el-icon class="table-icon"><Document /></el-icon>
                <div class="table-name">{{ table.tableName }}</div>
                <div class="table-comment" v-if="table.tableComment">{{ table.tableComment }}</div>
              </div>
            </div>
            <div v-else class="empty-state small">
              <el-icon class="empty-icon"><Document /></el-icon>
              <p>该数据库暂无表</p>
            </div>
          </div>
        </div>

        <!-- 表结构和生成卡片 -->
        <div class="content-card" v-if="selectedTable">
          <div class="card-header">
            <h2><el-icon><List /></el-icon> 表结构: {{ selectedTable.tableName }}</h2>
          </div>
          <div class="card-body">
            <el-table :data="columns" border stripe>
              <el-table-column prop="columnName" label="字段名" width="160" />
              <el-table-column prop="columnType" label="类型" width="160" />
              <el-table-column prop="isNullable" label="可空" width="80" align="center">
                <template #default="{ row }">
                  <el-tag :type="row.isNullable === 'YES' ? 'success' : 'danger'" size="small">
                    {{ row.isNullable === 'YES' ? '是' : '否' }}
                  </el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="columnKey" label="键" width="80" align="center">
                <template #default="{ row }">
                  <el-tag v-if="row.columnKey === 'PRI'" type="warning" size="small">主键</el-tag>
                  <el-tag v-else-if="row.columnKey" size="small">{{ row.columnKey }}</el-tag>
                </template>
              </el-table-column>
              <el-table-column prop="extra" label="额外" width="140" />
              <el-table-column prop="columnComment" label="注释" min-width="150" />
            </el-table>

            <div class="generate-section">
              <h3>生成测试数据</h3>
              <div class="generate-form">
                <el-input-number v-model="generateCount" :min="1" :max="10000" size="large" />
                <span class="generate-label">条记录</span>
                <el-button type="primary" size="large" @click="handleGenerate" :loading="generating">
                  <el-icon><MagicStick /></el-icon> 开始生成
                </el-button>
              </div>
              <p class="generate-tip">系统将根据字段类型智能生成测试数据，自增字段会自动跳过</p>
            </div>
          </div>
        </div>

        <!-- 生成历史卡片 -->
        <div class="content-card">
          <div class="card-header">
            <h2><el-icon><Clock /></el-icon> 生成历史</h2>
            <el-button size="small" @click="loadHistory">
              <el-icon><Refresh /></el-icon> 刷新
            </el-button>
          </div>
          <div class="card-body">
            <div class="history-list" v-if="history.length">
              <div v-for="item in history" :key="item.id" class="history-item" :class="{ error: item.status !== 1 }">
                <div class="history-main">
                  <div class="history-table">
                    <el-icon><Grid /></el-icon>
                    {{ item.databaseName }}.{{ item.tableName }}
                  </div>
                  <div class="history-meta">
                    <span class="history-count">生成 {{ item.recordCount }} 条</span>
                    <el-tag :type="item.status === 1 ? 'success' : 'danger'" size="small">
                      {{ item.status === 1 ? '成功' : '失败' }}
                    </el-tag>
                  </div>
                </div>
                <div class="history-time">{{ formatTime(item.createdAt) }}</div>
                <div v-if="item.status !== 1 && item.errorMessage" class="history-error">
                  {{ item.errorMessage }}
                </div>
              </div>
            </div>
            <div v-else class="empty-state small">
              <el-icon class="empty-icon"><Clock /></el-icon>
              <p>暂无生成记录</p>
            </div>
          </div>
        </div>
      </template>

      <!-- 未选择连接时的提示 -->
      <div v-else class="welcome-state">
        <el-icon class="welcome-icon"><DataAnalysis /></el-icon>
        <h2>欢迎使用智能数据生成器</h2>
        <p>请先选择或创建一个数据库连接开始使用</p>
      </div>
    </main>

    <!-- 新建连接对话框 -->
    <el-dialog v-model="showConnectionDialog" title="新建数据库连接" width="520px" :close-on-click-modal="false">
      <el-form ref="connFormRef" :model="connForm" :rules="connRules" label-width="100px" label-position="left">
        <el-form-item label="连接名称" prop="name">
          <el-input v-model="connForm.name" placeholder="例如: 本地测试库" />
        </el-form-item>
        <el-form-item label="主机地址" prop="host">
          <el-input v-model="connForm.host" placeholder="例如: localhost 或 mysql" />
        </el-form-item>
        <el-form-item label="端口" prop="port">
          <el-input-number v-model="connForm.port" :min="1" :max="65535" style="width: 100%;" controls-position="right" />
        </el-form-item>
        <el-form-item label="用户名" prop="username">
          <el-input v-model="connForm.username" placeholder="数据库用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="connForm.password" type="password" placeholder="数据库密码" show-password />
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="showConnectionDialog = false">取消</el-button>
          <el-button @click="handleTestConnection" :loading="testing">测试连接</el-button>
          <el-button type="primary" @click="handleSaveConnection" :loading="saving">保存连接</el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox } from 'element-plus'
import { 
  Plus, Delete, Connection, Refresh, Document, MagicStick, Clock, DataAnalysis,
  Folder, Grid, List, Coin
} from '@element-plus/icons-vue'
import { 
  getConnections, saveConnection, deleteConnection, testConnection,
  getDatabases, getTables, getColumns, generateData, getHistory 
} from '../api'

const connections = ref([])
const selectedConnection = ref(null)
const databases = ref([])
const selectedDatabase = ref('')
const tables = ref([])
const selectedTable = ref(null)
const columns = ref([])
const history = ref([])
const generateCount = ref(100)

const showConnectionDialog = ref(false)
const connFormRef = ref()
const connForm = reactive({
  name: '',
  host: 'mysql',
  port: 3306,
  username: 'root',
  password: ''
})
const connRules = {
  name: [{ required: true, message: '请输入连接名称', trigger: 'blur' }],
  host: [{ required: true, message: '请输入主机地址', trigger: 'blur' }],
  port: [{ required: true, message: '请输入端口', trigger: 'blur' }],
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const loadingDbs = ref(false)
const testing = ref(false)
const saving = ref(false)
const generating = ref(false)

// 格式化时间，去掉 T
const formatTime = (timeStr) => {
  if (!timeStr) return ''
  return timeStr.replace('T', ' ').substring(0, 19)
}

onMounted(() => {
  loadConnections()
  loadHistory()
})

const loadConnections = async () => {
  try {
    const res = await getConnections()
    connections.value = res.data || []
  } catch (e) {
    connections.value = []
  }
}

const selectConnection = async (conn) => {
  selectedConnection.value = conn
  selectedDatabase.value = ''
  selectedTable.value = null
  tables.value = []
  columns.value = []
  await loadDatabases()
}

const loadDatabases = async () => {
  if (!selectedConnection.value) return
  loadingDbs.value = true
  try {
    const res = await getDatabases(selectedConnection.value.id)
    databases.value = res.data || []
  } finally {
    loadingDbs.value = false
  }
}

const loadTables = async () => {
  if (!selectedDatabase.value) return
  selectedTable.value = null
  columns.value = []
  try {
    const res = await getTables(selectedConnection.value.id, selectedDatabase.value)
    tables.value = res.data || []
  } catch (e) {
    tables.value = []
  }
}

const selectTable = async (table) => {
  selectedTable.value = table
  try {
    const res = await getColumns(selectedConnection.value.id, selectedDatabase.value, table.tableName)
    columns.value = res.data || []
  } catch (e) {
    columns.value = []
  }
}

const handleTestConnection = async () => {
  await connFormRef.value.validate()
  testing.value = true
  try {
    await testConnection(connForm)
    ElMessage.success('连接成功')
  } finally {
    testing.value = false
  }
}

const handleSaveConnection = async () => {
  await connFormRef.value.validate()
  saving.value = true
  try {
    await saveConnection(connForm)
    ElMessage.success('保存成功')
    showConnectionDialog.value = false
    loadConnections()
    Object.assign(connForm, { name: '', host: 'mysql', port: 3306, username: 'root', password: '' })
  } finally {
    saving.value = false
  }
}

const deleteConn = async (id) => {
  await ElMessageBox.confirm('确定删除该连接吗？', '提示', { type: 'warning' })
  await deleteConnection(id)
  ElMessage.success('删除成功')
  if (selectedConnection.value?.id === id) {
    selectedConnection.value = null
  }
  loadConnections()
}

const handleGenerate = async () => {
  generating.value = true
  try {
    const res = await generateData({
      connectionId: selectedConnection.value.id,
      databaseName: selectedDatabase.value,
      tableName: selectedTable.value.tableName,
      count: generateCount.value
    })
    ElMessage.success(`成功生成 ${res.data} 条数据`)
    loadHistory()
  } finally {
    generating.value = false
  }
}

const loadHistory = async () => {
  try {
    const res = await getHistory()
    history.value = res.data || []
  } catch (e) {
    history.value = []
  }
}
</script>
