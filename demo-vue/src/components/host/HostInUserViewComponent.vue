<template>
    <el-card shadow="always" >
        <template #header>
            <div class="card-header">
                <el-text tag="b" type="primary" size="large" >{{ host.displayName }}</el-text>
                
                <slot name="header-right"></slot>
            </div>
        </template>
        <div class="host-info">
            <el-row class="host-row">
                <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">IP</el-text>
                    <el-text style="width: 160px;">{{ host.ip }}</el-text>
                </el-space>
                <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">使用人数</el-text>
                    <el-text style="width: 160px;">{{ host.numberOfUser || 0 }}</el-text>
                </el-space>
                <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">磁盘大小</el-text>
                    <el-text style="width: 160px;"> {{ hostStatus.totalDiskSize !== '?' ? hostStatus.totalDiskSize : host.diskMemory + 'G' }} </el-text>
                </el-space>
                <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">已用磁盘</el-text>
                    <el-text style="width: 160px;">{{ hostStatus.usedDiskSize }} {{  status }}</el-text>
                </el-space>
            </el-row>
            <el-row class="host-row">
                <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">驱动</el-text>
                    <el-text style="width: 160px;">{{ host.cudaVersion }}</el-text>
                 </el-space>
                <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">GPU型号</el-text>
                    <el-text style="width: 160px;">{{ host.gpuType }}</el-text>
                </el-space>
                <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">GPU数目</el-text>
                    <el-text style="width: 160px;">{{ host.gpuNumber }}</el-text>
                 </el-space>
                 <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">显存大小</el-text>
                    <div style="width: 160px;"><el-space :size="20">
                        <el-text>{{ host.gpuMemory }} G</el-text>
                        
                        <el-popover placement="right" :width="520" trigger="click">
                            <template #reference>
                                <el-icon><Expand /></el-icon>
                            </template>
                            
                            <el-table v-loading="loading" :data="hostStatus.gpuStatuses" stripe style="width: 100%">
                                <!-- <el-table-column type="index" label="GPU" :index="indexMethod" /> -->
                                <el-table-column prop="gpuName" label="GPU" width="180" />
                                <el-table-column label="显存" width="180" >
                                    <template #default="scope">
                                        <el-text> {{ scope.row.gpuMemoryUsage }} / {{ scope.row.gpuMemoryTotal }} </el-text>
                                    </template>
                                </el-table-column>
                                <el-table-column prop="gpuPowerDraw" label="功率" width="180" />
                            </el-table>
                        </el-popover>
                    </el-space></div>
                 </el-space>
                 
            </el-row>
            <el-row class="host-row">
                <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">状态</el-text>
                    <el-text style="width: 160px;"
                        :type="host.status === 'APPROVED' ? 'success' : host.status === 'REJECTED' ? 'danger' : host.status === 'APPLYING' ? 'warning' : 'info'"
                        >
                        {{ host.status === "APPROVED" ? "通过" : host.status === "REJECTED" ? "拒绝" : host.status === 'APPLYING' ? "申请中": "未申请" }}
                    </el-text>
                 </el-space>
                 <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">申请账号</el-text>
                    <el-text style="width: 160px;">{{ host.hostAccountName || '-' }}</el-text>
                 </el-space>
                 <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">申请密码</el-text>
                    <el-text style="width: 160px;">{{ host.hostPassword || '-' }}</el-text>
                 </el-space>
            </el-row>
            <el-row class="host-row">
                 <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">端口</el-text>
                    <el-space :size="10"><el-tag v-for="port in host.ports" type="info">{{ port.outPort || '?'}} -> {{ port.inPort }}</el-tag></el-space>
                 </el-space>
            </el-row>  
            <el-row class="host-row">
                 <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">详情</el-text>
                    <el-text truncated> {{ host.description || '无' }} </el-text>
                 </el-space>
            </el-row>
        </div>
        
        
    
        
    
    </el-card>
</template>

<script setup lang="ts">
    import type { HostUserView } from '@/types/hostUserView'
    import type { HostStatusInUserView } from '@/types/host'
    import { defineProps } from 'vue'
    import type { PropType } from 'vue'
    import { api } from '@/service/api'
    import { ref, onMounted } from 'vue' 
    import { Expand } from '@element-plus/icons-vue'

    const props = defineProps({
        host: Object as PropType<HostUserView>
    })

    const status = ref<string>('(Loading)')
    const loading = ref(false)
    const hostStatus = ref<HostStatusInUserView>({
        totalDiskSize: "?",
        usedDiskSize: "?",
        gpuStatuses: [],
    })

    const fetchHostStatus = async ()=> {
        try{
            status.value = '(Loading)'
            loading.value = true
            const response = await api.get("/user/host-status", {params: {ip: props.host.ip}, timeout: 100000,})
            if (response.code === 200){
                status.value = ''
                loading.value = false
                // console.log(response)
                hostStatus.value = response.data
            }else{
                console.log("Fail to quest host status of " + props.host.ip + "\n" + response)
                status.value = '(Fail)'
                loading.value = false
            }
        }catch{
            console.log("Fail to quest host status of " + props.host.ip)
            status.value = '(Fail)'
            loading.value = false
        }
    }
    onMounted(() => {
        fetchHostStatus()
    })



</script>

<style>
.card-header {
    display: flex;
    justify-content: space-between; /* 关键：左右分散对齐 */
    align-items: center;
    width: 100%;
}
.host-row {
    margin-top: 10px;
  }
</style>