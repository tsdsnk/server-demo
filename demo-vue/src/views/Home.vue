<template>
    <div class="header-container">
        <el-menu
        :router="true"
        class="el-menu-demo"
        mode="horizontal"
        >
    <el-menu-item index="/home/user/host">服务器申请</el-menu-item>
    <el-menu-item v-if="isAdmin" index="/home/admin/host">服务器管理</el-menu-item>
    <el-menu-item v-if="isAdmin" index="/home/admin/account">用户管理</el-menu-item>
    <el-menu-item v-if="isAdmin" index="/home/admin/application">申请管理</el-menu-item>
    
    </el-menu>
    <el-button 
      text 
      @click="alterAccountDialogVisible=true" 
      class="btn"
    >
    <el-icon :size="18"><UserFilled /></el-icon></el-button>

    <el-button 
      type="danger" 
      text 
      @click="handleLogout" 
      class="btn"
    >
      <el-icon :size="18"><SwitchButton /></el-icon>
    </el-button>
    </div>
   <el-row class="main" justify="start">
    <el-col :span="24">
      <router-view></router-view>
    </el-col>
  </el-row>
  <el-backtop :right="100" :bottom="100" />
  <AlterAccountForm v-model="alterAccountDialogVisible"></AlterAccountForm>
  
</template>

<script setup lang="ts">
import AlterAccountForm from '@/components/forms/AlterAccountForm.vue'
import { ElMessage} from 'element-plus'
import { useRouter } from 'vue-router'
import { computed, ref, onMounted } from 'vue' 
import { api } from '@/service/api'

const alterAccountDialogVisible = ref(false)
var isAdmin
onMounted(()=>{
    isAdmin = localStorage.getItem('role') === 'ADMIN'
})
const router = useRouter()
const handleLogout = async ()=>{
    try{
        await api.get("/user/logout")
    }catch (error){
        ElMessage.error("Something wrong")
    }
    router.push("/login")
}

</script>


<style>
body {
  margin: 0;
}
.header-container {
  display: flex;
  align-items: center;
  justify-content: space-between;
  background-color: #fff;
  /* border-bottom: 1px solid #e6e6e6; */
  padding: 0 20px;
}
.main {
  padding: 20px;
}
.btn {
  margin-left: auto; /* 确保按钮靠右 */
}
.el-menu--horizontal {
  border-bottom: none;
  flex: 1; /* 让菜单占据剩余空间 */
}
.el-menu--horizontal .el-menu-item {
  flex-shrink: 0; /* 防止菜单项被压缩 */
}
</style>