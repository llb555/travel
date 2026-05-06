<template>
  <div>
<!-- 头部区域开始 -->
    <div class="manager-header">
      <div class="manager-header-left">
        <img style="width:40px;height:40px;border-radius:50%" src="@/assets/imgs/zect.jpg" alt="">
        <span style="font-size:20px;font-weight:bold;color: #fff;margin-left:10px">管理系统</span>

      </div>

      <div class="manager-header-mid">
        <span style="margin-right:5px;cursor:pointer" @click="router.push('/home')">首页</span>/<span style="margin-left:5px">{{router.currentRoute.value.meta.name}}</span>
      </div>
      <div class="manager-header-right">
        <el-dropdown>
          <div style="display:flex;align-items: center">
            <img v-if="data.user?.avatar" style="width:40px;height:40px;border-radius:50%" :src="data.user?.avatar" />
            <img v-else style="width:40px;height:40px;border-radius:50%" src="@/assets/imgs/zz.jpeg" alt="">
            <span style="margin-left:10px">{{data.user?.name}}</span>
          </div>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item @click="router.push('/person')">个人信息</el-dropdown-item>
              <el-dropdown-item @click="router.push('/updatePassword')">修改密码</el-dropdown-item>
              <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
<!--  头部区域结束  -->
<!--下方区域开始-->
    <div class="manager-body">
<!--菜单区域开始-->
      <div class="manager-sider">
        <el-menu
          router
          :default-openeds="['1','2']"
          :default-active="'1'"
          class="manager-menu"
        >
          <el-menu-item index="/home">
            <el-icon><House /></el-icon>
            <span>首页</span>
          </el-menu-item>
          <el-sub-menu index="1">
            <template #title>
              <el-icon><Monitor /></el-icon>
              <span>信息管理</span>
            </template>
            <el-menu-item index="/notice" v-if="data.user.role === 'ADMIN'">系统公告</el-menu-item>
            <el-menu-item index="/notice" v-else>公告信息</el-menu-item>
            <el-menu-item index="/category" >攻略分类</el-menu-item>
            <el-menu-item index="/introduction">旅游攻略</el-menu-item>
            <el-menu-item index="/apply">请假申请</el-menu-item>
            <el-menu-item index="/front/home">攻略浏览</el-menu-item>
          </el-sub-menu>
          <el-sub-menu index="2" v-if="data.user.role === 'ADMIN'">
            <template #title>
              <el-icon><User /></el-icon>
              <span>用户管理</span>
            </template>
            <el-menu-item index="/admin">管理员信息</el-menu-item>
            <el-menu-item index="/user">用户信息</el-menu-item>
          </el-sub-menu>
        </el-menu>
      </div>
<!--菜单区域结束-->

<!--数据渲染区域开始-->
      <div class="manager-content">
       <RouterView @updateUser="updateUser"/>
      </div>
<!--数据渲染区域结束-->
    </div>
<!--下方区域结束-->
  <AiChat />
  </div>
  </template>
<script setup>
import router from '@/router/index.js'
import {reactive} from 'vue'
import {Monitor} from "@element-plus/icons-vue";
import AiChat from "@/components/AiChat.vue";
const data=reactive({
  user:JSON.parse(localStorage.getItem('code_user') || '{}')
})
const logout = () => {
  localStorage.removeItem('code_user')
  router.push('/login')
}
// 检查用户是否已登录
if(!data.user?.id){
  router.push('/login')
}

const updateUser = (user) => {
  data.user = JSON.parse(localStorage.getItem('code_user') || '{}')

}
</script>
<style>
  .manager-header{
    position: fixed;
    top: 0;
    left: 0;
    right: 0;
    height: 60px;
    display: flex;
    z-index: 2000;
    background: #fff;
  }
  .manager-header-left{
    width:240px;
    display:flex;
    align-items: center;
    padding-left:20px;
    background-color:#5c7adf;
  }
  .manager-header-mid{
    flex:1;
    display:flex;
    align-items:center;
    border-bottom:1px solid #ddd;
    padding-left:20px;
    background:#fff;
  }
  .manager-header-right{
    width:fit-content;
    display:flex;
    align-items: center;
    padding-right:20px;
    border-bottom:1px solid #ddd;
    background:#fff;
  }
  .manager-body{
    display:flex;
    margin-top: 60px; /* 让内容避开固定头部 */
  }
  .manager-sider{
    width:240px;
    position: fixed;
    left: 0;
    top: 60px;
    height: calc(100vh - 60px);
    overflow: auto;
    box-shadow: 0px 0px 0px rgba(0,0,0,.12);
  }
  .manager-menu{
    min-height: calc(100vh - 60px);
  }
  .manager-content{
    flex:1;
    width:0;
    padding:10px;
    background-color:#f2f4ff;
    margin-left: 240px; /* 给固定侧边栏留出空间 */
    min-height: calc(100vh - 60px);
  }
  .el-menu{
    background-color: #5a7ae2;
    border-color: #233e98;
  }
  .el-menu-item{
    height: 50px;
    color: #ddd;
  }
  .el-sub-menu__title{
    background-color: #233e98;
    color: #ddd;
  }
  .el-menu .is-active{
    background-color: #537bee;
    color: #fff;
  }
  .el-sub-menu__title:hover{
    background-color: #233e98;
  }
  .el-menu-item:not(.is-active):hover{
    background-color: #5676df;
    color:#333;
  }
  .el-dropdown{
    cursor:pointer;
  }
  .el-tooltip__trigger{
    outline: none;
  }
  .el-menu--inline .el-menu-item{
    padding-left: 50px !important;
  }
</style>