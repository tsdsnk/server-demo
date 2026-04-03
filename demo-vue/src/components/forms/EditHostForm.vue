<template>
  <el-dialog
    v-model="dialogVisible"
    title="编辑服务器"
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
        <el-col :span="11">
            <el-form-item label="IP" prop="ip">
                <el-input v-model="formData.ip" disabled />
            </el-form-item>
        </el-col>
        <el-col :span="11">
            <el-form-item label="名称" prop="displayName">
                <el-input v-model="formData.displayName" />
            </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="11">
            <el-form-item label="GPU型号" prop="gpuType">
                <el-input v-model="formData.gpuType" placeholder="eg: Nvidia 5090"/>
            </el-form-item>
        </el-col>
        <el-col :span="11">
            <el-form-item label="驱动版本" prop="cudaVersion">
                <el-input v-model="formData.cudaVersion" placeholder="Nvidia驱动版本号"/>
            </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="11">
            <el-form-item label="GPU数目" prop="gpuNumber">
                <el-input-number
                    v-model="formData.gpuNumber"
                    :min="1"
                    controls-position="right"/>
            </el-form-item>
        </el-col>
        <el-col :span="11">
            <el-form-item label="显存大小" prop="gpuMemory">
                <el-input-number
                    v-model="formData.gpuMemory"
                    :min="1"
                    controls-position="right">
                    <template #suffix> GB </template>
                </el-input-number>
            </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="11">
            <el-form-item label="磁盘" prop="diskMemory">
                <el-input-number
                    v-model="formData.diskMemory"
                    :min="1"
                    controls-position="right">
                    <template #suffix> GB </template>
                </el-input-number>
            </el-form-item>
        </el-col>
        <el-col :span="11">
            <el-form-item label="管理员端口" prop="adminHostAccountPort">
                <el-input-number
                    v-model="formData.adminHostAccountPort"
                    :min="1" :max="65535"
                    controls-position="right"/>
            </el-form-item>
        </el-col>
      </el-row>
      <el-row :gutter="20">
        <el-col :span="11">
            <el-form-item label="管理员账户名" prop="adminHostAccountName">
                <el-input v-model="formData.adminHostAccountName" />
            </el-form-item>
        </el-col>
        <el-col :span="11">
            <el-form-item label="管理员密码" prop="adminHostPassword">
                <el-input v-model="formData.adminHostPassword" show-password />
            </el-form-item>
        </el-col>
      </el-row>
      <el-row>
        <el-form-item label="详情" prop="description">
            <el-input
                v-model="formData.description"
                maxlength="512"
                style="width: 600px"
                show-word-limit
                type="textarea"
            />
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
import type { HostRequest } from '@/types/hostRequest'

export interface HostRequestForm {
  // 对话框相关
  modelValue: boolean
  ip: string
  width?: string | number
}

const props = withDefaults(defineProps<HostRequestForm>(), {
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

watch(() => props.ip, (newData) => {
    if(newData){
        formData.ip = newData
    }
})

const formRef = ref<FormInstance>()
const initialData = {
    ip: "",
    displayName: "",
    diskMemory: null,
    gpuType: "",
    gpuMemory: null,
    gpuNumber: 1,
    cudaVersion: "",
    description: null,
    adminHostAccountPort: 22,
    adminHostAccountName: '',
    adminHostPassword: ''
}
const formData = reactive<HostRequest>(initialData)

// 表单验证规则
const rules = reactive<FormRules<HostRequest>>({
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
   displayName: [
    { 
      required: true, 
      message: '显示名称不能为空', 
      trigger: 'blur' 
    },
    { 
      min: 1, 
      max: 32, 
      message: '显示名称长度为1-32个字符', 
      trigger: 'blur' 
    }
  ],
  diskMemory: [
    { 
      required: true, 
      message: '磁盘大小不能为空', 
      trigger: 'blur' 
    },
    { 
      type: 'number',
      min: 1,
      message: '磁盘大小必须大于0',
      trigger: 'blur'
    }
  ],
  gpuType: [
    { 
      required: true, 
      message: 'GPU型号不能为空', 
      trigger: 'blur' 
    },
    { 
      min: 1, 
      max: 64, 
      message: 'GPU型号长度为1-64个字符', 
      trigger: 'blur' 
    }
  ],
  gpuMemory: [
    { 
      required: true, 
      message: '显存不能为空', 
      trigger: 'blur' 
    },
    { 
      type: 'number',
      min: 0,
      message: '显存不能小于0',
      trigger: 'blur'
    }
  ],
  gpuNumber: [
    { 
      required: true, 
      message: 'GPU数量不能为空', 
      trigger: 'blur' 
    },
    { 
      type: 'number',
      min: 1,
      message: 'GPU数量必须大于0',
      trigger: 'blur'
    }
  ],
  cudaVersion: [
    { 
      required: true, 
      message: 'Nvidia驱动版本不能为空', 
      trigger: 'blur' 
    },
    { 
      min: 1, 
      max: 16, 
      message: 'Nvidia驱动版本长度为1-16个字符', 
      trigger: 'blur' 
    }
  ],
  adminHostAccountPort: [
    { 
      required: true, 
      message: '管理员账户端口不能为空', 
      trigger: 'blur' 
    },
    { 
      type: 'number',
      min: 0,
      max: 65535,
      message: '端口范围必须在0-65535之间',
      trigger: 'blur'
    }
  ],
  adminHostAccountName: [
    { 
      required: true, 
      message: '管理员账户名不能为空', 
      trigger: 'blur' 
    },
    { 
      min: 1, 
      max: 32, 
      message: '管理员账户名长度为1-32个字符', 
      trigger: 'blur' 
    },
    { 
      pattern: /^[a-zA-Z0-9_]+$/,
      message: '管理员账户名只能包含字母、数字、下划线', 
      trigger: 'blur' 
    }
  ],
  adminHostPassword: [
    { 
      required: true, 
      message: '管理员账户密码不能为空', 
      trigger: 'blur' 
    },
    { 
      min: 1, 
      max: 32, 
      message: '管理员账户密码长度为1-32个字符', 
      trigger: 'blur' 
    },
    { 
      pattern: /^[a-zA-Z0-9_]+$/,
      message: '管理员账户密码只能包含字母、数字、下划线', 
      trigger: 'blur' 
    }
  ],
  description: [
    { 
      max: 512, 
      message: '描述信息最多512个字符', 
      trigger: 'blur' 
    }
  ]
})



// 方法
const handleSubmit = async () => {
  if (!formRef.value) return
  
  try {
    // 表单验证
    await formRef.value.validate()
    const response = await api.post('/admin/host/update', formData)
    console.log(response)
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