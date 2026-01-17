package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.common.result.ResultCode;
import com.artmuseum.service.FileService;
import lombok.extern.slf4j.Slf4j;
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
@Slf4j
@Service
public class FileServiceImpl implements FileService {

    @Value("${file.upload-path:./uploads}")
    private String uploadPath;

    @Value("${file.max-size:10485760}")
    private long maxSize; // 默认10MB

    private static final List<String> ALLOWED_TYPES = Arrays.asList(
        "image/jpeg", "image/png", "image/gif", "image/webp", "image/jpg"
    );

    @Override
    public String upload(MultipartFile file) {
        try {
            log.info("开始上传文件: {}, 大小: {}, 类型: {}", 
                file.getOriginalFilename(), file.getSize(), file.getContentType());
            
            // 检查文件是否为空
            if (file.isEmpty()) {
                log.error("文件为空");
                throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
            }
            
            // 检查文件大小
            if (file.getSize() > maxSize) {
                log.error("文件大小超过限制: {} > {}", file.getSize(), maxSize);
                throw new BusinessException(ResultCode.FILE_SIZE_EXCEED);
            }
            
            // 检查文件类型
            String contentType = file.getContentType();
            if (contentType == null || !ALLOWED_TYPES.contains(contentType.toLowerCase())) {
                log.error("文件类型不支持: {}", contentType);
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
            
            // 获取项目根目录的绝对路径
            String projectPath = System.getProperty("user.dir");
            // 如果当前目录已经是 art-museum-backend，就不再添加
            String absoluteUploadPath;
            if (projectPath.endsWith("art-museum-backend")) {
                absoluteUploadPath = projectPath + File.separator + uploadPath;
            } else {
                absoluteUploadPath = projectPath + File.separator + "art-museum-backend" + File.separator + uploadPath;
            }
            
            // 创建目录
            File dir = new File(absoluteUploadPath + File.separator + dateDir);
            if (!dir.exists()) {
                boolean created = dir.mkdirs();
                log.info("创建目录: {}, 结果: {}", dir.getAbsolutePath(), created);
                if (!created) {
                    log.error("创建目录失败: {}", dir.getAbsolutePath());
                    throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
                }
            }
            
            // 保存文件
            File destFile = new File(absoluteUploadPath + File.separator + relativePath);
            log.info("保存文件到: {}", destFile.getAbsolutePath());
            
            file.transferTo(destFile);
            
            // 返回访问URL（使用正斜杠）
            String url = "/uploads/" + relativePath.replace(File.separator, "/");
            log.info("文件上传成功: {}", url);
            return url;
            
        } catch (IOException e) {
            log.error("文件上传失败", e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        } catch (BusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("文件上传异常", e);
            throw new BusinessException(ResultCode.FILE_UPLOAD_ERROR);
        }
    }
}
