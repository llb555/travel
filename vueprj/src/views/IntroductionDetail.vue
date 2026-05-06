<template>
  <div style="width:70%;margin:50px auto">
    <div style="text-align:center;font-size:22px;font-weight:bold;margin-bottom:20px">{{data.introductionData.title}}</div>
    <div style="margin-top:15px;display: flex;align-items: center;justify-content: center">
      <img :src="data.introductionData.userAvatar" style="width:25px;height: 25px;border-radius: 50%;" alt="">
      <div style="margin-left:5px;font-size:15px">{{data.introductionData.userName}}</div>
      <div style="margin-left:20px;font-size:15px">{{data.introductionData.categoryTitle}}</div>
      <div style="margin-left:20px;font-size: 15px">{{data.introductionData.time}}</div>

    </div>
    <div v-html="data.introductionData.content" style="margin-top:50px;font-size:16px;line-height:1.5;text-align:justify;text-indent:2em;padding:0 50px"></div>

  </div>
  <div style="margin-right:20px;cursor:pointer;display:flex;justify-content:center">
    <el-button type="primary" size="large" style="width:100px" @click="router.push('/front/home')">返回</el-button>
  </div>
</template>
<script setup>
import {reactive} from 'vue'
import router from "@/router/index.js";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
const data=reactive({
  user:JSON.parse(localStorage.getItem('code_user') || '{}'),
  introductionId:router.currentRoute.value.query.id,
  introductionData:{}
})
const loadIntroduction=()=>{
  request.get('/introduction/selectById/'+data.introductionId).then(res=>{
    if(res.code === '200'){
      data.introductionData=res.data
    }else{
      ElMessage.error(res.msg)
    }
  })
}
loadIntroduction()
</script>
<script setup lang="ts">
</script>