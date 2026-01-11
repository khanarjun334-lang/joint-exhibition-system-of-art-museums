package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.entity.SysConfig;
import com.artmuseum.service.SysConfigService;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/configs")
public class SysConfigController {

    @Autowired
    private SysConfigService configService;

    @GetMapping
    public Result<Page<SysConfig>> list(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String configKey) {
        Page<SysConfig> page = configService.getList(pageNum, pageSize, configKey);
        return Result.success(page);
    }

    @GetMapping("/{key}")
    public Result<SysConfig> getByKey(@PathVariable String key) {
        SysConfig config = configService.getByKey(key);
        return Result.success(config);
    }

    @PostMapping
    public Result<Void> create(@RequestBody SysConfig config) {
        configService.create(config);
        return Result.success();
    }

    @PutMapping("/{key}")
    public Result<Void> update(@PathVariable String key, @RequestBody SysConfig config) {
        configService.update(key, config);
        return Result.success();
    }

    @DeleteMapping("/{key}")
    public Result<Void> delete(@PathVariable String key) {
        configService.delete(key);
        return Result.success();
    }
}
