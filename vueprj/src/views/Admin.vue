<template>
  <div>
    <div class="card" style="margin-bottom:5px;">
      <el-input clearable @clear="load" style="width:240px;margin-right:10px;" v-model="data.username" placeholder="请输入账号查询" :prefix-icon="Search"></el-input>
      <el-input clearable @clear="load" style="width:240px;margin-right:10px;" v-model="data.name" placeholder="请输入名称查询" :prefix-icon="Search"></el-input>
      <el-button type="primary" @click="load">查 询</el-button>
      <el-button type="success" @click="reset">重 置</el-button>
    </div>
    <div class="card" style="margin-bottom:5px;">
      <el-button type="danger" @click="handleAdd" >新增</el-button>
      <el-button type="success" @click="deleteBatch">批量删除</el-button>
      <el-button type="warning" @click="exportData">批量导出</el-button>
      <el-upload
          style="display:inline-block;margin-left:10px;"
        action="http://localhost:9191/admin/import"
        :show-file-list="false"
        :on-success="handleImportSuccess"
        :on-error="handleError"
        :headers="{token: data.user.token}"
        enctype="multipart/form-data"
      >
        <el-button type="info" >批量导入</el-button>
      </el-upload>

    </div>
    <div class="card" style="margin-bottom:5px;">

        <el-table :data="data.tableData" style="width: 100%" @selection-change="handleSelectionChange"
                  :header-cell-style="{fontWeight: 'bold',color:'#333',backgroundColor:'#b0c0f6'}">
          <el-table-column type="selection" width="55" />
          <el-table-column label="头像" width="100">
            <template #default="scope">
              <el-image v-if="scope.row.avatar" :src="scope.row.avatar" :preview-src-list="[scope.row.avatar]" :preview-teleported="true"
                        style="width: 40px; height: 40px;border-radius: 50%;display: block"/>
            </template>
          </el-table-column>
          <el-table-column prop="username" label="账号" width="180" />
          <el-table-column prop="name" label="名字" width="180" />
          <el-table-column prop="phone" label="电话" />
          <el-table-column prop="email" label="邮箱" />
          <el-table-column label="操作" width="100">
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
    <el-dialog title="管理员信息" v-model="data.formVisible" width="500" destroy-on-close style="padding:20px 30px 10px 0">
      <el-form ref="formRef" :model="data.form" :rules="data.rules" label-width="80px">
        <el-form-item prop="username" label="账号" >
          <el-input v-model="data.form.username" autocomplete="off" placeholder="请输入账号" />
        </el-form-item>
        <el-form-item prop="name" label="名称" >
          <el-input v-model="data.form.name" autocomplete="off" placeholder="请输入名称" />
        </el-form-item>
        <el-form-item prop="phone" label="电话" >
          <el-input v-model="data.form.phone" autocomplete="off" placeholder="请输入电话" />
        </el-form-item>
        <el-form-item prop="email" label="邮箱" >
          <el-input v-model="data.form.email" autocomplete="off" placeholder="请输入邮箱" />
        </el-form-item>
        <el-form-item prop="avatar" label="头像" >
          <el-upload
              action="http://localhost:9191/files/upload"
              :on-success="handleFileSuccess"
              :headers="{token: data.user.token}"
              list-type="picture"
          >
            <el-button type="primary">上传头像</el-button>
          </el-upload>
        </el-form-item>
      </el-form>
      <template #footer>
        <div class="dialog-footer">
          <el-button @click="data.formVisible = false">取消</el-button>
          <el-button type="primary" @click="add">
            保存
          </el-button>
        </div>
      </template>
    </el-dialog>
  </div>
</template>

<script setup>
  import {reactive,ref} from "vue";
  import {Search} from "@element-plus/icons-vue";
  import request from "@/utils/request.js";
  import {ElMessage, ElMessageBox} from "element-plus";
  const data = reactive({
    user:JSON.parse(localStorage.getItem('code_user')||'{}'),
    username: null,
    phone: null,
    email: null,
    name: null,
    pageNum:1,
    pageSize:5,
    total:0,
    tableData:[{}],
    formVisible:false,
    form:{},
    rules:{
      username:[
        {required:true,message:'请输入账号',trigger:'blur'}
      ],
      name:[
        {required:true,message:'请输入名称',trigger:'blur'}
      ],
      phone:[
        {required:true,message:'请输入电话',trigger:'blur'}
      ],
      email:[
        {required:true,message:'请输入邮箱',trigger:'blur'}
      ]
    },
  rows:[],
    ids:[]
  })

  // 添加一个标志来区分新增和编辑状态
  data.isEdit = false

  const formRef = ref()
  request.get('/admin/selectAll').then(res => {
    if (res.code === '200') {
      console.log(res)
    }else{
      ElMessage.error(res.msg)
    }
  })
  const load = () => {
    request.get('/admin/selectPage',{
      params:{
        pageNum:data.pageNum,
        pageSize:data.pageSize,
        name:data.name,
        phone:data.phone,
        email:data.email,
        username:data.username
      }
    }).then(res => {
      if (res.code === '200') {
        data.tableData = res.data.list
        data.total = res.data.total
      }else{
        ElMessage.error(res.msg)
      }

    })
  }
  load()
  const reset = () => {
    data.name = null
    data.phone = null
    data.email = null
    data.username = null
    load()
  }
  const handleAdd = () => {
    data.formVisible = true
    data.form={}
    data.isEdit = false  // 设置为新增状态
  }
  const add = () => {
    formRef.value.validate((valid)=>{
      if(valid){
        if(data.isEdit) {
          // 编辑状态调用更新接口
          request.put('/admin/update', data.form).then(res => {
            if (res.code === '200') {
              data.formVisible = false
              ElMessage.success('更新成功')
              load()
            }else{
              ElMessage.error(res.msg)
            }
          })
        } else {
          // 新增状态调用新增接口
          request.post('/admin/add',data.form).then(res => {
            if (res.code === '200') {
              data.formVisible = false
              ElMessage.success('新增成功')
              load()
            }else{
              ElMessage.error(res.msg)
            }
          })
        }
      }
    })
  }
  const handleEdit = (row) => {
    data.form = JSON.parse(JSON.stringify(row))
    data.formVisible = true
    data.isEdit = true  // 设置为编辑状态
  }
  
  const del = (id) => {
    ElMessageBox.confirm('确定删除该条记录吗？删除后不可恢复','删除确认',{type:'warning'}).then(res=>{
        request.delete('/admin/delete/'+id).then(res => {
          if (res.code === '200') {
            ElMessage.success('删除成功')
            load()
          }else{
            ElMessage.error(res.msg)
          }
        })
    }).catch(err=>{})
}
const handleSelectionChange = (rows) => {
  data.rows = rows
  data.ids =data.rows.map(v => v.id)
}
const deleteBatch = () => {
    if(data.rows.length === 0){
      ElMessage.error('请选择要删除的记录')
      return
    }
  ElMessageBox.confirm('确定删除该条记录吗？删除后不可恢复','删除确认',{type:'warning'}).then(res=>{
    request.delete('/admin/deleteBatch',{data:data.rows.map(row => row.id)}).then(res => {
      if (res.code === '200') {
        ElMessage.success('批量删除成功')
        load()
      }else{
        ElMessage.error(res.msg)
      }
    })
  }).catch(err=>{})
}
const exportData = () => {
    // 如果有选中的行，则只导出选中的数据
    let idStr = data.ids.join(',')
    let url = `http://localhost:9191/admin/export?username=${data.username===null?'':data.username}`
    +`&name=${data.name===null?'':data.name}`
    +`&ids=${idStr}`
    +`&token=${data.user.token}`
    window.open(url)
}
const handleImportSuccess = (res) => {
    if (res.code === '200') {
      ElMessage.success('批量导入成功')
      load()
    }else{
      ElMessage.error(res.msg)
    }

}
const handleFileSuccess = (res) => {
    data.form.avatar = res.data
}
</script>


