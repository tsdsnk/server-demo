<template>
  <el-dialog
    v-model="dialogVisible"
    title="新增用户"
    :width="width"
  >
    <el-form 
      :model="formData" 
      :rules="rules" 
      ref="formRef" 
      label-width="auto"
      label-position="right"
    >
        <el-row :gutter="10">
            <el-col :span="24"><el-form-item label="用户名" prop="userAccountName">
                <el-input v-model="formData.userAccountName"/>
            </el-form-item></el-col>
        </el-row>
        <el-row :gutter="10">
            <el-col :span="24"><el-form-item label="密码" prop="userPassword">
                <el-input v-model="formData.userPassword" show-password />
            </el-form-item></el-col>
        </el-row>
        <el-row :gutter="10">
            <el-col :span="24"><el-form-item label="昵称" prop="displayName">
                <el-input v-model="formData.displayName" />
            </el-form-item></el-col>
        </el-row>
        <el-row :gutter="10">
            <el-form-item label="权限" prop="role">
                <el-radio-group v-model="formData.role">
                    <el-radio value="ADMIN">Admin</el-radio>
                    <el-radio value="USER">User</el-radio>
                </el-radio-group>
            </el-form-item>
        </el-row>
      
    </el-form>
    
    <template #footer>
      <el-button @click="handleCancel">取消</el-button>
      <el-button 
        type="primary" 
        @click="handleSubmit"
      >
       确认 
      </el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch } from 'vue'
import { 
  ElMessage, 
  type FormInstance, 
  type FormRules 
} from 'element-plus'
import { api } from '@/service/api'
import type { UserAccount } from '@/types/account'

export interface AddAccountRequestForm {
  // 对话框相关
  modelValue: boolean
  width?: string | number
}

const props = withDefaults(defineProps<AddAccountRequestForm>(), {
  width: '300px',                  // 字符串默认值
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
  'submit-success': []
}>()

// 响应式数据
const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const formRef = ref<FormInstance>()
const initialData = {
    userAccountName: "",
    userPassword: "",
    displayName: "",
    role: "USER"
}
const formData = reactive<UserAccount>(initialData)

// 表单验证规则
const rules = reactive<FormRules<UserAccount>>({
  userAccountName: [
    { 
      required: true, 
      message: '用户名不能为空', 
      trigger: 'blur' 
    },
    { 
      pattern: /^[a-zA-Z0-9_]+$/,
      message: '用户名只能包含字母、数字、下划线', 
      trigger: 'blur' 
    },
    {
      min: 1,
      max: 32,
      message: '用户名长度应在1-32个字符之间',
      trigger: 'blur'
    }
  ],
  
  userPassword: [
    { 
      required: true, 
      message: '密码不能为空', 
      trigger: 'blur' 
    },
    { 
      pattern: /^[a-zA-Z0-9_]+$/,
      message: '密码只能包含字母、数字、下划线', 
      trigger: 'blur' 
    },
    {
      min: 1,
      max: 32,
      message: '密码长度应在1-32个字符之间',
      trigger: 'blur'
    }
  ],
  
  displayName: [
    { 
      required: true, 
      message: '昵称不能为空', 
      trigger: 'blur' 
    },
    {
      min: 1,
      max: 32,
      message: '昵称长度应在1-32个字符之间',
      trigger: 'blur'
    }
  ],
  
  // 如果 role 也是必填项，可以添加如下验证
  role: [
    { 
      required: true, 
      message: '角色不能为空', 
      trigger: 'change' 
    }
  ]
});


// 方法
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    // 表单验证
    await formRef.value.validate()
    const response = await api.post('/admin/user/add', formData)
    // console.log(response)
    if (response.code === 200){
      ElMessage.success("success")
    }else{
      ElMessage.error("fail: "+ response.data)
    }
    // 重置表单
    resetForm()

    emit('submit-success')
    dialogVisible.value = false
  } catch (error: any) {
    ElMessage.error('fail: ' + error.message)
  } 
}

const handleCancel = () => {
  resetForm()
  dialogVisible.value = false
}

const resetForm = () => {
  formRef.value?.resetFields()
  Object.assign(formData, initialData)
}

// 暴露方法给父组件
defineExpose({
  resetForm,
  validate: () => formRef.value?.validate(),
  clearValidate: () => formRef.value?.clearValidate()
})
</script>

<style scoped>
/* 可以根据需要添加样式 */
:deep(.el-form-item) {
  margin-bottom: 20px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}
</style>