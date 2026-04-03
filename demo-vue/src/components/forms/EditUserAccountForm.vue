<template>
  <el-dialog
    v-model="dialogVisible"
    title="编辑用户"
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
            <el-col :span="24"><el-form-item label="用户名" prop="userAccountName" >
                <el-input v-model="formData.userAccountName" disabled/>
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
      <el-button @click="dialogVisible=false">取消</el-button>
      <el-button type="primary" @click="handleSubmit">确认</el-button>
    </template>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, reactive, computed, watch, nextTick } from 'vue'
import { 
  ElMessage, 
  type FormInstance, 
  type FormRules,
  type ElMessageBoxOptions
} from 'element-plus'
import { api } from '@/service/api'
import type { UserAccount } from '@/types/account'


// Props 接口
export interface EditAccountRequestForm {
  modelValue: boolean
  oriInfo: UserAccount
  width?: string | number
}

const props = withDefaults(defineProps<EditAccountRequestForm>(), {
  width: '400px',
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

// 表单引用和初始数据
const formRef = ref<FormInstance>()
const initialData: UserAccount = {
  userAccountName: "",
  userPassword: "",
  displayName: "",
  role: "USER"
}
const formData = reactive<UserAccount>({ ...initialData })
watch(() => props.oriInfo, (newData) => {
    if(newData){
        formData.userAccountName = newData.userAccountName
        formData.userPassword = newData.userPassword
        formData.role = newData.role
        formData.displayName = newData.displayName
    }
})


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
    const param = {userAccountName: formData.userAccountName, userPassword: formData.userPassword, displayName: formData.displayName, role: formData.role}
    const response = await api.post('/admin/user/update', param)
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
:deep(.el-form-item) {
  margin-bottom: 20px;
}

:deep(.el-form-item__label) {
  font-weight: 500;
}

/* 调整表单输入框高度统一 */
:deep(.el-input) {
  height: 32px;
}

:deep(.el-input__wrapper) {
  height: 100%;
}
</style>