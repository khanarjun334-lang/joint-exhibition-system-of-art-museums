package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.ArtMuseumDTO;
import com.artmuseum.service.ArtMuseumService;
import com.artmuseum.vo.ArtMuseumVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 美术馆管理控制器
 */
@RestController
@RequestMapping("/api/museums")
public class ArtMuseumController {

    @Autowired
    private ArtMuseumService artMuseumService;

    /**
     * 分页查询美术馆列表
     */
    @GetMapping
    public Result<IPage<ArtMuseumVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name) {
        IPage<ArtMuseumVO> page = artMuseumService.page(pageNum, pageSize, name);
        return Result.success(page);
    }

    /**
     * 查询所有美术馆(下拉选择用)
     */
    @GetMapping("/all")
    public Result<List<ArtMuseumVO>> listAll() {
        List<ArtMuseumVO> list = artMuseumService.listAll();
        return Result.success(list);
    }

    /**
     * 根据ID查询美术馆详情
     */
    @GetMapping("/{id}")
    public Result<ArtMuseumVO> getById(@PathVariable Long id) {
        ArtMuseumVO vo = artMuseumService.getById(id);
        return Result.success(vo);
    }

    /**
     * 创建美术馆
     */
    @PostMapping
    public Result<Void> create(@RequestBody @Validated ArtMuseumDTO dto) {
        artMuseumService.create(dto);
        return Result.success();
    }

    /**
     * 更新美术馆
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Validated ArtMuseumDTO dto) {
        dto.setId(id);
        artMuseumService.update(dto);
        return Result.success();
    }

    /**
     * 删除美术馆
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        artMuseumService.delete(id);
        return Result.success();
    }
}
