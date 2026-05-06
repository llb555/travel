<template>
  <div class="bg">
    <div style="width:500px;background-color: #dddddd;opacity: 0.9;border-radius: 5px;box-shadow: 0 0 10px rgba(0,0,0,0.1);padding:40px 20px">
      <el-form status-icon ref="formRef" :model="data.form" :rules="data.rules">
        <div style="margin-bottom:40px;font-size:24px;font-weight:bold;text-align:center">欢迎注册</div>
        <el-form-item prop="username" >
          <el-input size="large" v-model="data.form.username" autocomplete="off" prefix-icon="User" placeholder="请输入账号"/>
        </el-form-item>
        <el-form-item prop="password" >
          <el-input size="large" v-model="data.form.password" autocomplete="off" prefix-icon="Lock" placeholder="请输入密码" show-password/>
        </el-form-item>
        <el-form-item prop="confirmpassword" >
          <el-input size="large" v-model="data.form.confirmpassword" autocomplete="off" prefix-icon="Lock" placeholder="请再次输入密码" show-password/>
        </el-form-item>
        <div style="margin-bottom:20px">
          <el-button type="success" style="width:100%" size="large" @click="register">注册</el-button>
        </div>
        <div style="text-align:right">
          已有账号，请<a style="color:#376cb2" href="/login">登录</a>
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
const validatePass= (rule, value, callback) => {
  if (value === '') {
    callback(new Error('请再次输入密码'))
  } else if (value !== data.form.password) {
    callback(new Error("两次输入密码不一致"))
  } else {
    callback()
  }
}
const data = reactive({
  form:{},
  rules:{
    username: [
      { required: true, message: '请输入账号', trigger: 'blur' },
      { min: 3, max: 10, message: '长度在 3 到 10 个字符', trigger: 'blur' }
    ],
    password: [
      { required: true, message: '请输入密码', trigger: 'blur' }
    ],
    confirmpassword: [
        { required: true, message: '请再次输入密码', trigger: 'blur' },
      { validator: validatePass, trigger: 'blur' }
    ]
  }
})

const register = () => {
  formRef.value.validate((valid)=>{
    if(valid){
      request.post('/register',data.form).then(res => {
        if(res.code === `200`){
          ElMessage.success('注册成功');
          router.push('/login');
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
  background-image:url("@/assets/imgs/bg2.jpg");
  background-size:cover;

}
</style>