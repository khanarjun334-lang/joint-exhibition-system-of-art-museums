package com.artmuseum.service;

import com.artmuseum.entity.SysFile;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

public interface SysFileService {

    Page<SysFile> getList(Integer pageNum, Integer pageSize, String fileName);

    SysFile getById(Long id);

    void delete(Long id);

    SysFile saveRecord(String originalName, String fileName, String filePath, String fileUrl, 
                       Long fileSize, String fileType, String mimeType, Long createBy);
}
