<template>
  <div class="resource-authorization">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <el-button link @click="goBack">
            <el-icon><ArrowLeft /></el-icon>
            返回列表
          </el-button>
          <span class="title">资源授权 - {{ resourceInfo.resourceName }}</span>
        </div>
      </template>

      <div v-loading="loading" class="authorization-content">
        <!-- 资源信息 -->
        <div class="resource-info">
          <el-descriptions :column="2" border>
            <el-descriptions-item label="资源标识">
              {{ resourceInfo.resourceKey }}
            </el-descriptions-item>
            <el-descriptions-item label="资源名称">
              {{ resourceInfo.resourceName }}
            </el-descriptions-item>
            <el-descriptions-item label="资源类型">
              <el-tag :type="getResourceTypeTag(resourceInfo.resourceType)">
                {{ getResourceTypeName(resourceInfo.resourceType) }}
              </el-tag>
            </el-descriptions-item>
            <el-descriptions-item label="权限策略">
              {{ resourceInfo.policy?.policyName }}
            </el-descriptions-item>
          </el-descriptions>
        </div>

        <!-- 使用权限授权区 -->
        <div class="auth-section">
          <div class="section-header">
            <h3>使用权限授权 (Allow / Deny)</h3>
            <el-button type="primary" @click="handleAddAccessAuth">
              <el-icon><Plus /></el-icon>
              添加授权
            </el-button>
          </div>
          <el-table :data="accessAuthList" border style="width: 100%">
            <el-table-column prop="subjectType" label="授权对象类型" width="120">
              <template #default="scope">
                {{ getSubjectTypeName(scope.row.subjectType) }}
              </template>
            </el-table-column>
            <el-table-column prop="subjectId" label="授权对象ID" width="120" />
            <el-table-column prop="subjectName" label="授权对象名称" width="150" />
            <el-table-column prop="permissionType" label="权限类型" width="100">
              <template #default="scope">
                <el-tag :type="scope.row.permissionType === 'ALLOW' ? 'success' : 'danger'">
                  {{ scope.row.permissionType === 'ALLOW' ? '允许' : '禁用' }}
                </el-tag>
              </template>
            </el-table-column>
            <el-table-column prop="action" label="操作类型" width="100">
              <template #default="scope">
                {{ scope.row.action === 'USE' ? '使用' : '可见' }}
              </template>
            </el-table-column>
            <el-table-column prop="effectiveTime" label="生效时间" width="160" />
            <el-table-column prop="expireTime" label="失效时间" width="160" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="scope">
                <el-button
                  type="danger"
                  link
                  size="small"
                  @click="handleDeleteAccessAuth(scope.$index)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 数据权限授权区（仅API接口策略显示） -->
        <div v-if="resourceInfo.policy?.supportDataFilter" class="auth-section">
          <div class="section-header">
            <h3>数据权限授权 (Data Filter)</h3>
            <el-button type="primary" @click="handleAddDataAuth">
              <el-icon><Plus /></el-icon>
              添加授权
            </el-button>
          </div>
          <el-table :data="dataAuthList" border style="width: 100%">
            <el-table-column prop="subjectType" label="授权对象类型" width="120">
              <template #default="scope">
                {{ getSubjectTypeName(scope.row.subjectType) }}
              </template>
            </el-table-column>
            <el-table-column prop="subjectId" label="授权对象ID" width="120" />
            <el-table-column prop="subjectName" label="授权对象名称" width="150" />
            <el-table-column prop="dataScopeType" label="数据范围类型" width="120">
              <template #default="scope">
                {{ getDataScopeTypeName(scope.row.dataScopeType) }}
              </template>
            </el-table-column>
            <el-table-column prop="dataScopeValue" label="数据范围值" min-width="200" />
            <el-table-column prop="effectiveTime" label="生效时间" width="160" />
            <el-table-column prop="expireTime" label="失效时间" width="160" />
            <el-table-column label="操作" width="100" fixed="right">
              <template #default="scope">
                <el-button
                  type="danger"
                  link
                  size="small"
                  @click="handleDeleteDataAuth(scope.$index)"
                >
                  删除
                </el-button>
              </template>
            </el-table-column>
          </el-table>
        </div>

        <!-- 保存按钮 -->
        <div class="action-area">
          <el-button type="primary" size="large" @click="handleSave">
            <el-icon><Check /></el-icon>
            保存授权
          </el-button>
          <el-button size="large" @click="goBack">取消</el-button>
        </div>
      </div>
    </el-card>

    <!-- 添加使用权限授权对话框 -->
    <el-dialog
      v-model="accessAuthDialogVisible"
      title="添加使用权限授权"
      width="600px"
      @close="resetAccessAuthForm"
    >
      <el-form :model="accessAuthForm" label-width="120px" :rules="accessAuthRules" ref="accessAuthFormRef">
        <el-form-item label="授权对象类型" prop="subjectType">
          <el-select v-model="accessAuthForm.subjectType" placeholder="请选择" style="width: 100%">
            <el-option label="用户" value="USER" />
            <el-option label="组织" value="ORG" />
            <el-option label="用户组" value="GROUP" />
          </el-select>
        </el-form-item>
        <el-form-item label="授权对象ID" prop="subjectId">
          <el-input-number
            v-model="accessAuthForm.subjectId"
            :min="1"
            style="width: 100%"
            placeholder="请输入授权对象ID"
          />
        </el-form-item>
        <el-form-item label="权限类型" prop="permissionType">
          <el-radio-group v-model="accessAuthForm.permissionType">
            <el-radio label="ALLOW">允许 (Allow)</el-radio>
            <el-radio label="DENY">禁用 (Deny)</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="操作类型" prop="action">
          <el-radio-group v-model="accessAuthForm.action">
            <el-radio label="USE">使用 (Use)</el-radio>
            <el-radio label="VISIBILITY">可见 (Visibility)</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="生效时间">
          <el-date-picker
            v-model="accessAuthForm.effectiveTime"
            type="datetime"
            placeholder="选择生效时间（可选）"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="失效时间">
          <el-date-picker
            v-model="accessAuthForm.expireTime"
            type="datetime"
            placeholder="选择失效时间（可选）"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="accessAuthDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmAddAccessAuth">确定</el-button>
      </template>
    </el-dialog>

    <!-- 添加数据权限授权对话框 -->
    <el-dialog
      v-model="dataAuthDialogVisible"
      title="添加数据权限授权"
      width="600px"
      @close="resetDataAuthForm"
    >
      <el-form :model="dataAuthForm" label-width="120px" :rules="dataAuthRules" ref="dataAuthFormRef">
        <el-form-item label="授权对象类型" prop="subjectType">
          <el-select v-model="dataAuthForm.subjectType" placeholder="请选择" style="width: 100%">
            <el-option label="用户" value="USER" />
            <el-option label="组织" value="ORG" />
            <el-option label="用户组" value="GROUP" />
          </el-select>
        </el-form-item>
        <el-form-item label="授权对象ID" prop="subjectId">
          <el-input-number
            v-model="dataAuthForm.subjectId"
            :min="1"
            style="width: 100%"
            placeholder="请输入授权对象ID"
          />
        </el-form-item>
        <el-form-item label="数据范围类型" prop="dataScopeType">
          <el-select v-model="dataAuthForm.dataScopeType" placeholder="请选择" style="width: 100%">
            <el-option label="部门" value="DEPT" />
            <el-option label="用户" value="USER" />
            <el-option label="用户组" value="GROUP" />
          </el-select>
        </el-form-item>
        <el-form-item label="数据范围值" prop="dataScopeValue">
          <el-input
            v-model="dataAuthForm.dataScopeValue"
            type="textarea"
            :rows="3"
            placeholder='请输入数据范围值，支持JSON数组格式，如：[1, 2, 3] 或逗号分隔，如：1,2,3'
          />
          <div class="form-tip">
            提示：部门授权会自动包含所有下级部门的数据权限
          </div>
        </el-form-item>
        <el-form-item label="生效时间">
          <el-date-picker
            v-model="dataAuthForm.effectiveTime"
            type="datetime"
            placeholder="选择生效时间（可选）"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
        <el-form-item label="失效时间">
          <el-date-picker
            v-model="dataAuthForm.expireTime"
            type="datetime"
            placeholder="选择失效时间（可选）"
            style="width: 100%"
            value-format="YYYY-MM-DD HH:mm:ss"
          />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dataAuthDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleConfirmAddDataAuth">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { ArrowLeft, Plus, Check } from '@element-plus/icons-vue'
import { getResourceAuthorization, saveAuthorization } from '@/api/resource'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const resourceInfo = ref({})
const accessAuthList = ref([])
const dataAuthList = ref([])

// 使用权限授权对话框
const accessAuthDialogVisible = ref(false)
const accessAuthFormRef = ref(null)
const accessAuthForm = reactive({
  subjectType: '',
  subjectId: null,
  permissionType: 'ALLOW',
  action: 'USE',
  effectiveTime: '',
  expireTime: ''
})

const accessAuthRules = {
  subjectType: [{ required: true, message: '请选择授权对象类型', trigger: 'change' }],
  subjectId: [{ required: true, message: '请输入授权对象ID', trigger: 'blur' }],
  permissionType: [{ required: true, message: '请选择权限类型', trigger: 'change' }],
  action: [{ required: true, message: '请选择操作类型', trigger: 'change' }]
}

// 数据权限授权对话框
const dataAuthDialogVisible = ref(false)
const dataAuthFormRef = ref(null)
const dataAuthForm = reactive({
  subjectType: '',
  subjectId: null,
  dataScopeType: 'DEPT',
  dataScopeValue: '',
  effectiveTime: '',
  expireTime: ''
})

const dataAuthRules = {
  subjectType: [{ required: true, message: '请选择授权对象类型', trigger: 'change' }],
  subjectId: [{ required: true, message: '请输入授权对象ID', trigger: 'blur' }],
  dataScopeType: [{ required: true, message: '请选择数据范围类型', trigger: 'change' }],
  dataScopeValue: [{ required: true, message: '请输入数据范围值', trigger: 'blur' }]
}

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

// 加载授权数据
const loadData = async () => {
  loading.value = true
  try {
    const res = await getResourceAuthorization(route.params.id)
    if (res.code === 200) {
      resourceInfo.value = res.data
      accessAuthList.value = res.data.accessAuthorizations || []
      dataAuthList.value = res.data.dataAuthorizations || []
    }
  } catch (error) {
    ElMessage.error('加载授权数据失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 添加使用权限授权
const handleAddAccessAuth = () => {
  accessAuthDialogVisible.value = true
}

// 确认添加使用权限授权
const handleConfirmAddAccessAuth = async () => {
  if (!accessAuthFormRef.value) return
  
  await accessAuthFormRef.value.validate((valid) => {
    if (valid) {
      accessAuthList.value.push({
        ...accessAuthForm,
        subjectName: `ID: ${accessAuthForm.subjectId}` // TODO: 实际应该查询名称
      })
      accessAuthDialogVisible.value = false
      ElMessage.success('添加成功')
    }
  })
}

// 删除使用权限授权
const handleDeleteAccessAuth = (index) => {
  accessAuthList.value.splice(index, 1)
  ElMessage.success('删除成功')
}

// 重置使用权限授权表单
const resetAccessAuthForm = () => {
  Object.assign(accessAuthForm, {
    subjectType: '',
    subjectId: null,
    permissionType: 'ALLOW',
    action: 'USE',
    effectiveTime: '',
    expireTime: ''
  })
  accessAuthFormRef.value?.resetFields()
}

// 添加数据权限授权
const handleAddDataAuth = () => {
  dataAuthDialogVisible.value = true
}

// 确认添加数据权限授权
const handleConfirmAddDataAuth = async () => {
  if (!dataAuthFormRef.value) return
  
  await dataAuthFormRef.value.validate((valid) => {
    if (valid) {
      dataAuthList.value.push({
        ...dataAuthForm,
        subjectName: `ID: ${dataAuthForm.subjectId}` // TODO: 实际应该查询名称
      })
      dataAuthDialogVisible.value = false
      ElMessage.success('添加成功')
    }
  })
}

// 删除数据权限授权
const handleDeleteDataAuth = (index) => {
  dataAuthList.value.splice(index, 1)
  ElMessage.success('删除成功')
}

// 重置数据权限授权表单
const resetDataAuthForm = () => {
  Object.assign(dataAuthForm, {
    subjectType: '',
    subjectId: null,
    dataScopeType: 'DEPT',
    dataScopeValue: '',
    effectiveTime: '',
    expireTime: ''
  })
  dataAuthFormRef.value?.resetFields()
}

// 保存授权
const handleSave = async () => {
  try {
    await ElMessageBox.confirm('确定要保存授权配置吗？', '提示', {
      confirmButtonText: '确定',
      cancelButtonText: '取消',
      type: 'warning'
    })

    const data = {
      resourceId: parseInt(route.params.id),
      accessAuthorizations: accessAuthList.value.map(item => ({
        subjectType: item.subjectType,
        subjectId: item.subjectId,
        permissionType: item.permissionType,
        action: item.action,
        effectiveTime: item.effectiveTime || null,
        expireTime: item.expireTime || null
      })),
      dataAuthorizations: dataAuthList.value.map(item => ({
        subjectType: item.subjectType,
        subjectId: item.subjectId,
        dataScopeType: item.dataScopeType,
        dataScopeValue: item.dataScopeValue,
        effectiveTime: item.effectiveTime || null,
        expireTime: item.expireTime || null
      })),
      operatorId: 1 // TODO: 从登录信息获取
    }

    loading.value = true
    const res = await saveAuthorization(data)
    if (res.code === 200) {
      ElMessage.success('保存成功')
      loadData() // 重新加载数据
    }
  } catch (error) {
    if (error !== 'cancel') {
      ElMessage.error('保存失败')
      console.error(error)
    }
  } finally {
    loading.value = false
  }
}

// 返回列表
const goBack = () => {
  router.push('/resource/list')
}

onMounted(() => {
  loadData()
})
</script>

<style scoped>
.resource-authorization {
  width: 100%;
}

.box-card {
  box-shadow: 0 2px 12px 0 rgba(0, 0, 0, 0.1);
}

.card-header {
  display: flex;
  align-items: center;
  gap: 10px;
}

.title {
  font-size: 18px;
  font-weight: 600;
  color: #303133;
}

.authorization-content {
  padding: 20px 0;
}

.resource-info {
  margin-bottom: 30px;
}

.auth-section {
  margin-bottom: 30px;
}

.section-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 15px;
}

.section-header h3 {
  margin: 0;
  font-size: 16px;
  font-weight: 600;
  color: #303133;
}

.action-area {
  margin-top: 30px;
  text-align: center;
  padding-top: 20px;
  border-top: 1px solid #ebeef5;
}

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>

