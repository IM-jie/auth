<template>
  <div class="resource-list">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <span class="title">资源管理</span>
          <el-button type="primary" @click="handleCreate">
            <el-icon><Plus /></el-icon>
            创建资源
          </el-button>
        </div>
      </template>

      <!-- 搜索和筛选区域 -->
      <div class="search-area">
        <el-form :inline="true" :model="queryForm" class="search-form">
          <el-form-item label="关键词">
            <el-input
              v-model="queryForm.keyword"
              placeholder="资源名称/描述"
              clearable
              style="width: 200px"
              @keyup.enter="handleSearch"
            />
          </el-form-item>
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
          <el-form-item label="权限策略">
            <el-select
              v-model="queryForm.policyCode"
              placeholder="请选择"
              clearable
              style="width: 150px"
            >
              <el-option label="API接口策略" value="API_POLICY" />
              <el-option label="数据源策略" value="DATASOURCE_POLICY" />
              <el-option label="可见性策略" value="VISIBILITY_POLICY" />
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

      <!-- 资源列表表格 -->
      <el-table
        v-loading="loading"
        :data="tableData"
        stripe
        style="width: 100%"
        :default-sort="{ prop: 'createTime', order: 'descending' }"
      >
        <el-table-column prop="resourceName" label="资源名称" min-width="150" />
        <el-table-column prop="resourceType" label="资源类型" width="120">
          <template #default="scope">
            <el-tag :type="getResourceTypeTag(scope.row.resourceType)">
              {{ getResourceTypeName(scope.row.resourceType) }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="description" label="描述" min-width="200" show-overflow-tooltip />
        <el-table-column prop="policy.policyName" label="权限策略" width="150" />
        <el-table-column label="策略支持" width="200">
          <template #default="scope">
            <div class="policy-support">
              <el-tag v-if="scope.row.policy?.supportAccess" size="small" type="success">
                使用权限
              </el-tag>
              <el-tag v-if="scope.row.policy?.supportVisibility" size="small" type="info">
                可见权限
              </el-tag>
              <el-tag v-if="scope.row.policy?.supportDataFilter" size="small" type="warning">
                数据权限
              </el-tag>
            </div>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="200" fixed="right">
          <template #default="scope">
            <el-button
              type="primary"
              link
              size="small"
              @click="handleEdit(scope.row.id)"
            >
              编辑
            </el-button>
            <el-button
              type="primary"
              link
              size="small"
              @click="handleAuthorization(scope.row.id)"
            >
              授权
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
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { Search, Plus } from '@element-plus/icons-vue'
import { getResourceList, deleteResource } from '@/api/resource'

const router = useRouter()

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryForm = reactive({
  keyword: '',
  resourceType: '',
  policyCode: '',
  pageNum: 1,
  pageSize: 10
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

// 加载数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await getResourceList(queryForm)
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
  queryForm.keyword = ''
  queryForm.resourceType = ''
  queryForm.policyCode = ''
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

// 创建资源
const handleCreate = () => {
  router.push('/resource/create')
}

// 编辑资源
const handleEdit = (resourceId) => {
  router.push(`/resource/edit/${resourceId}`)
}

// 进入授权
const handleAuthorization = (resourceId) => {
  router.push(`/resource/authorization/${resourceId}`)
}

// 删除资源
const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(
      `确定要删除资源"${row.resourceName}"吗？`,
      '提示',
      {
        confirmButtonText: '确定',
        cancelButtonText: '取消',
        type: 'warning'
      }
    )

    const res = await deleteResource(row.id)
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
.resource-list {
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

.policy-support {
  display: flex;
  gap: 5px;
  flex-wrap: wrap;
}

.pagination-area {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>

