package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.service.FileService;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

/**
 * 文件服务实现类
 */
@Service
public class FileServiceImpl implements FileService {

    @Value("${file.upload-path:./uploads}")
    private String uploadPath;

    @Value("${file.max-size:10485760}")
    private long maxSize; // 默认10MB

    private static final List<String> ALLOWED_TYPES = Arrays.asList(
        "image/jpeg", "image/png", "image/gif", "image/webp"
    );

    @Override
    public String upload(MultipartFile file) {
        // 检查文件大小
        if (file.getSize() > maxSize) {
            throw new BusinessException(ResultCode.FILE_SIZE_EXCEED);
        }
        // 检查文件类型
        String contentType = file.getContentType();
        if (contentType == null || !ALLOWED_TYPES.contains(contentType)) {
            throw new BusinessException(ResultCode.FILE_TYPE_NOT_SUPPORT);
        }
        // 生成文件名
        String originalFilename = file.getOriginalFilename();
        String extension = "";
        if (originalFilename != null && originalFilename.contains(".")) {
            extension = originalFilename.substring(originalFilename.lastIndexOf("."));
        }
        String newFilename = UUID.randomUUID().toString().replace("-", "") + extension;
        
        // 按日期分目录
        String dateDir = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyy/MM/dd"));
        String relativePath = dateDir + "/" + newFilename;
        
        // 创建目录
        File dir = new File(uploadPath + "/" + dateDir);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        // 保存文件
        File destFile = new File(uploadPath + "/" + relativePath);
        try {
            file.transferTo(destFile);
        } catch (IOException e) {
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }
        // 返回访问URL
        return "/uploads/" + relativePath;
    }
}
