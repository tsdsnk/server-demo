<template>
  <div class="filter-container">
    <div class="filter-title">
      <el-text tag="b" type="primary">筛选</el-text>
      <el-button 
        type="primary" 
        size="small" 
        :icon="Search" 
        circle 
        style="float: right;" 
        @click="handleSubmit"
      />
    </div>
    
    <el-form :model="filterForm" label-width="auto" style="max-width: 100%;">
      <el-form-item label="昵称">
        <el-input v-model="filterForm.name" size="small" clearable />
      </el-form-item>
      
      <el-form-item label="用户名">
        <el-input v-model="filterForm.accountName" size="small" clearable />
      </el-form-item>
      
      <el-form-item label="权限">
        <el-radio-group v-model="filterForm.role">
          <el-radio-button size="small" value="ADMIN">Admin</el-radio-button>
          <el-radio-button size="small" value="USER">User</el-radio-button>
          <el-radio-button size="small" value="">全部</el-radio-button>
        </el-radio-group>
      </el-form-item>
    </el-form>

  </div>
</template>

<script lang="ts" setup>
import { ref, reactive, watch } from 'vue' 
import { Search } from '@element-plus/icons-vue'

// 定义过滤条件接口
export interface FilterConditions {
  name?: string | null
  accountName?: string | null
  role?: string
}

// 定义 Props 接口
export interface UserAccountFilterProps {
  width?: string | number
  resetFlag?: boolean
}

// 定义 Emits
const emit = defineEmits<{
  // 提交过滤条件
  'submit': [conditions: FilterConditions]
  // 或者使用 v-model 双向绑定过滤条件
  'update:modelValue': [value: FilterConditions]
}>()

const props = withDefaults(defineProps<UserAccountFilterProps>(), {
  width: '500px',
  resetFlag: false
})

// 过滤表单数据
const filterForm = reactive<FilterConditions>({
  name: null,
  accountName: null,
  role: '',
})

// 处理提交
const handleSubmit = () => {
  // 清理空值
  const conditions: FilterConditions = {}
  
  if (filterForm.name) conditions.name = filterForm.name
  if (filterForm.accountName) conditions.accountName = filterForm.accountName
  if (filterForm.role) conditions.role = filterForm.role
  
  // 触发 submit 事件，父组件接收过滤条件
  emit('submit', conditions)
}

// 重置过滤条件
const resetFilter = () => {
  filterForm.name = null
  filterForm.accountName = null
  filterForm.role = ''
  
  // 重置后也触发事件
  const conditions: FilterConditions = {}
  emit('submit', conditions)
  emit('update:modelValue', conditions)
}


watch(()=> props.resetFlag, (newValue)=>{
  if(newValue){
    resetFilter()
  }
})

</script>

<style scoped>
.filter-container {
  /* padding: 16px; */
  /* border: 1px solid #e4e7ed; */
  /* border-radius: 4px; */
  margin-bottom: 16px;
}

.filter-title {
  margin-bottom: 16px;
}
</style>