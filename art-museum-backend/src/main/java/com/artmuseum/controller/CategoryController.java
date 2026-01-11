package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.CategoryDTO;
import com.artmuseum.service.CategoryService;
import com.artmuseum.vo.CategoryVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 分类管理控制器
 */
@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private CategoryService categoryService;

    /**
     * 查询所有分类列表
     */
    @GetMapping
    public Result<List<CategoryVO>> list() {
        List<CategoryVO> list = categoryService.list();
        return Result.success(list);
    }

    /**
     * 查询分类树形结构
     */
    @GetMapping("/tree")
    public Result<List<CategoryVO>> tree() {
        List<CategoryVO> tree = categoryService.tree();
        return Result.success(tree);
    }

    /**
     * 根据ID查询分类
     */
    @GetMapping("/{id}")
    public Result<CategoryVO> getById(@PathVariable Long id) {
        CategoryVO vo = categoryService.getById(id);
        return Result.success(vo);
    }

    /**
     * 创建分类
     */
    @PostMapping
    public Result<Void> create(@RequestBody @Validated CategoryDTO dto) {
        categoryService.create(dto);
        return Result.success();
    }

    /**
     * 更新分类
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Validated CategoryDTO dto) {
        dto.setId(id);
        categoryService.update(dto);
        return Result.success();
    }

    /**
     * 删除分类
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        categoryService.delete(id);
        return Result.success();
    }
}
