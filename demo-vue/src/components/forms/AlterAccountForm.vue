<template>
  <el-dialog
    v-model="dialogVisible"
    title="编辑账户"
    :width="width"
  >
    <el-form 
      :model="formData" 
      :rules="rules" 
      ref="formRef" 
      label-width="auto"
      label-position="right"
    >
      <el-form-item label="密码" prop="password">
        <el-input 
          v-model="formData.password" 
          type="password" 
          show-password
          placeholder="请输入密码" 
          clearable
        />
      </el-form-item>
      
      <el-form-item label="昵称" prop="displayName">
        <el-input 
          v-model="formData.displayName" 
          placeholder="请输入昵称" 
          clearable
        />
      </el-form-item>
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

export interface AlterAccountFormData {
  password?: string
  displayName?: string
}

export interface AlterAccountFormProps {
  // 对话框相关
  modelValue: boolean
  title?: string
  width?: string | number
  
  // 表单数据
  initialData?: AlterAccountFormData

}

const props = withDefaults(defineProps<AlterAccountFormProps>(), {
  width: '500px',
})

const emit = defineEmits<{
  'update:modelValue': [value: boolean]
}>()

// 响应式数据
const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})

const formRef = ref<FormInstance>()

// 表单数据
const formData = reactive<AlterAccountFormData>({
  password: '',
  displayName: '',
})

// 表单验证规则
const rules = reactive<FormRules<AlterAccountFormData>>({
  password: [
    { 
      min: 1, 
      max: 32, 
      message: '密码长度位于1~32字符之间', 
      trigger: 'blur' 
    },
    { 
      pattern: /^[a-zA-Z0-9_]+$/,  // 只能包含字母、数字、下划线
      message: '密码只能包含字母、数字、下划线', 
      trigger: 'blur' 
    }
  ],
  displayName: [
    { 
      min: 1, 
      max: 32, 
      message: '昵称位于1~32字符之间', 
      trigger: 'blur' 
    }
  ],

})

// 监听初始数据变化
watch(() => props.initialData, (newData) => {
  if (newData) {
    Object.assign(formData, newData)
  }
}, { immediate: true, deep: true })

// 方法
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    // 表单验证
    await formRef.value.validate()
    
    // 准备提交数据（过滤空值）

    const response = await api.post('/user/update', formData)
    if (response.code === 200){
      ElMessage.success("success")
    }else{
      ElMessage.error("fail: "+ response.data)
    }
    // 重置表单
    resetForm()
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
  Object.assign(formData, props.initialData || {})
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