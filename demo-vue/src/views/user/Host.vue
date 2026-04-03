<template>
  <el-row>
    <el-col :span="18">
      <el-row v-for="(hostInfo, index) in hostInfos" :key="index">
        <HostInUserView 
          :ref="el => setHostCardRef(el, index)"
          :id="`host-${index}`"
          :host="hostInfo"
          style="width: 100%;"
          class="host-card"
          :class="{ 'highlight-card': highlightedIndex === index }"
        >
          <template #header-right>
            <div class="host-card-right">
              <el-space :size="16">
                <el-button
                  v-if="(hostInfo.status === 'APPLYING' || hostInfo.status === 'APPROVED')"
                  type="danger"
                  round
                  size="small"
                  @click="onDelete(hostInfo)"
                >
                  删除
                </el-button>
                <el-button
                  v-else
                  round
                  size="small"
                  @click="onApply(hostInfo)"
                >
                  申请
                </el-button>
              </el-space>
            </div>
          </template>
        </HostInUserView>
      </el-row>
    </el-col>
    <el-col :span="5">
      <el-affix :offset="100" class="menu" style="max-width: 300px;">
        <el-card>
          <el-anchor>
            <el-text type="info" tag="b" class="menu-title">申请中</el-text><br>
            <template v-for="(hostinfo, index) in hostInfos" :key="index">
              <el-anchor-link
                v-if="hostinfo.status === 'APPLYING'"
                :title="`${hostinfo.displayName} (${hostinfo.ip})`"
                :href="`#host-${index}`"
                class="menu-item"
                @click="highlightCard(index)"
              />
            </template>
            <el-text type="info" tag="b" class="menu-title">通过</el-text><br>
            <template v-for="(hostinfo, index) in hostInfos" :key="index">
              <el-anchor-link
                v-if="hostinfo.status === 'APPROVED'"
                :title="`${hostinfo.displayName} (${hostinfo.ip})`"
                :href="`#host-${index}`"
                class="menu-item"
                @click="highlightCard(index)"
              />
            </template>
            <el-text type="info" tag="b" class="menu-title">拒绝</el-text><br>
            <template v-for="(hostinfo, index) in hostInfos" :key="index">
              <el-anchor-link
                v-if="hostinfo.status === 'REJECTED'"
                :title="`${hostinfo.displayName} (${hostinfo.ip})`"
                :href="`#host-${index}`"
                class="menu-item"
                @click="highlightCard(index)"
              />
            </template>
            <el-text type="info" tag="b" class="menu-title">未申请</el-text>
            <template v-for="(hostinfo, index) in hostInfos" :key="index">
              <el-anchor-link
                v-if="!hostinfo.status"
                :title="`${hostinfo.displayName} (${hostinfo.ip})`"
                :href="`#host-${index}`"
                class="menu-item"
                @click="highlightCard(index)"
              />
            </template>
          </el-anchor>
        </el-card>
      </el-affix>
    </el-col> 
  </el-row>
  <ApplicationForm 
    v-model="applicationFormVisible" 
    :initial-data="applicationFormData"
    @submit-success="fetchHostInfos" 
  />
</template>

<script lang="ts" setup>
import HostInUserView from "@/components/host/HostInUserViewComponent.vue"
import { api } from '@/service/api'
import type { HostUserView } from "@/types/hostUserView";
import { ref, onMounted, nextTick } from 'vue' 
import ApplicationForm from "@/components/forms/ApplicationForm.vue"
import { Connection } from '@element-plus/icons-vue'

const hostInfos = ref<HostUserView[]>()
const hostCardRefs = ref<(InstanceType<typeof HostInUserView> | null)[]>([])
const highlightedIndex = ref<number>(-1)

const setHostCardRef = (el: any, index: number) => {
  if (el) {
    hostCardRefs.value[index] = el
  }
}

const fetchHostInfos = async () => {
  try{
    const response = await api.get("/user/host-info")
    if (response.code === 200){
      hostInfos.value = sortHostInfos(response.data)
      // 重置refs数组长度
      hostCardRefs.value = new Array(hostInfos.value.length).fill(null)
    }
  }catch (error){
    console.log(error)
  }
}

const sortHostInfos = (hostinfos: HostUserView[]) => {
  const statusMap: Record<string, number> = {
    'APPLYING': 1,
    'APPROVED': 2,
    'REJECTED': 3
  }
  return [...hostinfos].sort((a,b)=>{
    const weightA = a.status ? statusMap[a.status] : 4
    const weightB = b.status ? statusMap[b.status] : 4
    return weightA - weightB
  })
}

const highlightCard = async (index: number) => {
  highlightedIndex.value = -1
  await nextTick()
  highlightedIndex.value = index
  setTimeout(() => {
    highlightedIndex.value = -1
  }, 720)
}

onMounted(() => {
  fetchHostInfos()
})

// application Form
import type { Application } from '@/types/application'
import { ElMessage } from 'element-plus'
const applicationFormVisible = ref(false)
const applicationFormData = ref<Application>({
  ip: "",
  hostAccountName: "",
  hostPassword: "",
  portsInDocker: [22]
})

const onApply = async (hostinfo: HostUserView) => {
  applicationFormData.value.ip = hostinfo.ip
  applicationFormData.value.hostAccountName = ""
  applicationFormData.value.hostPassword = ""
  applicationFormData.value.portsInDocker = [22]
  applicationFormVisible.value = true
}

import { ElMessageBox } from 'element-plus'

const onDelete = async (hostinfo: HostUserView) => {
  ElMessageBox.confirm(
    `确认删除服务器 ${hostinfo.displayName} (${hostinfo.ip})上的申请？`,
    'Warning',
    {
      confirmButtonText: '确认',
      cancelButtonText: '取消',
      type: 'warning',
    }
  ).then(async ()=>{
    try{
      const response = await api.post("/user/revoke", {ip: hostinfo.ip})
      if (response.code === 200){
        ElMessage.success("success")
        fetchHostInfos()
      }else{
        ElMessage.error("fail: "+ response.data)
      }
    }catch (error: any){
      ElMessage.error("fail: "+ error.message)
    }
  })
  .catch(()=>{
    ElMessage({
      type: 'info',
      message: 'Delete canceled',
    })
  })
}
</script>

<style>
.host-card {
  margin-top: 20px;
  transition: box-shadow 0.3s ease;
}

.highlight-card {
  box-shadow: 0 0 0 2px #b4d7fa, 0 0 0 4px rgba(255, 255, 255, 0.062) !important;
  border-radius: 4px;
}

.menu {
  margin-left: 16px;
}

.menu-title {
  margin-top: 10px;
  margin-bottom: 10px;
  margin-left: -10px;
}

.menu-item {
  margin-left: 10px;
  margin-bottom: -10px;
  cursor: pointer;
}

.menu-item:hover {
  color: #409eff;
}
</style>