package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.ArtworkDTO;
import com.artmuseum.service.ArtworkService;
import com.artmuseum.vo.ArtworkVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 艺术品管理控制器
 */
@RestController
@RequestMapping("/api/artworks")
public class ArtworkController {

    @Autowired
    private ArtworkService artworkService;

    /**
     * 分页查询艺术品列表
     */
    @GetMapping
    public Result<IPage<ArtworkVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) Long museumId,
            @RequestParam(required = false) Long categoryId) {
        IPage<ArtworkVO> page = artworkService.page(pageNum, pageSize, name, museumId, categoryId);
        return Result.success(page);
    }

    /**
     * 根据ID查询艺术品详情
     */
    @GetMapping("/{id}")
    public Result<ArtworkVO> getById(@PathVariable Long id) {
        ArtworkVO vo = artworkService.getById(id);
        return Result.success(vo);
    }

    /**
     * 创建艺术品
     */
    @PostMapping
    public Result<Void> create(@RequestBody @Validated ArtworkDTO dto) {
        artworkService.create(dto);
        return Result.success();
    }

    /**
     * 更新艺术品
     */
    @PutMapping("/{id}")
    public Result<Void> update(@PathVariable Long id, @RequestBody @Validated ArtworkDTO dto) {
        dto.setId(id);
        artworkService.update(dto);
        return Result.success();
    }

    /**
     * 删除艺术品
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        artworkService.delete(id);
        return Result.success();
    }

    /**
     * 搜索艺术品
     */
    @GetMapping("/search")
    public Result<IPage<ArtworkVO>> search(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        IPage<ArtworkVO> page = artworkService.search(pageNum, pageSize, keyword);
        return Result.success(page);
    }

    /**
     * 热度排行
     */
    @GetMapping("/ranking")
    public Result<List<ArtworkVO>> ranking(@RequestParam(defaultValue = "10") Integer limit) {
        List<ArtworkVO> list = artworkService.ranking(limit);
        return Result.success(list);
    }
}
