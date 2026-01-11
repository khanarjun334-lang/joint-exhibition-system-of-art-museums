package com.artmuseum.controller;

import com.artmuseum.common.result.Result;
import com.artmuseum.dto.ArtistDTO;
import com.artmuseum.entity.Artist;
import com.artmuseum.service.ArtistService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import java.util.List;

/**
 * 艺术家管理控制器
 */
@RestController
@RequestMapping("/api/artists")
public class ArtistController {

    @Autowired
    private ArtistService artistService;

    @GetMapping
    public Result<IPage<Artist>> page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword) {
        return Result.success(artistService.page(pageNum, pageSize, keyword));
    }

    @GetMapping("/list")
    public Result<List<Artist>> listAll() {
        return Result.success(artistService.listAll());
    }

    @GetMapping("/{id}")
    public Result<Artist> getById(@PathVariable Long id) {
        return Result.success(artistService.getById(id));
    }

    @PostMapping
    public Result<Void> create(@RequestBody @Validated ArtistDTO dto) {
        artistService.create(dto);
        return Result.success();
    }

    @PutMapping
    public Result<Void> update(@RequestBody @Validated ArtistDTO dto) {
        artistService.update(dto);
        return Result.success();
    }

    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        artistService.removeById(id);
        return Result.success();
    }
}
