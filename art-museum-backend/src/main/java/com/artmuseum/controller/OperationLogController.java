package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.service.OperationLogService;
import com.artmuseum.vo.OperationLogVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 操作日志控制器
 */
@RestController
@RequestMapping("/api/logs")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     */
    @GetMapping
    public Result<IPage<OperationLogVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String module,
            @RequestParam(required = false) String username) {
        IPage<OperationLogVO> page = operationLogService.page(pageNum, pageSize, module, username);
        return Result.success(page);
    }
}
