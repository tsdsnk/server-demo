<template>
    <el-row>
        <el-col :span="18">
            <el-card class="application-card" shadow="always">
                 <el-table :data="allApplications" style="width: 100%;">
                    <el-table-column label="最近更新" sortable  width="120">
                        <template #default="scope">
                            <el-tooltip :content="timeOnly(scope.row.lastUpdate)" translate="slide-fade">
                                {{ dateOnly(scope.row.lastUpdate) }}
                            </el-tooltip>
                        </template>

                    </el-table-column>
                    <el-table-column prop="userAccountName" label="用户" width="120" />
                    <el-table-column prop="ip" label="IP"  width="150" />
                    <el-table-column label="状态"  width="80"
                    :filters="[
                        {text: '申请', value:'APPLYING'},
                        {text: '通过', value:'APPROVED'},
                        {text: '拒绝', value:'REJECTED'}
                    ]"
                    :filter-method="(value:string, row:ApplicationInAdminView) => {return row.applicationStatus === value}"
                    filter-placement="bottom-end">
                        <template #default="scope">
                            <el-text style="width: 160px;"
                            :type="scope.row.applicationStatus === 'APPROVED' ? 'success' : scope.row.applicationStatus === 'REJECTED' ? 'danger' : 'warning' "
                            >
                            {{ scope.row.applicationStatus === "APPROVED" ? "通过" : scope.row.applicationStatus === "REJECTED" ? "拒绝" : "申请" }}
                            </el-text>
                        </template>
                    </el-table-column>
                    <el-table-column prop="hostAccountName" label="服务器账户"  width="150" />
                    <el-table-column prop="hostPassword" label="服务器密码"  width="150"/>
                    <el-table-column label="端口号"  width="3000">
                        <template #default="scope">
                            <el-space :size="10">
                                <el-tag v-for="port in scope.row.ports" type="info">{{ port.outPort || '?'}} -> {{ port.inPort }}</el-tag>
                            </el-space>
                        </template>
                    </el-table-column>
                    <el-table-column fixed="right" label="操作" width="120">
                        <template #default="scope">
                            <div v-if="scope.row.applicationStatus === 'APPLYING'">
                                <el-button link type="primary" @click="approve(scope.row)">通过</el-button>
                                <el-button link type="primary" @click="reject(scope.row)">拒绝</el-button>
                            </div>
                            <!-- <div v-else>
                                <el-button link type="primary"  @click="revoke(scope.row)">删除</el-button>
                            </div> -->
                        </template>
                    </el-table-column>

                </el-table>
            </el-card>
        </el-col>
        <el-col :span="5">
            <el-affix :offset="100" class="menu" style="max-width: 300px;"><el-card>

                <ApplicationFilterForm @submit="fetchApplication" />
                <!-- <el-button style="width: 100%;" text type='primary' class="new-host" @click="addHostDialogVisible=true">添加</el-button> -->
            </el-card></el-affix>

        </el-col>
    </el-row>
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue' 
import { api } from '@/service/api'

import { ApplicationInAdminView } from '@/types/application'
import { type TableColumnCtx } from 'element-plus'
import ApplicationFilterForm from '@/components/forms/ApplicationFilterForm.vue'


const dateOnly = (dateStr: string) => 
    new Date(dateStr).toLocaleString('zh-CN', {
        year: 'numeric',
        month: '2-digit',
        day: '2-digit'
    }).replace(/\//g, '-')

const timeOnly = (dateStr: string) =>
    new Date(dateStr).toLocaleString('zh-CN', {
        hour: '2-digit',
        minute: '2-digit',
        second: '2-digit',
        hour12: false
    })

const allApplications = ref<ApplicationInAdminView[]>()
var lastConditions = null
const fetchApplication = async (conditions) =>{
    lastConditions = conditions
    try{
        const filterForm = {from: null, to: null, userAccountName: null, ip: null, port: null, status: null}
        if(conditions){
            if(conditions.from) filterForm.from = conditions.from
            if(conditions.to) filterForm.to = conditions.to
            if(conditions.userAccountName) filterForm.userAccountName = conditions.userAccountName
            if(conditions.ip) filterForm.ip = conditions.ip
            if(conditions.applicationStatus) filterForm.status = conditions.applicationStatus
        }
        // console.log(filterForm)
        const response = await api.post('/admin/application/info', filterForm)
        if (response.code === 200){
            // console.log(response.data)
            allApplications.value = response.data 
        }else{
            console.log(response)
        }
    }catch(error){
        console.log(error)
    }
}
onMounted(()=>{
    fetchApplication(null)
})



import { ElMessage, ElMessageBox } from 'element-plus'
const approve = async(row: ApplicationInAdminView) => {
    
    try{
        const response = await api.post(`/admin/application/approve?accountName=${row.userAccountName}&ip=${row.ip}`)
        if(response.code === 200){
            ElMessage.success(`Approve user[${row.userAccountName}] on ${row.ip}: Success`)
        }else{
            ElMessage.error(`Approve user[${row.userAccountName}] on ${row.ip}: Fail: ${response.data}`)
        }
    }catch (error){
        ElMessage.error(`Approve user[${row.userAccountName}] on ${row.ip}: Fail`)
    }
    fetchApplication(lastConditions)
}
const reject = async(row: ApplicationInAdminView) => {
    try{
        const response = await api.post(`/admin/application/reject?accountName=${row.userAccountName}&ip=${row.ip}`)
        if(response.code === 200){
            ElMessage.success(`Rejcet user[${row.userAccountName}] on ${row.ip}: Success`)
        }else{
            ElMessage.error(`Reject user[${row.userAccountName}] on ${row.ip}: Fail: ${response.data}`)
        }
    }catch (error){
        ElMessage.error(`Reject user[${row.userAccountName}] on ${row.ip}: Fail`)
    }
    fetchApplication(lastConditions)
}


</script>


<style>
  
.application-card {
    margin-top: 20px;
  }
  
.menu {
    margin-left: 16px;
  }
</style>