<template>
<div>
  <div class="card" style="margin-bottom:5px;">
    <el-input clearable @clear="load" style="width:240px;margin-right:10px;" v-model="data.title" placeholder="请输入标题查询" :prefix-icon="Search"></el-input>
    <el-button type="primary" @click="load">查 询</el-button>
    <el-button type="success" @click="reset">重 置</el-button>
  </div>
  <div class="card" style="margin-bottom:5px; " v-if="data.user.role==='USER'">
    <el-button type="primary" @click="handleAdd" >新增</el-button>
  </div>
  <div class="card" style="margin-bottom:5px;">

    <el-table :data="data.tableData" style="width: 100%"
              :header-cell-style="{fontWeight: 'bold',color:'#333',backgroundColor:'#b0c0f6'}">
      <el-table-column label="攻略主图" width="100">
        <template #default="scope">
          <el-image v-if="scope.row.img" :src="scope.row.img" :preview-src-list="[scope.row.img]" :preview-teleported="true"
                    style="width: 50px; height: 40px;border-radius: 5px;display: block"/>
        </template>
      </el-table-column>
      <el-table-column prop="title" label="攻略标题" />
      <el-table-column prop="categoryTitle" label="攻略分类" />
      <el-table-column prop="userName" label="攻略作者" />
      <el-table-column prop="content" label="攻略内容"  >
        <template v-slot="scope">
          <el-button type="primary" @click="viewContent(scope.row.content)">点击查看</el-button>
        </template>
      </el-table-column>
      <el-table-column prop="time" label="发布时间" />
      <el-table-column label="操作" width="100" v-if="data.user.role==='ADMIN'">
        <template #default="scope">
          <el-button type="primary" icon="Edit" circle @click="handleEdit(scope.row)"></el-button>
          <el-button type="danger" icon="Delete" circle @click="del(scope.row.id)"></el-button>
        </template>
      </el-table-column>
    </el-table>
  </div>
  <div class="card" >
    <el-pagination
        v-model:current-page="data.pageNum"
        v-model:page-size="data.pageSize"
        :size="size"
        :disabled="disabled"
        :background="background"
        layout="total,sizes, prev, pager, next,jumper"
        :page-sizes="[5,10,20]"
        :total="data.total"
        @size-change="load"
        @current-change="load"
    />
  </div>
  <el-dialog title="攻略信息" v-model="data.formVisible" width="60%" destroy-on-close style="padding:20px 30px 10px 0" >
    <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px" >
      <el-form-item prop="img" label="攻略主图" >
        <el-upload
            action="http://localhost:9191/files/upload"
            :on-success="handleFileSuccess"
            :headers="{token: data.user.token}"
            list-type="picture"

        >
          <el-button type="primary">上传图片</el-button>
        </el-upload>
      </el-form-item>
      <el-form-item prop="title" label="攻略标题" >
        <el-input v-model="data.form.title" autocomplete="off" placeholder="请输入攻略标题" />
      </el-form-item>
      <el-form-item prop="title" label="攻略分类" >
        <el-select
            v-model="data.form.categoryId"
            placeholder="请选择攻略分类"
            style="width: 100%"
        >
          <el-option
              v-for="item in data.categoryData"
              :key="item.id"
              :label="item.title"
              :value="item.id"
          />
        </el-select>
      </el-form-item>
      <el-form-item prop="content" label="攻略内容" >
        <div style="border:1px solid #ccc;width: 100%;">
          <Toolbar
              style="border-bottom: 1px solid #ccc;"
              :editor="editorRef"
              :mode="mode"
          />
          <Editor
              style="height: 500px; overflow-y:hidden;"
              v-model="data.form.content"
              :mode="mode"
              :default-config="editorConfig"
              @on-created="handleCreated"
          />
        </div>
      </el-form-item>
    </el-form>
    <template #footer>
      <div class="dialog-footer">
        <el-button @click="data.formVisible = false">取消</el-button>
        <el-button type="primary" @click="save">
          保存
        </el-button>
      </div>
    </template>
  </el-dialog>
  <el-dialog title="攻略信息" v-model="data.viewVisible" width="60%" destroy-on-close style="padding:20px 30px 10px 0">
    <div v-html="data.content" style="margin:0 20px;"></div>
  </el-dialog>
</div>
</template>
<script setup>
import {Search} from "@element-plus/icons-vue";
import {reactive,ref,onBeforeUnmount,shallowRef} from "vue";
import request from "@/utils/request.js";
import {ElMessage,ElMessageBox} from "element-plus";
import '@wangeditor/editor/dist/css/style.css'
import {Editor,Toolbar} from "@wangeditor/editor-for-vue";

const formRef=ref()
const data=reactive({
  user:JSON.parse(localStorage.getItem('code_user') || '{}'),
  pageNum:1,
  pageSize:5,
  total:0,
  tableData:[],
  title:null,
  form:{},
  formVisible:false,
  content:null,
  viewVisible:false,
  categoryData:[],
  rules:{
    title:[{required:true,message:'请输入标题',trigger:'blur'}],
    categoryId:[{required:true,message:'请选择分类',trigger:'blur'}],
    content:[{required:true,message:'请输入内容',trigger:'blur'}]
  }
})
const editorRef = shallowRef()
const mode='default'
const editorConfig={MENU_CONF:{}}
editorConfig.MENU_CONF['uploadImage']={
  headers:{
    token:data.user.token,
  },
  server:'http://localhost:9191/files/wang/upload',
  fieldName:'file',
  // 10MB (单位字节)

}

onBeforeUnmount(()=>{
  const editor = editorRef.value
  if (editor==null) return
  if(editor.destroy){
    editor.destroy()
  }

})

const handleCreated=(editor)=>{
  editorRef.value = editor
}



const load=()=>{
  request.get('introduction/selectPage',{
    params:{
      title:data.title,
      pageNum:data.pageNum,
      pageSize:data.pageSize,
    }
  }).then(res=>{
    if(res.code === '200'){
      data.tableData=res.data?.list
      data.total=res.data?.total
    }else{
      ElMessage.error(res.msg)
    }
  })
}

load()

const viewContent=(content)=>{
  data.content=content
  data.viewVisible=true
}

const reset=()=>{
  data.title=null
  load()
}

const handleAdd=()=>{
  data.form={}
  data.formVisible=true
}

const handleFileSuccess=(res)=>{
  data.form.img=res.data
}

const add=()=>{
  // 调试信息：打印要提交的表单数据
  console.log('Submitting form data:', data.form);
  
  request.post('/introduction/add',data.form).then(res=>{
    if(res.code === '200'){
      ElMessage.success("新增成功")
      data.formVisible=false
      load()
    }else{
      ElMessage.error(res.msg)
    }
  })
}

const update=()=>{
  // 调试信息：打印要提交的表单数据
  console.log('Updating form data:', data.form);
  
  request.put('/introduction/update',data.form).then(res=>{
    if(res.code === '200'){
      ElMessage.success("修改成功")
      data.formVisible=false
      load()
    }else{
      ElMessage.error(res.msg)
    }
  })
}

const save=()=>{
  //data.form.id?update():add()
  formRef.value.validate((valid) => {
    if (valid) {
      // 验证通过，执行保存操作
      data.form.id?update():add()
    } else {
      // 验证不通过，显示错误消息
      ElMessage.error('请填写所有必填项')
      return false
    }
  })
}

const handleEdit=(row)=>{
  data.form=JSON.parse(JSON.stringify(row))
  data.formVisible=true
}

const del=(id)=>{
  ElMessageBox.confirm('确定删除该条记录吗？删除后不可恢复','删除确认',{type:'warning'}).then(res=>{
    request.delete('/introduction/delete/'+id).then(res => {
      if (res.code === '200') {
        ElMessage.success('删除成功')
        load()
      }else{
        ElMessage.error(res.msg)
      }
    })
  }).catch(err=>{})
}

const loadCategory=()=>{
  request.get('/category/selectAll').then(res=>{
    if(res.code === '200'){
      data.categoryData=res.data
    }else{
      ElMessage.error(res.msg)
    }
  })
}

loadCategory()
</script>

