<template>
  <div class="authorization-list">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span class="title">授权管理</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            创建授权
          </el-button>
        </div>
      </template>

      <!-- 搜索和筛选区域 -->
      <div class="search-area">
        <el-form :inline="true" :model="queryForm" class="search-form">
          <el-form-item label="资源类型">
            <el-select
              v-model="queryForm.resourceType"
              placeholder="请选择"
              clearable
              style="width: 150px"
            >
              <el-option label="数据源" value="DATASOURCE" />
              <el-option label="表转接口" value="API" />
              <el-option label="BI报表" value="REPORT" />
              <el-option label="菜单数据" value="MENU" />
            </el-select>
          </el-form-item>
          <el-form-item label="授权类型">
            <el-select
              v-model="queryForm.authType"
              placeholder="请选择"
              clearable
              style="width: 150px"
            >
              <el-option label="使用权限" value="ACCESS" />
              <el-option label="数据权限" value="DATA" />
            </el-select>
          </el-form-item>
          <el-form-item label="授权对象类型">
            <el-select
              v-model="queryForm.subjectType"
              placeholder="请选择"
              clearable
              style="width: 150px"
            >
              <el-option label="用户" value="USER" />
              <el-option label="组织" value="ORG" />
              <el-option label="用户组" value="GROUP" />
            </el-select>
          </el-form-item>
          <el-form-item label="权限类型">
            <el-select
              v-model="queryForm.permissionType"
              placeholder="请选择"
              clearable
              style="width: 150px"
            >
              <el-option label="允许" value="ALLOW" />
              <el-option label="禁用" value="DENY" />
            </el-select>
          </el-form-item>
          <el-form-item>
            <el-button type="primary" @click="handleSearch">
              <el-icon><Search /></el-icon>
              搜索
            </el-button>
            <el-button @click="handleReset">重置</el-button>
          </el-form-item>
        </el-form>
      </div>

      <!-- 授权列表表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        style="width: 100%"
      >
        <el-table-column prop="resourceName" label="资源名称" min-width="150" />
        <el-table-column prop="resourceType" label="资源类型" width="120">
          <template #default="scope">
            <el-tag :type="getResourceTypeTag(scope.row.resourceType)">
              {{ getResourceTypeName(scope.row.resourceType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="authType" label="授权类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.authType === 'ACCESS' ? 'primary' : 'warning'">
              {{ scope.row.authType === 'ACCESS' ? '使用权限' : '数据权限' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="subjectType" label="授权对象类型" width="120">
          <template #default="scope">
            {{ getSubjectTypeName(scope.row.subjectType) }}
          </template>
        </el-table-column>
        <el-table-column prop="subjectId" label="授权对象ID" width="120" />
        <el-table-column v-if="showAccessColumn" prop="permissionType" label="权限类型" width="100">
          <template #default="scope">
            <el-tag :type="scope.row.permissionType === 'ALLOW' ? 'success' : 'danger'">
              {{ scope.row.permissionType === 'ALLOW' ? '允许' : '禁用' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column v-if="showAccessColumn" prop="action" label="操作类型" width="100">
          <template #default="scope">
            {{ scope.row.action === 'USE' ? '使用' : '可见' }}
          </template>
        </el-table-column>
        <el-table-column v-if="showDataColumn" prop="dataScopeType" label="数据范围类型" width="120">
          <template #default="scope">
            {{ getDataScopeTypeName(scope.row.dataScopeType) }}
          </template>
        </el-table-column>
        <el-table-column v-if="showDataColumn" prop="dataScopeValue" label="数据范围值" min-width="150" show-overflow-tooltip />
        <el-table-column prop="effectiveTime" label="生效时间" width="160" />
        <el-table-column prop="expireTime" label="失效时间" width="160" />
        <el-table-column label="操作" width="150" fixed="right">
          <template #default="scope">
            <el-button
              type="primary"
              link
              size="small"
              @click="handleEdit(scope.row)"
            >
              编辑
            </el-button>
            <el-button
              type="danger"
              link
              size="small"
              @click="handleDelete(scope.row)"
            >
              删除
            </el-button>
          </template>
        </el-table-column>
      </el-table>

      <!-- 分页 -->
      <div class="pagination-area">
        <el-pagination
          v-model:current-page="queryForm.pageNum"
          v-model:page-size="queryForm.pageSize"
          :page-sizes="[10, 20, 50, 100]"
          :total="total"
          layout="total, sizes, prev, pager, next, jumper"
          @size-change="handleSizeChange"
          @current-change="handleCurrentChange"
        />
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getAuthorizationList, deleteAuthorization } from '@/api/authorization'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryForm = reactive({
  resourceType: '',
  authType: '',
  subjectType: '',
  permissionType: '',
  pageNum: 1,
  pageSize: 10
})

// 根据筛选条件决定显示哪些列
const showAccessColumn = computed(() => {
  return !queryForm.authType || queryForm.authType === 'ACCESS'
})

const showDataColumn = computed(() => {
  return !queryForm.authType || queryForm.authType === 'DATA'
})

// 获取资源类型名称
const getResourceTypeName = (type) => {
  const typeMap = {
    DATASOURCE: '数据源',
    API: '表转接口',
    REPORT: 'BI报表',
    MENU: '菜单数据'
  }
  return typeMap[type] || type
}

// 获取资源类型标签类型
const getResourceTypeTag = (type) => {
  const tagMap = {
    DATASOURCE: 'primary',
    API: 'success',
    REPORT: 'warning',
    MENU: 'info'
  }
  return tagMap[type] || ''
}

// 获取授权对象类型名称
const getSubjectTypeName = (type) => {
  const typeMap = {
    USER: '用户',
    ORG: '组织',
    GROUP: '用户组'
  }
  return typeMap[type] || type
}

// 获取数据范围类型名称
const getDataScopeTypeName = (type) => {
  const typeMap = {
    DEPT: '部门',
    USER: '用户',
    GROUP: '用户组'
  }
  return typeMap[type] || type
}

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await getAuthorizationList(queryForm)
    if (res.code === 200) {
      tableData.value = res.data.list || []
      total.value = res.data.total || 0
    }
  } catch (error) {
    ElMessage.error('加载数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 搜索
const handleSearch = () => {
  queryForm.pageNum = 1
  loadData()
}

// 重置
const handleReset = () => {
  queryForm.resourceType = ''
  queryForm.authType = ''
  queryForm.subjectType = ''
  queryForm.permissionType = ''
  queryForm.pageNum = 1
  loadData()
}

// 分页大小改变
const handleSizeChange = (val) => {
  queryForm.pageSize = val
  queryForm.pageNum = 1
  loadData()
}

// 当前页改变
const handleCurrentChange = (val) => {
  queryForm.pageNum = val
  loadData()
}

// 创建授权
const handleCreate = () => {
  router.push('/authorization/create')
}

// 编辑授权
const handleEdit = (row) => {
  router.push(`/authorization/edit/${row.authType}/${row.id}`)
}

// 删除授权
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定要删除这条授权记录吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const res = await deleteAuthorization(row.authType, row.id)
    if (res.code === 200) {
      ElMessage.success('删除成功')
      loadData()
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('删除失败')
      console.error(error)
    }
  }
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.authorization-list {
  width: 100%;
}

.box-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.search-area {
  margin-bottom: 20px;
  padding: 20px;
  background-color: #f5f7fa;
  border-radius: 4px;
}

.search-form {
  margin: 0;
}

.pagination-area {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

