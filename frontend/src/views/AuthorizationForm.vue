<template>
  <div class="authorization-form">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <el-button link @click="goBack">
            <el-icon><ArrowLeft /></el-icon>
            返回列表
          </el-button>
          <span class="title">{{ isEdit ? '编辑授权' : '创建授权' }}</span>
        </div>
      </template>

      <div v-loading="loading">
        <el-form
          ref="formRef"
          :model="form"
          :rules="rules"
          label-width="120px"
          style="max-width: 800px"
        >
          <el-form-item label="授权类型" prop="authType">
            <el-radio-group
              v-model="form.authType"
              :disabled="isEdit"
              @change="handleAuthTypeChange"
            >
              <el-radio label="ACCESS">使用权限</el-radio>
              <el-radio label="DATA">数据权限</el-radio>
            </el-radio-group>
            <div class="form-tip">授权类型创建后不可修改</div>
          </el-form-item>

          <el-form-item label="资源" prop="resourceId">
            <el-select
              v-model="form.resourceId"
              placeholder="请选择资源"
              filterable
              style="width: 100%"
              :loading="resourceLoading"
            >
              <el-option
                v-for="resource in resourceList"
                :key="resource.id"
                :label="resource.resourceName"
                :value="resource.id"
              >
                <span style="float: left">{{ resource.resourceName }}</span>
                <span style="float: right; color: #8492a6; font-size: 13px">
                  {{ resource.resourceKey }}
                </span>
              </el-option>
            </el-select>
          </el-form-item>

          <el-form-item label="授权对象类型" prop="subjectType">
            <el-select v-model="form.subjectType" placeholder="请选择" style="width: 100%">
              <el-option label="用户" value="USER" />
              <el-option label="组织" value="ORG" />
              <el-option label="用户组" value="GROUP" />
            </el-select>
          </el-form-item>

          <el-form-item label="授权对象ID" prop="subjectId">
            <el-input-number
              v-model="form.subjectId"
              :min="1"
              style="width: 100%"
              placeholder="请输入授权对象ID"
            />
          </el-form-item>

          <!-- 使用权限授权字段 -->
          <template v-if="form.authType === 'ACCESS'">
            <el-form-item label="权限类型" prop="permissionType">
              <el-radio-group v-model="form.permissionType">
                <el-radio label="ALLOW">允许 (Allow)</el-radio>
                <el-radio label="DENY">禁用 (Deny)</el-radio>
              </el-radio-group>
            </el-form-item>

            <el-form-item label="操作类型" prop="action">
              <el-radio-group v-model="form.action">
                <el-radio label="USE">使用 (Use)</el-radio>
                <el-radio label="VISIBILITY">可见 (Visibility)</el-radio>
              </el-radio-group>
            </el-form-item>
          </template>

          <!-- 数据权限授权字段 -->
          <template v-if="form.authType === 'DATA'">
            <el-form-item label="数据范围类型" prop="dataScopeType">
              <el-select v-model="form.dataScopeType" placeholder="请选择" style="width: 100%">
                <el-option label="部门" value="DEPT" />
                <el-option label="用户" value="USER" />
                <el-option label="用户组" value="GROUP" />
              </el-select>
            </el-form-item>

            <el-form-item label="数据范围值" prop="dataScopeValue">
              <el-input
                v-model="form.dataScopeValue"
                type="textarea"
                :rows="3"
                placeholder='请输入数据范围值，支持JSON数组格式，如：[1, 2, 3] 或逗号分隔，如：1,2,3'
              />
              <div class="form-tip">提示：部门授权会自动包含所有下级部门的数据权限</div>
            </el-form-item>
          </template>

          <el-form-item label="生效时间">
            <el-date-picker
              v-model="form.effectiveTime"
              type="datetime"
              placeholder="选择生效时间（可选）"
              style="width: 100%"
              value-format="YYYY-MM-DD HH:mm:ss"
            />
          </el-form-item>

          <el-form-item label="失效时间">
            <el-date-picker
              v-model="form.expireTime"
              type="datetime"
              placeholder="选择失效时间（可选）"
              style="width: 100%"
              value-format="YYYY-MM-DD HH:mm:ss"
            />
          </el-form-item>

          <el-form-item>
            <el-button type="primary" @click="handleSubmit" :loading="submitting">
              {{ isEdit ? '更新' : '创建' }}
            </el-button>
            <el-button @click="goBack">取消</el-button>
          </el-form-item>
        </el-form>
      </div>
    </el-card>
  </div>
</template>

<script setup>
import { ref, reactive, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { ArrowLeft } from '@element-plus/icons-vue'
import {
  getAuthorization,
  createAuthorization,
  updateAuthorization
} from '@/api/authorization'
import { getResourceList } from '@/api/resource'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const submitting = ref(false)
const resourceLoading = ref(false)
const formRef = ref(null)
const resourceList = ref([])

const isEdit = computed(() => {
  return route.params.id && route.params.authType
})

const form = reactive({
  authType: 'ACCESS',
  resourceId: null,
  subjectType: '',
  subjectId: null,
  permissionType: 'ALLOW',
  action: 'USE',
  dataScopeType: 'DEPT',
  dataScopeValue: '',
  effectiveTime: '',
  expireTime: ''
})

const rules = computed(() => {
  const baseRules = {
    authType: [{ required: true, message: '请选择授权类型', trigger: 'change' }],
    resourceId: [{ required: true, message: '请选择资源', trigger: 'change' }],
    subjectType: [{ required: true, message: '请选择授权对象类型', trigger: 'change' }],
    subjectId: [{ required: true, message: '请输入授权对象ID', trigger: 'blur' }]
  }

  if (form.authType === 'ACCESS') {
    baseRules.permissionType = [
      { required: true, message: '请选择权限类型', trigger: 'change' }
    ]
    baseRules.action = [{ required: true, message: '请选择操作类型', trigger: 'change' }]
  } else if (form.authType === 'DATA') {
    baseRules.dataScopeType = [
      { required: true, message: '请选择数据范围类型', trigger: 'change' }
    ]
    baseRules.dataScopeValue = [
      { required: true, message: '请输入数据范围值', trigger: 'blur' }
    ]
  }

  return baseRules
})

// 授权类型改变
const handleAuthTypeChange = () => {
  // 重置相关字段
  if (form.authType === 'ACCESS') {
    form.dataScopeType = 'DEPT'
    form.dataScopeValue = ''
  } else {
    form.permissionType = 'ALLOW'
    form.action = 'USE'
  }
}

// 加载资源列表
const loadResources = async () => {
  resourceLoading.value = true
  try {
    const res = await getResourceList({ pageNum: 1, pageSize: 1000 })
    if (res.code === 200) {
      resourceList.value = res.data.list || []
    }
  } catch (error) {
    ElMessage.error('加载资源列表失败')
    console.error(error)
  } finally {
    resourceLoading.value = false
  }
}

// 加载授权详情（编辑时）
const loadAuthorization = async () => {
  if (!isEdit.value) return

  loading.value = true
  try {
    const res = await getAuthorization(route.params.authType, route.params.id)
    if (res.code === 200) {
      const data = res.data
      form.authType = data.authType
      form.resourceId = data.resourceId
      form.subjectType = data.subjectType
      form.subjectId = data.subjectId
      form.effectiveTime = data.effectiveTime || ''
      form.expireTime = data.expireTime || ''

      if (data.authType === 'ACCESS') {
        form.permissionType = data.permissionType
        form.action = data.action
      } else if (data.authType === 'DATA') {
        form.dataScopeType = data.dataScopeType
        form.dataScopeValue = data.dataScopeValue
      }
    }
  } catch (error) {
    ElMessage.error('加载授权详情失败')
    console.error(error)
  } finally {
    loading.value = false
  }
}

// 提交表单
const handleSubmit = async () => {
  if (!formRef.value) return

  await formRef.value.validate(async (valid) => {
    if (valid) {
      submitting.value = true
      try {
        const data = {
          authType: form.authType,
          resourceId: form.resourceId,
          subjectType: form.subjectType,
          subjectId: form.subjectId,
          effectiveTime: form.effectiveTime || null,
          expireTime: form.expireTime || null,
          operatorId: 1 // TODO: 从登录信息获取
        }

        if (form.authType === 'ACCESS') {
          data.permissionType = form.permissionType
          data.action = form.action
        } else if (form.authType === 'DATA') {
          data.dataScopeType = form.dataScopeType
          data.dataScopeValue = form.dataScopeValue
        }

        if (isEdit.value) {
          // 更新授权
          const res = await updateAuthorization(
            route.params.authType,
            route.params.id,
            data
          )
          if (res.code === 200) {
            ElMessage.success('授权更新成功')
            goBack()
          }
        } else {
          // 创建授权
          const res = await createAuthorization(data)
          if (res.code === 200) {
            ElMessage.success('授权创建成功')
            goBack()
          }
        }
      } catch (error) {
        console.error(error)
      } finally {
        submitting.value = false
      }
    }
  })
}

// 返回列表
const goBack = () => {
  router.push('/authorization/list')
}

onMounted(() => {
  loadResources()
  if (isEdit.value) {
    loadAuthorization()
  }
})
</script>

<style scoped>
.authorization-form {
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

.form-tip {
  font-size: 12px;
  color: #909399;
  margin-top: 5px;
}
</style>

