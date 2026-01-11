package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.ArtworkContentDTO;
import com.artmuseum.service.ArtworkContentService;
import com.artmuseum.vo.ArtworkContentVO;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 艺术品内容管理控制器(CMS)
 */
@RestController
@RequestMapping("/api/artwork-contents")
public class ArtworkContentController {

    @Autowired
    private ArtworkContentService contentService;

    @GetMapping
    public Result<IPage<ArtworkContentVO>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long artworkId,
            @RequestParam(required = false) Integer published) {
        return Result.success(contentService.page(pageNum, pageSize, artworkId, published));
    }

    @GetMapping("/{id}")
    public Result<ArtworkContentVO> getById(@PathVariable Long id) {
        return Result.success(contentService.getDetailById(id));
    }

    @GetMapping("/artwork/{artworkId}")
    public Result<ArtworkContentVO> getByArtworkId(@PathVariable Long artworkId) {
        return Result.success(contentService.getByArtworkId(artworkId));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Validated ArtworkContentDTO dto) {
        contentService.create(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody @Validated ArtworkContentDTO dto) {
        contentService.update(dto);
        return Result.success();
    }

    @PutMapping("/{id}/publish")
    public Result<Void> publish(@PathVariable Long id) {
        contentService.publish(id);
        return Result.success();
    }

    @PutMapping("/{id}/unpublish")
    public Result<Void> unpublish(@PathVariable Long id) {
        contentService.unpublish(id);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        contentService.removeById(id);
        return Result.success();
    }
}
