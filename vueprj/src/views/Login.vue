<template>
  <div class="bg">
    <div style="width:500px;background-color: #dddddd;opacity: 0.9;border-radius: 5px;box-shadow: 0 0 10px rgba(0,0,0,0.1);padding:40px 20px">
      <el-form ref="formRef" :model="data.form" :rules="data.rules">
        <div style="margin-bottom:40px;font-size:24px;font-weight:bold;text-align:center">欢迎登录</div>
        <el-form-item prop="username" label="账号" >
          <el-input size="large" v-model="data.form.username" autocomplete="off" prefix-icon="User" placeholder="请输入账号"/>
        </el-form-item>
        <el-form-item prop="password" label="密码" >
          <el-input size="large" v-model="data.form.password" autocomplete="off" prefix-icon="Lock" placeholder="请输入密码" show-password/>
        </el-form-item>
        <el-form-item prop="role" label="身份">
          <el-select size="large" style="width:100%" v-model="data.form.role" placeholder="请选择身份">
            <el-option label="管理员" value="ADMIN"></el-option>
            <el-option label="用户" value="USER"></el-option>
          </el-select>
        </el-form-item>
        <div style="margin-bottom:20px">
          <el-button type="primary" style="width:100%" size="large" @click="login">登录</el-button>
        </div>
        <div style="text-align:right">
          还没有账号？请<a style="color:#376cb2" href="/register">注册</a>
        </div>
      </el-form>
    </div>
  </div>
</template>

<script setup>
import {reactive,ref} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import router from "@/router/index.js";
const formRef = ref();
const data = reactive({
  form:{role:'ADMIN'},
  rules:{
    username: [
      { required: true, message: '请输入账号', trigger: 'blur' },
      { min: 3, max: 10, message: '长度在 3 到 10 个字符', trigger: 'blur' }
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' }
    ]
  }
})
const login = () => {
  formRef.value.validate((valid)=>{
    if(valid){
      // 转换角色值以匹配后端期望的格式
      const loginForm = {
        ...data.form,
        role: data.form.role === 'ADMIN' ? 'ADMIN' : 'USER'
      };
      
      request.post('/login',loginForm).then(res => {
        if(res.code === `200`){
          localStorage.setItem('code_user',JSON.stringify(res.data||{}));
          ElMessage.success('登录成功');
          router.push('/home');
        }else{
          ElMessage.error(res.msg);
        }
      })
    }
  })

}
</script>

<style scoped>
.bg{
  height:100vh;
  display:flex;
  justify-content: center;
  align-items: center;
  overflow:hidden;
  background-image:url("@/assets/imgs/bg1.jpg");
  background-size:cover;

}
</style>