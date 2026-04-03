<template>
    <el-card shadow="always">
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
                    <el-text tag="b" style="width: 60px;" align="right">磁盘大小</el-text>
                    <el-text style="width: 160px;">{{ host.diskMemory }} G</el-text>
                </el-space>
            </el-row>
            <el-row class="host-row">
                <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">GPU</el-text>
                    <el-text style="width: 160px;">{{ host.gpuType }}</el-text>
                </el-space>
                <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">GPU数目</el-text>
                    <el-text style="width: 160px;">{{ host.gpuNumber }}</el-text>
                 </el-space>
                 <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">显存大小</el-text>
                    <el-text style="width: 160px;">{{ host.gpuMemory }} G</el-text>
                 </el-space>
                 <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">驱动</el-text>
                    <el-text style="width: 160px;">{{ host.cudaVersion }}</el-text>
                 </el-space>
            </el-row>
            <el-row class="host-row">
                 <el-space :size="25">
                    <el-text tag="b" style="width: 60px;" align="right">详情</el-text>
                    <el-text>{{ host.description || '无' }}</el-text>
                 </el-space>
            </el-row>
        </div>
    </el-card>
</template>


<script lang="ts" setup>
import type {  Host, HostStatusInAdminView } from '@/types/host'
import type { PropType, ref, onMounted } from 'vue'


const props = defineProps({
    host: Object as PropType<Host>
})


</script>


<style>
.card-header {
    display: flex;
    justify-content: space-between; /* 关键：左右分散对齐 */
    align-items: center;
    width: 100%;
    margin-top: -5px;
    margin-bottom: -5px;
}
.host-row {
    margin-top: 10px;
}
</style>