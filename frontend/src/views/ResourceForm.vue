<template>
  <div class="resource-form">
    <el-card class="box-card">
      <template #header>
        <div class="card-header">
          <el-button link @click="goBack">
            <el-icon><ArrowLeft /></el-icon>
            返回列表
          </el-button>
          <span class="title">{{ isEdit ? '编辑资源' : '创建资源' }}</span>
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
          <el-form-item label="资源标识" prop="resourceKey">
            <el-input
              v-model="form.resourceKey"
              placeholder="请输入资源唯一标识，如：api_user_list"
              :disabled="isEdit"
            />
            <div class="form-tip">资源标识创建后不可修改</div>
          </el-form-item>

          <el-form-item label="资源名称" prop="resourceName">
            <el-input v-model="form.resourceName" placeholder="请输入资源名称" />
          </el-form-item>

          <el-form-item label="资源类型" prop="resourceType">
            <el-select v-model="form.resourceType" placeholder="请选择资源类型" style="width: 100%">
              <el-option label="数据源" value="DATASOURCE" />
              <el-option label="表转接口" value="API" />
              <el-option label="BI报表" value="REPORT" />
              <el-option label="菜单数据" value="MENU" />
            </el-select>
          </el-form-item>

          <el-form-item label="权限策略" prop="policyId">
            <el-select
              v-model="form.policyId"
              placeholder="请选择权限策略"
              style="width: 100%"
              :loading="policyLoading"
            >
              <el-option
                v-for="policy in policyList"
                :key="policy.id"
                :label="policy.policyName"
                :value="policy.id"
              >
                <span style="float: left">{{ policy.policyName }}</span>
                <span style="float: right; color: #8492a6; font-size: 13px">
                  {{ policy.policyCode }}
                </span>
              </el-option>
            </el-select>
            <div class="form-tip">
              策略说明：
              <el-tag v-if="selectedPolicy?.supportAccess" size="small" type="success" style="margin-left: 5px">
                使用权限
              </el-tag>
              <el-tag v-if="selectedPolicy?.supportVisibility" size="small" type="info" style="margin-left: 5px">
                可见权限
              </el-tag>
              <el-tag v-if="selectedPolicy?.supportDataFilter" size="small" type="warning" style="margin-left: 5px">
                数据权限
              </el-tag>
            </div>
          </el-form-item>

          <el-form-item label="描述" prop="description">
            <el-input
              v-model="form.description"
              type="textarea"
              :rows="4"
              placeholder="请输入资源描述"
            />
          </el-form-item>

          <el-form-item label="状态" prop="status">
            <el-radio-group v-model="form.status">
              <el-radio :label="1">启用</el-radio>
              <el-radio :label="0">禁用</el-radio>
            </el-radio-group>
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
  getResource,
  createResource,
  updateResource,
  getPolicyList
} from '@/api/resource'

const router = useRouter()
const route = useRoute()

const loading = ref(false)
const submitting = ref(false)
const policyLoading = ref(false)
const formRef = ref(null)
const policyList = ref([])

const isEdit = computed(() => {
  return !!route.params.id
})

const form = reactive({
  resourceKey: '',
  resourceName: '',
  resourceType: '',
  policyId: null,
  description: '',
  status: 1
})

const rules = {
  resourceKey: [{ required: true, message: '请输入资源标识', trigger: 'blur' }],
  resourceName: [{ required: true, message: '请输入资源名称', trigger: 'blur' }],
  resourceType: [{ required: true, message: '请选择资源类型', trigger: 'change' }],
  policyId: [{ required: true, message: '请选择权限策略', trigger: 'change' }]
}

const selectedPolicy = computed(() => {
  return policyList.value.find(p => p.id === form.policyId)
})

// 加载策略列表
const loadPolicies = async () => {
  policyLoading.value = true
  try {
    const res = await getPolicyList()
    if (res.code === 200) {
      policyList.value = res.data || []
    }
  } catch (error) {
    ElMessage.error('加载策略列表失败')
    console.error(error)
  } finally {
    policyLoading.value = false
  }
}

// 加载资源详情（编辑时）
const loadResource = async () => {
  if (!isEdit.value) return

  loading.value = true
  try {
    const res = await getResource(route.params.id)
    if (res.code === 200) {
      const resource = res.data
      form.resourceKey = resource.resourceKey
      form.resourceName = resource.resourceName
      form.resourceType = resource.resourceType
      form.policyId = resource.policyId
      form.description = resource.description || ''
      form.status = resource.status
    }
  } catch (error) {
    ElMessage.error('加载资源详情失败')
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
        if (isEdit.value) {
          // 更新资源
          const res = await updateResource(route.params.id, form)
          if (res.code === 200) {
            ElMessage.success('资源更新成功')
            goBack()
          }
        } else {
          // 创建资源
          const res = await createResource(form)
          if (res.code === 200) {
            ElMessage.success('资源创建成功')
            goBack()
          }
        }
      } catch (error) {
        // 错误已在拦截器中处理，这里只记录日志
        console.error(error)
      } finally {
        submitting.value = false
      }
    }
  })
}

// 返回列表
const goBack = () => {
  router.push('/resource/list')
}

onMounted(() => {
  loadPolicies()
  if (isEdit.value) {
    loadResource()
  }
})
</script>

<style scoped>
.resource-form {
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

