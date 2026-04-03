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

        <el-form-item label="开始时间">
            <el-date-picker
                v-model="filterForm.from"
                type="date"
                placeholder="Start date"
                clearable
            />
        </el-form-item>
        <el-form-item label="结束时间" >
            <el-date-picker
                v-model="filterForm.to"
                type="date"
                placeholder="End date"
                clearable
            />
        </el-form-item>
        <el-form-item label="用户">
          <el-select v-model="filterForm.userAccountName" placeholder="昵称 (账户)" clearable>
            <el-option v-for="account in userAccountInfos"
             :label="`${account.displayName} (${account.userAccountName})`"
             :value="account.userAccountName"/>
          </el-select>
        </el-form-item>
        <el-form-item label="服务器">
          <el-select v-model="filterForm.ip" placeholder="主机 (IP)" clearable>
            <el-option v-for="host in hostinfos"
             :label="`${host.displayName} (${host.ip})`"
             :value="host.ip"/>
          </el-select>
        </el-form-item>
        <el-form-item label="状态">
            <el-radio-group v-model="filterForm.applicationStatus">
                <el-radio value="APPLYING">申请</el-radio>
                <el-radio value="APPROVED">通过</el-radio>
                <el-radio value="REJECTED">拒绝</el-radio>
                <el-radio value="">全部</el-radio>
            </el-radio-group>
        </el-form-item>

    </el-form>

  </div>
</template>

<script lang="ts" setup>
import { ref, reactive, watch, onMounted } from 'vue' 
import { Search } from '@element-plus/icons-vue'
import { api } from '@/service/api'
import type { UserAccount } from '@/types/account'
import type { Host } from '@/types/host'


export interface FilterConditions {
  from?: Date | null
  to?: Date | null
  userAccountName?: string | null
  ip?: string | null
  applicationStatus?: string | null
}

export interface ApplicationFilterProps {
  width?: string | number
}


const emit = defineEmits<{
  'submit': [conditions: FilterConditions]
  'update:modelValue': [value: FilterConditions]
}>()

const props = withDefaults(defineProps<ApplicationFilterProps>(), {
  width: '500px',
})

// 过滤表单数据
const filterForm = reactive<FilterConditions>({
  from: null,
  to: null,
  userAccountName: null,
  ip: null,
  applicationStatus: null,
})

// 处理提交
const handleSubmit = () => {
  const conditions: FilterConditions = {}
  if (filterForm.from) conditions.from = filterForm.from
  if (filterForm.to) conditions.to = filterForm.to
  if (filterForm.userAccountName) conditions.userAccountName = filterForm.userAccountName
  if (filterForm.ip) conditions.ip = filterForm.ip
  if (filterForm.applicationStatus) conditions.applicationStatus = filterForm.applicationStatus
  
  // 触发 submit 事件，父组件接收过滤条件
  emit('submit', conditions)
}

const hostinfos = ref<Host[]>()
const fetchHostinfos = async () => {
    try{
      const response = await api.post("/admin/host/info", {filter: null})
      if (response.code === 200){
        hostinfos.value = response.data
      }
    }catch (error){
      console.log(error)
    }
}

const userAccountInfos = ref<UserAccount[]>()
const fetchUserAccountInfos = async () => {
    try{
        const response = await api.post('/admin/user/info', {name:null, accountName:null, role:null})
        if (response.code === 200){
            userAccountInfos.value = response.data 
        }else{
            console.log(response)
        }
    }catch(error){
        console.log(error)
    }
}

onMounted(()=>{
    fetchUserAccountInfos()
    fetchHostinfos()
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