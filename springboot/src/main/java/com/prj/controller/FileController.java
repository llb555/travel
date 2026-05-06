package com.prj.controller;

import cn.hutool.core.collection.CollUtil;
import cn.hutool.core.io.FileUtil;
import cn.hutool.core.lang.Dict;
import com.prj.common.Result;
import com.prj.exception.CustomerException;
import jakarta.servlet.ServletOutputStream;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/files")
public class FileController {
    @PostMapping("/upload")
    public Result upload(@RequestParam("file") MultipartFile file) throws Exception{
        String filePath = System.getProperty("user.dir")+ "/files/";
        if(! FileUtil.isDirectory(filePath)){
            FileUtil.mkdir(filePath);
        }
        byte[] bytes = file.getBytes();
        String filename = System.currentTimeMillis()+"-"+file.getOriginalFilename();
        FileUtil.writeBytes(bytes, filePath+filename);
        String url = "http://localhost:9191/files/download/"+filename;
        return Result.success(url);
    }

    @GetMapping("/download/{fileName}")
    public void download(@PathVariable String fileName, HttpServletResponse response) throws  Exception{
        String filePath = System.getProperty("user.dir")+ "/files/";
        String realPath = filePath + fileName;
        boolean exist = FileUtil.exist(realPath);
        if(! exist){
            throw new CustomerException("文件不存在");
        }
        byte[] bytes= FileUtil.readBytes(realPath);
        ServletOutputStream os = response.getOutputStream();
        response.addHeader("Content-Disposition", "attachment;filename="+ URLEncoder.encode(fileName, StandardCharsets.UTF_8));
        response.setContentType("application/octet-stream");
        os.write(bytes);
        os.flush();
        os.close();
    }
    @PostMapping("/wang/upload")
    public Map<String,Object> wangEditorUpload(@RequestParam("file") MultipartFile file) {
        Map<String,Object> resMap=new HashMap<>();
        
        // 检查文件是否为空
        if (file.isEmpty()) {
            resMap.put("errno", 1);
            resMap.put("message", "文件为空");
            return resMap;
        }
        
        String flag=System.currentTimeMillis()+"";
        String fileName=file.getOriginalFilename();
        
        try{
            String filePath = System.getProperty("user.dir")+ "/files/";
            // 确保目录存在
            if(!FileUtil.isDirectory(filePath)){
                FileUtil.mkdir(filePath);
            }
            FileUtil.writeBytes(file.getBytes(), filePath+flag+"-"+fileName);
            System.out.println(fileName+"--文件上传成功");
            
            String http="http://localhost:9191/files/download/";
            resMap.put("errno",0);
            resMap.put("data", CollUtil.newArrayList(Dict.create().set("url",http+flag+"-"+fileName)));
        }catch (Exception e){
            System.out.println(fileName+"--文件上传失败: "+e.getMessage());
            resMap.put("errno", 1);
            resMap.put("message", "上传失败: "+e.getMessage());
        }
        
        return resMap;
    }
}
