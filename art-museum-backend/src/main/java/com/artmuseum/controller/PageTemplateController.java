package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.PageTemplateDTO;
import com.artmuseum.entity.PageTemplate;
import com.artmuseum.service.PageTemplateService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 页面模板管理控制器
 */
@RestController
@RequestMapping("/api/templates")
public class PageTemplateController {

    @Autowired
    private PageTemplateService templateService;

    @GetMapping
    public Result<IPage<PageTemplate>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String keyword) {
        return Result.success(templateService.page(pageNum, pageSize, type, keyword));
    }

    @GetMapping("/list")
    public Result<List<PageTemplate>> listByType(@RequestParam String type) {
        return Result.success(templateService.listByType(type));
    }

    @GetMapping("/{id}")
    public Result<PageTemplate> getById(@PathVariable Long id) {
        return Result.success(templateService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Validated PageTemplateDTO dto) {
        templateService.create(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody @Validated PageTemplateDTO dto) {
        templateService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        templateService.removeById(id);
        return Result.success();
    }
}
