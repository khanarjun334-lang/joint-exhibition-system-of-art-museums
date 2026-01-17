package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.entity.SysFile;
import com.artmuseum.service.FileService;
import com.artmuseum.service.SysFileService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.HashMap;
import java.util.Map;

/**
 * 文件上传控制器
 */
@RestController
@RequestMapping("/api/files")
public class FileController {

    @Autowired
    private FileService fileService;

    @Autowired
    private SysFileService sysFileService;

    /**
     * 上传文件
     */
    @PostMapping("/upload")
    public Result<String> upload(@RequestParam("file") MultipartFile file) {
        String url = fileService.upload(file);
        
        // 保存文件记录
        String originalName = file.getOriginalFilename();
        String fileName = url.substring(url.lastIndexOf("/") + 1);
        String filePath = url.replace("/uploads/", "");
        String fileType = "";
        if (originalName != null && originalName.contains(".")) {
            fileType = originalName.substring(originalName.lastIndexOf(".") + 1);
        }
        sysFileService.saveRecord(originalName, fileName, filePath, url, 
                file.getSize(), fileType, file.getContentType(), null);
        
        // 直接返回URL字符串，前端期望 res.data 是字符串
        return Result.success(url);
    }

    /**
     * 文件列表
     */
    @GetMapping
    public Result<Page<SysFile>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String fileName) {
        Page<SysFile> page = sysFileService.getList(pageNum, pageSize, fileName);
        return Result.success(page);
    }

    /**
     * 文件详情
     */
    @GetMapping("/{id}")
    public Result<SysFile> getById(@PathVariable Long id) {
        SysFile file = sysFileService.getById(id);
        return Result.success(file);
    }

    /**
     * 删除文件
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        sysFileService.delete(id);
        return Result.success();
    }
}
