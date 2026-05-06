<template>
  <div>
    <div class="card"> 你好</div>
    <div class="card" style="margin-top: 10px;width:50%" v-if="data.user.role==='USER'">
      <div style="font-size: 18px;margin-bottom: 20px;">系统公告</div>
      <el-timeline style="max-width:600px">
        <el-timeline-item :timestamp="item.time" color="#0bbd87" placement="top" v-for="item in data.noticeData" >
          <div style="font-size:20px;font-weight:bold;">{{item.title}}</div>
          <p>{{item.content}}</p>
        </el-timeline-item>
      </el-timeline>
    </div>
    <div v-else class="card" style="margin-top: 10px;">
      <div style="display:flex;grid-gap:10px">
        <div style="height: 400px;width: 50%" id="pie"></div>
        <div style="height: 400px;width: 50%" id="bar"></div>
      </div>
      <div class="card" style="height: 400px;width: 100%;margin-top: 10px;" id="line"></div>
    </div>
  </div>
</template>
<script setup>
import {reactive,onMounted} from "vue";
import request from "@/utils/request.js";
import {ElMessage} from "element-plus";
import *as echarts from "echarts";

const data=reactive({
  user:JSON.parse(localStorage.getItem('code_user') || '{}'),
  noticeData:[]
})
const loadNotice=()=>{
  request.get('/notice/selectAll').then( res=>{
    if(res.code === '200'){
      data.noticeData=res.data
      if(data.noticeData.length>5){
        data.noticeData=data.noticeData.slice(0,5)
      }
    }else{
      ElMessage.error(res.msg)
    }
  })
}
loadNotice()

const loadPie=()=>{
  request.get('/echarts/pie').then(res=>{
    if(res.code === '200'){
      let chartDom = document.getElementById('pie');
      let myChart = echarts.init(chartDom)
      pieOptions.series[0].data=res.data
      myChart.setOption(pieOptions)
    }else{
      ElMessage.error(res.msg)
    }
  })

}
const loadBar=()=>{
  request.get('/echarts/bar').then(res=>{
    if(res.code === '200'){
      let chartDom = document.getElementById('bar');
      let myChart = echarts.init(chartDom)
      barOptions.xAxis.data=res.data.xAxis
      barOptions.series[0].data=res.data.yAxis
      myChart.setOption(barOptions)
    }else{
      ElMessage.error(res.msg)
    }
  })
}
const loadLine=()=>{
  request.get('/echarts/line').then(res=>{
    if(res.code === '200'){
      let chartDom = document.getElementById('line');
      let myChart = echarts.init(chartDom)
      lineOptions.xAxis.data=res.data.xAxis
      lineOptions.series[0].data=res.data.yAxis
      myChart.setOption(lineOptions)
    }else{
      ElMessage.error(res.msg)
    }
  })
}
onMounted(()=>{
  loadPie()
  loadBar()
  loadLine()
})
let pieOptions = {
  title: {
    text: '不同分类下用户发布帖子数量',
    subtext: '统计维度：攻略分类',
    left: 'center'
  },
  tooltip: {
    trigger: 'item'
  },
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  series: [
    {
      name: 'Access From',
      type: 'pie',
      radius: '50%',
      data: [
        { value: 1048, name: '历史类' },
        { value: 735, name: '人文类' },
        { value: 580, name: '风景类' }
      ]
    }
  ]
};
let barOptions = {
  title: {
    text: '不同用户发帖数量Top5',
    subtext: '统计维度：用户昵称',
    left: 'center'
  },
gird:{
    bottom:'30%'
},
  legend: {
    orient: 'vertical',
    left: 'left'
  },
  xAxis: {
    type: 'category',
    data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    name: '用户昵称',
    axisLabel: {
      show: true,
      interval: 0,
      rotate: -60,
      inside: false,
      margin:6
    },
  },
  yAxis: {
    type: 'value',
    name: '帖子数量'
  },
  tooltip: {
    trigger: 'item',
  },
  series: [
    {
      data: [120, 200, 150, 80, 70, 110, 130],
      type: 'bar',
      itemStyle: {
        color: function() {
          return '#' + Math.floor(Math.random() * (256 * 256 * 256 - 1)).toString(16);
        }
      }
    }
  ]
}
let lineOptions = {
  title: {
    text: '最近一周每天平台用户发布帖子数量',
    subtext: '统计维度：最近一周',
    left: 'center'
  },
  legend: {
    data:[],
    left: 'left'
  },
  grid:{
    left:'3%',
    right:'4%',
    bottom:'3%',
    containLabel:true
  },
  tooltip: {
    trigger: 'item'
  },
  xAxis: {
    type: 'category',
    data: ['Mon', 'Tue', 'Wed', 'Thu', 'Fri', 'Sat', 'Sun'],
    name: '日期'
  },
  yAxis: {
    type: 'value',
    name: '帖子数量'
  },
  series: [
    {
      name: '发布帖子数量',
      data: [120, 200, 150, 80, 70, 110, 130],
      type: 'line',
      smooth: true,
      markLine:{
        data: [
          {type: 'average', name: '最近一直帖子发布数量平均值'}
        ]
      },
      markPoint: {
        data: [
          {type: 'max', name: '最大值'},
          {type: 'min', name: '最小值'}
        ]
      },

    }

  ]
}
</script>