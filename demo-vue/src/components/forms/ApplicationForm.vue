<template>
  <el-dialog
    v-model="dialogVisible"
    title="服务器申请"
    :width="width"
  >
    <el-form 
      :model="formData" 
      :rules="rules" 
      ref="formRef" 
      label-width="auto"
      label-position="right"
    >
      <el-form-item label="IP" prop="ip">
        <el-input 
          v-model="formData.ip" 
          disabled="true"
        />
      </el-form-item>
      <el-form-item label="账户名" prop="hostAccountName">
        <el-input 
          v-model="formData.hostAccountName" 
          placeholder="1~32位账户名，仅包含数字、字母、下划线" 
          clearable
        />
      </el-form-item>
      <el-form-item label="密码" prop="hostPassword">
        <el-input 
          v-model="formData.hostPassword" 
          type="password" 
          show-password
          placeholder="1~32位密码，仅包含数字、字母、下划线" 
          clearable
        />
      </el-form-item>
      <el-form-item label="端口" prop="portsInDocker">
        <el-input-tag v-model="formData.portsInDocker" clearable placeholder="Docker内的端口号（外部端口号自动分配）"/>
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
import type { Application } from '@/types/application'
import type { PropType } from 'vue'

export interface ApplicationForm {
  // 对话框相关
  modelValue: boolean
  width?: string | number
  initialData: Application
}

const props = withDefaults(defineProps<ApplicationForm>(), {
  width: '500px',                  // 字符串默认值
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
const formData = reactive<Application>(props.initialData)

// 表单验证规则
const rules = reactive<FormRules<Application>>({
    ip: [
    { 
      required: true, 
      message: 'IP地址不能为空', 
      trigger: 'blur' 
    },
    { 
      pattern: /^(?:(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)\.){3}(?:25[0-5]|2[0-4][0-9]|[01]?[0-9][0-9]?)$|^(?:(?:(?:[0-9A-Fa-f]{1,4}:){7}[0-9A-Fa-f]{1,4})|(?:(?:[0-9A-Fa-f]{1,4}:){1,7}:)|(?:(?:[0-9A-Fa-f]{1,4}:){1,6}:[0-9A-Fa-f]{1,4})|(?:(?:[0-9A-Fa-f]{1,4}:){1,5}(?::[0-9A-Fa-f]{1,4}){1,2})|(?:(?:[0-9A-Fa-f]{1,4}:){1,4}(?::[0-9A-Fa-f]{1,4}){1,3})|(?:(?:[0-9A-Fa-f]{1,4}:){1,3}(?::[0-9A-Fa-f]{1,4}){1,4})|(?:(?:[0-9A-Fa-f]{1,4}:){1,2}(?::[0-9A-Fa-f]{1,4}){1,5})|(?:[0-9A-Fa-f]{1,4}:(?::[0-9A-Fa-f]{1,4}){1,6})|(?::(?::[0-9A-Fa-f]{1,4}){1,7}|:))$/,
      message: 'IP地址格式错误', 
      trigger: 'blur' 
    }
  ],
  hostAccountName: [
     { 
      required: true, 
      message: '账户名不能为空', 
      trigger: 'blur' 
    },
    { 
      min: 1, 
      max: 32, 
      message: '账户名长度位于1~32字符之间', 
      trigger: 'blur' 
    },
    { 
      pattern: /^[a-zA-Z0-9_]+$/,  // 只能包含字母、数字、下划线
      message: '账户名只能包含字母、数字、下划线', 
      trigger: 'blur' 
    }
  ],
  hostPassword: [
    { 
      required: true, 
      message: '密码不能为空', 
      trigger: 'blur' 
    },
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
  portsInDocker: [
    {
      validator: (rule: any, value: number[], callback: Function) => {
        // 验证数组长度
        if (value && value.length > 32) {
          callback(new Error('最多申请32个端口'))
          return
        }
        
        if (!value){
          callback(new Error('端口必须包含22'))
          return
        }

        // 验证每个端口号
        if (value && Array.isArray(value)) {
          var hasSSHPort = false  
          const seenPorts = new Set()
          for (let i = 0; i < value.length; i++) {
            const port = value[i]
            if (port === null || port === undefined) {
              callback(new Error(`端口不能为空`))
              return
            }
            const portNum = Number(port)
            if (isNaN(portNum)) {
              callback(new Error(`端口 "${port}" 不是有效的数字`))
              return
            }
            if (portNum < 1 || portNum > 65535) {
              callback(new Error(`端口必须在1-65535之间`))
              return
            }
            if (seenPorts.has(portNum)) {
            callback(new Error(`端口 ${portNum} 重复`))
            return
          }
          seenPorts.add(portNum)
            if (portNum === 22){
                hasSSHPort = true
            }
          }
          if (!hasSSHPort){
            callback(new Error('端口必须包含22'))
            return
          }
        }
        
        callback()
      },
      trigger: 'blur'
    }
  ]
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

    const response = await api.post('/user/apply', formData)
    if (response.code === 200){
      if (response.data === 'success'){
        ElMessage.success("分配成功")
      }else if(response.data.startsWith("Unprocessable:")){
        ElMessage.warning({message:"申请已经提交，但无法自动分配账户，请等待管理员批准：" + response.data
        , duration:8000})
      }else{
        ElMessage.error(response.data)
      }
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