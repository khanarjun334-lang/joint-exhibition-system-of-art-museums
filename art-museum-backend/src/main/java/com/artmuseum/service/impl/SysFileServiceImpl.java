package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.entity.SysFile;
import com.artmuseum.mapper.SysFileMapper;
import com.artmuseum.service.SysFileService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;
import java.time.LocalDateTime;
import java.util.List;

@Slf4j
@Service
public class SysFileServiceImpl implements SysFileService {

    @Autowired
    private SysFileMapper fileMapper;

    @Value("${file.upload-path:./uploads}")
    private String uploadPath;

    @Override
    public Page<SysFile> getList(Integer pageNum, Integer pageSize, String fileName) {
        Page<SysFile> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<>();
        if (StringUtils.hasText(fileName)) {
            wrapper.like(SysFile::getOriginalName, fileName);
        }
        wrapper.orderByDesc(SysFile::getCreateTime);
        return fileMapper.selectPage(page, wrapper);
    }

    @Override
    public SysFile getById(Long id) {
        return fileMapper.selectById(id);
    }

    @Override
    public void delete(Long id) {
        SysFile file = fileMapper.selectById(id);
        if (file == null) {
            throw new BusinessException("文件不存在");
        }
        // 删除物理文件
        String filePath = file.getFilePath();
        if (StringUtils.hasText(filePath)) {
            File physicalFile = new File(uploadPath + "/" + filePath);
            if (physicalFile.exists()) {
                physicalFile.delete();
            }
        }
        fileMapper.deleteById(id);
    }

    @Override
    public SysFile saveRecord(String originalName, String fileName, String filePath, String fileUrl,
                              Long fileSize, String fileType, String mimeType, Long createBy) {
        SysFile file = new SysFile();
        file.setOriginalName(originalName);
        file.setFileName(fileName);
        file.setFilePath(filePath);
        file.setFileUrl(fileUrl);
        file.setFileSize(fileSize);
        file.setFileType(fileType);
        file.setMimeType(mimeType);
        file.setStorageType("local");
        file.setCreateBy(createBy);
        file.setCreateTime(java.time.LocalDateTime.now());  // 手动设置创建时间
        file.setIsTemp(1);  // 默认标记为临时文件
        fileMapper.insert(file);
        return file;
    }

    @Override
    public void markAsOfficial(List<String> fileUrls) {
        if (fileUrls == null || fileUrls.isEmpty()) {
            return;
        }
        
        log.info("标记 {} 个文件为正式文件", fileUrls.size());
        
        LambdaUpdateWrapper<SysFile> wrapper = new LambdaUpdateWrapper<>();
        wrapper.in(SysFile::getFileUrl, fileUrls)
               .set(SysFile::getIsTemp, 0);
        
        int updated = fileMapper.update(null, wrapper);
        log.info("成功标记 {} 个文件为正式文件", updated);
    }

    @Override
    public int cleanExpiredTempFiles() {
        // 查找24小时前创建的临时文件
        LocalDateTime expireTime = LocalDateTime.now().minusHours(24);
        
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysFile::getIsTemp, 1)
               .lt(SysFile::getCreateTime, expireTime);
        
        List<SysFile> expiredFiles = fileMapper.selectList(wrapper);
        
        if (expiredFiles.isEmpty()) {
            log.info("没有需要清理的过期临时文件");
            return 0;
        }
        
        log.info("发现 {} 个过期临时文件，开始清理", expiredFiles.size());
        
        int cleanedCount = 0;
        for (SysFile file : expiredFiles) {
            try {
                // 删除物理文件
                String filePath = file.getFilePath();
                if (StringUtils.hasText(filePath)) {
                    // 获取项目根目录的绝对路径
                    String projectPath = System.getProperty("user.dir");
                    String absoluteUploadPath;
                    if (projectPath.endsWith("art-museum-backend")) {
                        absoluteUploadPath = projectPath + File.separator + uploadPath;
                    } else {
                        absoluteUploadPath = projectPath + File.separator + "art-museum-backend" + File.separator + uploadPath;
                    }
                    
                    File physicalFile = new File(absoluteUploadPath + File.separator + filePath);
                    if (physicalFile.exists()) {
                        boolean deleted = physicalFile.delete();
                        log.debug("删除物理文件: {}, 结果: {}", physicalFile.getAbsolutePath(), deleted);
                    }
                }
                
                // 删除数据库记录
                fileMapper.deleteById(file.getId());
                cleanedCount++;
                
            } catch (Exception e) {
                log.error("清理文件失败: {}", file.getFileUrl(), e);
            }
        }
        
        log.info("清理完成，成功清理 {} 个过期临时文件", cleanedCount);
        return cleanedCount;
    }
}
