package com.artmuseum.service.impl;

import com.artmuseum.common.exception.BusinessException;
import com.artmuseum.entity.SysFile;
import com.artmuseum.mapper.SysFileMapper;
import com.artmuseum.service.SysFileService;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.io.File;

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
        fileMapper.insert(file);
        return file;
    }
}
