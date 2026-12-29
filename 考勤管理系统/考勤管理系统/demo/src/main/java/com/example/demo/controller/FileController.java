package com.example.demo.controller;

import com.alibaba.fastjson.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import java.io.File;
import java.io.IOException;
import java.util.UUID;

@RestController
@CrossOrigin
public class FileController {
    //接收图片上传，存储后返回图片路径的对象，路径：/upload/月份/新文件名
    //上传路径保存设置
    @Value("${file.uploadFolder}")
    String path ;
    @PostMapping("/upload/file")
    @CrossOrigin
    public JSONObject fileUpload(@RequestPart("file") MultipartFile file) throws IOException {

        File realPath = new File(path);
        if (!realPath.exists()) {
            realPath.mkdirs();
        }
        //上传文件地址
//        System.out.println("上传文件保存地址：" + realPath);
        String originalFilename = file.getOriginalFilename();

        //解决文件名字问题：我们使用uuid;
        String filename =UUID.randomUUID().toString().replaceAll("-", "")+originalFilename;
        //通过CommonsMultipartFile的方法直接写文件（注意这个时候）
        file.transferTo(new File(realPath + "/" + filename));
        //给editormd进行回调
        JSONObject res = new JSONObject();
        res.put("url", "/upload/"  + filename);
        res.put("success", 1);
        res.put("message", "upload success!");
        System.out.println(res);
        return res;
    }
}
