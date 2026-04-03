<template>
    <el-row>
        <el-col :span="18">
            <el-card class="account-card" shadow="always">
                <el-table :data="userAccountInfos" style="width: 100%;">
                    <el-table-column fixed prop="displayName" label="昵称"></el-table-column>
                    <el-table-column prop="userAccountName" label="用户名"></el-table-column>
                    <el-table-column label="权限"
                    :filters="[
                        {text: 'Admin', value:'ADMIN'},
                        {text: 'User', value:'USER'}
                    ]"
                    :filter-method="(value:string, row:UserAccount) => {return row.role === value}"
                    filter-placement="bottom-end">
                        <template #default="scope">
                            <el-tag style="width: 50px;"
                                :type="scope.row.role === 'ADMIN' ? 'warning' : 'primary'">
                                {{ scope.row.role === 'ADMIN' ? 'Admin' : 'User' }}
                            </el-tag>
                        </template>
                    </el-table-column>
                    <el-table-column fixed="right" label="操作" min-width="60">
                        <template #default="scope">
                            <el-button link type="primary" size="small" :icon="EditPen" @click="onEdit(scope.row)">编辑</el-button>
                            <el-button link type="primary" size="small" :icon="Delete" @click="onDelete(scope.row)">删除</el-button>
                        </template>
                    </el-table-column>

                </el-table>
            </el-card>
        </el-col>
        <el-col :span="5">
            <el-affix :offset="100" class="menu" style="max-width: 300px;"><el-card>
                 <UserAccountFilter @submit="fetchUserAccountInfos" />
                <el-divider />
                <el-button style="width: 100%;" text type='primary' class="new-user" @click="addFormVisible=true">新增</el-button>
                <!-- <el-button style="width: 100%;" text type='primary' class="new-host" @click="addHostDialogVisible=true">添加</el-button> -->
            </el-card></el-affix>

        </el-col>
    </el-row>
    <AddUserAccountForm v-model="addFormVisible" @submit-success="fetchUserAccountInfos(last_conditions)" />
    <EditUserAccountForm v-model="editFormVisible" :oriInfo="editAccountInfo" @submit-success="fetchUserAccountInfos(last_conditions)" />
</template>

<script lang="ts" setup>
import { ref, onMounted } from 'vue' 
import { api } from '@/service/api'
import type { UserAccount } from '@/types/account'
import UserAccountFilter from '@/components/forms/UserAccountFilterForm.vue'
import AddUserAccountForm from '@/components/forms/AddUserAccountForm.vue'
import EditUserAccountForm from '@/components/forms/EditUserAccountForm.vue'

import { EditPen, Delete } from '@element-plus/icons-vue'

const userAccountInfos = ref<UserAccount[]>()
const addFormVisible = ref(false)
var last_conditions = null


const fetchUserAccountInfos = async (conditions) => {
    last_conditions = conditions
    try{
        const filterForm = {name:null, accountName:null, role:null}
        if (conditions?.name) filterForm.name = conditions.name
        if (conditions?.accountName) filterForm.accountName = conditions.accountName
        if (conditions?.role) filterForm.role = conditions.role

        const response = await api.post('/admin/user/info', filterForm)
        if (response.code === 200){
            // console.log(response.data)
            userAccountInfos.value = response.data 
        }else{
            console.log(response)
        }
    }catch(error){
        console.log(error)
    }
}

onMounted(()=>{
    fetchUserAccountInfos(last_conditions)
})





const editFormVisible = ref(false)
const editAccountInfo = ref<UserAccount>()

const onEdit = (userAccount) => {
    editFormVisible.value = true
    editAccountInfo.value = {...userAccount, userPassword: ''}
}

import { ElMessage, ElMessageBox } from 'element-plus'
const onDelete = async (userAccount) => {
    ElMessageBox.confirm(
    `账户 ${userAccount.userAccountName}: ${userAccount.displayName} 将被删除，是否继续？`,
    'Warning',
    {
      confirmButtonText: '继续',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async () =>{
    try{
    const response = await api.post(`/admin/user/delete?userAccountName=${userAccount.userAccountName}`)
    if (response.code === 200){
        ElMessage.success("Success")
        fetchUserAccountInfos(null)
      }
      else{
        ElMessage.error("Fail: " + response.data)
      }
    }catch (error){
      ElMessage.error("Fail: " + error)
    }
  })
    .catch(()=>{ElMessage({
        type: 'info',
        message: 'Delete canceled',
      })})
  
  
}

</script>


<style>
  
.account-card {
    margin-top: 20px;
  }
  
.menu {
    margin-left: 16px;
  }

.new-user{
    margin-top: -20px;
  }
</style>