<template>
    <el-dialog v-model="dialogVisible" :title="title" :width="width">
        <el-text class="sub-title" type="primary" size="large" tag="b">GPU</el-text>
        <div class="sub-items">
            <el-collapse v-model="activeNames">
                <el-collapse-item v-if="hostStatus" v-for="gpu in hostStatus.gpuStatuses">
                    <template #title>
                        <div class="gpu-title-container">
                            <span class="gpu-name">{{ gpu.index }} - {{ gpu.name }}</span>
                            <span class="gpu-memory">显存: {{ gpu.memoryUsed }} / {{ gpu.memoryTotal }}</span>
                            <span class="gpu-power">计算单元: {{ gpu.utilizationGPU }} ({{ gpu.powerDraw }} / {{ gpu.powerMaxLimit }})</span>
                        </div>
                    </template>
                    <div class="gpu-status-content">
                        <el-table :data="gpu.processes" stripe >
                            <el-table-column prop="pid" label="Pid" fixed width="150"/>
                            <el-table-column prop="user" label="服务器账户" fixed width="150" />
                            <el-table-column prop="time" label="运行时间" width="150"  />
                            <el-table-column prop="cpu" label="CPU (%)" width="150"  />
                            <el-table-column prop="memory" label="内存 (%)" width="150"  />
                            <el-table-column prop="gpuMemory" label="显存" width="150"  />
                            <el-table-column prop="command" label="命令" width="3000"  />
                            
                        </el-table>
                    </div>
                </el-collapse-item>
            </el-collapse>
        </div>
        <el-text class="sub-title" type="primary" size="large" tag="b">CPU进程 (Top-20)</el-text>
        <div class="sub-items">
            <el-table v-if="hostStatus" :data="hostStatus.cpuProcessStatuses" height="200">
                <el-table-column prop="pid" label="Pid" fixed width="150" />
                <el-table-column prop="user" label="服务器账户" fixed width="150" />
                <el-table-column prop="cpu" label="CPU (%)" width="150" />
                <el-table-column prop="memory" label="内存 (%)" width="150" />
                <el-table-column prop="status" label="状态" width="150" />
                <el-table-column prop="command" label="命令" width="3000" />
            </el-table>
        </div>
        <el-text class="sub-title" type="primary" size="large" tag="b">内存进程 (Top-20)</el-text>
        <div class="sub-items">
            <el-table v-if="hostStatus" :data="hostStatus.memoryProcessStatuses" height="200">
                <el-table-column prop="pid" label="Pid" fixed width="150" />
                <el-table-column prop="user" label="服务器账户" fixed width="150" />
                <el-table-column prop="cpu" label="CPU (%)" width="150" />
                <el-table-column prop="memory" label="内存 (%)" width="150" />
                <el-table-column prop="status" label="状态" width="150" />
                <el-table-column prop="command" label="命令" width="3000" />
            </el-table>
        </div>
        <el-text class="sub-title" type="primary" size="large" tag="b">内存</el-text>
        <div v-if="hostStatus" class="sub-items">
            <el-row  class="memory-status-row">
                <el-space :size="25">
                    <el-text tag="b" style="width: 80px;" align="right">总内存</el-text>
                    <el-text style="width: 160px;">{{ hostStatus.memoryStatus.memTotal }}</el-text>
                </el-space>
                <el-space :size="25">
                    <el-text tag="b" style="width: 80px;" align="right">空闲内存</el-text>
                    <el-text style="width: 160px;">{{ hostStatus.memoryStatus.memFree }}</el-text>
                </el-space>
                <el-space :size="25">
                    <el-text tag="b" style="width: 80px;" align="right">可用内存</el-text>
                    <el-text style="width: 160px;">{{ hostStatus.memoryStatus.memAvailable }}</el-text>
                </el-space>
            </el-row>
            <el-row class="memory-status-row">
                <el-space :size="25">
                    <el-text tag="b" style="width: 80px;" align="right">总Swap</el-text>
                    <el-text style="width: 160px;">{{ hostStatus.memoryStatus.swapTotal }}</el-text>
                </el-space>
                <el-space :size="25">
                    <el-text tag="b" style="width: 80px;" align="right">空闲Swap</el-text>
                    <el-text style="width: 160px;">{{ hostStatus.memoryStatus.swapFree }}</el-text>
                </el-space>
            </el-row>
        </div>

        <el-text class="sub-title" type="primary" size="large" tag="b">磁盘</el-text>
        <div v-if="hostStatus" class="sub-items">
            <el-row  class="disk-status-row">
                <el-space :size="25">
                    <el-text tag="b" style="width: 80px;" align="right">总计</el-text>
                    <el-text style="width: 160px;">{{ hostStatus.diskStatus.total }}</el-text>
                </el-space>
                <el-space :size="25">
                    <el-text tag="b" style="width: 80px;" align="right">已用</el-text>
                    <el-text style="width: 160px;">{{ hostStatus.diskStatus.used }}</el-text>
                </el-space>
                <el-space :size="25">
                    <el-text tag="b" style="width: 80px;" align="right">空闲</el-text>
                    <el-text style="width: 160px;">{{ hostStatus.diskStatus.available }}</el-text>
                </el-space>
            </el-row>
        </div>
    <template #footer>
      <el-button @click="dialogVisible=false">关闭</el-button>
      <el-button 
        type="primary" 
        @click="fetchHostStatus"
        :disabled="loading"
      >
       刷新 
      </el-button>
    </template>
    </el-dialog>

</template>

<script lang="ts" setup>
import type { HostStatusInAdminView } from '@/types/host'
import { ref, reactive, computed, watch } from 'vue'
import { api } from '@/service/api'

const loading = ref(false)

export interface HostSatusForm {
    modelValue: boolean
    width?: string | number
    ip?: string
}

const props = withDefaults(defineProps<HostSatusForm>(), {
    width: '95%'
})

const emit = defineEmits<{
    'update:modelValue': [value: boolean]
}>()

const dialogVisible = computed({
  get: () => props.modelValue,
  set: (value) => emit('update:modelValue', value)
})


const hostStatus = ref<HostStatusInAdminView>()
const status = ref<string>('(Loading)')
const title = computed(() => {
    return `${props.ip} ${status.value}`
})


const fetchHostStatus = async () => {
    try{
        status.value = '(Loading)'
        loading.value = true
        const curIp = props.ip
        const response = await api.post('/admin/host/status', `ip=${props.ip}`, { timeout: 1000000, })
        // console.log(response)
        if (props.ip !== curIp){
            return
        }
        if (response.code === 200){
            status.value = ''
            loading.value = false
            hostStatus.value = response.data
        }else{
            console.log("Fail to quest host status of " + props.ip + "\n" + response.data)
            status.value = '(Fail)'
            loading.value = false
        }
    }catch(error){
            console.log("Fail to quest host status of " + props.ip + "\n" + error)
            status.value = '(Fail)'
            loading.value = false
    }
}

watch(() => props.ip, (newData) => {
  if (newData) {
    hostStatus.value = null
    fetchHostStatus()
  }
}, { immediate: true, deep: true })



const activeNames = ref(['1'])

</script>

<style>
.sub-title{
display: block;
margin-top: 2px;
margin-bottom: 10px;
margin-left: 5px;
padding: 10px 0;
}

.sub-items{
    width: 90%;
    margin-left: 32px;
}

.gpu-title-container {
    display: flex;
    align-items: center;
    width: 100%;
}

.gpu-name {
    width: 300px;      /* 名称固定300px */
    text-align: left;
    flex-shrink: 0;    /* 禁止收缩 */
}

.gpu-memory {
    text-align: left;
    width: 240px;      /* 显存信息固定250px */
    margin: 0 10px;    /* 左右各25px，总间距50px */
}

.gpu-power {
    width: 320px;      /* 功耗信息固定250px */
    text-align: left;
    flex-shrink: 0;
}
.memory-status-row{
    margin-bottom: 12px;
}
</style>