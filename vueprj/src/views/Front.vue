<template>
  <div style="background-color: #f0f2f5;">
    <el-menu
        :default-active="1"
        class="el-menu-demo"
        mode="horizontal"
    >
      <el-menu-item index="1" @click="router.push('/')">系统首页</el-menu-item>
      <el-menu-item @click="logout">退出登录</el-menu-item>
    </el-menu>
    <div class="front-fixed-spacer" />
    <div style="margin-bottom:20px;">
      <el-carousel>
        <el-carousel-item v-for="item in data.introductionData" :key="item">
            <img @click="navTo('/front/introductionDetail?id='+item.id)" :src="item.img" alt="" style="width:100%;height: 350px;cursor: pointer">
        </el-carousel-item>
      </el-carousel>
    </div>
    <div style="width:80%;margin:20px auto;">
      <div style="font-size: 20px;font-weight: bold;border-left: 5px solid #409eff;padding-left: 10px;height: 30px;line-height: 30px;">旅游攻略</div>
      <div style="margin-top: 20px;">
      <el-row gutter="10">
        <el-col v-for="item in data.introductionData" :span="6" style="margin-bottom: 20px">
          <img  @click="navTo('/front/introductionDetail?id='+item.id)" :src="item.img" alt="" style="width:100%;height: 250px;cursor: pointer">
          <div style="font-size: 18px;font-weight: bold;line-height: 30px;height: 30px;margin-top: 10px">{{item.title}}</div>
          <div style="display: flex;align-items: center;justify-content: center;margin-top: 10px;grid-gap: 10px">
            <img :src="item.userAvatar" alt="" style="width:30px;height: 30px;border-radius: 50%;margin-right: 10px;">
            <div style="font-size: 15px">{{item.userName}}</div>
            <div>{{item.time}}</div>
          </div>

        </el-col>
      </el-row>
      </div>
    </div>

    <div style="width:80%;margin:20px auto;">
      <div style="font-size: 20px;font-weight: bold;border-left: 5px solid #409eff;padding-left: 10px;height: 30px;line-height: 30px;">旅游攻略</div>
      <div style="margin-top: 20px;display: flex;grid-gap: 20px" v-for="item in data.introductionData">
        <div style="flex:1">
          <img @click="navTo('/front/introductionDetail?id='+item.id)" :src="item.img" alt="" style="width:100%;height: 250px;display: block;border-radius: 5px;cursor: pointer">
        </div>
        <div style="flex:3">
          <div style="font-size:20px;font-weight: bold;margin-bottom: 10px ">{{item.title}}</div>
          <div @click="navTo('/front/introductionDetail?id='+item.id)" class="line" style="margin-top: 10px;font-size:15px;color: #666;line-height: 25px;height: 125px;text-align:justify;cursor:pointer">{{item.description}}</div>
          <div style="display: flex;align-items: center;margin-top: 10px;grid-gap: 10px">
            <img :src="item.userAvatar" alt="" style="width:30px;height: 30px;border-radius: 50%;margin-right: 10px">
            <div style="font-size: 15px">{{item.userName}}</div>
            <div>{{item.time}}</div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>
<script setup>
import {reactive} from 'vue';
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";

const data=reactive({
  user:JSON.parse(localStorage.getItem('code_user') || '{}'),
  introductionData:{},
})

const loadIntroduction = () => {
  request.get('/introduction/selectAll').then(res=>{
    if(res.code === '200'){
      data.introductionData=res.data
    }else{
      ElMessage.error(res.msg)
    }
  })
}
loadIntroduction()
const logout = () => {
  localStorage.removeItem('code_user')
  ElMessage.success('退出成功')
  router.push('/login')
}
const navTo = (url) => {
  router.push(url)
}
</script>
<style scoped>
.el-menu-demo{
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  z-index: 2000;
}
.front-fixed-spacer{
  height: 60px; /* 预留固定菜单高度，避免内容被遮挡 */
}
.line{
  word-break: break-all;
  text-overflow: ellipsis;
  display: -webkit-box;
  -webkit-box-orient: vertical;
  -webkit-line-clamp: 5;
  overflow: hidden;
}
</style>