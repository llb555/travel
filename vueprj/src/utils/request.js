import axios from 'axios'
import {ElMessage} from 'element-plus'
import router from "@/router/index.js";

const request = axios.create({
  baseURL: 'http://localhost:9191',
  timeout: 30000
})

// 请求拦截器
request.interceptors.request.use(config => {
    // 检查是否是文件上传请求
    const isFileUpload = config.data instanceof FormData || 
                         (config.headers && config.headers['Content-Type'] === 'multipart/form-data') ||
                         (config.data && typeof config.data === 'object' && config.data.constructor.name === 'FormData');
    
    if (!isFileUpload) {
        // 非文件上传请求设置为JSON格式
        config.headers['Content-Type'] = 'application/json;charset=UTF-8';
    } else {
        // 文件上传请求不需要手动设置Content-Type，让浏览器自动设置
        delete config.headers['Content-Type'];
    }
    
    // 添加token到请求头
    let user = JSON.parse(localStorage.getItem('code_user')||'{}');
    if (user.token) {
        config.headers['token'] = user.token;
    }
    
    return config
}, error => {
    return Promise.reject(error)
})

// 响应拦截器
request.interceptors.response.use(
    response => {
        let res = response.data;
        if (typeof res === 'string') {
            res = res ? JSON.parse(res) : res
        }
        if(res.code === '401'){
            ElMessage.error(res.msg)
            router.push('/login')
        }
        else{
            return res;
        }
    },
    error => {
        if (error.response && error.response.status === 404) {
            ElMessage.error('未找到请求接口')
        } else if (error.response && error.response.status === 500) {
            ElMessage.error('系统异常，请查看后端控制台报错')
        } else {
            console.log(error.message)
        }
        return Promise.reject(error)
    }
)

export default request