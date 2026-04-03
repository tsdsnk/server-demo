<template>
    <el-row>
    <el-col :span="18">
      <el-row v-for="(hostInfo, index) in hostinfos"><HostInAdminView 
        :id="`host-${index}`"
        :host="hostInfo"
        style="width: 100%;"
        class="host-card"
        >
        <template #header-right>
            <el-button-group :direction="'horizontal'">
                <el-button size="small" :icon="Stopwatch" @click="onQueryStatus(hostInfo)" />
                <el-button size="small" :icon="Edit" @click="onEdit(hostInfo)" />
                <el-button size="small" :icon="DeleteFilled" @click="onDelete(hostInfo)" />
            </el-button-group>
            
        </template>
      </HostInAdminView></el-row>
    </el-col>
    <el-col :span="5">
      <el-affix :offset="100" class="menu" style="max-width: 300px;"><el-card>
        <el-anchor>
            <template v-for="(hostinfo, index) in hostinfos">
            <el-anchor-link
            :title="`${hostinfo.displayName} (${hostinfo.ip})`"
            :href="`#host-${index}`"
            class="menu-item"/>
            </template>
        </el-anchor>
        <el-divider />
        <el-button style="width: 100%;" text type='primary' class="new-host" @click="addHostDialogVisible=true">新增</el-button>
    </el-card></el-affix>
    </el-col> 
  </el-row>
  <AdminHostStatus v-model="statusDialogVisible" :ip="statusQueryIp" />
  <AddHostForm v-model="addHostDialogVisible" width="800px" @submit-success="fetchHostinfos"/>
  <EditHostForm v-model="editHostDialogVisible" :ip="editIp" width="800px" @submit-success="fetchHostinfos"/>
</template>

<script lang="ts" setup>
import type { Host } from '@/types/host'
import HostInAdminView from '@/components/host/HostInAdminViewComponent.vue'
import AddHostForm from '@/components/forms/AddHostForm.vue'
import EditHostForm from '@/components/forms/EditHostForm.vue'
import { ref, onMounted } from 'vue' 
import { api } from '@/service/api'
import { Stopwatch, DeleteFilled, Edit } from '@element-plus/icons-vue'

const hostinfos = ref<Host[]>()

const fetchHostinfos = async () => {
    try{
      const response = await api.post("/admin/host/info", {filter: null})
      if (response.code === 200){
        hostinfos.value = response.data
        // console.log(hostinfos.value)
      }
    }catch (error){
      console.log(error)
    }
}

onMounted(() => {
  fetchHostinfos()
})


import AdminHostStatus  from '@/components/host/AdminHostStatusComponent.vue'
const statusDialogVisible = ref(false)
const statusQueryIp = ref<string>()
const onQueryStatus = async (host: Host) => {
    statusQueryIp.value = host.ip
    statusDialogVisible.value = true
}


const addHostDialogVisible = ref(false)
const editHostDialogVisible = ref(false)
const editIp = ref<string>('')
const onEdit = async (hostinfo: Host) => {
    editIp.value = hostinfo.ip
    editHostDialogVisible.value = true
}

import { ElMessage, ElMessageBox } from 'element-plus'
const onDelete = async(hostinfo:Host) => {
  ElMessageBox.confirm(
    `确认删除服务器 ${hostinfo.displayName} (${hostinfo.ip})， 这会导致与之关联的申请均被删除（但不会更改服务器的账户状态）？`,
    'Warning',
    {
      confirmButtonText: 'OK',
      cancelButtonText: 'Cancel',
      type: 'warning',
    }
  ).then(async ()=>{
    try{
        const response = await api.post('/admin/host/delete', `ip=${hostinfo.ip}`)
        if (response.code === 200){
            ElMessage.success("Delete success")
            fetchHostinfos()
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
  
  .host-card {
    margin-top: 20px;
  }
  
  .menu {
    margin-left: 16px;
  }
  
  .menu-item{
    margin-left: 10px;
    margin-bottom: -10px;
  }
.new-host{
    margin-top: -20px;
  }
</style>