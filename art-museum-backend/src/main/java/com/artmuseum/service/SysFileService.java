package com.artmuseum.service;

import com.artmuseum.entity.SysFile;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;

import java.util.List;

public interface SysFileService {

    Page<SysFile> getList(Integer pageNum, Integer pageSize, String fileName);

    SysFile getById(Long id);

    void delete(Long id);

    SysFile saveRecord(String originalName, String fileName, String filePath, String fileUrl, 
                       Long fileSize, String fileType, String mimeType, Long createBy);

    /**
     * 将临时文件转为正式文件
     * @param fileUrls 文件URL列表
     */
    void markAsOfficial(List<String> fileUrls);

    /**
     * 清理过期的临时文件
     * @return 清理的文件数量
     */
    int cleanExpiredTempFiles();
}
