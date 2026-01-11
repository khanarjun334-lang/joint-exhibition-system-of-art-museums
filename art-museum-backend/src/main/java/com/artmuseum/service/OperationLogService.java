package com.artmuseum.service;

import com.artmuseum.entity.OperationLog;
import com.artmuseum.vo.OperationLogVO;
import com.baomidou.mybatisplus.core.metadata.IPage;

/**
 * 操作日志服务接口
 */
public interface OperationLogService {

    /**
     * 分页查询操作日志
     */
    IPage<OperationLogVO> page(Integer pageNum, Integer pageSize, String module, String username);

    /**
     * 保存操作日志
     */
    void save(OperationLog log);
}
